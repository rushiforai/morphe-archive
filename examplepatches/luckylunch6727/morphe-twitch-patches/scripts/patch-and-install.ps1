<#
.SYNOPSIS
    Builds the patches, patches the Twitch APKM with the Morphe Desktop CLI and installs it with adb.

.EXAMPLE
    ./scripts/patch-and-install.ps1
    ./scripts/patch-and-install.ps1 -Apk apk/twitch.apkm -Serial emulator-5554
    ./scripts/patch-and-install.ps1 -NoInstall
#>
param(
    # APKM (or APK) to patch. Default: the newest *.apkm in apk/.
    [string]$Apk,
    # adb device serial. Default: the only connected device.
    [string]$Serial,
    # Only build and patch, do not install.
    [switch]$NoInstall,
    # Skip the Gradle build and use the existing .mpp.
    [switch]$SkipBuild,
    # Morphe Desktop version to download if it is missing.
    [string]$CliVersion = "2.5.0"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

function Step($text) { Write-Host "==> $text" -ForegroundColor Cyan }

# 1. Build.
if (-not $SkipBuild) {
    Step "Building patches"
    & "$Root\gradlew.bat" build --console=plain -q
    if ($LASTEXITCODE -ne 0) { throw "Gradle build failed." }
}
$Mpp = Get-ChildItem "$Root\patches\build\libs\*.mpp" |
        Where-Object { $_.Name -notmatch "-(sources|javadoc)\.mpp$" } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $Mpp) { throw "No .mpp found in patches/build/libs. Run without -SkipBuild." }

# 2. Morphe Desktop CLI.
$Cli = Get-ChildItem "$Root\tools\morphe-desktop-*-all.jar" -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $Cli) {
    Step "Downloading Morphe Desktop $CliVersion"
    New-Item -ItemType Directory -Force "$Root\tools" | Out-Null
    $name = "morphe-desktop-$CliVersion-all.jar"
    $url = "https://github.com/MorpheApp/morphe-desktop/releases/download/v$CliVersion/$name"
    Invoke-WebRequest -Uri $url -OutFile "$Root\tools\$name" -UseBasicParsing
    $Cli = Get-Item "$Root\tools\$name"
}

# 3. Input APKM.
if (-not $Apk) {
    $found = Get-ChildItem "$Root\apk\*.apkm", "$Root\apk\*.apk" -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $found) { throw "Put the Twitch 32.3.0 .apkm into apk/ or pass -Apk." }
    $Apk = $found.FullName
}

# 4. Patch. The CLI keeps its signing key in tools/morphe-data/morphe.keystore.
#    Keep that file: updates of the patched app must be signed with the same key.
$Out = "$Root\build\patched\twitch-patched.apk"
New-Item -ItemType Directory -Force (Split-Path $Out) | Out-Null
Step "Patching $(Split-Path -Leaf $Apk)"
java -jar $Cli.FullName patch -p $Mpp.FullName -o $Out -t "$Root\build\patch-tmp" $Apk
if ($LASTEXITCODE -ne 0) { throw "Patching failed." }

if ($NoInstall) {
    Step "Done: $Out"
    exit 0
}

# 5. Install.
$devices = @(adb devices | Select-String "\tdevice$" | ForEach-Object { ($_ -split "\t")[0] })
if ($devices.Count -eq 0) { throw "No adb device. Connect the phone with USB debugging on, or use -NoInstall." }
if (-not $Serial) {
    if ($devices.Count -gt 1) { throw "Several devices are connected. Pass -Serial: $($devices -join ', ')" }
    $Serial = $devices[0]
}
Step "Installing to $Serial"
$result = adb -s $Serial install -r $Out 2>&1 | Out-String
Write-Host $result
if ($result -match "INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match") {
    Write-Host "The installed Twitch is signed with another key (for example the Play Store version)." -ForegroundColor Yellow
    Write-Host "Uninstall it first:  adb -s $Serial uninstall tv.twitch.android.app" -ForegroundColor Yellow
    exit 1
}
if ($result -notmatch "Success") { throw "Install failed." }
Step "Installed."
