-- Coste de una actividad (0 si es gratuita). Se suma a los gastos del viaje.
ALTER TABLE actividad
    ADD COLUMN coste NUMERIC(10, 2) NOT NULL DEFAULT 0;
