param(
    [string]$ApkPath = "D:\google\_scratch\tg-apk\telegram-official-latest.apk",
    [string]$OutApk = "D:\google\_scratch\tg-apk\telegram-patched-bw.apk",
    [string]$Keystore = "D:\google\_runtime\tg-keystore\morphe-dev.keystore",
    [switch]$Coexist,
    [switch]$Install,
    [switch]$SkipBuild,
    [switch]$Validate
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
$ToolsRoot = "D:\android-tools"

$env:JAVA_HOME = "$ToolsRoot\jdk\current"
$env:ANDROID_HOME = "$ToolsRoot\sdk"
$env:ANDROID_SDK_ROOT = "$ToolsRoot\sdk"
$env:ANDROID_AVD_HOME = "$ToolsRoot\avd"
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:PATH"

if (-not $SkipBuild) {
    Write-Host "[1/3] Building .mpp patch bundle..." -ForegroundColor Cyan
    Push-Location $RepoRoot
    try {
        & .\gradlew.bat :patches:buildAndroid :patches:generatePatchesList --no-daemon
        if ($LASTEXITCODE -ne 0) { throw "Gradle build failed ($LASTEXITCODE)" }
    } finally {
        Pop-Location
    }
}

$mpp = Get-ChildItem "$RepoRoot\patches\build\libs" -Filter "*.mpp" |
    Where-Object { $_.Name -notlike "*-sources*" -and $_.Name -notlike "*-javadoc*" } |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $mpp) { throw "No .mpp file found in patches\build\libs" }

$morpheJar = Get-ChildItem "$ToolsRoot\morphe" -Filter "morphe-desktop-*-all.jar" | Select-Object -First 1
if (-not $morpheJar) { throw "morphe-desktop JAR not found in $ToolsRoot\morphe" }

$reportJson = "$OutApk.report.json"
$argsList = @(
    "-jar", $morpheJar.FullName,
    "patch",
    "-p", $mpp.FullName,
    "-o", $OutApk,
    "-r", $reportJson,
    "--keystore", $Keystore,
    "--keystore-entry-alias", "morphe",
    "--keystore-password", "morphe123",
    "--keystore-entry-password", "morphe123"
)

if ($Coexist) {
    $argsList += @("-e", "Telegram Coexistence (Change Package Name)")
}
if ($Validate) {
    $argsList += @("--validate", "--verify-with-sdk=$env:ANDROID_HOME")
}
$argsList += $ApkPath

Write-Host "[2/3] Patching APK with $($mpp.Name)..." -ForegroundColor Cyan
& "$env:JAVA_HOME\bin\java.exe" @argsList
if ($LASTEXITCODE -ne 0) { throw "Morphe patch failed ($LASTEXITCODE)" }

Write-Host "Patched APK ready: $OutApk" -ForegroundColor Green

if ($Install) {
    Write-Host "[3/3] Installing onto connected ADB device/emulator..." -ForegroundColor Cyan
    & adb install -r -t $OutApk
    if ($LASTEXITCODE -ne 0) { throw "adb install failed ($LASTEXITCODE)" }
    Write-Host "Installed! Run: adb logcat -s MorpheTG-BW" -ForegroundColor Green
}
