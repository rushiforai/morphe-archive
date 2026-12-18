# 패치 설정 화면 + 런타임 번들 토글 (3.124.0)

- 날짜: 2026-12-15
- 대상: 라프텔 3.124.0 (4194491)
- 관련 패치: `Patch settings`(`misc/settings/`), `Hide Loop`(`layout/loop/`), 내부 `runtimeBundlePatch`(`shared/misc/bundle/`)

## 1. 목표

- 라프텔 설정 화면에 "패치 설정" 항목을 넣고, 패치 정보와 기능 스위치가 있는 화면을 엽니다.
- Hide Loop을 APK를 다시 패치하지 않고 켜고 끌 수 있게 합니다.
- 화면을 나갈 때 변경 사항이 있으면 재시작 여부를 묻습니다.

## 2. 설정 화면 진입점 (Hermes 정적 편집)

설정 화면은 전부 JS입니다. MY 탭 톱니바퀴가 `navigate("SettingScreen")`을 부릅니다 (bundle.hasm 1765264).
목록은 `NCFunction<SettingMenu>`이 만듭니다 (함수 #26140, abs 0x791491, 761 B, hasm 1275242). 각 줄은 `MenuItem {text, onPress}`이고, 숨은 개발자 메뉴는 없습니다.

"오픈소스 라이센스" 줄을 "패치 설정"으로 바꿉니다. 각 패턴은 번들에서 정확히 1회만 나옵니다.

**현재 (2026-12-16, §8.3):**

| 위치 | 원본 | 변경 |
|---|---|---|
| SettingMenu @42..@88 (abs 0x7914bb, 47 B) | `useClearCache()`(결과 미사용) + `useCallback(() => navigate("WebSoftwareLicenseScreen"))` (s15749, §8.2) | `require(454).default` → `Linking.openURL.bind(Linking, "NOTICE")`를 r18에 넣음. 남는 바이트는 죽은 r9에 `Mov`/`LoadConstUndefined` |
| SettingMenu 행 객체 (abs 0x79172e) | `NewObjectWithBufferLong r13, 5800, 213900` (값 `[s24285, null]`) | 값 버퍼 202544 (`[s24298, null]`) |
| 문자열 테이블 s24298 항목 (abs 0xd07b8) | 길이 11 | 길이 5 |
| s24298 저장소 (abs 0x33fade, UTF-16, 공유 없음) | "스펙 URL 덮어쓰기" | "패치 설정" + 원래 꼬리 |
| deepLinkConfig `Screen.MyShorts` 키 (0x4d7d56) | `GetById r8, r7, 15, "MyShorts"` | `LoadConstString r8, s15749` + `LoadConstUndefined r0`: `inventory/shorts`가 라이선스 화면을 연다 |

**이전 (2026-12-15 ~ 16, 폐기):** s24285 항목 길이 9 → 5, 저장소를 "패치 설정"으로 덮음. 라이선스 화면 헤더도 같은 리터럴이라 "패치 설정"으로 보였다. 아래 "알려진 부작용"은 이 방식에 대한 기록이다.

근거와 설계 메모:

- **모듈 454 = RN `Linking`:**
  - 함수 461(hasm 343114)이 `exports.default = new Linking()`이고, `__d(..., 454, ...)`로 등록됩니다 (raw hasm 286976).
  - react-native 인덱스(모듈 8)의 `get Linking`이 dep[64] = 454를 씁니다.
  - Linking은 모듈 455/456 = `TurboModuleRegistry.get("IntentAndroid")`를 씁니다.
- **인자 개수:** `Linking.openURL(url)`은 `_validateURL` 뒤에 `NativeIntentAndroid.openURL(url)`을 인자 1개로 부릅니다 (hasm 728140-728154). 그래서 Pressable 이벤트 인자는 버려지고 TurboModule 인자 개수 검사도 통과합니다.
  - `nativeModuleProxy`로 접근하는 방식은 bridgeless에서 TurboModule이 없어 렌더마다 throw하므로 기각했습니다.
- **"NOTICE" 마커:** 기존 문자열 "NOTICE"(s31338)를 씁니다. 번들의 다른 사용처는 `.type` 비교뿐이라 URL로 쓰이지 않습니다.
- **캐시 슬롯:** SettingMenu의 read cache는 15칸입니다. 슬롯 1("useClearCache")과 슬롯 2("useCallback")는 이 창 안에서만 쓰여서 "openURL"과 "bind"에 재사용했습니다. 슬롯 14는 원래 "default"입니다.
- **훅 순서:** `useClearCache`/`useCallback`이 매 렌더마다 똑같이 빠지므로 일관적입니다. `useClearCache`에 렌더 부작용이 없다는 점은 추정입니다 (미검증).
- **알려진 부작용 (이전 방식, 해소됨):** WebSoftwareLicense 화면 헤더도 같은 리터럴(s24285)을 써서 "패치 설정"으로 보입니다. 하지만 이 화면으로 가는 유일한 경로(클로저 #38559)가 이제 참조되지 않습니다. 딥링크 경로는 확인하지 않았습니다 (미검증).
- **사본 검증:** hermesc `-dump-bytecode`로 다시 덤프했고, 원본과 비교하면 SettingMenu 창과 s24285 줄만 다릅니다. hermes.py 검사(길이, footer 등)를 모두 통과했습니다.

## 3. 네이티브 훅

- **`IntentModule.openURL(String, Promise)` index 0** (`Lcom/facebook/react/modules/intent/IntentModule;`, jadx IntentModule.java:214):
  - `PatchSettings.isEntryUrl(url)`이 참이면 Activity를 구해 `PatchSettings.open(Activity)`를 부르고, `promise.resolve(Boolean.TRUE)` 뒤 `return-void`합니다.
  - Activity는 `BaseJavaModule.getReactApplicationContext()` → `ReactContext.getCurrentActivity()`로 얻습니다.
  - 이 훅은 네이티브 모듈 스레드에서 실행되므로 UI 작업은 메인 스레드로 넘깁니다.
- **`ExpoReactHostFactory$ExpoReactHostDelegate.getJsBundleLoader()` index 0:**
  - `RuntimeBundle.getPatchedBundlePath()`가 경로를 돌려주면 `JSBundleLoader.createFileLoader(path, "assets://index.android.bundle", true)`를 반환합니다 (정적 메서드가 dex에 있음을 확인했습니다).
  - source URL을 `assets://`로 두어야 JS의 번들 이미지 해석이 원래대로 됩니다. 인자 1개짜리 `createFileLoader`는 source URL이 파일 경로가 되어 이미지가 깨집니다.

## 4. 런타임 번들 (Hide Loop 토글)

- APK의 `assets/index.android.bundle`에는 Hide Loop 편집을 넣지 않습니다. 설정 줄 편집만 정적으로 들어갑니다.
- 패치 시점(`registerRuntimeBundleEdits`):
  - Hide Loop 패턴의 오프셋을 찾습니다(처음 3개였고, 2026-12-16에 H3를 지워 2개입니다). 각 패턴이 1회만 나오는지, 다른 편집과 겹치지 않는지 확인합니다.
  - 결과를 `RuntimeBundle.getSpec()` stub에 `returnEarly`로 굽습니다. 형식은 `group|offset|원본hex|교체hex`, 한 줄에 하나입니다.
  - smali 리터럴이므로 줄바꿈은 `\n` 이스케이프로 씁니다.
- 앱 시작 시(`RuntimeBundle.prepare`):
  - SharedPreferences `laftel_patches`의 `toggle.hide_loop`(기본 ON)가 켜져 있으면 패치된 사본을 만듭니다. 위치는 `noBackupFilesDir/laftel-patches/bundle-<key>.hbc`입니다.
  - 사본을 만들 때:
    - 원본 바이트를 확인한 뒤 씁니다.
    - SHA-1 footer를 다시 계산합니다.
    - 임시 파일에 쓰고 fsync한 다음 rename합니다. mmap 중일 수 있는 파일은 다시 쓰지 않습니다.
  - 캐시 키는 spec, 켜진 그룹, asset footer와 길이, versionCode, lastUpdateTime의 SHA-1입니다. 캐시 사본이 있어도 교체 바이트를 매번 다시 확인합니다.
  - 오류가 나거나 토글이 모두 꺼져 있으면 null을 반환해 내장 번들로 실행하고, 남은 사본(약 13 MB)을 지웁니다.
  - 크래시 가드:
    - 패치된 사본으로 시작할 때마다 카운터를 1 올리고, 첫 Activity resume 뒤 3초가 지나면 0으로 되돌립니다.
    - 연속 3회 그 지점에 닿지 못하면 다음 시작 한 번만 내장 번들로 실행하고 카운터를 0으로 되돌립니다. 그다음 시작에서 다시 시도합니다.
    - 첫 구현은 가드가 영구히 걸렸습니다(10초 안에 앱을 세 번 닫기만 해도 해당). patch-reviewer가 지적해 고쳤습니다.
- CodePush 고정(`codePushPinPatch`)은 그대로 유지합니다. OTA 번들이 들어오면 오프셋이 무효가 되기 때문입니다.
- 에뮬레이터 측정: 첫 시작에 `Built patched bundle ... in 136 ms`, 이후 시작에는 캐시를 씁니다.

## 5. 화면 (확장, 네이티브 Dialog)

- MainActivity 위에 전체 화면 `android.app.Dialog`를 띄웁니다. 매니페스트는 바꾸지 않습니다.
- edge-to-edge이며, 시스템 바 inset은 패딩으로 처리합니다.
- 테마:
  - 앱의 테마 선택은 MMKV("COLOR_SCHEME")에 있어서 읽지 않습니다.
  - 대신 현재 상태 바 아이콘 스타일로 라이트/다크를 판단합니다. 판단할 수 없으면 시스템 uiMode를 씁니다.
- 폰트는 `res/font/pretendard_{regular,bold}`를 `getIdentifier`로 찾습니다 (API 26+).
- 나가기 동작:
  - 이번 방문의 시작 값과 현재 값이 다르면 "앱을 다시 시작할까요?"를 띄웁니다.
  - "지금 재시작"은 CodePush `restartApp`과 같은 방식입니다: launch intent + NEW_TASK|CLEAR_TASK|CLEAR_TOP, `finishAffinity`, `exit(0)`.
- "오픈소스 라이센스" 행은 화면의 "정보" 섹션으로 옮겼습니다. 처음에는 웹 링크(`POLICY_SOFTEWARE_LICENSE_LINK`, s5867)를 외부 브라우저로 열어 404가 났고(§8.1), 지금은 앱 라이선스 화면을 `laftel://inventory/shorts`로 엽니다(§8.3).

## 6. 버전 변경 시 다시 도출할 것

- SettingMenu 창 바이트, 모듈 id 454, 문자열 id(s31338, "openURL" 29640, "bind" 72, "default" 100), 캐시 슬롯
- 설정 행 값 버퍼(213900 → 202544), 기증 문자열 s24298(관리자 화면 전용인지 다시 확인), 그 문자열 테이블 항목과 저장소
- 라이선스 라우트 이름 문자열 s15749 `WebSoftwareLicenseScreen`, deepLinkConfig `Screen.MyShorts` 키 읽기 위치와 캐시 슬롯
- Hide Loop 패턴 2개(H1, H2. `hide-loop.md`). 삭제된 H3를 되살리지 않는다(§8.3)

## 7. 기기 검증 (2026-12-15, Codex CLI gpt-6.1-terra로 수행)

- **환경:** AVD sdk_gphone64_x86_64, Android 16 / API 36. 로그인된 상태에서 테스트했습니다. 에뮬레이터용 사본(extractNativeLibs=true, 임시 키 서명)을 `adb install -r`로 설치해 데이터를 유지했습니다.
- **1차 (리뷰 수정 전 빌드): PASS 11 / NOT TESTED 1**
  - 설정의 "패치 설정" 줄과 화면 내용(버전, 적용된 패치 2개, 안내)이 정상입니다.
  - 뒤로 가기: 시스템 뒤로와 헤더 화살표 모두 동작합니다.
  - 팝업: 변경하지 않았거나 토글을 원래대로 되돌린 경우에는 뜨지 않습니다. 변경했으면 "앱을 다시 시작할까요?"가 뜹니다.
  - "나중에": 같은 pid가 유지되고 루프는 계속 숨겨져 있습니다. 다시 열면 보라색 안내가 보입니다.
  - OFF로 콜드 스타트하면 루프 탭이 보이고 `No runtime bundle edits enabled` 로그가 남습니다.
  - "지금 재시작"하면 새 pid로 뜨고 `Using cached patched bundle`, `Loading patched bundle with [hide_loop]` 로그가 남으며 루프 탭이 없습니다.
  - 다크 테마가 정상이며, 원래 테마 설정으로 되돌렸습니다.
  - 회귀: 문제 해결, 버전 정보, 홈 스크롤이 정상입니다. FATAL, VerifyError, ReactNativeJS 오류는 0건입니다.
- **2차 (리뷰 수정 후 빌드): PASS 5 / NOT TESTED 1**
  - 정상 시작 4회 모두 패치 번들로 시작했고, 가드에 걸리지 않았습니다.
  - 1초 만에 종료하기를 3회 반복하자 다음 시작 한 번만 원본 번들로 떴습니다(루프 탭 보임, 화면에 재시도 안내 표시). 그다음 시작에서 다시 패치 번들로 떴습니다.
  - 토글을 바꿨다가 되돌리고 나가면 팝업이 뜨지 않습니다. 헤더 뒤로 가기도 정상입니다.
- **라이선스 링크:**
  - Chrome이 열리고 `ActivityTaskManager START dat=https://policy.laftel.net/...`가 남았습니다. 시스템이 경로를 줄여 기록하므로 전체 URL은 로그로 확인할 수 없습니다.
  - 대신 패치된 APK의 확장 dex(classes5.dex)에 `https://policy.laftel.net/software-license/` 문자열이 있음을 확인했습니다.
- **미검증:**
  - 실제 기기(arm64)에서는 테스트하지 않았습니다.
  - 진행 중인 다운로드가 있을 때 재시작하는 경우를 테스트하지 않았습니다.
  - WebSoftwareLicense 화면으로 가는 딥링크 경로를 확인하지 않았습니다.

## 8. 알려진 결함과 수정 (§8.1은 §8.3에서 수정됨)

### 8.1 "오픈소스 라이센스" 링크가 라프텔 웹 404 페이지를 연다 (2026-12-16, 사용자 발견, §8.3에서 수정)
- **재현:** 설정 → 패치 설정 → "오픈소스 라이센스"를 누른다.
- **기대:** 라프텔 앱이 원래 "오픈소스 라이센스" 행에서 보여 주던 소프트웨어 라이선스 페이지가 열린다.
- **실제:** 외부 브라우저가 열리고 라프텔 웹의 404 페이지가 뜬다.
- **관련 코드:**
  - `PatchSettingsScreen.java:61`: `LICENSE_URL = "https://policy.laftel.net/software-license/"`.
  - `PatchSettingsScreen.java:453`: `linkRow("오픈소스 라이센스", () -> openUrl(LICENSE_URL))`.
  - `openUrl`은 `ACTION_VIEW` + `CATEGORY_BROWSABLE` 인텐트로 외부 브라우저를 연다.
- **원인 (2026-12-16 확인):** 라이선스 페이지는 앱 안 WebView 전용이다. 외부 브라우저에서 열면 페이지 스스로 `/404`로 이동한다. URL은 맞다.
  - **URL은 순정과 같다.** 순정 번들 문자열 s5867이 `https://policy.laftel.net/software-license/`(끝 `/` 포함)이다(`hermes.py strings`). 이 값은 설정 객체 `POLICY_SOFTEWARE_LICENSE_LINK`(i46929, 철자 그대로)에 들어간다(`bundle.hasm` 380853–380858행).
  - **순정 앱은 앱 안 WebView로 연다.** `WebViewSoftwareLicenseScreen`(`bundle.hasm` 1347764–1347823행)은 `LaftelWebView`를 그린다. `source`에 `POLICY_SOFTEWARE_LICENSE_LINK`를 넣고, `ref`와 `useCallback` 콜백(메시지 처리로 추정)을 함께 넘긴다. 앱 번들에는 `READY`(s10523), `SEND_LICENSES`(s14292), `META_INFO`(s11519) 문자열이 있다. 앱이 오픈소스 라이선스 목록을 WebView로 보내는 것으로 보인다. 보내는 코드 자체는 상수 버퍼 안에 있어 추적하지 못했다(미검증).
  - **서버 응답은 정상이다.** `/software-license/`는 HTTP 200이다(끝 `/`가 없으면 308로 `/`가 붙은 주소로 보낸다). 본문은 내용이 빈 Next.js 껍데기이고, 화면은 클라이언트 JS가 그린다.
  - **페이지가 404로 보내는 조건**(공개 JS, 2026-12-16 조회):
    - `pages/software-license-218fc6a306ebd7c1.js`: 환경이 `"web"`이면 `router.push("/404")`. 그 밖의 경우에는 부모에게 `{type:"READY"}`를 보내고 `SEND_LICENSES`(라이선스 목록)와 `META_INFO`(앱 버전 등) 메시지를 기다린다.
    - 환경 판정(`_app-7d91061412d6a05a.js`, 모듈 1): `typeof window.ReactNativeWebView == "object"`이면 `"webview"`, 아니면 `"web"`.
    - 외부 브라우저에는 `ReactNativeWebView`가 없으므로 항상 404로 간다.
  - **배제한 후보:** URL 끝 `/`(순정과 같다), 페이지 삭제(200 응답, 페이지 청크 존재).
  - **§7 기기 검증에서 놓친 이유:** Chrome이 열리고 `START dat=https://policy.laftel.net/...` 로그가 남는 것만 확인했다. 페이지 내용은 확인하지 않았다.
- **고칠 방향 (미착수, 정할 것):**
  - (a) 앱의 원래 라이선스 화면으로 이동시킨다. 분석 결과는 §8.2에 있다.
  - (b) 행을 없애거나 문구를 바꿔 외부 페이지 링크를 빼는 가장 단순한 처리.
  - (c) 확장에서 WebView를 직접 띄워 `SEND_LICENSES`를 흉내 낸다. 라이선스 데이터가 JS 번들 안에 있어 가져오기 어렵다(비추천).

### 8.2 (a) 앱 라이선스 화면으로 이동: 구현 가능성 (2026-12-16 정적 분석)
Claude 워크플로 `wf_ba2be84b-fa0`(분석 4관점 + 관점별 반박 검증)로 분석했다. 핵심 근거는 직접 다시 확인했다. 기기에서는 확인하지 않았다(미검증).

**결론:** 화면 쪽은 준비돼 있다. 막히는 곳은 "네이티브 Dialog에서 JS 화면 이동을 일으키는 방법"이다. 기존 경로는 없고, Hermes 번들을 더 고쳐야 한다. 가능한 길은 두 가지다(아래 경로 A, 경로 B). 어느 쪽이든 제목 문제(아래)를 함께 고쳐야 한다.

**1) 화면은 단독으로 동작한다(정적 근거).**
- **라우트 이름은 `"WebSoftwareLicenseScreen"`(s15749)이다.** §2에 처음 적었던 `"WebSoftwareLicense"`는 틀렸다(고쳐 둠). hasm이 문자열을 17자로 잘라 보여 줘서 생긴 오해다.
  - 원래 설정 행 콜백(클로저 #38559, hasm 1715927–1715934)은 `navigate(s15749)`이다(raw hasm 1648658 `LoadConstString 1, 15749`).
  - i27726 `"WebSoftwareLicense"`는 `Screen` 이름 표(hasm 504104)의 키일 뿐이다.
- **등록:** `NCFunction<MainStackNavigator>`(hasm 967337)의 자식 39번(hasm 967896)이다. 조건 없이 `Stack.Screen {name, component}`로 등록되며, options는 없다. RootTab과 같은 MainStack 안이라 탭 화면에서 `navigate`하면 닿는다.
- **파라미터:** 없다. `WebViewSoftwareLicenseScreen`(hasm 1347764)은 props도 route도 읽지 않는다.
- **메시지 처리**(onMessage, hasm 1750523–1750575): 페이지가 `READY`를 보내면 `META_INFO {appVersion, bundleId}`와 `SEND_LICENSES`를 보낸다. `SEND_LICENSES`의 데이터는 모듈 5242(hasm 582028)에 들어 있는 113개 항목의 라이선스 객체다. 페이지 껍데기는 policy.laftel.net에서 받으므로 네트워크가 필요하다.
- **헤더:** `useWebSoftwareLicenseSetup`(hasm 1347826)이 `useCommonNavigationOptions({commonHeaderTitle: s24285, commonHeaderRight: 닫기(navigation.pop), headerBackVisible: false})`로 정한다. 제목이 s24285이다.

**2) 기존 경로로는 이동시킬 수 없다.**
- **딥링크:** `deepLinkConfig`(hasm 510148–510522)의 screens에 이 화면이 없다. screens가 정의돼 있으면 react-navigation의 `getStateFromPath`(hasm 974163)는 경로 조각을 화면 이름으로 쓰는 폴백을 타지 않는다. 그래서 `laftel://...`이나 `https://laftel.net/...` 중 어떤 URL로도 열 수 없다.
  - 매니페스트: MainActivity(singleTask)에 https(laftel.net 등), `laftel:`, 카카오 스킴 필터가 있다.
  - `MainActivity.onNewIntent`는 표준 구현이다.
- **화면 이름으로 이동하는 리스너도 없다.** 네이티브 이벤트 리스너를 살펴봤다: url, FCM messaging_*, AppsFlyer, laftelPipTransition, hardwareBackPress 등. 화면 이름을 받아 `navigate`하는 것은 없었다. 푸시, AppsFlyer, WebView `OPEN_URL`은 모두 URL로 바꿔 같은 linking 설정을 거친다.
- **같은 길이 제약에 걸리는 방법:** 설정 행 편집 창(47 B)은 이미 꽉 찼다. `openURL("NOTICE")` 결과에 `navigate`를 이어 붙이거나 클로저 #38559 본문(25 B)을 재활용하는 방법은 들어가지 않는다(필요량 약 75 B 이상).

**3) 가능한 경로**

