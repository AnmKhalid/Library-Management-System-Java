@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
  echo.
  echo Compilation failed. Check that a JDK is installed and javac is on PATH.
  pause
  exit /b 1
)
java -cp out Library.Main
