# Laftel Patches

라프텔(Laftel, `laftel.net.laftel`) Android 앱용 패치 모음입니다. [Morphe](https://github.com/MorpheApp)와 호환됩니다.

- 패치 대상 버전: **3.126.0** (Android 12L 이상), **3.124.0** (Android 8.0 이상)
- 범위: UX, 개인정보·텔레메트리, 안정성 개선
- 다루지 않는 범위: DRM, 유료 이용권·멤버십 우회, 콘텐츠 추출은 다루지 않으며 관련 요청도 받지 않습니다.
- 기반 템플릿: [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template)

## 📥 사용법

아래 버튼을 누르거나, Morphe Manager에 이 저장소 주소(https://github.com/hanabi-flex/laftel-patches)를 직접 추가합니다.

<a href="https://morphe.software/add-source?github=hanabi-flex/laftel-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

패치 번들을 직접 내려받아 적용하려면:

1. [Releases](https://github.com/hanabi-flex/laftel-patches/releases)에서 `patches-<version>.mpp`를 내려받습니다.
2. [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop)이나 Morphe Manager에 패치 번들로 추가합니다.
3. 라프텔 **3.126.0** 또는 **3.124.0** APK(또는 `.apks` 분할 번들)를 고르고 적용합니다. Moment trim buttons와 Clone app을 뺀 모든 패치가 기본으로 켜져 있으니, 원하지 않는 패치는 끄고 적용합니다.
4. 패치된 APK를 설치한 뒤 **설정 → 패치 설정**에서 기능별로 켜고 끌 수 있습니다.

### 주의

- 패치된 APK는 다른 키로 서명되므로 Play 스토어판 위에 덮어 설치할 수 없습니다. 원본을 삭제하면 앱 데이터(다운로드 포함)가 지워집니다.
- 재서명 때문에 Google·Kakao·Facebook 로그인과 인앱 결제가 동작하지 않을 수 있습니다.
- 출력 APK는 arm64-v8a 전용입니다. 3.126.0은 Android 12L(API 32) 이상, 3.124.0은 Android 8.0(API 26) 이상이 필요합니다.
- 대부분의 패치는 라프텔 앱 내부 업데이트(CodePush)를 끕니다. 패치한 내용이 이 업데이트로 덮어쓰이지 않게 하기 위해서입니다. Play 스토어 업데이트와는 관계없습니다.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.7.0](https://github.com/hanabi-flex/laftel-patches/releases/tag/v1.7.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**20 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**라프텔**](PATCHES.md#라프텔-laftelnetlaftel) | 20 | `3.126.0`, `3.124.0` | [`laftel.net.laftel`](https://play.google.com/store/apps/details?id=laftel.net.laftel) |
<!-- PATCHES_END -->

### 패치 소개

| 패치 | 설명 |
|---|---|
| **Patch settings** | 설정의 '오픈소스 라이센스' 항목을 '패치 설정'으로 바꿉니다. 적용된 패치를 확인하고 기능별로 켜고 끌 수 있습니다. 앱을 시작할 때 패치의 새 정식 버전과 공지를 창으로 알려 주며, 각각 끌 수 있습니다. |
| **Hide Loop** | 루프(숏클립) 탭, 홈·검색의 루프 컬렉션, 나의 보관함의 루프 항목, 루프 화면으로 바로 가는 링크를 없앱니다. 루프를 그대로 두려면 Library tab도 함께 끄거나, 패치 설정에서 '루프 숨기기'를 끕니다. |
| **Library tab** | 루프 탭 자리에 별도의 보관함 탭을 둡니다. 제목 아래의 탭으로 시청 기록, 보고싶다, 다운로드 화면을 바꿔 볼 수 있습니다. Hide Loop가 함께 적용됩니다. |
| **Tab order** | 패치 설정에서 하단 탭 순서를 바꿉니다. |
| **Playback speeds** | 플레이어 재생 속도 메뉴에 넣을 배속을 0.25배속~3배속 사이에서 고릅니다. |
| **Long press speed** | 길게 눌러 빨리 재생하는 기능의 배속을 바꾸거나 끄고, 가로 전체 화면 플레이어에 켜고 끄는 스위치를 추가합니다. |
| **Seek buttons** | 가로 전체 화면 플레이어 왼쪽 아래와 세로 플레이어 에피소드 목록 아래에 1초·1프레임 앞뒤 이동 버튼과 재생 위치 표시를 추가합니다. |
| **Quality and speed buttons** | 가로 전체 화면 플레이어 오른쪽 아래에 현재 화질·배속을 보여 주는 버튼을 추가합니다. 누르면 라프텔의 메뉴가 열립니다. 실시간 방송에는 현재 값이 없는 화질 버튼만 나옵니다. |
| **Subtitle button** | 자막이 있는 에피소드에서 가로 전체 화면 플레이어 오른쪽 위에 자막을 켜고 끄는 스위치를 추가합니다. |
| **Player bottom buttons** | 가로 전체 화면 플레이어 아래쪽의 에피소드, 다음 화, 모먼트(3.124.0) 버튼을 라벨 없이 아이콘만 보이게 하거나 숨깁니다. 버튼마다 패치 설정에서 표시, 아이콘만, 숨기기 중에 고릅니다. |
| **Opening and ending skip button** | 플레이어 오른쪽 아래에 나타나는 '오프닝 스킵', '엔딩 스킵' 버튼을 작게 만들거나 숨깁니다. 패치 설정에서 작게, 더 작게, 원래 크기, 숨기기 중에 고릅니다. |
| **Brightness and volume gestures** | 가로 전체 화면 플레이어의 왼쪽과 오른쪽을 위아래로 쓸어 밝기와 볼륨을 조절합니다. 조절하는 동안 현재 값을 보여 주고 1%마다 짧게 진동합니다. 양쪽에 둘 기능, 제스처 영역, 최소 움직임, 감도, 진동, 값 표시를 패치 설정에서 바꿉니다. 제스처 영역에서는 아래로 쓸어 전체 화면을 나가는 라프텔의 동작이 동작하지 않습니다(화면 가운데에서는 그대로). |
| **Auto brightness switch** | 가로 전체 화면 플레이어 오른쪽 위에 자동 밝기를 켜고 끄는 스위치를 추가합니다. 끄면 전체 화면으로 보는 동안 밝기를 그대로 유지합니다. 기기의 밝기 설정은 바꾸지 않습니다. |
| **Moment trim buttons** | 모먼트 만들기 화면에 구간의 시작과 끝을 1초씩 옮기는 버튼과 가장자리 자동 스크롤을 잠시 끄는 스위치를 추가합니다. 끝을 옮기면 미리보기를 끝 1~5초 전부터 재생합니다. 실험적 기능입니다. 라프텔 3.126.0에서 모먼트 기능이 없어져 3.124.0에만 적용됩니다. |
| **Playback bookmarks** | 플레이어에 끌어서 옮길 수 있는 북마크 버튼을 띄워 지금 재생 위치를 에피소드별로 저장합니다. 번인을 줄이기 위해 일정 시간 입력이 없으면 버튼이 투명해지고, 대기 시간과 투명도는 패치 설정에서 바꿀 수 있습니다. 세로 플레이어 에피소드 목록 아래의 북마크를 누르면 그 위치로 이동하고, 3.124.0에서는 길게 누르면 그 위치에서 모먼트 만들기를 엽니다. 패치 설정에서 JSON으로 가져오고 내보낼 수 있습니다. |
| **Comment timestamps** | 플레이어 화면에서 댓글이나 답글을 입력하는 동안 끌어서 옮길 수 있는 작은 도구 창을 띄웁니다. 누르면 현재 재생 시점이나 북마크 시간이 `12:34`처럼 댓글에 들어가고, 1초·1프레임 이동 버튼으로 장면을 맞출 수 있습니다. 북마크는 Playback bookmarks가 함께 적용된 경우에 보입니다. |
| **Title clipboard** | 작품 상세 화면의 공유 버튼 왼쪽에 작품명을 클립보드에 추가하거나 삭제하는 버튼을 둡니다. 플레이어 화면의 댓글, 신작톡 글과 댓글을 입력하는 동안 추가한 작품명을 작은 창에 띄우고, 누르면 입력란에 넣습니다. 창은 끌어서 옮기고 크기를 바꿀 수 있습니다. 보관함에서 열어 본 시청 기록, 보고싶다, 다 본 작품도 창에서 고를 수 있습니다. 패치 설정에서 JSON으로 가져오고 내보낼 수 있습니다. Comment timestamps와 함께 적용하면 댓글 시간 도구가 이 창 안에 표시되어 창이 하나만 뜨고, 작품명 목록을 접을 수 있습니다. 창을 닫으면 둥근 버튼이 남고, 누르면 다시 나타납니다. |
| **Copy text** | 작품명, 에피소드 제목·줄거리, 작품 정보의 줄거리·성우 정보·제작 정보, 댓글, 신작톡 글과 댓글을 길게 누르면 잘린 부분까지 전체 내용을 창에 보여 줍니다. 일부를 골라 복사하거나 한 번에 전체를 복사할 수 있습니다. 패치 설정에서 화면별 항목을 체크박스로 고르거나 대상을 '모든 텍스트'로 넓힐 수 있습니다. |
| **Clone app** | 패키지명을 바꿔 원본 라프텔 앱과 함께 설치할 수 있는 클론 앱을 만듭니다. 앱 이름, 아이콘, 패키지명을 정할 수 있습니다. 클론 앱에서는 Google Play 인앱 결제를 할 수 없고, Google·카카오·Facebook 로그인과 푸시 알림이 동작하지 않을 수 있습니다. |

배속 관련 패치는 재생 속도를 바꿀 수 없는 에피소드에는 적용되지 않습니다.

## 🛠️ 개발

1. 환경을 점검하고 도구를 받습니다: `pwsh scripts/setup-tools.ps1` (설명: [docs/workflow.md](docs/workflow.md))
2. 분석 작업공간을 만듭니다: `pwsh scripts/prepare-apk.ps1 -Version 3.126.0` (원본 `.apks`는 직접 준비해 `apks/`에 둡니다. 저장소에는 포함되지 않습니다.)
3. 패치를 작성합니다. 규칙은 [AGENTS.md](AGENTS.md)를 따릅니다.
4. 빌드·패치·설치: `pwsh scripts/build.ps1` → `pwsh scripts/patch.ps1 -Validate` → `pwsh scripts/install.ps1`

- 빌드 결과물: `patches\build\libs\patches-<version>.mpp` (`.\gradlew.bat buildAndroid`와 같음)
- 작업 브랜치는 `dev`이고, `main`은 안정 릴리스용입니다. Pull request는 `dev`로 보내 주세요.

## 📜 License

GNU General Public License v3.0 ([LICENSE](LICENSE), [NOTICE](NOTICE)).
