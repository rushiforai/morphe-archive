param(
    [string]$TranscribeDir = $env:TRANSCRIBE_DIR,
    [string]$AndroidSdk = $(if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA "Android\Sdk" }),
    [string]$NdkVersion = "27.1.12297006",
    [string]$CmakeVersion = "3.22.1",
    [string]$AndroidPlatform = "android-27",
    [string]$BuildRoot = "",
    [string]$OutDir = "",
    [bool]$CleanBuild = $true
)

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RepoRoot = (Resolve-Path (Join-Path $ScriptDir "..\..")).Path

if ([string]::IsNullOrWhiteSpace($TranscribeDir)) {
    throw "Set -TranscribeDir or TRANSCRIBE_DIR to a checkout of handy-computer/transcribe.cpp."
}
$TranscribeDir = (Resolve-Path $TranscribeDir).Path

$NdkDir = if ($env:ANDROID_NDK_HOME -and (Test-Path $env:ANDROID_NDK_HOME)) {
    $env:ANDROID_NDK_HOME
} else {
    Join-Path $AndroidSdk "ndk\$NdkVersion"
}
$Toolchain = Join-Path $NdkDir "build\cmake\android.toolchain.cmake"
if (-not (Test-Path $Toolchain)) {
    throw "Android NDK toolchain not found at $Toolchain"
}

$CmakeExe = Join-Path $AndroidSdk "cmake\$CmakeVersion\bin\cmake.exe"
$NinjaExe = Join-Path $AndroidSdk "cmake\$CmakeVersion\bin\ninja.exe"
if (-not (Test-Path $CmakeExe)) { $CmakeExe = "cmake" }
if (-not (Test-Path $NinjaExe)) { $NinjaExe = "ninja" }

$StripExe = Join-Path $NdkDir "toolchains\llvm\prebuilt\windows-x86_64\bin\llvm-strip.exe"

if ([string]::IsNullOrWhiteSpace($OutDir)) {
    $OutDir = Join-Path $RepoRoot "patches\src\main\resources\io\github\sabopura\violatv\playback\jni"
}

$CreatedTemp = $false
if ([string]::IsNullOrWhiteSpace($BuildRoot)) {
    $TempBase = if ($env:BUILD_TEMP -and (Test-Path $env:BUILD_TEMP)) { $env:BUILD_TEMP } else { [System.IO.Path]::GetTempPath() }
    $BuildRoot = Join-Path $TempBase ("violatv-asr-build-" + [Guid]::NewGuid().ToString("N").Substring(0, 8))
    $CreatedTemp = $true
}

$Abis = @("arm64-v8a", "x86_64")

try {
    foreach ($Abi in $Abis) {
        $AbiBuild = Join-Path $BuildRoot $Abi
        New-Item -ItemType Directory -Force -Path $AbiBuild | Out-Null

        Write-Host "Configuring libviolatv_asr.so for $Abi..."
        & $CmakeExe `
            -S $ScriptDir `
            -B $AbiBuild `
            -G Ninja `
            "-DCMAKE_MAKE_PROGRAM=$NinjaExe" `
            "-DCMAKE_TOOLCHAIN_FILE=$Toolchain" `
            "-DANDROID_ABI=$Abi" `
            "-DANDROID_PLATFORM=$AndroidPlatform" `
            "-DANDROID_STL=c++_static" `
            "-DCMAKE_BUILD_TYPE=Release" `
            "-DTRANSCRIBE_DIR=$TranscribeDir"
        if ($LASTEXITCODE -ne 0) {
            throw "CMake configure failed for $Abi (exit $LASTEXITCODE)"
        }

        Write-Host "Building libviolatv_asr.so for $Abi..."
        & $CmakeExe --build $AbiBuild --config Release --target violatv_asr --parallel
        if ($LASTEXITCODE -ne 0) {
            throw "CMake build failed for $Abi (exit $LASTEXITCODE)"
        }

        $BuiltSo = Join-Path $AbiBuild "libviolatv_asr.so"
        if (-not (Test-Path $BuiltSo)) {
            throw "Expected output missing: $BuiltSo"
        }
        if (Test-Path $StripExe) {
            & $StripExe --strip-unneeded $BuiltSo
            if ($LASTEXITCODE -ne 0) {
                throw "llvm-strip failed for $Abi (exit $LASTEXITCODE)"
            }
        }

        $DestDir = Join-Path $OutDir $Abi
        New-Item -ItemType Directory -Force -Path $DestDir | Out-Null
        $DestSo = Join-Path $DestDir "libviolatv_asr.so"
        Copy-Item -Force $BuiltSo $DestSo
        $Bytes = (Get-Item $DestSo).Length
        Write-Host "Installed $Abi/libviolatv_asr.so ($Bytes bytes)"
    }
} finally {
    if ($CleanBuild -and $CreatedTemp -and (Test-Path $BuildRoot)) {
        Remove-Item -Recurse -Force $BuildRoot
    }
}
