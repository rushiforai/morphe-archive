# 2026-12-15 초·프레임 이동 버튼 (Seek buttons) — 라프텔 3.124.0

요청 6번 항목(가로 전체 화면 왼쪽 아래 초/프레임 단위 이동 버튼). 설계 근거는
[2026-12-15-player-controls-feasibility.md](2026-12-15-player-controls-feasibility.md) §8.5(공통 오버레이)를 따른다.

## 1. 구성

| 파일 | 역할 |
|---|---|
| `patches/.../shared/misc/player/Fingerprints.kt` | `LaftelPlayerView` 생성자, `seekTo$laftel_team_laftel_player_release(D)V`, `emitProgress()V` 핑거프린트 |
| `patches/.../shared/misc/player/PlayerOverlayPatch.kt` | 내부 패치. `LaftelPlayerView`에 `PlayerAccess` 인터페이스를 붙이고 생성자 끝에서 `PlayerOverlay.onPlayerCreated(this)` 호출 |
| `patches/.../interaction/seek/SeekButtonsPatch.kt` | 사용자 패치 `Seek buttons` (`default = false`). `playerOverlayPatch`, `patchSettingsPatch` 의존 |
| `extensions/.../player/PlayerAccess.java` | `patch_getPositionMs()J`, `patch_getDurationMs()J`, `patch_seekToMs(D)V` |
| `extensions/.../player/PlayerOverlay.java` | `android.R.id.content` 위 투명 레이어. 표시 조건 판단과 위치 계산 |
| `extensions/.../player/SeekButtons.java` | 버튼 4개, 길게 눌러 반복, 설정값 |
| `extensions/.../settings/PatchSettingsScreen.java` | "플레이어 버튼" 섹션, 즉시 적용 스위치(재시작 안내 없음) |

### 1.1 위치·길이·이동 (난독화 이름 없이)
- `emitProgress()`가 `getDuration()`과 `Math.max(0, ((Impl) player).<pos>())`를 부른다. 핑거프린트로 이 두 호출을 찾고,
  `player` 필드 참조, cast 타입, 호출 디스크립터를 그대로 복사해 `patch_get*Ms`를 만든다.
- 패치 시점에 레지스터 연결을 검사한다: `iget-object vX, player` → `check-cast vX` → `invoke {vX}`, 위치 결과가 `Math.max`의 인자.
  하나라도 어긋나면 `PatchException`.
- 이동은 JS `seek`가 닿는 네이티브 `seekTo$…(D)V`를 그대로 부른다 (앱 자체 이동과 같은 경로, 내부 `Math.max(0, ms)`).
- 패치된 APK의 jadx 확인: `LaftelPlayerView implements PlayerAccess`, `patch_getPositionMs` = `((S1.C) player).i2()`,
  `patch_getDurationMs` = `getDuration()`, 생성자 `return` 직전에 `PlayerOverlay.onPlayerCreated(this)`.

### 1.2 표시 조건
다음을 모두 만족할 때만 레이어가 보인다 (`PlayerOverlay.Host.update`, 전역 레이아웃·preDraw마다 계산).
- 설정 ON, PiP 아님.
- 추적 중인 플레이어가 가로 창을 가득 채움 (너비 > 높이, 루트와 2px 이내).
- 플레이어 아래쪽 절반에 클릭 가능한 "에피소드" 버튼이 있고, **같은 부모에 클릭 가능한 "다음 화" 버튼**이 있음.
  - RN 버튼(`ReactViewGroup`)에는 content description이 없다. 라벨은 자식 `ReactTextView`의 텍스트다.
    첫 구현은 content description만 비교해서 버튼이 나오지 않았다 (seek-1, §3). 자식 텍스트(2단계까지)도 비교하도록 고쳤다.
  - "에피소드"+"다음 화" 행은 VOD 에피소드 컨트롤러(`midOptions`)에만 있다. 프리미어(함께 보기)와 라이브는 별도 플레이어·컨트롤러를
    써서 이 행이 없으므로 버튼이 나오지 않는다 (정적 분석 근거, **기기 미검증**: 테스트 계정에 해당 콘텐츠 없음).
- 컨트롤러가 숨김·잠금·서랍 열림 때 언마운트되므로 앵커가 사라지면서 버튼도 숨는다. 레이어 alpha는 앵커의 실효 alpha를 따른다.
- 레이어는 클릭 불가 `FrameLayout`이라 버튼 밖 터치는 아래로 전달된다. alpha 0.5 미만이면 버튼도 터치를 받지 않는다.

### 1.3 버튼 동작
- 레이블은 `-1s`, `-1f`, `+1f`, `+1s` (커밋 565c337 이후 변경, 처음엔 "-1초"/"-1프레임"…). content description은 "1초 뒤로" 등 그대로.
- `-1s`/`+1s`: ±1000ms. `-1f`/`+1f`: ±1000/24ms(약 42ms). 프레임 단계는 재생 위치 기준이라 화면 프레임 타임스탬프와
  어긋날 수 있다(대개 1프레임, 가끔 같은 프레임 또는 2프레임). 스트림 fps는 난독화된 Media3 호출 없이 읽을 수 없어 24fps 고정.
