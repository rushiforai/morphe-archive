# 2026-12-17 모먼트 끝 이동 후 미리보기 — 라프텔 3.124.0

요청 (사용자, 2026-12-17):
- 모먼트 만들기 화면에서 끝 1초 이동 버튼을 누르면 재생 위치를 끝 지점 약 5초 전으로 옮긴다.
- 이 동작을 켜고 끄는 토글을 모먼트 만들기 화면에 둔다.

결과: `Moment trim buttons` 패치에 넣었다. 에디터 패널 세 번째 줄의 스위치 `끝 이동 후 5초 전부터 재생: 켬/끔`(`moment.end_preview`, 기본 켬, 저장됨)으로 켜고 끈다.
앞선 분석: [2026-12-16-moment-trim-and-portrait-seek.md](2026-12-16-moment-trim-and-portrait-seek.md) §1.

근거 수집: `apk-analyst` 서브에이전트(Hermes 덤프), 3갈래 리뷰 + 적대적 검증 워크플로 2회(규칙 / 상태 기계 / JS 상호작용 재검증).

## 1. 미리보기 재생 구조 (Hermes JS + 네이티브)

### 1.1 소스와 시간 기준 (확인)
- 에디터의 `videoSource`(useMomentMedia useMemo, hasm 1817515–1817547)는 `{...clipStreamOf(content), startPositionMs: round(anchorSec*1000), surfaceType: "secure"}`다.
  - `range` 키(string id 26120)가 없다. `momentClipSource`(1428754)의 `range`는 저장된 모먼트 뷰어용이다.
- JS 탐색은 `scheduleSeekTo(sec)` → `video.seekTo(sec * 1000)`(1817401–1817419)이다. **에피소드 절대 ms**다.
- 네이티브 `LaftelClipView.seekTo$laftel_team_laftel_player_release(D)V`는 `clampToClip`으로 `[0, player.getDuration()]`에 맞춘다(jadx `LaftelClipView.java:833-843`, `415-433`).

### 1.2 상태와 반복 재생 (확인)
- `paused` prop = `status.type !== "playing"`(PreviewVideo, 1437888–1437892). `repeat` prop은 없다.
- 상태 흐름:
  - 손잡이 드래그 시작: `editing`(paused)
  - 놓으면 `releaseGesture`(s20084)가 **끝 손잡이여도** `playFrom(startSec)`을 부른다 → `applyLatestIntent`: `cancelAll()` + `seeking`(paused) + `scheduleSeekTo(start)`
  - 네이티브 `onSeekSettled`가 오면 `onDone`이 `seeking → playing`(2174371)으로 바꾼다.
- 반복: `onProgress`(2043536–2043563, 100ms 간격)가 `sec >= endSec`이면 `scheduleSeekTo(startSec)`. seeking·editing 중에는 무시한다. paused는 바뀌지 않는다.
- 플레이헤드는 `currentTimeSec` shared value를 읽고, onProgress가 이를 갱신한다. 네이티브 탐색을 그대로 따라간다.

### 1.3 탐색 큐의 함정 (확인)
- `createSeekQueue`(1440401): `inFlight`, `pending`. `onVideoSeekSettled(sec)`는 `|sec - inFlight| <= 0.25`일 때만 `inFlight`를 지운다(상수 621233). 그 밖이거나 `inFlight`가 없으면 무시한다.
- 네이티브는 `pendingSeekSettleMs` 하나만 둔다(`Uh/C0594o.java` K(): SEEK 불연속 + BUFFERING이면 기록, o(): READY/ENDED에서 한 번 보냄).
- **→ JS 탐색이 끝나기 전에 다른 탐색을 넣으면** settle 이벤트가 우리 목표값 하나만 나가고 JS는 무시한다. `inFlight`가 남아 `seeking`(paused)에 갇히고, 플레이헤드와 반복이 멈춘다(다음 제스처까지).
- `playing`이고 `pendingSeekSettleMs == null`일 때의 네이티브 탐색은 안전하다. JS는 settle을 무시하고, JS의 seekTo도 Expo 메인 큐로 오므로 순서가 꼬이지 않는다.

## 2. 구현

