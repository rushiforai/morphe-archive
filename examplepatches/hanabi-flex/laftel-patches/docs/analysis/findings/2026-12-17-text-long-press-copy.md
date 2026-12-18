# 긴 제목 전체보기·텍스트 복사 가능성 검토 (3.124.0)

- 날짜: 2026-12-17
- 대상: 라프텔 3.124.0 (4194491)
- 상태: `Copy text` 패치로 구현했습니다(§4.4). 빌드·`patch.ps1 -Validate`·`check_apk.py` 통과, 에뮬레이터 기기 테스트 2회 완료(§4.5).
- 요청 항목:
  1. **긴 작품명·에피소드 제목 전체보기:** 작품 상세 화면에서 작품명과 에피소드 제목을 길게 누르면 전체 내용을 봅니다.
  2. **작품명·에피소드 제목·댓글 텍스트 복사:** 길게 눌러 텍스트를 선택하고 복사합니다.
- 분석 방법: 영역별 분석 4개(작품 상세, 세로 플레이어·댓글, 앱 전체 조사, 네이티브)를 돌렸습니다. 영역마다 다른 에이전트가 인용 근거를 다시 열어 반박을 시도했습니다. 아래에서 검증자가 고친 내용은 고친 값으로 적었습니다.
- 줄 번호는 `work/3.124.0/hermes/bundle.hasm`의 Grep/Read 기준입니다. 이 덤프는 99만~123만 줄 구간에서 Python/Get-Content 줄 번호와 1줄 차이가 납니다.
- 범위: UX입니다(AGENTS.md §8). 작품명·제목·댓글 텍스트는 §8.1의 "콘텐츠"(영상·자막·이미지)가 아닙니다. 스포일러로 가려진 댓글은 JS가 본문을 아예 렌더하지 않으므로(§2.3) 복사 기능으로 드러나지 않습니다.

## 1. 결론

- **둘 다 구현할 수 있습니다.** 다만 Hermes 번들 편집이 아니라 **확장(Java)의 네이티브 길게 누르기 처리**로 해야 합니다.
  - 길게 누르면 네이티브 대화상자에 전체 텍스트를 보여 줍니다. 대화상자 안 텍스트는 일부를 선택해 복사할 수 있고, "전체 복사" 버튼도 둡니다. 한 동작으로 요청 1과 2를 함께 해결합니다.
  - 새 핑거프린트가 필요 없습니다. Window.Callback 프록시를 쓰는데, 같은 방식이 `MomentTrim.java`에 이미 있습니다.
- 번들 편집(`selectable` 켜기)은 **권하지 않습니다.**
  - 같은 길이로 깔끔하게 바꿀 수 있는 곳이 작품명 한 곳뿐입니다.
  - "길게 눌러 전체보기"는 번들 편집으로 만들 수 없습니다. 줄 수 제한을 없애 항상 펼치는 것만 가능합니다.
  - 에피소드 행처럼 누를 수 있는 영역 안의 텍스트를 선택 가능하게 하면, 손을 뗄 때 JS `onPress`(재생)가 함께 실행될 수 있습니다(추정).
- 적용 범위(§4.3)는 사용자 결정에 따라 **C(화면별 지정)를 기본으로, A(모든 텍스트)로 바꿀 수 있게** 했습니다. 네이티브 쪽에는 "이 텍스트가 작품명인지" 알려 주는 표식(testID, nativeID 등)이 없어서 C는 화면 구성으로 대상을 찾습니다.

## 2. JS(Hermes) 쪽 사실

### 2.1 텍스트 컴포넌트

- 화면은 RN `Text`를 두 가지 래퍼로 씁니다. 둘 다 받은 prop을 전부 RN `Text`로 넘깁니다(`copyDataProperties`).
  - react-native-unistyles 래퍼(모듈 781, hasm 357615–357634, `NCFunction<UnistylesComponent>` 1504596–1504635)
  - 디자인 시스템 "Pudding" `Text`(모듈 1136, 팩토리 378868–378908, 렌더 807961–808006). `forwardRef`이며 ref와 style을 덧붙입니다.
