@echo off
echo Avvio Server QTminer...
cd /d "%~dp0\..\QTServerEsteso"
java -jar "..\run\QTServerEsteso.jar"
pause