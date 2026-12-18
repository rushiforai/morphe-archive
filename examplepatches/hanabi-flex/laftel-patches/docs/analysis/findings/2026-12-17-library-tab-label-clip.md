# 보관함 탭 라벨이 "보관"으로 잘림 (3.124.0)

- 날짜: 2026-12-17
- 관련 패치: `Library tab` (`layout/librarytab/LibraryTabPatch.kt`)
- 제보: 소니 엑스페리아 1 VIII, 개발자 옵션 최소 폭 432dp. 보관함 탭을 한 번 누르면 라벨이 "보관"까지만 보임.

## 1. 재현 (에뮬레이터)

- AVD 1080x2340. `adb shell wm density 400`으로 최소 폭 432dp(1080 × 160 / 400)를 맞췄습니다. 확인 후 `wm density reset`으로 원래 값(320)으로 되돌렸습니다.
- 설치: `emulator-apk.ps1 -Install`(work/out 13:33 빌드, 12개 패치 모두 포함). 패치 설정 기본값(루프 숨기기 ON, 보관함 탭 ON)이라 설정은 바꾸지 않았습니다.
- 결과:
  - 앱 시작 직후: "보관함" 전체가 보입니다.
  - 보관함 탭을 누르면 "보관"만 보이고, 다른 탭으로 옮긴 뒤에도 "보관"으로 남습니다.
  - 태그검색·스토어·홈 탭은 눌러도 잘리지 않습니다.
  - 기본 밀도(320, 최소 폭 540dp)에서는 재현되지 않습니다. 2026-12-15 테스트(`library-tab-run1/shots/02-library.png`)에서도 정상이었습니다.
- uiautomator bounds는 누르기 전후 모두 `[723,2232][788,2270]`(65 px)로 같습니다. 같은 글자 수의 "스토어"도 65 px입니다.
  - 상자 크기는 그대로인데 글자만 줄바꿈되어 "함"이 둘째 줄로 내려가 안 보이는 것으로 봅니다(추정).
  - `numberOfLines`가 없어 말줄임표 대신 줄바꿈됩니다.

## 2. 라벨 컴포넌트

- `NCFunction<TabItem>`(bundle.hasm 1398519)이 `{focused, text, onPress, icon}`을 받습니다. 호출부는 1768108(`NewObjectWithBufferLong r7, 10205, 113762`)입니다.
- 라벨은 `<Text style={[styles.text, focused ? styles.focusedText : styles.idleText]}>`입니다. Text에는 `numberOfLines`가 없습니다.
- 스타일(리터럴 버퍼 디코드):
  - `wrapper` {flex: 1, alignItems: "center"}
  - `block`(shape 7928) {alignItems: "center", paddingVertical: 4, flex: 1, justifyContent: "center", flexDirection: MQ(TABLET row / DEFAULT column), alignSelf: MQ}
  - `text`(shape 7929) {fontSize: MQ(TABLET 14 / DEFAULT 10), fontWeight: MQ(TABLET bold / DEFAULT normal), marginTop: 0}
  - `focusedText` / `idleText`(shape 3355) {color: PURPLE500 / foreground2, uni__dependencies: [0]}. **포커스는 색만 바꿉니다.**
- shape 7926/7928/7929는 번들에서 이 컴포넌트만 씁니다(각 1회).

## 3. 원인 (추정, 미검증)

- 탭을 누르면 색만 바뀐 Text가 다시 그려집니다. 이때 Android 텍스트 레이아웃이 처음에 잰 폭(소수점 아래가 잘린 값)으로 다시 만들어집니다. 글자 폭이 그보다 조금이라도 넓으면 줄바꿈됩니다.
- 밀도 2.5배(400dpi)에서 "보관함"의 폭이 정수 픽셀 경계에 걸리는 것으로 봅니다. 그래서 같은 3글자인 "스토어"는 괜찮습니다.
- 패치가 바꾼 것은 라벨 문자열뿐이고, 루트 이름 비교 3곳(L3–L5)은 모두 이미 "inbox"로 바꿨습니다. 라벨 문자열이 원래 앱에 없던 조합이라 드러난 RN 쪽 문제로 봅니다.
- 다른 밀도·글꼴 크기에서는 기존 탭 라벨도 같은 증상을 보일 수 있습니다(미검증).

## 4. 수정: 라벨을 탭 전체 폭으로 넓히고 가운데 정렬 (Library tab 편집 L6)

