#Requires -Version 7.0
<#
.SYNOPSIS
    scripts\*.ps1 이 dot-source 하는 공용 헬퍼 모음.

.DESCRIPTION
    단독 실행용이 아니다. 각 스크립트 첫머리에서 다음처럼 불러온다.

        . (Join-Path $PSScriptRoot '_common.ps1')

    제공 함수 (주요):
      Get-RepoRoot          저장소 루트 (scripts\ 의 상위 폴더)
      Find-Java             JAVA_HOME -> PATH -> Android Studio jbr -> 기본 JDK 설치 폴더 순으로 탐색, major >= 21 (기본)
      Find-AndroidSdk       local.properties sdk.dir -> ANDROID_HOME -> ANDROID_SDK_ROOT -> %LOCALAPPDATA%\Android\Sdk
      Find-Adb              SDK platform-tools\adb.exe -> PATH 의 adb.exe
      Find-Python           PATH 의 python.exe (WindowsApps 스텁 제외, 3.10+)
      Get-ToolPath <name>   tools\tools.lock.json 의 path 항목을 절대 경로로 변환
      Write-Step            진행 단계 출력
      Stop-Script           오류 메시지 + 힌트 출력 후 exit 1
      Invoke-NativeLive / Invoke-NativeCapture / Invoke-NativeToFile
                            인자 배열을 정확히 전달하는 네이티브 실행 헬퍼 (환경 변수는 자식 프로세스에만 적용)

.EXAMPLE
    . (Join-Path $PSScriptRoot '_common.ps1')
    $java = Find-Java
    if (-not $java) { Stop-Script 'JDK 21+ 없음' -Hint 'scripts\setup-tools.ps1 -InstallPrereqs' }
#>
[CmdletBinding()]
param()

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

# ---------------------------------------------------------------------------
# 프로젝트 상수 (다른 스크립트/문서와 공유되는 고정 값)
# ---------------------------------------------------------------------------
$script:LaftelRepoRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$script:LaftelPackage = 'laftel.net.laftel'
$script:LaftelDefaultVersion = '3.124.0'
$script:LaftelLogTag = 'LaftelPatches'
$script:DesktopBundledPatcher = '2.9.0'      # morphe-desktop 2.7.0 이 번들한 morphe-patcher
$script:RequiredJavaMajor = 21
$script:RequiredSdkPlatform = 'android-37.0'  # sdkmanager 패키지 "platforms;android-37.0"
$script:RequiredBuildTools = '36.0.0'         # sdkmanager 패키지 "build-tools;36.0.0"
# Git for Windows 의 GNU tar 는 'C:' 를 원격 호스트로 해석하므로 항상 System32 의 bsdtar 를 쓴다 (zip 도 읽음).
$script:SystemTar = Join-Path $env:SystemRoot 'System32\tar.exe'

# ---------------------------------------------------------------------------
# 출력
# ---------------------------------------------------------------------------
function Write-Step {
    [CmdletBinding()]
    param([Parameter(Mandatory, Position = 0)][string]$Message)
    Write-Host ''
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Write-Detail {
    [CmdletBinding()]
    param([Parameter(Mandatory, Position = 0)][AllowEmptyString()][string]$Message)
    Write-Host "    $Message" -ForegroundColor DarkGray
}

function Write-Ok {
    [CmdletBinding()]
    param([Parameter(Mandatory, Position = 0)][string]$Message)
    Write-Host "    [OK] $Message" -ForegroundColor Green
}

function Stop-Script {
    <# 오류를 사람이 읽기 좋은 형태로 출력하고 현재 스크립트를 exit 1 로 끝낸다. #>
    [CmdletBinding()]
    param(
        [Parameter(Mandatory, Position = 0)][string]$Message,
        [string[]]$Hint = @(),
        [int]$ExitCode = 1
    )
    Write-Host ''
    Write-Host "[오류] $Message" -ForegroundColor Red
    foreach ($h in $Hint) { Write-Host "  - $h" -ForegroundColor Yellow }
    exit $ExitCode
}

# ---------------------------------------------------------------------------
# 경로
# ---------------------------------------------------------------------------
function Get-RepoRoot {
    [CmdletBinding()]
    [OutputType([string])]
    param()
    return $script:LaftelRepoRoot
}

function Get-RepoRelativePath {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path)
    $full = [System.IO.Path]::GetFullPath($Path)
    $rel = [System.IO.Path]::GetRelativePath((Get-RepoRoot), $full)
    return ($rel -replace '\\', '/')
}

