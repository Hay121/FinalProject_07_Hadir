@echo off
rem Menjalankan Hadir dengan assertion aktif. Aplikasi_07_Hadir.jar juga bisa dibuka dengan klik dua kali.
cd /d "%~dp0"
java -ea -jar Aplikasi_07_Hadir.jar
if errorlevel 1 pause
