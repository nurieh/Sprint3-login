
<?php

$host = "127.0.0.1";
$usuario = "root";
$password = "root";
$basedatos = "fresko_db";
$puerto = 3306;

$conexion = new mysqli(
    $host,
    $usuario,
    $password,
    $basedatos,
    $puerto
);

if ($conexion->connect_error) {
    die("Error de conexión: " . $conexion->connect_error);
}

$conexion->set_charset("utf8mb4");

?>
