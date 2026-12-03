@echo off
rem Genera dist\LaberintoInteligente.jar (se abre con doble clic si Java esta instalado).
rem Se compila en una carpeta temporal para que el .jar solo tenga las clases del juego.
cd /d "%~dp0"
set CLASES=%TEMP%\laberinto-jar
if exist "%CLASES%" rmdir /s /q "%CLASES%"
javac -encoding UTF-8 --release 17 -d "%CLASES%" ^
  src\laberinto\app\*.java ^
  src\laberinto\algoritmos\*.java ^
  src\laberinto\controlador\*.java ^
  src\laberinto\estructuras\*.java ^
  src\laberinto\modelo\*.java ^
  src\laberinto\persistencia\*.java ^
  src\laberinto\servicio\*.java ^
  src\laberinto\vista\*.java
if errorlevel 1 exit /b 1
if not exist dist mkdir dist
jar --create --file dist\LaberintoInteligente.jar --main-class laberinto.app.LaberintoApp -C "%CLASES%" laberinto
if errorlevel 1 exit /b 1
echo Listo: dist\LaberintoInteligente.jar
echo Ejecutar con: java -jar dist\LaberintoInteligente.jar