| | 경로 A: 딥링크 항목 하나를 대체 | 경로 B: 원래 행을 되살리고 Dialog를 덮어 띄움 |
|---|---|---|
| 번들 편집 | `deepLinkConfig`의 기존 항목 하나(예: `GetById … "SamsungTvActivate"`, hasm 510448, 6 B)를 이 화면 키로 바꾼다. `LoadConstString`(4 B)과 죽은 레지스터에 `LoadConstUndefined`(2 B)를 쓴다 | 설정 행 편집 창(§2 첫 줄)을 되돌려 행이 다시 `navigate("WebSoftwareLicenseScreen")`을 부르게 한다 |
| 네이티브 | 라이선스 행을 누르면 Dialog를 닫고 `DeviceEventManagerModule.emitNewIntentReceived(Uri.parse("laftel://<그 경로>"))`로 JS에 `url` 이벤트를 보낸다(jadx DeviceEventManagerModule.java:59) | `RNCWebViewManager.setNewSource(…, ReadableMap)`(jadx RNCWebViewManager.java:925)를 훅한다. `uri`가 라이선스 URL이면 패치 설정 Dialog를 띄운다. Dialog의 라이선스 행은 Dialog만 닫아 뒤의 라이선스 화면을 보여 준다. 닫기·뒤로는 Dialog를 닫고 `emitHardwareBackPressed()`로 화면을 뺀다 |
| 잃는 것 | 대체한 딥링크 하나(패치가 켜진 동안 그 경로가 라이선스 화면으로 감). 어떤 항목을 포기할지 정해야 한다 | 없음. IntentModule 훅과 "NOTICE" 마커가 필요 없어진다 |
| 위험 | 앱 시작 때 실행되는 모듈 초기화 코드를 고친다(RuntimeBundle 크래시 가드 안에 넣는 편이 안전). 대기 딥링크 처리(`handleLateDeepLink` 등)와 어떻게 얽히는지 미검증. 대체 경로 문자열(예: "samsungtv")은 미해독 | 패치 설정을 열 때마다 라이선스 화면이 잠깐 보이고 policy.laftel.net을 불러온다. Fabric이 `setNewSource`를 다시 부를 수 있어 중복 방지 가드가 필요하다. `setNewSource`는 bridge synthetic 오버로드가 하나 더 있어 핑거프린트를 구분해야 한다(검증 단계에서 확인). 다른 BackHandler가 뒤로 이벤트를 가져갈 수 있다 |

