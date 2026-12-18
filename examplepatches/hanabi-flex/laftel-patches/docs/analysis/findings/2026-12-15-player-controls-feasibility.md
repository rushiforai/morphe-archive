# 플레이어 컨트롤 확장 패치 가능성 검토 (3.124.0)

- 날짜: 2026-12-15
- 대상: 라프텔 3.124.0 (4194491). 3.123.0에서도 같은 구조가 있음을 문자열·패턴으로 확인했습니다.
- 상태: 항목 3·4·5(설정 토글)는 구현했고 기기 테스트를 통과했습니다 ([2026-12-15-playback-speed.md](2026-12-15-playback-speed.md)). 나머지는 분석만 했습니다. §8에 기기 뷰 트리로 다시 검토한 결과가 있습니다.
- 요청 항목:
  1. 화질 버튼
  2. 재생 속도 버튼 (길게 누르면 1배속)
  3. 재생 속도 목록 재정의
  4. 길게 눌러 배속의 값 재정의
  5. 길게 눌러 배속 끄기 토글
  6. 초/프레임 단위 탐색 버튼
  7. 자막 토글

## 1. 레이어 구조

- **컨트롤 오버레이는 전부 Hermes JS입니다.** RN `View`, `TouchableOpacity`, `Text`, `Icon`으로 그립니다.
- 네이티브 `Lnet/laftel/player/LaftelPlayerView;`가 맡는 것은 두 가지뿐입니다.
  - 영상 표면
  - JS가 보내는 명령과 prop: `seekTo(ms)`, `playbackConfig{quality, maxQuality, playbackRate, skipIntervalSeconds, nativeTextTrack*, …}`
- 컨트롤러 조립 (bundle.hasm 줄 번호):
  - 조립 함수(1339470)가 `ControllerTop`(1341603), `ControllerMid`, `ControllerBottom`(1342758)을 합칩니다.
  - **위쪽 바**: 오른쪽 `View[row]`는 길이 5 배열입니다(1341761). 순서는 `MomentButton`(세로 화면만) / `CastButton` / airplay / lock / `more_vertical`입니다.
  - **아래 줄** (전체 화면일 때만): `Options`의 렌더 함수(1748509)가 `View[bottomControl]`을 그립니다. 칸은 세 개입니다.
    1. `View[empty]`: 왼쪽 아래 빈 칸
    2. `View[midOptions]`: 에피소드 / 다음 화 / 모먼트
    3. 전체 화면 버튼
- ⋮ 버튼의 `onPressMore`(1748162)는 `hideController()` 뒤에 `usePlayerDrawer().open()`을 부릅니다. 세로 드로어 `VideoPlayerDrawer`(1332489)가 열립니다.
  - 드로어 항목: 화질 설정 / 자막(`hasSubtitle`일 때) / 재생 속도 / 앞뒤로 건너뛰기 / 오프닝·엔딩 자동스킵 / 에피소드 자동재생
  - 어느 하위 목록을 보일지는 `useDrawerOptionSetUp`(1334105)의 React 로컬 state가 정합니다. 밖에서 바꿀 수 없습니다.

### 1.1 결론: 새 버튼은 네이티브 오버레이로만 가능합니다