function Get-ApksPath {
    <# apks\laftel.net.laftel-<ver>.apks 경로. 없으면 사용 가능한 파일 목록과 함께 종료. #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Version)
    $root = Get-RepoRoot
    $p = Join-Path $root "apks\$($script:LaftelPackage)-$Version.apks"
    if (-not (Test-Path -LiteralPath $p -PathType Leaf)) {
        $avail = @(Get-ChildItem -LiteralPath (Join-Path $root 'apks') -Filter '*.apks' -File -ErrorAction SilentlyContinue |
                ForEach-Object { $_.Name })
        $list = if ($avail.Count) { $avail -join ', ' } else { '(없음)' }
        Stop-Script "원본 번들이 없습니다: $p" -Hint @(
            "apks\ 에 있는 파일: $list",
            "파일 이름 규칙: $($script:LaftelPackage)-<versionName>.apks (apks\README.md 참고)"
        )
    }
    return $p
}

function Get-WorkDir {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Version)
    return (Join-Path (Get-RepoRoot) "work\$Version")
}

# ---------------------------------------------------------------------------
# 해시 / zip / Hermes
# ---------------------------------------------------------------------------
function Get-FileHashHex {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$Path,
        [ValidateSet('SHA256', 'SHA1')][string]$Algorithm = 'SHA256'
    )
    return (Get-FileHash -LiteralPath $Path -Algorithm $Algorithm).Hash.ToLowerInvariant()
}

function Read-ZipEntryText {
    <# zip(.apk/.apks/.mpp) 안의 텍스트 엔트리를 UTF-8 로 읽는다. 없으면 $null. #>
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$ZipPath,
        [Parameter(Mandatory)][string]$EntryName
    )
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [System.IO.Compression.ZipFile]::OpenRead($ZipPath)
    try {
        $e = $zip.GetEntry($EntryName)
        if ($null -eq $e) { return $null }
        $sr = [System.IO.StreamReader]::new($e.Open(), [System.Text.Encoding]::UTF8)
        try { return $sr.ReadToEnd() } finally { $sr.Dispose() }
    }
    finally { $zip.Dispose() }
}

function Get-ZipEntryNames {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$ZipPath)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [System.IO.Compression.ZipFile]::OpenRead($ZipPath)
    try { return @($zip.Entries | ForEach-Object { $_.FullName }) } finally { $zip.Dispose() }
}

function Read-HermesHeader {
    <# Hermes 바이트코드 헤더의 magic / version / fileLength 를 읽는다 (v98 레이아웃: magic 8, version 4, sourceHash 20, fileLength 4). #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path)
    $fs = [System.IO.File]::OpenRead($Path)
    try {
        $buf = [byte[]]::new(36)
        $n = $fs.Read($buf, 0, 36)
    }
    finally { $fs.Dispose() }
    if ($n -lt 36) { return [pscustomobject]@{ IsHermes = $false; BytecodeVersion = $null; FileLength = $null } }
    $magic = [System.BitConverter]::ToUInt64($buf, 0)
    $isHermes = ($magic -eq [uint64]'0x1F1903C103BC1FC6')
    return [pscustomobject]@{
        IsHermes        = $isHermes
        BytecodeVersion = if ($isHermes) { [System.BitConverter]::ToUInt32($buf, 8) } else { $null }
        FileLength      = if ($isHermes) { [System.BitConverter]::ToUInt32($buf, 32) } else { $null }
    }
}

