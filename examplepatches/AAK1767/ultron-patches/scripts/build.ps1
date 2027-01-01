<#
.SYNOPSIS
    Builds the Ultron's Patches bundle (patches\build\libs\patches-<version>.mpp).

.DESCRIPTION
    Runs the wiring check, the extension's unit tests, the bundle build and the patches-list.json
    generation, in that order, and stops at the first failure. Commit patches-list.json with each
    release: Morphe Manager reads it from the repository root, and without it shows the source as unnamed.

    Requires JDK 21 and the Android SDK. Configure credentials only if your build requests them.

.PARAMETER Offline
    Build from the local Gradle cache only (fast; works once you have built before).

.EXAMPLE
    .\scripts\build.ps1 -Offline
#>
param([switch]$Offline)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root


# Gradle and javac write harmless notes ("uses a deprecated API") to stderr, which Windows PowerShell 5.1
# would turn into a terminating error under -ErrorAction Stop. Judge by the exit code instead.
function Gradle {
    $previous = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & .\gradlew.bat @args 2>&1 | ForEach-Object { Write-Host "$_" }
        return $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previous
    }
}
$extra = @('--no-daemon', '--console=plain')
if ($Offline) { $extra += '--offline' }

Write-Host '== wiring check' -ForegroundColor Cyan
python (Join-Path $PSScriptRoot 'check-wiring.py')
if ($LASTEXITCODE -ne 0) { throw 'The Kotlin patch and the Java extension no longer agree. See above.' }

Write-Host '== unit tests' -ForegroundColor Cyan
$code = Gradle ':extensions:instagram:testDebugUnitTest' @extra
if ($code -ne 0) { throw 'Unit tests failed.' }

Write-Host '== bundle' -ForegroundColor Cyan
$code = Gradle ':patches:buildAndroid' @extra
if ($code -ne 0) { throw 'The bundle did not build.' }

Write-Host '== patches-list.json' -ForegroundColor Cyan
$code = Gradle ':patches:generatePatchesList' @extra
if ($code -ne 0) { throw 'patches-list.json was not generated.' }

$bundle = Get-ChildItem (Join-Path $root 'patches\build\libs') -Filter 'patches-*.mpp' |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
Write-Host ''
Write-Host "Built: $($bundle.FullName)  ($([math]::Round($bundle.Length / 1KB)) KB)" -ForegroundColor Green