- Hermes 같은 길이 바이트 패치로는 새 클로저나 배열 원소를 넣을 수 없습니다(§5.7). 그래서 JS 오버레이에 버튼을 **추가**할 수 없습니다.
- 현실적인 방법은 **확장(Java)이 그리는 네이티브 오버레이**입니다.
  - Activity 위에 Android View를 얹고, JS 컨트롤러 위치에 맞춰 배치합니다.
  - 확인할 것 (모두 미검증):
    1. **표시 동기화**: RN 뷰 트리에서 기준 뷰를 찾습니다(예: 텍스트가 "에피소드"인 `ReactTextView`, `more_vertical` 버튼). 그 조상의 alpha·visibility·위치를 `OnPreDrawListener`로 따라갑니다. 이렇게 하면 컨트롤러 표시·숨김, 페이드, 잠금, 드로어 열림, PiP 상태를 함께 따를 수 있습니다.
    2. **터치**: 오버레이가 RN 루트보다 위에 있으므로, 버튼 영역의 터치는 오버레이가 먼저 받습니다. 영역 밖의 터치는 그대로 아래로 내려가야 합니다.
    3. **JS 기능 호출**: RN `ReactViewManager.setFocusable(true)`는 클릭 리스너를 겁니다(jadx `ReactViewManager.java:314-319`). 이 리스너가 `topClick`을 보내면 Pressability가 `onPress`를 부릅니다. 그래서 네이티브에서 앱 버튼 뷰에 `performClick()`을 하면 앱 자신의 흐름이 실행됩니다. `TouchableOpacity`가 Android에서 `focusable`을 켠다는 점은 RN 소스 기준의 추정입니다.
  - 실제 화면의 뷰 트리는 §8에서 확인했습니다.

## 2. 항목별 판단

| # | 항목 | 판단 | 방법 요약 |
|---|---|---|---|
| 1 | 화질 버튼 | 가능 (중간 위험) | 오버레이 버튼. 라벨은 네이티브가 실제 재생 중인 높이(`videoSize.height`)를 읽어 표시합니다. 누르면 ⋮ → "화질 설정"을 `performClick`으로 차례로 누릅니다. 드로어 메인 목록이 잠깐 보일 수 있습니다 |
| 2 | 재생 속도 버튼 + 길게 눌러 1배속 | 가능 (중간 위험) | 라벨은 네이티브 현재 `PlaybackParameters.speed`로 표시합니다. 누르면 ⋮ → "재생 속도". 길게 누르면 ⋮ → "재생 속도" → 1배속 항목을 누릅니다 |
| 3 | 재생 속도 목록 재정의 | 가능 (낮은 위험). 개수는 바이트 예산 안으로 제한 | Hermes 리터럴 버퍼를 런타임 번들에서 편집합니다 (§3) |
| 4 | 길게 눌러 배속 값 | 정수(2, 3)는 쉽습니다. 소수(2.5)는 우회 설계가 필요합니다 | §4 |
| 5 | 길게 눌러 배속 끄기 | 패치 설정 토글(재시작 후 적용)은 쉽습니다. 플레이어 안 즉시 토글은 가능하지만 표시가 어긋납니다 | §4 |
| 6 | 초/프레임 탐색 | 가능 (가장 쉬움) | 오버레이 버튼에서 `LaftelPlayerView.seekTo(ms)`를 직접 부릅니다 |
| 7 | 자막 토글 | 조건부 | 자막 유무를 네이티브에서 알기 어렵습니다 (§5) |

### 2.1 범위 (AGENTS.md §8.1)

- 재생 속도 변경과 길게 눌러 배속은 에피소드 정책 권한으로 막혀 있습니다(`controllable`). 권한이 없으면 JS가 1.0을 보내고, 업셀 모달이 뜹니다.
- 화질은 `maxQuality` 상한과 업셀 모달이 있습니다.
- **이 게이트들은 건드리지 않습니다.**
  - 모든 버튼은 앱 자신의 드로어 흐름을 누르는 방식으로 설계합니다. 권한이 없으면 앱이 원래대로 업셀을 띄웁니다.
  - 네이티브에서 속도·화질을 직접 정하지 않습니다.
  - 네이티브 재매핑(§4)은 JS가 실제로 보낸 1이 아닌 센티널 값에만 적용합니다.
- 게이트 위치는 이 문서에 적지 않습니다.

## 3. 재생 속도 목록 (항목 3)

