-- BARATO BARATO Premium: instalacion nueva exclusivamente.
-- No ejecutar sobre una base existente. Realizar respaldo antes de cualquier migracion.

CREATE DATABASE inventario_bb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventario_bb;

CREATE TABLE usuario (
    id_usuario      INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    usuario         VARCHAR(30)  NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,
    rol             ENUM('ADMIN','ALMACEN') NOT NULL DEFAULT 'ALMACEN',
    activo          TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(60)  NOT NULL UNIQUE,
    descripcion  VARCHAR(150)
);

CREATE TABLE proveedor (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    razon_social VARCHAR(100) NOT NULL,
    ruc          CHAR(11)     NOT NULL UNIQUE,
    telefono     VARCHAR(20),
    correo       VARCHAR(80),
    activo       TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE producto (
    id_producto   INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(20)  NOT NULL UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    descripcion   VARCHAR(200),
    id_categoria  INT NOT NULL,
    id_proveedor  INT NULL,
    precio_compra DECIMAL(10,2) NOT NULL CHECK (precio_compra >= 0),
    precio_venta  DECIMAL(10,2) NOT NULL CHECK (precio_venta  >= 0),
    stock         INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    stock_minimo  INT NOT NULL DEFAULT 5 CHECK (stock_minimo >= 0),
    activo        TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_prod_cat  FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria),
    CONSTRAINT fk_prod_prov FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor)
);

CREATE TABLE movimiento_stock (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_producto   INT NOT NULL,
    id_usuario    INT NOT NULL,
    tipo          ENUM('ENTRADA','SALIDA') NOT NULL,
    cantidad      INT NOT NULL CHECK (cantidad > 0),
    motivo        VARCHAR(150),
    fecha         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mov_prod FOREIGN KEY (id_producto) REFERENCES producto(id_producto),
    CONSTRAINT fk_mov_user FOREIGN KEY (id_usuario)  REFERENCES usuario(id_usuario)
);

CREATE INDEX idx_producto_nombre ON producto(nombre);
CREATE INDEX idx_mov_fecha ON movimiento_stock(fecha);

-- ---------- Datos iniciales ----------
-- Contrasenas (BCrypt):  admin / Admin123*    almacen / Almacen123*
INSERT INTO usuario (nombre_completo, usuario, password_hash, rol) VALUES
('Administrador del Sistema', 'admin',   '$2a$10$8Ot7rh.gEamJOnul1e8Y0.2Dv3aiBPB1/SgYp8JUUkhpkDa/ktqXK', 'ADMIN'),
('Jefe de Almacen',           'almacen', '$2a$10$nZhj1gDR2egwwW.L3ZfMJ.NkDT3qnSx.OyCOCBp2/SYQobVIcCGtq', 'ALMACEN');

INSERT INTO categoria (nombre, descripcion) VALUES
('Abarrotes', 'Arroz, azucar, aceite, menestras'),
('Bebidas',   'Gaseosas, agua, jugos'),
('Lacteos',   'Leche, yogurt, queso'),
('Limpieza',  'Detergente, lejia, jabones'),
('Snacks',    'Galletas, chocolates, piqueos');

INSERT INTO proveedor (razon_social, ruc, telefono, correo) VALUES
('Distribuidora Arequipa SAC', '20123456781', '054-221100', 'ventas@distarequipa.pe'),
('Alimentos del Sur EIRL',     '20456789012', '054-334455', 'contacto@alimentossur.pe'),
('Comercial Misti SRL',        '20987654323', '054-998877', 'pedidos@comercialmisti.pe');

INSERT INTO producto (codigo, nombre, descripcion, id_categoria, id_proveedor, precio_compra, precio_venta, stock, stock_minimo) VALUES
('ABR-001', 'Arroz Extra 5kg',        'Bolsa de arroz extra',       1, 1, 17.50, 21.90, 40, 10),
('ABR-002', 'Azucar Rubia 1kg',       'Azucar rubia bolsa 1kg',     1, 1,  3.60,  4.80, 60, 15),
('ABR-003', 'Aceite Vegetal 1L',      'Aceite vegetal botella 1L',  1, 2,  8.20, 10.50,  8, 10),
('BEB-001', 'Gaseosa Cola 2L',        'Botella descartable 2L',     2, 3,  6.10,  8.00, 36, 12),
('BEB-002', 'Agua Mineral 625ml',     'Agua sin gas',               2, 3,  1.10,  1.80,  4, 20),
('LAC-001', 'Leche Evaporada 400g',   'Lata de leche evaporada',    3, 2,  3.50,  4.60, 50, 20),
('LIM-001', 'Detergente 800g',        'Detergente en polvo',        4, 1,  9.00, 12.50, 18,  8),
('SNK-001', 'Galletas Soda 6un',      'Paquete de galletas soda',   5, 2,  2.20,  3.20, 70, 25);

