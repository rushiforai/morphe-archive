#Requires -Version 7.0
<#
.SYNOPSIS
    로컬 개발 도구(morphe-desktop, jadx, hermesc, 선택: APKEditor/hermes-dec)를 tools\ 에 내려받고 환경을 점검한다.

.DESCRIPTION
    - 고정 버전/URL 은 tools\tools.lock.json 에서 읽는다.
    - 다운로드 파일의 SHA-256 을 lock 과 비교한다. lock 값이 null 이면 처음 받은 값을 기록한다 (TOFU).
      게시된 다이제스트(publishedSha1 / publishedSha256)가 있으면 항상 함께 검증한다.
    - hermes-compiler tgz 는 System32\tar.exe 로 풀고, zip 은 Expand-Archive 로 푼다.
    - Android SDK 가 발견되고 local.properties 가 없으면 sdk.dir 을 (이스케이프해서) 만든다.
    - 마지막에 상태 표(Java 21 / SDK platform 37.0 / build-tools 36.0.0 / adb / 각 도구)를 출력한다.
    - 모든 다운로드/설치/환경 변경은 ShouldProcess 를 거치므로 -WhatIf 로 미리 볼 수 있다.
    - 대화형 입력은 -InstallAndroidSdk 의 "sdkmanager --licenses" 하나뿐이다 (라이선스는 사용자가 직접 읽고 동의).

.PARAMETER InstallPrereqs
    winget 으로 JDK 21(EclipseAdoptium.Temurin.21.JDK)과 Git(Git.Git)을 설치한다 (이미 있으면 건너뜀).
    --exact --source winget 으로 고정하며, 이 스위치를 쓰면 winget 패키지/원본 약관에 동의한 것으로 간주해
    --accept-package-agreements --accept-source-agreements 를 넘긴다. UAC 창이 뜰 수 있다.

.PARAMETER InstallAndroidSdk
    Android cmdline-tools(commandlinetools-win-17093898_latest.zip, sha1 검증)를
    %LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest 에 풀고 sdkmanager 로
    "platforms;android-37.0" "build-tools;36.0.0" "platform-tools" 를 설치한 뒤 사용자 ANDROID_HOME 을 설정한다.

.PARAMETER WithApkEditor
    선택 도구 APKEditor 1.4.9 (prepare-apk.ps1 -Merge 용).

.PARAMETER WithHermesDec
    선택 도구 hermes-dec 0.1.8 을 tools\hermes-dec\venv 에 설치 (prepare-apk.ps1 -Decompile 용).

.PARAMETER SkipJadx
    jadx 다운로드를 건너뛴다.

.PARAMETER SkipHermesc
    hermesc 다운로드를 건너뛴다.

.EXAMPLE
    .\scripts\setup-tools.ps1 -WhatIf
    무엇을 내려받고 바꿀지 미리 본다 (변경 없음).

.EXAMPLE
    .\scripts\setup-tools.ps1
    기본 도구(morphe-desktop, jadx, hermesc)를 받고 상태 표를 출력한다.

.EXAMPLE
    .\scripts\setup-tools.ps1 -InstallPrereqs -InstallAndroidSdk -WithApkEditor -WithHermesDec
    처음 한 번: JDK/Git/SDK 까지 모두 설치.
