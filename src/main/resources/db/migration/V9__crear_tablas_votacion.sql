-- Votaciones: una propuesta de actividad que los viajeros votan a favor o en contra.
CREATE TABLE votacion (
    id BIGSERIAL PRIMARY KEY,
    id_viaje BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    fecha DATE NOT NULL,
    hora VARCHAR(10),
    ubicacion VARCHAR(150),
    categoria VARCHAR(50),
    coste NUMERIC(10, 2) NOT NULL DEFAULT 0,
    creado_por VARCHAR(150),

    CONSTRAINT fk_votacion_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE
);

-- Voto de un usuario a una votación (a favor o en contra). Un voto por usuario y votación.
CREATE TABLE voto (
    id BIGSERIAL PRIMARY KEY,
    id_votacion BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    a_favor BOOLEAN NOT NULL,

    CONSTRAINT uk_voto UNIQUE (id_votacion, id_usuario),

    CONSTRAINT fk_voto_votacion
        FOREIGN KEY (id_votacion)
        REFERENCES votacion (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_voto_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario (id)
        ON DELETE CASCADE
);
