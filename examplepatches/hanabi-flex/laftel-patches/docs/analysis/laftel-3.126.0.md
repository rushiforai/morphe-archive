# 라프텔 3.126.0 대상 앱 프로파일 (3.124.0 대비)

3.124.0에서 **바뀐 사실만** 적은 문서입니다. 여기에 없는 항목(아키텍처, 앵커, 모듈, SDK, 매니페스트, CodePush, 재서명 위험, 네트워크, 훅 후보)은 [laftel-3.124.0.md](laftel-3.124.0.md)를 봅니다. 그 문서의 내용 중 3.126.0에서 다시 확인한 것은 §5에 있습니다. 나머지는 3.126.0에서 (미검증)입니다.

- 기준일: 2026-12-24. 입력: `apks/laftel.net.laftel-3.126.0.apks`, 비교: `apks/laftel.net.laftel-3.124.0.apks`
- 근거 표기는 3.124.0 프로파일과 같습니다. JS 함수 번호(`#n`)는 `hermesc` 덤프의 함수 id입니다.
- 패치 재도출 결과와 기기 테스트: [findings/2026-12-24-3.126.0-support.md](findings/2026-12-24-3.126.0-support.md)

## 1. 식별 정보

| 항목 | 3.124.0 | 3.126.0 | 근거 |
|---|---|---|---|
| versionCode | 4194491 | **4194493** | `[manifest]` |
| SDK | min 24 / target 36 / compile 36 | min **32** / target 36 / compile 37 | `[manifest]` |
| React Native | 0.86.2 | **0.88.1** (`net.laftel.react:react-android:0.88.1-b21808de5e38`) | `assets/sentry-external-modules.txt` |
| Expo SDK | 57 | **58** | `assets/app.config` |
| Hermes | v98, `250829098.0.16` | **v99**, `260318099.0.5` | `[hbc]`, `assets/sentry-external-modules.txt` |
| 번들 | 13,362,336 B, 함수 52,857 | 13,017,264 B, 함수 51,642, 문자열 53,782 | `[hbc]` |
| dex 클래스 | 9,887 / 9,832 / 3,046 | 9,880 / 9,581 / 3,398 | `[dex]` |
| 네이티브 라이브러리 | 42개 | 46개 (`libexpo-modules-{jsi,v2,worklets}.so`, `libreact_codegen_rngesturehandler_codegen.so` 추가) | `[zip]` |
| 서명 인증서 | `8cdf46af…08990` | 같음 | `[zip]` v2·v3 블록 |

minSdk 32는 **Android 12L** 이상입니다. Android 12 이하 기기에는 3.126.0을 설치할 수 없습니다.

## 2. dex

- 이번에는 dex가 실제로 다시 컴파일됐습니다. 이름이 유지된 클래스는 10,999개, 추가 11,860개, 삭제 11,766개입니다 (대부분 짧은 R8 이름).
- 1st-party 클래스는 `net/laftel/player/CurrentItemChangedPayload` 하나가 없어진 것 말고는 파일 목록이 같습니다 (jadx 출력 비교). 여러 클래스가 classes3.dex에서 다른 dex로 옮겨졌습니다.
- 모든 패치의 핑거프린트가 수정 없이 각각 1개 메서드에 매치합니다 (`patch.ps1 -Validate`).

## 3. Hermes 바이트코드 v99

- 헤더 구조는 v98과 같습니다 (`hermes.py header`의 검사 전부 통과). footer는 그대로 마지막 20바이트의 SHA-1입니다.
- **opcode 번호가 밀렸습니다.** v98의 04~08과 9D 이후가 v99에서 +1이고, 01~03과 10~9C는 그대로입니다. 두 번들에 실제로 나오는 opcode(각 180개)를 비교한 결과이며 크기가 바뀐 명령은 없습니다. `CacheNewObject`(v98 0F)는 3.126.0에 나오지 않고 `ToUint32`(v99 9D)가 새로 나옵니다.

