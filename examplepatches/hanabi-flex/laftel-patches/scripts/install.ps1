#Requires -Version 7.0
<#
.SYNOPSIS
    패치된 APK 를 adb 로 기기에 설치한다 (adb install -r -d).

.DESCRIPTION
    - adb devices 에서 'device' 상태 기기가 정확히 하나여야 한다 (여러 대면 -Serial).
    - 기기 점검: ro.product.cpu.abi 에 arm64-v8a (결과 APK 는 arm64 전용), ro.build.version.sdk >= 26 (Morphe MIN_SUPPORTED_SDK).
    - Play 스토어 버전은 Laftel 키로, 패치본은 Morphe 키스토어로 서명되어 있어 처음에는
      INSTALL_FAILED_UPDATE_INCOMPATIBLE 로 실패한다. 이때 기존 앱을 지워야 하며(앱 데이터/로그인/다운로드 삭제),
      -UninstallFirst 로 다시 실행한다. 이후에는 같은 morphe.keystore 로 서명하는 한 -r 업데이트가 된다.
    - -UninstallFirst 는 ConfirmImpact High 라 확인을 묻는다 (-Confirm:$false 로 생략 가능, -WhatIf 로 미리 보기).

.PARAMETER Apk
    설치할 APK. 기본: work\out\laftel-3.124.0-patched.apk, 없으면 work\out 의 가장 최근 *.apk.

.PARAMETER Serial
    adb 기기 serial (adb devices 첫 열).

.PARAMETER UninstallFirst
    설치 전에 laftel.net.laftel 을 제거한다 (데이터 삭제, 되돌릴 수 없음).

.EXAMPLE
    .\scripts\install.ps1
    기본 패치 결과를 연결된 기기 하나에 설치.

.EXAMPLE
    .\scripts\install.ps1 -UninstallFirst
    Play 버전을 지우고(확인 후) 패치본을 설치. 최초 1회.

.EXAMPLE
    .\scripts\install.ps1 -Apk work\out\laftel-3.123.0-patched.apk -Serial emulator-5554
