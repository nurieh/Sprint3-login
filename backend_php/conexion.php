<?php

// Datos de conexion
$host = "localhost";
$usuario = "root";
$password = "";
$base_datos = "fresko_db";

// Crear conexion
$conn = new mysqli(
    $host,
    $usuario,
    $password,
    $base_datos
);

// Comprobar conexion
if ($conn->connect_error) {
    die("Error de conexion: " . $conn->connect_error);
}

// Configurar caracteres UTF-8
$conn->set_charset("utf8mb4");

?>