# 보관함 별도 탭 복원 + 하단 탭 순서 (3.123.0 → 3.124.0)

- 요구사항:
  - 3.124.0에서 MY 탭으로 합쳐진 보관함을 3.123.0처럼 별도 하단 탭으로 되돌립니다.
  - 하단 탭 순서를 바꿀 수 있게 합니다. 기본값은 홈, 태그검색, 스토어, 보관함, MY입니다(사용자 지정).
    - 이 기본값은 라프텔에 스토어가 들어오기 전의 탭 순서(홈, 태그검색, 보관함, MY) 가운데에 스토어를 넣은 순서입니다.
    - 설정 화면 버튼 이름은 "이전 버전 순서로"입니다.
- 패치:
  - `Library tab`(`layout/librarytab/LibraryTabPatch.kt`): 런타임 그룹 `library_tab`이며 `Hide Loop`에 의존합니다.
  - `Tab order`(`layout/taborder/TabOrderPatch.kt`): 런타임 그룹 `tab_order`입니다.
  - 두 패치 모두 `default = false`이고, 패치 설정 화면에서 켜고 끄거나 순서를 바꿉니다.
- 줄 번호는 `work/<ver>/hermes/bundle.hasm`(pretty 덤프), `[@ N]`은 `bundle.raw.hasm`(`-pretty=false`) 기준입니다. abs는 `index.android.bundle`의 파일 오프셋입니다.

## 1. 3.123.0 구조 (참고)

- `HackedBottomTabNavigator`(1355525)의 탭은 6개입니다: HomeStack, ShortsStack, StoreStack, TagSearchStack, **InventoryStack**, MyStack.
- 탭 라벨과 아이콘은 BottomTabBar 모듈(597019–597032)에 있습니다. InventoryStack은 `{보관함, inbox}`입니다.
- `InventoryStackNavigator`(1378617)는 `InventoryMainScreen`(1380699)을 띄웁니다. 이 화면은 상단 탭 화면입니다: 최근 본, 보고싶다, 다운로드, 구매한, 정주행.
- 탭을 누를 때 로그인 게이트가 있었습니다(2028814): `name === "InventoryStack" && !useLocalProfile()`이면 이동하지 않고 다른 콜백을 부릅니다(추정).

## 2. 3.124.0 구조

- 다음 문자열과 함수가 번들에 **없습니다**. 죽은 코드로도 남아 있지 않습니다:
  - `InventoryStack*`, `InventoryMainScreen`, `InventoryTabViewScene`
  - Inventory* 상단 탭 화면들
  - `MyItemsStack`
- 보관함 내용은 MainStack의 개별 화면으로 옮겨졌습니다(967484–967597): `MyHistoryScreen`, `MyWishScreen`, `MyPurchasedScreen`, `MyShortsScreen`, `MyActivityScreen`, `DownloadedVideoStack`.
- MY > 나의 보관함은 `MyInventoryMenus`(1392999)에서 각 화면으로 `navigate`합니다.
- 옛 레이아웃과 새 레이아웃을 고르는 feature flag나 실험은 없습니다.
  - 번들의 플래그(`init_store_home`, `LAFTEL_9777`, goods 추천)는 모두 보관함과 무관합니다.
  - `MyTabTooltip`은 메뉴가 옮겨졌다는 안내만 합니다.
- 탭 children은 고정된 5개 배열입니다(1368225, 아래 §4). 슬롯을 추가하는 것은 같은 길이 번들 패치로는 불가능합니다.
- 결론: 3.123.0의 상단 탭 보관함은 복원할 수 없습니다. 루프(ShortsStack) 탭 슬롯을 보관함 탭으로 재활용합니다.

## 3. `Library tab` 편집 (3.124.0, 모두 count == 1)

> 2026-12-30: L1은 없앴습니다. 탭에는 이제 시청 기록, 보고싶다, 다운로드를 바꿔 보는 화면이 뜹니다 ([2026-12-30-library-tab-switch.md](2026-12-30-library-tab-switch.md)).

라우트 이름은 그대로 "ShortsStack"입니다. 이 이름을 비교하던 곳은 라우트 이름이 될 수 없는 기존 문자열 "inbox"(s18704)와 비교하도록 바꿉니다.

