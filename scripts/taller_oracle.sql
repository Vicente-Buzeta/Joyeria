BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE joya CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE cliente CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE tipo_joya CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

CREATE TABLE tipo_joya (
    id_tipo      NUMBER(2)     NOT NULL,
    descripcion  VARCHAR2(30)  NOT NULL,
    CONSTRAINT pk_tipo_joya PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_joya_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    rut              VARCHAR2(10)  NOT NULL,
    nombre_completo  VARCHAR2(80)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_nombre CHECK (LENGTH(nombre_completo) >= 3),
    CONSTRAINT ck_cliente_telefono CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
);

CREATE TABLE joya (
    codigo           VARCHAR2(8)   NOT NULL,
    id_tipo          NUMBER(2)     NOT NULL,
    rut_cliente      VARCHAR2(10)  NOT NULL,
    material_base    VARCHAR2(20)  NOT NULL,
    peso_gramos      NUMBER(4,1)   NOT NULL,
    estado           VARCHAR2(20)  NOT NULL,
    talla            NUMBER(2)     NULL,
    tipo_engaste     VARCHAR2(20)  NULL,
    largo_cm         NUMBER(3)     NULL,
    tipo_cierre      VARCHAR2(20)  NULL,
    tipo_maquinaria  VARCHAR2(20)  NULL,
    resistencia_atm  NUMBER(2)     NULL,
    CONSTRAINT pk_joya PRIMARY KEY (codigo),
    CONSTRAINT fk_joya_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_joya (id_tipo),
    CONSTRAINT fk_joya_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_joya_codigo CHECK (REGEXP_LIKE(codigo, '^JOY-[0-9]{4}$')),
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
COMMIT;
