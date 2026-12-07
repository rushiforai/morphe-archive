# Shared tool locations. Dot-source from every other script in scripts/.
# Tools live outside the repo (C:\Users\Ovi\tools, scoop, Android SDK).
$ErrorActionPreference = 'Stop'

$Repo      = Split-Path -Parent $PSScriptRoot
$Work      = Join-Path $Repo 'work'
$Tools     = 'C:\Users\Ovi\tools'
$Sdk       = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { 'C:\Android\sdk' }
$BuildTools = Join-Path $Sdk 'build-tools\36.0.0'
$Adb       = Join-Path $Sdk 'platform-tools\adb.exe'
$Apkeep    = 'C:\Users\Ovi\scoop\shims\apkeep.exe'
$SmaliDir  = Join-Path $Tools 'smali'
$Dex2JarDir = Join-Path $Tools 'dex-tools-v2.4\lib'
$APKEditor = Join-Path $Tools 'APKEditor-1.4.9.jar'
$MorpheCli = Join-Path $Tools 'morphe-desktop-2.6.3-all.jar'
$Java      = 'java'