#>
[CmdletBinding(SupportsShouldProcess)]
param(
    [switch]$InstallPrereqs,
    [switch]$InstallAndroidSdk,
    [switch]$WithApkEditor,
    [switch]$WithHermesDec,
    [switch]$SkipJadx,
    [switch]$SkipHermesc
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
$lock = Read-ToolsLock
$script:LockDirty = $false
$script:ToolState = @{}

# ---------------------------------------------------------------------------
# 다운로드 + 검증
# ---------------------------------------------------------------------------
function Test-ArtifactHash {
    <# 반환: 'verified' | 'recorded' | 'unrecorded' (WhatIf) | $null (불일치) #>
    [CmdletBinding(SupportsShouldProcess)]
    param([string]$Name, $Entry, [string]$File)
    $ok = $true
    $sha256 = Get-FileHashHex -Path $File -Algorithm SHA256
    $pub1 = Get-ToolProperty -Entry $Entry -Name 'publishedSha1'
    if ($pub1) {
        $sha1 = Get-FileHashHex -Path $File -Algorithm SHA1
        if ($sha1 -ne $pub1.ToLowerInvariant()) {
            Write-Host "    [불일치] $Name sha1: 기대 $pub1, 실제 $sha1" -ForegroundColor Red
            $ok = $false
        }
        else { Write-Ok "게시된 sha1 일치 ($pub1)" }
    }
    $pub256 = Get-ToolProperty -Entry $Entry -Name 'publishedSha256'
    if ($pub256) {
        if ($sha256 -ne $pub256.ToLowerInvariant()) {
            Write-Host "    [불일치] $Name 게시된 sha256: 기대 $pub256, 실제 $sha256" -ForegroundColor Red
            $ok = $false
        }
        else { Write-Ok '게시된 sha256 일치' }
    }
    if (-not $ok) { return $null }
    $locked = Get-ToolProperty -Entry $Entry -Name 'sha256'
    if ($locked) {
        if ($sha256 -ne $locked.ToLowerInvariant()) {
            Write-Host "    [불일치] $Name sha256: lock $locked, 실제 $sha256" -ForegroundColor Red
            return $null
        }
        Write-Ok "sha256 일치 (tools.lock.json): $sha256"
        return 'verified'
    }
    if ($PSCmdlet.ShouldProcess("tools.lock.json: tools.$Name.sha256 = $sha256", 'TOFU 기록')) {
        $Entry.sha256 = $sha256
        $script:LockDirty = $true
        Write-Ok "sha256 첫 기록 (TOFU): $sha256"
        return 'recorded'
    }
    return 'unrecorded'
}

function Get-PinnedArtifact {
    <# lock 항목의 download 경로에 파일을 확보하고 검증. 경로 반환 ($null = WhatIf 로 건너뜀). #>
    [CmdletBinding(SupportsShouldProcess)]
    param([string]$Name, $Entry)
    $dest = [System.IO.Path]::GetFullPath((Join-Path $root (Get-ToolProperty -Entry $Entry -Name 'download')))
    if (Test-Path -LiteralPath $dest -PathType Leaf) {
        Write-Detail "이미 있음: $dest"
        $state = Test-ArtifactHash -Name $Name -Entry $Entry -File $dest
        if (-not $state) {
            Stop-Script "$Name 파일의 해시가 고정 값과 다릅니다: $dest" -Hint @(
                '파일이 손상되었거나 바뀌었습니다. 파일을 지우고 다시 실행하세요.',
                '업스트림이 정말로 바뀐 경우에만 tools.lock.json 의 sha256 을 null 로 되돌리세요 (README 참고).'
            )
        }
        $script:ToolState[$Name] = $state
        return $dest
    }
    $url = $Entry.url
    if (-not $PSCmdlet.ShouldProcess("$url -> $dest", '다운로드')) {
        $script:ToolState[$Name] = 'would download'
        return $null
    }
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $dest) | Out-Null
    $part = "$dest.part"
    Write-Detail "다운로드: $url"
    try {
        Invoke-WebRequest -Uri $url -OutFile $part -Headers @{ 'User-Agent' = 'laftel-patches-setup' } -MaximumRetryCount 2 -RetryIntervalSec 3
    }
    catch {
        if (Test-Path -LiteralPath $part) { Remove-Item -LiteralPath $part -Force }
        Stop-Script "$Name 다운로드 실패: $($_.Exception.Message)" -Hint "URL: $url"
    }
    $size = (Get-Item -LiteralPath $part).Length
    Write-Detail ("받은 크기: {0:N0} bytes" -f $size)
    $state = Test-ArtifactHash -Name $Name -Entry $Entry -File $part
    if (-not $state) {
        Remove-Item -LiteralPath $part -Force
        Stop-Script "$Name 다운로드 파일의 해시 검증 실패 (삭제함)." -Hint 'tools.lock.json 의 값과 URL 을 확인하세요.'
    }
    Move-Item -LiteralPath $part -Destination $dest -Force
    $script:ToolState[$Name] = $state
    return $dest
}

