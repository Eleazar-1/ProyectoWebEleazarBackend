-- Gastos de un viaje.
CREATE TABLE gasto (
    id BIGSERIAL PRIMARY KEY,
    id_viaje BIGINT NOT NULL,
    concepto VARCHAR(150) NOT NULL,
    cantidad NUMERIC(10, 2) NOT NULL,
    categoria VARCHAR(50),
    fecha DATE NOT NULL,
    pagado_por VARCHAR(150),

    CONSTRAINT fk_gasto_viaje
        FOREIGN KEY (id_viaje)
        REFERENCES viaje (id)
        ON DELETE CASCADE
);
