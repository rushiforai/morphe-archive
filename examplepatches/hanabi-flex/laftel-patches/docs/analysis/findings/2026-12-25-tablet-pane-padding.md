# 2026-12-25 태블릿 에피소드 창 끝이 띠에 가려지는 문제

대상: `Seek buttons`, `Playback bookmarks`가 태블릿 플레이어 페이지(영상 왼쪽, 에피소드 창 오른쪽)의 에피소드 창 아래쪽에 붙이는 띠. 3.126.0, 3.124.0 공통.
관련 문서: [2026-12-17-tablet-verification.md](2026-12-17-tablet-verification.md) §2.1(띠 배치 결정), [2026-12-25-portrait-row-fixes.md](2026-12-25-portrait-row-fixes.md).

## 1. 문제

띠는 에피소드 창 위에 겹쳐 떠 있는 오버레이입니다(`PlayerOverlay.Host.updateSide`, 사용자 결정 2026-12-17). 창을 끝까지 스크롤해도 목록의 끝은 창의 아래 끝에 맞춰지므로, 마지막 에피소드 행이 띠 밑에 가려졌습니다(사용자 보고).

## 2. 검토한 방법

| 방법 | 판단 |
|---|---|
| 목록 안에 띠를 항목으로 넣기 | 목록 내용은 React Native(Fabric)가 배치합니다. 자식을 끼워 넣으면 Fabric의 배치와 충돌합니다. 채택하지 않음 |
| 창 높이를 띠만큼 줄이기 | 크기는 Fabric이 다음 레이아웃에서 다시 정합니다(`onMeasure`가 spec 크기를 그대로 씀). 채택하지 않음 |
| 띠를 줄이거나 끝에서 숨기기 | 버튼을 쓰기 불편해집니다. 채택하지 않음 |
| **창(ScrollView)에 띠 높이만큼 아래쪽 padding 주기** | 채택. 근거는 아래 |

근거(코드 확인):
- RN ScrollView의 스크롤 범위는 Android padding을 뺍니다. `getMaxScrollY = content 높이 - (높이 - paddingTop - paddingBottom)`. fling에서도 같습니다.
  - 3.126.0: `work/3.126.0/jadx/sources/gw6.java:139-142` (ReactScrollView, `ReactScrollViewManager.createViewInstance`가 생성)
  - 3.124.0: `work/3.124.0/jadx/sources/Q7/u.java:113-115`
- RN은 이 padding을 덮어쓰지 않습니다.
  - `ViewManager.setPadding`은 빈 메서드입니다(두 버전, `com/facebook/react/uimanager/ViewManager.java`).
  - 예외는 `setReactScrollViewScrollState`의 `setPadding`(gw6.java:1130, u.java:1045)입니다. 이 경로는 `enableViewCulling` 또는 `useTraitHiddenOnAndroid`일 때만 돌고, 두 플래그는 두 버전 모두 꺼져 있습니다(리뷰 확인).
- 그리기는 바뀌지 않습니다.
  - RN의 overflow 자르기(`BackgroundStyleApplicator.clipToPaddingBox`)는 `getDrawingRect`와 RN 테두리 값만 씁니다. Android padding은 쓰지 않습니다.
  - `clipToPadding`을 끄면 행이 이전처럼 창 아래 끝(띠 밑)까지 그려집니다. 그래서 띠가 잠깐 숨어도 빈칸이 보이지 않습니다.
- RN은 이 버전들에서 ScrollView를 재활용하지 않습니다(`enableViewRecyclingForScrollView` false). 그래서 내려간 창이 padding을 단 채 다른 곳에 다시 쓰이지 않습니다. **버전 갱신 때 이 세 플래그를 다시 확인합니다.**

## 3. 구현 (`extensions/.../player/PlayerOverlay.java`)