- 위치: `useVideoPlayerDrawerProps` 모듈 팩토리(hasm 577983)의 `NewArrayWithBuffer r1, 7, 7, 10441`. 모듈 env 슬롯 4에 저장됩니다.
- 리터럴 버퍼: 파일 오프셋 `0x3476ad`, 52 B. 번들에서 유일합니다(직접 확인함). 3.123.0은 `0x3471b9`입니다.
  - 원본: `32 [0.5 0.75] 71 [1] 33 [1.25 1.5 1.75] 71 [2]` → `[0.5, 0.75, 1, 1.25, 1.5, 1.75, 2]`
  - 인코딩: 태그 1 B(상위 니블 = 타입, 하위 니블 = 개수). double 8 B, int32 4 B.
- 선택: `setRate({rate, profileId})`가 `rateAtom`과 `CompatStorage "profile_player_settings"`에 저장합니다.
  - JS에는 상한이 없습니다. `normalizeRate`는 1.2를 1.25로 바꾸는 것뿐입니다.
  - 네이티브는 `setPlaybackConfig`에서 0.25~4.0으로 자릅니다(`LaftelPlayerView.java:1586-1589`). 따라서 3배속은 그대로 적용됩니다.
- **최대 개수:** 52 B 안에 들어가야 합니다. 정수는 4 B, 소수는 8 B, 같은 타입이 이어지는 구간마다 태그 1 B가 듭니다. `NewArrayWithBuffer`의 크기·개수 피연산자도 같은 길이로 고칩니다.
  - 예: `[0.25, 0.5, 1, 1.5, 2, 3]`은 소수 3개(24) + 정수 3개(12) + 태그 4 = 40 B로 들어갑니다.
  - 예: `[0.5, 0.75, 1, 1.25, 1.5, 1.75, 2, 2.5, 3]`은 69 B라 들어가지 않습니다.
  - 실용적으로는 **소수가 섞이면 6~7개, 정수만이면 최대 12개**입니다. 설정 화면에서 바이트 예산을 검사합니다.
- 적용 방식: 패치 설정 값으로 런타임 번들(`RuntimeBundle`)이 앱 시작 시 버퍼를 다시 씁니다. 바꾸면 재시작해야 합니다.
- 미검증:
  - 드로어 라벨 형식("1.25x"인지 "보통"인지). 0.25나 3이 자연스럽게 표시되는지 기기에서 봐야 합니다.
  - 목록을 바꾼 뒤에도 저장된 예전 값(예: 1.75)이 그대로 적용되는지.

## 4. 길게 눌러 배속 (항목 4, 5)

- `useSpeedBoostGesture`(hasm 1340232): `Gesture.LongPress().enabled(!locked).minDuration(500)`
  - 시작 조건(`canBoost`)은 권한과 재생 중 여부입니다.
  - `startSpeedBoost`가 `setRate(<env 5>)`를 부르고, `endSpeedBoost`가 원래 값으로 되돌립니다.
- 상수는 모듈 팩토리 hasm 579784에 있습니다. 바이트 패턴 `8c 00 f4 01 00 00 39 03 04 00 8b 00 02 39 03 05 00`은 3.124.0에서 `0x5254fc` 한 곳에만 매치합니다(직접 확인함). 3.123.0은 `0x521b60`입니다.
  - `LoadConstInt 500`: 길게 누르는 시간
  - `LoadConstUInt8 2`: 배속 (`0x525508`)
- **정수 배속(1~3):** `02`를 바꾸기만 하면 됩니다.
- **소수 배속(2.5 등):** `LoadConstDouble`은 더 길어서 같은 길이로 넣을 수 없습니다. 대안은 센티널 방식입니다.
  - 배속 값을 센티널 정수(예: 200)로 바꿉니다.
  - `setPlaybackConfig` 훅에서 `getPlaybackRate()`가 센티널이면 설정값으로 바꿉니다.
  - 위험 (미검증): 길게 누르는 동안 센티널이 `profile_player_settings`에 잠깐 저장됩니다. 그 사이 앱이 죽으면 센티널이 남습니다. 네이티브가 계속 바꿔 주므로 재생 속도는 맞지만, 드로어에서 선택된 항목이 없어 보입니다.