| # | 위치 | 원래 → 새 | 효과 |
|---|---|---|---|
| L1 | 탭 네비게이터 모듈 팩토리 @153..@167 (abs 0x532f18) | `GetByIndex r6,r4,4` + `Call2 r6,r5,r0,r6`(require) + `Call2 r6,r7,r0,r6`(interop) → `LoadConstInt r6, 4364` + `Call2 r6,r5,r0,r6` + `Mov r6,r6` | env7 = 모듈 4364. 네비게이터의 `env7.default`가 `MyHistoryScreen`이 됨 |
| L2 | 라벨 맵 리터럴 버퍼 (2305, 192787), abs 0x373ef7 | `{name: "루프" s23960, icon: "shorts" i26812}` → `{name: "보관함" s23303, icon: "inbox" s18704}` | 탭 라벨·아이콘 |
| L3 | BottomTabBar 필터 (2032881), abs 0xa1e885 | `LoadConstString r0, "ShortsStack"` → `"inbox"` | `route.name !== ... \|\| isAllowed`가 항상 참. Hide Loop이 켜져 있어도 탭이 보임 |
| L4 | `ShortsThemedTabBar` (1368200), abs 0x7ed30f | `LoadConstString r11, "ShortsStack"` → `"inbox"` | 포커스된 탭이 루프일 때의 검은 탭바가 적용되지 않음 |
| L5 | 탭 아이템 배지 분기 (1768036), abs 0x948dec | `LoadConstString r6, "ShortsStack"` → `"inbox"` | 루프 배지가 뜨지 않음 |
| L6 | TabItem 스타일 팩토리 `styles.text` (1398577, raw `[@ 198]..[@ 330]`), abs 0x80d04b | MQ를 네 번 읽던 코드를 한 번으로 줄이고 `alignSelf {TABLET: auto, DEFAULT: stretch}`, `textAlign: center` 추가 (2026-12-17) | 휴대폰에서 라벨이 탭 전체 폭을 쓰고 가운데 정렬됨. 최소 폭 432dp에서 "보관"으로 잘리던 문제 수정 ([2026-12-17-library-tab-label-clip.md](2026-12-17-library-tab-label-clip.md)) |

- **모듈 4364 = MyHistoryScreen** (근거):
  - `CreateClosure NCFunction<MyHistoryScreen>`(pretty 545931)는 함수 #4371 안에 있습니다.
    - 확인 방법: abs 0x500423 `84 01 01 1C 64` = `CreateClosure r1, r1, 25628`. 함수 헤더 테이블에서 #4371의 범위가 0x5002a1 + 399바이트입니다.
    - #4371은 `__esModule`을 정의하고 `exports.default = MyHistoryScreen`으로 둡니다.
  - global 함수(raw `[@ 136805]`–`[@ 136824]`)에서 `__d(closure #4371, 4364, deps)` 형태로 등록됩니다.
  - ES 모듈이므로 interop(`_interopRequireDefault`)를 생략해도 `.default`가 같습니다.
- 문자열 ID (`hermes.py strings`): s18704 "inbox"(ASCII), s23303 "보관함"(UTF-16), s23960 "루프", i26812 "shorts".
  - "inbox"는 아이콘 레지스트리에 남아 있는 아이콘 이름입니다(412312).
- 리터럴 버퍼 192787은 한 곳(601951)에서만 참조됩니다. 192782와 192792는 각각 5바이트 떨어진 별개 항목이라 겹치지 않습니다.
- 런타임 조건: `PatchSettings`의 `library_tab` 토글(기본 ON)은 `requires = hide_loop`입니다. 루프 숨기기가 꺼져 있으면 적용하지 않습니다.
  - 이렇게 하는 이유: 루프 진입점(홈 컬렉션 등)이 살아 있는 상태에서 `ShortsStack`으로 이동하면 시청 기록 탭이 열리기 때문입니다.

## 4. `Tab order` 편집 (3.124.0)