- 앱 코드는 어떤 `Text`에도 `selectable`을 넘기지 않습니다. `selectable`을 읽는 곳은 RN 코어 `TextImpl`/`PressableText`뿐입니다.
  - `TextImpl`은 `selectable === true`이거나 `style.userSelect`가 `text`일 때 `RCTSelectableText`(hasm 702498–702513)를 렌더합니다(701305–701317, 701418–701440).
- **앱 코드는 제목, 에피소드 행, 댓글, 리뷰 어디에도 `onLongPress`를 걸지 않습니다.** 번들의 `onLongPress`/LongPress는 RN·gesture-handler·react-navigation 라이브러리와 플레이어·루프 제스처 코드뿐입니다. 그래서 네이티브 길게 누르기가 앱의 기존 기능을 가로채지 않습니다. 단, 앱 전체 목록의 자세한 사용처는 검증자가 일부만 다시 확인했습니다.
- 클립보드: `@react-native-clipboard/clipboard`(`RNCClipboard`)가 들어 있습니다. 공유 링크 복사(ShareModal, 1234413) 등에 쓰이고, 댓글·제목 복사 기능은 없습니다. 문자열 테이블에 댓글용 "복사" 항목이 없습니다.

### 2.2 작품 상세 화면

| 대상 | 위치 | props | 누를 수 있는 조상 |
|---|---|---|---|
| 작품명 | `NCFunction<ItemMainInfo>` 1157239–1157482. props는 `NewObjectWithBufferLong r18, 5073, 206715`(1157356, abs 0x71fa80) | `{ellipsizeMode:"tail", numberOfLines:3, adjustsFontSizeToFit:true, minimumFontScale:0.7, style, children: content.name}` | 없음. 부모는 unistyles View입니다. 화면은 접히는 탭 헤더(`onXDragStart`, `scrollY`)라 드래그 제스처와 겹칠 수 있습니다(미검증) |
| 스크롤 시 상단 작품명 | `NCFunction<ItemMainHeaderTitle>` 1220097–1220166, shape 5708 / 208642 | `{ellipsizeMode:"tail", numberOfLines:1, style, children}` | Reanimated `Animated.View` |
| 에피소드 제목 | `EpisodeCard`(모듈 3828) 1192585, shape 5373 | `numberOfLines:1` | `TouchableOpacity`. `onPress`는 에피소드를 재생합니다 |

- 작품명은 `adjustsFontSizeToFit`라 3줄이 넘으면 글자를 0.7배까지 줄입니다. 그래도 넘치면 잘립니다. 이때 `ReactTextViewManager`가 ellipsize를 끄므로(`ReactTextViewManager.java:465-469`) `getEllipsisCount`는 0입니다. "잘렸는지"를 말줄임표로만 판단하면 작품명은 걸러지지 않습니다.
- 줄거리(줄거리 블록)에만 "더보기"가 있습니다. 긴 제목을 펼쳐 보는 기능은 없습니다.
- `EpisodeCard`의 같은 shape는 다운로드 목록 항목(`VideoEpisodeListItem`)에서도 쓰지만, 거기서는 summary 슬롯이 상수 `''`라 줄거리가 없습니다(1441819–1442081).

### 2.3 세로 플레이어 페이지와 댓글

| 대상 | 위치 | props | 누를 수 있는 조상 |
|---|---|---|---|
| 작품명 | `NCFunction<Contents>`(모듈 5036) ~1320818 | `numberOfLines:1`(실행 중 설정), `ellipsizeMode:"tail"` | 없음 |
| 에피소드 제목 | 같은 곳. shape 6878은 여기서만 씀 | 측정 후 `numberOfLines:3`(`useTextOverflowDetection`), `textBreakStrategy:"highQuality"`, `onLayout` | 없음 |
| 에피소드 목록 제목 | `EpisodeListItem` 두 곳(모듈 5010 1318568, `NCFunction<EpisodeList>` ~1324040 아래 1324423) | `numberOfLines:2` (값 버퍼 150555, 9곳이 공유) | `TouchableOpacity`. `onPress`는 에피소드 전환 |
| 댓글 본문 | `CommentListItem`(모듈 5099) → `CommentContentComponent` | `isExpandable:true`, `maxLines:6`, "더 보기" 버튼, 타임스탬프 강조(`onTimePress`) | 없음. 프로필·답글·⋮ 메뉴는 각각 따로 누르는 버튼입니다 |
| 댓글 미리보기 줄 | `ShortComment` 1325039 | `maxLines:2`, 펼침 없음 | 줄 전체가 `TouchableOpacity`(댓글 창 열기) |

