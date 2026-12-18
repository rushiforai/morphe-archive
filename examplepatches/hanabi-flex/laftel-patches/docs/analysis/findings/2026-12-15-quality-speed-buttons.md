# 2026-12-15 화질·재생 속도 버튼 (Quality and speed buttons) — 라프텔 3.124.0

요청 1번(화질 버튼), 2번(재생 속도 버튼 + 길게 눌러 1배속) 항목과, 5번 스위치를 오른쪽 아래로 옮긴 작업.
공통 오버레이는 [2026-12-15-seek-buttons.md](2026-12-15-seek-buttons.md) §1을 따른다.

## 1. 구성

| 파일 | 역할 |
|---|---|
| `patches/.../shared/misc/player/Fingerprints.kt` | `LaftelPlayerViewSetPlaybackConfigFingerprint`, `PlaybackConfigGetQualityFingerprint` 추가 |
| `patches/.../shared/misc/player/PlayerOverlayPatch.kt` | `PlayerAccess`에 `patch_getPlaybackRate()D`, `patch_getQuality()String` 추가 |
| `patches/.../interaction/menu/MenuButtonsPatch.kt` | 사용자 패치 `Quality and speed buttons` (`default = false`). `playerOverlayPatch`, `patchSettingsPatch` 의존 |
| `extensions/.../player/MenuButtons.java` | 버튼 2개, 표시 문구, 설정값 (`player.quality_button`, `player.speed_button`, 기본 켬) |
| `extensions/.../player/AppMenu.java` | 앱 자체 설정 서랍(⋮)을 열고 행·항목을 누르는 절차 |
| `extensions/.../player/HoldSwitch.java` | "길게 눌러 배속" 스위치 (5번, `Long press speed` 소속) |
| `extensions/.../player/PlayerOverlay.java` | 오른쪽 아래 줄 `bottomRight`, 줄의 빈 공간 계산 |
| `extensions/.../settings/PatchSettingsScreen.java` | "플레이어 버튼"에 "화질 버튼", "재생 속도 버튼" 행 추가 |

### 1.1 현재 값 읽기 (난독화 이름 없이)
- `LaftelPlayerView.setPlaybackConfig$laftel_team_laftel_player_release(PlaybackConfig)`가 `iput-object playbackConfig`
  후 `PlaybackConfig.getPlaybackRate()D`를 부른다. 핑거프린트로 이 메서드를 찾아 필드·호출 참조를 복사한다.
- 화질은 `PlaybackConfig.getQuality()Ljava/lang/String;` ("auto", 높이 문자열, 또는 null). 문구는 "자동" 또는 "1080P" 형태.
- 두 값은 표시용으로만 읽는다. 쓰지 않는다.

### 1.2 동작 방식: 앱 메뉴를 그대로 누른다
- 화질·속도를 직접 바꾸지 않고, 사용자가 누를 수 있는 앱 자체 메뉴를 대신 누른다.
  - 화질 버튼: ⋮ → "화질 설정" 행까지 연다. 고르는 것은 사용자.
  - 속도 버튼 탭: ⋮ → "재생 속도" 행까지 연다.
  - 속도 버튼 길게 누르기: ⋮ → "재생 속도" → "x 1.0"을 고르고, 목록이 남아 있으면 서랍의 X로 닫는다.
    이미 1.0이면 아무것도 하지 않는다. 손을 뗀 뒤(UP/CANCEL) 실행한다(누르는 중 탭이 겹치면 터치가 취소됨).
- 앱이 거는 검사(작품별 속도 허용, 화질 제한, 업셀 등)는 그대로 거친다. 우회가 아니다(AGENTS.md §8.1 확인).
- 각 단계는 50ms 간격으로 최대 2.5초 기다리고, 플레이어가 사라지면 중단한다. 결과는 `App menu: <what>: <result>` 로그.

### 1.3 뷰 트리 근거 (`work/test/viewtree-1`, 2340×1080, density 2.0)
- 모먼트 `[1302,992][1439,1040]`, 전체 화면 버튼 `[2244,968][2340,1064]`(설명·글자 없음), ⋮ `[2260,40][2308,88]`(설명 없음).
- 서랍 패널 x 1820–2340, 메인 행 설명 "화질 설정, 자동", "재생 속도, x 1.0".
- **서랍은 닫혀도 마운트·VISIBLE로 남는다.** 열림 판단은 화면 안 보임(유효 alpha, `getGlobalVisibleRect`)으로만 한다.
  서랍이 열린 동안 아래 컨트롤러도 트리에 남으므로, 열려 있으면 패치 버튼 줄을 숨긴다.

