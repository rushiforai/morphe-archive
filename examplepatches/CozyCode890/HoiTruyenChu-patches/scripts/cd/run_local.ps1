# Runs the CD checks of the Release workflow on this PC (same scripts as GitHub Actions).
#
#   .\scripts\cd\run_local.ps1                      # static + unit + build + patch + emulator smoke
#   .\scripts\cd\run_local.ps1 -SkipSmoke           # no emulator
#   .\scripts\cd\run_local.ps1 -Serial emulator-5560 -Only startup,reader
#
# Original apps: ..\apks\app-*.apk (next to the repository); keystore: ~\Downloads\Morphe.keystore.
# Needs JDK 21, the Android SDK, `gh` logged in (read:packages, for the Morphe Gradle plugin) and, for
# the smoke test, a booted emulator with internet (ANDROID_ADB_SERVER_PORT is respected, e.g. 5300).
param(
    [switch]$SkipSmoke,
    [switch]$SkipBuild,
    [string]$Serial = "emulator-5554",
    [string]$Only = "startup,settings,reader,titles"
)
$ErrorActionPreference = "Continue"
$repo = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Set-Location $repo
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $jdk = Get-ChildItem "C:\Program Files\Eclipse Adoptium\jdk-21*" -Directory -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
}
Remove-Item -Recurse -Force build\cd\report -ErrorAction SilentlyContinue

python scripts\cd\static_checks.py
python scripts\cd\unit_tests.py
$steps = @("static", "unit")
if (-not $SkipBuild) {
    $env:GITHUB_ACTOR = "x"; $env:GITHUB_TOKEN = (gh auth token)
    & .\gradlew.bat --no-daemon -q :patches:buildAndroid
    $built = $LASTEXITCODE -eq 0
    Remove-Item Env:GITHUB_TOKEN -ErrorAction SilentlyContinue
    if (-not $built) { Write-Host "[FAIL] Gradle build failed" -ForegroundColor Red }
}
python scripts\cd\patch_check.py
$steps += "patch"
if (-not $SkipSmoke) {
    foreach ($apk in Get-ChildItem build\cd\apk\*-test.apk) {
        python scripts\cd\smoke.py --apk $apk.FullName --serial $Serial --only $Only
    }
    $steps += "smoke"
}
Write-Host ""
python scripts\cd\summary.py @steps
exit $LASTEXITCODE
