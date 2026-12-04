-- Usuarios del sistema. El correo es único porque identifica la cuenta.
-- La contraseña se guarda cifrada con BCrypt, que produce 60 caracteres.

CREATE TABLE usuario (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(150) NOT NULL,
    correo         VARCHAR(150) NOT NULL,
    password       VARCHAR(100) NOT NULL,
    rol            VARCHAR(20)  NOT NULL,
    fecha_registro DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_correo UNIQUE (correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
