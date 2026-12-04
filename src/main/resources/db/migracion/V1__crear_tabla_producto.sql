-- Tabla principal del catálogo.
-- Hibernate no crea tablas (ddl-auto=validate): esta migración es la que
-- define la estructura, y la entidad Producto debe calzar exactamente con ella.

CREATE TABLE producto (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    titulo          VARCHAR(150) NOT NULL,
    descripcion     TEXT         NOT NULL,
    precio          INT          NOT NULL,
    precio_anterior INT          NULL,
    categoria       VARCHAR(20)  NOT NULL,
    marca           VARCHAR(80)  NOT NULL,
    anio            INT          NOT NULL,
    imagen          VARCHAR(255) NOT NULL,
    estado          VARCHAR(20)  NOT NULL,
    stock           INT          NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Las especificaciones técnicas son varias por producto, así que van en
-- su propia tabla. La columna orden conserva el orden en que se muestran.
CREATE TABLE producto_spec (
    producto_id BIGINT       NOT NULL,
    orden       INT          NOT NULL,
    spec        VARCHAR(200) NOT NULL,
    PRIMARY KEY (producto_id, orden),
    CONSTRAINT fk_spec_producto
        FOREIGN KEY (producto_id) REFERENCES producto (id)
        ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Índice para acelerar el filtro por categoría del catálogo.
CREATE INDEX idx_producto_categoria ON producto (categoria);
