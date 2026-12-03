@echo off
rem Compila (para tomar cualquier cambio del codigo) y abre el juego.
cd /d "%~dp0"
call "%~dp0compilar.bat"
if errorlevel 1 exit /b 1
java -cp bin laberinto.app.LaberintoApp
