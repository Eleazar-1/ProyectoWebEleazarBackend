-- Quién participa (comparte el coste) en cada gasto y en cada actividad.
-- Si un gasto/actividad no tiene filas aquí, se reparte entre todos los viajeros.
CREATE TABLE gasto_participante (
    id_gasto BIGINT NOT NULL,
    email VARCHAR(150) NOT NULL,
    CONSTRAINT fk_gasto_participante_gasto
        FOREIGN KEY (id_gasto) REFERENCES gasto (id) ON DELETE CASCADE
);

CREATE TABLE actividad_participante (
    id_actividad BIGINT NOT NULL,
    email VARCHAR(150) NOT NULL,
    CONSTRAINT fk_actividad_participante_actividad
        FOREIGN KEY (id_actividad) REFERENCES actividad (id) ON DELETE CASCADE
);