function Get-NewestMpp {
    <# patches\build\libs 에서 가장 최근 patches-*.mpp (sources/javadoc 제외). Morphe Desktop 의 디렉터리 해석과 같은 규칙. #>
    [CmdletBinding()]
    param([string]$Directory = (Join-Path (Get-RepoRoot) 'patches\build\libs'))
    if (-not (Test-Path -LiteralPath $Directory -PathType Container)) { return $null }
    return Get-ChildItem -LiteralPath $Directory -Filter '*.mpp' -File |
        Where-Object { $_.Name -notmatch '-(sources|javadoc)\.mpp$' } |
        Sort-Object LastWriteTimeUtc -Descending |
        Select-Object -First 1
}

# ---------------------------------------------------------------------------
# 네이티브 실행 (인자 배열 그대로 전달, 환경 변수는 자식 프로세스에만 적용)
# ---------------------------------------------------------------------------
function Format-CommandLine {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$FilePath, [string[]]$ArgumentList = @())
    $parts = @($FilePath) + @($ArgumentList) | ForEach-Object {
        if ($_ -eq '' -or $_ -match '[\s"]') { '"' + ($_ -replace '"', '\"') + '"' } else { $_ }
    }
    return ($parts -join ' ')
}

function New-NativeStartInfo {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$FilePath,
        [string[]]$ArgumentList = @(),
        [string]$RawArguments,
        [string]$WorkingDirectory,
        [hashtable]$Environment = @{}
    )
    $psi = [System.Diagnostics.ProcessStartInfo]::new()
    $psi.FileName = $FilePath
    if ($RawArguments) {
        # .bat 대상처럼 ';' '=' 를 포함한 인자를 직접 따옴표로 감싸야 할 때 사용.
        $psi.Arguments = $RawArguments
    }
    else {
        foreach ($a in $ArgumentList) { $psi.ArgumentList.Add([string]$a) }
    }
    $psi.UseShellExecute = $false
    $psi.WorkingDirectory = if ($WorkingDirectory) { $WorkingDirectory } else { (Get-Location -PSProvider FileSystem).ProviderPath }
    foreach ($k in $Environment.Keys) {
        $v = $Environment[$k]
        if ($null -eq $v) { [void]$psi.Environment.Remove($k) } else { $psi.Environment[$k] = [string]$v }
    }
    return $psi
}

function Invoke-NativeLive {
    <# 콘솔을 그대로 상속해 실행 (진행 표시/대화형 입력 유지). 종료 코드를 반환. #>
    [CmdletBinding()]
    [OutputType([int])]
    param(
        [Parameter(Mandatory)][string]$FilePath,
        [string[]]$ArgumentList = @(),
        [string]$RawArguments,
        [string]$WorkingDirectory,
        [hashtable]$Environment = @{},
        [switch]$Quiet
    )
    if (-not $Quiet) {
        $shown = if ($RawArguments) { "$FilePath $RawArguments" } else { Format-CommandLine -FilePath $FilePath -ArgumentList $ArgumentList }
        Write-Detail "> $shown"
    }
    $psi = New-NativeStartInfo -FilePath $FilePath -ArgumentList $ArgumentList -RawArguments $RawArguments -WorkingDirectory $WorkingDirectory -Environment $Environment
    $p = [System.Diagnostics.Process]::Start($psi)
    try {
        $p.WaitForExit()
        return $p.ExitCode
    }
    finally { $p.Dispose() }
}