- 길이를 모르면(로딩·에피소드 전환 중) 이동하지 않는다. 목표는 `[0, duration-1]`로 자른다.
- 400ms 이상 누르면 반복(초 250ms, 프레임 100ms 간격). 손가락이 버튼 밖(터치 슬롭 초과)으로 나가면 반복을 멈추고 떼어도 이동하지 않는다.
  버튼이 숨거나 흐려지면 반복을 멈춘다.

### 1.4 재생 위치 표시
- `+1s` 오른쪽에 위치 텍스트. 설정 "재생 위치 표시"(pref `player.seek_readout`): 밀리초(기본) `05:27.720`, 프레임 `05:27 · 17f`, 끄기.
  1시간 이상이면 `1:05:27.720`. 길이를 모르면 `--:--.---`.
- 프레임 번호 = floor((ms % 1000) / 41.667), 00f~23f. 실제 23.976fps와 초 경계에서 하나쯤 어긋날 수 있음.
- `patch_getPositionMs()`를 메인 스레드에서 50ms마다 읽고, 보이지 않으면 건너뛰며, 떨어지면 멈춘다.
- 폭은 `h:mm:ss` 최댓값 기준으로 고정해 값이 바뀌어도 relayout이 없다 (TextView 고정 크기 → invalidate만).
- 설정이 바뀌면 `SeekButtons.layoutKey()`가 달라져 오버레이가 버튼 줄을 다시 만든다. 재시작 안내 없음.

## 2. Codex 코드 리뷰 (gpt-6.2-sol, high, read-only) 반영

| # | 지적 | 조치 |
|---|---|---|
| P1 | 앱이 이동을 허용하지 않는 플레이어에서도 이동 가능성 | "에피소드"+"다음 화" 같은 행 조건 추가 (§1.2). 앱 JS `seek`에는 범위 제한이 없음(hasm `seek`/`handleSeekEnd`) |
| P1 | static `WeakHashMap<View, Host>` 값이 루트를 강하게 참조해 Activity 누수 | 맵 제거. 레이어 tag에 `Host`를 두고 content 자식에서 찾음. 레이어가 떨어지면 `dispose()` |
| P2 | 프레임 단계 보장 안 됨 | 설명을 "24fps 기준(약 42ms)"로, 주석에 한계 명시 |
| P2 | 버튼 밖으로 밀거나 alpha 0일 때 반복 지속 | MOVE 슬롭 검사, alpha 0.5 미만이면 중단 |
| P2 | `commit()` 실패 시 스위치와 동작 불일치 | 실패 시 메모리 값 원복 후 `false` 반환 (스위치가 되돌아가고 저장 실패 안내) |
| P2 | 길이 미상일 때 이동 | `duration <= 0`이면 무시 |
| P3 | 앵커 전체 트리 탐색 | 이전 앵커가 유효하면 재사용 |
| P3 | 핑거프린트 레지스터 연결 미검증 | §1.1의 패치 시점 검사 |

## 3. 기기 테스트 (Codex `gpt-6.1-terra`, emulator-5554 x86_64, 테스트 프로필)

시나리오: `work/test/seek-1.md`. 대상 회차: 기동왕도 블루트강이 나타났다! 13화(가로 전체 화면).

| 실행 | 결과 | 원인·조치 |
|---|---|---|
| seek-1 | 버튼 미표시 | RN 버튼에 content description 없음 → 자식 텍스트 비교 추가 |
| seek-2 | 핵심 동작 PASS. 결함 2: OFF로 바꿔도 버튼 남음, 숨김 상태에서 왼쪽 아래 탭 시 컨트롤 안 나옴 | OFF: `refreshAll()`은 화면에 붙은 플레이어만 갱신 → 설정 화면에 있는 동안 떨어진 플레이어의 레이어는 옛 버튼 유지. `update()`에서 설정과 만든 상태가 다르면 다시 만들도록 수정. 탭: 시나리오에 패치 OFF 기준 비교 추가 |
| seek-3 | **전 단계 PASS** | — |

seek-3 상세 (`work/test/seek-3/report.md`, 스크린샷은 직접 확인):
- 버튼 bounds: -1초 `[4,976][96,1056]`, -1프레임 `[96,976][240,1056]`, +1프레임 `[240,976][390,1056]`, +1초 `[390,976][488,1056]`.
  "에피소드" `[877,968][1086,1064]`와 겹치지 않고 탐색 막대(y 913–952) 아래.