- **표시 라벨 "2배"(s22931):** 숏츠 `SpeedBoostIndicator`와 문자열을 같이 씁니다. "3배"로 바꾸면 숏츠도 바뀝니다. "2.5배"는 길이가 달라 넣을 수 없습니다.
- **끄기:**
  - 패치 설정 토글: `LoadConstInt 500`을 아주 큰 값으로 바꾸면 사실상 꺼집니다. 런타임 번들 편집이므로 재시작 후 적용됩니다.
  - 플레이어 안 즉시 토글: 센티널 방식과 같이 쓰면, 꺼져 있을 때 센티널을 직전 배속으로 바꿔 무시할 수 있습니다. 하지만 "2배" 인디케이터와 햅틱은 그대로 나옵니다.

## 5. 탐색과 자막 (항목 6, 7)

- **탐색:**
  - JS `usePlayerActions().seek(sec)`는 `ref.seekTo(Math.round(sec*1000))`으로 이어집니다. 네이티브 `seekTo$laftel_team_laftel_player_release(D)V`의 인자는 ms입니다(java:1558).
  - 확장이 `LaftelPlayerView` 인스턴스를 잡아 두고 `seekTo(현재 위치 ± 1000 또는 ± 프레임 길이)`를 부르면 됩니다. JS는 `onSeekSettled`/progress 이벤트로 따라옵니다.
  - 프레임 길이는 Media3 `videoFormat.frameRate`를 쓰고, 없으면 24fps(41.7 ms)를 씁니다. HLS 렌디션이 frameRate를 알려 주는지는 미검증입니다.
  - 기존 더블탭 건너뛰기(`SKIP_INTERVAL_OPTIONS = [3, 5, 10, 15]`)는 그대로 둡니다.
- **자막:**
  - 드로어의 "자막" 항목은 `hasSubtitle`일 때만 나옵니다. 목록에 `SUBTITLE_OFF = 'off'`가 있습니다.
  - 렌더링 경로는 두 가지입니다.
    - JS WebVTT 렌더러(`SubtitleRendererContainer`, `subtitle.laftel.net`)
    - 네이티브 내장 트랙(`nativeTextTrackLanguage`)
  - JS 렌더러를 쓰는 에피소드에서는 네이티브가 자막 유무를 알 수 없습니다. 그러면 오버레이 버튼을 언제 보일지 정할 수 없습니다.
  - 후보: 드로어를 한 번 열어 "자막" 행이 있는지 보는 방법(깜빡임), 또는 다른 신호(미조사).
  - 토글 동작은 ⋮ → 자막 → "끄기" / 직전 트랙을 누르는 방식입니다.

## 6. 핑거프린트 후보 (dex)

| 용도 | 디스크립터 | 비고 |
|---|---|---|
| 인스턴스 확보·속도 재매핑 | `Lnet/laftel/player/LaftelPlayerView;->setPlaybackConfig$laftel_team_laftel_player_release(Lnet/laftel/player/PlaybackConfig;)V` + methodCall `PlaybackConfig.getPlaybackRate()D` | `getPlaybackRate`를 부르는 곳은 이 메서드 하나뿐입니다 (dexsearch callers) |
| 탐색 | `LaftelPlayerView.seekTo$laftel_team_laftel_player_release(D)V` | 확장에서 직접 호출 |
| 화질 목록·영상 크기 | `LaftelPlayerView.emitItemLoaded()V` | 관찰만 |
| 제외 | `applyTrackSelection(PlaybackConfig)` | 화질 상한 경계이므로 훅하지 않습니다 |

## 7. 다음 단계 (구현 전 확인)