**3-1) 경로 A에서 포기할 딥링크 후보** (Claude 워크플로 `wf_566e33c5-846`: deepLinkConfig 전체 해독 → 항목별 비용 평가 → 하위 후보 반박 검증. 핵심은 직접 재확인)
- **해독 결과:** `deepLinkConfig = {screens: {MainStack: {initialRouteName: "RootTab", screens: {…}}}}`.
  - prefixes는 23개다: `laftel://`, `https://laftel.net`, `https://www.laftel.net`, `https://laftel.go.link`, store·dev·qa·feature 호스트들.
  - 라이선스 화면은 MainStack에만 등록돼 있다. 그래서 대체할 수 있는 항목은 **MainStack 바로 아래의, 자식 없는 leaf**뿐이다. RootTab 아래 탭 스택에 중첩된 항목(테마, LegacyEvent, finder, MY, 쇼츠 피드, 커뮤니티, Auth 등)은 쓸 수 없다.
- **제외한 항목:**
  - 범위 밖: `membership`, `inventory/purchased`, `store`.
  - 핵심 기능: `player/…`, `item/…`, `live/…`(앱이 공유 URL을 만듦), `events/:eventId`(앱이 공유 URL을 만듦), `recap/…`(진행 중인 연말 결산과 공유 링크).
  - 대체 진입로 없음: `activate`(TV 로그인 코드 입력의 사실상 유일한 진입로).

