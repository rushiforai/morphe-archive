<#
.SYNOPSIS
    Builds, tests and installs the patches. See docs/development.md.
.EXAMPLE
    .\scripts\dev.ps1 doctor
.EXAMPLE
    .\scripts\dev.ps1 patch -Patches "Ghost mode,Reveal spoilers"
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet('doctor', 'build', 'test', 'download', 'patch', 'install', 'log')]
    [string] $Command,

    # The APK to patch. The official release by default.
    [string] $Apk,
    # Only apply these patches, separated by commas.
    [string] $Patches,
    # Apply each patch alone. Creates no APK.
    [switch] $Separately
)

# This file only has ASCII characters, because Windows PowerShell 5.1 reads others wrong.
$ErrorActionPreference = 'Stop'

$TelegramX = @{
    Url     = 'https://github.com/TGX-Android/Telegram-X/releases/download/v0.29.3.1840-beta/Telegram-X-0.29.3.1840-beta.apk'
    File    = 'Telegram-X-0.29.3.1840.apk'
    Sha256  = '61988cfb2b00d96e93905dd2bd9374be9c16944b78b359e9b1b482b59f9302f6'
    Package = 'org.thunderdog.challegram'
}

$Root = Split-Path -Parent $PSScriptRoot
$OnWindows = $env:OS -eq 'Windows_NT'
$DownloadedApk = Join-Path (Join-Path $Root '.dev') $TelegramX.File
$PatchedFolder = Join-Path $Root 'patches/build/patched'

function Find-AndroidSdk {
    $folders = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT)
    if ($env:LOCALAPPDATA) { $folders += Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    $folders += Join-Path $HOME 'Android/Sdk'
    $folders += Join-Path $HOME 'Library/Android/sdk'

    foreach ($folder in $folders) {
        if ($folder -and (Test-Path -LiteralPath (Join-Path $folder 'platforms'))) { return $folder }
    }
    return $null
}

function Find-Adb {
    $name = if ($OnWindows) { 'adb.exe' } else { 'adb' }
    $sdk = Find-AndroidSdk
    if ($sdk) {
        $adb = Join-Path (Join-Path $sdk 'platform-tools') $name
        if (Test-Path -LiteralPath $adb) { return $adb }
    }
    $inPath = Get-Command $name -ErrorAction SilentlyContinue
    if ($inPath) { return $inPath.Source }
    throw 'adb was not found. Install the "Android SDK Platform-Tools".'
}

# The major version of Java that Gradle will use, or 0.
function Get-JavaVersion {
    $java = 'java'
    if ($env:JAVA_HOME) { $java = Join-Path $env:JAVA_HOME 'bin/java' }
    try {
        # Java writes this to the error stream, which Windows PowerShell would turn into an exception.
        $previous = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        $output = (& $java -version 2>&1 | Out-String)
    } catch {
        return 0
    } finally {
        $ErrorActionPreference = $previous
    }
    if ($output -match 'version "(\d+)') { return [int] $Matches[1] }
    return 0
}

