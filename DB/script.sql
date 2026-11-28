CREATE EXTENSION IF NOT EXISTS pgcrypto;

DROP TABLE IF EXISTS public.reporte CASCADE;
DROP TABLE IF EXISTS public.auditoria CASCADE;
DROP TABLE IF EXISTS public.disponibilidad CASCADE;
DROP TABLE IF EXISTS public.participacion CASCADE;
DROP TABLE IF EXISTS public.actividad CASCADE;
DROP TABLE IF EXISTS public.jugador CASCADE;
DROP TABLE IF EXISTS public.organizador CASCADE;
DROP TABLE IF EXISTS public.ubicacion CASCADE;
DROP TABLE IF EXISTS public.deporte CASCADE;
DROP TABLE IF EXISTS public.usuario CASCADE;

CREATE TABLE public.usuario (
    usuario_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    fecha_registro TIMESTAMP NOT NULL,
    estado VARCHAR(20) NOT NULL
);

CREATE TABLE public.deporte (
    deporte_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(200)
);

CREATE TABLE public.ubicacion (
    ubicacion_id BIGSERIAL PRIMARY KEY,
    direccion VARCHAR(150) NOT NULL,
    distrito VARCHAR(60) NOT NULL,
    ciudad VARCHAR(60) NOT NULL,
    latitud NUMERIC(9,6),
    longitud NUMERIC(9,6)
);

CREATE TABLE public.jugador (
    usuario_id BIGINT PRIMARY KEY REFERENCES public.usuario(usuario_id),
    nivel VARCHAR(20),
    fecha_nacimiento DATE,
    distrito VARCHAR(60),
    deporte_id BIGINT REFERENCES public.deporte(deporte_id),
    estado VARCHAR(20)
);

CREATE TABLE public.organizador (
    usuario_id BIGINT PRIMARY KEY REFERENCES public.usuario(usuario_id),
    organizacion VARCHAR(100),
    telefono VARCHAR(15),
    estado VARCHAR(20)
);

CREATE TABLE public.actividad (
    actividad_id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(300),
    fecha_hora TIMESTAMP NOT NULL,
    cupos INTEGER NOT NULL,
    nivel VARCHAR(20),
    estado VARCHAR(20) NOT NULL,
    usuario_id BIGINT REFERENCES public.organizador(usuario_id),
    deporte_id BIGINT REFERENCES public.deporte(deporte_id),
    ubicacion_id BIGINT REFERENCES public.ubicacion(ubicacion_id)
);

CREATE TABLE public.participacion (
    usuario_id BIGINT NOT NULL REFERENCES public.jugador(usuario_id),
    actividad_id BIGINT NOT NULL REFERENCES public.actividad(actividad_id),
    fecha_inscripcion TIMESTAMP NOT NULL,
    estado VARCHAR(20) NOT NULL,
    PRIMARY KEY (usuario_id, actividad_id)
);

CREATE TABLE public.disponibilidad (
    disponibilidad_id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES public.jugador(usuario_id),
    dia_semana VARCHAR(10) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL
);

CREATE TABLE public.reporte (
    reporte_id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES public.usuario(usuario_id),
    tipo VARCHAR(20) NOT NULL,
    referencia_id BIGINT NOT NULL,
    motivo VARCHAR(50) NOT NULL,
    descripcion VARCHAR(500),
    fecha TIMESTAMP NOT NULL,
    estado VARCHAR(20) NOT NULL
);

CREATE TABLE public.auditoria (
    auditoria_id BIGSERIAL PRIMARY KEY,
    accion VARCHAR(50),
    tabla VARCHAR(50),
    registro_id INTEGER,
    fecha_hora TIMESTAMP,
    descripcion VARCHAR(300),
    estado VARCHAR(20),
    usuario_id BIGINT REFERENCES public.usuario(usuario_id)
);