| opcode | v98 | v99 |
|---|---|---|
| `NewObject` | 04 | 05 |
| `NewArrayWithBuffer` | 06 | 07 |
| `NewArrayWithBufferLong` | 07 | 08 |
| `Jmp` | AE | AF |
| `JmpTrue` / `JmpFalse` | B0 / B2 | B1 / B3 |
| `JStrictNotEqualLong` | D6 | D7 |
| `Mov` 10, `StrictEq` 17, `GetByIdShort` 44, `PutOwnBySlotIdx` 52, `DefineOwnInDenseArray` 5A, `DefineOwnByVal` 5C, `GetByIndex` 5E, `LoadConstInt` 8C, `LoadConstString` 90, `LoadConstUndefined` 93, `LoadConstFalse` 96 | 같음 | 같음 |

- 직렬화 리터럴 태그(0x30 double, 0x70 int32, 하위 4비트 개수)는 같습니다.
- **3.124.0의 교체 바이트를 다시 쓰면 안 됩니다.** 같은 패턴 바이트가 3.126.0에서도 유일하게 매치하는 경우가 있지만, `Jmp`처럼 다른 명령이 됩니다.
- `hermesc`는 자기 버전의 번들만 읽습니다. `tools.lock.json`에 두 버전이 고정돼 있고 `prepare-apk.ps1`이 번들 버전에 맞는 쪽을 고릅니다.
- 바이트 단위 확인은 `scripts/analysis/hbcfn.py`로 합니다.

## 4. 앱 동작 변화 (패치와 관련된 것만)

- **모먼트가 없어졌습니다.** 번들에 "모먼트" 문자열이 하나도 없고, 플레이어의 모먼트 버튼과 만들기 화면이 없습니다. 플레이어 설정 메뉴, 신작톡 글의 모먼트 미리보기도 없습니다.
- 커뮤니티: `CommunityHome` 화면이 없어졌습니다. 딥링크 `CommunityLounge`는 `community/lounge/:itemId` → `community`, `CommunityPostDetail`은 `community/lounge/:itemId/post/:postId` → `community/:postId`입니다.
- 플레이어 상단 아이콘: 누를 수 있는 상자가 24dp에서 48x26dp(닫기 56x56dp, 전송 24dp)로 커지고 위아래 hitSlop 10이 붙었습니다. 전체 화면의 상단 줄은 위쪽 inset만큼, 하단 줄은 16dp를 넘는 아래쪽 inset만큼 안으로 들어옵니다.
- 세로 플레이어: 댓글·작품 정보 시트가 페이지와 별개의 절대 위치 레이어(`sheets`)로 옮겨졌습니다.
- `MainApplication.onCreate`가 `WindowUtilKt.setEdgeToEdgeFeatureFlagOn()`을 부릅니다.
- `MyHistoryScreen`의 루트가 `SafeAreaView`(좌우만)로 바뀌었습니다. 시스템 헤더를 쓰는 코드가 새로 있지만 `USE_SYSTEM_HEADER`가 이 번들에서 항상 false입니다. **다음 버전에서 true가 되면** 보관함 탭과 작품 정보 화면의 헤더를 다시 확인해야 합니다.
- 하단 탭은 그대로 5개(홈, 루프, 스토어, 태그검색, MY)이고 보관함 탭은 돌아오지 않았습니다.

## 5. 3.126.0에서 다시 확인한 3.124.0 사실

- **CodePush와 번들 로드:** `ExpoReactHostFactory.getDefaultReactHost`의 시그니처와 5번째 인자(번들 파일 경로)가 같습니다. null이면 `assets://index.android.bundle`을 읽습니다. `getJSBundleFile`을 재정의하는 클래스와 `expo.modules.updates` 패키지는 없습니다.
- **플레이어:** `LaftelPlayerView`의 `seekTo`·`setPlaybackConfig`·`setPaused`, `LaftelClipView`의 `seekTo`·`setPaused`는 디컴파일 결과가 같습니다.
- **길게 눌러 배속:** RNGH의 `minDurationMs` 처리 메서드가 여전히 하나이고, 누르는 시점에 같은 필드를 읽습니다.
- **라이선스 화면:** 경로 이름 `WebSoftwareLicenseScreen`과 `inventory/shorts` 딥링크 항목이 그대로입니다.