1. 에뮬레이터에서 플레이어를 연 상태로 RN 뷰 트리를 덤프합니다. 기준 뷰(⋮, 에피소드, 전체 화면 버튼)를 찾을 수 있는지, `performClick`이 `onPress`로 이어지는지 확인합니다.
2. 오버레이 프로토타입: 항목 6을 먼저 만들어 표시 동기화와 터치를 검증합니다. 그다음 항목 1, 2를 만듭니다.
3. 항목 3, 4, 5(속도 값)는 오버레이와 별개로 런타임 번들 편집만으로 먼저 만들 수 있습니다.

## 8. 재검토 (기기 뷰 트리, 2026-12-15)

- 근거: Codex(`gpt-6.1-terra`)가 에뮬레이터에서 상태 11개의 `uiautomator dump`, `dumpsys activity top`, 스크린샷을 모았습니다(`work/test/viewtree-1/`, 로컬 전용). 스크린샷 S1·S3·S11은 직접 열어 봤습니다.
- 작품 A = 자막 있는 에피소드('야생의 라스트 보스가 나타났다! 2기' 13화), 작품 B = 자막 없는 에피소드('유루유리' 1화).

### 8.1 뷰 트리에서 확인한 것

- **컨트롤러는 숨으면 트리에서 빠집니다.** 전체 화면에서 컨트롤러가 보일 때(S1)는 "에피소드"/"다음 화"/"모먼트" 노드가 있고, 숨었을 때(S2)는 노드가 하나도 없습니다. 오버레이는 "컨트롤러 노드가 붙어 있는가"를 보면 표시를 맞출 수 있습니다.
  - 잠금 상태(S7)에는 제목과 잠금 버튼만 남고 "에피소드"가 없습니다. 같은 기준으로 잠금일 때 숨길 수 있습니다.
  - 세로 화면(S8)에도 "에피소드" 텍스트가 있지만 이것은 작품 정보의 섹션 제목입니다. 그래서 기준에 **가로 전체 화면**(플레이어 뷰가 창 전체를 덮음)을 함께 씁니다.
- **앱 버튼은 클릭 가능한 RN 뷰입니다.** S1의 `clickable="true"` 노드:
  - 위쪽: 닫기 `[32,40][80,88]`, 전송 `[2052,40][2100,88]`(content-desc 있음), 잠금 `[2156,40][2204,88]`, ⋮ `[2260,40][2308,88]`
  - 아래쪽: `Button` "에피소드" `[877,968][1086,1064]`, "다음 화", "모먼트" `[1302,992][1439,1040]`, 전체 화면 `[2244,968][2340,1064]`
  - 가운데: 재생/일시정지 `[1074,444][1266,636]`
  - ⋮와 전체 화면 버튼은 content-desc·resource-id가 비어 있습니다. 이름이 아니라 **위치**(위쪽 줄 맨 오른쪽, 아래쪽 줄 맨 오른쪽)로 찾아야 합니다.
- **드로어 항목은 닫혀 있을 때 접근성 트리에 없습니다** (uiautomator 덤프 기준. 뷰 트리에는 닫힌 서랍의 메인 목록이 화면 밖에 마운트돼 있습니다: [2026-12-15-subtitle-toggle.md](2026-12-15-subtitle-toggle.md) §3) (S1·S2·S9에 "화질 설정"/"재생 속도"/"자막" 노드 없음). 열린 드로어(S3·S10)의 항목은 content-desc가 `"화질 설정, 자동"`, `"재생 속도, x 1.0"`처럼 붙어 있어 텍스트로 찾기 쉽습니다. 하위 목록 항목도 content-desc가 있습니다(S6 `"끄기"`, `"한국어"`).
- **"자막" 행은 자막 있는 에피소드에만 있습니다.** 작품 A 드로어(S3)에는 "자막 / 한국어"가 있고, 작품 B(S10)에는 없습니다.
- 자막 글자는 화면에 보이지만 접근성 트리에는 노드가 없습니다(S2). 자막 뷰로 자막 유무를 알 수는 없습니다.
- 빈 자리 (가로 2340×1080 기준):
  - 빨강(아래 오른쪽): "모먼트" 오른쪽 끝 1439부터 전체 화면 버튼 2244까지 비어 있습니다.
  - 초록(아래 왼쪽): 0부터 "에피소드" 877까지 비어 있습니다(`View[empty]`).
  - 파랑(위 오른쪽): 제목이 약 510에서 끝나고 전송 버튼이 2052에서 시작합니다.
