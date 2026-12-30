@echo off
cd /d "%~dp0EduTrack-Client"
if not exist out mkdir out
javac -d out src\main\java\com\marvellous\edutrack\client\Main.java
if errorlevel 1 exit /b 1
java -cp out com.marvellous.edutrack.client.Main