| 순위 | 항목 (경로) | 잃는 것 | 앱 안 진입 | 키 위치 | 검증 |
|---|---|---|---|---|---|
| 1 | `Screen.Level` (`level`) | 외부 `laftel://level`·`laftel.net/level` 링크(등급 안내, 사용 빈도 미검증) | MY 메뉴(hasm 1765580)와 알림함 '등급' 알림(hasm 2182341)이 모두 `navigate("LevelScreen")`이라 영향 없음 | hasm 510287 `GetById r8, r7, 26, "Level"`, 바이트 `45 08 07 1a 7f 62`, 번들 1회(0x4d7ed6) | 반박 검증 통과, 직접 재확인 |
| 2 | `Screen.MyShorts` (`inventory/shorts`) | 외부 '내 쇼츠' 링크. 3.124.0에서 새로 생긴 경로이고 앱이 이 경로를 만들지 않음 | MY 메뉴 `navigate("MyShortsScreen")`(hasm 1766170) | hasm 510217, `45 08 07 0f d2 6f`, 1회(0x4d7d56) | 반박 검증 통과 |
| 3 | `Screen.SamsungTvActivate` (`samsungtv`) | 삼성 TV 앱 QR·안내 링크로 코드 입력 화면을 바로 여는 기능(같은 화면은 `activate`로 남고 코드를 손으로 입력할 수 있음) | 없음(리다이렉트 전용 화면) | hasm 510448 `GetById r8, r7, 41, …` | 평가만 함(반박 검증 안 함) |
| 4 | `Screen.Premiere` (`premiere`) | 프리미어 홍보 푸시·웹 링크(시즌성) | 배너·목록·알림·푸시가 모두 `navigate("PremiereScreen")` | hasm 510454 | 평가만 함 |
| 5 | `Screen.DailyAnimation` (`daily`) | `laftel.net/daily`(요일별 신작 웹 페이지) 링크. 웹·배너에서 자주 링크될 수 있어 잘못 열리는 것이 눈에 띔 | '더보기' `navigate("DailyAnimationScreen")`(hasm 1759439) | hasm 510281, `45 08 07 19 11 b3`, 1회 | 반박 검증 뒤 비용 상향 |

