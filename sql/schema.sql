-- ============================================================================
-- Esquema, tablas, funciones y procedimientos almacenados PostgreSQL (Supabase)
-- Sistema de Gestión Académica UNIAJC (PA411)
-- ============================================================================

CREATE SCHEMA IF NOT EXISTS "practica-mvc";

CREATE TABLE IF NOT EXISTS "practica-mvc".estudiantes (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    lastname VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS "practica-mvc".docentes (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS "practica-mvc".materias (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    credits INT NOT NULL CHECK (credits >= 1 AND credits <= 10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS "practica-mvc".grupos (
    id SERIAL PRIMARY KEY,
    id_materia INT NOT NULL REFERENCES "practica-mvc".materias(id),
    id_docente INT NOT NULL REFERENCES "practica-mvc".docentes(id),
    classroom VARCHAR(50) NOT NULL,
    schedule VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS "practica-mvc".inscripciones (
    id SERIAL PRIMARY KEY,
    id_estudiante INT NOT NULL REFERENCES "practica-mvc".estudiantes(id),
    id_grupo INT NOT NULL REFERENCES "practica-mvc".grupos(id),
    final_grade DECIMAL(5,2) CHECK (final_grade >= 0 AND final_grade <= 5),
    status VARCHAR(20) DEFAULT 'ACTIVO' CHECK (status IN ('ACTIVO', 'APROBADO', 'REPROBADO', 'CANCELADO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(id_estudiante, id_grupo)
);

CREATE TABLE IF NOT EXISTS "practica-mvc".usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    algoritmo VARCHAR(10) NOT NULL DEFAULT 'SHA-512' CHECK (algoritmo IN ('SHA-512', 'MD5')),
    rol VARCHAR(30) NOT NULL DEFAULT 'ADMIN' CHECK (rol IN ('ADMIN', 'DOCENTE', 'ESTUDIANTE')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Usuario administrador por defecto (contraseña: admin123 con hash SHA-512)
INSERT INTO "practica-mvc".usuarios (username, nombre_completo, email, password_hash, algoritmo, rol, activo)
VALUES (
    'admin',
    'Administrador UNIAJC',
    'admin@uniajc.edu.co',
    '7fcf4ba391c48784edde599889d6e3f1e47a27db36ecc050cc92f259bfac38afad2c68a1ae804d77075e8fb722503f3eca2b2c1006ee6f6c7b7628cb45fffd1d',
    'SHA-512',
    'ADMIN',
    TRUE
)
ON CONFLICT (username) DO NOTHING;

-- ============================================================================
-- Funciones y Procedimientos Almacenados (Combos, Consultas y Reglas de Negocio)
-- ============================================================================

CREATE OR REPLACE FUNCTION "practica-mvc".fn_listar_estudiantes_combo()
RETURNS TABLE (id INT, nombre TEXT, email VARCHAR)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT e.id, (e.name || ' ' || e.lastname)::TEXT AS nombre, e.email
    FROM "practica-mvc".estudiantes e
    ORDER BY e.name ASC, e.lastname ASC;
END;
$$;

CREATE OR REPLACE FUNCTION "practica-mvc".fn_listar_grupos_combo()
RETURNS TABLE (id INT, descripcion TEXT)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT g.id, (m.name || ' - Aula: ' || g.classroom || ' (' || g.schedule || ')')::TEXT AS descripcion
    FROM "practica-mvc".grupos g
    INNER JOIN "practica-mvc".materias m ON g.id_materia = m.id
    ORDER BY m.name ASC, g.id ASC;
END;
$$;

CREATE OR REPLACE FUNCTION "practica-mvc".fn_listar_materias_combo()
RETURNS TABLE (id INT, nombre TEXT)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT m.id, (m.name || ' (' || m.credits || ' créditos)')::TEXT AS nombre
    FROM "practica-mvc".materias m
    ORDER BY m.name ASC;
END;
$$;

CREATE OR REPLACE FUNCTION "practica-mvc".fn_listar_docentes_combo()
RETURNS TABLE (id INT, nombre TEXT)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT d.id, (d.name || ' - ' || d.specialty)::TEXT AS nombre
    FROM "practica-mvc".docentes d
    ORDER BY d.name ASC;
END;
$$;

CREATE OR REPLACE FUNCTION "practica-mvc".fn_listar_inscripciones_detalle()
RETURNS TABLE (
    id INT,
    id_estudiante INT,
    id_grupo INT,
    final_grade DECIMAL(5,2),
    status VARCHAR,
    created_at TIMESTAMP,
    nombre_estudiante TEXT,
    detalle_grupo TEXT
)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT i.id, i.id_estudiante, i.id_grupo, i.final_grade, i.status, i.created_at,
           (e.name || ' ' || e.lastname)::TEXT AS nombre_estudiante,
           (m.name || ' - ' || g.classroom || ' (' || g.schedule || ')')::TEXT AS detalle_grupo
    FROM "practica-mvc".inscripciones i
    LEFT JOIN "practica-mvc".estudiantes e ON i.id_estudiante = e.id
    LEFT JOIN "practica-mvc".grupos g ON i.id_grupo = g.id
    LEFT JOIN "practica-mvc".materias m ON g.id_materia = m.id
    ORDER BY i.id ASC;
END;
$$;

CREATE OR REPLACE FUNCTION "practica-mvc".fn_autenticar_usuario(
    p_username VARCHAR,
    p_password_hash VARCHAR
)
RETURNS TABLE (
    id INT,
    username VARCHAR,
    nombre_completo VARCHAR,
    email VARCHAR,
    algoritmo VARCHAR,
    rol VARCHAR,
    activo BOOLEAN
)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
BEGIN
    RETURN QUERY
    SELECT u.id, u.username, u.nombre_completo, u.email, u.algoritmo, u.rol, u.activo
    FROM "practica-mvc".usuarios u
    WHERE LOWER(u.username) = LOWER(p_username)
      AND u.password_hash = p_password_hash
      AND u.activo = TRUE;
END;
$$;

CREATE OR REPLACE PROCEDURE "practica-mvc".sp_registrar_calificacion(
    IN p_id_inscripcion INT,
    IN p_nota DECIMAL(5,2)
)
LANGUAGE plpgsql
SET search_path = "practica-mvc", pg_temp
AS $$
DECLARE
    v_nuevo_estado VARCHAR(20);
BEGIN
    IF p_nota < 0 OR p_nota > 5 THEN
        RAISE EXCEPTION 'La nota debe estar entre 0.0 y 5.0';
    END IF;

    v_nuevo_estado := CASE WHEN p_nota >= 3.0 THEN 'APROBADO' ELSE 'REPROBADO' END;

    UPDATE "practica-mvc".inscripciones
    SET final_grade = p_nota,
        status = v_nuevo_estado
    WHERE id = p_id_inscripcion;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe inscripción con ID %', p_id_inscripcion;
    END IF;
END;
$$;
