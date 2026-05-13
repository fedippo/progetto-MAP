@echo off
cd /d "%~dp0"
echo Avvio Client QTminer...
set JAVAFX_PATH="../LIB/openjfx-25_windows-x64_bin-sdk/javafx-sdk-25/lib"
set CLASSPATH_JARS="QTClientEsteso.jar;../LIB/mysql-connector-j-9.4.0.jar"
java ^
--enable-native-access=javafx.graphics ^
--module-path %JAVAFX_PATH% ^
--add-modules javafx.controls,javafx.fxml ^
-cp %CLASSPATH_JARS% ^
app.Main 127.0.0.1 8080
pause