- 네이티브 경로 (S1 `dumpsys activity top`): `DecorView > … > android:id/content > B7.Y > Pd.m(RNGH 루트) > … > net.laftel.player.LaftelPlayerView > androidx.media3.ui.PlayerView > SurfaceView`. 컨트롤러는 같은 RN 트리 안의 `X7.h`(ReactViewGroup) 묶음입니다.
- 일시정지 중에 길게 누르면(S11) 배속 표시가 나오지 않습니다. `canBoost`가 재생 중일 때만 참이라는 분석과 맞습니다.

### 8.2 항목별 재판단

| # | 항목 | 판단 | 바뀐 점 |
|---|---|---|---|
| 1 | 화질 버튼 | **가능** | 라벨: 네이티브가 `PlaybackConfig.quality`(자동이면 실제 재생 높이)를 압니다. 동작: ⋮ 클릭 → content-desc가 "화질 설정"으로 시작하는 행 클릭. 드로어 메인 목록이 한두 프레임 보일 수 있습니다 |
| 2 | 속도 버튼 + 길게 눌러 1배속 | **가능** | 라벨: `PlaybackConfig.playbackRate`. 누르면 ⋮ → "재생 속도". 길게 누르면 ⋮ → "재생 속도" → content-desc "x 1.0" 클릭 → 드로어 닫기(X). 권한 없는 작품에서는 앱이 원래대로 업셀을 띄웁니다 |
| 5 | 길게 눌러 배속 즉시 토글 | **가능 (깔끔해짐)** | §8.3. 꺼져 있으면 제스처 자체가 시작되지 않아 인디케이터·햅틱도 나오지 않습니다 |
| 6 | 초/프레임 탐색 | **가능** | 표시 기준은 §8.1. `seekTo`는 앱이 이미 허용한 스트림 안에서만 움직입니다. `maxPositionSeconds`는 시청 기록 보고용(`toWatchPayload`, `reportEnd`)이고 탐색 상한이 아닙니다. 그래도 [0, 길이]로 자르고, 컨트롤러가 보일 때만 버튼을 보입니다 |
| 7 | 자막 토글 | **조건부 → 방법 선택 필요** | §8.4 |

### 8.3 길게 눌러 배속 즉시 토글 (항목 5)

- 이 제스처는 RNGH `Gesture.LongPress().minDuration(500)`입니다. 설정은 네이티브 팩토리로 넘어가 핸들러 필드에 들어갑니다.
  - dex: `"LongPressGestureHandler"` 이름을 돌려주는 팩토리의 설정 메서드가 `config.getInt("minDurationMs")`를 핸들러 필드에 넣습니다 (jadx `Od/a.java:167-169`, 난독화 이름이라 핑거프린트에는 문자열 `"minDurationMs"`, `"maxDist"`, `"numberOfPointers"`와 RN `ReadableMap` 타입을 씁니다).
- 설계:
  1. 런타임 번들 편집으로 이 제스처의 500을 표식 값(예: 499)으로 바꿉니다. 이미 쓰는 17바이트 창(`0x5254fc`)의 같은 자리입니다. 번들의 `minDuration` 사용처는 9곳이고, 표식 값은 다른 곳과 겹치지 않는 값을 고릅니다 (미검증: 다른 LongPress의 값 확인 필요).
  2. dex 패치: 설정 메서드에서 필드에 값을 넣은 직후, 그 값이 표식이면 핸들러를 확장에 등록하고 현재 토글 상태에 맞는 값(켜짐 = 500, 꺼짐 = 아주 큰 값)으로 바꿉니다. JS가 설정을 다시 보내도(update) 같은 경로를 지나므로 상태가 유지됩니다.
  3. 오버레이 스위치를 누르면 등록된 핸들러의 값을 바로 바꿉니다. 필드 쓰기는 `addPatchInterface`/`addMethod`로 공개 메서드를 붙여서 합니다(리플렉션 대신, §5.3).
