#!/bin/sh
# Mengompilasi lalu menjalankan Hadir tanpa Maven (Linux dan macOS). Butuh JDK 17 atau lebih baru.
set -e
cd "$(dirname "$0")"
rm -rf build/classes
mkdir -p build/classes
javac --release 17 -encoding UTF-8 -d build/classes -cp "lib/*" $(find src/main/java -name "*.java")
cp -r src/main/resources/. build/classes/
java -ea -cp "build/classes:lib/*" hadir.Aplikasi