function Invoke-NativeCapture {
    <# stdout/stderr 를 문자열로 수집. [pscustomobject]@{ExitCode; StdOut; StdErr} 반환. #>
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$FilePath,
        [string[]]$ArgumentList = @(),
        [string]$WorkingDirectory,
        [hashtable]$Environment = @{},
        [int]$TimeoutSec = 0
    )
    $psi = New-NativeStartInfo -FilePath $FilePath -ArgumentList $ArgumentList -WorkingDirectory $WorkingDirectory -Environment $Environment
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.StandardOutputEncoding = [System.Text.UTF8Encoding]::new($false)
    $psi.StandardErrorEncoding = [System.Text.UTF8Encoding]::new($false)
    $p = [System.Diagnostics.Process]::Start($psi)
    try {
        $outTask = $p.StandardOutput.ReadToEndAsync()
        $errTask = $p.StandardError.ReadToEndAsync()
        if ($TimeoutSec -gt 0) {
            if (-not $p.WaitForExit($TimeoutSec * 1000)) {
                try { $p.Kill($true) } catch { Write-Verbose "kill failed: $_" }
                throw "시간 초과 (${TimeoutSec}s): $(Format-CommandLine -FilePath $FilePath -ArgumentList $ArgumentList)"
            }
        }
        $p.WaitForExit()
        return [pscustomobject]@{
            ExitCode = $p.ExitCode
            StdOut   = $outTask.GetAwaiter().GetResult()
            StdErr   = $errTask.GetAwaiter().GetResult()
        }
    }
    finally { $p.Dispose() }
}

function Invoke-NativeToFile {
    <# stdout 을 바이트 그대로 파일에 기록 (인코딩 변환 없음). stderr 는 문자열로 반환. #>
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$FilePath,
        [string[]]$ArgumentList = @(),
        [Parameter(Mandatory)][string]$OutFile,
        [string]$WorkingDirectory,
        [hashtable]$Environment = @{}
    )
    Write-Detail ('> ' + (Format-CommandLine -FilePath $FilePath -ArgumentList $ArgumentList) + " > $OutFile")
    $psi = New-NativeStartInfo -FilePath $FilePath -ArgumentList $ArgumentList -WorkingDirectory $WorkingDirectory -Environment $Environment
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $p = [System.Diagnostics.Process]::Start($psi)
    try {
        $errTask = $p.StandardError.ReadToEndAsync()
        $fs = [System.IO.File]::Create($OutFile)
        try { $p.StandardOutput.BaseStream.CopyTo($fs) } finally { $fs.Dispose() }
        $p.WaitForExit()
        return [pscustomobject]@{ ExitCode = $p.ExitCode; StdErr = $errTask.GetAwaiter().GetResult() }
    }
    finally { $p.Dispose() }
}

# ---------------------------------------------------------------------------
# tools\tools.lock.json
# ---------------------------------------------------------------------------
function Get-ToolsLockPath {
    [CmdletBinding()]
    param()
    return (Join-Path (Get-RepoRoot) 'tools\tools.lock.json')
}

function Read-ToolsLock {
    [CmdletBinding()]
    param()
    $p = Get-ToolsLockPath
    if (-not (Test-Path -LiteralPath $p -PathType Leaf)) {
        Stop-Script "tools\tools.lock.json 이 없습니다: $p" -Hint '저장소에 포함된 파일입니다. 체크아웃 상태를 확인하세요.'
    }
    return (Get-Content -LiteralPath $p -Raw -Encoding utf8 | ConvertFrom-Json)
}

function Save-ToolsLock {
    [CmdletBinding()]
    param([Parameter(Mandatory)]$Lock)
    $json = ($Lock | ConvertTo-Json -Depth 20) -replace "`r`n", "`n"
    [System.IO.File]::WriteAllText((Get-ToolsLockPath), $json + "`n", [System.Text.UTF8Encoding]::new($false))
}

function Get-ToolEntry {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Name, $Lock)
    if ($null -eq $Lock) { $Lock = Read-ToolsLock }
    $prop = $Lock.tools.PSObject.Properties[$Name]
    if ($null -eq $prop) { throw "tools.lock.json 에 '$Name' 항목이 없습니다." }
    return $prop.Value
}

