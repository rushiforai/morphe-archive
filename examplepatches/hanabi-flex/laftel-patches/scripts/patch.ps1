#Requires -Version 7.0
<#
.SYNOPSIS
    Morphe Desktop CLI 로 apks\laftel.net.laftel-<ver>.apks 에 패치 번들을 적용한다.

.DESCRIPTION
    실행되는 명령 (요약):
      java -Xmx4g -jar tools\morphe-desktop\morphe-desktop-2.7.0-all.jar patch
           -p patches\build\libs [-e "<이름>"]... [-d "<이름>"]... [--exclusive] [--validate] [-f]
           [--disable-purge] [--options-file <json>]
           -o work\out\laftel-<ver>-patched.apk -t work\tmp -r work\out\result-<ver>.json
           apks\laftel.net.laftel-<ver>.apks [-i [serial]]
    - Morphe 가 split 번들(.apks)을 직접 병합하므로 사전 병합이 필요 없다. 결과는 arm64-v8a 전용 단일 APK.
    - -i/--install 은 인자 개수가 0..1 이라 바로 뒤의 위치 인자를 기기 serial 로 삼킨다. 그래서 APK 경로를 -i 앞에 둔다.
    - -p 에 디렉터리를 주면 Morphe 가 가장 최근 *.mpp (sources/javadoc 제외)를 고른다 (PowerShell 은 네이티브 exe 인자의 * 를 확장하지 않음).
    - 서명은 tools\morphe-desktop\morphe-data\morphe.keystore (자동 생성)를 계속 쓴다. 같은 키스토어를 유지해야 재설치 없이 업데이트된다.
    - 성공하면 scripts\analysis\check_apk.py 로 결과 APK 의 정렬/압축/서명 블록을 점검한다 (있을 때만).

.PARAMETER Version
    대상 versionName. 기본 3.126.0. 3.124.0 도 지원 대상이다.

.PARAMETER Include
    활성화할 패치 이름 (Morphe -e). 여러 개 가능.

.PARAMETER Exclude
    비활성화할 패치 이름 (Morphe -d). 여러 개 가능.

.PARAMETER Exclusive
    -Include 로 지정한 패치만 실행 (--exclusive).

.PARAMETER Validate
    모든 fingerprint 가 정확히 하나의 메서드에 매치되는지 검사 (--validate). 개발 중에는 항상 켜는 것을 권장.

.PARAMETER Force
    앱 버전 호환성 검사를 건너뜀 (Morphe -f). Compatibility 에 없는 버전을 시험할 때만.

.PARAMETER Install
    패치 후 Morphe 가 adb 로 설치 (-i). 기기 점검/오류 설명이 필요하면 대신 scripts\install.ps1 을 쓴다.

.PARAMETER Serial
    -Install 과 함께 쓸 adb 기기 serial.

.PARAMETER KeepTemp
    work\tmp 의 이번 실행 임시 파일을 남김 (--disable-purge).

.PARAMETER OptionsFile
    패치 옵션 JSON (--options-file). 없으면 Morphe 가 생성한다. 만들기: morphe-desktop options-create.

.EXAMPLE
    .\scripts\patch.ps1 -Validate
    기본 활성 패치를 3.126.0 에 적용하고 fingerprint 유일성을 검사.

.EXAMPLE
    .\scripts\patch.ps1 -Include "Disable telemetry" -Exclusive -Validate -KeepTemp
    한 패치만 적용하고 임시 파일을 남긴다.

.EXAMPLE
    .\scripts\patch.ps1 -Install -Serial R5CT12345AB
    패치 후 지정 기기에 설치.
