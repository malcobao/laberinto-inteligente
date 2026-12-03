@echo off
rem Compila el juego junto con las pruebas y las ejecuta.
cd /d "%~dp0"
call "%~dp0compilar.bat"
if errorlevel 1 exit /b 1
javac -encoding UTF-8 --release 17 -cp bin -d bin test\laberinto\pruebas\*.java
if errorlevel 1 exit /b 1
java -cp bin laberinto.pruebas.PruebasLaberinto