function Expand-PinnedArchive {
    <# zip/tgz 를 extractTo 로 푼다 (staging 폴더에 푼 뒤 이름 변경). #>
    [CmdletBinding(SupportsShouldProcess)]
    param([string]$Name, $Entry, [string]$Archive)
    $extractTo = [System.IO.Path]::GetFullPath((Join-Path $root $Entry.extractTo))
    $target = [System.IO.Path]::GetFullPath((Join-Path $root $Entry.path))
    if (-not $PSCmdlet.ShouldProcess("$Archive -> $extractTo", '압축 해제')) { return }
    $staging = "$extractTo.part"
    if (Test-Path -LiteralPath $staging) { Remove-Item -LiteralPath $staging -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $staging | Out-Null
    switch ($Entry.archive) {
        'zip' { Expand-Archive -LiteralPath $Archive -DestinationPath $staging -Force }
        'tgz' {
            if (-not (Test-Path -LiteralPath $script:SystemTar)) { Stop-Script "tar.exe 가 없습니다: $($script:SystemTar)" -Hint 'Windows 10 1803 이상에 기본 포함됩니다.' }
            # Git 의 GNU tar 는 'C:' 를 원격 호스트로 해석하므로 System32 의 bsdtar 를 명시적으로 쓴다.
            $code = Invoke-NativeLive -FilePath $script:SystemTar -ArgumentList @('-xzf', $Archive, '-C', $staging)
            if ($code -ne 0) { Stop-Script "tar 압축 해제 실패 (exit $code): $Archive" }
        }
        default { throw "알 수 없는 archive 형식: $($Entry.archive)" }
    }
    if (Test-Path -LiteralPath $extractTo) { Remove-Item -LiteralPath $extractTo -Recurse -Force }
    Move-Item -LiteralPath $staging -Destination $extractTo
    if (-not (Test-Path -LiteralPath $target)) {
        Stop-Script "$Name 압축 해제 후 예상 파일이 없습니다: $target" -Hint "tools.lock.json 의 $Name.path 를 확인하세요."
    }
    Write-Ok "설치: $target"
}

function Install-PinnedTool {
    [CmdletBinding(SupportsShouldProcess)]
    param([string]$Name)
    $entry = Get-ToolEntry -Name $Name -Lock $lock
    Write-Step "$Name $($entry.version)"
    $target = [System.IO.Path]::GetFullPath((Join-Path $root $entry.path))
    $archive = Get-ToolProperty -Entry $entry -Name 'archive'
    if ($archive) {
        $dl = [System.IO.Path]::GetFullPath((Join-Path $root $entry.download))
        if ((Test-Path -LiteralPath $target) -and -not (Test-Path -LiteralPath $dl)) {
            Write-Detail "설치됨: $target (원본 아카이브가 없어 해시 재검증은 건너뜀)"
            $script:ToolState[$Name] = 'present (archive removed, not re-verified)'
            return
        }
        $file = Get-PinnedArtifact -Name $Name -Entry $entry
        if ($file -and -not (Test-Path -LiteralPath $target)) {
            Expand-PinnedArchive -Name $Name -Entry $entry -Archive $file
        }
        elseif ($file) { Write-Detail "설치됨: $target" }
    }
    else {
        $null = Get-PinnedArtifact -Name $Name -Entry $entry
    }
}

function Test-HermescBinary {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Name)
    $exe = Get-ToolPath $Name
    $expected = [string](Get-ToolEntry -Name $Name).hbc
    if (-not $exe) { return }
    $r = Invoke-NativeCapture -FilePath $exe -ArgumentList @('-version') -TimeoutSec 60
    $text = $r.StdOut + $r.StdErr
    if ($text -match 'HBC bytecode version:\s*(\d+)') {
        if ($Matches[1] -eq $expected) { Write-Ok "${Name}: HBC bytecode version $expected" }
        else { Write-Warning "$Name 이 HBC $($Matches[1]) 을 보고합니다. tools.lock.json 의 hbc 는 $expected 입니다." }
    }
    else { Write-Warning "$Name -version 출력을 해석하지 못했습니다 (exit $($r.ExitCode))." }
}