- ±1초: `391957 -> 392957`, `392957 -> 391957` ms, media session 위치 일치.
- 프레임: +41, +41, +41, -42 ms.
- 3초 길게 누르기: 앞으로 10회(+10000ms), 뒤로 9회(-9000ms). 기대치 약 11회와 차이는 에뮬레이터 부하로 판단.
- 손가락 이탈(T5b): 이탈 전 2회만 이동, 이탈 후와 뗄 때 추가 이동 없음.
- 재생 중 +1초 2회 각 +1000ms, 이후 PLAYING으로 계속 진행.
- 숨김 상태: 버튼 없음. 이전 -1초 자리 탭 → seek 없음, 컨트롤 표시. 패치 OFF에서 같은 자리 탭도 컨트롤 표시(동일).
- 잠금, 서랍, 세로 플레이어: 버튼 없음 (`08-locked.png`, `09-drawer.png`, `10-portrait.png`).
- OFF → 버튼 없음(`11-off.png`), ON → 복귀(`11-on.png`). 두 경우 모두 재시작 안내 없음.
- logcat: FATAL EXCEPTION, VerifyError, AbstractMethodError, E/ReactNativeJS, E/LaftelPatches 0건.

### 3.1 짧은 레이블·위치 표시 (seek-4, `work/test/seek-4/`)

| 항목 | 결과 |
|---|---|
| 설정 | "재생 위치 표시" 행, 값 "밀리초", 대화상자 밀리초 (기본)/프레임/끄기, 재시작 안내 없음 (`01-settings.png`, `05-dialog.png`) |
| 배치 | -1s `[4,976][84,1056]` … +1s `[242,976][328,1056]`, 표시 `[328,976][518,1056]`, "에피소드" `[877,968][1086,1064]`와 겹치지 않음 (`02-ms.png`) |
| 밀리초 일치 | +1s, -1s, +1f×3, -1f 각 로그 목표와 표시가 ms까지 일치 (예: `551694` → `09:11.694`) |
| 프레임 모드 | `09:34 · 05f`, +1f(574242→574283) 후 `06f`. `23f` → `00f`에서 초 `09:34` → `09:35` |
| 끄기 | 버튼 4개만, 표시 없음 (`06-off.png`) |
| 숨김·잠금·세로 | 버튼과 표시 없음 |
| 재생 중 갱신 | 일시정지 `09:11.734` → 재생 후 캡처 `09:13.865`로 갱신은 보이나, 연속 캡처 전에 컨트롤이 자동으로 숨어 갱신 빈도는 미검증 |
| logcat | FATAL, VerifyError, AbstractMethodError, 오류 등급 ReactNativeJS/LaftelPatches 0건 |

### 3.2 라이브 플레이어 (seek-5)
- 라이브 TV는 홈 탭 "지금 실시간 방송 중!"의 애니플러스·애니맥스 채널에서 볼 수 있다 (사용자 안내).
- seek-5는 앱 재실행 후 **프로필 선택 화면**(모든 프로필 잠금)이 떠서 진행하지 못했다. 프로필 선택(PIN)은 사용자가 직접 한다.
  시나리오는 강제 종료 없이 현재 화면에서 시작하도록 고쳤다.
- seek-5b (사용자가 프로필 전환 후, `work/test/seek-5b/`):
  - 라이브 플레이어도 `LaftelPlayerView`를 쓴다: `Player overlay installed`가 찍힌다.
  - 애니플러스 가로 전체 화면(`dumps/02.xml`, 2340×1080)에서 패치가 전체 화면 플레이어를 인식했지만
    `Player overlay: full screen player without the episode controller row`를 남기고 숨겼다. 하단 컨트롤은 "LIVE" 표시와
    전체 화면 토글뿐이다.
  - 애니플러스·애니맥스 세로(`01.xml`, `03.xml`)와 애니플러스 가로(`02.xml`)의 덤프에 이동 버튼과 위치 표시가 없다.
    `Seek button`·`Player overlay shown` 로그도 없다. 왼쪽 아래 탭 후 seek 로그 없음.
  - 애니맥스 가로는 재생 중 uiautomator idle 실패로 덤프하지 못했다 (같은 플레이어·같은 컨트롤 구성으로 판단, 미검증).
  - VOD 대조군도 같은 이유로 덤프하지 못했으나, 같은 빌드에서 seek-4가 VOD 표시를 확인했다.
  - crash, VerifyError, AbstractMethodError 0건.

미검증:
- 설정 기본값 ON (기존 데이터 유지).
- 숨김 상태에서 화면 가운데 탭 기준선 (Codex가 이미 컨트롤이 보이는 상태에서 실행).
- 애니맥스 라이브 가로 화면 덤프 (§3.2). 프리미어(함께 보기) 플레이어는 2026-12-15 현재 진행 중·예정된 프리미어가 없어 검증할 수 없다 (사용자 확인). 정적 분석상 별도 컨트롤러(`PremiereVideo`, `PremiereProgressB…`)라 "에피소드"+"다음 화" 줄이 없으므로 버튼이 나오지 않을 것으로 본다.
- 실기기(arm64), 다른 화면 비율·태블릿에서 버튼과 "에피소드" 사이 공간 (`position()`이 부족하면 숨김).

## 4. 범위 확인 (AGENTS.md §8.1)
- 앱 자신의 탐색 경로(`seekTo$…`)만 호출하며, 앱이 탐색 막대로 허용하는 VOD 에피소드 컨트롤러가 보일 때만 버튼을 표시한다.
- 재생 권한·이용권·DRM·보안 화면 관련 코드는 건드리지 않는다.