- 이미 있는 전체 제목 보기: 제목 아래 `EpisodeShortSummary`(`TouchableOpacity`)를 누르면, 줄거리나 제목이 넘칠 때 `EpisodeSummarySheet`에 줄 수 제한 없이 제목을 보여 줍니다. 줄거리가 없는 에피소드는 이 줄이 없어 볼 방법이 없습니다.
- 스포일러: 가려진 댓글은 `CommentContentComponent`가 본문을 렌더하지 않고 "스포일러가 있어요!"와 "보기" 링크만 그립니다. 네이티브 텍스트 뷰에 본문이 없으므로 복사로 드러나지 않습니다.
- 루프 댓글, 신작톡 댓글도 같은 `CommentContentComponent`를 씁니다. 작품 리뷰(`MyReviewItem`)와 신작톡 게시글 카드는 각자의 "더보기" 텍스트를 씁니다.

### 2.4 번들 편집 후보 (권하지 않음, 기록용)

모두 3.124.0에서 패턴이 한 번만 나옵니다. 3.123.0에서는 0건이라 버전마다 다시 도출해야 합니다.

| 후보 | 편집 | 문제 |
|---|---|---|
| 작품명 선택 가능 | shape 5073 키 버퍼(abs 0x38ac79) `56 37 88 5c 92 e7 bf 62 cf ae 00 57 00`에서 `adjustsFontSizeToFit`(i49127) → `selectable`(i43466). 값이 이미 `true` | 글자 축소가 사라집니다. 전체보기는 안 됩니다 |
| 작품명 펼치기 | 값 버퍼(abs 0x37755f) `numberOfLines` 3 → 0 | 길게 누를 때가 아니라 항상 펼쳐집니다 |
| 상세 에피소드 제목 | `EpisodeCard`의 객체 생성을 shape 5073/206715로 돌리고 슬롯 이동(37바이트) | shape 5373을 댓글 등 4곳이 공유해서 직접 못 바꿉니다. 세로 플레이어 목록에도 적용되고, 누를 수 있는 행 안이라 탭과 충돌할 수 있습니다 |
| 세로 플레이어 에피소드 제목 | shape 6878 키 `textBreakStrategy` → `selectable`, 값 버퍼 수정 | 이 화면만 해당 |
| 댓글 본문 | shape 5574 키 `ellipsizeMode` → `selectable`, 값 수정 | 펼칠 수 있는 댓글 5곳 모두에 적용. 타임스탬프 링크와 시트 드래그와의 충돌 미검증 |
| 앱 전체 | `TextImpl`의 `GetById r36, …, "selectable"`을 `LoadConstTrue`로 | 모든 텍스트가 선택 가능해져 버튼·카드 탭이 깨질 위험이 큽니다 |

## 3. 네이티브 쪽 사실

- RN `<Text>`는 `ReactTextView`가 그립니다. 클래스 이름은 난독화돼 `LT7/d;`입니다(`final class d extends AppCompatTextView implements ReactCompoundView`, `T7/d.java:33`).
  - `ReactTextViewManager`(`RCTText`)와 `SelectableTextViewManager`(`RCTSelectableText`, 하위 클래스)는 이름이 남아 있습니다.
  - `PreparedLayoutTextView`(ViewGroup)도 dex에 있지만 `enablePreparedTextLayout` 플래그가 켜질 때만 쓰입니다. 앱 코드가 켜지 않고, 이전 기기 덤프에서도 AppCompatTextView였습니다. C++ 기본값은 확인하지 않았습니다(미검증).