- **교체 방법(1~5 공통, 추정):** `GetById r8, r7, <캐시>, "<키>"`(6 B)를 `LoadConstString r8, 15749`(4 B) + `LoadConstUndefined r0`(2 B)로 바꾼다.
  - r8은 바로 다음 `DefineOwnByVal r6, r7, r8`의 키로만 쓰인다.
  - r7은 다음 줄에서 덮인다.
  - r0은 이 함수에서 처음부터 끝까지 undefined라 다시 써도 아무 일이 없다.
  - 교체 뒤 라우트는 `loginRequirementOf` 표에 없어 `"public"`이 되므로 로그인 확인에 걸리지 않는다.
- **https 링크 참고:** 재서명 APK는 https App Link 검증(autoVerify)을 통과하지 못할 것으로 보인다. 그렇다면 외부 https 링크는 원래도 브라우저로 가고, 앱 안으로 오는 것은 주로 `laftel://` 링크와 앱 내부 openUrl 변환이다(추정).
- **권장:** 1순위 `level`이다. 잃는 것이 가장 적고, 앱 안 진입은 모두 라우트 이름으로 직접 이동하며, 3.123.0에도 같은 모양이 있다(hasm 506643, 캐시 19).

**4) 제목 문제와 그 해결책**
- s24285는 명령어에서 직접 쓰이지 않는다. 값 버퍼 213900 하나를 두 곳이 함께 읽는다(Hermes가 같은 리터럴을 합침): 설정 행(`SettingMenu`, hasm 1275382, 모양 5800 `{text, onPress}`)과 라이선스 헤더(hasm 1347840). 그래서 s24285를 고치면 둘 다 바뀐다. 다른 설정 행들도 같은 구조다.
- 해결책(같은 길이 3곳):
  - 설정 행 명령어의 값 버퍼 오프셋(abs 0x79172e, 1회 출현)을 기증 문자열 s24298 `"스펙 URL 덮어쓰기"`의 버퍼 202544(`[s24298, null]`)로 바꾼다.
  - s24298 표 항목의 길이를 11에서 5로 바꾼다.
  - s24298 저장소 앞 10바이트를 "패치 설정"(UTF-16)으로 덮는다. 꼬리는 그대로 둔다. 검증 단계에서 원래 제안의 교체 바이트 길이가 틀린 것이 확인됐으므로 다시 만들어야 한다.
  - s24285 편집 2곳은 되돌린다.
