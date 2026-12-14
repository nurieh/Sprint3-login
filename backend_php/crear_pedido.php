<?php

header("Content-Type: application/json; charset=UTF-8");

// Solo permitir peticiones POST
if ($_SERVER["REQUEST_METHOD"] !== "POST") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo HTTP no permitido"
    ]);

    exit;
}

// Leer los datos JSON recibidos
$datos = json_decode(file_get_contents("php://input"), true);

// Comprobar que el JSON es valido
if (json_last_error() !== JSON_ERROR_NONE || !is_array($datos)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "mensaje" => "JSON no valido"
    ]);

    exit;
}

// Comprobar que existen productos
if (
    !isset($datos["productos"]) ||
    !is_array($datos["productos"]) ||
    count($datos["productos"]) === 0
) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "mensaje" => "El pedido debe contener productos"
    ]);

    exit;
}

// Validar y agrupar productos repetidos
$productos = [];

foreach ($datos["productos"] as $producto) {

    if (
        !is_array($producto) ||
        !isset($producto["producto_id"]) ||
        !isset($producto["cantidad"])
    ) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "mensaje" => "Datos de producto incompletos"
        ]);

        exit;
    }

    $producto_id = filter_var(
        $producto["producto_id"],
        FILTER_VALIDATE_INT
    );

    $cantidad = filter_var(
        $producto["cantidad"],
        FILTER_VALIDATE_INT
    );

    if (
        $producto_id === false ||
        $producto_id <= 0 ||
        $cantidad === false ||
        $cantidad <= 0
    ) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "mensaje" => "Identificador o cantidad no validos"
        ]);

        exit;
    }

    // Agrupar si el mismo producto aparece varias veces
    if (!isset($productos[$producto_id])) {
        $productos[$producto_id] = 0;
    }

    $productos[$producto_id] += $cantidad;

    if ($productos[$producto_id] > 2147483647) {

        http_response_code(400);

        echo json_encode([
            "success" => false,
            "mensaje" => "Cantidad demasiado elevada"
        ]);

        exit;
    }
}

// Conectar con la base de datos
require_once "conexion.php";

try {

    // Iniciar transaccion
    $conn->begin_transaction();

    // Crear pedido inicialmente con total 0
    $nombre = trim($datos["nombre_cliente"] ?? "");
    $direccion = trim($datos["direccion_entrega"] ?? "");

    if ($nombre === "" || $direccion === "") {
        throw new Exception("Faltan los datos del cliente");
    }

    if (strlen($nombre) > 100 || strlen($direccion) > 255) {
        throw new Exception("Los datos introducidos son demasiado largos");
    }

    $sql_pedido = "
        INSERT INTO pedidos
        (nombre_cliente, direccion_entrega, total)
        VALUES (?, ?, 0.00)
    ";

    $stmt_pedido = $conn->prepare($sql_pedido);
    $stmt_pedido->bind_param("ss", $nombre, $direccion);
    $stmt_pedido->execute();

    $pedido_id = $conn->insert_id;
    $stmt_pedido->close();

    $total_centimos = 0;

    // Preparar consultas
    $sql_producto = "
        SELECT precio, stock
        FROM productos
        WHERE id = ?
        FOR UPDATE
    ";

    $stmt_producto = $conn->prepare($sql_producto);

    $sql_linea = "
        INSERT INTO lineas_pedido
        (pedido_id, producto_id, cantidad, precio_unitario)
        VALUES (?, ?, ?, ?)
    ";

    $stmt_linea = $conn->prepare($sql_linea);

    $sql_stock = "
        UPDATE productos
        SET stock = stock - ?
        WHERE id = ?
    ";

    $stmt_stock = $conn->prepare($sql_stock);

    // Procesar cada producto
    foreach ($productos as $producto_id => $cantidad) {

        $stmt_producto->bind_param("i", $producto_id);

        $stmt_producto->execute();

        $resultado = $stmt_producto->get_result();

        // Comprobar que el producto existe
        if ($resultado->num_rows === 0) {

            throw new Exception(
                "El producto con ID $producto_id no existe"
            );
        }

        $datos_producto = $resultado->fetch_assoc();

        $precio = (float) $datos_producto["precio"];
        $stock = (int) $datos_producto["stock"];

        // Comprobar disponibilidad
        if ($stock < $cantidad) {

            throw new Exception(
                "Stock insuficiente para el producto ID $producto_id"
            );
        }

        // Calcular importe utilizando el precio de MySQL
        $precio_centimos = (int) round($precio * 100);

        $total_centimos += $precio_centimos * $cantidad;

        // Registrar linea del pedido
        $stmt_linea->bind_param(
            "iiid",
            $pedido_id,
            $producto_id,
            $cantidad,
            $precio
        );

        $stmt_linea->execute();

        // Descontar stock
        $stmt_stock->bind_param(
            "ii",
            $cantidad,
            $producto_id
        );

        $stmt_stock->execute();
    }

    // Actualizar el total definitivo del pedido
    $total = number_format(
        $total_centimos / 100,
        2,
        ".",
        ""
    );

    $sql_actualizar = "
        UPDATE pedidos
        SET total = ?
        WHERE id = ?
    ";

    $stmt_actualizar = $conn->prepare($sql_actualizar);

    $stmt_actualizar->bind_param(
        "si",
        $total,
        $pedido_id
    );

    $stmt_actualizar->execute();

    // Confirmar todas las operaciones
    $conn->commit();

    // Respuesta correcta
    http_response_code(201);

    echo json_encode([
        "success" => true,
        "mensaje" => "Pedido creado correctamente",
        "pedido_id" => $pedido_id,
        "total" => (float) $total
    ], JSON_UNESCAPED_UNICODE);

    // Cerrar consultas
    $stmt_producto->close();
    $stmt_linea->close();
    $stmt_stock->close();
    $stmt_actualizar->close();

} catch (Throwable $e) {

    // Deshacer operaciones si algo falla
    $conn->rollback();

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "mensaje" => $e->getMessage()
    ], JSON_UNESCAPED_UNICODE);

}

// Cerrar conexion
$conn->close();

?>