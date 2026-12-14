<?php

header("Content-Type: application/json; charset=UTF-8");

// Solo permitir peticiones GET
if ($_SERVER["REQUEST_METHOD"] !== "GET") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo HTTP no permitido"
    ]);

    exit;
}

// Conectar con la base de datos
require_once "conexion.php";

try {

    // Consultar pedidos y sus productos
    $sql = "
        SELECT
            p.id AS pedido_id,
            p.fecha,
            p.total,
            p.estado,
            p.nombre_cliente,
            p.direccion_entrega,
            lp.producto_id,
            pr.nombre AS nombre_producto,
            lp.cantidad,
            lp.precio_unitario

        FROM pedidos p

        LEFT JOIN lineas_pedido lp
            ON p.id = lp.pedido_id

        LEFT JOIN productos pr
            ON lp.producto_id = pr.id

        ORDER BY p.fecha DESC, p.id DESC, lp.id ASC
    ";

    $resultado = $conn->query($sql);

    // Crear array de pedidos
    $pedidos = [];

    while ($fila = $resultado->fetch_assoc()) {

        $pedido_id = (int) $fila["pedido_id"];

        // Crear pedido si todavía no existe
        if (!isset($pedidos[$pedido_id])) {

            $pedidos[$pedido_id] = [
                "id" => $pedido_id,
                "fecha" => $fila["fecha"],
                "total" => (float) $fila["total"],
                "estado" => $fila["estado"],
                "nombre_cliente" => $fila["nombre_cliente"],
                "direccion_entrega" => $fila["direccion_entrega"],
                "productos" => []
            ];
        }

        // Añadir producto si existe
        if ($fila["producto_id"] !== null) {

            $pedidos[$pedido_id]["productos"][] = [
                "producto_id" => (int) $fila["producto_id"],
                "nombre" => $fila["nombre_producto"],
                "cantidad" => (int) $fila["cantidad"],
                "precio_unitario" => (float) $fila["precio_unitario"]
            ];
        }
    }

    // Convertir los pedidos a array indexado
    $pedidos = array_values($pedidos);

    // Devolver respuesta JSON
    echo json_encode([
        "success" => true,
        "pedidos" => $pedidos
    ], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "mensaje" => "Error al consultar el historial de pedidos"
    ], JSON_UNESCAPED_UNICODE);

}

// Cerrar conexion
$conn->close();

?>
