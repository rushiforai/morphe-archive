#Requires -Version 7.0
<#
.SYNOPSIS
    패치된 APK 에서 x86_64 에뮬레이터 테스트 전용 사본을 만든다 (선택: adb install -r).

.DESCRIPTION
    결과 APK 는 arm64-v8a 전용이고 extractNativeLibs=false 다. x86_64 AVD 는 arm64 앱을 네이티브 브리지로
    실행하지만, SoLoader 가 APK 안의 lib/x86_64 를 찾다가 "couldn't find DSO to load: libreactnative.so" 로
    시작 직후 죽는다. 이 스크립트는 다음 순서로 에뮬레이터 전용 사본을 만든다.

      1. scripts\emulator\extractlibs.py : AndroidManifest 의 extractNativeLibs 를 true 로 바꾸고 서명 제거
      2. zipalign -P 16 4
      3. apksigner : work\emu\emu-test.p12 (로컬 전용 임시 키. 없으면 keytool 로 만든다)

    - 사본은 실기기 설치나 배포에 쓰지 않는다. 실기기는 scripts\install.ps1 로 원래 결과 APK 를 설치한다.
    - Morphe 키가 아니라 임시 키로 서명하므로, 기기에 다른 키로 서명된 라프텔이 있으면 -r 설치가 실패한다.
      그때는 사용자 확인을 받은 뒤 직접 adb uninstall 해야 한다 (앱 데이터 삭제). 이 스크립트는 제거하지 않는다.
    - work\emu\emu-test.p12 를 지우거나 바꾸면 다음 설치에 제거가 필요해진다. 키는 커밋하지 않는다 (work\ 는 git 제외).

.PARAMETER Apk
    입력 APK. 기본: work\out\laftel-<Version>-patched.apk

.PARAMETER Version
    기본 입력/출력 파일 이름에 쓰는 라프텔 버전. 기본 3.126.0

.PARAMETER Install
    만든 사본을 adb install -r 로 설치한다 (데이터 유지). 기기 상태를 바꾸므로 에이전트는 사용자 확인 후에만 쓴다.

.PARAMETER Serial
    adb 기기 serial. 기본: 연결된 기기가 하나면 그 기기.

.EXAMPLE
    .\scripts\emulator-apk.ps1
    work\emu\laftel-3.126.0-emulator.apk 생성.

.EXAMPLE
    .\scripts\emulator-apk.ps1 -Install -Serial emulator-5554
