<#
.SYNOPSIS
    Looks inside an Instagram APK's code without jadx: list classes, find who loads a string, find who
    calls a method, and print a class's bytecode. It is how the anchors in this patch were found, and
    how you find them again when Instagram changes.

.DESCRIPTION
    Uses the dex library the Morphe patcher already brings, from your Gradle cache, so there is nothing
    to install (build the project once first so the cache is filled).

    Start with `prepare`, which unpacks the APK's dex files into analysis\ (git-ignored) and compiles the
    tool. The other commands search them. Output is smali-like: `invoke-static {v0}, Lfoo/Bar;->baz()V`.

    Patterns are case-INSENSITIVE regular expressions, except `dump`, which takes one exact class
    descriptor. Instagram's obfuscated names differ only by case in places (LX/02Lq vs LX/02lq), so
    for those use `dump` or read the dex name in the first column.

.EXAMPLE
    .\scripts\dex.ps1 prepare -Apk C:\apks\base.apk
    .\scripts\dex.ps1 classes '^Lcom/instagram/quicksnap/viewer/'
    .\scripts\dex.ps1 strings '"new_settings_session"'      # string constants are printed with quotes
    .\scripts\dex.ps1 refs 'InstantsVault;->noteMedia'      # who calls it
    .\scripts\dex.ps1 dump 'Lcom/instagram/quicksnap/viewer/viewmodel/QuickSnapConsumptionViewModel;'
#>
param(
    [Parameter(Mandatory = $true, Position = 0)][ValidateSet('prepare', 'classes', 'strings', 'refs', 'dump')][string]$Command,
    [Parameter(Position = 1)][string]$Pattern,
    [string]$Apk,
    [string]$Dir,
    [string]$DexFilter
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $Dir) { $Dir = Join-Path $root 'analysis' }
$toolDir = Join-Path $Dir 'tool'

function Get-Classpath {
    $cache = Join-Path $env:USERPROFILE '.gradle\caches\modules-2\files-2.1'
    $jars = @()
    $jars += Get-ChildItem (Join-Path $cache 'com.github.MorpheApp.smali') -Recurse -Filter '*.jar' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notmatch 'sources|javadoc' } | ForEach-Object FullName
    foreach ($spec in @(@('com.google.guava\guava', 'guava-*.jar'), @('com.google.guava\failureaccess', 'failureaccess-*.jar'), @('com.google.code.findbugs', 'jsr305-*.jar'))) {
        $jar = Get-ChildItem (Join-Path $cache $spec[0]) -Recurse -Filter $spec[1] -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -notmatch 'sources|javadoc' } | Sort-Object FullName -Descending | Select-Object -First 1
        if ($jar) { $jars += $jar.FullName }
    }
    if ($jars.Count -lt 4) { throw 'The dex library is not in your Gradle cache yet. Run .\scripts\build.ps1 once first.' }
    return ($jars -join ';')
}

if ($Command -eq 'prepare') {
    if (-not $Apk -or -not (Test-Path -LiteralPath $Apk)) { throw 'Pass -Apk <path to a single Instagram APK>.' }
    New-Item -ItemType Directory -Force $Dir, $toolDir | Out-Null
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $Apk).Path)
    try {
        Get-ChildItem $Dir -Filter 'classes*.dex' | Remove-Item -Force
        $count = 0
        foreach ($entry in $zip.Entries) {
            if ($entry.FullName -match '^classes\d*\.dex$') {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $Dir $entry.FullName), $true)
                $count++
            }
        }
    } finally { $zip.Dispose() }
    if ($count -eq 0) { throw 'No classes*.dex in that file. Is it a split bundle? Use the single base APK.' }
    Copy-Item (Join-Path $PSScriptRoot 'dextool\DexTool.java') $toolDir -Force
    $cp = Get-Classpath
    # javac's "uses a deprecated API" note goes to stderr, which Windows PowerShell 5.1 treats as a
    # terminating error under -ErrorAction Stop. Judge the compile by its exit code.
    Push-Location $toolDir
    $previous = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        $out = & javac -nowarn -cp $cp -d . DexTool.java 2>&1 | ForEach-Object { "$_" }
        $code = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previous
        Pop-Location
    }
    if ($code -ne 0 -or -not (Test-Path (Join-Path $toolDir 'DexTool.class'))) { throw "Compiling DexTool failed:`n$($out -join "`n")" }
    Write-Host "Unpacked $count dex files into $Dir and compiled the tool."
    return
}

if (-not (Test-Path (Join-Path $toolDir 'DexTool.class'))) { throw 'Run `.\scripts\dex.ps1 prepare -Apk <apk>` first.' }
if (-not $Pattern) { throw "Give a pattern (or, for dump, an exact class descriptor like 'Lfoo/Bar;')." }
$cp = (Get-Classpath) + ';' + $toolDir
$args2 = @('-Xmx6g', '-cp', $cp, 'DexTool', $Command, $Dir, $Pattern)
if ($DexFilter) { $args2 += $DexFilter }
$previous = $ErrorActionPreference
try {
    $ErrorActionPreference = 'Continue'
    & java @args2 2>&1 | ForEach-Object { "$_" }
} finally { $ErrorActionPreference = $previous }