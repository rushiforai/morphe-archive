# Builds the F4T patch bundle (.mpp) from the current working tree.
#
# Usage:
#   .\build.ps1                 # offline build, minified (release)
#   .\build.ps1 -NoMinify       # skip R8 minification (readable stack traces)
#   .\build.ps1 -Online         # allow Gradle to resolve dependencies online
#   .\build.ps1 --stacktrace    # extra args are forwarded to Gradle
#
# JAVA_HOME is auto-detected: existing JAVA_HOME -> ~/.gradle/jdks -> Android Studio JBR.

param(
    [switch]$NoMinify,
    [switch]$Online,
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$GradleArgs
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Push-Location $repoRoot
try {
    function Test-Jdk([string]$path) {
        if ([string]::IsNullOrWhiteSpace($path)) { return $false }
        return Test-Path (Join-Path $path 'bin\java.exe')
    }

    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }

    $jdksDir = Join-Path $env:USERPROFILE '.gradle\jdks'
    if (Test-Path $jdksDir) {
        $candidates += Get-ChildItem $jdksDir -Directory |
            Where-Object { $_.Name -match 'adoptium|jdk|zulu|temurin' } |
            Sort-Object Name -Descending |
            ForEach-Object { $_.FullName }
    }
    $candidates += 'C:\Program Files\Android\Android Studio\jbr'
    $candidates += 'C:\Program Files\Java'

    $jdk = $candidates | Where-Object { (Test-Jdk $_) -and ($_ -match '21') } | Select-Object -First 1
    if (-not $jdk) {
        $jdk = $candidates | Where-Object { Test-Jdk $_ } | Select-Object -First 1
    }
    if (-not $jdk) {
        throw 'No JDK found. Set JAVA_HOME to a JDK 17+ installation.'
    }
    $env:JAVA_HOME = $jdk
    Write-Host "JAVA_HOME = $jdk"

    $gradleCommand = @('buildAndroid', '--console', 'plain')
    if (-not $Online) { $gradleCommand += '--offline' }
    if ($NoMinify) { $gradleCommand += '-PnoMinify=true' }
    if ($GradleArgs) { $gradleCommand += $GradleArgs }

    Write-Host ("Running: gradlew.bat " + ($gradleCommand -join ' '))
    & (Join-Path $repoRoot 'gradlew.bat') @gradleCommand
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    $mpp = Get-ChildItem (Join-Path $repoRoot 'patches\build\libs') -Filter '*.mpp' -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($mpp) {
        $hash = (Get-FileHash $mpp.FullName -Algorithm SHA256).Hash
        Write-Host ''
        Write-Host "Artifact: $($mpp.FullName)"
        Write-Host ("Size:     {0:N0} bytes" -f $mpp.Length)
        Write-Host "SHA256:   $hash"
    } else {
        Write-Warning 'Build succeeded but no .mpp was found under patches\build\libs.'
    }
}
finally {
    Pop-Location
}