- **`getText()`는 잘리지 않은 전체 텍스트를 돌려줍니다.** `numberOfLines`는 `setMaxLines`로, `ellipsizeMode`는 `setEllipsize`로 적용되고, 전체 Spannable이 `setText`로 들어갑니다(`T7/d.java:342-349, 373-387`). JS가 문자열을 미리 자르는지는 확인하지 않았습니다. 특히 댓글 "더 보기" 컴포넌트가 접힌 상태에서 본문을 자르는지는 기기에서 확인해야 합니다(미검증).
- `selectable` prop은 `ReactTextViewManager.setSelectable` → `setTextIsSelectable`입니다(`ReactTextViewManager.java:378-380`). `T7/d`는 이 값을 저장해 다시 붙을 때 재적용합니다(`T7/d.java:144-152, 417-420`).
- **터치 경로:** bridgeless 루트 `ReactSurfaceView`(`LB7/Y;`, ReactRootView 하위)는 `onInterceptTouchEvent`/`onTouchEvent`에서 모든 터치를 JS로 보냅니다. 자식 네이티브 뷰가 터치를 소비해도 JS는 계속 받습니다. 그래서 네이티브에서 길게 누르기를 처리하고 끝내면, 손을 뗄 때 JS `TouchableOpacity`의 `onPress`가 실행됩니다(RN Pressability 기준 추정).
- **JS 터치 취소:** 루트가 `ACTION_CANCEL`을 받으면 `JSTouchDispatcher.handleTouchEvent`가 JS에 CANCEL을 보냅니다(`JSTouchDispatcher.java:171-182`). Window.Callback 프록시가 합성 `ACTION_CANCEL`을 원래 콜백으로 보내고 그 제스처의 나머지를 삼키면 됩니다.
  - 이 방법은 중첩 RootView(react-native-screens `de/j`, keyboard-controller `Jd/c`)의 디스패처까지 모두 취소합니다.
  - 공개 API `NativeGestureUtil.notifyNativeGestureStarted`는 가장 가까운 RootView 하나만 취소하므로 덜 적합합니다.
- `MainActivity`는 `dispatchTouchEvent`를 재정의하지 않습니다. Sentry `UserInteractionIntegration`이 재개할 때마다 Window.Callback을 감쌌다 풉니다. `MomentTrim.java:725-765`가 이 경우를 이미 처리합니다.
- RN `Modal`(`ReactModalHostView`, `N7/h`)은 별도 Dialog 창입니다. 작품 상세와 댓글 창이 Modal 안에 있는지는 확인하지 않았습니다(미검증). 댓글 창 `VerticalGestureSheet`는 이전 기기 테스트에서 Activity 창 안의 뷰 트리로 보였습니다.

## 4. 구현안: 네이티브 길게 누르기 → 전체 텍스트 대화상자

### 4.1 동작

1. Activity가 재개될 때 창의 Window.Callback을 프록시로 감쌉니다(`MomentTrim`의 TouchFilter 방식, Sentry 재포장 처리 포함).
2. `ACTION_DOWN`에서 `ViewConfiguration.getLongPressTimeout()` 뒤에 실행할 작업을 예약합니다. UP, CANCEL, 두 번째 손가락, 터치 슬롭을 넘는 이동(스크롤)이 오면 취소합니다.
3. 시간이 되면 손가락 아래의 보이는 `TextView`이면서 `ReactCompoundView`인 뷰를 찾습니다(`com.facebook.react.uimanager.ReactCompoundView`는 이름이 유지됨). 대상이 아니면 아무것도 하지 않습니다.
4. 대상이면 합성 `ACTION_CANCEL`을 원래 콜백에 보내 JS 터치를 취소하고, 다음 `ACTION_DOWN`까지 이벤트를 삼킵니다. 에피소드 행에서 손을 떼도 재생되지 않습니다.
5. 대화상자를 엽니다: 전체 텍스트(`getText().toString()`)를 선택 가능한 TextView에 보여 주고, "전체 복사"(ClipboardManager)와 "닫기" 버튼을 둡니다.

### 4.2 패치 형태

