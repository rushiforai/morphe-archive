#Requires -Version 7.0
<#
.SYNOPSIS
    원본 .apks 를 work\<ver>\ 에 풀고 분석용 산출물(Hermes 디스어셈블, jadx 소스, info.json)을 만든다.

.DESCRIPTION
    입력: apks\laftel.net.laftel-<ver>.apks (SAI / Swift Backup split set)
    산출물 (이미 있으면 건너뜀, -Force 면 다시 만듦):
      work\<ver>\splits\                      .apks 를 System32\tar.exe 로 푼 원본 split (Expand-Archive 는 .zip 확장자만 받음)
      work\<ver>\hermes\index.android.bundle  splits\base.apk 에서 꺼낸 Hermes 번들 (3.126.0: HBC v99, 3.124.0: v98)
      work\<ver>\hermes\bundle.hasm           hermesc -b -dump-bytecode 출력 (문자열 테이블 + 함수 디스어셈블)
      work\<ver>\hermes\bundle.raw.hasm       같은 덤프를 -pretty=false 로 (명령어 오프셋 포함, hbcfn.py 가 사용)
      work\<ver>\hermes\bundle.decompiled.js  (-Decompile) hermes-dec hbc-decompiler 의사 JS (읽기 전용)
      work\<ver>\jadx\                        jadx 출력 (sources\, resources\). --deobf 없음: 이름이 smali 디스크립터와 일치
      work\<ver>\merged.apk                   (-Merge) APKEditor 병합본 (분석 전용, 서명 없음)
      work\<ver>\AndroidManifest.xml          scripts\analysis\manifest.py 가 있으면 생성
      work\<ver>\apkinfo.txt                  scripts\analysis\apkinfo.py 가 있으면 생성
      work\<ver>\info.json                    버전/해시/산출물 요약
    중간 산출물은 *.part 에 쓴 뒤 이름을 바꾸므로, 중단돼도 반쯤 만든 결과를 "완료"로 착각하지 않는다.

.PARAMETER Version
    versionName. 기본 3.126.0 (패치 대상). 3.124.0 도 패치 대상, 3.123.0 은 비교용.

.PARAMETER SkipJadx
    jadx 디컴파일을 건너뛴다 (Java 불필요).

.PARAMETER SkipHermes
    번들 추출 / hasm / 디컴파일을 모두 건너뛴다.

.PARAMETER Decompile
    hermes-dec 의 hbc-decompiler 로 bundle.decompiled.js 를 만든다 (setup-tools.ps1 -WithHermesDec 필요, 약 77MB).

.PARAMETER Merge
    APKEditor 로 merged.apk 를 만든다 (setup-tools.ps1 -WithApkEditor 필요). 패치에는 필요 없다 (Morphe 가 직접 병합).

.PARAMETER Force
    이미 있는 산출물도 다시 만든다.

.PARAMETER JadxPath
    tools.lock.json 대신 쓸 jadx 실행 파일 (bin\jadx.bat).

.PARAMETER HermescPath
    tools.lock.json 대신 쓸 hermesc.exe (번들과 HBC 버전이 같아야 함). 기본은 번들 버전에 맞는 고정본을 자동 선택.

.EXAMPLE
    .\scripts\prepare-apk.ps1
    3.126.0 의 split / hasm / jadx / info.json 생성.

.EXAMPLE
    .\scripts\prepare-apk.ps1 -Version 3.123.0 -SkipJadx
    비교용 이전 버전의 Hermes 산출물만 만든다.

.EXAMPLE
    .\scripts\prepare-apk.ps1 -Decompile -Merge -Force
    모든 산출물을 새로 만든다.