### 2.1 패치 (`MomentTrimButtonsPatch.kt`)
- `LaftelClipView`(비난독화)에 `ClipAccess` 인터페이스를 붙인다(`addPatchInterface`):
  - `patch_seekToMs(D)V` → `seekTo$laftel_team_laftel_player_release(D)V` (`LaftelClipViewSeekToFingerprint`)
  - `patch_isPaused()Z` → 필드 `paused:Z`
  - `patch_hasPendingSeek()Z` → 필드 `pendingSeekSettleMs:Ljava/lang/Long;` != null
  - 필드 이름은 dex 원래 이름이다(`dexsearch.py methods '^Lnet/laftel/player/LaftelClipView;$' --fields`). 없으면 `PatchException`.
- `setPaused$laftel_team_laftel_player_release(Z)V` 시작에 `MomentTrim.onClipPausedSet(Object, boolean)` 주입 (`LaftelClipViewSetPausedFingerprint`). 이 메서드는 필드 저장만 한다.
- `dependsOn(sharedExtensionPatch, momentEditorHookPatch, patchSettingsPatch)`.

### 2.2 확장 (`MomentTrim.java`) — 탐색 시점
- `끝` 버튼 단계 시작에 무장한다(`armEnd`, 세대 번호 증가). 100ms 틱(`endTick`)이 조건을 본다.
- 드래그마다(보정 드래그 포함) `endSawPause`/`endSettled`를 지운다. **드래그 뒤에 본** paused=true → false만 "이 드래그의 JS 탐색이 끝남"으로 친다.
  - 칩이 목표값을 보여 단계가 끝날 때 paused가 true면 그것도 이 드래그의 것으로 친다(JS가 드래그를 이미 렌더함).
  - 드래그 뒤 true를 못 봤으면(렌더 묶임, 원래 일시정지) 단계 끝 뒤 600ms 동안 재생 중이면 끝난 것으로 본다.
- 탐색 조건: 단계 끝 + 위의 "끝남" + 지금 `paused == false` + `pendingSeekSettleMs == null` + 칩의 구간이 단계 끝 때와 같음.
  - 탐색 값: `max(start, end − 5) × 1000` ms. 끝은 칩의 정수 초라 실제 끝과 1초 미만 차이가 있다("약 5초 전").
- 취소: 다른 단계, 사용자 터치(창 콜백 필터, 우리 합성 터치는 `dispatching`으로 구분), 스위치 끔, 에디터 숨김, 드래그 뒤 4초 초과.
  - 무장 중에는 창 콜백 필터를 켠다(가장자리 스크롤 일시 중지와 같은 프록시).
- 스위치 줄이 창 아래에 안 들어가면 `끝 이동 후…` → `가장자리 자동 스크롤` 순으로 빼고, 버튼 줄은 남긴다.

### 2.3 리뷰 반영 (1차 워크플로)

| 지적 | 조치 |
|---|---|
| 드래그 시점 paused로 `endSawPause`를 채워, 앞 탐색의 false를 이 드래그의 것으로 착각(보정 드래그·연타) | 드래그마다 초기화, true를 볼 때마다 `endSettled` 초기화 |
| 재시도 runnable이 무장 세대와 무관 | 세대 번호, 단일 틱 |
| 무장 해제 타이머 없음, 사용자 조작 뒤 덮어쓸 수 있음 | 4초 틱 타임아웃, 사용자 터치 시 취소 |
| 스위치를 꺼도 무장 유지 | 끄면 취소 |
| 패널이 길어져 공간이 모자라면 버튼까지 숨김 | 스위치 줄부터 생략 |
| `dependsOn(sharedExtensionPatch)` 누락 | 추가 |

### 2.4 리뷰 반영 (2차 워크플로, 고친 코드를 새로 검토)
- JS 탐색과 겹치는 경로는 찾지 못했다(정상, 보정 드래그, 이미 일시정지, onProgress 반복, 세대·단일 탐색 추적).
- 반영:

| 지적 | 조치 |
|---|---|
| 바쁜 동안의 두 번째 탭이 무시되면서 첫 단계의 미리보기까지 취소 | 우리 패널 안의 터치는 취소하지 않음(단계·스위치가 스스로 취소) |
| 첫 드래그로 끝이 움직였는데 보정 드래그가 빗나가면 미리보기 취소 + "더 옮길 수 없어요" | 단계 시작 값(`origin`)과 다르면 움직인 값으로 마무리 |
| 무장 뒤 예외 시 4초간 무장·필터 유지 | 클릭 catch에서 해제 |
| 에디터가 활동 창 밖이면 터치로 취소할 수 없음 | 그 경우 무장하지 않음 |
| 저장 실패 시 메모리 값만 바뀜 | `setOn`처럼 되돌림 |
| (기존) `bookmarkRow.setMaxWidth`가 매 update마다 레이아웃 요청 → 레이아웃 반복 | 값이 바뀔 때만 호출 |