# ---------------------------------------------------------------------------
# 선행 조건 (winget)
# ---------------------------------------------------------------------------
function Install-Prerequisite {
    [CmdletBinding(SupportsShouldProcess)]
    param()
    Write-Step '선행 조건 (winget): JDK 21, Git'
    $winget = Get-Command winget.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $winget) {
        Write-Warning 'winget 이 없습니다. Microsoft Store 의 "앱 설치 관리자(App Installer)"를 설치하거나 JDK 21/Git 을 직접 설치하세요.'
        return
    }
    $wingetCommon = @('--exact', '--source', 'winget', '--accept-package-agreements', '--accept-source-agreements')

    $java = Find-Java
    if ($java) { Write-Ok "Java $($java.Major) 있음: $($java.Exe) [$($java.Source)]" }
    elseif ($PSCmdlet.ShouldProcess('EclipseAdoptium.Temurin.21.JDK', 'winget install')) {
        $code = Invoke-NativeLive -FilePath $winget.Source -ArgumentList (@('install', '--id', 'EclipseAdoptium.Temurin.21.JDK') + $wingetCommon)
        if ($code -ne 0) { Write-Warning "winget 종료 코드 $code (이미 설치됨/취소/실패일 수 있음)." }
        Write-Detail 'Temurin MSI 기본 설정은 PATH 만 추가하고 JAVA_HOME 은 설정하지 않습니다. 새 PowerShell 창에서 확인하세요.'
    }

    $git = Get-Command git.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($git) { Write-Ok "Git 있음: $($git.Source)" }
    elseif ($PSCmdlet.ShouldProcess('Git.Git', 'winget install')) {
        $code = Invoke-NativeLive -FilePath $winget.Source -ArgumentList (@('install', '--id', 'Git.Git') + $wingetCommon)
        if ($code -ne 0) { Write-Warning "winget 종료 코드 $code (이미 설치됨/취소/실패일 수 있음)." }
        Write-Detail '설치 후: git config --global core.longpaths true, 그리고 git add -f gradle.properties (docs\workflow.md 참고)'
    }
}

