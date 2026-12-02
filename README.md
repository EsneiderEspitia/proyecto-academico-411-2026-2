# Sistema de Gestión Académica - UNIAJC (PA411)

Aplicación de escritorio y consola desarrollada en **Java 17** con **Maven** bajo arquitectura **MVC en capas**, conectada a **Supabase (PostgreSQL)** mediante **JDBC**.

## Arquitectura y Estructura del Proyecto

```text
proyecto-academico-411-2026-2/
├── config.properties.example        # Plantilla de conexión JDBC hacia Supabase
├── pom.xml                          # Dependencias (PostgreSQL JDBC 42.7.13, JUnit 5)
├── sql/
│   └── schema.sql                   # Esquema "practica-mvc", tablas, funciones y SP
└── src/
    ├── main/java/com/uniajc/
    │   ├── Main.java                # Punto de entrada dual (Swing o --consola)
    │   ├── config/                  # Adaptador ConexionPostgresDatabase
    │   ├── db/                      # Singleton ConexionDatabase (JDBC)
    │   ├── modelo/                  # Entidades POJO (Usuario, Estudiante, Docente, Materia, Grupo, Inscripcion)
    │   ├── dao/                     # Acceso a datos JDBC y consultas preparadas
    │   ├── servicios/               # Validaciones y reglas de negocio
    │   ├── controlador/             # Orquestación MVC entre Vista y Servicio
    │   ├── seguridad/               # Hashing SHA-512 y MD5 (SeguridadHash)
    │   └── vista/                   # Interfaces gráficas Swing y consola Scanner
    └── test/java/com/uniajc/        # Pruebas unitarias JUnit 5
```

## Modelo de Datos (`sql/schema.sql` y `com.uniajc.modelo`)

```mermaid
classDiagram
    class Usuario {
        +int id
        +String username
        +String nombreCompleto
        +String email
        +String passwordHash
        +String algoritmo
        +String rol
        +boolean activo
    }

    class Estudiante {
        +int id
        +String nombre
        +String apellido
        +String email
    }

    class Docente {
        +int id
        +String nombre
        +String especialidad
        +String email
    }

    class Materia {
        +int id
        +String nombre
        +int creditos
    }

    class Grupo {
        +int id
        +int idMateria
        +int idDocente
        +String aula
        +String horario
    }

    class Inscripcion {
        +int id
        +int idEstudiante
        +int idGrupo
        +Double finalGrade
        +String status
    }

    Estudiante "1" -- "*" Inscripcion : se inscribe
    Grupo "1" -- "*" Inscripcion : contiene
    Materia "1" -- "*" Grupo : se dicta en
    Docente "1" -- "*" Grupo : imparte
```

El script [`sql/schema.sql`](sql/schema.sql) crea el esquema `"practica-mvc"` en Supabase con:
- **6 tablas relacionales** con llaves primarias (`SERIAL PRIMARY KEY`), llaves foráneas, restricciones `CHECK` y `UNIQUE(id_estudiante, id_grupo)` en `inscripciones`.
- **Usuario administrador inicial** (`admin` / `admin123` con hash `SHA-512`).
- **Funciones PL/pgSQL** para combos, autenticación (`fn_autenticar_usuario`) y consultas detalladas (`fn_listar_inscripciones_detalle`).
- **Procedimiento almacenado** `sp_registrar_calificacion` para validar la nota (`0.0` a `5.0`) y actualizar automáticamente el estado a `APROBADO` o `REPROBADO`.

## Configuración de Supabase (JDBC)

1. Copia `config.properties.example` como `config.properties` en la raíz del proyecto (este último está ignorado en `.gitignore` para proteger tus credenciales).
2. Completa `URL`, `USERNAME` y `PASSWORD` con los datos del **Session Pooler de Supabase** (puerto `5432` con `sslmode=require`).
3. Ejecuta [`sql/schema.sql`](sql/schema.sql) en el SQL Editor de tu proyecto en Supabase.

## Compilación, Pruebas y Ejecución

```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar la suite de pruebas unitarias
mvn test

# Iniciar interfaz gráfica Swing (por defecto)
mvn exec:java -Dexec.mainClass="com.uniajc.Main"

# Iniciar interfaz por consola (Scanner)
mvn exec:java -Dexec.mainClass="com.uniajc.Main" -Dexec.args="--consola"
```
