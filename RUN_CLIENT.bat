@echo off
echo ====================================
echo       KHOI DONG CLIENT
echo ====================================
cd /d "%~dp0"
java -cp "build/classes;lib/*" Views.Main
pause