function Get-ToolProperty {
    <# StrictMode 에서도 안전하게 lock 항목의 선택 속성을 읽는다. #>
    [CmdletBinding()]
    param([Parameter(Mandatory)]$Entry, [Parameter(Mandatory)][string]$Name)
    $p = $Entry.PSObject.Properties[$Name]
    if ($null -eq $p) { return $null }
    return $p.Value
}

function Get-ToolPath {
    <#
    .SYNOPSIS
        tools.lock.json 의 <name>.path 를 절대 경로로 반환. 파일이 없으면 $null (-Required 면 안내 후 종료).
    #>
    [CmdletBinding()]
    param(
        [Parameter(Mandatory, Position = 0)][string]$Name,
        [switch]$Required
    )
    $entry = Get-ToolEntry -Name $Name
    $rel = Get-ToolProperty -Entry $entry -Name 'path'
    if (-not $rel) { return $null }
    $full = [System.IO.Path]::GetFullPath((Join-Path (Get-RepoRoot) $rel))
    if (Test-Path -LiteralPath $full) { return $full }
    if ($Required) {
        $flag = Get-ToolProperty -Entry $entry -Name 'setupFlag'
        $cmd = if ($flag) { "scripts\setup-tools.ps1 $flag" } else { 'scripts\setup-tools.ps1' }
        Stop-Script "도구 '$Name' 가 설치되어 있지 않습니다: $full" -Hint @("$cmd 로 내려받으세요.", 'tools\README.md 참고')
    }
    return $null
}

# ---------------------------------------------------------------------------
# Java
# ---------------------------------------------------------------------------
function Get-JavaInfo {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$JavaExe, [string]$Source = '')
    if (-not (Test-Path -LiteralPath $JavaExe -PathType Leaf)) { return $null }
    try {
        $r = Invoke-NativeCapture -FilePath $JavaExe -ArgumentList @('-XshowSettings:properties', '-version') -TimeoutSec 60
    }
    catch {
        Write-Verbose "java 실행 실패 ($JavaExe): $_"
        return $null
    }
    $text = $r.StdErr + "`n" + $r.StdOut
    $spec = [regex]::Match($text, '(?m)^\s*java\.specification\.version\s*=\s*(\S+)')
    if (-not $spec.Success) { return $null }
    $specValue = $spec.Groups[1].Value
    $major = if ($specValue -like '1.*') { [int]($specValue.Split('.')[1]) } else { [int]($specValue.Split('.')[0]) }
    $jh = [regex]::Match($text, '(?m)^\s*java\.home\s*=\s*(.+?)\s*$')
    $rv = [regex]::Match($text, '(?m)^\s*java\.runtime\.version\s*=\s*(\S+)')
    $vendor = [regex]::Match($text, '(?m)^\s*java\.vendor\s*=\s*(.+?)\s*$')
    $javaHomeDir = if ($jh.Success) { $jh.Groups[1].Value } else { Split-Path -Parent (Split-Path -Parent $JavaExe) }
    return [pscustomobject]@{
        Exe     = (Join-Path $javaHomeDir 'bin\java.exe')
        Home    = $javaHomeDir
        Major   = $major
        Version = if ($rv.Success) { $rv.Groups[1].Value } else { $specValue }
        Vendor  = if ($vendor.Success) { $vendor.Groups[1].Value } else { '' }
        Source  = $Source
    }
}

