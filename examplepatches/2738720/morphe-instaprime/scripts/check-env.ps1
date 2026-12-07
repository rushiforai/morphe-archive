# Prints the version of every tool the build and patch flow depends on.
. (Join-Path $PSScriptRoot 'tools.ps1')

function Show($name, [scriptblock]$cmd) {
    $ErrorActionPreference = 'Continue'
    try { $out = (& $cmd 2>&1 | ForEach-Object { "$_" } | Out-String).Trim() -split "`r?`n" | Select-Object -First 1 }
    catch { $out = "MISSING ($($_.Exception.Message))" }
    '{0,-10} {1}' -f $name, $out
}

Show 'java'     { & java -version }
Show 'gradle'   { & gradle --version --console=plain | Select-String 'Gradle ' }
Show 'apktool'  { & apktool --version }
Show 'jadx'     { & jadx --version }
Show 'baksmali' { & $Java -cp "$SmaliDir\*" org.jf.baksmali.Main --version }
Show 'smali'    { & $Java -cp "$SmaliDir\*" org.jf.smali.Main --version }
Show 'dex2jar'  { Test-Path (Join-Path $Tools 'dex-tools-v2.4\lib\dex-translator-v2.4.jar') | ForEach-Object { "present=$_ (v2.4)" } }
Show 'apkeep'   { & $Apkeep --version }
Show 'APKEditor'{ & $Java -jar $APKEditor -h 2>&1 | Select-Object -First 1 }
Show 'morphe'   { & $Java -jar $MorpheCli --version }
Show 'adb'      { & $Adb version }
Show 'aapt2'    { Test-Path (Join-Path $BuildTools 'aapt2.exe') | ForEach-Object { "build-tools $(Split-Path $BuildTools -Leaf) present=$_" } }
Show 'git'      { & git --version }
Show 'gh'       { & gh --version }