# ---------------------------------------------------------------------------
# Android SDK (cmdline-tools + sdkmanager)
# ---------------------------------------------------------------------------
function Install-AndroidSdkPackage {
    [CmdletBinding(SupportsShouldProcess)]
    param()
    Write-Step "Android SDK (platforms;$($script:RequiredSdkPlatform), build-tools;$($script:RequiredBuildTools), platform-tools)"
    $java = Find-Java
    if (-not $java) {
        if ($WhatIfPreference) { Write-Warning 'JDK 21+ 가 없어 실제 실행 시 sdkmanager 단계에서 중단됩니다 (-InstallPrereqs 먼저).' }
        else { Stop-Script 'sdkmanager 실행에 JDK 가 필요합니다.' -Hint (Get-JavaMissingHint) }
    }
    $found = Find-AndroidSdk
    $sdk = if ($found) { $found.Path } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    Write-Detail "SDK 위치: $sdk"
    $sm = Join-Path $sdk 'cmdline-tools\latest\bin\sdkmanager.bat'

    if (-not (Test-Path -LiteralPath $sm)) {
        $entry = Get-ToolEntry -Name 'android-cmdline-tools' -Lock $lock
        $zip = Get-PinnedArtifact -Name 'android-cmdline-tools' -Entry $entry
        $latest = Join-Path $sdk 'cmdline-tools\latest'
        if ($zip -and $PSCmdlet.ShouldProcess("$zip -> $latest", '압축 해제')) {
            $x = Join-Path $sdk 'cmdline-tools\_x'
            if (Test-Path -LiteralPath $x) { Remove-Item -LiteralPath $x -Recurse -Force }
            New-Item -ItemType Directory -Force -Path $x | Out-Null
            Expand-Archive -LiteralPath $zip -DestinationPath $x -Force
            if (Test-Path -LiteralPath $latest) { Remove-Item -LiteralPath $latest -Recurse -Force }
            Move-Item -LiteralPath (Join-Path $x 'cmdline-tools') -Destination $latest
            Remove-Item -LiteralPath $x -Recurse -Force
            Write-Ok "cmdline-tools 설치: $latest"
        }
    }
    else { Write-Ok "cmdline-tools 있음: $sm" }

    $childEnv = @{}
    if ($java) { $childEnv['JAVA_HOME'] = $java.Home }
    if ($PSCmdlet.ShouldProcess($sdk, 'sdkmanager --licenses (대화형: 라이선스를 직접 읽고 y 로 동의)')) {
        if (-not (Test-Path -LiteralPath $sm)) { Stop-Script "sdkmanager 가 없습니다: $sm" }
        Write-Host '    아래 라이선스는 사용자가 직접 읽고 동의해야 합니다.' -ForegroundColor Yellow
        $raw = '"--sdk_root=' + $sdk + '" --licenses'
        $code = Invoke-NativeLive -FilePath $sm -RawArguments $raw -Environment $childEnv
        if ($code -ne 0) { Write-Warning "sdkmanager --licenses 종료 코드 $code" }
    }
    $pkgs = @("platforms;$($script:RequiredSdkPlatform)", "build-tools;$($script:RequiredBuildTools)", 'platform-tools')
    if ($PSCmdlet.ShouldProcess($sdk, "sdkmanager install $($pkgs -join ' ')")) {
        $raw = '"--sdk_root=' + $sdk + '" ' + (($pkgs | ForEach-Object { '"' + $_ + '"' }) -join ' ')
        $code = Invoke-NativeLive -FilePath $sm -RawArguments $raw -Environment $childEnv
        if ($code -ne 0) { Stop-Script "sdkmanager 패키지 설치 실패 (exit $code)." -Hint '라이선스 미동의, 네트워크 문제일 수 있습니다. 다시 실행하세요.' }
    }
    $cur = [Environment]::GetEnvironmentVariable('ANDROID_HOME', 'User')
    if ($cur -ne $sdk) {
        if ($PSCmdlet.ShouldProcess("사용자 환경 변수 ANDROID_HOME = $sdk (현재: $cur)", '설정')) {
            [Environment]::SetEnvironmentVariable('ANDROID_HOME', $sdk, 'User')
            $env:ANDROID_HOME = $sdk
            Write-Ok "ANDROID_HOME (User) = $sdk  (다른 창은 새로 열어야 반영)"
        }
    }
}

