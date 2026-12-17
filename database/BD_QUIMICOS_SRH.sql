USE master;
GO
IF DB_ID('BD_QUIMICOS_SRH') IS NOT NULL
BEGIN
    ALTER DATABASE BD_QUIMICOS_SRH SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE BD_QUIMICOS_SRH;
END
GO
CREATE DATABASE BD_QUIMICOS_SRH;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'user_quimicos')
    CREATE LOGIN user_quimicos WITH PASSWORD = 'Quimicos2026', CHECK_POLICY = OFF, DEFAULT_DATABASE = BD_QUIMICOS_SRH;
GO
USE BD_QUIMICOS_SRH;
GO
CREATE USER user_quimicos FOR LOGIN user_quimicos;
ALTER ROLE db_owner ADD MEMBER user_quimicos;
GO

CREATE TABLE usuario (
    id_usuario INT IDENTITY(1,1) PRIMARY KEY,
    username   VARCHAR(30)  NOT NULL CONSTRAINT uq_usuario_username UNIQUE,
    password   VARCHAR(100) NOT NULL,
    nombres    VARCHAR(100) NOT NULL,
    rol        VARCHAR(15)  NOT NULL,
    activo     BIT          NOT NULL CONSTRAINT df_usuario_activo DEFAULT 1,
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('SISTEMAS', 'LOGISTICA', 'PLANTA', 'OPERATIVO'))
);

CREATE TABLE operario (
    id_operario INT IDENTITY(1,1) PRIMARY KEY,
    dni         CHAR(8)      NOT NULL CONSTRAINT uq_operario_dni UNIQUE,
    nombres     VARCHAR(100) NOT NULL,
    activo      BIT          NOT NULL CONSTRAINT df_operario_activo DEFAULT 1
);

CREATE TABLE quimico (
    id_quimico       INT IDENTITY(1,1) PRIMARY KEY,
    codigo           VARCHAR(10)   NOT NULL CONSTRAINT uq_quimico_codigo UNIQUE,
    nombre           VARCHAR(80)   NOT NULL,
    marca            VARCHAR(50)   NOT NULL,
    litros_por_galon DECIMAL(8,2)  NOT NULL,
    kg_por_galon     DECIMAL(8,2)  NOT NULL,
    stock_kg         DECIMAL(10,2) NOT NULL CONSTRAINT df_quimico_stock DEFAULT 0,
    stock_minimo_kg  DECIMAL(10,2) NOT NULL,
    lead_time_dias   INT           NOT NULL CONSTRAINT df_quimico_lead DEFAULT 7,
    CONSTRAINT ck_quimico_stock CHECK (stock_kg >= 0),
    CONSTRAINT ck_quimico_kg CHECK (kg_por_galon > 0)
);

CREATE TABLE ingreso (
    id_ingreso  INT IDENTITY(1,1) PRIMARY KEY,
    numero_guia VARCHAR(20)  NOT NULL,
    fecha_hora  DATETIME2(0) NOT NULL CONSTRAINT df_ingreso_fecha DEFAULT SYSDATETIME(),
    id_usuario  INT          NOT NULL,
    observacion VARCHAR(200) NULL,
    CONSTRAINT fk_ingreso_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);

CREATE TABLE ingreso_detalle (
    id_detalle INT IDENTITY(1,1) PRIMARY KEY,
    id_ingreso INT           NOT NULL,
    id_quimico INT           NOT NULL,
    galones    INT           NOT NULL,
    kg         DECIMAL(10,2) NOT NULL,
    CONSTRAINT ck_detalle_galones CHECK (galones > 0),
    CONSTRAINT fk_detalle_ingreso FOREIGN KEY (id_ingreso) REFERENCES ingreso (id_ingreso),
    CONSTRAINT fk_detalle_quimico FOREIGN KEY (id_quimico) REFERENCES quimico (id_quimico)
);

CREATE TABLE consumo (
    id_consumo  INT IDENTITY(1,1) PRIMARY KEY,
    fecha_hora  DATETIME2(0)  NOT NULL CONSTRAINT df_consumo_fecha DEFAULT SYSDATETIME(),
    turno       VARCHAR(10)   NOT NULL,
    id_quimico  INT           NOT NULL,
    id_operario INT           NOT NULL,
    kg          DECIMAL(10,2) NOT NULL,
    CONSTRAINT ck_consumo_turno CHECK (turno IN ('MANANA', 'TARDE', 'NOCHE')),
    CONSTRAINT ck_consumo_kg CHECK (kg > 0),
    CONSTRAINT fk_consumo_quimico  FOREIGN KEY (id_quimico)  REFERENCES quimico (id_quimico),
    CONSTRAINT fk_consumo_operario FOREIGN KEY (id_operario) REFERENCES operario (id_operario)
);