## 2. 구현에서 확인한 것

| 문제 | 근거 | 조치 |
|---|---|---|
| 합성 MotionEvent(`root.dispatchTouchEvent`)는 RN Pressable을 누르지 못함 | menu-1 로그 `tap had no effect, clicking instead` 2회, 이후 `performClick()`으로 열림 | `performClick()`만 사용 |
| 오른쪽 줄이 전체 화면 버튼과 겹침 | menu-1/2/3에서 계산한 끝보다 정확히 64px(32dp) 오른쪽 | 아래 두 가지 |
| ① 전체 화면 버튼 인식 | "가장 오른쪽 항목"이 다른 뷰를 고름 | 플레이어 오른쪽 끝(24dp 이내)에 닿는, 글자 없는 32dp 이상 클릭 뷰 중 가장 넓은 것. 컨트롤러 페이드인 중에도 포함(alpha 무시) |
| ② 줄 폭 | 처음 배치할 때 속도 문구 "속도 -" 기준의 `measure()` 결과가 뷰의 측정 캐시에 남아, 문구가 "속도 x 1.0"으로 늘어난 뒤에도 같은 값이 돌아옴. 버튼을 새로 만들면(설정 변경) 정상 | `measure()`를 쓰지 않음. 줄의 레이아웃이 최신이면 실제 폭(`getWidth`), 아니면 각 버튼의 글자 폭(`Layout.getDesiredWidth`) + 여백 + 그림 폭으로 추정. 고정 폭(위치 표시)은 고정값 |
| 서랍을 닫은 뒤 패치 버튼이 돌아오지 않음 | menu-2 관찰. 서랍은 레이아웃 없이 밀려 닫힘 | 서랍 때문에 숨긴 동안 preDraw마다 닫혔는지 확인 |
| 줄 폭이 바뀌면(문구 변경) 위치가 그대로 | — | preDraw에서 실제 폭이 지난번과 다르면 한 번 다시 배치 |

## 3. "길게 눌러 배속" 스위치 이동 (항목 5)
- 사용자 지정 위치: 오른쪽 아래, "모먼트"와 전체 화면 버튼 사이. 줄 순서는 스위치 → 화질 → 속도.
- 이름 "길게 눌러 배속"(사용자 요청) + 스위치 그림(켬 보라 `#816BFF`, 끔 반투명 흰색). 접근성 역할 `android.widget.Switch`, 체크 상태 제공.
- 자리가 모자라면 스위치부터 숨기고, 그래도 모자라면 오른쪽 줄 전체를 숨긴다. 왼쪽 줄(이동 버튼)과 따로 판단한다.

## 4. Codex 코드 리뷰 (gpt-6.2-sol, high, read-only, `work/test/review-menu/`)
| # | 지적 | 조치 |
|---|---|---|
| P1 | 닫힌 서랍의 행도 VISIBLE이라 잘못 누를 수 있음 | 화면 안에 보이는 패널을 찾고 그 안에서만 찾음 |
| P1 | 진행 중 절차가 플레이어와 묶이지 않음 | 단계마다 루트·플레이어 생존 확인 |
| P2 | 길게 누르는 중 합성 탭이 터치를 취소 | 손을 뗀 뒤 실행 |
| P2 | 오른쪽 줄 경계 계산 | §2의 전체 화면 버튼 인식, 서랍 열림 중 숨김 |
| P3 | 갱신 루프 | 숨김 중 1초 간격, 예외 후에도 계속 |
| P3 | 스위치 접근성 역할 | 추가 |

§8.1 우회 없음, 핑거프린트 유일, smali 정상으로 확인.

### 4.1 재리뷰 (같은 설정, `work/test/review-menu2/`, §2의 기기 테스트 수정 포함)
§8.1 우회 없음, §5 위반 없음.

