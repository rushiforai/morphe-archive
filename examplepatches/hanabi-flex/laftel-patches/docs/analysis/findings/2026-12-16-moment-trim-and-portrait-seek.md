# 2026-12-16 모먼트 구간 1초 이동 · 세로 플레이어 이동 버튼 — 라프텔 3.124.0

요청 (사용자, 2026-12-16):
1. 신작톡 "모먼트 만들기"(클립 자르기)에서 시작·끝을 ±1초, ±1프레임 이동하는 버튼. 불안정할 수 있다는 경고를 달고, 너무 불안정하면 포기.
   추가로 가장자리 자동 스크롤을 임시로 끄는 토글을 넣을 수 있는지.
2. 가로 플레이어의 초/프레임 이동 버튼을 세로 플레이어 에피소드 목록 아래 빈 공간에. 댓글 창이 열려 있지 않을 때 항상 표시. 별도 옵션.

결과:
- 2는 `Seek buttons` 패치에 세로 모드와 별도 설정(`player.seek_buttons_portrait`)을 더했다.
- 1은 새 패치 `Moment trim buttons`(`default = false`, 실험적)로 만들었다. 프레임 단위는 넣지 않았다(§1.3). 자동 스크롤 토글은 재시작 없는 임시 스위치다(§1.6).

근거 수집:
- 정적 분석: `apk-analyst` 서브에이전트와 3갈래 분석 + 적대적 검증 워크플로(gesture / autoscroll / portrait).
- 기기 뷰 덤프: `work/test/viewtree-2/` (Sonnet 서브에이전트).
- 저장 시 반올림(§1.3)은 직접 확인했다.

## 1. 모먼트 에디터

### 1.1 구조 (Hermes JS)
- 화면: `StackScreen.Community` → `Screen.MomentEditor`. `MomentEditorScreen` → `MomentEditorContent`
  (`PreviewVideo`, `MomentTimeline`, `MomentSelections`/`TrimHandle`, `MomentSubtitle`, `useDurationChip`, `useSaveMoment`).
  `bundle.hasm` 1436179–1440838.
- 미리보기 영상은 `LaftelPlayerView`가 아니라 `net.laftel.player.LaftelClipView`(Expo 뷰 `LaftelClip`)로 재생된다.
  기기에서는 960×540이고, 1080 폭 창 안에 들어 있다(viewtree-2 M1).
- 시작·끝은 **JS의 Reanimated shared value에만 있다**: `MomentTimelineProvider`(1436837) `useSharedValue(selectionStart/End)`.
  - 네이티브 prop과 이벤트에는 구간 정보가 없다.
  - 따라서 Java에서 직접 설정할 수 없다.
- 손잡이는 RNGH `Gesture.Pan()` + `Animated.View`다(`useSelectionHandle` 1439080).
  - `hitSlop {left:14, right:14}`.
  - minDistance, activeOffset, failOffset 설정이 없다.
  - 손잡이·트랙·플레이헤드는 접근성 트리에 없다. 기기에서는 `X7.h`(ReactViewGroup)이고 보라 배경, 32×88px(밀도 2.0에서 16×44dp)다.

### 1.2 제스처와 제약 (검증된 사실)
- **Pan 활성화:** DOWN 지점에서 `getScaledTouchSlop()` px 이상(`>=`) 움직이면 활성화된다.
  - 활성화 순간 translation이 0으로 리셋된다(jadx `Od/q.java:45-83`, 난독화 이름이라 핑거프린트에는 쓰지 않음).
  - UP 좌표는 값에 반영되지 않는다.
- **값 갱신:** `onUpdate`(s20895)는 `sec += changeX_dp / pxPerSec`이고 반올림하지 않는다. `clampTrim`(s18751)이 다음을 강제한다:
  - 손잡이 사이 최소 10초
  - 보이는 120초 범위 `[viewportStart, viewportStart+viewportSec]`
- **배율:** `pxPerSec = (trackWidth - 64dp) / min(120, duration)`. 기기에서 트랙 폭은 1080px이다. 1초는 7.93px이고 1프레임은 1px 미만이다.
- **전달 경로:** RNGH(Reanimated worklet 모드) → `NodesManager.onEventDispatch`로 UI 스레드에서 동기 처리된다.
  - 한 runnable 안에서 DOWN~UP을 보내면 자동 스크롤 프레임 콜백이 끼어들 틈이 없다.
