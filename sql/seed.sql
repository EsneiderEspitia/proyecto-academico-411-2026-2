-- ============================================================================
-- Datos de ejemplo idempotentes para el Sistema de Gestión Académica UNIAJC
-- Esquema: "practica-mvc" (PostgreSQL / Supabase)
-- ============================================================================

INSERT INTO "practica-mvc".estudiantes (name, lastname, email) VALUES
('Carlos', 'Espitia', 'carlos.espitia@uniajc.edu.co'),
('Ana', 'Pérez', 'ana.perez@uniajc.edu.co'),
('Juan', 'Gómez', 'juan.gomez@uniajc.edu.co'),
('Laura', 'Martínez', 'laura.martinez@uniajc.edu.co'),
('Sebastián', 'Díaz', 'sebastian.diaz@uniajc.edu.co'),
('Kevin', 'García', 'kevin.garcia@uniajc.edu.co'),
('Valentina', 'Rodríguez', 'valentina.rodriguez@uniajc.edu.co'),
('Mateo', 'López', 'mateo.lopez@uniajc.edu.co'),
('Camila', 'Herrera', 'camila.herrera@uniajc.edu.co'),
('Andrés', 'Morales', 'andres.morales@uniajc.edu.co')
ON CONFLICT (email) DO NOTHING;

INSERT INTO "practica-mvc".docentes (name, specialty, email) VALUES
('Ing. Roberto Silva', 'Desarrollo de Software y MVC', 'roberto.silva@uniajc.edu.co'),
('Dra. María Castro', 'Bases de Datos Relacionales', 'maria.castro@uniajc.edu.co'),
('Ing. Gabriel Pérez', 'Ingeniería de Software y Arquitectura', 'gabriel.perez@uniajc.edu.co'),
('Mg. Sofía Ramírez', 'Redes y Seguridad Informática', 'sofia.ramirez@uniajc.edu.co'),
('Ing. Diego Torres', 'Estructuras de Datos y Algoritmos', 'diego.torres@uniajc.edu.co'),
('Esp. Paula Mendoza', 'Sistemas Operativos y Cloud', 'paula.mendoza@uniajc.edu.co')
ON CONFLICT (email) DO NOTHING;

INSERT INTO "practica-mvc".materias (name, credits)
SELECT v.name, v.credits
FROM (VALUES
    ('Programación II', 4),
    ('Bases de Datos II', 3),
    ('Ingeniería de Software I', 3),
    ('Estructuras de Datos', 4),
    ('Redes de Computadores', 3),
    ('Sistemas Operativos', 3),
    ('Arquitectura de Software', 4),
    ('Seguridad Informática', 3)
) AS v(name, credits)
WHERE NOT EXISTS (
    SELECT 1 FROM "practica-mvc".materias m WHERE LOWER(m.name) = LOWER(v.name)
);

INSERT INTO "practica-mvc".grupos (id_materia, id_docente, classroom, schedule)
SELECT m.id, d.id, v.classroom, v.schedule
FROM (VALUES
    ('Programación II', 'roberto.silva@uniajc.edu.co', 'Laboratorio 301', 'Lunes y Miércoles 18:00 - 20:00'),
    ('Bases de Datos II', 'maria.castro@uniajc.edu.co', 'Aula 204', 'Martes y Jueves 18:00 - 20:00'),
    ('Ingeniería de Software I', 'gabriel.perez@uniajc.edu.co', 'Aula 205', 'Viernes 18:30 - 21:30'),
    ('Estructuras de Datos', 'diego.torres@uniajc.edu.co', 'Laboratorio 302', 'Lunes y Miércoles 20:00 - 22:00'),
    ('Redes de Computadores', 'sofia.ramirez@uniajc.edu.co', 'Sala Sistemas 201', 'Martes y Jueves 20:00 - 22:00'),
    ('Sistemas Operativos', 'paula.mendoza@uniajc.edu.co', 'Aula 308', 'Sábado 08:00 - 11:00'),
    ('Arquitectura de Software', 'roberto.silva@uniajc.edu.co', 'Laboratorio 104', 'Sábado 11:00 - 14:00'),
    ('Seguridad Informática', 'sofia.ramirez@uniajc.edu.co', 'Aula 402', 'Viernes 18:00 - 21:00')
) AS v(materia_nombre, docente_email, classroom, schedule)
JOIN "practica-mvc".materias m ON LOWER(m.name) = LOWER(v.materia_nombre)
JOIN "practica-mvc".docentes d ON LOWER(d.email) = LOWER(v.docente_email)
WHERE NOT EXISTS (
    SELECT 1 FROM "practica-mvc".grupos g
    WHERE g.id_materia = m.id AND g.classroom = v.classroom AND g.schedule = v.schedule
);