# ---------------------------------------------------------------------------
# 선택: hermes-dec (venv)
# ---------------------------------------------------------------------------
function Install-HermesDec {
    [CmdletBinding(SupportsShouldProcess)]
    param()
    $entry = Get-ToolEntry -Name 'hermes-dec' -Lock $lock
    Write-Step "hermes-dec $($entry.version) (venv)"
    $py = Find-Python
    if (-not $py) { Stop-Script 'Python 3.10+ 가 PATH 에 없습니다.' -Hint 'python.org 설치본을 PATH 에 추가하세요 (WindowsApps 스텁 제외).' }
    $venv = [System.IO.Path]::GetFullPath((Join-Path $root $entry.venv))
    $vpy = Join-Path $venv 'Scripts\python.exe'
    $exe = [System.IO.Path]::GetFullPath((Join-Path $root $entry.path))
    if (-not (Test-Path -LiteralPath $vpy)) {
        if ($PSCmdlet.ShouldProcess($venv, "python -I -m venv (Python $($py.Version))")) {
            $code = Invoke-NativeLive -FilePath $py.Exe -ArgumentList @('-I', '-m', 'venv', $venv)
            if ($code -ne 0) { Stop-Script "venv 생성 실패 (exit $code)" }
        }
        else { $script:ToolState['hermes-dec'] = 'would install'; return }
    }
    $installed = $null
    if (Test-Path -LiteralPath $vpy) {
        $r = Invoke-NativeCapture -FilePath $vpy -ArgumentList @('-I', '-m', 'pip', 'show', 'hermes-dec') -TimeoutSec 120
        if ($r.ExitCode -eq 0 -and $r.StdOut -match '(?m)^Version:\s*(\S+)') { $installed = $Matches[1] }
    }
    if ($installed -eq $entry.version -and (Test-Path -LiteralPath $exe)) {
        Write-Ok "hermes-dec $installed 설치됨: $exe"
        $script:ToolState['hermes-dec'] = "installed $installed"
        return
    }
    if ($PSCmdlet.ShouldProcess($venv, "pip install $($entry.pip)")) {
        $code = Invoke-NativeLive -FilePath $vpy -ArgumentList @('-I', '-m', 'pip', 'install', '--disable-pip-version-check', '--no-input', $entry.pip)
        if ($code -ne 0) { Stop-Script "pip install $($entry.pip) 실패 (exit $code)" }
        $script:ToolState['hermes-dec'] = "installed $($entry.version)"
    }
    else { $script:ToolState['hermes-dec'] = 'would install' }
}

# ---------------------------------------------------------------------------
# local.properties
# ---------------------------------------------------------------------------
function New-LocalPropertiesFile {
    [CmdletBinding(SupportsShouldProcess)]
    param()
    $lp = Join-Path $root 'local.properties'
    if (Test-Path -LiteralPath $lp) { Write-Detail 'local.properties 있음 (변경하지 않음)'; return }
    $sdk = Find-AndroidSdk
    if (-not $sdk) { Write-Detail 'Android SDK 를 찾지 못해 local.properties 를 만들지 않습니다.'; return }
    $line = 'sdk.dir=' + (ConvertTo-PropertiesValue -Value $sdk.Path)
    if ($PSCmdlet.ShouldProcess($lp, "생성 ($line)")) {
        $text = "# Generated by scripts/setup-tools.ps1 (gitignored, machine specific)`n$line`n"
        [System.IO.File]::WriteAllText($lp, $text, [System.Text.UTF8Encoding]::new($false))
        Write-Ok "local.properties 생성: $line"
    }
}

