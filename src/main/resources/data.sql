-- src/main/resources/data.sql

-- Insertar datos en la tabla organizadores
INSERT INTO organizadores (id, nombre, email) VALUES
(1, 'Organizador 1', 'organizador1@example.com'),
(2, 'Organizador 2', 'organizador2@example.com');

-- Insertar datos en la tabla participantes
INSERT INTO participantes (id, nombre, email) VALUES
(1, 'Participante 1', 'participante1@example.com'),
(2, 'Participante 2', 'participante2@example.com');

-- Insertar datos en la tabla eventos
INSERT INTO eventos (id, nombre, fecha, organizador_id) VALUES
(1, 'Evento 1', '2023-12-01', 1),
(2, 'Evento 2', '2023-12-15', 2);

-- Insertar datos en la tabla participantes_eventos (relación muchos a muchos)
INSERT INTO participantes_eventos (evento_id, participante_id) VALUES
(1, 1),
(1, 2),
(2, 1);