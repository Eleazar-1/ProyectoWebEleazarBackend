-- Actividades del itinerario de un viaje.
CREATE TABLE actividad (
    id BIGSERIAL PRIMARY KEY,
    id_viaje BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    fecha DATE NOT NULL,
    hora VARCHAR(10),
    ubicacion VARCHAR(150),
    categoria VARCHAR(50),
    creado_por VARCHAR(150),

    CONSTRAINT fk_actividad_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE
);