- 탭 순서는 `HackedBottomTabNavigator`의 children 배열 순서입니다.
  - `NewArray r6, 5` 뒤에 `DefineOwnInDenseArray r6, <tab>, <idx>`(opcode 0x5A, 4바이트)가 5번 나옵니다.
  - 편집 창: `[@ 253]..[@ 390]`(abs 0x7ed46a, 137바이트)이며 패턴은 count == 1입니다.
- 각 탭 인덱스 바이트의 창 내 위치: home 3, loop 46, store 50, tagsearch 93, my 136. 원래 값은 0, 1, 2, 3, 4입니다.
  - 패치 시점에 원래 값과 직전 opcode 0x5A를 검사합니다.
- 순서를 바꿔도 되는 근거: Hermes `static_h`의 `BytecodeList.def`에 따르면 `DefineOwnInDenseArray`는 "ArrayStorage size > index"만 요구합니다. 인터프리터는 `unsafeSetExistingElementAt`로 해당 칸에 씁니다.
  - `NewArray r, 5`가 5칸을 잡으므로 0..4를 어떤 순서로 써도 빈칸이 없습니다.
  - 인터프리터 본문은 요약으로만 확인했습니다(미검증). 실제 동작은 기기에서 확인합니다.
- 구현:
  - 스펙 줄에 5번째 필드 `params`(`home:3,loop:46,store:50,tagsearch:93,my:136`)를 붙였습니다.
  - 앱 시작 시 `TabOrder.apply`가 저장된 순서를 인덱스 바이트에 씁니다.
  - 순서는 SharedPreferences `tab_order.order`에 저장하며, 기본값은 `home,tagsearch,store,loop,my`입니다.
  - 저장된 순서가 원래 순서와 같으면 그룹이 꺼진 것으로 봅니다.
  - 캐시 키에 순서를 넣었습니다. 순서는 시작마다 한 번만 읽어서 바이트, 캐시 키, 활성 순서가 서로 맞습니다.
  - 그룹 하나에서 오류가 나면 그 그룹만 빼고 나머지 그룹은 계속 적용합니다.
- 이름 기반이라 영향이 없는 것:
  - 탭 누르기: `navigation.navigate(route.name)`.
  - 초기 탭: `getInitialTabConfig`의 `initialRouteName`.
  - 포커스: `state.index === index`.
  - `MyTabTooltip`: MY 탭 아이템을 감싸는 anchor에 붙습니다(위치는 기기에서 확인).

## 5. 정적 검증 (2026-12-15)

- 번들 사본에 Hide Loop 3개, Library tab 5개, Tab order(기본 순서) 편집을 적용했습니다. footer SHA-1을 다시 계산하고 `hermesc -b -dump-bytecode`로 다시 덤프했습니다.
- 원본 덤프와 비교한 차이는 다음뿐입니다. CR/LF가 들어간 문자열 리터럴의 표시 차이는 제외했습니다.
  - Hide Loop 3곳
  - 팩토리의 `LoadConstInt r6, 4364` / `Mov r6, r6`
  - "inbox" 비교 3곳
  - `DefineOwnInDenseArray r6, r11, 3`과 `DefineOwnInDenseArray r6, r9, 1`
  - 리터럴 버퍼 값 1개
- `patch.ps1 -Include "Patch settings","Hide Loop","Library tab","Tab order" -Exclusive -Validate` → 4개 적용. `check_apk.py`는 0 FAIL입니다.
- patch-reviewer 검토 결과를 반영했습니다:
  - 그룹별 실패 격리
  - 순서를 한 번만 읽기
  - "라프텔 원래 순서로 되돌리기" 추가
  - 설명에 CodePush 문구 추가

## 6. 남는 것 / 미검증

