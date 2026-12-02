# Sistema de Gestión Académica UNIAJC (PA411)

Sistema de gestión académica desarrollado en **Java 17** con arquitectura en capas (**Modelo - DAO - Servicio - Controlador - Vista**), persistencia en **PostgreSQL (Supabase)** mediante **JDBC** e interfaz dual (**Swing** por defecto y **Consola/Scanner**).

---

## Capacidades Actuales del Sistema

### 1. Autenticación y Gestión de Usuarios (`Usuario`)
- Inicio de sesión obligatorio en la interfaz gráfica (`VistaLoginSwing`) y verificación de credenciales en consola.
- CRUD completo de usuarios (listar, registrar, autenticar, actualizar, eliminar).
- Hashing de contraseñas con **SHA-512** (por defecto) y **MD5** mediante `SeguridadHash`.
- Control de roles (`ADMIN`, `DOCENTE`, `ESTUDIANTE`) y estado (`activo`).
- Usuario administrador por defecto incluido en `sql/schema.sql`: `admin` / `admin123`.

### 2. Gestión de Estudiantes (`Estudiante`)
- CRUD completo: listar, buscar por ID, registrar, actualizar y eliminar.
- Validación de datos y correo electrónico único.

### 3. Gestión de Docentes (`Docente`)
- CRUD completo: listar, buscar por ID, registrar, actualizar y eliminar.
- Registro de especialidad y correo electrónico único.

### 4. Gestión de Materias (`Materia`)
- CRUD completo: listar, buscar por ID, registrar, actualizar y eliminar.
- Validación de créditos académicos (rango de `1` a `10`).

### 5. Gestión de Grupos (`Grupo`)
- CRUD completo: listar, buscar por ID, registrar, actualizar y eliminar.
- Asociación de cada grupo con una **Materia**, un **Docente**, **aula** y **horario**.

### 6. Gestión de Inscripciones y Calificaciones (`Inscripcion`)
- Matrícula de estudiantes en grupos (con restricción de unicidad por estudiante y grupo).
- Calificación y actualización de nota final (`0.00` a `5.00`) y estado (`ACTIVO`, `APROBADO`, `REPROBADO`, `CANCELADO`).
- **Calificación rápida** mediante procedimiento almacenado en PostgreSQL.
- Eliminación y consulta de inscripciones.

### 7. Base de Datos PostgreSQL (Supabase)
- Esquema dedicado `"practica-mvc"` definido en [`sql/schema.sql`](sql/schema.sql).
- Tablas relacionales: `estudiantes`, `docentes`, `materias`, `grupos`, `inscripciones`, `usuarios`.
- Funciones y procedimientos almacenados para combos y reglas de negocio (ej. `fn_listar_estudiantes_combo()`, `fn_listar_grupos_combo()`, `fn_listar_materias_combo()`).

### 8. Interfaces (Swing y Consola)
- **Interfaz Gráfica (Swing):** Se inicia por defecto al ejecutar `Main` (`VistaLoginSwing` -> `VistaPrincipalSwing` con Dashboard KPI en tiempo real, menú lateral para los 6 módulos, control de acceso por rol `ADMIN`/`DOCENTE`/`ESTUDIANTE`, búsqueda en vivo, doble clic para editar, exportación CSV y cierre de sesión).
- **Interfaz de Consola (`Scanner`):** Se inicia pasando `--consola` o `--cli` como argumento (o automáticamente en entornos *headless*).

---

## Diagrama del Ecosistema

```mermaid
classDiagram
    class Estudiante {
        +int id
        +string name
        +string lastname
        +string email
    }

    class Docente {
        +int id
        +string name
        +string specialty
        +string email
    }

    class Materia {
        +int id
        +string name
        +int credits
    }

    class Grupo {
        +int id
        +int id_materia
        +int id_docente
        +string classroom
        +string schedule
    }

    class Inscripcion {
        +int id
        +int id_estudiante
        +int id_grupo
        +decimal final_grade
        +string status
    }

    class Usuario {
        +int id
        +string username
        +string nombre_completo
        +string email
        +string algoritmo
        +string rol
        +boolean activo
    }

    Estudiante "1" -- "*" Inscripcion : se inscribe
    Grupo "1" -- "*" Inscripcion : contiene alumnos
    Materia "1" -- "*" Grupo : se dicta en
    Docente "1" -- "*" Grupo : imparte
```

---

## Estructura del Proyecto

- `com.uniajc.Main`: Punto de entrada (Swing con autenticación por defecto, consola con `--consola` / `--cli`).
- `com.uniajc.modelo`: Entidades (`Estudiante`, `Docente`, `Materia`, `Grupo`, `Inscripcion`, `Usuario`).
- `com.uniajc.dao`: Persistencia JDBC (`*Dao`, `JdbcHelper`).
- `com.uniajc.servicios`: Lógica de negocio y validaciones (`*Service`, `ValidacionHelper`).
- `com.uniajc.controlador`: Orquestación MVC (`Controlador*`, `DocenteController`, `MateriaController`).
- `com.uniajc.vista`: Vistas Swing (`Vista*Swing`, `EstiloUniajc`) y Consola (`Vista*`, `VistaConsolaHelper`).
- `com.uniajc.seguridad`: Utilidades de hash (`SeguridadHash`).
- `com.uniajc.db` / `com.uniajc.config`: Conexión a PostgreSQL (`ConexionDatabase`, `ConexionPostgresDatabase`).

---

## Configuración y Ejecución

1. **Base de datos:** Ejecuta [`sql/schema.sql`](sql/schema.sql) en tu instancia de PostgreSQL / Supabase.
2. **Credenciales:** Copia [`config.properties.example`](config.properties.example) a `config.properties` en la raíz del proyecto y completa `URL`, `USERNAME` y `PASSWORD` (se recomienda usar el Session Pooler IPv4 de Supabase).
3. **Compilar y ejecutar pruebas (JUnit 5):**
   ```bash
   mvn test
   ```
   *(Suite actual: 46 pruebas entre controladores, servicios, seguridad y humo de vistas).*
4. **Ejecutar la aplicación (Interfaz Gráfica Swing):**
   - Con Maven:
     ```bash
     mvn compile exec:java
     ```
   - O generando y ejecutando el JAR autocontenido (o haciendo doble clic en `ejecutar-gui.bat` en Windows):
     ```bash
     mvn -DskipTests package
     java -jar target/academico41120262-1.0-SNAPSHOT.jar
     ```
   - Modo consola (`Scanner`):
     ```bash
     mvn compile exec:java -Dexec.args="--consola"
     ```
