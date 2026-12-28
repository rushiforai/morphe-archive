@echo off
rem Skip Intro for Stremio - double-click installer.
rem Runs the PowerShell installer from https://stremio-skip-intro.vercel.app/install.ps1
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "irm https://stremio-skip-intro.vercel.app/install.ps1 | iex"
echo.
pause