- **최초 구간** `getInitialRange`(1437119): `end = min(anchor+30, duration)`, `start = max(0, end-30)`.
- **칩:** `useDurationChip`(1436679)의 칩은 `T7.d`(AppCompatTextView)다. 기기 텍스트는 `00:43 ~ 01:13 (30초)`처럼 닫는 괄호가 있다.
- **손잡이 조작 후 동작:**
  - `releaseGesture`(s20084)가 `playFrom(startSec)`을 부르므로 미리보기가 시작점부터 다시 재생된다.
  - 플레이헤드의 터치 박스(36dp)가 시작 손잡이와 겹친다.

### 1.3 저장 시 정수 초로 반올림 (직접 확인)
- `NCFunction<save>`(1817013)는 `Math.round`(시작·끝 각각), `MIN_MOMENT_DURATION_SEC`, `Math.min`을 쓴다.
- `POST /api/moments/v1/`의 `start_seconds`/`end_seconds`는 정수 초다.
- **→ 프레임 단위 조정은 저장 결과에 반영되지 않는다.** 프레임 버튼은 넣지 않았다.

### 1.4 가장자리 자동 스크롤
- 조건(s20710 `updateEdgeState`, dp 단위)은 셋이다:
  - 손가락이 트랙 가장자리 48dp 안쪽 또는 바깥이다. 시작 손잡이는 왼쪽, 끝 손잡이는 오른쪽만 해당한다.
  - 트랙 위아래 80dp 이내다.
  - `duration > 120`이다.
- 프레임 콜백(s20891)이 최대 40초/초로 손잡이와 보이는 범위를 함께 옮긴다.
- 끄는 방법 후보:

| 방법 | 판단 |
|---|---|
| 런타임 번들 편집 (`s20710`의 `if(!canAutoScroll)` → `if(1 … )`, 패턴 유일) | 깔끔하다. 다만 앱 시작 때 적용되므로 **재시작이 필요하다**. "임시" 토글에는 맞지 않아 쓰지 않았다(후보로 남김) |
| `EDGE_ZONE_PX`를 0으로 | 트랙 밖에서 `depth/0`이 최고 속도가 된다. 제외 |
| **창 콜백 필터로 드래그를 트랙 아래 120dp로 옮겨 전달** | 채택. 재시작이 필요 없다. 손잡이는 x만 따르므로 드래그 감각이 그대로다 |

### 1.5 구현 (`Moment trim buttons`)
- **훅:** `LaftelClipView(Context, AppContext)` 생성자 끝 → `MomentTrim.onClipViewCreated`(비난독화 클래스, 유일 매치).
- **화면 판별:**
  - 16:9이고 창보다 좁은 클립 뷰가 붙어 있을 때만 트리를 훑는다. 피드·루프 클립은 전체 화면이라 제외된다.
  - 칩 정규식과 같은 부모 아래 16×44dp 배경 뷰 2개(왼쪽 = 시작)가 있어야 한다.
- **버튼:** 트랙 아래 12dp, 가운데: `시작 -1s +1s  끝 -1s +1s`, 그 아래 `가장자리 자동 스크롤: 켬/끔`.
- **이동:** 한 runnable 안에서 합성 터치를 창 루트에 보낸다:
  1. DOWN: 손잡이 바깥쪽 7dp(hitSlop 안, 플레이헤드 박스 밖)
  2. MOVE: 세로로 slop+2dp. 여기서 활성화되고 translation이 리셋된다
  3. MOVE: 가로 `초 × pxPerSec`
  4. UP
- **결과 확인:** 칩이 바뀔 때까지 150ms 간격으로 최대 2초 확인한다.
  - 맞으면 끝낸다.
  - 틀리면 보정 드래그를 1회 한다.
  - 2초 동안 그대로면 손잡이 가운데로 1회 재시도하고, 그래도 그대로면 한계 안내를 띄운다.
- **알려진 한계:** 10초 미만, 120초 초과, 0초 이전은 드래그 전에 바로 안내한다.
- **자동 스크롤 일시 중지:**
  - 스위치가 "끔"이고 버튼이 보일 때만 `Window.Callback` 프록시를 씌운다.
  - 손잡이에서 시작한 한 손가락 드래그의 MOVE/UP은 y를 트랙 아래 120dp로 옮긴 사본으로 전달한다.
  - 버튼이 숨으면 필터를 뗀다. Sentry가 위에 다시 씌운 경우에는 비활성 상태로 두었다가 재사용하고, 중첩하지 않는다.
  - 스위치 값은 프로세스 동안만 유지된다.
- **설정:** 패치 설정 → "모먼트 만들기" → "구간 1초 이동 버튼 (실험적)" (`moment.trim_buttons`, 기본 켬).

