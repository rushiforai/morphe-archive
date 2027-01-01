# 2026-12-24 오프닝/엔딩 스킵 버튼 작게·숨기기 (Opening and ending skip button) — 라프텔 3.124.0

- 요청: 플레이어의 "오프닝 스킵"/"엔딩 스킵" 버튼을 작게 만들거나 없애는 옵션.
- 범위: 앱 자체 버튼의 표시만 바꿉니다. 버튼이 하는 일과 앱의 자동스킵은 그대로입니다(AGENTS.md §8.1 해당 없음).
- 상태: 구현·빌드·기기 테스트 통과(§4).

## 1. 구조

JS (`work/3.124.0/hermes/bundle.hasm`, 로컬 전용):
- `NCFunction<SkipButton>`(hasm 1340903) 하나가 오프닝과 엔딩을 모두 그립니다. `ControllerToolTip`(hasm 1340644 부근)이 렌더링합니다.
- 라벨은 `"오프닝"` 또는 `"엔딩"` + `" "` + `useSkipWord(itemId, "스킵")`입니다. `useSkipWord`(hasm 1333362)는 기능 플래그 `LAFTEL_9777`이 켜진 특정 작품에서만 다른 단어를 돌려줍니다. 그래서 뒤 단어는 확인하지 않습니다.
- 보이고 사라지는 것은 opacity 애니메이션입니다(`skipButtonTsx1`, 100ms). `transform`은 쓰지 않습니다.
- `SkipCountdown`은 Cast 송신 화면의 별도 UI라 대상이 아닙니다.

네이티브 뷰 (근거: `work/test/viewtree-1/dumps/S8-activity.txt`(세로), `S10-activity.txt`(가로), 로컬 전용, density 2.0):

| 화면 | 버튼 (플레이어 기준 좌표) | 자식 |
|---|---|---|
| 세로 1080×608 | `859,442-1048,512` (189×70px) | 라벨 `TextView` 하나 |
| 가로 2340×1080 | `2119,806-2308,876` (189×70px) | 같음 |

- 버튼은 클릭 가능한 `ReactViewGroup`이고 자식이 라벨 하나뿐입니다.
- `LaftelPlayerView`의 부모가 JS 컨트롤도 함께 담고 있습니다. 그래서 창 전체가 아니라 그 부모 안에서만 찾습니다.
- 스킵 구간이 아니어도 컨트롤과 함께 마운트돼 있습니다(위 두 덤프).

## 2. 방법: 뷰 변환만 바꾼다

원리는 [2026-12-17-bottom-buttons.md §2](2026-12-17-bottom-buttons.md)와 같습니다.
- **작게(70%, 기본) / 더 작게(50%):** 오른쪽 아래를 기준으로 `scaleX`/`scaleY`를 줄입니다. 원래 레이아웃 영역 안에 남으므로 JS의 누름 판정(`measure`)과 어긋나지 않습니다.
  - 원래 버튼은 `pointerEvents: "box-none"`이라 테두리 안쪽 여백이 아니라 **라벨만** 터치를 받습니다(hasm 1341195, `TouchTargetHelper`의 BOX_NONE 처리). 이 영역도 같은 비율로 줄어듭니다: 원래 약 64×21dp, 70% 약 45×15dp, 50% 약 32×10dp (덤프로 계산, 탭으로는 미검증).
- **숨기기:** scale 0과 `INVISIBLE`을 함께 씁니다. 접근성 트리에서도 뺍니다. 둘 다 필요한 이유는 터치 탐색이 두 가지이기 때문입니다.
  - RN(`TouchTargetHelper.getChildPoint`)은 역행렬이 없는 자식을 건너뛰지만 visibility는 보지 않습니다.
  - react-native-gesture-handler(jadx `Od/f.java` `e()`, `D5/d.java` `i()`)는 보이지 않는 자식을 건너뛰지만 역행렬 실패를 무시합니다. 플레이어의 탭·두 번 탭·길게 누르기가 이쪽이라, scale 0만으로는 숨긴 라벨 자리가 탭을 삼킵니다(코드 리뷰에서 발견).