CREATE TABLE historial (
    id_historial INT IDENTITY(1,1) PRIMARY KEY,
    fecha_hora   DATETIME2(0) NOT NULL CONSTRAINT df_historial_fecha DEFAULT SYSDATETIME(),
    id_usuario   INT          NOT NULL,
    modulo       VARCHAR(10)  NOT NULL,
    accion       VARCHAR(10)  NOT NULL,
    id_registro  INT          NOT NULL,
    detalle      VARCHAR(500) NOT NULL,
    CONSTRAINT ck_historial_modulo CHECK (modulo IN ('INGRESO', 'CONSUMO')),
    CONSTRAINT ck_historial_accion CHECK (accion IN ('EDITO', 'ELIMINO')),
    CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);
GO

INSERT INTO usuario (username, password, nombres, rol) VALUES
('sistemas',  '$2a$10$50Jv1SemwUVFJRbVGGKBrOOU4bWniGVLHovS0VZ48RPvHj8QtCBAC',  'Giovanni Pimentel', 'SISTEMAS'),
('logistica', '$2a$10$GjVPnFTLVBAEJDy3XP656esS/4dZPYdybE1X4RIE9u/tpKVq/SBaW', 'Rosa Medina Paz',   'LOGISTICA'),
('planta',    '$2a$10$CkKUDjqBrmgDo1kpkcGyFOJj/8TVddH1hQFaKU/KEmPo9ZIn9ZUDG',    'Carlos Ruiz Soto',  'PLANTA'),
('lavanderia', '$2a$10$lGr.KzEL0QBGJijio/SgaelR4Q9Rw90Wdk08lnTjNAdgBurplqF.S', 'Lavandería SRH',    'OPERATIVO');

INSERT INTO operario (dni, nombres) VALUES
('40112233', 'Luis Quispe Mamani'),
('41223344', 'Pedro Huaman Flores'),
('42334455', 'Jorge Salazar Rojas'),
('72613276', 'Giovanni Pimentel Lugo');

INSERT INTO quimico (codigo, nombre, marca, litros_por_galon, kg_por_galon, stock_minimo_kg, lead_time_dias) VALUES
('PER-01', 'Peróxido de Hidrógeno',       'Neodeter', 30, 34, 30, 7),
('ALC-01', 'Alcalino Neoalkadeter',       'Neodeter', 20, 25, 20, 7),
('HIP-01', 'Hipoclorito de sodio 7.5%',   'Neodeter', 20, 22, 20, 7),
('DET-01', 'Detergente Determatic BR-20', 'Neodeter', 20, 21, 30, 7);
GO

DECLARE @hoy DATETIME2(0) = CAST(CAST(SYSDATETIME() AS DATE) AS DATETIME2(0));

INSERT INTO ingreso (numero_guia, fecha_hora, id_usuario, observacion) VALUES
('G001-000451', DATEADD(HOUR, 10, DATEADD(DAY, -30, @hoy)), 2, 'Pedido mensual');

INSERT INTO ingreso_detalle (id_ingreso, id_quimico, galones, kg)
SELECT 1, q.id_quimico, g.galones, g.galones * q.kg_por_galon
FROM quimico q
JOIN (VALUES (1, 8), (2, 8), (3, 8), (4, 9)) AS g (id_quimico, galones) ON g.id_quimico = q.id_quimico;

DECLARE @dia INT = 29;
WHILE @dia >= 1
BEGIN
    INSERT INTO consumo (fecha_hora, turno, id_quimico, id_operario, kg)
    SELECT DATEADD(MINUTE, t.minuto, DATEADD(DAY, -@dia, @hoy)),
           t.turno,
           q.id_quimico,
           t.id_operario,
           ROUND(b.base * t.factor + ((@dia * 7 + q.id_quimico * 3 + t.id_operario) % 5) * 0.2 - 0.4, 1)
    FROM quimico q
    JOIN (VALUES (1, 2.0), (2, 1.3), (3, 1.7), (4, 1.9)) AS b (id_quimico, base) ON b.id_quimico = q.id_quimico
    CROSS JOIN (VALUES ('MANANA', 825, 1, 1.3), ('TARDE', 1305, 2, 1.0), ('NOCHE', 345, 3, 0.7)) AS t (turno, minuto, id_operario, factor);
    SET @dia = @dia - 1;
END

UPDATE q
SET stock_kg = ISNULL((SELECT SUM(d.kg) FROM ingreso_detalle d WHERE d.id_quimico = q.id_quimico), 0)
             - ISNULL((SELECT SUM(c.kg) FROM consumo c WHERE c.id_quimico = q.id_quimico), 0)
FROM quimico q;
GO

SELECT codigo, nombre, stock_kg, stock_minimo_kg FROM quimico;
GO