| # | 지적 | 조치 |
|---|---|---|
| P1 | ⋮를 창 전체에서 찾고, 진행 중 확인은 플레이어 부착 여부뿐. 닫기 대기 400ms 사이 사용자가 서랍을 닫았다 다시 열면 그 서랍을 닫을 수 있음 | ⋮는 플레이어 영역 안에 있어야 함. 플레이어가 전체 화면을 벗어나면 중단. 400ms 동안 50ms마다 서랍을 확인하고, 닫히면 그 실행을 끝냄 |
| P1 | 자리가 모자라 숨은 오른쪽 줄은 라벨이 갱신되지 않아(예: "x 1.25"에서 "x 1.0"으로 돌아가도) 계속 숨을 수 있음 | 숨은 동안에도 1초마다 라벨 갱신, 자리 계산 직전에도 갱신(`MenuButtons.refreshLabels`) |
| P2 | 추정 폭과 실제 폭이 계속 다르면 매 프레임 전체 갱신 | 실제 폭이 바뀔 때만 한 번 다시 배치. 레이아웃이 최신이면 실제 폭 사용 |
| P2 | 1초 캐시가 위치 변화를 모름, 프레임마다 `Rect` 할당 | 플레이어·기준 버튼 위치와 플레이어 폭이 바뀌면 다시 계산. `Rect` 재사용(메인 스레드 전용) |
| P2 | `performClick()` 결과를 보지 않음, 닫기를 누르면 바로 성공으로 기록 | 처리되지 않은 클릭은 로그(`click on … not handled`). 닫기는 서랍이 실제로 닫힌 뒤 `done, drawer closed` |
| P3 | 합성 터치 시절의 인자·주석 | 정리 |

## 5. 기기 테스트 (Codex `gpt-6.1-terra`, 스크린샷·덤프 직접 확인)
에뮬레이터는 x86_64에서 arm64 앱을 번역 실행하므로 느리다. menu-1의 ANR은 커널 `soft lockup - CPU#3 stuck for 21s`로
VM 전체가 멈춘 것(시스템 로그도 같은 구간이 비어 있음)이며 패치 결함으로 보지 않는다.

| 실행 | 결과 |
|---|---|
| menu-1 | 설정 표시 PASS. 배치 FAIL(겹침). 화질 목록은 `performClick` 대체 경로로 열림. ANR(환경)로 이후 미실시 |
| menu-2 | 화질 목록(자동/1080P/720P/480P) 열림·X로 닫음, 속도 x 1.5 선택 → `speed=1.5`, 길게 눌러 x 1.0 복귀·목록 닫힘(업셀 없음), 1.0에서 길게 눌러도 무동작, 스위치 끔 1.0 / 켬 2.0. 배치 FAIL(첫 진입 64px 겹침), 서랍 닫은 뒤 버튼 미복귀 |
| menu-3 | 서랍 닫은 뒤 복귀 PASS. "화질 버튼" 설정 끔 → 화질만 빠짐, 켬 → 복귀(8px 간격). 첫 진입 겹침 FAIL(측정 캐시, §2 ②) |
| menu-4 | 첫 진입 PASS: 스위치 `[1667,976][1941,1056]`, 화질 `[1941,976][2084,1056]`, 속도 `[2084,976][2236,1056]`, 전체 화면 `[2244,968]`과 8px 간격. 숨김/표시 2회 동일. 화질·속도 목록 X로 닫은 뒤 두 줄 복귀(덤프 확인) |

| menu-5 (재리뷰 반영 후 회귀) | 첫 진입 배치 PASS(menu-4와 같은 좌표, 8px 간격). 화질 목록 열기·X 닫기 PASS. 속도 x 1.5 선택 → `speed=1.5` PASS. 길게 눌러 1배속: 결과는 정상(x 1.0, `speed=1.0`, 로그 `normal speed: done, drawer closed`)이나 놓은 뒤 서랍이 닫히기까지 약 3–4초(스크린샷 저장 시각 23:30:28.6, 로그 23:30:28.8). Codex는 "약 2초" 기대에 못 미쳐 FAIL로 적었음. 단계마다 RN 서랍 애니메이션을 기다리는 구조라 느린 에뮬레이터에서 길어진 것으로 보며, `not handled` 로그는 없음 |

모든 실행에서 FATAL, VerifyError, AbstractMethodError, IncompatibleClassChangeError 0건.

미검증: 실제 arm64 기기에서 메뉴가 잠깐 보이는 정도와 1배속 복귀에 걸리는 시간(에뮬레이터로는 판정 불가), 좁은 화면에서 스위치만 숨는 동작,
"재생 속도 버튼" 설정 끄기(화질 버튼 끄기와 같은 경로), 세로·PiP 화면.