- 반박된 지적: 스위치 줄이 생략돼도 저장된 설정대로 동작하는 것은 의도한 동작이다.

### 2.5 범위 (AGENTS.md §8.1)
- 앱 자신의 미리보기 탐색 함수로 사용자가 고른 구간 안의 위치를 재생할 뿐이다. 이용권·DRM(`secure` surface, 라이선스)·저장 요청은 건드리지 않는다.

## 3. 검증

- 빌드, `patch.ps1 -Include <전체 13개> -Exclusive -Validate`: 모두 적용, 인터페이스 구현 확인, `check_apk` OK.
- 출력 dex에 `setPaused` → `onClipPausedSet` 호출, `LaftelClipView implements ClipAccess`와 `patch_*` 3개가 있다(`dexsearch.py callers`, `methods`).
### 3.1 trim-3 (`work/test/trim-3/`, Codex gpt-6.1-terra, emulator-5554 = Pixel Tablet AVD 2560x1600 가로, 밀도 272)

| 항목 | 결과 |
|---|---|
| 패널 세 줄 표시 (E0) | PASS. `끝 이동 후 5초 전부터 재생: 켬` (`shots/editor2.png` 직접 확인) |
| 끝 +1s / -1s (E1, E2) | PASS. `end preview from 347 s (end 352 s, settled, 1841 ms)`, `346 s (end 351 s, settled, 1285 ms)`. `e1-3.png`에서 재생선이 끝 손잡이 약 91px(≈4.7초) 앞, `e1-8.png`에서 다른 자막으로 계속 재생 (직접 확인) |
| 0.3초 간격 두 번 탭 (E3) | PASS. 1초만 이동, 미리보기 1회(2179 ms), 이후 재생선 진행 |
| 시작 버튼 (E4) | PASS. 미리보기 로그 없음 |
| 스위치 끔 (E5) | PASS. 끝 이동 후 시작 지점 재생, 미리보기 로그 없음. 켬 복원 |
| 영상 탭 일시정지 (E6) | 미검증. 영상을 탭해도 일시정지되지 않음 |
| 재진입 후 스위치 유지 (E7) | PASS |
| 로그 | 미리보기 5회 모두 `settled` 경로. `cancelled`/`given up`, FATAL, VerifyError, AbstractMethodError, NoSuchMethodError, `E LaftelPatches`, E/ReactNativeJS 0건 |

- 탭부터 탐색까지 1.3–2.2초(느린 에뮬레이터, 칩 반영 0.56–0.92초 포함).

### 3.2 trim-3b (`work/test/trim-3b/`, Codex gpt-6.1-terra, emulator-5556 = 휴대폰 1080x2340, 밀도 override 372, trim-3과 동시 실행)

| 항목 | 결과 |
|---|---|
| 패널 세 줄 (E0) | PASS (`e0-ready.png`) |
| 끝 +1s / -1s (E1, E2) | PASS. 1초 = 7.76px(밀도 무관 계산 확인). `end preview from 434 s (end 439 s, settled, 1131 ms)`, `433 s (end 438 s, settled, 922 ms)`. `e1-3.png`에서 재생선이 끝 손잡이 약 27px(≈3.5초) 앞, `e2-8.png`에서 시작 지점으로 돌아와 자막과 함께 재생 (직접 확인) |
| 연속 두 탭 (E3) | PASS. 두 탭 사이에 첫 단계가 끝나 둘 다 수락됨(2초 이동). 첫 미리보기는 `cancelled (another step)`, 두 번째가 `435 s ... settled, 431 ms`로 실행. 재생선 진행 |
| 시작 버튼, 스위치 끔/켬, 재진입 (E4, E5, E7) | PASS |
| 영상 탭 (E6) | 일시정지되지 않음 → 일시정지 중 조건 미검증. 이어진 끝 +1s는 `436 s ... settled` |
| 로그 | FATAL, VerifyError, AbstractMethodError, NoSuchMethodError, `E LaftelPatches`, E/ReactNativeJS 0건. 동시 시청 경고 없음 |

미검증:
- 미리보기를 사용자가 일시정지한 상태에서의 끝 이동(에디터에서 영상 탭이 일시정지하지 않음). 코드상으로는 600ms 조용함 경로나 단계 끝의 paused 판정으로 처리된다.
- 보정 드래그(attempt 1)가 일어나는 경우: 두 테스트 모두 attempt 0으로 끝나 경로가 실행되지 않았다.
- 실기기(arm64).

