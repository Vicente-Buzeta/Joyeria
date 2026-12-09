DROP DATABASE IF EXISTS taller_aurum_plata;
CREATE DATABASE taller_aurum_plata CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE taller_aurum_plata;

CREATE TABLE tipo_joya (
                           id_tipo      INT          NOT NULL,
                           descripcion  VARCHAR(30)  NOT NULL,
                           CONSTRAINT pk_tipo_joya PRIMARY KEY (id_tipo),
                           CONSTRAINT uq_tipo_joya_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
                         rut              VARCHAR(10)  NOT NULL,
                         nombre_completo  VARCHAR(80)  NOT NULL,
                         telefono         CHAR(9)      NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut),
                         CONSTRAINT ck_cliente_nombre CHECK (CHAR_LENGTH(nombre_completo) >= 3),
                         CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE joya (
                      codigo           VARCHAR(8)    NOT NULL,
                      id_tipo          INT           NOT NULL,
                      rut_cliente      VARCHAR(10)   NOT NULL,
                      material_base    VARCHAR(20)   NOT NULL,
                      peso_gramos      DECIMAL(4,1)  NOT NULL,
                      estado           VARCHAR(20)   NOT NULL,
                      talla            INT           NULL,
                      tipo_engaste     VARCHAR(20)   NULL,
                      largo_cm         INT           NULL,
                      tipo_cierre      VARCHAR(20)   NULL,
                      tipo_maquinaria  VARCHAR(20)   NULL,
                      resistencia_atm  INT           NULL,
                      CONSTRAINT pk_joya PRIMARY KEY (codigo),
                      CONSTRAINT fk_joya_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_joya (id_tipo),
                      CONSTRAINT fk_joya_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                      CONSTRAINT ck_joya_codigo CHECK (codigo REGEXP '^JOY-[0-9]{4}$'),
                      CONSTRAINT ck_joya_material CHECK (material_base IN ('Oro 18k', 'Plata 925', 'Platino')),
                      CONSTRAINT ck_joya_peso CHECK (peso_gramos BETWEEN 0.5 AND 500.0),
                      CONSTRAINT ck_joya_estado CHECK (estado IN ('Recibida', 'En taller', 'Control de calidad', 'Entregada')),
                      CONSTRAINT ck_joya_talla CHECK (talla BETWEEN 4 AND 15),
                      CONSTRAINT ck_joya_engaste CHECK (tipo_engaste IN ('Sin piedra', 'Solitario', 'Pavé', 'Bisel')),
                      CONSTRAINT ck_joya_largo CHECK (largo_cm BETWEEN 35 AND 90),
                      CONSTRAINT ck_joya_cierre CHECK (tipo_cierre IN ('Mosquetón', 'Reasa', 'Caja', 'Imán')),
                      CONSTRAINT ck_joya_maquinaria CHECK (tipo_maquinaria IN ('Cuarzo', 'Automático', 'Cuerda manual')),
                      CONSTRAINT ck_joya_resistencia CHECK (resistencia_atm BETWEEN 0 AND 30)
);

INSERT INTO tipo_joya (id_tipo, descripcion) VALUES (1, 'Anillo');
INSERT INTO tipo_joya (id_tipo, descripcion) VALUES (2, 'Collar');
INSERT INTO tipo_joya (id_tipo, descripcion) VALUES (3, 'Reloj');
