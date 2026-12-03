-- Códigos de verificación de email pendientes (para el registro de cuentas nuevas).
CREATE TABLE verificacion (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    codigo VARCHAR(6) NOT NULL,
    expira TIMESTAMP NOT NULL
);
