@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out src\university\*.java || exit /b 1
java -cp out university.Main %*