#>
[CmdletBinding()]
param(
    [ValidatePattern('^\d+(\.\d+)+$')]
    [string]$Version = '3.126.0',
    [string[]]$Include = @(),
    [string[]]$Exclude = @(),
    [switch]$Exclusive,
    [switch]$Validate,
    [switch]$Force,
    [switch]$Install,
    [string]$Serial,
    [switch]$KeepTemp,
    [string]$OptionsFile
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
Write-Step "patch ${Version}: 사전 점검"

if ($Exclusive -and -not $Include.Count) { Stop-Script '-Exclusive 는 -Include 와 함께 써야 합니다 (아무 패치도 실행되지 않음).' }
if ($Serial -and -not $Install) { Write-Warning '-Serial 은 -Install 과 함께일 때만 쓰입니다. 설치만 하려면 scripts\install.ps1 -Serial 을 쓰세요.' }

$java = Find-Java
if (-not $java) {
    Stop-Script "JDK $($script:RequiredJavaMajor)+ 를 찾을 수 없습니다 (morphe-desktop 2.7.0 은 jvmToolchain(21))." -Hint (Get-JavaMissingHint)
}
Write-Ok "Java $($java.Version) $($java.Exe)"

$desktop = Get-ToolPath 'morphe-desktop' -Required
Write-Ok "morphe-desktop: $desktop"

$apks = Get-ApksPath -Version $Version
$libs = Join-Path $root 'patches\build\libs'
$mpp = Get-NewestMpp -Directory $libs
if (-not $mpp) { Stop-Script "패치 번들(.mpp)이 없습니다: $libs" -Hint '.\scripts\build.ps1 을 먼저 실행하세요.' }
Write-Ok ("patches: {0} ({1:yyyy-MM-dd HH:mm:ss})" -f $mpp.Name, $mpp.LastWriteTime)

$outDir = Join-Path $root 'work\out'
$tmpDir = Join-Path $root 'work\tmp'
New-Item -ItemType Directory -Force -Path $outDir, $tmpDir | Out-Null
$outApk = Join-Path $outDir "laftel-$Version-patched.apk"
$resultJson = Join-Path $outDir "result-$Version.json"
foreach ($stale in $outApk, $resultJson) {
    if (Test-Path -LiteralPath $stale) { Remove-Item -LiteralPath $stale -Force; Write-Detail "이전 결과 삭제: $stale" }
}

$optionsPath = $null
if ($OptionsFile) {
    $optionsPath = Resolve-UserPath -Path $OptionsFile
    if (-not (Test-Path -LiteralPath $optionsPath)) { Write-Detail "옵션 파일이 없어 Morphe 가 새로 만듭니다: $optionsPath" }
}

# --- 인자 구성 (순서 중요: 입력 APK 를 -i 앞에) ---
$cli = [System.Collections.Generic.List[string]]::new()
$cli.AddRange([string[]]@('-Xmx4g', '-jar', $desktop, 'patch', '-p', $libs))
foreach ($n in $Include) { $cli.Add('-e'); $cli.Add($n) }
foreach ($n in $Exclude) { $cli.Add('-d'); $cli.Add($n) }
if ($Exclusive) { $cli.Add('--exclusive') }
if ($Validate) { $cli.Add('--validate') }
if ($Force) { $cli.Add('-f') }
if ($KeepTemp) { $cli.Add('--disable-purge') }
if ($optionsPath) { $cli.Add('--options-file'); $cli.Add($optionsPath) }
$cli.AddRange([string[]]@('-o', $outApk, '-t', $tmpDir, '-r', $resultJson))
$cli.Add($apks)
if ($Install) {
    $cli.Add('-i')
    if ($Serial) { $cli.Add($Serial) }
}

Write-Step 'morphe-desktop patch'
$sw = [System.Diagnostics.Stopwatch]::StartNew()
$code = Invoke-NativeLive -FilePath $java.Exe -ArgumentList $cli.ToArray() -WorkingDirectory $root
$sw.Stop()

if ($code -ne 0) {
    $hints = @(
        "결과 파일: $resultJson",
        "로그: $(Join-Path (Split-Path -Parent $desktop) 'morphe-data\logs')",
        'Failed to match the fingerprint -> 핑거프린트가 이 버전에서 깨짐 (work\<ver>\jadx 로 다시 분석)',
        'Extension "..." not found -> extension 모듈 빌드/이름 확인 (build.ps1 의 .mpe 경고)',
        '"needs Morphe patcher X" -> gradle\libs.versions.toml 의 morphe-patcher 를 2.9.0 으로 유지',
        '호환 버전 아님 -> Compatibility 에 버전 추가 또는 -Force (시험용)'
    )
    if ($Install) { $hints += '설치 단계 실패라면 scripts\install.ps1 -Apk 로 다시 설치하세요 (서명 불일치면 -UninstallFirst).' }
    Stop-Script "morphe-desktop patch 실패 (exit $code, $([math]::Round($sw.Elapsed.TotalSeconds))s)." -Hint $hints
}
if (-not (Test-Path -LiteralPath $outApk)) { Stop-Script "Morphe 는 성공을 보고했지만 출력이 없습니다: $outApk" }

$item = Get-Item -LiteralPath $outApk
Write-Ok ("{0} ({1:N0} bytes, {2:N0}s)" -f $outApk, $item.Length, $sw.Elapsed.TotalSeconds)
Write-Detail "sha256: $(Get-FileHashHex -Path $outApk)"
if (Test-Path -LiteralPath $resultJson) { Write-Detail "result: $resultJson" }

# --- 결과 APK 점검 ---
Write-Step 'check_apk.py'
$checkPy = Join-Path $root 'scripts\analysis\check_apk.py'
$checkFailed = $false
$python = Find-Python
if (-not (Test-Path -LiteralPath $checkPy)) { Write-Detail 'scripts\analysis\check_apk.py 없음 (건너뜀)' }
elseif (-not $python) { Write-Warning 'Python 3.10+ 가 없어 check_apk.py 를 건너뜁니다.' }
else {
    $c = Invoke-NativeLive -FilePath $python.Exe -ArgumentList @('-I', $checkPy, $outApk) -WorkingDirectory $root
    if ($c -ne 0) {
        $checkFailed = $true
        Write-Host "    [경고] check_apk.py 가 문제를 보고했습니다 (exit $c). 설치 전에 위 출력을 확인하세요." -ForegroundColor Red
    }
}

Write-Host ''
if (-not $Install) {
    Write-Host "다음: .\scripts\install.ps1 -Apk `"$outApk`"   (처음 설치 시 Play 버전과 서명이 달라 -UninstallFirst 필요)" -ForegroundColor Green
}
Write-Host '로그: .\scripts\logcat.ps1 -Clear' -ForegroundColor Green
if ($checkFailed) { exit 2 }