### 1.6 범위 (AGENTS.md §8.1)
- 앱 자신의 손잡이를 앱이 허용하는 방식(드래그)으로 움직일 뿐이다.
- 저장 요청은 앱이 만든다. 10–120초 제약과 서버 검증을 건드리지 않는다.
- 모먼트 허용 여부(`is_moment_enabled`)와 DRM `ClipSource`는 건드리지 않는다.
- 저장 요청을 OkHttp에서 고치는 방법은 화면과 저장값이 달라지고 "서버 악용"에 가까워 제외했다.

## 2. 세로 플레이어 이동 버튼 (`Seek buttons` 세로 모드)

### 2.1 페이지 구조 (정적 분석 + 기기)
- 세로 페이지는 `VideoPlayerScreenLayout` → `VideoVerticalDrawer` → `VideoContentsLayout` → `VideoContents`다.
  - 에피소드 목록("에피소드" Text + 가로 FlatList)이 **마지막 자식**이고, 그 아래에는 아무것도 없다.
  - 기기 덤프:
    - 플레이어 `[0,0][1080,656]`
    - 페이지 ScrollView `[0,656][1080,2340]`
    - "에피소드" `[32,1113][1048,1152]`
    - 목록 `[0,1168][1080,1501]` (viewtree-2 P1)
- 댓글·"더 보기" 시트는 `VerticalGestureSheet`다.
  - ScrollView 뒤 형제로 항상 마운트돼 있다.
  - 닫혀 있을 때는 `translateY`로 화면 밖에 있고, 그때도 alpha는 1이다.
  - 열면 y 656부터 바닥까지 덮는다(viewtree-2 P3).
- ⋮ 드로어는 dim 오버레이가 닫혀 있을 때 alpha 0이다.

### 2.2 구현
- `PlayerOverlay.Host`에 세로 줄을 더했다. 가로 전체 화면을 찾지 못했을 때 `updatePortrait()`가 처리한다.
- **앵커:** "에피소드" TextView의 세로 ScrollView 조상이 추적 중인 플레이어 바로 아래(±8dp)에서 시작해야 한다. 그 안에서 제목 아래 40dp 이내의 `HorizontalScrollView`를 찾는다.
- **위치:** 목록 아래 12dp, "에피소드" 제목과 왼쪽 정렬한다. 매 프레임(preDraw) 위치를 비교해 스크롤을 따라간다. 300ms마다 다시 점검한다.
- **숨김:**
  - 보이는 영역(플레이어 아래 ~ 페이지 하단, 내비게이션 바 인셋 제외)을 벗어날 때
  - 자리에 다른 내용이 있을 때
  - 자리가 덮였을 때. 판정 방법:
    - 버튼 줄의 세 점에서 맨 위에 그려진 뷰를 구한다.
    - 그 뷰가 페이지보다 나중에 그려지는 형제 가지에 있으면 덮인 것으로 본다.
    - 그리는 순서는 Z → 사용자 지정 그리기 순서(RN zIndex) → 인덱스 순으로 정한다.
    - 페이지보다 먼저 그려지는 배경 블록은 덮개로 치지 않는다(오탐 방지).
- **스타일:** 흰 페이지(라이트/다크) 위에서도 보이도록 어두운 알약 배경에 흰 글자를 쓴다. 재생 위치 표시 설정을 따른다.
- **설정:** "세로 화면 초·프레임 이동 버튼" (`player.seek_buttons_portrait`, 기본 켬). 즉시 적용된다.

## 3. 코드 리뷰 (`patch-reviewer`) 반영

| # | 지적 | 조치 |
|---|---|---|
| 1 | 창 콜백 프록시가 Sentry의 wrap/unwrap을 깨고 중첩될 수 있음 | 버튼이 보이고 "끔"일 때만 씌우고 숨으면 뗌. 위에 다른 래퍼가 있으면 비활성 재사용 |
| 2 | 클립 뷰가 한 번 생기면 250ms마다 전체 트리 탐색 | 에디터 모양(16:9, 창보다 좁음) 클립이 있을 때만 탐색. 접근성 텍스트 폴백 제거 |
| 3 | 스위치 클릭 리스너에 try/catch 없음 | 추가, 실패 시 "켬"으로 되돌림 |
| 4, 5 | 필터가 처음 Host에 묶임, 다른 창(다이얼로그) 미고려 | Host 재지정, 활동 창이 아니면 로그만 남기고 건너뜀 |
| 6 | 두 오버레이가 `bringToFront`로 서로 자리를 바꿀 수 있음 | 패치 오버레이끼리는 앞뒤를 바꾸지 않음 (`PlayerOverlay.needsFront`) |
| 7 | 그리기 순서에서 Z 무시, `getChildDrawingOrder` 예외 가능 | Z 정렬 + try/catch 폴백 |
| 8 | `isOccupied`가 ScrollView translation을 두 번 더함 | 수정 |

