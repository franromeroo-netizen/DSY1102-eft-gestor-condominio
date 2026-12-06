DROP DATABASE IF EXISTS condominio;
CREATE DATABASE condominio CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE condominio;

-- ---------------------------------------------------------------------
-- Catálogo de tipos de residente (igual que tipo_maquina en el proyecto del profesor)
-- ---------------------------------------------------------------------
CREATE TABLE tipo_persona (
    id_tipo      INT         NOT NULL,
    descripcion  VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_persona PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_persona_descripcion UNIQUE (descripcion)
);

-- ---------------------------------------------------------------------
-- Departamentos (clase Departamento: numero, piso). 10 pisos x 4 = 40 filas.
-- ---------------------------------------------------------------------
CREATE TABLE departamento (
    numero  INT NOT NULL,
    piso    INT NOT NULL,
    CONSTRAINT pk_departamento PRIMARY KEY (numero),
    CONSTRAINT ck_departamento_piso CHECK (piso BETWEEN 1 AND 10),
    -- el número debe cuadrar con el piso y terminar en 01, 02, 03 o 04
    CONSTRAINT ck_departamento_numero CHECK (numero DIV 100 = piso AND numero MOD 100 BETWEEN 1 AND 4)
);

-- ---------------------------------------------------------------------
-- Residentes (clase Persona con Propietario y Arrendatario)
-- El tipo se guarda en id_tipo (1 = Propietario, 2 = Arrendatario).
-- ---------------------------------------------------------------------
CREATE TABLE persona (
    run                  VARCHAR(10)   NOT NULL,
    id_tipo              INT           NOT NULL,
    nombre               VARCHAR(50)   NOT NULL,
    apellido             VARCHAR(50)   NOT NULL,
    correo               VARCHAR(100)  NOT NULL,
    numero_contacto      INT           NOT NULL,
    numero_departamento  INT           NOT NULL,
    multas_acumuladas    DECIMAL(12,2) NOT NULL DEFAULT 0,

    -- PK: un RUT no se repite -> un residente tiene solo un departamento
    CONSTRAINT pk_persona PRIMARY KEY (run),

    -- UNIQUE: un departamento no se repite -> un departamento tiene solo un residente
    CONSTRAINT uq_persona_departamento UNIQUE (numero_departamento),

    CONSTRAINT fk_persona_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_persona (id_tipo),
    CONSTRAINT fk_persona_departamento FOREIGN KEY (numero_departamento) REFERENCES departamento (numero),

    CONSTRAINT ck_persona_run CHECK (run REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_persona_multas CHECK (multas_acumuladas >= 0)
);

-- ---------------------------------------------------------------------
-- Período de alojamiento (solo los arrendatarios tienen una fila aquí).
-- Se separa de persona para no tener columnas vacías en los propietarios.
-- Relación 1 a 1 con persona: la PK es a la vez FK. Si se elimina la persona,
-- su período se elimina solo (ON DELETE CASCADE).
-- ---------------------------------------------------------------------
CREATE TABLE arriendo (
    run           VARCHAR(10) NOT NULL,
    fecha_inicio  DATE        NOT NULL,
    fecha_fin     DATE        NOT NULL,

    CONSTRAINT pk_arriendo PRIMARY KEY (run),
    CONSTRAINT fk_arriendo_persona FOREIGN KEY (run) REFERENCES persona (run) ON DELETE CASCADE,
    CONSTRAINT ck_arriendo_fechas CHECK (fecha_fin > fecha_inicio)
);

-- ---------------------------------------------------------------------
-- Datos iniciales
-- ---------------------------------------------------------------------
INSERT INTO tipo_persona (id_tipo, descripcion) VALUES (1, 'Propietario');
INSERT INTO tipo_persona (id_tipo, descripcion) VALUES (2, 'Arrendatario');

INSERT INTO departamento (numero, piso) VALUES
    (101, 1), (102, 1), (103, 1), (104, 1),
    (201, 2), (202, 2), (203, 2), (204, 2),
    (301, 3), (302, 3), (303, 3), (304, 3),
    (401, 4), (402, 4), (403, 4), (404, 4),
    (501, 5), (502, 5), (503, 5), (504, 5),
    (601, 6), (602, 6), (603, 6), (604, 6),
    (701, 7), (702, 7), (703, 7), (704, 7),
    (801, 8), (802, 8), (803, 8), (804, 8),
    (901, 9), (902, 9), (903, 9), (904, 9),
    (1001, 10), (1002, 10), (1003, 10), (1004, 10);