- 사용자 결정(2026-12-17): 라벨 상자를 탭 전체 폭으로 넓히고 글자를 가운데 정렬합니다. 라벨 문자열을 바꾸는 방법은 밀도마다 다시 깨질 수 있어 쓰지 않습니다.
- 위치: TabItem 스타일 팩토리(raw hasm `[@ 198]..[@ 330]`, abs 0x80d04b, 132 B). `styles.text`(shape 7929)를 만드는 구간입니다. 패턴은 번들에서 1회입니다.
- 원래 코드는 `require(deps[6]).MQ`를 네 번 불러 `fontSize`·`fontWeight` 중단점 객체를 만듭니다. MQ를 한 번만 읽어 `r11 = MQ.TABLET`, `r12 = MQ.DEFAULT`에 두고, 남는 바이트로 두 속성을 더합니다.
  - `alignSelf: {[MQ.TABLET]: "auto", [MQ.DEFAULT]: "stretch"}`: 휴대폰(세로 배치)에서는 Text가 `block`의 폭을 모두 씁니다. 태블릿(가로 배치)은 지금과 같습니다. `block`의 `alignSelf` 중단점 값과 같은 모양입니다.
  - `textAlign: "center"`: 중단점 없이 모든 레이아웃에 적용됩니다. 태블릿에서는 Text가 내용 폭이라 라벨이 줄바꿈될 때만 차이가 납니다.
  - `fontSize`(14/10)와 `fontWeight`(bold/normal)는 원래 값 그대로입니다. 남는 10바이트는 `Mov r9, r9` ×2, `LoadConstUndefined r9` ×2입니다.
- 문자열 ID: i38759 "alignSelf", i42927 "textAlign", i25410 "center", i36342 "stretch", i25431 "auto", i37959 "bold", i25334 "normal".
- 정적 검증: 번들 사본에 편집을 적용하고 footer SHA-1을 다시 계산했습니다. `hermesc -b -dump-bytecode -pretty=false`로 원본과 사본을 같은 방식으로 덤프해 비교했고, 이 함수의 한 구간(원본 28줄 → 31줄)만 달랐습니다.
- 버전마다 다시 도출할 것: shape 7929, 값 버퍼 113841, 문자열 ID 7개, 함수 안 레지스터 배치(r7 = deps, r8 = require, r1 = undefined).

## 5. 빌드·기기 확인 (2026-12-17, 직접 확인)

- `build.ps1` → `patch.ps1 -Include <12개 패치 전체> -Exclusive -Validate`: 12개 모두 적용, 겹침 오류 없음. `check_apk.py` 0 FAIL / 0 WARN.
- 에뮬레이터 사본을 `install -r`로 설치했습니다(데이터 유지). 로그: `Built patched bundle bundle-6e1bf321001eaccf.hbc`, `Loading patched bundle with [hide_loop, library_tab, speed_boost, tab_order]`. 새 편집으로 캐시 키가 바뀌어 번들을 다시 만들었습니다.
- 최소 폭 432dp(`wm density 400`):
  - 시작 직후, 보관함 탭을 누른 뒤, 다른 탭으로 옮긴 뒤 모두 "보관함" 전체가 보입니다.
  - uiautomator bounds가 탭마다 216 px 폭입니다(예: 보관함 `[648,2232][864,2270]`). 수정 전에는 글자 폭(65 px)이었습니다.
  - 라벨은 아이콘 아래 가운데에 그대로 있습니다(수정 전 스크린샷과 위치 같음).
- 기본 밀도(320)에서도 정상입니다. 확인 후 `wm density reset`(320)으로 되돌렸습니다.
- `FATAL`, `VerifyError`, `ReactNativeJS` 오류 0건.
- 미검증: 실기기(엑스페리아 1 VIII), 다크 테마, 태블릿(가로 배치, `alignSelf: auto`라 변화 없음이 기대값).
- 작은 화면 에뮬레이터(엑스페리아 XZ 컴팩트와 같은 720x1280, 밀도 320, 최소 폭 360dp, `emulator-5556`, 새로 설치):
  - 보관함 탭을 누른 뒤, 스토어 탭으로 옮긴 뒤 모두 "보관함" 전체가 보입니다. 라벨 상자는 탭마다 144 px(탭 전체 폭)입니다.
  - 로그아웃 상태에서 보관함 탭은 빈 시청 기록 화면("시청 기록이 아직 없어요.")을 보여 줍니다. 크래시 없이 열립니다. 이전의 "로그아웃 상태 미검증" 항목 중 화면이 열리는지는 확인됐습니다.
  - 첫 실행에 접근권한 안내("확인"), 알림 받기 안내("안 할게요"), 연말결산 이벤트 팝업(X)을 닫았고, "보관함이 MY로 전생했어요!" 말풍선이 보였습니다(원래 앱 동작).
  - `FATAL`, `VerifyError`, `ReactNativeJS` 오류 0건.