## 4. 기기 테스트 (Sonnet 서브에이전트, emulator-5554 x86_64, 밀도 2.0)

### 4.1 trim-1 (`work/test/trim-1/`, 리뷰 반영 전 빌드)

| 항목 | 결과 |
|---|---|
| 세로 줄 표시 | PASS. 줄 y 1525–1605, 목록 끝 1501, 왼쪽 32 정렬 (`08-t2-end.png` 직접 확인) |
| ±1초, ±1프레임, 길게 누르기 | PASS. +1000/-1000ms, +41/+41/+41/-42ms, 2초 누르기에 6회 반복 |
| 댓글 창, ⋮ 드로어 | PASS. 열면 숨김, 닫으면 복귀 |
| 가로 전체 화면 | PASS. 기존 버튼만, 세로 줄 없음 |
| 설정 끄기/켜기 | PASS. 즉시 반영 |
| 스크롤 따라가기 | 검증 불가. 내용이 화면에 다 들어와 페이지가 스크롤되지 않음 |
| 모먼트 버튼 | **FAIL D1:** 끝 버튼 폭 0. 세로 LinearLayout의 기본 LayoutParams가 MATCH_PARENT라 줄이 스위치 폭(337px)으로 눌림 (`24-m1-editor.png`, `26-activity.txt` 직접 확인) → WRAP_CONTENT로 수정 |
| 시작 ±1초 | **D2:** 6회 중 4회가 2초 이동. 350ms 뒤 칩이 아직 안 바뀐 것을 "안 움직임"으로 보고 다시 끌었음 → 칩이 바뀔 때까지 최대 2초 대기로 수정 |
| 10초 한계 | 안내 토스트가 약 2초 뒤에 나옴 → 드래그 전 즉시 안내로 수정 |
| 자동 스크롤 켬/끔 | 끝을 가장자리에 3초: 켬 +56초, 끔 +45초(보이는 끝에서 멈춤) |
| 끔 상태 일반 드래그 | PASS. 시작 +40px → +5초 |
| logcat | FATAL, VerifyError, AbstractMethodError, `E LaftelPatches`, E/ReactNativeJS 0건 |

테스트 방법 메모: x ≥ 1020에서 시작한 스와이프는 시스템 뒤로 가기 제스처가 가져간다.

### 4.2 trim-2 (`work/test/trim-2/`, 리뷰·D1·D2 반영 빌드)

| 항목 | 결과 |
|---|---|
| 세로 줄 | PASS. `+1s` → `158199 -> 159199 ms`, 댓글 창 열면 숨김·닫으면 복귀 |
| 모먼트 버튼 표시 | PASS. 네 버튼 모두 폭 있음(88/94/88/94px), 가운데 정렬 (`10-m3-toast-end.png` 직접 확인) |
| ±1초 12회 | **12/12 정확히 1초**, 해당 쪽만 변화 (`m2-montage.png` 직접 확인). 테스트 전체 53회 모두 attempt 0, 칩 반영 평균 353ms·최대 477ms |
| 10초 한계 | 끝 -1s, 시작 +1s 모두 즉시 "모먼트는 10초보다 짧을 수 없어요." 토스트, 드래그 없음 (`10-m3-toast-end.png` 직접 확인) |
| 자동 스크롤 | x=1075에서 3초 누르기: 켬은 계속 스크롤(끝 04:19 → 05:21, 120초 상한, 시작도 밀림), 끔은 보이는 끝에서 멈춤(+4초). x=1005는 가장자리 영역 밖이라 둘이 같았음 |
| 끔 상태 일반 드래그 | PASS. +40px → +5초 (7.93px/초와 일치) |
| 홈 → 복귀 | 에디터·칩·끔 상태 유지, 드래그·일시 중지·버튼 정상 |
| 신작톡 게시판 클립 | 버튼 없음, 크래시 없음. 하단 탭에 루프 탭 없음(Hide Loop 적용) |
| logcat | FATAL, VerifyError, AbstractMethodError, `E LaftelPatches`, E/ReactNativeJS, crash 버퍼 0건 |

미검증:
- 세로 페이지가 스크롤될 만큼 긴 경우(설명 "더 보기" 펼침, 태블릿) 줄이 따라가는지.
- 실기기(arm64), 다른 밀도·화면 비율. 1초 = `(트랙 폭 - 64dp)/120`이라 밀도와 무관하게 계산되지만 기기 확인은 없다.
- 120초 이하 짧은 영상의 모먼트(배율을 칩으로 보정하는 경로).
- 라이브·프리미어 세로 화면(에피소드 목록 구성이 달라 줄이 나오지 않을 것으로 봄).
