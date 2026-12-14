-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 14-12-2026 a las 16:01:32
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `fresko_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `lineas_pedido`
--

CREATE TABLE `lineas_pedido` (
  `id` int(11) NOT NULL,
  `pedido_id` int(11) NOT NULL,
  `producto_id` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `lineas_pedido`
--

INSERT INTO `lineas_pedido` (`id`, `pedido_id`, `producto_id`, `cantidad`, `precio_unitario`) VALUES
(1, 1, 1, 2, 2.49),
(2, 1, 5, 3, 1.15);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pedidos`
--

CREATE TABLE `pedidos` (
  `id` int(11) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `estado` enum('pendiente','preparado','enviado','entregado','cancelado') NOT NULL DEFAULT 'pendiente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `pedidos`
--

INSERT INTO `pedidos` (`id`, `fecha`, `total`, `estado`) VALUES
(1, '2026-12-14 15:52:06', 8.43, 'pendiente');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `precio` decimal(10,2) NOT NULL,
  `categoria` varchar(50) NOT NULL,
  `imagen` varchar(255) DEFAULT NULL,
  `stock` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`id`, `nombre`, `descripcion`, `precio`, `categoria`, `imagen`, `stock`) VALUES
(1, 'Manzanas', 'Manzanas rojas frescas', 2.49, 'Frutas y verduras', 'manzanas.jpg', 48),
(2, 'Platanos', 'Platanos de Canarias', 1.89, 'Frutas y verduras', 'platanos.jpg', 60),
(3, 'Naranjas', 'Naranjas de zumo', 2.10, 'Frutas y verduras', 'naranjas.jpg', 45),
(4, 'Tomates', 'Tomates frescos de temporada', 2.30, 'Frutas y verduras', 'tomates.jpg', 40),
(5, 'Leche entera', 'Leche entera de 1 litro', 1.15, 'Lacteos', 'leche.jpg', 77),
(6, 'Yogures naturales', 'Pack de 4 yogures naturales', 1.75, 'Lacteos', 'yogures.jpg', 35),
(7, 'Queso curado', 'Queso curado envasado', 4.95, 'Lacteos', 'queso.jpg', 20),
(8, 'Pan de molde', 'Pan de molde blanco', 1.65, 'Panaderia', 'pan.jpg', 30),
(9, 'Croissants', 'Pack de 4 croissants', 2.20, 'Panaderia', 'croissants.jpg', 25),
(10, 'Agua mineral', 'Botella de agua de 1.5 litros', 0.65, 'Bebidas', 'agua.jpg', 100),
(11, 'Zumo de naranja', 'Zumo de naranja de 1 litro', 2.10, 'Bebidas', 'zumo.jpg', 40),
(12, 'Arroz', 'Paquete de arroz de 1 kg', 1.50, 'Despensa', 'arroz.jpg', 50),
(13, 'Pasta', 'Paquete de macarrones de 500 g', 1.20, 'Despensa', 'pasta.jpg', 55),
(14, 'Aceite de oliva', 'Botella de aceite de oliva de 1 litro', 7.90, 'Despensa', 'aceite.jpg', 20),
(15, 'Detergente', 'Detergente para lavadora', 5.50, 'Limpieza', 'detergente.jpg', 25);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_pedido_producto` (`pedido_id`,`producto_id`),
  ADD KEY `fk_lineas_producto` (`producto_id`);

--
-- Indices de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `productos`
--
ALTER TABLE `productos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD CONSTRAINT `fk_lineas_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_lineas_producto` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