#>
[CmdletBinding(SupportsShouldProcess)]
param(
    [string]$Apk,
    [string]$Serial,
    [switch]$UninstallFirst
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
$pkg = $script:LaftelPackage

function Remove-LaftelPackage {
    <# 데이터가 지워지는 되돌릴 수 없는 작업이므로 ConfirmImpact High: 기본으로 확인을 묻는다 (-Confirm:$false 로 생략). #>
    [CmdletBinding(SupportsShouldProcess, ConfirmImpact = 'High')]
    param([string]$Adb, [string]$Device, [string]$Model)
    $target = "$pkg on $Device ($Model)"
    $action = 'adb uninstall (앱 데이터, 로그인, 오프라인 다운로드, CodePush 캐시 삭제. 되돌릴 수 없음)'
    if (-not $PSCmdlet.ShouldProcess($target, $action)) { return $false }
    Write-Step "adb uninstall $pkg"
    $u = Invoke-NativeCapture -FilePath $Adb -ArgumentList @('-s', $Device, 'uninstall', $pkg) -TimeoutSec 120
    $uText = ($u.StdOut + $u.StdErr).Trim()
    if ($u.ExitCode -ne 0 -or $uText -notmatch 'Success') {
        Stop-Script "제거 실패: $uText" -Hint '보안 폴더/업무 프로필 등 다른 사용자에 남은 사본이 있으면 거기서도 제거해야 합니다.'
    }
    Write-Ok '제거 완료'
    return $true
}

# --- APK ---
if (-not $Apk) {
    $default = Join-Path $root "work\out\laftel-$($script:LaftelDefaultVersion)-patched.apk"
    if (Test-Path -LiteralPath $default) { $Apk = $default }
    else {
        $newest = Get-ChildItem -LiteralPath (Join-Path $root 'work\out') -Filter '*.apk' -File -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
        if (-not $newest) { Stop-Script 'work\out 에 설치할 APK 가 없습니다.' -Hint '.\scripts\patch.ps1 을 먼저 실행하거나 -Apk 로 지정하세요.' }
        $Apk = $newest.FullName
    }
}
$Apk = Resolve-UserPath -Path $Apk
if (-not (Test-Path -LiteralPath $Apk -PathType Leaf)) { Stop-Script "APK 가 없습니다: $Apk" }
if ($Apk -like '*.apks' -or $Apk -like '*.xapk' -or $Apk -like '*.apkm') {
    Stop-Script '분할 번들은 이 스크립트로 설치하지 않습니다 (패치 결과는 단일 APK).' -Hint '원본 split 재설치: adb install-multiple -r work\<ver>\splits\*.apk (파일을 직접 나열)'
}
Write-Step 'install: 사전 점검'
Write-Ok ("APK: {0} ({1:N0} bytes, {2:yyyy-MM-dd HH:mm})" -f $Apk, (Get-Item -LiteralPath $Apk).Length, (Get-Item -LiteralPath $Apk).LastWriteTime)

# --- adb / 기기 ---
$adb = Find-Adb
if (-not $adb) { Stop-Script 'adb 를 찾을 수 없습니다.' -Hint @('setup-tools.ps1 -InstallAndroidSdk (platform-tools) 또는 adb.exe 를 PATH 에 추가') }
Write-Ok "adb: $adb"
$dev = Select-AdbDevice -Adb $adb -Serial $Serial
$model = Get-AdbProp -Adb $adb -Serial $dev -Name 'ro.product.model'
$abi = Get-AdbProp -Adb $adb -Serial $dev -Name 'ro.product.cpu.abi'
$abiList = Get-AdbProp -Adb $adb -Serial $dev -Name 'ro.product.cpu.abilist'
$sdkText = Get-AdbProp -Adb $adb -Serial $dev -Name 'ro.build.version.sdk'
$release = Get-AdbProp -Adb $adb -Serial $dev -Name 'ro.build.version.release'
Write-Ok "기기: $dev ($model, Android $release / API $sdkText, abi $abi)"

if ($abi -notmatch 'arm64-v8a') {
    if ($abiList -match 'arm64-v8a') {
        Write-Warning "기본 ABI 가 $abi 입니다 (abilist: $abiList). arm64 변환 계층에 의존하므로 동작이 보장되지 않습니다."
    }
    else {
        Stop-Script "이 기기는 arm64-v8a 가 아닙니다 (abi: $abi, abilist: $abiList)." -Hint '패치 결과에는 arm64-v8a 네이티브 라이브러리만 들어 있습니다 (원본 번들의 split 이 arm64 전용).'
    }
}
$sdkInt = 0
if (-not [int]::TryParse($sdkText, [ref]$sdkInt) -or $sdkInt -lt 26) {
    Stop-Script "Android API $sdkText 기기는 지원하지 않습니다 (API 26 이상 필요)."
}

# --- 기존 설치 확인 ---
$listing = Invoke-NativeCapture -FilePath $adb -ArgumentList @('-s', $dev, 'shell', 'pm', 'list', 'packages', '-i', $pkg) -TimeoutSec 60
$installedLine = ($listing.StdOut -split "`r?`n" | Where-Object { $_ -match "^package:$([regex]::Escape($pkg))(\s|$)" } | Select-Object -First 1)
if ($installedLine) { Write-Detail "현재 설치됨: $($installedLine.Trim())" } else { Write-Detail '현재 설치되어 있지 않음' }

if ($UninstallFirst) {
    if (-not $installedLine) { Write-Detail '-UninstallFirst: 설치되어 있지 않아 제거를 건너뜁니다.' }
    elseif (-not (Remove-LaftelPackage -Adb $adb -Device $dev -Model $model)) {
        if (-not $WhatIfPreference) {
            Stop-Script '제거를 취소했으므로 설치하지 않습니다.' -Hint '서명이 다른 기존 앱이 있으면 설치는 INSTALL_FAILED_UPDATE_INCOMPATIBLE 로 실패합니다.'
        }
    }
}

# --- 설치 (ConfirmImpact Medium: 확인 없이 진행, -WhatIf 만 존중) ---
if (-not $PSCmdlet.ShouldProcess("$Apk -> $dev", 'adb install -r -d')) { return }
Write-Step 'adb install -r -d'
Write-Detail '설치 중... (100MB 이상, 수십 초 걸릴 수 있음)'
$r = Invoke-NativeCapture -FilePath $adb -ArgumentList @('-s', $dev, 'install', '-r', '-d', $Apk) -TimeoutSec 900
$text = ($r.StdOut + "`n" + $r.StdErr).Trim()
foreach ($l in ($text -split "`r?`n" | Where-Object { $_.Trim() })) { Write-Detail $l }

if ($r.ExitCode -eq 0 -and $text -match '(?m)^Success') {
    Write-Ok "설치 완료: $pkg ($dev)"
    $dump = Invoke-NativeCapture -FilePath $adb -ArgumentList @('-s', $dev, 'shell', 'dumpsys', 'package', $pkg) -TimeoutSec 60
    $vn = [regex]::Match($dump.StdOut, 'versionName=(\S+)')
    if ($vn.Success) { Write-Detail "versionName=$($vn.Groups[1].Value)" }
    Write-Host ''
    Write-Host '다음: .\scripts\logcat.ps1 -Clear  (앱 실행 후 로그 확인)' -ForegroundColor Green
    Write-Host '참고: 재서명 때문에 Google/Kakao/Facebook 로그인, 결제가 실패할 수 있습니다 (docs\workflow.md).' -ForegroundColor DarkYellow
    exit 0
}

$failure = [regex]::Match($text, 'INSTALL_[A-Z_]+|Failure \[[^\]]+\]')
$code = if ($failure.Success) { $failure.Value } else { "exit $($r.ExitCode)" }
switch -Regex ($text) {
    'INSTALL_FAILED_UPDATE_INCOMPATIBLE' {
        Stop-Script "설치 실패: $code (기존 앱과 서명이 다름)" -Hint @(
            '기기에 Play 스토어(또는 다른 키로 서명된) Laftel 이 있습니다. 서명이 다른 APK 로는 업데이트할 수 없습니다.',
            '기존 앱을 제거해야 합니다: 앱 데이터, 로그인, 오프라인 다운로드가 모두 삭제됩니다.',
            '동의한다면: .\scripts\install.ps1 -UninstallFirst' + $(if ($Serial) { " -Serial $Serial" } else { '' }),
            '보안 폴더/업무 프로필에 사본이 있으면 그것도 제거해야 합니다. Play 스토어 자동 업데이트도 끄세요.'
        )
    }
    'INSTALL_FAILED_NO_MATCHING_ABIS' { Stop-Script "설치 실패: $code" -Hint 'arm64-v8a 기기가 아닙니다.' }
    'INSTALL_PARSE_FAILED_NO_CERTIFICATES|INSTALL_PARSE_FAILED_UNEXPECTED_EXCEPTION' { Stop-Script "설치 실패: $code" -Hint '서명되지 않았거나 손상된 APK 입니다. patch.ps1 을 다시 실행하세요 (--unsigned 를 쓰지 않음).' }
    'INSTALL_FAILED_USER_RESTRICTED' { Stop-Script "설치 실패: $code" -Hint '기기에서 USB 설치를 거부했습니다 (일부 제조사: 개발자 옵션 > USB 를 통해 설치 허용).' }
    'INSTALL_FAILED_INSUFFICIENT_STORAGE' { Stop-Script "설치 실패: $code" -Hint '기기 저장 공간을 확보하세요.' }
    'INSTALL_FAILED_VERSION_DOWNGRADE' { Stop-Script "설치 실패: $code" -Hint '더 높은 versionCode 가 설치되어 있습니다. -UninstallFirst 로 제거 후 설치하세요 (데이터 삭제).' }
    default { Stop-Script "설치 실패: $code" -Hint '위 adb 출력을 확인하세요.' }
}
