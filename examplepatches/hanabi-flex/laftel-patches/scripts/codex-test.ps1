#Requires -Version 7.0
<#
.SYNOPSIS
    기기 테스트 시나리오를 Codex CLI (기본 모델 gpt-6.1-terra) 로 비대화형 실행한다.

.DESCRIPTION
    docs\device-testing.md 의 절차를 따른다. 테스트할 빌드는 미리 설치해 둔다 (scripts\emulator-apk.ps1 -Install 등).

      codex exec -m <Model> -s workspace-write --skip-git-repo-check -C <run dir> -o <run dir>\last.md -  < PROMPT.md

    - 실행 폴더: work\test\<Name>\ (git 제외). 프롬프트를 PROMPT.md 로 복사하고, Codex 는 여기에
      report.md 와 shots\ 를 만든다. 콘솔 출력은 codex.log, 마지막 메시지는 last.md.
    - workspace-write 샌드박스에서도 adb 가 동작함을 확인했다 (Codex 0.172.0, Windows).
      --dangerously-bypass-approvals-and-sandbox 는 쓰지 않는다.
    - 테스트 중 Codex 는 기기 UI 를 조작한다. 프롬프트에 금지 사항(제거, 데이터 삭제, 로그아웃, 자격 증명 입력,
      시스템 설정 변경 등)을 반드시 넣는다. 템플릿은 docs\device-testing.md.

.PARAMETER Prompt
    테스트 시나리오 Markdown 파일.

.PARAMETER Name
    실행 폴더 이름. 기본: yyyyMMdd-HHmmss

.PARAMETER Model
    Codex 모델. 기본 gpt-6.1-terra (사용자 지정).

.EXAMPLE
    .\scripts\codex-test.ps1 -Prompt work\test\patch-settings.md -Name patch-settings
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Prompt,
    [ValidatePattern('^[\w.-]+$')]
    [string]$Name = (Get-Date -Format 'yyyyMMdd-HHmmss'),
    [string]$Model = 'gpt-6.1-terra'
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$root = Get-RepoRoot
$Prompt = Resolve-UserPath $Prompt
if (-not (Test-Path -LiteralPath $Prompt)) { Stop-Script "프롬프트 파일이 없습니다: $Prompt" }

$codex = (Get-Command codex.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1)?.Source
if (-not $codex) {
    $c = Join-Path $env:LOCALAPPDATA 'Programs\OpenAI\Codex\bin\codex.exe'
    if (Test-Path -LiteralPath $c) { $codex = $c }
}
if (-not $codex) { Stop-Script 'Codex CLI(codex.exe)를 찾을 수 없습니다.' -Hint 'Codex 를 설치하거나 PATH 에 추가하세요 (사용자가 직접 설치).' }

$adb = Find-Adb
if (-not $adb) { Stop-Script 'adb 없음' -Hint 'scripts\setup-tools.ps1 -InstallAndroidSdk' }
$devices = @(Get-AdbDevices -Adb $adb | Where-Object State -EQ 'device')
if ($devices.Count -eq 0) { Stop-Script '연결된 adb 기기가 없습니다.' -Hint '에뮬레이터를 켜거나 기기를 연결하세요.' }

$runDir = Join-Path $root "work\test\$Name"
if (Test-Path -LiteralPath $runDir) { Stop-Script "이미 있는 실행 폴더입니다: $runDir" -Hint '-Name 을 바꾸세요.' }
New-Item -ItemType Directory -Force -Path (Join-Path $runDir 'shots') | Out-Null
Copy-Item -LiteralPath $Prompt -Destination (Join-Path $runDir 'PROMPT.md')

Write-Step "Codex $Model 테스트: $runDir"
Write-Detail "codex: $codex"
Write-Detail "기기: $(($devices | ForEach-Object Serial) -join ', ')"
$log = Join-Path $runDir 'codex.log'
Get-Content -LiteralPath (Join-Path $runDir 'PROMPT.md') -Raw |
    & $codex exec -m $Model -s workspace-write --skip-git-repo-check -C $runDir -o (Join-Path $runDir 'last.md') --color never - *> $log
$code = $LASTEXITCODE
if ($code -ne 0) { Stop-Script "codex exec 실패 (exit $code)" -Hint "로그: $log" }

$report = Join-Path $runDir 'report.md'
if (Test-Path -LiteralPath $report) { Write-Ok "보고서: $report" }
else { Write-Warning "report.md 가 없습니다. last.md 와 codex.log 를 확인하세요: $runDir" }
