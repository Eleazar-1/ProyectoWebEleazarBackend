DROP TABLE USUARIO;

CREATE TABLE "USUARIO" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "nombre" VARCHAR(100) NOT NULL,
    "email" VARCHAR(150) NOT NULL UNIQUE,
    "password" VARCHAR(255) NOT NULL,
    "avatar" VARCHAR(255),
    "fecha_registro" DATETIME NOT NULL
);

DROP TABLE VIAJE;
CREATE TABLE "VIAJE" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "nombre" VARCHAR(100) NOT NULL,
    "destino" VARCHAR(150) NOT NULL,
    "fecha_inicio" DATETIME NOT NULL,
    "fecha_fin" DATETIME NOT NULL,
    "presupuesto" DECIMAL(10,2) NOT NULL,
    "creador_id" BIGINT NOT NULL,

    CONSTRAINT "fk_viaje_usuario"
        FOREIGN KEY ("creador_id")
        REFERENCES "USUARIO"("id")
        ON DELETE CASCADE
);