INSERT INTO "practica-mvc".inscripciones (id_estudiante, id_grupo, final_grade, status)
SELECT e.id, g.id, v.final_grade, v.status
FROM (VALUES
    ('carlos.espitia@uniajc.edu.co', 'Programación II', 4.65, 'APROBADO'),
    ('carlos.espitia@uniajc.edu.co', 'Bases de Datos II', 4.40, 'APROBADO'),
    ('carlos.espitia@uniajc.edu.co', 'Ingeniería de Software I', NULL::DECIMAL(5,2), 'ACTIVO'),
    ('ana.perez@uniajc.edu.co', 'Programación II', 4.20, 'APROBADO'),
    ('ana.perez@uniajc.edu.co', 'Estructuras de Datos', 3.85, 'APROBADO'),
    ('juan.gomez@uniajc.edu.co', 'Programación II', 2.60, 'REPROBADO'),
    ('juan.gomez@uniajc.edu.co', 'Bases de Datos II', 3.40, 'APROBADO'),
    ('laura.martinez@uniajc.edu.co', 'Bases de Datos II', 4.80, 'APROBADO'),
    ('laura.martinez@uniajc.edu.co', 'Arquitectura de Software', NULL::DECIMAL(5,2), 'ACTIVO'),
    ('sebastian.diaz@uniajc.edu.co', 'Programación II', 4.10, 'APROBADO'),
    ('sebastian.diaz@uniajc.edu.co', 'Redes de Computadores', 3.55, 'APROBADO'),
    ('kevin.garcia@uniajc.edu.co', 'Ingeniería de Software I', 4.30, 'APROBADO'),
    ('kevin.garcia@uniajc.edu.co', 'Sistemas Operativos', NULL::DECIMAL(5,2), 'ACTIVO'),
    ('valentina.rodriguez@uniajc.edu.co', 'Seguridad Informática', 4.75, 'APROBADO'),
    ('mateo.lopez@uniajc.edu.co', 'Estructuras de Datos', 2.45, 'REPROBADO'),
    ('camila.herrera@uniajc.edu.co', 'Redes de Computadores', NULL::DECIMAL(5,2), 'CANCELADO'),
    ('andres.morales@uniajc.edu.co', 'Sistemas Operativos', 3.90, 'APROBADO')
) AS v(est_email, materia_nombre, final_grade, status)
JOIN "practica-mvc".estudiantes e ON LOWER(e.email) = LOWER(v.est_email)
JOIN "practica-mvc".materias m ON LOWER(m.name) = LOWER(v.materia_nombre)
JOIN LATERAL (
    SELECT g2.id FROM "practica-mvc".grupos g2
    WHERE g2.id_materia = m.id
    ORDER BY g2.id ASC
    LIMIT 1
) g ON TRUE
ON CONFLICT (id_estudiante, id_grupo) DO NOTHING;

-- Usuarios demo adicionales: docente.demo / docente123 (SHA-512) y estudiante.demo / est1234 (MD5)
INSERT INTO "practica-mvc".usuarios (username, nombre_completo, email, password_hash, algoritmo, rol, activo) VALUES
(
    'docente.demo',
    'Ing. Gabriel Pérez',
    'gabriel.perez@uniajc.edu.co',
    '15f5a7e9eb32fe3597fb59b6bfd1935bb8fbb263f3e3cdb4d7454d1f3890bbeb96677fdf9c6a70ec2ec58c87ca00a23fbdf7a6f581fee13750e1bf638fc83889',
    'SHA-512',
    'DOCENTE',
    TRUE
),
(
    'estudiante.demo',
    'Laura Martínez',
    'laura.martinez@uniajc.edu.co',
    '3d324bbd787d80c74770e9c7b9555ceb',
    'MD5',
    'ESTUDIANTE',
    TRUE
)
ON CONFLICT (username) DO NOTHING;