INSERT INTO public.deporte (nombre, descripcion) VALUES
('Fútbol', 'Partidos de fútbol 5, 7 y 11'),
('Básquetbol', 'Partidos de básquet 3x3 y 5x5'),
('Tenis', 'Partidos de singles y dobles'),
('Vóley', 'Partidos de vóley de cancha y playa'),
('Running', 'Salidas grupales de running');

INSERT INTO public.ubicacion (direccion, distrito, ciudad, latitud, longitud) VALUES
('Complejo Deportivo Manuel Bonilla, Av. Del Ejército s/n', 'Miraflores', 'Lima', -12.115800, -77.045600),
('Parque El Olivar, Calle La República', 'San Isidro', 'Lima', -12.098200, -77.034800),
('Polideportivo Surco, Av. Caminos del Inca 1800', 'Santiago de Surco', 'Lima', -12.130300, -76.994800),
('Pentagonito, Av. Javier Prado Este s/n', 'San Borja', 'Lima', -12.090500, -76.996500),
('Club Deportivo La Molina, Av. La Molina 1200', 'La Molina', 'Lima', -12.083900, -76.947600),
('Campo de Marte, Av. de la Peruanidad', 'Jesús María', 'Lima', -12.070800, -77.043900),
('Malecón de Barranco, Bajada de Baños', 'Barranco', 'Lima', -12.148600, -77.023100),
('Losas deportivas de Lince, Av. Arequipa 2500', 'Lince', 'Lima', -12.085400, -77.034900);

