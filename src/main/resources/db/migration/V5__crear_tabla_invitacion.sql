-- Invitaciones pendientes de un usuario a un viaje.
-- Una invitación aceptada se convierte en fila de viaje_participante y se borra de aquí;
-- una invitación denegada simplemente se borra. Por eso esta tabla solo contiene pendientes.
CREATE TABLE invitacion (
    id BIGSERIAL PRIMARY KEY,
    id_viaje BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT uk_invitacion UNIQUE (id_viaje, id_usuario),

    CONSTRAINT fk_invitacion_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_invitacion_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario (id)
        ON DELETE CASCADE
);
