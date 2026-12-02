@echo off
cd /d "%~dp0"
if not exist "target\academico41120262-1.0-SNAPSHOT.jar" (
    echo Empaquetando aplicacion...
    call mvn -q -DskipTests package
)
start "" javaw -jar "target\academico41120262-1.0-SNAPSHOT.jar"
