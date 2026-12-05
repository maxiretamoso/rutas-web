INSERT INTO ciudad (id, nombre, provincia) VALUES
    (1, 'Concordia', 'Entre Ríos'), (2, 'Rosario', 'Santa Fe'),
    (3, 'Paraná', 'Entre Ríos'), (4, 'Córdoba', 'Córdoba'),
    (5, 'Resistencia', 'Chaco');
INSERT INTO vehiculo (id, patente, tipo, capacidad) VALUES
    (1, 'RW100CD', 'COLECTIVO', 52), (2, 'RW208EF', 'COLECTIVO', 46), (3, 'RW330GH', 'MINIBUS', 18);
INSERT INTO chofer (id, nombre, licencia) VALUES
    (1, 'Lucía Paredes', 'DEMO-01'), (2, 'Tomás Cabrera', 'DEMO-02'), (3, 'Inés Varela', 'DEMO-03');
INSERT INTO habilitacion (chofer_id, tipo, vigente_hasta) VALUES
    (1, 'COLECTIVO', current_date + 260), (2, 'MINIBUS', current_date + 120),
    (3, 'COLECTIVO', current_date + 80), (3, 'MINIBUS', current_date + 80);
INSERT INTO viaje (id, origen_id, destino_id, salida, llegada, vehiculo_id, chofer_id, estado) VALUES
    (1, 1, 2, current_date + interval '1 day 8 hours', current_date + interval '1 day 13 hours', 1, 1, 'PROGRAMADO'),
    (2, 3, 1, current_date + interval '1 day 9 hours', current_date + interval '1 day 12 hours', 3, 2, 'PROGRAMADO'),
    (3, 1, 4, current_date + interval '2 days 10 hours', current_date + interval '2 days 17 hours', null, null, 'PLANIFICADO'),
    (4, 1, 5, current_date - interval '1 day' + interval '7 hours', current_date - interval '1 day' + interval '15 hours', 2, 3, 'REALIZADO'),
    (5, 2, 1, current_date - interval '3 days' + interval '10 hours', current_date - interval '3 days' + interval '15 hours', 1, 1, 'REALIZADO'),
    (6, 1, 3, current_date + interval '3 days 9 hours', current_date + interval '3 days 12 hours', null, null, 'CANCELADO');
SELECT setval(pg_get_serial_sequence('ciudad','id'), (SELECT max(id) FROM ciudad));
SELECT setval(pg_get_serial_sequence('vehiculo','id'), (SELECT max(id) FROM vehiculo));
SELECT setval(pg_get_serial_sequence('chofer','id'), (SELECT max(id) FROM chofer));
SELECT setval(pg_get_serial_sequence('viaje','id'), (SELECT max(id) FROM viaje));
