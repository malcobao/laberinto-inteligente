@echo off
rem Compila el juego en la carpeta bin. Requiere JDK 17 o superior.
cd /d "%~dp0"
javac -encoding UTF-8 --release 17 -d bin ^
  src\laberinto\app\*.java ^
  src\laberinto\algoritmos\*.java ^
  src\laberinto\controlador\*.java ^
  src\laberinto\estructuras\*.java ^
  src\laberinto\modelo\*.java ^
  src\laberinto\persistencia\*.java ^
  src\laberinto\servicio\*.java ^
  src\laberinto\vista\*.java
if errorlevel 1 (
  echo.
  echo [ERROR] La compilacion fallo. Revisa que tengas instalado el JDK 17 o superior: javac -version
  exit /b 1
)
echo Compilacion correcta: las clases estan en la carpeta bin