- 사용자용 패치 1개(이름 예: `Copy text`), `default = false`, `dependsOn(sharedExtensionPatch, patchSettingsPatch)`. 패치 설정에 켜고 끄는 스위치를 둡니다.
- 번들 편집과 새 핑거프린트가 없습니다. CodePush 고정이 필요 없고, 버전이 바뀌어도 거의 그대로 동작할 것으로 봅니다.
- 위험 요소:
  - 플레이어 위 자막·컨트롤 글자를 길게 누를 때 "길게 눌러 배속"과 겹칩니다. `LaftelPlayerView` 영역 안은 제외해야 합니다.
  - 접히는 탭 헤더, 댓글 시트의 드래그와의 충돌은 기기에서 확인합니다.
  - 길게 누르는 시간이 RN Pressability의 `delayLongPress`(기본 500 ms, 미검증)보다 짧으면 라이브러리의 길게 누르기 동작보다 먼저 실행됩니다. 앱 코드에는 텍스트 위 `onLongPress`가 없습니다(§2.1).

### 4.3 대상 텍스트 고르기

네이티브 쪽에는 "작품명"이나 "댓글"이라는 표식이 없습니다. 세 가지 방법이 있습니다.

| 방법 | 대상 | 장점 | 단점 |
|---|---|---|---|
| A. 모든 텍스트 | 플레이어 영역을 뺀 모든 RN 텍스트 | 단순하고, 버전이 바뀌어도 안정적입니다. 리뷰·신작톡·줄거리 등도 복사할 수 있습니다 | 탭·버튼 라벨("홈" 등)을 길게 눌러도 대화상자가 뜹니다 |
| B. 긴 텍스트만 | A 가운데 잘렸거나(말줄임표, 줄 수 초과) 일정 길이 이상인 텍스트 | 라벨 오작동이 줄어듭니다 | 짧은 댓글은 복사할 수 없습니다. 기준값을 정해야 합니다 |
| C. 화면별 지정 | 작품 상세의 작품명·에피소드 제목, 세로 플레이어의 제목과 댓글 본문만 | 요청과 정확히 일치합니다 | 화면마다 뷰 트리 휴리스틱(기준 라벨·위치)이 필요합니다. 앱 업데이트로 화면이 바뀌면 깨지기 쉽습니다 |

- 처음 권장안은 A였습니다. **사용자 결정(2026-12-17): C와 A를 모두 구현하고, C에 문제가 있으면 패치 설정에서 A로 바꿉니다.** 기본값은 C입니다.

### 4.4 구현 (`Copy text`)

- 패치: `patches/.../interaction/copytext/CopyTextPatch.kt`. 핑거프린트가 없고 `registerAppliedPatch`만 합니다. `dependsOn(sharedExtensionPatch, playerOverlayPatch, patchSettingsPatch)`.
  - `patchSettingsPatch`가 CodePush 고정을 함께 끌어옵니다(설정 항목을 넣는 런타임 번들 편집 때문).
- 확장:
  - `text/TextCopy.java`: 설정(켜기/끄기, 대상 `SCOPE_TARGETED`/`SCOPE_ALL`), Window.Callback 프록시, 길게 누르기 판정, 취소 이벤트, 대화상자.
  - `text/TextTargets.java`: 히트 테스트(그리기 순서 반영)와 대상 판정.
  - `ActivityTracker`가 재개될 때마다 `TextCopy.onActivityResumed`를 부릅니다. 창마다 한 번만 감쌉니다.
  - `PlayerOverlay.shownPlayers(root)`로 추적 중인 플레이어를 받아, 가로 전체 화면 플레이어가 있거나 세로 페이지 플레이어 영역 안이면 동작하지 않습니다.