- s24298은 다른 문자열과 저장소를 공유하지 않고, 쓰는 곳은 관리자 화면 하나(`StoreSkeletonConfigSection`)뿐이다. 그 화면은 `IS_STAGING_OR_DEV`(`BUILD_ENV === "staging"`) 뒤에 있다. 스토어 빌드에서 숨겨진다는 점은 미검증이다.
- 오프셋만 바꿔도 안전하다는 점(Hermes 숨은 클래스가 모양만으로 정해진다는 전제)은 추정이다. 기기 확인이 필요하다.

**5) 버전 변경 때:** 문자열 id, 버퍼 오프셋, 모양 id가 모두 빌드마다 다르다(3.123.0: s15662 `WebSoftwareLicenseScreen`, s24217 `스펙 URL 덮어쓰기`). 패턴은 매 버전 다시 도출한다.

### 8.3 경로 A 구현: `inventory/shorts` 사용 (2026-12-16)

사용자 요청으로 §8.2의 2순위 후보 `inventory/shorts`를 써서 임시로 구현했다.

**바뀐 것**
- `PatchSettingsPatch.kt`의 `SETTINGS_ROW_PATTERNS`. 정적 편집이며 Patch settings를 적용하면 항상 들어간다.
  - **설정 행 제목:** SettingMenu 행 객체의 값 버퍼를 213900에서 202544(`[s24298, null]`)로 바꿨다(abs 0x79172e). s24298의 길이를 11에서 5로 줄이고, 저장소 앞 10바이트에 "패치 설정"을 썼다. s24285("오픈소스 라이센스") 편집 2곳은 되돌렸다. 라이선스 화면 헤더는 다시 "오픈소스 라이센스"로 나온다.
  - **딥링크:** deepLinkConfig의 `GetById r8, r7, 15, "MyShorts"`(0x4d7d56)를 `LoadConstString r8, s15749` + `LoadConstUndefined r0`으로 바꿨다.
  - 패치된 번들을 `hermesc -b -dump-bytecode`로 디스어셈블해 순정과 비교했다. 차이는 의도한 명령어 3곳과 문자열 2곳뿐이다.
