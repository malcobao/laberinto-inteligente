@echo off
rem Ejecuta los experimentos de complejidad (DFS vs BFS, MergeSort vs Burbuja, BST, HashMap).
cd /d "%~dp0"
call "%~dp0compilar.bat"
if errorlevel 1 exit /b 1
javac -encoding UTF-8 --release 17 -cp bin -d bin test\laberinto\pruebas\*.java
if errorlevel 1 exit /b 1
java -Xss8m -cp bin laberinto.pruebas.ExperimentoAlgoritmos