#>
[CmdletBinding()]
param(
    [string]$Apk,
    [ValidatePattern('^\d+(\.\d+)+$')]
    [string]$Version = '3.126.0',
    [switch]$Install,
    [string]$Serial
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
$outDir = Join-Path $root 'work\emu'
$keystore = Join-Path $outDir 'emu-test.p12'
$keyAlias = 'emu'
$keyPass = 'emutest'   # 로컬 테스트 전용 임시 키. 비밀이 아니다.

if (-not $Apk) { $Apk = Join-Path $root "work\out\laftel-$Version-patched.apk" }
$Apk = Resolve-UserPath $Apk
if (-not (Test-Path -LiteralPath $Apk)) {
    Stop-Script "입력 APK 가 없습니다: $Apk" -Hint '먼저 .\scripts\patch.ps1 로 패치하세요.'
}

Write-Step '사전 점검'
$python = Find-Python
if (-not $python) { Stop-Script 'Python 3.10+ 없음' -Hint 'scripts\setup-tools.ps1 -InstallPrereqs' }
$java = Find-Java
if (-not $java) { Stop-Script 'JDK 21+ 없음' -Hint 'scripts\setup-tools.ps1 -InstallPrereqs' }
$sdk = Find-AndroidSdk
if (-not $sdk -or -not $sdk.BuildTools) {
    Stop-Script "Android SDK build-tools $($script:RequiredBuildTools) 없음" -Hint 'scripts\setup-tools.ps1 -InstallAndroidSdk'
}
$bt = Join-Path $sdk.Path "build-tools\$($script:RequiredBuildTools)"
$zipalign = Join-Path $bt 'zipalign.exe'
$apksigner = Join-Path $bt 'apksigner.bat'
$keytool = Join-Path $java.Home 'bin\keytool.exe'
Write-Ok "build-tools: $bt"

New-Item -ItemType Directory -Force -Path $outDir | Out-Null
$unsigned = Join-Path $outDir "laftel-$Version-emulator-unsigned.apk"
$aligned = Join-Path $outDir "laftel-$Version-emulator-aligned.apk"
$out = Join-Path $outDir "laftel-$Version-emulator.apk"
foreach ($f in @($unsigned, $aligned, $out)) { if (Test-Path -LiteralPath $f) { Remove-Item -LiteralPath $f -Force } }

if (-not (Test-Path -LiteralPath $keystore)) {
    Write-Step "임시 테스트 키 생성: $keystore"
    Write-Detail '이 키로 처음 설치할 때 기기에 다른 키의 라프텔이 있으면 제거(데이터 삭제)가 필요합니다.'
    $r = Invoke-NativeLive -FilePath $keytool -ArgumentList @(
        '-genkeypair', '-keystore', $keystore, '-storetype', 'PKCS12', '-storepass', $keyPass, '-keypass', $keyPass,
        '-alias', $keyAlias, '-keyalg', 'RSA', '-keysize', '2048', '-validity', '3650',
        '-dname', 'CN=Laftel patches emulator test')
    if ($r -ne 0) { Stop-Script "keytool 실패 (exit $r)" }
}

Write-Step 'extractNativeLibs=true 사본'
$r = Invoke-NativeLive -FilePath $python.Exe -ArgumentList @('-I', (Join-Path $PSScriptRoot 'emulator\extractlibs.py'), $Apk, $unsigned)
if ($r -ne 0) { Stop-Script "extractlibs.py 실패 (exit $r)" }

Write-Step 'zipalign -P 16 4'
$r = Invoke-NativeLive -FilePath $zipalign -ArgumentList @('-f', '-P', '16', '4', $unsigned, $aligned)
if ($r -ne 0) { Stop-Script "zipalign 실패 (exit $r)" }

Write-Step 'apksigner sign'
$r = Invoke-NativeLive -FilePath $apksigner -ArgumentList @(
    'sign', '--ks', $keystore, '--ks-pass', "pass:$keyPass", '--ks-key-alias', $keyAlias, '--out', $out, $aligned)
if ($r -ne 0) { Stop-Script "apksigner 실패 (exit $r)" }
Remove-Item -LiteralPath $unsigned, $aligned -Force
Write-Ok "$out ($('{0:N0}' -f (Get-Item -LiteralPath $out).Length) bytes)"

if ($Install) {
    $adb = Find-Adb
    if (-not $adb) { Stop-Script 'adb 없음' -Hint 'scripts\setup-tools.ps1 -InstallAndroidSdk' }
    $device = Select-AdbDevice -Adb $adb -Serial $Serial
    Write-Step "adb -s $device install -r (데이터 유지)"
    $r = Invoke-NativeCapture -FilePath $adb -ArgumentList @('-s', $device, 'install', '-r', $out) -TimeoutSec 600
    $text = ($r.StdOut + $r.StdErr).Trim()
    if ($r.ExitCode -ne 0 -or $text -notmatch 'Success') {
        $hint = if ($text -match 'UPDATE_INCOMPATIBLE') {
            '기기의 라프텔이 다른 키로 서명되어 있습니다. 사용자 확인 후 adb uninstall laftel.net.laftel (데이터 삭제) 뒤 다시 실행하세요.'
        }
        else { '' }
        Stop-Script "설치 실패: $text" -Hint $hint
    }
    Write-Ok '설치 완료'
}

Write-Host ''
Write-Host '다음: 기기 테스트는 docs\device-testing.md (Codex CLI) 를 따릅니다.'
