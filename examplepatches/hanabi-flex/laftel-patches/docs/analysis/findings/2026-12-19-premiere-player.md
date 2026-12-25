# 2026-12-19 같이보기(프리미어) 플레이어 기기 확인 — 미리보기 영상

같이보기 일정이 처음 생겨, 지금까지 검증하지 못한 프리미어 플레이어에서 플레이어 패치의 동작을 확인했습니다.
이전 기록에서는 정적 분석만으로 "버튼이 나오지 않을 것"이라고 보았습니다
([seek-buttons §3.2](2026-12-15-seek-buttons.md), [playback-bookmarks](2026-12-16-playback-bookmarks.md)의 itemId 미검증 항목).

## 1. 조건

- **빌드:** 2026-12-18 00:15에 설치한 전체 패치 빌드(v1.2.0과 같은 플레이어 코드)를 다시 설치하지 않고 그대로 썼습니다.
- **기기:**

  | 기기 | serial | 화면 | 밀도 |
  |---|---|---|---|
  | 태블릿 | emulator-5554 | 2560x1600 | 272 |
  | 폰 | emulator-5556 | 1080x2340 | 372 |

- **테스터:** Sonnet 서브에이전트. 시나리오는 `work/test/premiere-1.md`, 결과는 `work/test/premiere-1-{tab,ph}/`입니다 (로컬 전용).
- **대상:** 홈 > 같이보기의 "[같이 보기] 스즈미야 하루히의 소실" (2026-12-24 20:00 공개, "라이브 대기 중"). 카드를 열면 미리보기 영상이 자동 재생됩니다.
- **패치 설정:**
  - 켜짐: 초·프레임 이동 버튼, 세로 이동 버튼, 길게 눌러 배속 스위치, 화질·재생 속도·자막 버튼, 세로 북마크 목록
  - 꺼짐: 떠 있는 북마크 버튼
  - 길게 눌러 빨리 재생: 2배

## 2. 결과

- **컨트롤러:** 프리미어 전용입니다. X, ⋮, "공개까지 hh:mm:ss", 전체 화면 버튼만 있습니다.
  - 재생·일시정지, 시크바, 시간 표시, "에피소드"/"다음 화" 줄이 모두 없습니다.
  - 페이지에는 "시청 예약하면 라이브가 시작할 때 알려드릴게요!" 배너와 비활성 채팅 입력창("채팅은 라이브 시작 1시간 전부터 남길 수 있어요.")이 있습니다.
- **⋮ 메뉴:** "화질 설정 (자동)"만 있습니다(태블릿에는 "취소"도 있음). 재생 속도와 자막 항목은 없습니다.
- **패치 뷰:** 폰 세로 페이지, 폰 가로 전체 화면, 태블릿 가로 페이지 어디에도 나타나지 않았습니다.
  - 확인한 뷰: 이동 버튼, 길게 눌러 배속 스위치, 화질·속도 버튼, 자막 스위치, 세로 이동·북마크 줄
  - 스크린샷: `premiere-1-ph/shots/03-page.png`, `04-full.png`, `premiere-1-tab/shots/03b-ctrl.png`
  - 이 화면은 보안 화면이 아니라 영상이 그대로 찍힙니다.
- **길게 누르기(3초):** 배속 표시도, 관련 로그도 없었습니다. 앱이 이 플레이어에서 배속을 허용하지 않는 것으로 보입니다 (미검증, 화면 관찰만).
- **로그 (폰, `LaftelPatches`):**
  ```
  I Player overlay installed
  I Bookmark button installed
  D Bottom buttons: watching a window
  D Player overlay: no episode list on the portrait page
  D Bookmarks: episode 67 (content asset_118089)
  D Player overlay: full screen player without the episode controller row
  D Bottom buttons: no controller row
  ```
  - 이 플레이어도 `LaftelPlayerView`를 씁니다.
  - itemId는 숫자 `67`, contentId는 `asset_118089`입니다. 그래서 `Bookmarks.isEpisodeId`가 이 플레이어를 **에피소드로 인식합니다**. 라이브와 달리 "not an episode" 줄이 없습니다.
- **오류:** 두 기기 모두 FATAL, VerifyError, ANR, `ReactNativeJS:E`가 없었습니다.
- **테스트 제약:** 미리보기는 일시정지가 안 되고(`KEYCODE_MEDIA_PAUSE` 무시) 카운트다운이 계속 바뀌어서, uiautomator dump가 모두 `could not get idle state`로 실패했습니다. 판단은 스크린샷과 로그로만 했습니다.

