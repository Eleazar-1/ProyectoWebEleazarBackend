CREATE TABLE viaje_participante (
    id_viaje INTEGER NOT NULL,
    id_usuario INTEGER NOT NULL,

    CONSTRAINT pk_viaje_participante 
        PRIMARY KEY (id_viaje, id_usuario),

    CONSTRAINT fk_viaje_participante_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_viaje_participante_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario (id)
        ON DELETE CASCADE
);