- 패치 설정: "텍스트 보기·복사" 섹션에 켜기 스위치와 "대상" 선택(작품명·에피소드 제목·댓글 (기본) / 모든 텍스트)을 둡니다.
- C의 화면별 규칙(기기 덤프 `work/test/bm-4/dumps/b-detail.xml`, `bm-1/dumps/15.xml`, `trim-1/dumps/t5.xml` 기준):
  - **작품 상세:** "에피소드"와 "사용자 평" 또는 "비슷한 작품"이 있는 가로 탭 줄이 보이면 작품 상세로 봅니다. 탭 줄 위에서 글자 크기(RN은 `AbsoluteSizeSpan`)가 가장 큰 텍스트가 작품명이고, 같은 문자열(접힌 헤더, 시즌 버튼)도 대상입니다. 재생 시간("47분 · 2024.01.25")이 있는 누를 수 있는 행의 맨 위 텍스트가 에피소드 제목입니다.
  - **세로 플레이어 페이지:** 플레이어 바로 아래에서 시작하는 세로 스크롤 뷰입니다. "에피소드" 머리글 위의 맨 위 텍스트 두 개(작품명, 에피소드 제목), 재생 시간이 있는 에피소드 목록 항목의 제목, "댓글 N"으로 시작하는 미리보기 행의 본문이 대상입니다.
  - **댓글 창:** 위에 "댓글 N"/"답글 N" 머리글이 있는 세로 목록입니다. 누를 수 있는 부모 안의 텍스트(사용자 이름, 버튼), 시간("2개월 전 (수정됨)"), "더 보기", 숫자, 스포일러 안내는 뺍니다.

### 4.5 검토와 기기 테스트 (2026-12-17)

- 코드 검토(규칙·로직 2개 에이전트)와 수정 확인 검토 뒤 고친 것:
  - 감시 맵이 Activity를 놓아 주지 않던 누수(`WeakHashMap` 값이 키를 강하게 참조) → 값을 `WeakReference`로.
  - 플레이어 판정 보강: 가로 85% 이상 플레이어, 플레이어 안의 텍스트, 플레이어 영역 안의 점은 막습니다. 작품 상세의 예고편(제목이 그 위에 그려짐)과 플레이어 위로 끌어올린 댓글 창은 예외입니다.
  - 접힌 글("...더 보기")은 JS가 줄마다 TextView를 따로 그리고, 숨은 부분은 뷰 트리에 없습니다(덤프 확인: 접힌 줄거리의 content-desc도 보이는 줄만 담음). 보이는 줄을 이어 붙이고 "접힌 글이라 …" 안내를 붙입니다. 줄 묶음은 왼쪽 끝·줄 높이가 같고 빈틈 없이 쌓이며 마지막 줄에 "더 보기"가 있을 때만 인정합니다(1차 기기 테스트에서 작품명에 헤더 전체가 붙던 결함의 수정).
  - 작품명 후보에서 누를 수 있는 텍스트(버튼, 줄거리)를 뺍니다(`adjustsFontSizeToFit`로 줄어든 긴 제목 대비). 같은 문자열이면 어디서든 작품명으로 봅니다.
  - 작품 상세 탭 줄이 보이면 세로 플레이어 페이지로 판정하지 않습니다. 페이지 스크롤에는 "에피소드" 텍스트가 있어야 합니다.
  - 댓글 목록 머리글은 개수가 있어야 합니다(`댓글 67`). API 26–28에서 그리기 순서를 리플렉션으로 읽습니다.
  - 패치 설정 "대상" 값과 설명 사이에 간격을 둡니다.
- 기기 테스트(Codex `gpt-6.1-terra`, 테스트 빌드: Copy text + Long press speed + Seek buttons + Playback bookmarks, 결과 `work/test/copy-1`, `copy-2`, 로컬 전용):
  - 통과: 작품 상세 작품명(110자 전체, 다른 텍스트 없음), 시즌 버튼의 같은 작품명, 에피소드 제목(73자, 손을 떼도 재생 안 됨), 세로 플레이어의 작품명·에피소드 제목·목록의 다른 에피소드(전환 안 됨)·댓글 미리보기(댓글 창 안 열림), 댓글 창 본문. 사용자 이름·시간·"댓글 67"·"에피소드" 머리글·줄거리·탭 이름·영상은 창 없음. 가로 전체 화면 창 없음. "모든 텍스트"에서 머리글·하단 탭 이름은 창, 영상·컨트롤 시간은 창 없음(`over the player`). 끄면 동작 없음. 대화상자 안 선택 핸들과 복사 메뉴 표시. 크래시·`VerifyError`·`E LaftelPatches` 없음.
  - 대상이 아닌 누를 수 있는 텍스트(줄거리, 사용자 평 탭)는 길게 눌렀다 떼면 앱의 원래 동작(이동)이 일어납니다. 패치가 없을 때와 같습니다.
  - 대화상자 색은 뒤 화면을 따릅니다(작품 상세의 어두운 헤더 위에서는 어둡게, 플레이어 페이지에서는 밝게).