function Get-JavaCandidates {
    [CmdletBinding()]
    param()
    $list = [System.Collections.Generic.List[object]]::new()
    $seen = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
    $add = {
        param($src, $exe)
        if (-not $exe) { return }
        if (-not (Test-Path -LiteralPath $exe -PathType Leaf)) { return }
        $full = [System.IO.Path]::GetFullPath($exe)
        if ($seen.Add($full)) { $list.Add([pscustomobject]@{ Source = $src; Exe = $full }) }
    }
    if ($env:JAVA_HOME) { & $add 'JAVA_HOME' (Join-Path $env:JAVA_HOME 'bin\java.exe') }
    foreach ($c in @(Get-Command java.exe -All -CommandType Application -ErrorAction SilentlyContinue)) { & $add 'PATH' $c.Source }
    $studio = @(
        (Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'),
        (Join-Path $env:LOCALAPPDATA 'Programs\Android Studio\jbr')
    )
    foreach ($d in $studio) { & $add 'Android Studio jbr' (Join-Path $d 'bin\java.exe') }
    $patterns = @(
        (Join-Path $env:ProgramFiles 'Eclipse Adoptium\jdk-*'),
        (Join-Path $env:ProgramFiles 'Microsoft\jdk-*'),
        (Join-Path $env:ProgramFiles 'Zulu\zulu-*'),
        (Join-Path $env:ProgramFiles 'Java\jdk-*')
    )
    foreach ($pat in $patterns) {
        foreach ($d in @(Get-ChildItem -Path $pat -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
            & $add 'JDK 기본 설치 폴더' (Join-Path $d.FullName 'bin\java.exe')
        }
    }
    return $list.ToArray()
}

function Find-Java {
    <#
    .SYNOPSIS
        major >= MinimumMajor 인 첫 번째 Java 를 찾는다 (JAVA_HOME -> PATH -> Android Studio jbr -> 기본 JDK 폴더).
        못 찾으면 $null. -All 이면 찾은 모든 Java 정보를 반환.
    #>
    [CmdletBinding()]
    param([int]$MinimumMajor = $script:RequiredJavaMajor, [switch]$All)
    $infos = foreach ($c in (Get-JavaCandidates)) {
        $i = Get-JavaInfo -JavaExe $c.Exe -Source $c.Source
        if ($i) { $i }
    }
    if ($All) { return @($infos) }
    foreach ($i in @($infos)) { if ($i.Major -ge $MinimumMajor) { return $i } }
    return $null
}

function Get-JavaMissingHint {
    [CmdletBinding()]
    param()
    return @(
        "JDK $($script:RequiredJavaMajor)+ 가 필요합니다 (Gradle 9.9.4 / AGP 9.5 / morphe-desktop 2.7.0).",
        'scripts\setup-tools.ps1 -InstallPrereqs  (winget EclipseAdoptium.Temurin.21.JDK)',
        '설치 후 새 PowerShell 창을 열어 PATH 를 갱신하세요. JAVA_HOME 을 JDK 21 폴더로 지정해도 됩니다.'
    )
}

# ---------------------------------------------------------------------------
# Android SDK / adb
# ---------------------------------------------------------------------------
function Read-LocalProperty {
    <# Java .properties 형식(local.properties)에서 키 값을 읽어 이스케이프(\: \\)를 해제. #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path, [Parameter(Mandatory)][string]$Key)
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) { return $null }
    $k = [regex]::Escape($Key)
    foreach ($line in Get-Content -LiteralPath $Path -Encoding utf8) {
        $m = [regex]::Match($line, "^\s*$k\s*[=:]\s*(.*?)\s*$")
        if ($m.Success) { return ([regex]::Replace($m.Groups[1].Value, '\\(.)', '$1')) }
    }
    return $null
}

function ConvertTo-PropertiesValue {
    <# local.properties 용 이스케이프: C:\a\b -> C\:\\a\\b #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Value)
    return ($Value -replace '\\', '\\' -replace ':', '\:')
}

function Get-AndroidSdkStatus {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path, [string]$Source = '')
    $adb = Join-Path $Path 'platform-tools\adb.exe'
    $sm = Join-Path $Path 'cmdline-tools\latest\bin\sdkmanager.bat'
    return [pscustomobject]@{
        Path          = $Path
        Source        = $Source
        Platform      = Test-Path -LiteralPath (Join-Path $Path "platforms\$($script:RequiredSdkPlatform)\android.jar")
        BuildTools    = Test-Path -LiteralPath (Join-Path $Path "build-tools\$($script:RequiredBuildTools)")
        PlatformTools = Test-Path -LiteralPath $adb
        Licenses      = Test-Path -LiteralPath (Join-Path $Path 'licenses\android-sdk-license')
        SdkManager    = if (Test-Path -LiteralPath $sm) { $sm } else { $null }
    }
}