- 다음 누름부터 적용됩니다. 누르고 있는 중에 끄면 그 누름은 그대로 끝납니다.
- 패치 설정의 "끄기"(재시작 후 적용)와 같이 쓸 수 있습니다. 오버레이 스위치의 상태는 앱 설정(SharedPreferences)에 저장합니다.

### 8.4 자막 토글 (항목 7)의 표시 조건

- 자막 목록은 에피소드 영상 API(`/api/episodes/v4/<id>/video/?device=`) 응답의 `subtitles`에서 옵니다 (hasm 2107446 `GetById … "subtitles"`). 네이티브 `PlaybackSource`/`PlaybackConfig`에는 자막 목록이 없습니다.
- 방법 후보:
  - **A. 응답 관찰:** OkHttp에 읽기 전용 인터셉터를 붙여 이 응답에서 `subtitles` 배열이 비었는지만 봅니다. 정확하지만, 이 응답에는 재생·DRM 관련 값도 들어 있습니다. 본문은 수정하지 않고, `subtitles` 길이 외의 값은 읽거나 저장·로그하지 않는 조건으로만 씁니다.
  - **B. 드로어 확인:** 에피소드마다 처음 버튼을 누를 때 ⋮를 열어 "자막" 행이 있는지 봅니다. 없으면 드로어를 닫고 "자막이 없는 에피소드입니다"를 알린 뒤, 그 에피소드에서는 버튼을 숨깁니다. API를 건드리지 않지만, 처음 한 번은 버튼이 보입니다.
- 토글 동작은 두 방법이 같습니다: ⋮ → "자막" → "끄기" 또는 직전 언어("한국어"). 직전 언어는 확장이 기억합니다.
- **결정 (2026-12-15, 사용자): A. 응답 관찰.**
  - 이후 닫힌 서랍에도 "자막" 행이 마운트돼 있음을 확인하고 **C(서랍 행 읽기)로 변경** (2026-12-16, 사용자). [2026-12-15-subtitle-toggle.md](2026-12-15-subtitle-toggle.md)

#### A 방식의 훅 지점

- RN 네트워킹과 Expo fetch 모두 `OkHttpClientProvider`에서 클라이언트를 만듭니다.
  - RN: `NetworkingModule`의 생성자가 `OkHttpClientProvider.createClient(context)`를 부릅니다 (jadx `NetworkingModule.java:876`).
  - Expo: `ExpoFetchModule`의 client가 `OkHttpClientProvider.createClient(reactContext).newBuilder()…`입니다 (jadx `ExpoFetchModule.java:191`). JS 번들에 `ExpoFetchModule`이 있어 API 호출이 이 경로일 수 있습니다.
  - 둘 다 `createClientBuilder(Context, int)` → `createClientBuilder()`를 지납니다. 앱은 `setOkHttpClientFactory`/`setCustomClientBuilder`를 부르지 않습니다 (jadx 전체 검색, RN 내부 호출만 있음).