- `PatchSettingsScreen.java`: 라이선스 행이 `openLicenses()`를 부른다.
  - 화면을 닫는다. 설정을 바꿨다면 재시작 확인을 먼저 묻고, 확인 창을 취소하면 요청도 취소한다.
  - 닫힌 뒤 `laftel://inventory/shorts`를 `setPackage(앱)` ACTION_VIEW로 연다.
  - MainActivity가 singleTask라 RN에는 Linking `url` 이벤트로 들어간다.
- `HideLoopPatch.kt`: 런타임 편집 H3(MyShorts 딥링크 항목 삭제)를 지웠다. 이유는 아래 결함 참고.

**처음 테스트에서 실패한 원인 (lic-1)**
- Hide Loop의 H3가 앱 시작 때 같은 deepLinkConfig 항목을 지웠다. 그래서 라이선스로 돌린 항목도 함께 사라졌다.
- 그 결과 라이선스 행은 설정으로만 돌아왔고, `laftel://inventory/shorts`는 아무 동작도 하지 않았다.
- 대조 확인: 같은 빌드에서 `laftel://inventory/history`와 `laftel://level`은 정상으로 열렸다.
- §8.2의 후보 분석은 순정 번들만 봤기 때문에 우리 패치의 런타임 편집과 겹치는 것을 놓쳤다.
- Hide Loop는 Patch settings에 의존하므로, 이 정적 편집은 Hide Loop와 항상 함께 들어간다. 따라서 H3 없이도 이 경로는 MyShorts를 열지 않는다.
- 이 문제 때문에 다른 후보를 고를 때도 우리 런타임 편집(Hide Loop, Library tab, Tab order)과 겹치는지 확인해야 한다.

