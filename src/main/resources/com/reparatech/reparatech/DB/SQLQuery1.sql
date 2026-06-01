/* =====================================================
   REPARATECHDB - SCRIPT CORREGIDO
   Correcciones:
   - Agregada columna Direccion en Clientes
   - Agregadas columnas SKU, Stock_Minimo, Costo_Unitario, Ubicacion en Inventario
   - Agregada columna FechaEsperada en Ordenes_Compra
   - Agregada tabla Historial_Ordenes (faltaba completamente)
===================================================== */

USE master;
GO

IF DB_ID('ReparaTechDB') IS NULL
    CREATE DATABASE ReparaTechDB;
GO

USE ReparaTechDB;
GO

/* Eliminar en orden inverso de dependencias */
DROP TABLE IF EXISTS Historial_Ordenes;
DROP TABLE IF EXISTS Detalle_Compra;
DROP TABLE IF EXISTS Ordenes_Compra;
DROP TABLE IF EXISTS Pagos;
DROP TABLE IF EXISTS Detalle_Orden_Repuestos;
DROP TABLE IF EXISTS Detalle_Orden_Servicios;
DROP TABLE IF EXISTS Ordenes_Servicio;
DROP TABLE IF EXISTS Proveedores;
DROP TABLE IF EXISTS Inventario;
DROP TABLE IF EXISTS Servicios;
DROP TABLE IF EXISTS Equipos;
DROP TABLE IF EXISTS Clientes;
DROP TABLE IF EXISTS Usuarios;
GO

/* 1. USUARIOS */
CREATE TABLE Usuarios (
                          ID_Usuario  INT PRIMARY KEY IDENTITY(1,1),
                          Nombre      VARCHAR(100) NOT NULL,
                          Usuario     VARCHAR(50)  UNIQUE NOT NULL,
                          Pass_Hash   VARCHAR(255) NOT NULL,
                          Tipo_Usuario VARCHAR(30) NOT NULL
                          Estado VARCHAR(20) NOT NULL
);
GO

/* 2. CLIENTES — CORREGIDO: agregada columna Direccion */
CREATE TABLE Clientes (
                          ID_Cliente INT PRIMARY KEY IDENTITY(1,1),
                          Nombre     VARCHAR(100) NOT NULL,
                          Telefono   VARCHAR(15),
                          Correo     VARCHAR(100),
                          Direccion  VARCHAR(200)         -- NUEVO: requerida por ClientesController y NuevoClienteController
);
GO

/* 3. EQUIPOS */
CREATE TABLE Equipos (
                         ID_Equipo    INT PRIMARY KEY IDENTITY(1,1),
                         ID_Cliente   INT NOT NULL,
                         Tipo         VARCHAR(30),
                         Marca        VARCHAR(50),
                         Modelo       VARCHAR(50),
                         No_Serie_IMEI VARCHAR(50),
                         FOREIGN KEY (ID_Cliente) REFERENCES Clientes(ID_Cliente)
);
GO

/* 4. SERVICIOS */
CREATE TABLE Servicios (
                           ID_Servicio INT PRIMARY KEY IDENTITY(1,1),
                           Nombre      VARCHAR(100)   NOT NULL,
                           Precio_Base DECIMAL(10,2)  NOT NULL
);
GO

/* 5. INVENTARIO — CORREGIDO: agregadas columnas SKU, Stock_Minimo, Costo_Unitario, Ubicacion */
CREATE TABLE Inventario (
                            ID_Repuesto  INT PRIMARY KEY IDENTITY(1,1),
                            Nombre_Pieza VARCHAR(100) NOT NULL,
                            SKU          VARCHAR(50),             -- NUEVO: requerido por Repuesto.java y EditarRepuestoController
                            Categoria    VARCHAR(50),
                            Marca        VARCHAR(50),
                            Stock_Actual  INT          DEFAULT 0,
                            Stock_Minimo  INT          DEFAULT 0, -- NUEVO: requerido por logica de alertas de inventario
                            Costo_Unitario DECIMAL(10,2),         -- NUEVO: requerido por calculo de valor de inventario
                            Precio_Venta  DECIMAL(10,2),
                            Ubicacion    VARCHAR(100)             -- NUEVO: requerido por EditarRepuestoController
);
GO

/* 6. PROVEEDORES */
CREATE TABLE Proveedores (
                             ID_Proveedor INT PRIMARY KEY IDENTITY(1,1),
                             Nombre       VARCHAR(100) NOT NULL,
                             Telefono     VARCHAR(15),
                             Correo       VARCHAR(100)
);
GO

