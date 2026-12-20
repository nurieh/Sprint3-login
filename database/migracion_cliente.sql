-- Ejecutar una vez en phpMyAdmin sobre fresko_db
ALTER TABLE pedidos
  ADD COLUMN cliente_nombre VARCHAR(100) NOT NULL DEFAULT '' AFTER id,
  ADD COLUMN direccion VARCHAR(200) NOT NULL DEFAULT '' AFTER cliente_nombre;