INSERT INTO movimiento_stock (id_producto, id_usuario, tipo, cantidad, motivo) VALUES
(1, 2, 'ENTRADA', 40, 'Stock inicial'),
(3, 2, 'SALIDA',   4, 'Venta de mostrador'),
(5, 2, 'SALIDA',  16, 'Venta de mostrador');


-- Ampliacion comercial
USE inventario_bb;
ALTER TABLE usuario MODIFY rol ENUM('ADMIN','ALMACEN','VENDEDOR') NOT NULL DEFAULT 'ALMACEN';
CREATE TABLE IF NOT EXISTS venta (id INT AUTO_INCREMENT PRIMARY KEY, id_usuario INT NOT NULL REFERENCES usuario(id_usuario), cliente VARCHAR(100) NOT NULL, fecha DATETIME DEFAULT CURRENT_TIMESTAMP, total DECIMAL(14,2) NOT NULL DEFAULT 0);
CREATE TABLE IF NOT EXISTS venta_detalle (id INT AUTO_INCREMENT PRIMARY KEY, venta_id INT NOT NULL REFERENCES venta(id), producto_id INT NOT NULL REFERENCES producto(id_producto), nombre VARCHAR(100) NOT NULL, cantidad INT NOT NULL, precio DECIMAL(10,2) NOT NULL, costo DECIMAL(10,2) NOT NULL);
CREATE TABLE IF NOT EXISTS auditoria (id INT AUTO_INCREMENT PRIMARY KEY, fecha DATETIME DEFAULT CURRENT_TIMESTAMP, usuario VARCHAR(30), modulo VARCHAR(30), accion VARCHAR(20), registro INT, anterior TEXT, nuevo TEXT);
DROP TRIGGER IF EXISTS aud_producto_insert;
CREATE TRIGGER aud_producto_insert AFTER INSERT ON producto FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'producto','INSERT',NEW.id_producto,NULL,JSON_OBJECT('codigo',NEW.codigo,'nombre',NEW.nombre,'descripcion',NEW.descripcion,'id_categoria',NEW.id_categoria,'id_proveedor',NEW.id_proveedor,'precio_compra',NEW.precio_compra,'precio_venta',NEW.precio_venta,'stock',NEW.stock,'stock_minimo',NEW.stock_minimo,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_producto_update;
CREATE TRIGGER aud_producto_update AFTER UPDATE ON producto FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'producto','UPDATE',NEW.id_producto,JSON_OBJECT('codigo',OLD.codigo,'nombre',OLD.nombre,'descripcion',OLD.descripcion,'id_categoria',OLD.id_categoria,'id_proveedor',OLD.id_proveedor,'precio_compra',OLD.precio_compra,'precio_venta',OLD.precio_venta,'stock',OLD.stock,'stock_minimo',OLD.stock_minimo,'activo',OLD.activo),JSON_OBJECT('codigo',NEW.codigo,'nombre',NEW.nombre,'descripcion',NEW.descripcion,'id_categoria',NEW.id_categoria,'id_proveedor',NEW.id_proveedor,'precio_compra',NEW.precio_compra,'precio_venta',NEW.precio_venta,'stock',NEW.stock,'stock_minimo',NEW.stock_minimo,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_producto_delete;
CREATE TRIGGER aud_producto_delete AFTER DELETE ON producto FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'producto','DELETE',OLD.id_producto,JSON_OBJECT('codigo',OLD.codigo,'nombre',OLD.nombre,'descripcion',OLD.descripcion,'id_categoria',OLD.id_categoria,'id_proveedor',OLD.id_proveedor,'precio_compra',OLD.precio_compra,'precio_venta',OLD.precio_venta,'stock',OLD.stock,'stock_minimo',OLD.stock_minimo,'activo',OLD.activo),NULL);
DROP TRIGGER IF EXISTS aud_categoria_insert;
CREATE TRIGGER aud_categoria_insert AFTER INSERT ON categoria FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'categoria','INSERT',NEW.id_categoria,NULL,JSON_OBJECT('nombre',NEW.nombre,'descripcion',NEW.descripcion));
DROP TRIGGER IF EXISTS aud_categoria_update;
CREATE TRIGGER aud_categoria_update AFTER UPDATE ON categoria FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'categoria','UPDATE',NEW.id_categoria,JSON_OBJECT('nombre',OLD.nombre,'descripcion',OLD.descripcion),JSON_OBJECT('nombre',NEW.nombre,'descripcion',NEW.descripcion));
DROP TRIGGER IF EXISTS aud_categoria_delete;
CREATE TRIGGER aud_categoria_delete AFTER DELETE ON categoria FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'categoria','DELETE',OLD.id_categoria,JSON_OBJECT('nombre',OLD.nombre,'descripcion',OLD.descripcion),NULL);
DROP TRIGGER IF EXISTS aud_proveedor_insert;
CREATE TRIGGER aud_proveedor_insert AFTER INSERT ON proveedor FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'proveedor','INSERT',NEW.id_proveedor,NULL,JSON_OBJECT('razon_social',NEW.razon_social,'ruc',NEW.ruc,'telefono',NEW.telefono,'correo',NEW.correo,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_proveedor_update;
CREATE TRIGGER aud_proveedor_update AFTER UPDATE ON proveedor FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'proveedor','UPDATE',NEW.id_proveedor,JSON_OBJECT('razon_social',OLD.razon_social,'ruc',OLD.ruc,'telefono',OLD.telefono,'correo',OLD.correo,'activo',OLD.activo),JSON_OBJECT('razon_social',NEW.razon_social,'ruc',NEW.ruc,'telefono',NEW.telefono,'correo',NEW.correo,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_proveedor_delete;
CREATE TRIGGER aud_proveedor_delete AFTER DELETE ON proveedor FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'proveedor','DELETE',OLD.id_proveedor,JSON_OBJECT('razon_social',OLD.razon_social,'ruc',OLD.ruc,'telefono',OLD.telefono,'correo',OLD.correo,'activo',OLD.activo),NULL);
DROP TRIGGER IF EXISTS aud_usuario_insert;
CREATE TRIGGER aud_usuario_insert AFTER INSERT ON usuario FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'usuario','INSERT',NEW.id_usuario,NULL,JSON_OBJECT('nombre_completo',NEW.nombre_completo,'usuario',NEW.usuario,'rol',NEW.rol,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_usuario_update;
CREATE TRIGGER aud_usuario_update AFTER UPDATE ON usuario FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'usuario','UPDATE',NEW.id_usuario,JSON_OBJECT('nombre_completo',OLD.nombre_completo,'usuario',OLD.usuario,'rol',OLD.rol,'activo',OLD.activo),JSON_OBJECT('nombre_completo',NEW.nombre_completo,'usuario',NEW.usuario,'rol',NEW.rol,'activo',NEW.activo));
DROP TRIGGER IF EXISTS aud_usuario_delete;
CREATE TRIGGER aud_usuario_delete AFTER DELETE ON usuario FOR EACH ROW INSERT INTO auditoria(usuario,modulo,accion,registro,anterior,nuevo) VALUES (COALESCE(@actor,'SQL'),'usuario','DELETE',OLD.id_usuario,JSON_OBJECT('nombre_completo',OLD.nombre_completo,'usuario',OLD.usuario,'rol',OLD.rol,'activo',OLD.activo),NULL);


-- Modulos Premium
USE inventario_bb;
ALTER TABLE venta ADD COLUMN estado ENUM('EMITIDA','ANULADA') NOT NULL DEFAULT 'EMITIDA', ADD COLUMN pago VARCHAR(15) NOT NULL DEFAULT 'EFECTIVO', ADD COLUMN caja_id INT NULL;
CREATE TABLE caja (id INT AUTO_INCREMENT PRIMARY KEY, usuario_id INT NOT NULL, apertura DATETIME DEFAULT CURRENT_TIMESTAMP, cierre DATETIME NULL, inicial DECIMAL(12,2) NOT NULL, contado DECIMAL(12,2), esperado DECIMAL(12,2), FOREIGN KEY(usuario_id) REFERENCES usuario(id_usuario));
CREATE TABLE compra (id INT AUTO_INCREMENT PRIMARY KEY, proveedor_id INT NOT NULL, usuario_id INT NOT NULL, fecha DATETIME DEFAULT CURRENT_TIMESTAMP, total DECIMAL(14,2) NOT NULL DEFAULT 0, FOREIGN KEY(proveedor_id) REFERENCES proveedor(id_proveedor), FOREIGN KEY(usuario_id) REFERENCES usuario(id_usuario));
CREATE TABLE compra_detalle (id INT AUTO_INCREMENT PRIMARY KEY, compra_id INT NOT NULL, producto_id INT NOT NULL, cantidad INT NOT NULL, costo DECIMAL(10,2) NOT NULL, FOREIGN KEY(compra_id) REFERENCES compra(id), FOREIGN KEY(producto_id) REFERENCES producto(id_producto));