- **로그인 게이트 없음:** 3.123.0의 보관함 탭은 로그아웃 상태에서 로그인으로 보냈습니다. 지금 탭은 `MyHistoryScreen`을 그대로 띄웁니다. 로그아웃 상태의 화면은 확인하지 않았습니다(미검증).
- `MyHistoryScreen`은 MainStack용 화면이므로 헤더의 뒤로 가기 버튼 동작은 기기에서 확인합니다.
- 루프 관련 알림(`useOpenShortsComment`)으로 Shorts 화면에 가려 하면 이제 처리할 네비게이터가 없습니다. React Navigation은 처리되지 않은 액션을 무시합니다(미검증).
- `MyTabTooltip`("보관함이 MY로 이전" 안내)은 그대로 뜰 수 있습니다.
- 버전마다 다시 도출할 것:
  - 모듈 ID 4364, 함수 #4371
  - 문자열 ID s18704, s23303, s23960, i26812, s29211("ShortsStack")
  - 리터럴 버퍼 오프셋 192787
  - 탭 창 바이트와 슬롯 위치

## 7. 기기 검증 (2026-12-15, Codex CLI gpt-6.1-terra)

- 환경: AVD sdk_gphone64_x86_64, API 36, 로그인 상태. 에뮬레이터 사본을 `install -r`로 설치해 데이터를 유지했습니다. 실행 폴더는 `work/test/library-tab-run1/`(git 제외)입니다.
- 결과: T0–T12 모두 PASS. 주요 스크린샷은 직접 확인했습니다.
- 시작 로그: `Loading patched bundle with [hide_loop, library_tab, tab_order] {hide_loop=, library_tab=, tab_order=home,tagsearch,store,loop,my}`. 첫 시작에 사본을 만드는 데 83 ms가 걸렸습니다.
- 하단 탭: 홈 · 태그검색 · 스토어 · 보관함(inbox 아이콘) · MY. 탭바는 밝은 테마를 유지하고 루프 배지는 없습니다.
- 보관함 탭: 시청 기록 화면(전체·보는 중·다 본 작품 필터, 삭제 버튼)이 탭바와 함께 보입니다. 작품 상세에 들어갔다가 뒤로 가기, 탭 전환 모두 정상입니다.
- 탭 순서 변경:
  - MY 위로: 홈, 태그검색, 스토어, MY, 보관함
  - 원래 순서: 홈, 보관함, 스토어, 태그검색, MY. 로그에 `tab_order` 그룹이 빠짐
  - 기본 순서(당시 버튼 이름 "추천 순서로", 이후 "이전 버전 순서로"로 바꿈): 다시 기본값
  - 세 경우 모두 재시작 후 반영됐습니다. 원래 순서도 보관함 탭이 정상 동작합니다. 이것으로 `DefineOwnInDenseArray`를 순서를 바꿔 써도 배열이 정상임을 실기 확인했습니다.
- 스위치 조합:
  - 보관함 탭 OFF: 탭 4개. 설정의 4번째 이름은 "루프 (숨김)"입니다.
  - 루프 숨기기 OFF: 보관함 탭 행이 흐려지고 "'루프 숨기기'가 꺼져 있어 적용되지 않습니다."가 표시됩니다. 재시작 후 홈, 태그검색, 스토어, 루프(N 배지), MY입니다.
  - 두 경우 모두 원복 후 정상입니다.
- MY: 나의 보관함에 루프 행이 없고, 보관함 안내 말풍선은 이번 실행에서 보이지 않았습니다.
- 로그: `AndroidRuntime:E`, `ReactNativeJS:E`, `LaftelPatches:E`, FATAL, VerifyError 모두 0건입니다.
- 관찰된 문제:
  - 보관함 탭 루트에서 헤더의 뒤로 가기(<) 버튼이 아무 동작도 하지 않습니다. 크래시는 없습니다.
    - 원인: `MyHistoryScreen`은 MainStack용 화면이라 헤더에 뒤로 버튼을 항상 그립니다.
    - 후속 과제: 버튼을 숨기는 편집을 검토합니다.
  - 테스트 도중 시청 기록 첫 항목과 홈 이어보기가 바뀌었습니다. Codex는 재생하지 않았다고 보고했습니다.
    - 테스트 계정은 프리미엄 요금제를 여러 사람이 함께 쓰는 계정이라 다른 기기의 재생으로도 기록이 바뀝니다. 원인을 특정하지 않으며 결함으로 보지 않습니다([device-testing.md §3.2](../../device-testing.md)).
- 미검증: 실기기(arm64), 다크 테마, 로그아웃 상태.