function Invoke-Gradle {
    param([string[]] $Arguments)

    $sdk = Find-AndroidSdk
    if (-not $sdk) { throw 'The Android SDK was not found. Run "doctor" to see what is missing.' }
    $env:ANDROID_HOME = $sdk

    $gradlew = Join-Path $Root $(if ($OnWindows) { 'gradlew.bat' } else { 'gradlew' })
    Push-Location $Root
    try {
        & $gradlew @Arguments
        if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
}

function Invoke-Doctor {
    $script:missing = 0
    function Write-Check([string] $Name, [bool] $Ok, [string] $Help, [bool] $Required = $true) {
        if ($Ok) {
            Write-Host "  [ok]       $Name" -ForegroundColor Green
        } elseif ($Required) {
            $script:missing++
            Write-Host "  [missing]  $Name. $Help" -ForegroundColor Red
        } else {
            Write-Host "  [optional] $Name. $Help" -ForegroundColor Yellow
        }
    }

    $sdk = Find-AndroidSdk
    $buildTools = $sdk -and (Test-Path -LiteralPath (Join-Path $sdk 'build-tools'))
    $java = Get-JavaVersion
    $adb = $true
    try { Find-Adb | Out-Null } catch { $adb = $false }

    Write-Check 'Git' ([bool](Get-Command git -ErrorAction SilentlyContinue)) 'Install it from https://git-scm.com'
    Write-Check 'JDK 17 or newer' ($java -ge 17) "Found version $java. Install 21 from https://adoptium.net"
    Write-Check 'Android SDK' ([bool] $sdk) 'Install Android Studio, or set ANDROID_HOME'
    Write-Check 'Android SDK build tools' ([bool] $buildTools) 'Install them with the SDK Manager. They verify the patched APK.'
    Write-Check 'adb' $adb 'Needed for "install" and "log"' $false
    $python = (Get-Command python -ErrorAction SilentlyContinue) -or (Get-Command python3 -ErrorAction SilentlyContinue)
    Write-Check 'Python 3' ([bool] $python) 'Only needed to update the TDLib stub' $false

    if ($script:missing -gt 0) { throw "$($script:missing) required tool(s) missing" }
}

function Test-Sha256([string] $File) {
    return (Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -eq $TelegramX.Sha256
}

function Invoke-Download {
    if ((Test-Path -LiteralPath $DownloadedApk) -and (Test-Sha256 $DownloadedApk)) {
        Write-Host "Already downloaded: $DownloadedApk"
        return
    }

    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $DownloadedApk) | Out-Null
    $partial = "$DownloadedApk.partial"
    Write-Host "Downloading $($TelegramX.Url)"
    [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
    # The progress bar of Windows PowerShell makes downloads many times slower.
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest -Uri $TelegramX.Url -OutFile $partial -UseBasicParsing

    if (-not (Test-Sha256 $partial)) {
        Remove-Item -LiteralPath $partial
        throw 'The downloaded APK does not have the expected SHA-256, so it was deleted'
    }
    Move-Item -LiteralPath $partial -Destination $DownloadedApk -Force
    Write-Host "Downloaded: $DownloadedApk"
}

function Invoke-Patch {
    if ($Apk) {
        $file = (Resolve-Path -LiteralPath $Apk).ProviderPath
    } else {
        Invoke-Download
        $file = $DownloadedApk
    }

    $arguments = @(':patches:patchApk', "-Papk=$file")
    if ($Patches) { $arguments += "-Ppatches=$Patches" }
    if ($Separately) { $arguments += '-Pseparately=true' }
    Invoke-Gradle $arguments
}

function Invoke-Install {
    $patched = Get-ChildItem -Path $PatchedFolder -Filter '*-patched.apk' -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $patched) { throw 'There is no patched APK. Run "patch" first.' }

    Write-Host "Installing $($patched.Name)"
    $output = (& (Find-Adb) install -r $patched.FullName | Out-String)
    Write-Host $output
    if ($output -match 'INSTALL_FAILED_UPDATE_INCOMPATIBLE') {
        throw 'Telegram X is installed with another signature. Uninstall it first, which also removes its data.'
    }
    if ($output -notmatch 'Success') { throw 'adb could not install the APK' }
}

function Invoke-Log {
    Write-Host 'Press Ctrl+C to stop'
    & (Find-Adb) logcat -v time | Select-String -Pattern 'morphe: ', 'AndroidRuntime', $TelegramX.Package
}

try {
    switch ($Command) {
        'doctor' { Invoke-Doctor }
        'build' { Invoke-Gradle ':patches:buildAndroid' }
        'test' { Invoke-Gradle ':extensions:extension:testDebugUnitTest' }
        'download' { Invoke-Download }
        'patch' { Invoke-Patch }
        'install' { Invoke-Install }
        'log' { Invoke-Log }
    }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