## 3. 떠 있는 북마크 버튼 (premiere-2, 설정을 잠시 켰다가 원복)

사용자 허락을 받아 "북마크 버튼"을 켜고 같은 미리보기에서 확인했습니다. 끝난 뒤 두 기기 모두 다시 껐고, "저장된 북마크"는 전후 모두 "없음"입니다.

- **폰: 나타납니다.**
  - 세로 페이지와 가로 전체 화면 모두 영상 오른쪽에 버튼이 보입니다 (`premiere-2-ph/shots/02-page.png`, `03-full.png`).
  - 누르면 토스트 "북마크 추가: 00:39"가 뜨고 `Bookmarks: added 39 s to 67`이 찍힙니다 (`04-tap.png`).
  - 길게 누르면 `Bookmarks: removed last 39 s from 67`이 찍힙니다.
  - 즉 같이보기 미리보기 위치가 에피소드 67의 북마크로 저장됩니다.
- **태블릿: 나타나지 않습니다** (`premiere-2-tab/shots/02-page.png`, `03-ctrl.png`, `Bookmark button shown` 없음).
  - 태블릿 같이보기 페이지는 가로 창이지만 전체 화면이 아닙니다. 영상 아래에 채팅 입력창이 있고 "에피소드" 창도 없습니다.
  - 그래서 `BookmarkFloat.playerIn`(`findFullScreenPlayer` → `findPortraitPlayer`)이 플레이어를 찾지 못한 것으로 봅니다 (코드 추정).
- **판단:** 같이보기는 앱이 이동을 제공하지 않는 플레이어입니다. 북마크 목록에서 그 위치로 이동할 수도 없으므로, 이 플레이어에서는 버튼을 숨기고 북마크를 저장하지 않는 편이 맞습니다.
  - 폰과 태블릿의 동작이 다른 것도 의도한 결과가 아닙니다.

## 4. 프리미어 판별 기준 (정적 분석, 3.124.0)

분석 워크플로(읽기 3개 + 반박 검증 1개)로 확인했습니다.

- **네이티브에는 "이동 불가" 플래그가 없습니다.**
  - JS가 `LaftelPlayerView`(Expo view "LaftelPlayer")에 넘기는 prop은 `playbackConfig`, `source`, `playlist`, `current`, `transportAvailability`, `resizeMode`뿐입니다.
  - `seekTo`는 조건 없이 동작합니다 (`LaftelPlayerView.java:1558-1572`).
  - 프리미어가 이동을 막는 것은 JS 컨트롤러 UI에서만입니다.
- **`PlaybackSource`로는 구분할 수 없습니다.**
  - itemId `"67"`은 프리미어 id입니다. JS 프리미어 playlist가 `id: String(InfoBunja.id)`를 씁니다 (hasm 1714366-1714393).
  - contentId는 VOD와 같은 `asset_` 형식입니다.
- **판별 기준: `PlaybackConfig.osMediaControls == false`.**
  - `osMediaControls`(와 `secureSurface`)를 넣는 객체 리터럴은 번들 전체에 두 개뿐이고, 둘 다 false입니다.
    - 프리미어: `PremiereVideo`(hasm 1269392)의 sessionConfig memo, shape 9807 (hasm 1714357-1714364). 값은 `{pipEnabled:false, osMediaControls:false, secureSurface:false, externalPlaybackEnabled:true}`.
    - 라이브: `LiveVideoLayout`, shape 5807 (hasm 1229757).
  - VOD의 sessionConfig(hasm 1744672-1744710)는 이 키를 넣지 않습니다. 래퍼의 `withoutNullish`(hasm 1189301)가 undefined를 빼므로 Kotlin 기본값 true가 적용됩니다 (`PlaybackConfig.java:250`). 다운로드 재생도 같은 sessionConfig를 씁니다.
  - 프리미어 memo는 adapter·quality에만 의존합니다. 그래서 미리보기와 본 상영의 값이 같을 것으로 봅니다 (기기 미검증).
- **쓰지 않은 기준:**
  - `secureSurface`: 화면 캡처 방지 영역이라 §8.1 범위입니다.
  - `pipEnabled`: VOD도 `pipAllowed`에 따라 false일 수 있습니다.
  - `exitBeacon` 유무: 서버 응답에 따라 달라집니다.
  - `transportAvailability`, OP/ED 구간, playlist 제목: 구분이 안 됩니다.