/* 7. ORDENES DE SERVICIO */
CREATE TABLE Ordenes_Servicio (
                                  ID_Orden      INT PRIMARY KEY IDENTITY(1,1),
                                  ID_Equipo     INT NOT NULL,
                                  ID_Usuario    INT NOT NULL,
                                  Fecha_Ingreso DATETIME     DEFAULT GETDATE(),
                                  Fecha_Entrega DATE,
                                  Estado        VARCHAR(30),
                                  Diagnostico   VARCHAR(MAX),
    Observaciones VARCHAR(MAX),
    Foto_Antes    VARCHAR(255),
    Foto_Despues  VARCHAR(255),
    Costo_Mano_Obra DECIMAL(10,2) DEFAULT 0,
    Total         DECIMAL(10,2)   DEFAULT 0,
    Folio         VARCHAR(30),
    FOREIGN KEY (ID_Equipo)   REFERENCES Equipos(ID_Equipo),
    FOREIGN KEY (ID_Usuario)  REFERENCES Usuarios(ID_Usuario)
);
GO

/* 8. HISTORIAL DE ORDENES — NUEVO: tabla completamente faltante en el script original */
CREATE TABLE Historial_Ordenes (
                                   ID_Historial   INT PRIMARY KEY IDENTITY(1,1),
                                   ID_Orden       INT NOT NULL,
                                   Estado_Anterior VARCHAR(30),
                                   Estado_Nuevo   VARCHAR(30)  NOT NULL,
                                   Nota           VARCHAR(500),
                                   Fecha          DATETIME     DEFAULT GETDATE(),
                                   FOREIGN KEY (ID_Orden) REFERENCES Ordenes_Servicio(ID_Orden)
);
GO

/* 9. DETALLE ORDEN SERVICIOS */
CREATE TABLE Detalle_Orden_Servicios (
                                         ID_Orden    INT NOT NULL,
                                         ID_Servicio INT NOT NULL,
                                         Cantidad    INT          DEFAULT 1,
                                         Precio      DECIMAL(10,2),
                                         Observacion VARCHAR(100),
                                         PRIMARY KEY (ID_Orden, ID_Servicio),
                                         FOREIGN KEY (ID_Orden)    REFERENCES Ordenes_Servicio(ID_Orden),
                                         FOREIGN KEY (ID_Servicio) REFERENCES Servicios(ID_Servicio)
);
GO

/* 10. DETALLE ORDEN REPUESTOS */
CREATE TABLE Detalle_Orden_Repuestos (
                                         ID_Orden    INT NOT NULL,
                                         ID_Repuesto INT NOT NULL,
                                         Cantidad    INT          DEFAULT 1,
                                         Precio      DECIMAL(10,2),
                                         PRIMARY KEY (ID_Orden, ID_Repuesto),
                                         FOREIGN KEY (ID_Orden)    REFERENCES Ordenes_Servicio(ID_Orden),
                                         FOREIGN KEY (ID_Repuesto) REFERENCES Inventario(ID_Repuesto)
);
GO

/* 11. PAGOS */
CREATE TABLE Pagos (
                       ID_Pago  INT PRIMARY KEY IDENTITY(1,1),
                       ID_Orden INT NOT NULL,
                       Monto    DECIMAL(10,2),
                       Metodo   VARCHAR(30),
                       Tipo     VARCHAR(20),
                       Fecha    DATETIME DEFAULT GETDATE(),
                       FOREIGN KEY (ID_Orden) REFERENCES Ordenes_Servicio(ID_Orden)
);
GO

/* 12. ORDENES DE COMPRA — CORREGIDO: agregada columna FechaEsperada */
CREATE TABLE Ordenes_Compra (
                                ID_Compra     INT PRIMARY KEY IDENTITY(1,1),
                                ID_Proveedor  INT NOT NULL,
                                Fecha_Pedido  DATETIME DEFAULT GETDATE(),
                                FechaEsperada DATE,         -- NUEVO: requerida por ComprasController y NuevaCompraController
                                Fecha_Recibida DATETIME DEFAULT GETDATE()
                                Estado        VARCHAR(30),
                                Total         DECIMAL(10,2),
                                FOREIGN KEY (ID_Proveedor) REFERENCES Proveedores(ID_Proveedor)
);
GO

/* 13. DETALLE COMPRA */
CREATE TABLE Detalle_Compra (
                                ID_Compra   INT NOT NULL,
                                ID_Repuesto INT NOT NULL,
                                Cantidad    INT          DEFAULT 1,
                                Subtotal    DECIMAL(10,2),
                                PRIMARY KEY (ID_Compra, ID_Repuesto),
                                FOREIGN KEY (ID_Compra)   REFERENCES Ordenes_Compra(ID_Compra),
                                FOREIGN KEY (ID_Repuesto) REFERENCES Inventario(ID_Repuesto)
);
GO

/* === DATOS INICIALES (Usuario admin por defecto) === */
INSERT INTO Usuarios (Nombre, Usuario, Pass_Hash, Tipo_Usuario)
VALUES ('Administrador', 'admin', 'CAMBIAR_POR_HASH_REAL', 'Administrador');
GO

PRINT 'ReparaTechDB creada correctamente con todas las tablas.';
