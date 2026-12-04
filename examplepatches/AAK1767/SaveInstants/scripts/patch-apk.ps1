<#
.SYNOPSIS
    Applies the Save Instants patch to an Instagram APK on this computer, with the Morphe desktop CLI.

.DESCRIPTION
    The quickest way to learn whether a NEW Instagram version still works, without a phone: the
    patcher's finders run against the real app, and a moved anchor stops with an error that names
    it (see docs\UPDATING.md for what each one means). A successful run proves the patch APPLIES;
    it does not prove the feature works. Install the result and use the checklist in UPDATING.md.

    The input must be a single APK. A split bundle (.apkm, .xapk) has to be merged first; Morphe
    Manager does that for you, which is why it is the easier route for a real install.

.PARAMETER Apk
    The Instagram APK.

.PARAMETER DesktopJar
    The Morphe desktop CLI jar (morphe-desktop-*.jar). Or set SAVEINSTANTS_DESKTOP_JAR.

.PARAMETER Force
    Pass -f to the CLI so it patches a version the patch does not list as supported. This is
    what you want for a new Instagram release.

.EXAMPLE
    .\scripts\patch-apk.ps1 -Apk C:\apks\instagram-new.apk -DesktopJar C:\tools\morphe-desktop.jar -Force
#>
param(
    [Parameter(Mandatory = $true)][string]$Apk,
    [string]$DesktopJar = $env:SAVEINSTANTS_DESKTOP_JAR,
    [switch]$Force
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

if (-not (Test-Path -LiteralPath $Apk -PathType Leaf)) { throw "No APK at $Apk" }
if ($Apk -match '\.(apkm|xapk|apks)$') { throw 'Merge the split bundle into one APK first (Morphe Manager does this), then pass that.' }
if (-not $DesktopJar -or -not (Test-Path -LiteralPath $DesktopJar -PathType Leaf)) {
    throw 'Pass -DesktopJar <morphe-desktop-*.jar>, or set SAVEINSTANTS_DESKTOP_JAR.'
}
$bundle = Get-ChildItem (Join-Path $root 'patches\build\libs') -Filter 'patches-*.mpp' -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $bundle) { throw 'No bundle yet. Run .\scripts\build.ps1 first.' }

$out = Join-Path (Split-Path -Parent (Resolve-Path -LiteralPath $Apk)) ([IO.Path]::GetFileNameWithoutExtension($Apk) + '-saveinstants.apk')
$temp = Join-Path ([IO.Path]::GetTempPath()) ('saveinstants-' + [guid]::NewGuid().ToString('N'))

$cli = @('patch', '--exclusive', '--unsigned', '-p', $bundle.FullName, '-o', $out, '-t', $temp, '-e', 'Save Instants')
if ($Force) { $cli += '-f' }
$cli += (Resolve-Path -LiteralPath $Apk).Path

Write-Host "Bundle: $($bundle.Name)"
Write-Host "Output: $out"
$previous = $ErrorActionPreference
try {
    # The CLI logs on stderr, which Windows PowerShell 5.1 would turn into a terminating error.
    $ErrorActionPreference = 'Continue'
    & java -jar $DesktopJar @cli 2>&1 | ForEach-Object { "$_" }
    $code = $LASTEXITCODE
} finally {
    $ErrorActionPreference = $previous
    Remove-Item -LiteralPath $temp -Recurse -Force -ErrorAction SilentlyContinue
}

if ($code -ne 0 -or -not (Test-Path -LiteralPath $out)) {
    Write-Host ''
    Write-Host 'PATCHING FAILED. The error above names the anchor that moved; docs\UPDATING.md maps each one.' -ForegroundColor Red
    exit 1
}
Write-Host ''
Write-Host "Patched (unsigned): $out" -ForegroundColor Green
Write-Host 'It applies. Now install it and run the checklist in docs\UPDATING.md; applying is not the same as working.'