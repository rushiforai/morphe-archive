#Requires -Version 7.0
<#
.SYNOPSIS
    Laftel 프로세스와 패치 관련 태그만 걸러서 logcat 을 실시간으로 보여 준다.

.DESCRIPTION
    표시 조건 (기본):
      - PID 가 laftel.net.laftel 프로세스인 줄 (시작 시 'pidof', 이후 ActivityManager 의 "Start proc <pid>:laftel.net.laftel" 로 갱신)
      - 또는 태그가 LaftelPatches (extension Utils 로그), AndroidRuntime (크래시), ReactNativeJS, ReactNative, morphe* 인 줄
    -All 이면 거르지 않는다. 출력 형식은 'adb logcat -v threadtime'. E/F 는 빨강, W 는 노랑.
    UTF-8 로 디코딩하므로 한국어 로그도 깨지지 않는다. Ctrl+C 로 끝낸다.

.PARAMETER Clear
    시작 전에 logcat 버퍼를 비운다 (adb logcat -c).

.PARAMETER All
    필터 없이 전체 logcat.

.PARAMETER Serial
    adb 기기 serial.

.EXAMPLE
    .\scripts\logcat.ps1 -Clear
    버퍼를 비우고 Laftel/패치 로그만 본다. 이후 앱을 실행.

.EXAMPLE
    .\scripts\logcat.ps1 -All -Serial emulator-5554
#>
[CmdletBinding()]
param(
    [switch]$Clear,
    [switch]$All,
    [string]$Serial
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$pkg = $script:LaftelPackage
$adb = Find-Adb
if (-not $adb) { Stop-Script 'adb 를 찾을 수 없습니다.' -Hint 'setup-tools.ps1 -InstallAndroidSdk (platform-tools) 또는 adb.exe 를 PATH 에 추가' }
$dev = Select-AdbDevice -Adb $adb -Serial $Serial

if ($Clear) {
    $code = Invoke-NativeLive -FilePath $adb -ArgumentList @('-s', $dev, 'logcat', '-c')
    if ($code -ne 0) { Write-Warning "adb logcat -c 종료 코드 $code" }
}

$pids = [System.Collections.Generic.HashSet[string]]::new()
$r = Invoke-NativeCapture -FilePath $adb -ArgumentList @('-s', $dev, 'shell', 'pidof', $pkg) -TimeoutSec 30
foreach ($p in ($r.StdOut.Trim() -split '\s+')) { if ($p -match '^\d+$') { [void]$pids.Add($p) } }

$tags = @('LaftelPatches', 'AndroidRuntime', 'ReactNativeJS', 'ReactNative')
Write-Step "logcat ($dev)"
if ($All) { Write-Detail '필터 없음 (-All)' }
else {
    $pidText = if ($pids.Count) { ($pids -join ', ') } else { '(실행 중 아님: 앱을 시작하면 자동으로 추적)' }
    Write-Detail "PID: $pidText"
    Write-Detail ('태그: ' + (($tags + 'morphe*') -join ', '))
}
Write-Detail 'Ctrl+C 로 종료'

# threadtime: "MM-DD HH:MM:SS.mmm  PID  TID L TAG     : message"
$lineRx = [regex]'^\d\d-\d\d\s+\d\d:\d\d:\d\d\.\d+\s+(\d+)\s+(\d+)\s+([VDIWEFS])\s+(.*?)\s*:\s'
$startRx = [regex]("Start proc (\d+):" + [regex]::Escape($pkg) + '(?::[\w.]+)?/')
$tagSet = [System.Collections.Generic.HashSet[string]]::new([string[]]$tags)

$oldEncoding = [Console]::OutputEncoding
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
try {
    & $adb -s $dev logcat -v threadtime | ForEach-Object {
        $line = [string]$_
        $m = $lineRx.Match($line)
        if (-not $m.Success) {
            # 여러 줄 메시지(스택 트레이스 등)의 머리줄이 아닌 경우: -All 에서만 출력
            if ($All) { Write-Host $line }
            return
        }
        $linePid = $m.Groups[1].Value
        $level = $m.Groups[3].Value
        $tag = $m.Groups[4].Value
        $s = $startRx.Match($line)
        if ($s.Success -and $pids.Add($s.Groups[1].Value)) {
            Write-Host "---- $pkg 프로세스 시작: pid $($s.Groups[1].Value) ----" -ForegroundColor Cyan
        }
        $show = $All -or $pids.Contains($linePid) -or $tagSet.Contains($tag) -or $tag.StartsWith('morphe', [System.StringComparison]::OrdinalIgnoreCase)
        if (-not $show) { return }
        $color = switch ($level) {
            'F' { 'Red' }
            'E' { 'Red' }
            'W' { 'Yellow' }
            'I' { 'Gray' }
            default { 'DarkGray' }
        }
        if ($tag -eq $script:LaftelLogTag) { $color = if ($level -in 'E', 'F') { 'Red' } else { 'Green' } }
        Write-Host $line -ForegroundColor $color
    }
}
finally {
    [Console]::OutputEncoding = $oldEncoding
}