**기기 검증 (lic-2, Codex gpt-6.1-terra, `work/test/lic-2/`, 주요 스크린샷 직접 확인)**

| 단계 | 결과 |
|---|---|
| T0 설정 목록 | "패치 설정" 행이 보임 |
| T1 패치 설정 화면 | "정보" 섹션에 "오픈소스 라이센스" 행이 있음 |
| T2 라이선스 행 | 앱 안 라이선스 화면이 열림(헤더 "오픈소스 라이센스", 닫기 X, 라이브러리 목록과 라이선스 본문). 외부 브라우저도 404도 없음 |
| T3 닫기 X | 설정으로 돌아옴 |
| T4 다시 열기, 시스템 뒤로 | 같은 헤더가 나오고, 뒤로 가면 설정으로 돌아옴 |
| T5 MY 탭 | Hide Loop가 켜져 있어 쇼츠·루프 항목이 없음(의도대로) |
| T6 `laftel://inventory/shorts` | 라이선스 화면이 열림(감수하기로 한 부작용) |
| T7 로그 | `Patch settings: opened laftel://inventory/shorts` 2회. FATAL, ReactNativeJS, VerifyError, ANR 없음 |

**기기 검증: 루프 숨기기 OFF와 재시작 확인 창 (lic-3, `work/test/lic-3/`, 주요 스크린샷 직접 확인)**

| 단계 | 결과 |
|---|---|
| T1 스위치 OFF 후 라이선스 행 | 재시작 확인 창이 뜸. "나중에"를 누르니 라이선스 화면이 열림. 로그 `restart postponed` 다음 `opened laftel://inventory/shorts` |
| T2 콜드 스타트로 OFF 적용 | 하단 탭이 홈·태그검색·스토어·루프·MY. `Loading patched bundle with [speed_boost, tab_order]`(hide_loop 없음) |
| T3 OFF 상태에서 라이선스 행 | 확인 창 없이 라이선스 화면이 열림. 본문은 몇 초 늦게 나타남 |
| T4 MY 나의 보관함 "루프" 항목 | 원래 화면("루프", "저장된 루프가 아직 없어요.")이 열림. 라이선스 화면이 아님 |
| T5 루프 탭 | 클립 피드가 정상으로 나옴 |
| T6 `laftel://inventory/shorts` | 라이선스 화면이 열림(감수하기로 한 부작용) |
| T7 스위치 ON 후 라이선스 행 | 재시작 확인 창에서 "지금 재시작"을 누르니 앱이 스스로 재시작함(`Restarting the app to apply patch settings`). 재시작 뒤 라이선스 화면은 열리지 않음(의도대로). 하단 탭이 보관함으로 돌아옴 |
| T8 설정 원복 | 루프 숨기기 ON, 보관함 탭 ON(시작 상태와 같음) |
| T9 로그 | FATAL, VerifyError, ANR, ReactNativeJS 없음 |

- 결론: 라이선스 링크는 루프 숨기기를 켜든 끄든 동작한다. 루프 숨기기를 끄면 앱 안의 내 쇼츠 진입(MY 메뉴)은 그대로 동작하고, 외부 `inventory/shorts` 링크만 라이선스 화면으로 간다.

**확인하지 못한 것**
- 다크 테마.
- 실기기.

**코드 리뷰 (Codex CLI gpt-6.2-sol high, 읽기 전용, `work/test/review-license/last.md`)**
- 확인된 정상 항목:
  - 정적 패턴 5개가 순정 번들에서 각각 1회만 나오고, 교체 전후 길이가 같다.
  - `r0`/`r7`/`r8` 사용이 올바르다.
  - s24298은 공유하는 문자열이 없다.
  - 런타임 패턴 12개가 정적 편집 뒤에도 각각 1회만 나오고, 서로 겹치지 않는다.
  - 라이선스 라우트는 파라미터를 받지 않고, 접근 정책은 `public`이다.
- 지적 사항과 반영:
  1. 화면이 닫히지 않았거나 Activity가 끝나는 중에도 라이선스 링크를 열 수 있었다. 이제 화면이 실제로 닫히고 Activity가 살아 있을 때만 한 번 연다. "지금 재시작"을 누르면 요청을 버린다.
  2. 뒤로 가기 애니메이션 중에 라이선스 행을 누르면 닫기 목적이 바뀔 수 있었다. 이제 이미 닫는 중이면 무시한다.
  3. `inventory/shorts` 링크의 목적지가 바뀐다는 점을 Patch settings 패치 설명에 적었다.
  4. 이 문서의 §2/§4/§5/§6/§8 제목과 Kotlin 주석의 라우트 이름을 현재 구현에 맞게 고쳤다.
- 반영 후 회귀 테스트(lic-4, `work/test/lic-4/`):
  - 라이선스 행 열기와 닫기가 정상이다.
  - 뒤로 가기 직후(약 35 ms 뒤) 라이선스 행을 누르면 설정 화면으로만 돌아오고 라이선스 화면은 열리지 않는다(스크린샷 직접 확인).
  - 오류 로그가 없다.
