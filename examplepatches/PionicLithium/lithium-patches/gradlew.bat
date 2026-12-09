@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Install Gradle 9.9.3 and add it to PATH, or run this project from WSL.
  exit /b 1
)
gradle %*
