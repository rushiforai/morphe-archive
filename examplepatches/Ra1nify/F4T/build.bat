@echo off
rem Convenience wrapper: runs build.ps1 with execution policy bypass.
rem Usage: build.bat [-NoMinify] [-Online] [extra gradle args]
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
exit /b %ERRORLEVEL%