function Find-AndroidSdk {
    <#
    .SYNOPSIS
        local.properties sdk.dir -> ANDROID_HOME -> ANDROID_SDK_ROOT -> %LOCALAPPDATA%\Android\Sdk 순으로
        존재하는 첫 SDK 폴더의 상태 객체를 반환. 없으면 $null.
        (gradle plugin 2.3.1 에는 Windows 기본 경로가 없으므로 마지막 후보는 local.properties/ANDROID_HOME 설정이 필요)
    #>
    [CmdletBinding()]
    param()
    $cands = [System.Collections.Generic.List[object]]::new()
    $lp = Join-Path (Get-RepoRoot) 'local.properties'
    $sdkDir = Read-LocalProperty -Path $lp -Key 'sdk.dir'
    if ($sdkDir) {
        if (Test-Path -LiteralPath $sdkDir -PathType Container) { $cands.Add(@('local.properties', $sdkDir)) }
        else { Write-Warning "local.properties 의 sdk.dir 가 존재하지 않는 폴더를 가리킵니다: $sdkDir (Gradle 은 이 값을 우선 사용합니다)" }
    }
    if ($env:ANDROID_HOME) { $cands.Add(@('ANDROID_HOME', $env:ANDROID_HOME)) }
    if ($env:ANDROID_SDK_ROOT) { $cands.Add(@('ANDROID_SDK_ROOT', $env:ANDROID_SDK_ROOT)) }
    if ($env:LOCALAPPDATA) { $cands.Add(@('%LOCALAPPDATA%\Android\Sdk', (Join-Path $env:LOCALAPPDATA 'Android\Sdk'))) }
    foreach ($c in $cands) {
        if (Test-Path -LiteralPath $c[1] -PathType Container) {
            return (Get-AndroidSdkStatus -Path ([System.IO.Path]::GetFullPath($c[1])) -Source $c[0])
        }
    }
    return $null
}

function Find-Adb {
    <# SDK platform-tools\adb.exe (Morphe Desktop 과 같은 우선순위) -> PATH 의 adb.exe. 없으면 $null. #>
    [CmdletBinding()]
    param()
    $sdk = Find-AndroidSdk
    if ($sdk -and $sdk.PlatformTools) { return (Join-Path $sdk.Path 'platform-tools\adb.exe') }
    $c = Get-Command adb.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($c) { return $c.Source }
    return $null
}

function Get-AdbDevices {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Adb)
    # 서버를 먼저 콘솔 상속으로 띄워 둔다 (리다이렉트된 파이프를 adb 데몬이 물고 있는 문제 회피).
    $null = Invoke-NativeLive -FilePath $Adb -ArgumentList @('start-server') -Quiet
    $r = Invoke-NativeCapture -FilePath $Adb -ArgumentList @('devices') -TimeoutSec 30
    if ($r.ExitCode -ne 0) { throw "adb devices 실패 (exit $($r.ExitCode)): $($r.StdErr)" }
    $devices = @(foreach ($line in ($r.StdOut -split "`r?`n")) {
            $m = [regex]::Match($line, '^(\S+)\s+(device|unauthorized|offline|recovery|sideload|bootloader|authorizing|connecting|no permissions.*)\s*$')
            if ($m.Success) { [pscustomobject]@{ Serial = $m.Groups[1].Value; State = $m.Groups[2].Value } }
        })
    return $devices   # 호출자는 @(...) 로 감쌀 것 (0개면 $null 이 된다)
}