## 4. 2026-12-18 변경: 토글 스위치, 미리보기 초 조절

### 4.1 구현

- "켬/끔" 글자로 상태를 보이던 토글 세 개를 이름 + 스위치 그림(`shared/SwitchDrawable`, 이전 `HoldSwitch.SwitchDrawable`을 공용으로 이동)으로 바꿨다.
  - 모먼트 만들기: `가장자리 자동 스크롤`, `끝 이동 후 재생`
  - 가로 전체 화면 `자막`(Subtitle button): 서랍의 자막 값이 `끄기`가 아니면 켜짐
  - 화면 낭독기에는 `SwitchDrawable.announceAsSwitch`로 스위치 역할과 상태를 알린다. 설명에는 상태 단어를 넣지 않는다(두 번 읽힘 방지).
- 미리보기 초: `끝 이동 후 재생` 옆에 `− N초 전부터 +`(1~5초, 기본 5초, pref `moment.end_preview_lead`). 탐색 시점에 읽는다. 1과 5에서 해당 버튼이 흐려지고, 스위치가 꺼지면 이 부분도 흐려지지만 조절은 된다.
- 좁은 창: 줄이 창 너비 − 32dp를 넘으면 초 조절 부분을 먼저 숨기고 스위치는 남긴다. 높이가 모자라면 끝 이동 후 재생 줄, 그다음 자동 스크롤 줄을 숨긴다. 버튼 줄 자체가 창보다 넓으면 패널 전체를 숨긴다(이전과 같음).
- 숨김 사유 로그가 `readEditor()`마다 초기화돼 초당 여러 번 찍히던 것을 패널이 보일 때만 초기화하도록 고쳤다. 너비 때문이면 `buttons wider than the window`로 따로 남긴다.

### 4.2 기기 테스트 (Sonnet 5.5 서브에이전트, Codex 5시간 한도 소진)

trim-4 (`work/test/trim-4/`, emulator-5554 태블릿 가로, 밀도 272): 모든 단계 PASS.
- `e0.png`(직접 확인): 두 스위치 보라색 켜짐, `− 5초 전부터 +`, `+` 흐림, 켬/끔 글자 없음.
- 2초로 바꾸고 끝 +1s → `end preview from 479 s (end 481 s, settled, 3318 ms)`. 1에서 `−`, 5에서 `+`가 흐려지고 더 눌러도 그대로. 3초로 바꾸고 나갔다 다시 열면 `3초 전부터` 유지.
- `e3-off.png`(직접 확인): 끝 이동 후 재생 꺼짐(회색), 이름과 초 조절 흐림. 이때 끝 +1s는 미리보기 로그 없음.
- 자막(`s2-after1.png` 직접 확인): 위쪽 `북마크`, `자막` 스위치가 나란히 있고 겹침 없음. 탭하면 `App menu: subtitle off: done`, 다시 탭하면 `subtitle on: done`, 서랍 값과 스위치 상태 일치.
- 오류 로그 0건.

trim-4b (`work/test/trim-4b/`, emulator-5556 휴대폰 1080x2340, 사용자 허락으로 density와 글자 크기 변경 후 372 / 1.0으로 복원, 직접 다시 읽어 확인):

| density / 글자 크기 | 결과 |
|---|---|
| 372 / 1.0, 372 / 1.3, 480 / 1.0 | 세 줄 모두 표시. 3초로 바꾸고 끝 +1s → `end preview from 484 s (end 487 s)` |
| 480 / 1.3, 480 / 1.6 | 초 조절만 빠지고 두 스위치 표시(`switches left out 0, seconds left out`, `N4-editor.png` 직접 확인). 끝 +1s는 저장된 5초로 미리보기 |
| 480 / 2.0 | 버튼 줄이 창보다 넓어 패널 전체 숨김(`N5-editor.png` 직접 확인, 이전과 같은 동작). 이때 로그가 반복되던 문제는 위처럼 수정(수정 후 기기 미확인) |

- 테스트 중 사고: trim-4b 테스터가 공용 임시 폴더의 도우미 스크립트를 다른 테스터의 것으로 실행해, emulator-5554에 탭 1회와 스크린샷 1회를 보냈다. 확인해 보니 5554는 홈 화면이고 재생 중인 미디어 세션이 없어 영향이 남지 않았다. 이 일로 trim-4의 `03-player.png`가 덮어쓰였을 수 있다. 다음 병렬 테스트에서는 테스터별 도우미 파일 이름을 따로 정한다.