### 4.6 대상 확장과 항목 선택 (2026-12-17)

사용자 요청: 작품 정보의 줄거리·성우 정보·제작 정보, 신작톡 글 본문, 에피소드 줄거리를 대상에 넣고, 설정에서 화면별 항목을 체크박스로 고르기(대상이 '모든 텍스트'면 비활성).

- 항목(`TextCopy.ITEMS`, 13개, 키는 `text_copy.item.<key>`, 기본 켜짐): 작품 상세(작품명·에피소드 제목·에피소드 줄거리), 작품 정보(줄거리·성우 정보·제작 정보), 세로 플레이어(작품명·에피소드 제목, 에피소드 목록 제목, 에피소드 줄거리, 댓글 미리보기), 댓글 창(댓글), 신작톡(글 본문, 글의 댓글). 꺼진 항목은 로그 `no target (<key> is off)`이고 길게 누름을 가로채지 않습니다.
- 패치 설정 "항목 선택"(`N/13`)은 대상이 '모든 텍스트'면 회색·누를 수 없음, 설명 "대상이 '모든 텍스트'라 쓰지 않습니다…".
- JS 사실(Hermes 정적 분석, 검증 에이전트 확인):
  - 작품 정보(`ItemDetailInfo`): Section View > [제목 Text, 행]. 줄거리 본문은 Text 하나(줄 제한 없음). 성우 행은 View(infoRow) > Text `'<캐릭터> 역  <성우>'`, 제작 행은 `'<라벨>  <값>'`(제작·감독·각본·그림·출시). 태그는 `TouchableOpacity` 칩. 이 밖에 "수상 이력", "등급 및 내용정보"(아이콘만), 제목 없는 저작권 Text가 맨 아래에 있습니다.
  - 작품 상세 에피소드 행(`EpisodeCard`): 줄거리는 Text 하나, `numberOfLines:2`, JS에서 개행을 공백으로 바꿈. 행 전체가 재생 버튼.
  - 세로 플레이어 줄거리(`GradientClippedText`): 2줄 넘으면 줄마다 Text + "...더 보기", 딱 2줄이면 "더 보기" 없이 줄 Text만, 1줄이면 Text 하나에 `'본문 ...더 보기'`. "...더 보기"를 누르면 "에피소드 줄거리" 시트(ScrollView 안 제목 + 전체 줄거리, 누를 수 있는 조상 없음).
  - 신작톡 목록 카드 본문: Text 하나에 전체 문자열, `numberOfLines:6`(넘침과 무관), 카드는 `accessible:false` `TouchableOpacity`. 글 화면 본문: Text 하나, 줄 제한 없음. 글의 댓글: Text 하나, 접히면 6줄 + 별도 "더 보기". 스포일러 댓글은 본문을 그리지 않습니다. 잠긴 글은 본문이 없습니다. 신작톡 홈 "지금 핫한 글" 카드 본문은 `pointerEvents 'none'` 아래라 길게 누르기가 닿지 않을 것으로 봅니다(미검증).
- 인식 규칙(`TextTargets.targetKind`):
  - 작품 정보: ScrollView 형제(3단계 안)에 위에 있는 "작품 정보" 텍스트가 실제로 보이면 그 화면. 스크롤 내용 전체 텍스트를 위치순으로 정렬하고, 눌린 텍스트 위의 마지막 섹션 제목으로 항목을 정합니다. 값은 그 섹션의 누를 수 없는 텍스트를 줄바꿈으로 이은 것. 다음 제목, `©` 등으로 시작하는 줄, 16dp 넘는 간격에서 끊습니다.
  - 신작톡: "게시글 메뉴" 버튼이 직계 자식인 가장 가까운 조상(3단계 안)이 글. 메뉴 아래, 글 안의 버튼 밖, "N명이 좋아합니다"·"댓글"·숫자·"좋아요"가 아닌 텍스트 = 글 본문. 글 밖이고 바로 아래 형제 텍스트가 시간(`…전`, 날짜)이면 = 글의 댓글.
  - 에피소드 줄거리: 작품 상세 행에서 상영 시간 줄 아래 텍스트. 플레이어 페이지에서는 "에피소드" 머리글 위, 위 두 텍스트(제목) 밖. 접힘 줄 묶음은 이어 붙이고(안내 표시), 2줄 묶음도 이어 붙이고, 1줄의 `' ...더 보기'`는 떼어 냅니다. "에피소드 줄거리" 시트의 첫 텍스트는 플레이어 작품명·에피소드 제목 항목, 나머지는 플레이어 줄거리 항목.