- 핑거프린트 후보: `Lcom/facebook/react/modules/network/OkHttpClientProvider;->createClientBuilder()Lokhttp3/OkHttpClient$Builder;` (비난독화 RN 공개 API). 반환 직전에 확장의 `addInterceptor(builder)`를 부릅니다.
- 확장에서 쓰는 OkHttp API는 R8 뒤에도 이름이 남아 있습니다 (dexsearch `methods`): `Interceptor.intercept(Interceptor$Chain)`, `Chain.proceed/request`, `Request.url/method`, `HttpUrl.encodedPath`, `Response.code/peekBody(J)`, `ResponseBody.string`, `OkHttpClient$Builder.addInterceptor`. 확장 모듈은 OkHttp를 `compileOnly`로만 참조합니다.
- 인터셉터 규칙:
  - 경로가 `/api/episodes/v4/<숫자>/video/`인 응답만 봅니다. 다른 요청은 그대로 `proceed` 결과를 돌려줍니다.
  - 요청과 응답은 바꾸지 않습니다. 본문은 `peekBody(상한)`로 사본만 읽습니다.
  - JSON에서 `subtitles` 배열의 길이만 꺼내 에피소드 id와 함께 메모리에 둡니다. 다른 필드는 읽거나 저장하거나 로그에 남기지 않습니다. 로그에는 "에피소드 id, 자막 개수"만 씁니다.
  - 파싱 실패나 예외는 삼키지 않고 `Utils.logException`으로 남기되, 응답은 항상 원래대로 돌려줍니다.
- 플레이어 쪽 연결: `PlaybackSource.itemId`/`PlaylistItem`의 에피소드 id와 맞춰 보고, 자막이 있을 때만 파랑 자리에 버튼을 보입니다.
- 미검증:
  - `subtitles`가 응답 JSON의 어느 깊이에 있는지 (JS는 응답을 가공한 객체에서 `.subtitles`를 읽습니다, hasm 2107446). 첫 기기 테스트에서 "찾음/못 찾음, 길이"만 로그로 확인합니다.
  - 이 요청이 RN 네트워킹과 Expo fetch 중 어느 쪽으로 가는지. 위 훅은 두 경로를 모두 덮습니다.
  - 오프라인(다운로드) 재생에서는 이 응답이 없습니다. 그때는 버튼을 숨깁니다.

### 8.5 공통 설계 (오버레이)

- 위치: Activity의 `android:id/content` 위에 `FrameLayout` 하나를 얹습니다. RN 트리 안이 아니라 그 위에 있어서 버튼 영역의 터치는 오버레이가 먼저 받습니다. 버튼 밖의 터치는 받지 않습니다.
- 표시 동기화: `ViewTreeObserver.OnGlobalLayoutListener`/`OnPreDrawListener`에서 RN 트리를 훑어 컨트롤러 노드("에피소드" 버튼)와 가로 전체 화면 여부를 봅니다. 컨트롤러 페이드 애니메이션은 기준 뷰 조상의 alpha를 따라갑니다.
- 플레이어 인스턴스: `LaftelPlayerView.setPlaybackConfig`에 훅을 넣어 인스턴스와 현재 config를 확장에 넘깁니다. (지금 Long press speed가 훅한 곳은 `PlaybackConfig.getPlaybackRate`입니다.)
- 위험 (미검증):
  - `performClick`이 RN 버튼의 `onPress`로 이어지는지. 이어지지 않으면 `MotionEvent`(DOWN/UP)를 그 뷰 위치에 보내는 방법으로 바꿉니다.
  - 드로어 애니메이션 중에 항목이 아직 트리에 없을 수 있습니다. 항목이 나타날 때까지 짧게 재시도합니다(최대 약 1초).
  - 오버레이와 RN 터치가 겹칠 때 RNGH 루트(`Pd.m`)가 같은 터치를 한 번 더 처리하지 않는지.

### 8.6 구현 순서 제안

1. 오버레이 뼈대 + 항목 6(탐색): `performClick`이 필요 없어 표시 동기화와 터치만 검증합니다.
2. 항목 5 즉시 토글: 오버레이 스위치 + RNGH 훅.
3. 항목 2(속도 버튼): 드로어 클릭 연쇄를 처음 검증합니다.
4. 항목 1(화질 버튼): 같은 연쇄를 재사용합니다.
5. 항목 7(자막): §8.4의 방법을 정한 뒤 만듭니다.