function Resolve-UserPath {
    <# 상대 경로는 현재 위치 기준, 절대 경로는 그대로 정규화. #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path)
    $cwd = (Get-Location -PSProvider FileSystem).ProviderPath
    return [System.IO.Path]::GetFullPath([System.IO.Path]::Combine($cwd, $Path))
}

function Select-AdbDevice {
    <# 연결된 기기 하나를 고른다. -Serial 이 없으면 'device' 상태 기기가 정확히 하나여야 한다. #>
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Adb, [string]$Serial)
    $all = @(Get-AdbDevices -Adb $Adb)
    $stateHint = @{
        'unauthorized' = '휴대폰 화면의 "USB 디버깅 허용" RSA 지문 대화상자를 승인하세요.'
        'offline'      = 'USB 케이블을 다시 연결하거나 adb kill-server 후 재시도하세요.'
    }
    if ($Serial) {
        $d = $all | Where-Object Serial -EQ $Serial | Select-Object -First 1
        if (-not $d) {
            $list = if ($all.Count) { ($all | ForEach-Object { "$($_.Serial) ($($_.State))" }) -join ', ' } else { '(없음)' }
            Stop-Script "기기 '$Serial' 를 찾을 수 없습니다." -Hint "adb devices: $list"
        }
        if ($d.State -ne 'device') {
            $h = if ($stateHint.ContainsKey($d.State)) { $stateHint[$d.State] } else { "상태: $($d.State)" }
            Stop-Script "기기 '$Serial' 가 사용 가능한 상태가 아닙니다 ($($d.State))." -Hint $h
        }
        return $Serial
    }
    $ready = @($all | Where-Object State -EQ 'device')
    if ($ready.Count -eq 1) { return $ready[0].Serial }
    if ($ready.Count -eq 0) {
        $hints = @('휴대폰의 개발자 옵션 > USB 디버깅을 켜고 USB 로 연결하세요.')
        foreach ($d in $all) {
            $h = if ($stateHint.ContainsKey($d.State)) { $stateHint[$d.State] } else { '' }
            $hints += "$($d.Serial): $($d.State) $h"
        }
        Stop-Script '사용 가능한 adb 기기가 없습니다.' -Hint $hints
    }
    Stop-Script "기기가 여러 대 연결되어 있습니다 ($($ready.Count)). -Serial 로 하나를 지정하세요." -Hint @($ready | ForEach-Object { $_.Serial })
}

function Get-AdbProp {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Adb, [Parameter(Mandatory)][string]$Serial, [Parameter(Mandatory)][string]$Name)
    $r = Invoke-NativeCapture -FilePath $Adb -ArgumentList @('-s', $Serial, 'shell', 'getprop', $Name) -TimeoutSec 30
    return $r.StdOut.Trim()
}

# ---------------------------------------------------------------------------
# Python (분석 CLI 는 stdlib 전용, 항상 python -I 로 실행)
# ---------------------------------------------------------------------------
function Find-Python {
    <# PATH 의 python.exe 중 WindowsApps 스텁이 아닌 3.10+ 를 반환. 없으면 $null. #>
    [CmdletBinding()]
    param([version]$MinimumVersion = '3.10')
    foreach ($c in @(Get-Command python.exe -All -CommandType Application -ErrorAction SilentlyContinue)) {
        if ($c.Source -like '*\WindowsApps\*') { continue }
        try {
            $r = Invoke-NativeCapture -FilePath $c.Source -ArgumentList @('-I', '-c', 'import sys;print("%d.%d.%d" % sys.version_info[:3])') -TimeoutSec 30
        }
        catch { continue }
        if ($r.ExitCode -eq 0) {
            $v = [version]$r.StdOut.Trim()
            if ($v -ge $MinimumVersion) { return [pscustomobject]@{ Exe = $c.Source; Version = $v } }
        }
    }
    return $null
}
