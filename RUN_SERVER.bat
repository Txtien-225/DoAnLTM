@echo off
echo ====================================
echo       KHOI DONG SERVER
echo ====================================
cd /d "%~dp0"
java -cp "build/classes;lib/*" Server.Server
pause

