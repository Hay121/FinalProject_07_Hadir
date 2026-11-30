@echo off
rem Mengompilasi lalu menjalankan Hadir tanpa Maven (Windows). Butuh JDK 17 atau lebih baru.
cd /d "%~dp0"
if exist build\classes rmdir /s /q build\classes
mkdir build\classes
javac --release 17 -encoding UTF-8 -d build\classes -cp "lib\*" src\main\java\hadir\*.java src\main\java\hadir\model\*.java src\main\java\hadir\presensi\*.java src\main\java\hadir\galat\*.java src\main\java\hadir\teks\*.java src\main\java\hadir\server\*.java src\main\java\hadir\suara\*.java src\main\java\hadir\penyimpanan\*.java src\main\java\hadir\ui\*.java
if errorlevel 1 goto gagal
xcopy /e /i /q /y src\main\resources build\classes >nul
java -ea -cp "build\classes;lib\*" hadir.Aplikasi
goto :eof
:gagal
echo.
echo Kompilasi gagal. Pastikan JDK 17 atau lebih baru terpasang dan perintah javac dikenali di Command Prompt.
pause
