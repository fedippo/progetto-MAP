@echo off
REM Avvia il client QTminer e si connette a IP 127.0.0.1 porta 8080 
REM Percorso relativo alla cartella del .bat 

echo Avvio Client QTminer... 
java -jar "%~dp0QTClient.jar" 127.0.0.1 8080
pause