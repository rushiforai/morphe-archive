# Builds tv-remote-patches.mpp: a Morphe patch bundle with the "TV remote navigation" patch.
#
#   .\build.ps1 -MorpheJar <path to morphe-desktop-*-all.jar> -R8Jar <path to r8.jar> [-Jdk <JDK 17+ folder>]
#
# The jar paths can also come from the MORPHE_JAR and R8_JAR environment variables.
param(
    [string]$MorpheJar = $env:MORPHE_JAR,
    [string]$R8Jar     = $env:R8_JAR,
    [string]$Jdk       = $(if ($env:JAVA_HOME) { $env:JAVA_HOME } else {
        (Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -ErrorAction SilentlyContinue |
            Where-Object Name -like 'jdk-2*' | Sort-Object Name -Descending | Select-Object -First 1).FullName })
)
$ErrorActionPreference = 'Stop'
foreach ($p in @{ MorpheJar = $MorpheJar; R8Jar = $R8Jar; Jdk = $Jdk }.GetEnumerator()) {
    if (-not $p.Value -or -not (Test-Path $p.Value)) { throw "Set -$($p.Key) (see the comment at the top of build.ps1)." }
}
$root   = $PSScriptRoot
$jdk    = $Jdk
$javac  = Join-Path $jdk 'bin\javac.exe'
$jarExe = Join-Path $jdk 'bin\jar.exe'
$java   = Join-Path $jdk 'bin\java.exe'
$morphe = $MorpheJar
$r8     = $R8Jar
$out    = Join-Path $root 'build'

if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force "$out\stubs", "$out\ext-classes" | Out-Null

function Invoke-Tool { param([string]$exe, [string[]]$toolArgs)
    & $exe @toolArgs
    if ($LASTEXITCODE -ne 0) { throw "$([IO.Path]::GetFileName($exe)) failed with exit code $LASTEXITCODE" }
}

# 1. Compile-only Android stubs.
$stubSrc = Get-ChildItem "$root\extension\stubs" -Recurse -Filter *.java | ForEach-Object FullName
Invoke-Tool $javac (@('--release', '11', '-nowarn', '-d', "$out\stubs") + $stubSrc)
Invoke-Tool $jarExe @('cf', "$out\android-stubs.jar", '-C', "$out\stubs", '.')

# 2. Extension classes -> one dex (.mpe) per extension package, so each patch adds only its own classes.
$extSrc = Get-ChildItem "$root\extension\src" -Recurse -Filter *.java | ForEach-Object FullName
Invoke-Tool $javac (@('--release', '11', '-cp', "$out\android-stubs.jar", '-d', "$out\ext-classes") + $extSrc)
foreach ($ext in Get-ChildItem "$out\ext-classes\app\morphe\extension" -Directory) {
    $name = $ext.Name
    New-Item -ItemType Directory -Force "$out\dex-$name", "$out\bundle\extensions\$name" | Out-Null
    $extClasses = Get-ChildItem $ext.FullName -Recurse -Filter *.class | ForEach-Object FullName
    Invoke-Tool $java (@('-cp', $r8, 'com.android.tools.r8.D8', '--release', '--min-api', '26',
        '--lib', $jdk, '--lib', "$out\android-stubs.jar", '--output', "$out\dex-$name") + $extClasses)
    Copy-Item "$out\dex-$name\classes.dex" "$out\bundle\extensions\$name\$name.mpe"
}

# 3. Patch classes, compiled against the patcher inside Morphe Desktop.
$patchSrc = Get-ChildItem "$root\patch\src" -Recurse -Filter *.java | ForEach-Object FullName
Invoke-Tool $javac (@('--release', '17', '-cp', $morphe, '-d', "$out\bundle") + $patchSrc)

# 3b. The same patch classes as DEX, for Morphe Manager on Android (Desktop uses the .class files).
New-Item -ItemType Directory -Force "$out\patch-dex" | Out-Null
$patchClasses = Get-ChildItem "$out\bundle" -Recurse -Filter *.class | ForEach-Object FullName
Invoke-Tool $java (@('-cp', $r8, 'com.android.tools.r8.D8', '--release', '--min-api', '26',
    '--lib', $jdk, '--classpath', $morphe, '--output', "$out\patch-dex") + $patchClasses)
Copy-Item "$out\patch-dex\classes.dex" "$out\bundle\classes.dex"

# 4. Bundle.
@"
Manifest-Version: 1.0
Name: TV remote patches
Description: Makes YouTube Music usable with a TV remote and stops the Continue watching pause
Version: 0.1.4
Author: deernet
License: GPLv3
Patcher-Version: 2.8.2
"@ | Set-Content -Encoding ascii "$out\manifest.txt"
Invoke-Tool $jarExe @('cfm', "$root\tv-remote-patches.mpp", "$out\manifest.txt", '-C', "$out\bundle", '.')
Write-Host "Built $root\tv-remote-patches.mpp"