INSERT INTO public.usuario (nombre, email, contrasena, rol, fecha_registro, estado) VALUES
('Club Deportivo Pichanga', 'organizador@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'ORGANIZADOR', NOW() - INTERVAL '60 days', 'Activo'),
('Academia Raqueta Lima', 'raqueta@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'ORGANIZADOR', NOW() - INTERVAL '50 days', 'Activo'),
('Runners Barranco', 'runners@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'ORGANIZADOR', NOW() - INTERVAL '45 days', 'Activo'),
('Kiara Ortiz', 'jugador@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '40 days', 'Activo'),
('Erika Rojas', 'erika@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '35 days', 'Activo'),
('Diego Torres', 'diego@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '30 days', 'Activo'),
('Lucía Ramírez', 'lucia@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '25 days', 'Activo'),
('Carlos Mendoza', 'carlos@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '20 days', 'Activo'),
('Valeria Quispe', 'valeria@sportmatch.pe', crypt('123456', gen_salt('bf', 10)), 'JUGADOR', NOW() - INTERVAL '15 days', 'Activo');

INSERT INTO public.organizador (usuario_id, organizacion, telefono, estado) VALUES
(1, 'Club Deportivo Pichanga', '987654321', 'Activo'),
(2, 'Academia Raqueta Lima', '976543210', 'Activo'),
(3, 'Runners Barranco', '965432109', 'Activo');

INSERT INTO public.jugador (usuario_id, nivel, fecha_nacimiento, distrito, deporte_id, estado) VALUES
(4, 'Intermedio', '2003-05-14', 'Miraflores', 4, 'Activo'),
(5, 'Principiante', '2004-08-22', 'San Isidro', 4, 'Activo'),
(6, 'Avanzado', '2001-02-10', 'Santiago de Surco', 1, 'Activo'),
(7, 'Intermedio', '2002-11-03', 'San Borja', 3, 'Activo'),
(8, 'Intermedio', '2000-07-19', 'La Molina', 2, 'Activo'),
(9, 'Principiante', '2005-01-27', 'Barranco', 5, 'Activo');

INSERT INTO public.disponibilidad (usuario_id, dia_semana, hora_inicio, hora_fin) VALUES
(4, 'MARTES', '18:00', '21:00'),
(4, 'SABADO', '09:00', '13:00'),
(5, 'JUEVES', '19:00', '22:00'),
(6, 'MIERCOLES', '19:00', '22:00'),
(6, 'DOMINGO', '08:00', '12:00'),
(7, 'SABADO', '15:00', '19:00'),
(8, 'VIERNES', '18:00', '22:00'),
(9, 'DOMINGO', '06:00', '09:00');

INSERT INTO public.actividad (nombre, descripcion, fecha_hora, cupos, nivel, estado, usuario_id, deporte_id, ubicacion_id) VALUES
('Pichanga de fútbol 7', 'Partido amistoso de fútbol 7, traer camiseta blanca y oscura.', date_trunc('day', NOW()) + INTERVAL '2 days 19 hours', 14, 'Intermedio', 'Disponible', 1, 1, 3),
('Vóley mixto en Miraflores', 'Partido de vóley mixto, se arman equipos en la cancha.', date_trunc('day', NOW()) + INTERVAL '3 days 18 hours', 12, 'Intermedio', 'Disponible', 1, 4, 1),
('Básquet 3x3 nocturno', 'Torneo relámpago 3x3, equipos se forman al llegar.', date_trunc('day', NOW()) + INTERVAL '4 days 20 hours', 6, 'Avanzado', 'Disponible', 1, 2, 4),
('Dobles de tenis', 'Partido de dobles, cancha alquilada por el organizador.', date_trunc('day', NOW()) + INTERVAL '5 days 16 hours', 4, 'Intermedio', 'Cupos Llenos', 2, 3, 2),
('Clínica de tenis para principiantes', 'Sesión de práctica guiada y partidos cortos.', date_trunc('day', NOW()) + INTERVAL '6 days 10 hours', 8, 'Principiante', 'Disponible', 2, 3, 5),
('Running 10K por el malecón', 'Salida grupal a ritmo moderado, punto de encuentro en la bajada de Baños.', date_trunc('day', NOW()) + INTERVAL '7 days 7 hours', 25, 'Principiante', 'Disponible', 3, 5, 7),
('Fútbol 5 en Lince', 'Partido rápido de fútbol 5 en losa.', date_trunc('day', NOW()) + INTERVAL '8 days 20 hours', 10, 'Principiante', 'Disponible', 1, 1, 8),
('Vóley de playa amistoso', 'Partido 2x2 y 4x4 para todos los niveles.', date_trunc('day', NOW()) + INTERVAL '9 days 9 hours', 8, 'Principiante', 'Disponible', 1, 4, 6),
('Básquet 5x5 en La Molina', 'Partido completo con árbitro.', date_trunc('day', NOW()) + INTERVAL '10 days 19 hours', 10, 'Intermedio', 'Disponible', 1, 2, 5),
('Fondo largo de domingo', 'Salida de 15K para corredores con experiencia.', date_trunc('day', NOW()) + INTERVAL '11 days 6 hours', 20, 'Avanzado', 'Disponible', 3, 5, 6),
('Fútbol 11 en el Campo de Marte', 'Partido de fútbol 11, se necesitan arqueros.', date_trunc('day', NOW()) + INTERVAL '12 days 9 hours', 22, 'Avanzado', 'Disponible', 1, 1, 6),
('Tenis singles intermedio', 'Partidos de singles de una hora.', date_trunc('day', NOW()) + INTERVAL '13 days 15 hours', 2, 'Intermedio', 'Disponible', 2, 3, 2);

INSERT INTO public.participacion (usuario_id, actividad_id, fecha_inscripcion, estado) VALUES
(6, 1, NOW() - INTERVAL '2 days', 'Confirmado'),
(8, 1, NOW() - INTERVAL '1 day', 'Confirmado'),
(4, 2, NOW() - INTERVAL '2 days', 'Confirmado'),
(5, 2, NOW() - INTERVAL '1 day', 'Confirmado'),
(8, 3, NOW() - INTERVAL '1 day', 'Confirmado'),
(4, 4, NOW() - INTERVAL '3 days', 'Confirmado'),
(5, 4, NOW() - INTERVAL '3 days', 'Confirmado'),
(7, 4, NOW() - INTERVAL '2 days', 'Confirmado'),
(9, 4, NOW() - INTERVAL '2 days', 'Confirmado'),
(9, 6, NOW() - INTERVAL '1 day', 'Confirmado'),
(7, 5, NOW() - INTERVAL '1 day', 'Confirmado');
