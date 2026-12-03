-- Rol de cada participante en un viaje: EDITOR (modifica todo salvo borrar el viaje) o VOTANTE (ver + votar).
-- El creador del viaje es siempre ORGANIZADOR (no se guarda aquí).
CREATE TABLE permiso (
    id BIGSERIAL PRIMARY KEY,
    id_viaje BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'VOTANTE',

    CONSTRAINT uk_permiso UNIQUE (id_viaje, id_usuario),

    CONSTRAINT fk_permiso_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_permiso_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario (id)
        ON DELETE CASCADE
);