- **버전 올릴 때:** 값이 JS 리터럴에서 오므로 shape를 다시 확인합니다. 3.123.0에서는 9712(프리미어)와 5770(라이브)입니다.

## 5. 수정 (Playback bookmarks)

- **패치:**
  - `PlaybackConfigGetOsMediaControlsFingerprint`(`PlaybackConfig.getOsMediaControls()Z`)를 추가했습니다.
  - `PlayerOverlayPatch`가 `PlayerAccess.patch_hasOsMediaControls()`를 붙입니다. 구현은 `this.playbackConfig.getOsMediaControls()`입니다.
- **확장:** `Bookmarks.episodeOf`와 `lastPlayedEpisode`가 OS 미디어 컨트롤이 꺼진 플레이어(프리미어, 라이브)에 null을 돌려줍니다.
  - 그 결과 떠 있는 버튼, 세로·가로 북마크 줄, 모먼트 만들기 화면의 북마크 표시가 모두 나오지 않고, 북마크도 저장되지 않습니다.
  - 값은 매번 다시 읽습니다.
    - JS가 `playbackConfig`와 `source` prop을 어떤 순서로 적용하는지는 확인하지 못했습니다 (미검증).
    - 소스가 들어올 때 설정이 이미 반영돼 있으면 `Bookmarks: premiere or live player (no OS media controls), no bookmarks: <id>`를 남기고, 그 플레이어를 "마지막 재생 에피소드"(모먼트 만들기 화면용)로 삼지 않습니다.
- **남는 옛 데이터:** v1.2.0 이하에서 프리미어 위에서 저장한 북마크는 프리미어 id(예: `67`)로 남습니다. 에피소드 id와 형식이 같아 구분해서 지울 수 없습니다. 같은 id의 VOD 에피소드가 있으면 그 에피소드에 보입니다 (테스트에서 저장한 것은 지웠습니다).

## 6. 기기 검증 (premiere-3, 수정 빌드)

- **빌드:** 13개 패치를 모두 적용한 빌드를 13:45에 두 에뮬레이터에 덮어 설치했습니다(`install -r`, 데이터 유지). `--validate` 통과, `check_apk` 0 FAIL.
- **에뮬레이터 serial:** 재시작하면서 serial이 바뀌었습니다. 이번에는 emulator-5554가 폰(1080x2340), emulator-5556이 태블릿(2560x1600)입니다.
  - 결과 폴더도 이름과 반대입니다: `premiere-3-tab/`이 폰, `premiere-3-ph/`가 태블릿입니다.
  - 다음 테스트부터는 serial을 `wm size`로 먼저 확인합니다.
- **설정:** 테스트 중에만 "북마크 버튼"을 켜고 끝나면 껐습니다. "저장된 북마크"는 전후 모두 "없음"입니다.

| 경우 | 폰 | 태블릿 | 로그 |
|---|---|---|---|
| 같이보기 미리보기 (세로·가로 전체 화면 / 가로 페이지) | 버튼 없음 | 버튼 없음 | `Bookmarks: premiere or live player (no OS media controls), no bookmarks: 67 (content asset_118089)`, `added` 없음 |
| 스트리밍 VOD (야생의 라스트 보스 2기 14화) | 버튼 있음, 추가·삭제 됨 | 같음 | `episode 99565`, `added 606 s` / `removed last 606 s` (폰), `added 583 s` / `removed last 583 s` (태블릿) |
| 다운로드한 VOD | 버튼 있음 (13화, `episode 99564 (content null)`) | 버튼 있음 (유루유리 1화, `episode 100500`) | — |
| 라이브 애니플러스 | 버튼 없음 | 버튼 없음 | `not an episode, no bookmarks: aniplus` |

- **스크린샷:** `premiere-3-tab/shots/02b-full-ctrl.png`(폰 가로 전체 화면, 버튼 없음), `03-vod.png`(폰 VOD, 버튼과 북마크 줄 있음), `premiere-3-ph/shots/02b-ctrl.png`(태블릿 같이보기), `04-offline.png`(태블릿 다운로드 영상, 보안 화면이라 검지만 버튼은 보임).
- **설정값 적용 순서:** 두 기기 모두 소스가 들어오는 시점에 이미 설정값이 반영돼 있었습니다. 그래서 "premiere or live player" 줄이 찍혔습니다.
- **오류:** FATAL, VerifyError, AbstractMethodError, IncompatibleClassChangeError, ANR, `ReactNativeJS:E` 모두 없었습니다.

## 7. 실제 상영 확인 (premiere-live, 2026-12-24, 3.126.0)