# ---------------------------------------------------------------------------
# 상태 표
# ---------------------------------------------------------------------------
function Show-SetupStatus {
    [CmdletBinding()]
    param()
    $rows = [System.Collections.Generic.List[object]]::new()
    $add = { param($item, $status, $detail) $rows.Add([pscustomobject]@{ Item = $item; Status = $status; Detail = $detail }) }

    $java = Find-Java
    if ($java) { & $add "Java $($script:RequiredJavaMajor)+" 'OK' "$($java.Version) $($java.Vendor) [$($java.Source)] $($java.Exe)" }
    else {
        $any = @(Find-Java -All)
        $d = if ($any.Count) { 'too old: ' + (($any | ForEach-Object { "$($_.Major) ($($_.Exe))" }) -join ', ') } else { 'not found (JAVA_HOME / PATH / Android Studio jbr / Program Files)' }
        & $add "Java $($script:RequiredJavaMajor)+" 'MISSING' $d
    }

    $sdk = Find-AndroidSdk
    if ($sdk) {
        & $add 'Android SDK' 'OK' "$($sdk.Path) [$($sdk.Source)]"
        & $add "platforms;$($script:RequiredSdkPlatform)" ($sdk.Platform ? 'OK' : 'MISSING') "$($sdk.Path)\platforms\$($script:RequiredSdkPlatform)"
        & $add "build-tools;$($script:RequiredBuildTools)" ($sdk.BuildTools ? 'OK' : 'MISSING') "$($sdk.Path)\build-tools\$($script:RequiredBuildTools)"
        & $add 'SDK licenses' ($sdk.Licenses ? 'OK' : 'MISSING') ($sdk.Licenses ? 'licenses\android-sdk-license' : 'sdkmanager --licenses 필요')
        $lp = Join-Path $root 'local.properties'
        $lpDir = Read-LocalProperty -Path $lp -Key 'sdk.dir'
        if ($lpDir) { & $add 'local.properties sdk.dir' 'OK' $lpDir }
        elseif ($env:ANDROID_HOME -or $env:ANDROID_SDK_ROOT) { & $add 'local.properties sdk.dir' '-' 'ANDROID_HOME/ANDROID_SDK_ROOT 사용' }
        else { & $add 'local.properties sdk.dir' 'WARN' 'Gradle plugin 은 Windows 기본 경로를 모름: local.properties 또는 ANDROID_HOME 필요' }
    }
    else {
        & $add 'Android SDK' 'MISSING' 'scripts\setup-tools.ps1 -InstallAndroidSdk (또는 Android Studio)'
        & $add "platforms;$($script:RequiredSdkPlatform)" 'MISSING' ''
        & $add "build-tools;$($script:RequiredBuildTools)" 'MISSING' ''
    }

    $adb = Find-Adb
    if ($adb) {
        $v = ''
        try {
            $r = Invoke-NativeCapture -FilePath $adb -ArgumentList @('version') -TimeoutSec 20
            $vl = @(($r.StdOut -split "`r?`n") | Where-Object { $_ -match '^Version\s' })
            $v = if ($vl.Count) { $vl[0].Trim() } else { (($r.StdOut -split "`r?`n") | Select-Object -First 1) }
        }
        catch { $v = '(version 확인 실패)' }
        & $add 'adb' 'OK' "$v  $adb"
    }
    else { & $add 'adb' 'MISSING' 'platform-tools 필요 (-InstallAndroidSdk 또는 winget Google.PlatformTools)' }

    $py = Find-Python
    & $add 'python (analysis CLIs)' ($py ? 'OK' : 'MISSING') ($py ? "$($py.Version) $($py.Exe)" : 'Python 3.10+ 필요 (python -I 로 실행)')

    $git = Get-Command git.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    & $add 'git' ($git ? 'OK' : 'WARN') ($git ? $git.Source : '빌드에는 불필요, 커밋에 필요 (-InstallPrereqs)')

    $gp = Join-Path $root 'gradle.properties'
    & $add 'gradle.properties' ((Test-Path -LiteralPath $gp) ? 'OK' : 'MISSING') '추적 대상 (version=). 자격 증명은 ~/.gradle/gradle.properties 에만'

    $toolRows = @(
        @{ Name = 'morphe-desktop'; Optional = $false; Skipped = $false },
        @{ Name = 'jadx'; Optional = $false; Skipped = [bool]$SkipJadx },
        @{ Name = 'hermesc'; Optional = $false; Skipped = [bool]$SkipHermesc },
        @{ Name = 'hermesc-98'; Optional = $false; Skipped = [bool]$SkipHermesc },
        @{ Name = 'apkeditor'; Optional = $true; Skipped = $false },
        @{ Name = 'hermes-dec'; Optional = $true; Skipped = $false }
    )
    foreach ($t in $toolRows) {
        $entry = Get-ToolEntry -Name $t.Name -Lock $lock
        $p = Get-ToolPath $t.Name
        $label = "$($t.Name) $($entry.version)"
        $state = if ($script:ToolState.ContainsKey($t.Name)) { $script:ToolState[$t.Name] } else { $null }
        if ($p) {
            $sha = Get-ToolProperty -Entry $entry -Name 'sha256'
            $hashNote = if ($state) { $state } elseif ($t.Name -eq 'hermes-dec') { 'pip (not hash-pinned)' } elseif ($sha) { 'sha256 pinned' } else { 'sha256 not recorded' }
            & $add $label 'OK' "$hashNote  $p"
        }
        elseif ($t.Skipped) { & $add $label 'SKIPPED' '' }
        elseif ($t.Optional) { & $add $label 'optional' "not installed ($((Get-ToolProperty -Entry $entry -Name 'setupFlag')))" }
        else { & $add $label 'MISSING' ($state ? $state : 'scripts\setup-tools.ps1') }
    }

    $ghUser = $env:GITHUB_ACTOR; $ghTok = $env:GITHUB_TOKEN
    if ($ghUser -and $ghTok) { & $add 'GITHUB_ACTOR/GITHUB_TOKEN' 'WARN' '둘 다 설정됨: plugin 이 GitHub Packages 를 추가함. build.ps1 은 자식 프로세스에서 제거함' }

    Write-Step '상태'
    ($rows | Format-Table -AutoSize -Wrap | Out-String -Width 220).TrimEnd() | Write-Host

    # 주의: 'ForEach-Object <MemberName>' 은 -WhatIf 에서 건너뛰므로 스크립트 블록을 쓴다.
    $missing = @($rows | Where-Object { $_.Status -eq 'MISSING' } | ForEach-Object { $_.Item })
    if ($missing.Count) {
        Write-Host ''
        Write-Host ('부족한 항목: ' + ($missing -join ', ')) -ForegroundColor Yellow
        Write-Host '  - JDK/Git:   .\scripts\setup-tools.ps1 -InstallPrereqs' -ForegroundColor Yellow
        Write-Host '  - SDK:       .\scripts\setup-tools.ps1 -InstallAndroidSdk' -ForegroundColor Yellow
        Write-Host '  - 자세한 흐름: docs\workflow.md' -ForegroundColor Yellow
    }
    else {
        Write-Host ''
        Write-Host '필수 항목이 모두 준비되었습니다. 다음: .\scripts\prepare-apk.ps1 -> .\scripts\build.ps1 -> .\scripts\patch.ps1' -ForegroundColor Green
    }
}

