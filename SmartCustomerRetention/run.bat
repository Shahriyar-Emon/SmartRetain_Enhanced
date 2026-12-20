@echo off
cd /d "%~dp0"
title SmartRetain - Shopkeeper Retention System
if not exist out mkdir out
echo Compiling SmartRetain...
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
  echo.
  echo Compilation failed. Check the error messages above.
  pause
  exit /b 1
)
echo.
echo Starting SmartRetain...
java -cp out LoginFrame
if errorlevel 1 (
  echo.
  echo Application stopped with an error.
  pause
)