12-24 20:00 본 상영 중(20:03~20:08)에 두 에뮬레이터에서 확인했습니다. 남아 있던 확인 항목이 끝났습니다.

- **빌드:** 이미 설치된 v1.4.0 패치의 3.126.0 에뮬레이터 사본을 그대로 썼습니다.
- **기기:** emulator-5554가 폰(1080x2340), emulator-5556이 태블릿(2560x1600)입니다 (`wm size`로 확인).
- **테스터:** Sonnet 서브에이전트 2개를 동시에 돌렸습니다.
  - 시나리오: `work/test/premiere-live.md`
  - 결과: `work/test/premiere-live-{ph,tab}/` (로컬 전용, 스크린샷에 다른 시청자의 채팅 닉네임이 있어 커밋·업로드하지 않습니다)
  - 주요 스크린샷은 직접 열어 확인했습니다.
- **설정:** 사용자 허락을 받아 테스트 중에만 "북마크 버튼"을 켰고, 끝난 뒤 원래대로 껐습니다. "저장된 북마크"는 전후가 같습니다 (폰 "에피소드 1개 · 북마크 2개", 태블릿 "없음").
- **본 상영 화면:** 미리보기와 다릅니다.
  - 컨트롤러: X, ⋮, 가운데 일시정지, LIVE 표시, 전체 화면 버튼, 얇은 진행 막대
  - 페이지: "389명 시청 중 · 20:00 - 23:00", 작품 바로가기, 채팅 목록과 채팅 입력창
  - ⋮ 메뉴: "화질 설정 (자동)"과 "취소"만 있습니다.
  - 시크바 탐색, 시간 표시, 에피소드 줄은 여전히 없습니다.

| 확인 | 폰 | 태블릿 |
|---|---|---|
| 페이지·컨트롤러·⋮ 메뉴의 패치 뷰 | 없음 (`02-page`, `02b-ctrl`, `02c-menu`) | 없음 (같은 이름) |
| 전체 화면의 패치 뷰 | 없음 (`04-full`, `04b-full-ctrl`) | 없음 (같은 이름) |
| 3초 길게 누르기 | 배속 표시 없음 (`03-hold`) | 같음 |
| VOD 대조 (야생의 라스트 보스 2기 13화) | 떠 있는 버튼, -1s/-1f/+1f/+1s 줄, 북마크 줄 표시 (`06-vod`) | 떠 있는 버튼과 이동 버튼 줄 표시 |

확인한 패치 뷰는 이동 버튼, 길게 눌러 배속 스위치, 화질·속도 버튼, 자막 스위치, 북마크 줄, 떠 있는 북마크 버튼, 오프닝·엔딩 건너뛰기 버튼입니다.

- **로그 (두 기기 같음, `LaftelPatches`):**
  ```
  D Bookmarks: premiere or live player (no OS media controls), no bookmarks: 67 (content asset_120144)
  D Player overlay: full screen player without the episode controller row
  D Bottom buttons: no controller row
  ```
  - itemId는 미리보기와 같은 `67`이고, contentId는 미리보기(`asset_118089`)와 다른 `asset_120144`입니다.
  - 본 상영도 `osMediaControls == false`로 판별됩니다. §4의 "미리보기와 본 상영의 값이 같을 것"이라는 추정이 3.126.0에서 맞았습니다.
  - `added` 줄은 없고, Seek/Skip/Speed/Quality/Subtitle 줄도 없습니다.
  - VOD에서는 `Bookmarks: episode 99564 (content null)`, `Bookmark button shown`이 찍혔습니다.
- **오류:** 두 기기 모두 FATAL, VerifyError, AbstractMethodError, IncompatibleClassChangeError, ANR, `ReactNativeJS:E`가 없었습니다.
- **관찰 (판단 보류):**
  - 전체 화면에서 시스템 뒤로 가기를 한 번 누르면 세로 페이지가 아니라 홈으로 나갔습니다 (두 기기).
  - 태블릿에서는 ⋮ 메뉴가 열린 채로 뒤로 가기를 눌러도 홈으로 나갔습니다.
  - 패치는 이 플레이어에서 뷰를 붙이지 않고 뒤로 가기도 가로채지 않습니다. 그래서 앱 자체 동작으로 봅니다 (원본 앱과 비교하지 않음, 미검증).
- **3.124.0:** 이번 확인에 포함하지 않았습니다. 판별 코드는 두 버전에서 같고, 3.124.0의 미리보기는 §6에서 확인했습니다.
