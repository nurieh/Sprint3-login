<?php

// Indicar que la respuesta sera JSON
header("Content-Type: application/json; charset=UTF-8");

// Permitir peticiones desde la aplicacion Android
header("Access-Control-Allow-Origin: *");

// Solo permitir peticiones GET
if ($_SERVER["REQUEST_METHOD"] !== "GET") {

    http_response_code(405);

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo HTTP no permitido"
    ]);

    exit;
}

// Importar conexion con la base de datos
require_once "conexion.php";

// Consultar productos
$sql = "SELECT
            id,
            nombre,
            descripcion,
            precio,
            categoria,
            imagen,
            stock
        FROM productos
        WHERE stock > 0
        ORDER BY id ASC";

$resultado = $conn->query($sql);

// Comprobar si la consulta ha funcionado
if (!$resultado) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "mensaje" => "Error al obtener los productos"
    ]);

    $conn->close();
    exit;
}

// Crear array de productos
$productos = [];

while ($fila = $resultado->fetch_assoc()) {

    $productos[] = [
        "id" => (int) $fila["id"],
        "nombre" => $fila["nombre"],
        "descripcion" => $fila["descripcion"],
        "precio" => (float) $fila["precio"],
        "categoria" => $fila["categoria"],
        "imagen" => $fila["imagen"],
        "stock" => (int) $fila["stock"]
    ];
}

// Devolver respuesta JSON
echo json_encode([
    "success" => true,
    "productos" => $productos
], JSON_UNESCAPED_UNICODE);

// Cerrar conexion
$conn->close();

?>
