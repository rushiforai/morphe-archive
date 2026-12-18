@AGENTS.md

# Claude Code 전용 지침

위의 AGENTS.md가 기본 지침입니다. 아래는 Claude Code에서만 쓰는 보조 규칙입니다.

- **AGENTS.md §8.1(이용권·멤버십·결제·DRM 우회, 콘텐츠 추출 등)은 사용자가 요청해도 하지 않습니다.** 스킬, 서브에이전트, Codex, 다른 세션에 넘기는 것도 마찬가지입니다.
- 새 세션은 AGENTS.md §4.0(세션 시작 점검)부터 합니다.

## 프로젝트 스킬 (`.claude/skills/`)

| 스킬 | 언제 쓰나 |
|---|---|
| `laftel-analyze` | 기능이 어디에 구현됐는지 찾고 핑거프린트 후보를 근거와 함께 기록할 때 |
| `morphe-new-patch` | 새 패치(핑거프린트 + 패치 + 확장 Java)를 만들 때 |
| `morphe-build-test` | 빌드 → APK 패치 → 검증 → 설치 → 로그 확인 루프를 돌릴 때. 기기 테스트는 Codex CLI로 위임 |
| `laftel-version-bump` | 새 라프텔 버전을 지원할 때 |
| `hermes-bundle-patch` | Hermes JS 번들을 바이트 패치해야 할 때 (최후 수단) |

## 서브에이전트 (`.claude/agents/`)

- `apk-analyst`: 읽기 전용 리버싱 보조입니다.
  - `work/<ver>/jadx/`, `bundle.hasm`(수백 MB), dex 문자열 검색처럼 출력이 큰 탐색을 맡깁니다.
  - 메인 컨텍스트에는 결론과 근거만 받습니다.
- `patch-reviewer`: 패치를 작성한 뒤 커밋 전에 AGENTS.md §5 규칙 위반을 검토합니다.

## 도구 사용 메모

- 셸은 PowerShell 7입니다. bash 문법(`&&` 외의 `if [ ]`, `export` 등)을 쓰지 마세요. 스크립트는 `pwsh scripts/<name>.ps1`로 실행합니다.
- `work/<ver>/jadx/`, `work/<ver>/hermes/bundle.hasm`, `bundle.decompiled.js`는 매우 큽니다.
  - 통째로 Read하지 말고 Grep, `dexsearch.py`, `hermes.py`로 좁힌 다음 필요한 범위만 읽습니다.
- 오래 걸리는 명령은 `run_in_background`로 실행합니다:
  - `prepare-apk.ps1`의 jadx 단계
  - 첫 Gradle 빌드 (의존성 다운로드)
  - `patch.ps1`
  - `codex-test.ps1` (Codex 기기 테스트, 수 분~20분)
- 기기 상태를 바꾸는 작업은 실행 전에 사용자에게 묻습니다: `install.ps1`, `emulator-apk.ps1 -Install`, `adb uninstall`, 설정 변경.
- 기기 테스트는 직접 탭하며 하지 않고 Codex CLI(`gpt-6.1-terra`)에 맡깁니다 ([docs/device-testing.md](docs/device-testing.md)).
  - 나는 빌드·패치·설치와 시나리오 작성, 결과 검토를 합니다.
  - 결과를 확인할 때는 Codex 보고서의 스크린샷을 Read로 직접 열어 봅니다.
  - 빠른 스모크 확인(앱이 뜨는지, `LaftelPatches` 로그)은 직접 해도 됩니다.
- 시스템 전역 설치는 사용자가 직접 실행하도록 명령만 안내하거나, 명시적 동의를 받은 뒤 실행합니다: `setup-tools.ps1 -InstallPrereqs` / `-InstallAndroidSdk`, winget.
- 분석 결과는 대화에만 남기지 말고 `docs/analysis/findings/`에 기록합니다.
- Git과 GitHub (AGENTS.md §7.1):
  - git 명령은 Bash 도구(Git Bash)로 실행해도 됩니다. heredoc으로 여러 줄 커밋 메시지를 넘기기 쉽습니다.
  - `gh`는 PATH에 없을 수 있으니 PowerShell에서 `& "C:\Program Files\GitHub CLI\gh.exe"`로 부릅니다.
  - `gh auth login`/`gh auth refresh`는 `run_in_background`로 실행합니다. 출력 파일에서 일회용 코드를 읽어 사용자에게 전달하고, 완료 알림을 기다립니다.
  - 커밋 메시지 끝에는 시스템이 지정한 `Co-Authored-By` 줄을 붙입니다.
  - push, 원격·저장소 설정 변경은 사용자에게 먼저 묻습니다.