#>
[CmdletBinding()]
param(
    [ValidatePattern('^\d+(\.\d+)+$')]
    [string]$Version = '3.126.0',
    [switch]$SkipJadx,
    [switch]$SkipHermes,
    [switch]$Decompile,
    [switch]$Merge,
    [switch]$Force,
    [string]$JadxPath,
    [string]$HermescPath
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
$apks = Get-ApksPath -Version $Version
$work = Get-WorkDir -Version $Version
$splitsDir = Join-Path $work 'splits'
$baseApk = Join-Path $splitsDir 'base.apk'
$hermesDir = Join-Path $work 'hermes'
$bundle = Join-Path $hermesDir 'index.android.bundle'
$hasm = Join-Path $hermesDir 'bundle.hasm'
$rawHasm = Join-Path $hermesDir 'bundle.raw.hasm'
$decompiled = Join-Path $hermesDir 'bundle.decompiled.js'
$jadxOut = Join-Path $work 'jadx'
$merged = Join-Path $work 'merged.apk'
$manifestOut = Join-Path $work 'AndroidManifest.xml'
$apkinfoOut = Join-Path $work 'apkinfo.txt'
$infoPath = Join-Path $work 'info.json'
$bundleEntry = 'assets/index.android.bundle'

function Test-NeedsRun {
    param([string]$Path)
    return ($Force -or -not (Test-Path -LiteralPath $Path))
}

function Remove-IfExists {
    param([string]$Path)
    if (Test-Path -LiteralPath $Path) { Remove-Item -LiteralPath $Path -Recurse -Force }
}

# ---------------------------------------------------------------------------
# 어떤 단계가 실제로 실행될지 먼저 정하고, 필요한 도구를 미리 확인 (fail fast)
# ---------------------------------------------------------------------------
$runSplits = Test-NeedsRun $baseApk
$runBundle = (-not $SkipHermes) -and (Test-NeedsRun $bundle)
$runHasm = (-not $SkipHermes) -and (Test-NeedsRun $hasm)
$runRawHasm = (-not $SkipHermes) -and (Test-NeedsRun $rawHasm)
$runDecompile = (-not $SkipHermes) -and $Decompile -and (Test-NeedsRun $decompiled)
$runJadx = (-not $SkipJadx) -and (Test-NeedsRun (Join-Path $jadxOut 'sources'))
$runMerge = $Merge -and (Test-NeedsRun $merged)

$hermesc = $null; $hermescVersion = $null
if (($runHasm -or $runRawHasm) -and $HermescPath) {
    if (-not (Test-Path -LiteralPath $HermescPath -PathType Leaf)) { Stop-Script "-HermescPath 파일이 없습니다: $HermescPath" }
    $hermesc = Resolve-UserPath -Path $HermescPath
    $hermescVersion = 'custom (-HermescPath)'
}
$hermesDecPython = $null
if ($runDecompile) {
    $null = Get-ToolPath 'hermes-dec' -Required
    $hermesDecPython = Join-Path $root ((Get-ToolEntry -Name 'hermes-dec').venv + '\Scripts\python.exe')
}
$jadx = $null; $jadxVersion = $null; $java = $null
if ($runJadx) {
    if ($JadxPath) {
        if (-not (Test-Path -LiteralPath $JadxPath -PathType Leaf)) { Stop-Script "-JadxPath 파일이 없습니다: $JadxPath" }
        $jadx = Resolve-UserPath -Path $JadxPath
        $jadxVersion = 'custom (-JadxPath)'
    }
    else {
        $jadx = Get-ToolPath 'jadx'
        if (-not $jadx) {
            Stop-Script 'jadx 가 설치되어 있지 않습니다 (tools\jadx\...).' -Hint @(
                '.\scripts\setup-tools.ps1   (jadx 1.5.7)',
                '다른 jadx 를 쓰려면 -JadxPath <bin\jadx.bat>',
                'jadx 단계를 건너뛰려면 -SkipJadx'
            )
        }
        $jadxVersion = (Get-ToolEntry -Name 'jadx').version
    }
}
$apkEditor = $null
if ($runMerge) { $apkEditor = Get-ToolPath 'apkeditor' -Required }
if ($runJadx -or $runMerge) {
    $java = Find-Java -MinimumMajor 11
    if (-not $java) {
        Stop-Script 'jadx / APKEditor 실행에 Java (11+, 프로젝트 표준 21) 가 필요합니다.' -Hint ((Get-JavaMissingHint) + '-SkipJadx 로 jadx 단계를 건너뛸 수 있습니다.')
    }
}

Write-Step "prepare-apk $Version"
Write-Detail "입력: $apks"
Write-Detail "출력: $work"
New-Item -ItemType Directory -Force -Path $work | Out-Null

# ---------------------------------------------------------------------------
# 1. splits
# ---------------------------------------------------------------------------
Write-Step '1/7 split 추출 (tar -xf)'
if ($runSplits) {
    if (-not (Test-Path -LiteralPath $script:SystemTar)) { Stop-Script "tar.exe 가 없습니다: $($script:SystemTar)" }
    $part = "$splitsDir.part"
    Remove-IfExists $part
    New-Item -ItemType Directory -Force -Path $part | Out-Null
    $code = Invoke-NativeLive -FilePath $script:SystemTar -ArgumentList @('-xf', $apks, '-C', $part)
    if ($code -ne 0) { Stop-Script "tar 추출 실패 (exit $code): $apks" }
    if (-not (Test-Path -LiteralPath (Join-Path $part 'base.apk'))) {
        Stop-Script "추출 결과에 base.apk 가 없습니다: $part" -Hint 'SAI/Swift Backup 형식(.apks 루트에 base.apk + split_config.*.apk)인지 확인하세요.'
    }
    Remove-IfExists $splitsDir
    Move-Item -LiteralPath $part -Destination $splitsDir
    Write-Ok "추출: $splitsDir"
}
else { Write-Detail '이미 있음 (건너뜀, -Force 로 다시 생성)' }
foreach ($f in Get-ChildItem -LiteralPath $splitsDir -Filter '*.apk' -File | Sort-Object Name) {
    Write-Detail ('{0,-32} {1,14:N0} bytes' -f $f.Name, $f.Length)
}

# ---------------------------------------------------------------------------
# 2. Hermes 번들 추출 (System.IO.Compression)
# ---------------------------------------------------------------------------
Add-Type -AssemblyName System.IO.Compression.FileSystem
$bundleStored = $null
$zip = [System.IO.Compression.ZipFile]::OpenRead($baseApk)
try {
    $e = $zip.GetEntry($bundleEntry)
    if ($null -ne $e) { $bundleStored = ($e.CompressedLength -eq $e.Length) }
    Write-Step "2/7 $bundleEntry 추출"
    if ($SkipHermes) { Write-Detail '-SkipHermes: 건너뜀' }
    elseif ($runBundle) {
        if ($null -eq $e) { Stop-Script "base.apk 에 $bundleEntry 가 없습니다." -Hint 'React Native/Hermes 앱이 아니거나 레이아웃이 바뀌었습니다.' }
        New-Item -ItemType Directory -Force -Path $hermesDir | Out-Null
        $part = "$bundle.part"
        $src = $e.Open()
        try {
            $dst = [System.IO.File]::Create($part)
            try { $src.CopyTo($dst) } finally { $dst.Dispose() }
        }
        finally { $src.Dispose() }
        Move-Item -LiteralPath $part -Destination $bundle -Force
        Write-Ok ("추출: {0} ({1:N0} bytes, zip 에서 {2})" -f $bundle, $e.Length, ($bundleStored ? 'STORED' : 'DEFLATED'))
    }
    else { Write-Detail '이미 있음 (건너뜀)' }
}
finally { $zip.Dispose() }

$hermesHeader = $null
if (Test-Path -LiteralPath $bundle) {
    $hermesHeader = Read-HermesHeader -Path $bundle
    if ($hermesHeader.IsHermes) {
        Write-Detail "Hermes bytecode version: $($hermesHeader.BytecodeVersion), header fileLength: $($hermesHeader.FileLength)"
    }
    else { Write-Warning '번들이 Hermes 바이트코드가 아닙니다 (평문 JS?). hasm 단계는 실패할 수 있습니다.' }
}

# ---------------------------------------------------------------------------
# 3. hermesc -b -dump-bytecode
# ---------------------------------------------------------------------------
Write-Step '3/7 hermesc -b -dump-bytecode'
if (($runHasm -or $runRawHasm) -and -not $hermesc) {
    # hermesc 는 자기 바이트코드 버전만 읽는다. 번들 헤더의 버전에 맞는 고정본을 고른다.
    $hbc = $hermesHeader.BytecodeVersion
    $tool = foreach ($name in 'hermesc', 'hermesc-98') { if ((Get-ToolEntry -Name $name).hbc -eq $hbc) { $name; break } }
    if (-not $tool) {
        Stop-Script "HBC $hbc 를 읽는 hermesc 가 tools.lock.json 에 없습니다." -Hint @(
            '앱의 assets/sentry-external-modules.txt 에 적힌 hermes-android 와 같은 버전의 hermes-compiler 를 -HermescPath 로 지정하세요.',
            'Hermes 단계를 건너뛰려면 -SkipHermes'
        )
    }
    $hermesc = Get-ToolPath $tool
    if (-not $hermesc) {
        Stop-Script "$tool 이 설치되어 있지 않습니다 (tools\hermesc\...)." -Hint @(
            ".\scripts\setup-tools.ps1   (hermes-compiler $((Get-ToolEntry -Name $tool).version), sha1 검증)",
            '이미 받은 hermesc.exe 가 있으면 -HermescPath <경로>',
            'Hermes 단계를 건너뛰려면 -SkipHermes'
        )
    }
    $hermescVersion = (Get-ToolEntry -Name $tool).version
}

function Write-HermesDump {
    param([string]$OutFile, [string[]]$Options)
    # -b 필수: hermesc 는 확장자가 .hbc 일 때만 입력을 바이트코드로 인식하고, 그 외에는 JS 로 파싱한다.
    $part = "$OutFile.part"
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $r = Invoke-NativeToFile -FilePath $hermesc -ArgumentList (@('-b', '-dump-bytecode') + $Options + @($bundle)) -OutFile $part -WorkingDirectory (Split-Path -Parent $hermesc)
    $sw.Stop()
    if ($r.ExitCode -ne 0) {
        Remove-IfExists $part
        Stop-Script "hermesc 실패 (exit $($r.ExitCode))." -Hint @(($r.StdErr -split "`r?`n" | Where-Object { $_ } | Select-Object -First 10))
    }
    if ($r.StdErr.Trim()) { Write-Detail ('hermesc stderr: ' + (($r.StdErr -split "`r?`n" | Where-Object { $_ } | Select-Object -First 5) -join ' | ')) }
    Move-Item -LiteralPath $part -Destination $OutFile -Force
    Write-Ok ("{0} ({1:N0} bytes, {2:N1}s)" -f $OutFile, (Get-Item -LiteralPath $OutFile).Length, $sw.Elapsed.TotalSeconds)
}
if ($SkipHermes) { Write-Detail '-SkipHermes: 건너뜀' }
else {
    if ($runHasm) { Write-HermesDump -OutFile $hasm -Options @() }
    if ($runRawHasm) { Write-HermesDump -OutFile $rawHasm -Options @('-pretty=false') }
    if (-not ($runHasm -or $runRawHasm)) { Write-Detail '이미 있음 (건너뜀)' }
}

$hasmHeader = [ordered]@{}
if (Test-Path -LiteralPath $hasm) {
    foreach ($line in (Get-Content -LiteralPath $hasm -TotalCount 25 -Encoding utf8)) {
        $m = [regex]::Match($line, '^\s{2}([A-Za-z][A-Za-z ()]+?):\s+(\S+)\s*$')
        if ($m.Success) { $hasmHeader[$m.Groups[1].Value] = $m.Groups[2].Value }
    }
    foreach ($k in 'Bytecode version number', 'Function count', 'String count') {
        if ($hasmHeader.Contains($k)) { Write-Detail "$k : $($hasmHeader[$k])" }
    }
}

# ---------------------------------------------------------------------------
# 4. (선택) hbc-decompiler
# ---------------------------------------------------------------------------
Write-Step '4/7 hbc-decompiler (-Decompile)'
if ($SkipHermes) { Write-Detail '-SkipHermes: 건너뜀' }
elseif (-not $Decompile) { Write-Detail '요청 안 함 (-Decompile)' }
elseif ($runDecompile) {
    $part = "$decompiled.part"
    Remove-IfExists $part
    # python -I 로 venv 의 모듈을 직접 호출 (콘솔 스크립트 hbc-decompiler 와 같은 진입점)
    $py = 'import sys; from hermes_dec.decompilation.hbc_decompiler import main; sys.exit(main())'
    $code = Invoke-NativeLive -FilePath $hermesDecPython -ArgumentList @('-I', '-c', $py, $bundle, $part)
    if ($code -ne 0 -or -not (Test-Path -LiteralPath $part)) {
        Remove-IfExists $part
        Stop-Script "hbc-decompiler 실패 (exit $code)." -Hint 'v98 은 공식 지원 대상이 아니라는 경고는 정상입니다. 출력 파일이 없으면 실패입니다.'
    }
    Move-Item -LiteralPath $part -Destination $decompiled -Force
    Write-Ok ("{0} ({1:N0} bytes)" -f $decompiled, (Get-Item -LiteralPath $decompiled).Length)
}
else { Write-Detail '이미 있음 (건너뜀)' }

# ---------------------------------------------------------------------------
# 5. jadx (base.apk, 난독화 해제(--deobf) 없음)
# ---------------------------------------------------------------------------
Write-Step '5/7 jadx'
$jadxRun = $null
if ($SkipJadx) { Write-Detail '-SkipJadx: 건너뜀' }
elseif ($runJadx) {
    $part = "$jadxOut.part"
    Remove-IfExists $part
    # jadx.bat (Gradle start script) 는 "%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %JADX_OPTS% ... 순으로 옵션을 넘긴다.
    # 기본값 -XX:MaxRAMPercentage=70 보다 명시적인 -Xmx 가 우선하므로 JADX_OPTS 로 힙을 지정한다 (사용자가 이미 설정했다면 존중).
    $childEnv = @{ JAVA_HOME = $java.Home }
    if (-not $env:JADX_OPTS) {
        $ramGb = [math]::Floor((Get-CimInstance -ClassName Win32_ComputerSystem).TotalPhysicalMemory / 1GB)
        $heap = [int][math]::Max(4, [math]::Min(16, [math]::Floor($ramGb * 0.5)))
        $childEnv['JADX_OPTS'] = "-Xmx${heap}g"
        Write-Detail "JADX_OPTS=-Xmx${heap}g (RAM ${ramGb}GB)"
    }
    else { Write-Detail "JADX_OPTS (사용자 설정 유지): $($env:JADX_OPTS)" }
    # --deobf 를 쓰지 않는다. rename-flags 에서 'valid' 를 빼서 Kotlin 의 'foo-impl' 같은 이름도 원본 그대로 둔다.
    # 'case' 는 대소문자 구분 없는 NTFS 에서 클래스 파일 충돌을 막기 위해 유지 (바뀐 이름엔 /* renamed from: X */ 주석이 붙음).
    $jadxArgs = @(
        '-d', $part,
        '--show-bad-code',
        '--rename-flags', 'case,printable',
        '--use-source-name-as-class-name-alias', 'never',
        $baseApk
    )
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $code = Invoke-NativeLive -FilePath $jadx -ArgumentList $jadxArgs -Environment $childEnv
    $sw.Stop()
    # jadx 종료 코드: 0 성공, 3 = 일부 메서드 디컴파일 오류(대형 앱에서 정상), 1/2 = 실패
    if (($code -eq 0 -or $code -eq 3) -and (Test-Path -LiteralPath (Join-Path $part 'sources'))) {
        Remove-IfExists $jadxOut
        Move-Item -LiteralPath $part -Destination $jadxOut
        if ($code -eq 3) { Write-Warning 'jadx: 일부 코드 디컴파일 오류가 있습니다 (대형 앱에서 흔함, --show-bad-code 로 출력에 포함됨).' }
        Write-Ok ("{0} ({1:N0}s)" -f $jadxOut, $sw.Elapsed.TotalSeconds)
        $jadxRun = [ordered]@{
            dir        = Get-RepoRelativePath $jadxOut
            input      = Get-RepoRelativePath $baseApk
            version    = $jadxVersion
            exitCode   = $code
            args       = @($jadxArgs | Select-Object -SkipLast 1 | ForEach-Object { if ($_ -eq $part) { '<out>' } else { $_ } })
            finishedAt = (Get-Date).ToUniversalTime().ToString('o')
        }
    }
    else {
        Stop-Script "jadx 실패 (exit $code). 부분 출력: $part" -Hint @('메모리 부족이면 $env:JADX_OPTS = "-Xmx8g" 처럼 직접 지정하세요.', '-SkipJadx 로 건너뛸 수 있습니다.')
    }
}
else { Write-Detail '이미 있음 (건너뜀)' }

# ---------------------------------------------------------------------------
# 6. (선택) APKEditor merge
# ---------------------------------------------------------------------------
Write-Step '6/7 APKEditor merge (-Merge)'
$mergeRun = $null
if (-not $Merge) { Write-Detail '요청 안 함 (-Merge). 패치에는 불필요: Morphe 가 .apks 를 직접 병합합니다.' }
elseif ($runMerge) {
    $part = Join-Path $work 'merged.partial.apk'
    Remove-IfExists $part
    $code = Invoke-NativeLive -FilePath $java.Exe -ArgumentList @('-jar', $apkEditor, 'm', '-i', $apks, '-o', $part)
    if ($code -ne 0 -or -not (Test-Path -LiteralPath $part)) { Remove-IfExists $part; Stop-Script "APKEditor merge 실패 (exit $code)." }
    Move-Item -LiteralPath $part -Destination $merged -Force
    Write-Ok ("{0} ({1:N0} bytes, 분석 전용/서명 없음)" -f $merged, (Get-Item -LiteralPath $merged).Length)
    $mergeRun = [ordered]@{
        path       = Get-RepoRelativePath $merged
        tool       = "APKEditor $((Get-ToolEntry -Name 'apkeditor').version)"
        finishedAt = (Get-Date).ToUniversalTime().ToString('o')
    }
}
else { Write-Detail '이미 있음 (건너뜀)' }

# ---------------------------------------------------------------------------
# 7. 분석 CLI (있으면) + info.json
# ---------------------------------------------------------------------------
Write-Step '7/7 분석 요약 (scripts\analysis\*.py, info.json)'
$python = Find-Python
$analysisDir = Join-Path $root 'scripts\analysis'
$manifestPy = Join-Path $analysisDir 'manifest.py'
$apkinfoPy = Join-Path $analysisDir 'apkinfo.py'
if (-not $python) { Write-Warning 'Python 3.10+ 가 없어 분석 CLI 단계를 건너뜁니다.' }
else {
    if (-not (Test-Path -LiteralPath $manifestPy)) { Write-Detail 'manifest.py 없음 (건너뜀)' }
    elseif (Test-NeedsRun $manifestOut) {
        $code = Invoke-NativeLive -FilePath $python.Exe -ArgumentList @('-I', $manifestPy, $apks, '-o', $manifestOut)
        if ($code -ne 0) { Write-Warning "manifest.py 실패 (exit $code) - 계속 진행" } else { Write-Ok $manifestOut }
    }
    else { Write-Detail 'AndroidManifest.xml 이미 있음 (건너뜀)' }

    if (-not (Test-Path -LiteralPath $apkinfoPy)) { Write-Detail 'apkinfo.py 없음 (건너뜀)' }
    elseif (Test-NeedsRun $apkinfoOut) {
        Write-Detail ('> ' + (Format-CommandLine -FilePath $python.Exe -ArgumentList @('-I', $apkinfoPy, $apks)))
        $r = Invoke-NativeCapture -FilePath $python.Exe -ArgumentList @('-I', $apkinfoPy, $apks) -TimeoutSec 600
        if ($r.ExitCode -ne 0) { Write-Warning "apkinfo.py 실패 (exit $($r.ExitCode)) - 계속 진행: $($r.StdErr.Trim())" }
        else {
            [System.IO.File]::WriteAllText($apkinfoOut, ($r.StdOut -replace "`r`n", "`n"), [System.Text.UTF8Encoding]::new($false))
            Write-Ok $apkinfoOut
        }
    }
    else { Write-Detail 'apkinfo.txt 이미 있음 (건너뜀)' }
}

# 메타데이터 (.apks 루트의 meta.*.json)
$entries = Get-ZipEntryNames -ZipPath $apks
$meta = [ordered]@{ package = $null; versionName = $null; versionCode = $null; label = $null; minSdk = $null; targetSdk = $null; installer = $null }
$format = 'unknown'
foreach ($name in 'meta.sai_v2.json', 'meta.sai_v1.json', 'meta.swiftbackup_v1.json') {
    if ($entries -notcontains $name) { continue }
    try { $j = (Read-ZipEntryText -ZipPath $apks -EntryName $name) | ConvertFrom-Json } catch { continue }
    $map = @{
        package = 'package', 'packageName'; versionName = 'version_name', 'versionName'; versionCode = 'version_code', 'versionCode'
        label = 'label', 'appName'; minSdk = 'min_sdk'; targetSdk = 'target_sdk'; installer = 'installerPackage'
    }
    foreach ($k in $map.Keys) {
        if ($null -ne $meta[$k]) { continue }
        foreach ($src in $map[$k]) {
            $p = $j.PSObject.Properties[$src]
            if ($p -and $null -ne $p.Value) { $meta[$k] = $p.Value; break }
        }
    }
}
if ($entries -contains 'meta.swiftbackup_v1.json') { $format = 'Swift Backup' }
elseif ($entries | Where-Object { $_ -like 'meta.sai_v*.json' }) { $format = 'SAI' }
if ($meta.versionName -and $meta.versionName -ne $Version) {
    Write-Warning "번들 메타데이터 versionName ($($meta.versionName)) 이 파일 이름의 버전 ($Version) 과 다릅니다."
}

$old = $null
if (Test-Path -LiteralPath $infoPath) {
    try { $old = Get-Content -LiteralPath $infoPath -Raw -Encoding utf8 | ConvertFrom-Json } catch { $old = $null }
}
function Get-OldSection {
    param([string]$Name)
    if ($null -eq $old) { return $null }
    $p = $old.PSObject.Properties[$Name]
    if ($p) { return $p.Value }
    return $null
}

Write-Detail '해시 계산 중...'
$splitInfo = @(Get-ChildItem -LiteralPath $splitsDir -Filter '*.apk' -File | Sort-Object Name | ForEach-Object {
        [ordered]@{ name = $_.Name; size = $_.Length; sha256 = Get-FileHashHex -Path $_.FullName }
    })

$hermesInfo = $null
if (Test-Path -LiteralPath $bundle) {
    $hermesInfo = [ordered]@{
        bundle           = Get-RepoRelativePath $bundle
        size             = (Get-Item -LiteralPath $bundle).Length
        sha256           = Get-FileHashHex -Path $bundle
        isHermes         = $hermesHeader.IsHermes
        bytecodeVersion  = $hermesHeader.BytecodeVersion
        headerFileLength = $hermesHeader.FileLength
        storedInBaseApk  = $bundleStored
        hasm             = (Test-Path -LiteralPath $hasm) ? (Get-RepoRelativePath $hasm) : $null
        hasmSize         = (Test-Path -LiteralPath $hasm) ? (Get-Item -LiteralPath $hasm).Length : $null
        hasmHeader       = $hasmHeader
        hermesc          = $null
        decompiled       = (Test-Path -LiteralPath $decompiled) ? (Get-RepoRelativePath $decompiled) : $null
    }
    if ($runHasm) { $hermesInfo.hermesc = [ordered]@{ version = $hermescVersion; path = $hermesc } }
    else {
        $oh = Get-OldSection 'hermes'
        if ($oh -and $oh.PSObject.Properties['hermesc']) { $hermesInfo.hermesc = $oh.hermesc }
    }
}

$jadxInfo = if ($jadxRun) { $jadxRun }
elseif (Test-Path -LiteralPath (Join-Path $jadxOut 'sources')) {
    $oj = Get-OldSection 'jadx'
    if ($oj) { $oj } else { [ordered]@{ dir = Get-RepoRelativePath $jadxOut } }
}
else { $null }

$mergeInfo = if ($mergeRun) { $mergeRun }
elseif (Test-Path -LiteralPath $merged) {
    $om = Get-OldSection 'merged'
    if ($om) { $om } else { [ordered]@{ path = Get-RepoRelativePath $merged } }
}
else { $null }

$apksItem = Get-Item -LiteralPath $apks
$info = [ordered]@{
    schemaVersion = 1
    generator     = 'scripts/prepare-apk.ps1'
    generatedAt   = (Get-Date).ToUniversalTime().ToString('o')
    version       = $Version
    package       = $meta.package
    versionName   = $meta.versionName
    versionCode   = $meta.versionCode
    label         = $meta.label
    minSdk        = $meta.minSdk
    targetSdk     = $meta.targetSdk
    installer     = $meta.installer
    source        = [ordered]@{
        path    = Get-RepoRelativePath $apks
        size    = $apksItem.Length
        sha256  = Get-FileHashHex -Path $apks
        format  = $format
        entries = @($entries)
    }
    splitsDir     = Get-RepoRelativePath $splitsDir
    splits        = $splitInfo
    hermes        = $hermesInfo
    jadx          = $jadxInfo
    merged        = $mergeInfo
    analysis      = [ordered]@{
        manifest = (Test-Path -LiteralPath $manifestOut) ? (Get-RepoRelativePath $manifestOut) : $null
        apkinfo  = (Test-Path -LiteralPath $apkinfoOut) ? (Get-RepoRelativePath $apkinfoOut) : $null
    }
}
$json = ($info | ConvertTo-Json -Depth 10) -replace "`r`n", "`n"
[System.IO.File]::WriteAllText($infoPath, $json + "`n", [System.Text.UTF8Encoding]::new($false))
Write-Ok $infoPath

Write-Step '완료'
$rows = @(
    @('splits', $splitsDir),
    @('bundle', $bundle),
    @('hasm', $hasm),
    @('decompiled', $decompiled),
    @('jadx', $jadxOut),
    @('merged', $merged),
    @('manifest', $manifestOut),
    @('info', $infoPath)
)
foreach ($r in $rows) {
    $exists = Test-Path -LiteralPath $r[1]
    $mark = $exists ? 'OK ' : '-- '
    Write-Host ('    {0} {1,-11} {2}' -f $mark, $r[0], $r[1]) -ForegroundColor ($exists ? 'Gray' : 'DarkGray')
}
Write-Detail '다음: hasm 검색 예) Select-String -Path work\<ver>\hermes\bundle.hasm -Pattern "CodePush" -SimpleMatch | Select-Object -First 20'