# ---------------------------------------------------------------------------
# main
# ---------------------------------------------------------------------------
Write-Step "Laftel patch workspace 도구 설정: $root"
if ($WhatIfPreference) { Write-Detail '-WhatIf: 실제 변경 없이 수행할 작업만 표시합니다.' }

if ($InstallPrereqs) { Install-Prerequisite }
if ($InstallAndroidSdk) { Install-AndroidSdkPackage }

Install-PinnedTool -Name 'morphe-desktop'
if (-not $SkipJadx) { Install-PinnedTool -Name 'jadx' }
if (-not $SkipHermesc) {
    foreach ($name in 'hermesc', 'hermesc-98') {
        Install-PinnedTool -Name $name
        Test-HermescBinary -Name $name
    }
}
if ($WithApkEditor) { Install-PinnedTool -Name 'apkeditor' }
if ($WithHermesDec) { Install-HermesDec }

Write-Step 'local.properties'
New-LocalPropertiesFile

if ($script:LockDirty) {
    if ($PSCmdlet.ShouldProcess((Get-ToolsLockPath), 'TOFU sha256 저장')) {
        Save-ToolsLock -Lock $lock
        Write-Ok 'tools\tools.lock.json 갱신 (커밋 대상)'
    }
}

Show-SetupStatus
