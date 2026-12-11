@echo off
setlocal
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -d out @sources.txt
if errorlevel 1 exit /b 1
java -cp out com.ridehailing.check.SelfCheck
if errorlevel 1 exit /b 1
java -cp out com.ridehailing.app.ChennaiRideApp