- RN이 뷰를 재활용할 때 transform과 pivot은 되돌리지만 `importantForAccessibility`는 되돌리지 않습니다(jadx `BaseViewManager.prepareToRecycleView`). 그래서 버튼이 떨어져 나가면 확장이 직접 되돌립니다.
- 알고 있는 버튼도 매 프레임 라벨을 다시 확인합니다. 재활용된 뷰가 다른 용도로 쓰이면 놓아줍니다.

## 3. 구성

| 파일 | 역할 |
|---|---|
| `patches/.../layout/skip/SkipButtonPatch.kt` | 사용자 패치 `Opening and ending skip button` (`default = true`). `playerOverlayPatch`, `patchSettingsPatch` 의존. 핑거프린트 없음 |
| `extensions/.../player/SkipButton.java` | 설정(`player.skip_button`, 0 원래 크기·1 작게·2 더 작게·3 숨기기, 기본 1), 플레이어별 감시자 |
| `extensions/.../player/PlayerOverlay.java` | 플레이어가 창에 붙고 떨어질 때 `SkipButton.install`/`uninstall` 호출 |
| `extensions/.../settings/PatchSettingsScreen.java` | "플레이어 버튼"의 "오프닝·엔딩 스킵 버튼" 행. 하단 버튼 행과 `modeRow`를 함께 씀. 바로 적용(재시작 없음) |

- 로그: `Skip button: found <폭>x<높이>`, 설정 저장 시 `Skip button = <mode>`.
- 새 버전에서 다시 확인할 것: 라벨 앞부분("오프닝 ", "엔딩 "), 버튼의 자식이 라벨 하나인지, 플레이어와 컨트롤이 같은 부모를 쓰는지.

## 4. 검증

- 빌드와 `patch.ps1 -Validate`(기본 활성 패치 13개) 통과. 기본으로 빠지는 패치는 `Moment trim buttons`, `Clone app`뿐입니다.
- 기기 테스트 skip-1 (2026-12-24): Sonnet 서브에이전트가 `emulator-5554`(1080×2340, density 372)에서 기본 활성 패치 13개를 적용한 빌드로 실행했습니다. 크래시, `VerifyError`, ANR은 없습니다. 시나리오는 `work/test/skip-1.md`, 증거는 `work/test/skip-1/`(로컬 전용)에 있습니다. `03-landscape`, `06-hidden`, `07-original`, `04b-ending-portrait`는 직접 열어 확인했습니다.
- 작품: '울려라! 유포니엄 2기' 5화. 오프닝 0:23, 엔딩 20:00 부근입니다.
  - 두 위치를 담은 북마크 파일: [OP•ED TEST.json](<../../test-data/OP•ED TEST.json>)

| 단계 | 결과 |
|---|---|
| 작게 (70%) | PASS. 원래 221×82px → 약 155×57px(세로·가로). 오른쪽 아래 모서리가 그대로이고 다른 컨트롤과 겹치지 않음. 탭하면 0:25 → 1:53으로 이동 |
| 엔딩 | PASS. "엔딩 스킵"이 약 135×57px. 탭하면 20:02 → 21:30으로 이동 |
| 더 작게 (50%) | PASS. 약 110×41px. 라벨 가운데를 탭하면 스킵됨 |
| 숨기기 | PASS. 세로·가로 모두 보이지 않음. 그 자리를 탭하면 컨트롤만 숨고, 두 번 탭하면 10초 이동(0:26.1 → 0:36.05) |
| 원래 크기 / 기본값 복원 | PASS. 앱을 다시 시작하지 않아도 바로 적용됨 |

- 관찰: 일시정지한 채 0:23 북마크로 이동하면 버튼이 바로 보이지 않고 약 2초 재생한 뒤 나타났습니다. 패치는 크기만 바꾸므로 앱의 opacity 동작으로 보이지만, 원본 앱과 비교하지 않았습니다(미검증).
- 하지 않은 것: 라벨 가장자리 탭, 태블릿, 실기기.