- `padPane(pane, pad)`:
  - 띠가 보일 때 창의 아래 padding을 `원래 값 + (창 아래 끝 - 띠 위 끝)`으로 맞추고 `clipToPadding`을 끕니다.
  - 실제 padding 값과 비교해서 다를 때만 바꿉니다. `setPadding`이 레이아웃을 요청하고 `update()`가 다시 돌기 때문입니다.
  - 원래 padding과 `clipToPadding` 값은 기억해 두었다가 되돌릴 때 씁니다.
- padding을 유지하는 경우:
  - 창이 가려졌을 때(댓글 창, ⋮ 시트)
  - 모먼트 편집기가 열렸을 때
  - 전체 화면으로 갔을 때
  - 다른 화면에 가려져 창이 잠시 detach됐을 때
  - 이유: padding을 되돌리면 스크롤 위치가 줄어든 범위로 당겨져, 돌아왔을 때 끝 위치를 잃습니다.
- padding을 되돌리는 경우:
  - 폰 배치로 바뀌었을 때
  - 이동 버튼과 북마크 줄을 둘 다 껐을 때
  - 창이 너무 좁거나 짧을 때, 행이 창보다 넓을 때, 보일 것이 없을 때
  - 다른 창을 찾았을 때
  - 오버레이를 정리할 때(`dispose`)
- 로그: `Player overlay: episode pane bottom padding <N> px`, `... episode pane padding removed`.

## 4. 검증

- `build.ps1` 성공. `patch.ps1 -Validate` 기본 패치 14개: 3.126.0과 3.124.0 모두 실패 0, `check_apk` 0 FAIL / 0 WARN.
- `patch-reviewer`: 막는 결함은 없었습니다. 낮은 등급 지적 3개는 모두 반영했습니다.
  - 기억해 둔 값이 아니라 실제 padding과 비교합니다.
  - 좁은 창이거나 폰 배치로 바뀐 직후에도 padding을 되돌립니다.
  - detach 때 되돌리던 처리를 뺐습니다.
- 기기 테스트: 태블릿 에뮬레이터 2560x1600, 3.126.0, Sonnet 서브에이전트, 보고서 `work/test/pad-tab/report.md`(로컬 전용). T0–T8 모두 통과. 작품은 52화짜리입니다.
  - 끝까지 스크롤했을 때 52화 행 아래 끝 1337, 띠 위 끝 1368. 마지막 행이 띠 위에 모두 보입니다. 스크린샷 `shots/T1-end2.png`, `T5-closed.png`는 직접 확인했습니다.
  - 다음 경우에도 같은 결과(1337 / 1368)입니다: 맨 위로 갔다가 다시 끝까지 스크롤, 플링, 북마크 스위치 켜기, ⋮ 시트를 닫은 뒤(스크롤 위치 유지, `padding removed` 없음), 전체 화면 왕복.
  - padding 로그는 한 번(`239 px`)만 남았고, 일시정지 상태 15초 동안 새 로그는 없었습니다(레이아웃 반복 없음).
  - FATAL, VerifyError, `AndroidRuntime`, `E/W LaftelPatches` 0건.
- 3.124.0 실기기(사용자 폰, 사전 릴리스 v1.5.0-dev.6을 Morphe Manager로 패치): 사용자가 확인했고 문제 없음(2026-12-25). 폰은 세로 배치라 padding 경로는 타지 않습니다. 세로 플레이어 이동 버튼 줄·북마크 줄이 이전과 같은지를 본 회귀 확인입니다.

## 5. 남은 것

- 미검증:
  - 댓글 창으로 창을 가렸을 때(⋮ 시트만 확인)
  - 3.124.0 태블릿(사용자 실기기는 폰이므로 태블릿 배치가 나오지 않음)
  - 화면 분할로 창 폭이 바뀔 때
- 관찰(원인 미확인): 전체 화면에서 돌아오면 에피소드 창이 맨 위로 돌아갑니다. 패치하지 않은 앱과 비교하지 않았습니다.
- 관찰: padding 239 px과 덤프로 잰 띠 높이 232 px이 7 px 다릅니다. 가림에는 영향이 없습니다(행 아래 끝과 띠 사이 31 px).