- 검토(덤프 대조 + 코드 검토 에이전트)로 고친 것: 글 화면 "댓글" 머리글이 본문으로 잡히던 것, 1줄 줄거리가 대상에서 빠지던 것, 저작권 줄이 제작 정보에 붙을 수 있던 것, '모든 텍스트'일 때 "항목 선택" 행이 접근성상 눌림 가능으로 남던 것.
- 기기 테스트(`work/test/copy-3`, `copy-4`, 로컬 전용): 
  - 통과: 항목 선택 창(13개 체크박스), 작품 정보 줄거리(127자)·성우 4줄(73자)·제작 3줄(35자, 저작권 없음), 태그·상단 제목 창 없음, 작품 상세 에피소드 줄거리(206자, 재생 안 됨), 신작톡 목록 본문(손 떼도 글 안 열림)·글 화면 본문·글의 댓글(6줄 접힌 댓글도 98자 전체), 작성자·시간·좋아요 수 문구 창 없음, 두 항목 끈 뒤 `info.cast is off`/`talk.post is off`, '모든 텍스트'에서 항목 선택 회색·눌러도 창 없음, 플레이어 접힌 줄거리(보이는 두 줄 + 안내), "...더 보기" 창 없음, 작품명·목록 제목·댓글 미리보기 다시 확인. 크래시·`VerifyError`·`E LaftelPatches` 없음.
  - 4차에서 "에피소드 줄거리" 시트가 대상이 아니라 안내("펼친 뒤 다시 길게 누르면 전체")와 맞지 않아 시트를 대상에 넣었습니다. 5차(`copy-5`)에서 시트 본문 전체(167자, 안내 없음), 시트 제목(`player.title`), 머리글 "에피소드 줄거리" 창 없음, 시트를 닫은 뒤 접힌 줄거리(122자, 안내) 다시 확인.

## 5. 미검증 / 기기에서 확인할 것

- 플레이어 페이지의 1줄·2줄 줄거리(짧은 줄거리 회차를 찾지 못해 미검증).
- 신작톡 홈 "지금 핫한 글" 카드 본문(`pointerEvents 'none'`), "수상 이력"이 있는 작품의 작품 정보.

- 접힌 댓글(6줄 초과)의 보이는 줄 이어 붙이기와 안내: 테스트 시점 댓글 창에 접힌 댓글이 없어 미검증입니다. 작품 상세 줄거리의 줄 구조로만 확인했습니다.
- 작품 상세가 접힐 때 상단 바의 작은 제목: 테스트에서 상단 바 제목이 나타나지 않아 미검증입니다.
- 좋아요 수 길게 누르기: 손을 떼면 좋아요가 눌릴 수 있어 테스트에서 뺐습니다(규칙상 누를 수 있는 텍스트라 대상이 아님).
- 실기기 진동, Android 13 미만의 "복사했습니다." 토스트, 클립보드 내용.

기기 테스트로 확인된 이전 항목:
- 댓글 창 스크롤은 길게 누르기와 겹치지 않습니다(스크롤 중 창 없음).
- 합성 `ACTION_CANCEL` 뒤 에피소드 행·목록 항목·댓글 미리보기의 `onPress`가 실행되지 않습니다.
- 작품 상세와 댓글 창은 Activity 창 안에 있습니다(감시 하나로 동작).
- 텍스트는 `TextView`(`ReactCompoundView`)로 그려집니다(`enablePreparedTextLayout` 꺼짐).
