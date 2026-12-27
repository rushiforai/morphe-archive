# Liquid Glass Navigation — Claude Code 프로젝트 지침

이 파일은 저장소에서 작업하는 모든 Claude Code 세션의 지속적인 개발 규칙이다. 사용자와 한국어로 자연스럽게 대화하되 기술적으로 정확하게 답한다. 요청 범위를 벗어난 변경은 하지 않는다. 저장소는 https://github.com/Koranoob1/liquid-glass-navigation 이며 공식 기반은 https://github.com/MorpheApp/morphe-patches 이다. 비공식 전체 대체 MPP 번들이며 추가 패치 전용 번들이 아니다.

## 0. 새 세션 빠른 시작 (이전 대화 맥락 없이 이어가기)

이전 채팅의 맥락은 이 파일, `session-logs/STATE.md`, 날짜별 최신 세션 로그(`session-logs/YYYY-MM-DD*.md`의 마지막 항목), `liquid-glass/TESTING.md`에만 남아 있다. 새 세션은 아래 순서로 시작한다.

1. 이 파일 전체 → `session-logs/STATE.md` → 최신 세션 로그 마지막 2–3개 항목을 읽는다.
2. 실제 상태를 확인한다. 기록과 다르면 실제 값이 우선이다.
   ```sh
   git fetch origin main dev
   git log --oneline -3 origin/main; git log --oneline -3 origin/dev
   git diff --stat origin/main origin/dev          # 정상: patches-bundle.json, CHANGELOG.md만 다름
   git show origin/main:patches-bundle.json; git show origin/dev:patches-bundle.json
   gh api "repos/Koranoob1/liquid-glass-navigation/actions/runs?per_page=4" --jq '.workflow_runs[]|[.run_number,.head_branch,.head_sha[0:7],.status,.conclusion]|@tsv'
   ```
   공식 최신 버전: `https://raw.githubusercontent.com/MorpheApp/morphe-patches/refs/heads/{main,dev}/patches-bundle.json`.
3. 사용자에게 현재 상태를 짧게 보고하고, 요청이 없으면 STATE의 "진행 중인 작업/향후 과제" 중 무엇을 할지 묻는다.

### 사용자 및 소통
- 23세, 바이브코딩 선호. 한국어 친근한 반말. 결론 먼저, 근거·수치는 간결히. 확인 안 된 성공을 말하지 않는다.
- 실기기(Android, density 3.0, 1080×2340, Shizuku + aShell You)에서 Morphe Manager로 직접 패치·설치·테스트하고 logcat/스크린샷을 첨부한다. 첨부 파일은 `/root/.claude/uploads/...` 경로로 온다.
- 스크린샷은 비판적으로 본다: 캡슐 안 내용이 바로 바깥과 위치·내용이 이어지는지, 균일한 회색/어두운 덩어리가 없는지, 아이콘 가독성.

### 승인 규칙 (요약)
- 기능 코드의 main/dev 반영: 매번 사용자 승인 필요. 작업 브랜치(세션이 지정한 `claude/...`)에 먼저 커밋·push하고 승인을 묻는다. 승인 질문은 무엇을 어디에 반영하는지 한 문장으로.
- 문서(세션 로그, STATE.md, CLAUDE.md): 상시 승인. main 먼저, 같은 커밋을 dev에 cherry-pick, `[skip ci]`.
- 자동 권한 검사가 main/dev push를 막으면 우회하지 말고 작업 브랜치에 준비한 뒤 사용자에게 묻는다.

### 검증된 작업 절차
- **Prerelease 배포 조건(사용자 결정)**: 공식 dev manifest 버전이 `-dev.N`(공식 Stable보다 새 Prerelease)일 때만 dev를 빌드·배포한다. 공식 dev가 Stable과 같은 버전이면 main만 배포하고, 같은 기능 코드는 dev에 `[skip ci]` cherry-pick으로 소스만 맞춘다(다음 공식 Prerelease 자동 빌드가 옛 코드로 나가지 않게). 이 경우만 코드 커밋에 `[skip ci]`를 쓴다. main/dev push 승인 규칙은 그대로다.
- **코드 배포**: push 직전에 공식 main/dev manifest 버전을 다시 확인한다. 시험한 태그보다 새 버전이면 그 태그로 이식 2회와 로컬 빌드를 먼저 통과시킨다(앵커가 바뀌면 배포가 실패함). 그다음 `git checkout -B main-apply origin/main` → 변경 커밋(또는 작업 브랜치 커밋 cherry-pick) → `git push origin HEAD:refs/heads/main` → Actions에 새 run 번호가 붙었는지 확인 → `git checkout -B dev-apply origin/dev` → `git cherry-pick <main 커밋>` → 변경 파일 sha256이 main과 같은지 확인 → `git push origin HEAD:refs/heads/dev` → 두 run 완료 대기(약 3–5분) → 양쪽 manifest의 version/upstream_tag/description의 소스 SHA/public_key, Release(draft=false, 자산 7개) 확인 → 세션 로그·STATE 갱신.
- 코드 빌드 run이 끝나 manifest 커밋이 올라오기 전에는 main/dev에 문서 커밋도 push하지 않는다. 브랜치가 앞서가면 publish 단계가 stale로 판단해 배포를 건너뛴다. 이 경우 빌드 완료 후 `workflow_dispatch`로 재실행한다.
- main/dev에 다른 세션·사용자 커밋이 있어 fast-forward가 안 되면 최신 HEAD 위에 cherry-pick한다. force push 금지.
- **로컬 검증**(dl.google.com이 열려 있으면 scratchpad에 Android SDK 36을 설치해 `:patches:buildAndroid`까지 로컬로 확인한다. 막혀 있으면 아래 javac 구문 검사만 하고 Actions에서 컴파일을 확인한다):
  - 공식 소스를 scratchpad에 태그별로 얕게 clone: `git clone --depth 1 --branch v2.5.0 https://github.com/MorpheApp/morphe-patches up-v2.5.0` (현재 Prerelease 태그도 동일).
  - 복사본에 `python3 -I liquid-glass/apply.py <복사본>`을 두 번 실행(멱등성).
  - 패치된 Java 파일에 `javac -proc:none --release 21` 실행 후 `cannot find symbol/does not exist/cannot access`를 제외한 error가 없으면 구문 OK. 실제 컴파일은 Actions에서만 확인된다 — 이를 구분해 보고한다.
  - 실제로 어떻게 그려지는지(잘림, 페이드, 모양)는 Robolectric(4.18.1, `GraphicsMode.NATIVE`, sdk 36)으로 확인한다. 진짜 View·HWUI·AGSL 코드가 컴퓨터에서 돌아 에뮬레이터(KVM이 없어 느리고 자주 죽음)보다 빠르고 확실하다. `ShadowChoreographer.setPaused(true)`와 프레임 간격을 설정해야 멈추지 않는다. 메이븐이 429를 내면 구글 미러(`maven-central.storage-download.googleapis.com/maven2`)를 쓴다. 시험이 문제를 정말 잡는지 방지 코드를 뺀 버전으로 먼저 확인한다. 셰이더의 GPU 컴파일은 CanvasKit(WebGL)으로 확인한다.
- 진단 로그가 필요하면: 횟수 제한(프로세스당 상한), 상태 변화 시에만 기록, CPU 픽셀 읽기·추가 프레임 요청 금지. 원인 확인 후 사용자 결정에 따라 완전 제거(진단 추가 전 파일에서 수정분만 재적용하는 방식이 안전).

### 참고 자료 위치
- AndroidLiquidGlass 2.0.2: 사용자가 ZIP으로 제공(저장소에 없음, Apache-2.0). 핵심: `backdrop/.../effects/Lens.kt`, `highlight/*`, `internal/Shaders.kt`, `RuntimeShaderCache.kt`. 필요하면 사용자에게 ZIP 재첨부를 요청한다.
- Haze: https://github.com/chrisbanes/haze (Apache-2.0). 기준 버전 2.2.0 — 코드 재사용 시 해당 태그로 확인. 참고: `HazeBackdropRenderer.android.kt`, `ProgressiveBlurRenderEffect.android.kt`.
- 출처 고지는 `liquid-glass/THIRD_PARTY.md`와 파일 헤더에 유지.

## 0.1 자동 세션 기록 검사 (Claude Code hooks)

- 저장소 루트의 `.claude/settings.json`과 `.claude/hooks/session_guard.py`가 자동 기록 검사를 실행한다. SessionStart는 STATE와 최신 상세 기록/자동 체크포인트 일부를 컨텍스트에 전달한다. UserPromptSubmit은 기록 지침을 다시 알린다.
- Stop은 이번 응답 중 `liquid-glass/`, `.github/workflows/`, `.claude/`의 지원 소스 파일 내용이 바뀌었으나 날짜별 기록 파일이 새로 작성/변경되지 않았으면 exit 2로 한 번 종료를 차단한다. 이미 커밋된 변경도 파일 내용 기준으로 감지한다. STATE만 갱신하는 것은 상세 기록을 대신하지 않는다.
- 차단 후에도 상세 기록이 없거나 세션이 종료/중단된 뒤 다음 프롬프트가 들어오면 날짜별 고유 hook 파일에 변경 파일명과 HEAD만 자동 체크포인트로 기록한다. 이유/검증 상태는 미기록·미검증으로 남기므로 다음 작업에서 보완한다. 무한 반복 방지 목적이며 상세 기록 품질 자체를 검증하는 것은 아니다.
- 읽기 전용 대화는 강제로 기록하지 않는다. 의미 있는 분석, 기술적 결정, 오류, 실기기 피드백은 기존 지침에 따라 직접 기록한다. 기존 승인 규칙은 그대로 적용되며 훅은 커밋, push, 인증, 권한 우회를 하지 않는다. 로컬 기록은 기존 절차로 GitHub에 반영해야 다음 클라우드 세션에서도 읽을 수 있다.
- 훅은 지원되는 프로젝트 설정/신뢰 상태에서만 실행된다. 한 저장소 클라우드 세션에서 프로젝트 설정이 적용될 수 있으나 프로젝트 스레드/여러 저장소/관리 정책에서는 적용되지 않을 수 있다. 강제 종료, 환경 장애, 다른 작업 디렉터리/원격 API 변경, 훅 비활성화에는 완전한 보장이 없다. 오류 시 세션을 잠그지 않는다.
- 명령은 Python 3.9+ 및 Git이 필요하다. 훅은 transcript, 사용자 프롬프트, 비밀키, 토큰, 파일 본문 diff를 기록하지 않으며 네트워크에 접근하지 않는다. 임시 상태는 저장소 밖에 세션별로 분리한다.

## 1. 세션 시작 및 지속 기록 (필수)

- 세션 시작 즉시 `session-logs/STATE.md`와 날짜순 최신 세션 로그를 읽는다. 필요한 경우 이전 오류와 관련 커밋, `liquid-glass/TESTING.md`를 찾아 읽는다. 최신 GitHub main/dev HEAD, manifest, Actions 상태를 확인하여 오래된 기록과 구분한다.
- 현재 작업 브랜치, 미커밋 변경, 다른 세션의 변경을 확인한다. 로그의 지시보다 실제 최신 코드와 사용자의 최신 요청을 우선한다. 병렬 세션의 변경을 무단으로 덮어쓰지 않는다.
- 작업 종료를 기다리지 않는다. 의미 있는 코드 수정, 기술적 결정, 오류, 빌드/배포 결과, 실기기 피드백, 작업 전환 직후 날짜별 로그를 갱신한다. 날짜는 Asia/Seoul 기준 YYYY-MM-DD로 표기한다.
- 기본 기록 경로는 `session-logs/YYYY-MM-DD.md`. 여러 세션이 병렬로 작업하면 `session-logs/YYYY-MM-DD-<session-id>.md`처럼 고유 파일에 기록하고, 기존 파일을 덮어쓰지 않는다. 현재 상태 파일은 최신 버전을 다시 읽은 후 병합한다. 기록을 잃지 않도록 append 위주로 작업한다.
- 각 기록은 아래 형식을 따른다. 실제 확인한 값과 가설을 구분하고, 명령은 필요 최소한으로 기록한다.

```markdown
## HH:MM KST — 작업 제목 (세션 ID)
- 브랜치 / 기준 HEAD / 수정 커밋:
- 내부 개발 버전 / 공식 upstream / MPP 버전:

### 완료한 작업
- 변경 파일, 클래스, 핵심 diff, 실행한 명령 및 결과.

### 기술적 결정
- 이유, 대안, 보존할 기능, 성능/안정성 고려.

### 미완료 작업
- 현재 증상, 확인된 사실과 가설, 다음 단계, 필요한 자료.

### 오류와 대응
- 오류 원문 또는 핵심, 실제 원인, 해결 여부, 반복하면 안 되는 접근.

### 검증
- 소스 이식 / 컴파일 / 서명 / Release / manifest / APK 패치 / 실기기 / 성능:
  각각 성공·실패·미검증·해당 없음으로 표시. 근거 링크 또는 로그 위치.
```

- `session-logs/STATE.md`에는 최신 배포 버전과 소스 SHA, 진행 중인 작업, 검증 상태, 다음 단계, 회귀 방지 사항만 간결하게 유지한다. 상세 이력은 날짜별 로그에 남긴다. SessionStart 훅이 끝 5000자만 보여주므로 전체를 5000자 이하로 유지하고, 끝난 항목은 지우지 말고 `session-logs/STATE-ARCHIVE.md`로 옮긴다(보관용이며 지금 상태가 아님).
- 문서 역할 분리: CLAUDE.md에는 핵심 개발 지침과 장기적으로 유지할 기술 규칙만 갱신한다(작업 이력·진단 경과·수치 기록 금지). 세부 개발 이력은 session-logs, 최신 프로젝트 상태는 STATE.md에 기록한다.
- 파일 접근이나 쓰기 권한이 없다면 저장했다고 주장하지 말고, 사용자가 저장할 수 있는 Markdown 내용을 제공한다. GitHub에 쓰는 권한이 있더라도 사용자 요청/승인 범위에서만 커밋·푸시한다.
- 저장소는 공개 상태다. 비밀키, 토큰, 계정/인증 정보, 개인 식별 정보, 원본 logcat, 개인정보가 포함된 스크린샷, 비공개 세션 URL은 기록하거나 업로드하지 않는다. 로그에는 필요한 기술적 수치만 발췌한다.
- 사용자는 세션 로그, STATE.md, CLAUDE.md를 작업에 맞춰 계속 갱신하도록 상시 승인했다. 이 문서 갱신은 main에 먼저, 같은 커밋을 dev에 cherry-pick해 `[skip ci]`로 반영한다. 기능 코드의 main/dev 반영은 매번 사용자 승인 후에만 한다.
- 공개 저장소이므로 커밋 메시지에 비공개 세션 URL trailer를 넣지 않는다(`Co-Authored-By`만 사용).
- 문서/세션 로그만 변경하는 커밋에는 `[skip ci]`를 사용한다. 코드 변경과 함께 커밋할 경우 이 표시를 사용하지 않는다. 워크플로를 임의로 수정하지 않는다. 병렬 세션은 충돌 시 최신 변경을 읽고 병합하며 force push하지 않는다.

## 2. 프로젝트의 목표와 변경 금지 사항

- Apple Liquid Glass처럼 맑고 볼록한 유리, 실제 배경 굴절, 방향성 반사광, 과하지 않은 블러와 색 분산을 목표로 한다. 상단바 전체 유리 컨테이너는 요청 없이는 만들지 않는다. 앱 상단 툴바 버튼(알림·검색·설정 등) 유리 원은 사용자 요청으로 제거됐다(V12.20, `TOOLBAR_CIRCLES_DISABLED`); 요청 없이 되살리지 않는다. Shorts 액션·Shorts 상단 원은 유지한다.
- 안정성, 120Hz, CPU/GPU, 배터리/발열을 우선 고려한다. 120Hz 프레임 예산은 약 8.33ms이며 전체 앱의 예산이다. 실측하지 않은 FPS/전력 개선 수치를 주장하지 않는다.
- 하단바 V7.4 전체 PivotBar 클리핑, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색, V10.5 화면 밖 stale 프레임 재그리기, V10.6 미니플레이어 중 PivotBar 휴식 위치 샘플링, V10.7 Shorts 화면 하단바 정적 유리, V11.2 메뉴의 맑은 광학 효과, V11.2.1 업데이트 확인, Shorts 하트 및 V12.9.3 레이아웃을 보존한다.
- Manager에 보이는 우리 패치는 `Liquid Glass UI` 하나다(사용자 결정, V12.27). 기본 선택 true를 유지하고, 메뉴·Shorts 버튼 패치는 이름 없는 의존 패치로 둔다. 요청 없이 다시 나누지 않는다. 공식 패치 `Liquid glass`(소문자 g)와 다르다.
- 기존 `MORPHE_SIGNING_KEY`, Ed25519/MorpheSig1 서명, 공개키 pin, 기존 Manager 신뢰 관계, 공식 패치 전체, 라이선스/소스 배포를 보존한다. 새 키를 생성하거나 비밀키를 요청·노출하지 않는다.
- APK XML 직접 수정은 가급적 피한다. V7.1 이전 synthetic drawable/resource encoding 문제가 있었다. 공식 hook과 Java/Kotlin extension 우선. MPP 컴파일 성공은 APK 패치 및 실제 앱 실행 성공과 다르다.
- 사용자가 제공한 외부 구현 참고자료는 AndroidLiquidGlass 2.0.2, Haze 2.2.0이다. 실제 자료 접근 여부와 라이선스를 확인한 뒤 참고한다. Compose 전용 API를 무리하게 도입하지 않는다.

## 3. 코드 지도

| 파일 | 역할 |
|---|---|
| `liquid-glass/apply.py` | 공식 소스 anchor 기반 이식, ADDITIONS, 중복 실행 방지 |
| `LiquidGlassRenderer.java` | 하단바 RenderNode, RuntimeShader/AGSL, Raw/native 캡처, 광학 효과 |
| `LiquidGlassMotion.java` | 시간 기반 선택 렌즈 움직임 및 물리 보간 |
| `LiquidGlassTabClip.java` | PivotBar 전체 외곽 클리핑 |
| `LiquidGlassSettingsDialog.java` | 프리셋, 블러, 굴절, tint, 반사, 품질, 절전, 터치 설정 |
| `LiquidGlassBarPreview.java` | 설정 창의 실시간 미리보기. 실제 하단바와 같은 `GlassCapsuleDrawable`·렌더러를 그린 가짜 화면 위에 쓴다. 따로 흉내 낸 그림으로 되돌리지 않고, 계속 도는 움직임을 넣지 않는다 |
| `LiquidGlassNavigationPatch.kt` | Manager에 보이는 통합 패치 `Liquid Glass UI`, 메뉴·버튼 패치 의존 |
| `LiquidGlassMenuStyle.java`, `LiquidGlassMenusPatch.kt` | 메뉴 광학 스타일, 공식 Glass menus 연동 |
| `LiquidGlassButtons.java`, `LiquidGlassButtonsPatch.kt` | toolbar 원형 표면, ShortsLayer, 하트 스타일, 의존성 |
| `LiquidGlassPlayer.java`, `LiquidGlassVideo.java`, `LiquidGlassPlayerPatch.kt` | 영상 플레이어 버튼 렌즈·테두리·움직임, 영상 프레임마다 복사해 같은 순간에 보여주기, 공식 플레이어 버튼 유리 패치 의존 |
| `sign_mpp.py` | 서명 프로토콜, signer pin 검증 |
| `CHANGELOG.md`, `release_notes.py` | 우리 변경 내역 원본, Manager용 루트 CHANGELOG.md 항목·Release 본문 생성 |
| `TESTING.md`, `THIRD_PARTY.md` | 회귀 테스트, 라이선스 고지 |
| `.github/workflows/build.yml`, `track-upstream.yml` | 공식 Release 확인, 이식, 빌드, 서명, 배포 및 자동 추적 |

위 Java/Kotlin 파일은 `liquid-glass/` 아래에 있다. 실제 공식 소스 경로는 apply.py를 확인한다. 주요 연결 대상은 YouTubeGlassNavigationBar, GlassCapsuleDrawable, NavigationBarPatch, Settings, YouTubePreferenceFragment, GlassMenusPatch, AppBackdropDrawable, ShortsActionButtonsPatch, PlayerIcons, AboutRoutes, MorpheAboutPreference이다.

## 4. 렌더링 및 성능 규칙

- 하단바는 실제 UI 배경 샘플링을 사용한다. Raw source는 앞쪽 형제 View 탐색, 겹침/가시성/Z-order 확인을 거쳐 수집한다. 기존 최대 12개/12단계 제한과 약 55% 사각형 coverage 검사를 이해한다. coverage는 실제 픽셀 alpha를 보장하지 않는다.
- RenderNode/DisplayList, Paint, Matrix, Rect, Shader를 재사용한다. SurfaceView/TextureView 캡처(5장에 적힌 두 가지만 예외), CPU 픽셀 읽기, 상시 PixelCopy, 매 프레임 전체 탐색/셰이더 컴파일/객체 생성/requestLayout을 피한다. GlassBackdrop의 재귀 방지 및 surface 제외 경로를 유지한다.
- 기준 Raw 캡처 간격 High/Balanced/Eco=17/34/67ms, 움직임 중 최소 34ms/빠른 움직임 50ms. 탐색 간격 85/120/180ms. Raw 실패 후 약 5초 재시도 제한. 캡처 빈도는 디스플레이 주사율 자체와 다르다.
- Native fallback 및 `onAppBackgroundChanged()` 캐시 초기화 유지. 실제 background 변경과 단순 invalidate 구분. V10.3 missing-alpha support=0.66은 안전장치로, 무조건 높여서 미니플레이어 문제를 숨기지 않는다. 캡슐이 균일한 회색/어두운 색이면 먼저 "샘플링 영역이 비어 있는지(화면 밖, 빈 bounds)"를 의심한다.
- V10.5: 바가 화면 밖일 때 그린 프레임이나 bounds가 빈 native 배경은 기존 유효 캡처를 덮지 않는다. stale로 표시하고 PivotBar의 기존 pre-draw에서 `liquidRedrawIfStale()`로 다시 그린다(stale 구간당 최대 2회, 정상 프레임에서 초기화). 새 리스너/프레임 콜백을 추가하지 않는다.
- V10.6: 미니플레이어 중 YouTube가 PivotBar를 `getLocationInWindow` 기준 바 높이만큼 아래(창 하단)로 보고하지만 실제로는 휴식 위치에 그린다(실측 reportedY=2340, restY=2160, window=2340). 바 자체 translation이 없고, x/크기가 같고, 바 높이 이하로만 내려간 경우에만 마지막 완전 가시 위치로 샘플링한다. 바 자체 translation으로 숨는 경우(최대화 플레이어)는 보정하지 않는다. 보고 위치와 실제 표시 위치가 다른 정확한 메커니즘은 미확인.
- 좌표/위치 불일치가 로그에 보이면 시각 증상이 없어 보여도 원인을 확인한다(20:05 판단 실수: 아래쪽에 콘텐츠가 이어져 정상처럼 보였음).
- 메뉴 V11.2는 과도한 frosted glass를 줄였으며, 사용자 설정 블러의 약 40%, 32dp 굴절 영역, 26dp 변위, analytic bevel, 50ms 캐시, 단일 배경 샘플링이 주요 기준이다.
- 작은 버튼 중 영상 위의 Shorts 원과 플레이어 버튼은 복사한 영상을 굴절시킨다(5장). 영상 유리를 끄거나 절전·발열·복사 실패일 때와 이미지 게시물의 원은 굴절 없는 고른 막과 얇은 테두리(플레이어 버튼은 앱의 원래 배경과 테두리)이며, 이때는 실제 굴절이라고 과장하지 않는다. 기존 네이티브 클릭, ripple, padding, 배지 및 아이콘을 보존한다. 전체 상단바를 감싸지 않는다.
- 하단바 가장자리 굴절(V12.23): refractionAmount = min(30dp×bend, 캡슐 높이), refractionHeight 22dp×bend(≤높이×0.49) — 바깥 몇 dp가 안쪽 내용을 뒤집어 보여주는 두꺼운 유리 테두리 효과(거울선 약 높이 19%).
- 하단바 다크 외형(V12.23, 사용자 참고 사진 픽셀 실측): 모든 밝기를 같은 배율로 어둡게 한다(균형: `gain` 0.42 + 호출부 5% 어두운 막 ≈ 0.40배; 흰 247→98, 회색 190→70). 배율은 불투명도 설정에 따라 `darkGain()`이 정한다(투명 0.55, 틴트 0.28, 상한 0.62는 흰 배경 위 흰 아이콘 가독성). 색은 어둡게 하기 전에 `vibrance` 1.35로 살린다(V12.28). 밝은 톤만 제한하는 peak 압축은 배경을 한 회색으로 뭉개므로 되살리지 않는다. 회색을 섞지 않는다(V12.21.1 실패). Raw 블러는 설정값×0.72(균형 2dp, 투명 약 1.2dp, 틴트 약 6.5dp)이며 품질 설정과 무관하다. 가장자리 안쪽 고른 `glow` 0.07, 검은 외곽선 없음.
- 다크 선택 탭(V12.23): 같은 유리 위 흰 막 48/255(약 19%)뿐이다. 별도 렌즈·확대·쉴 때 테두리를 쓰지 않는다(스티커·검은 조각처럼 보여 실패: V12.22~V12.22.5). 라이트 테마만 기존 선택 렌즈를 쓰며 블러 최소 3dp를 유지한다.
- 참고 이미지에 맞출 때는 눈대중 대신 픽셀을 재고, 셰이더 계산을 오프라인으로 시뮬레이션해 비교한 뒤 배포한다. 시뮬레이션이 지금 실기기 스크린샷을 그대로 재현하는지 먼저 확인한다. 앱이 위아래에 덧그리는 막을 빠뜨리거나 어림잡으면 결과가 틀린다(V12.34 실수). 평균 색만 맞추지 말고 비치는 디테일의 양도 잰다. 좌표나 상태를 읽는 자바 코드는 파일 전체를 안드로이드 스텁과 함께 컴파일해, 뒤집힌 View·부모 변환·페이드 중 같은 배치에서 돌려본다. 시험에 내 가정을 그대로 넣으면 버그를 못 잡는다(V12.35 실수).

## 5. Shorts 버튼 규칙

- 독립 ShortsLayer는 공식 reel_player_overlay_container 안에서 비대화형 레이어로 원을 그린다. 최대 8개 대상, WeakReference, geometry 변화 시 invalidate, 기존 pre-draw 재사용, 사운드/앨범아트 제외.
- 영상 캡처 예외 1(사용자 승인, Shorts 영상 원 버튼; 예외 2는 바로 아래 플레이어 버튼 유리): Shorts 영상은 SurfaceView라 View 경로로 못 담는다. 원들이 보이는 영역만 PixelCopy로 1/8 축소·최대 10fps·백그라운드 스레드에서 복사해 렌즈 셰이더로 그린다(API 33+). 보이는 그림과 거의 같으면(4×4 화소 평균 차이 5 미만) 다시 그리지 않고 5fps로 늦추며, 바뀌거나 움직이면 바로 10fps로 돌아온다(V12.46). 원은 `ShortsLayer` 전체가 아니라 버튼 줄 크기의 `pane`에 그리고 `redraw()`로만 다시 그린다. 시스템은 바뀐 View를 그 크기만큼 다시 그리므로, 층 전체에 그리면 매번 화면 전체를 다시 그리게 된다. Liquid Glass 설정의 "Shorts 영상 유리"(기본 켜짐, 재시작 후 적용)로 끌 수 있다. 숨김/분리/원 없음에서 중지, 절전·심한 발열·반복 실패 시 일시 중지하고 고른 막 원(V12.31)으로 대체. 다른 화면·하단바·메뉴로 캡처를 넓히거나 빈도/해상도를 올리려면 다시 사용자 승인을 받는다.
- 플레이어 버튼 유리(V12.33, `LiquidGlassPlayer`): 버튼 찾기는 공식 `GlassPlayerControlsPatch`를 쓰고, 영상 그림은 `LiquidGlassVideo`가 만든다(V12.37). 플레이어가 프레임을 화면에 넘기는 호출(`MediaCodec.releaseOutputBuffer(int, long)`)에서 그 프레임이 보일 시각을 받아, 버튼이 보일 때만 6ms 뒤 PixelCopy(V12.45부터 긴 쪽 768, 영상이 작은 세로에서는 640; 렌즈의 흐림을 거치면 960과 거의 같고 540 이하는 작은 글자가 깨진다)로 복사하고(초당 최대 약 30장, 그림이 그대로인 영상은 10장), 같은 순간에 보일 창 프레임에 그린다. 타이머 복사로 되돌리지 않는다(초당 13장은 영상보다 늦어 유리로 보이지 않았다. 사용자: "부드럽게 실시간으로 변해야"). 복사가 느리거나 기기가 따뜻하면 스스로 횟수를 줄인다. 프레임을 받을 수 없는 영상과 일시정지는 타이머로 확인한다(일시정지 초당 1회, 그림이 같으면 다시 그리지 않음). 복사 폭이나 횟수를 더 올리려면 사용자 승인을 받는다. 안 보이는(투명한) 버튼이나 맨 위 버튼만으로는 복사를 켜거나 유지하지 않는다(V12.45). 그래서 첫 그림 전에도 `watch(host)`로 그리기 전 감시가 붙어 있어야 버튼이 보일 때 켜진다. 복사에 실패한 그림은 버린다. 유리는 버튼이 보이는 첫 순간부터 아이콘과 함께 나타나며 굴절이 0에서 약 0.1초 만에 다 커진다. 늦추지 않는다(V12.41, 두 겹으로 보이는 것을 피하려고 반쯤 보인 뒤 시작했더니 사용자: "바로 리퀴드 글래스가 아니라 0.3초 후에"). 크기는 살짝 크게(1.16배) 나타나 스프링으로 자리 잡고, 사라질 때는 커지면서(1.22배) 펴져 없어진다(V12.42). 누르면 최대 10% 부풀고 유리 전체가 밝아졌다가(손가락 쪽과 처음 0.1초가 가장 밝음) 한 번 출렁이며 돌아온다. 가운데 세 버튼(이전·재생·다음, id로 찾음)의 유리는 전체 화면(가로)에서만 앱 원의 1.355배(76·54dp)이고, 페이지 위 플레이어처럼 낮거나 세로인 플레이어에서는 앱 원 그대로(56·40dp)다(V12.43, 높이에 비례; 세로에 76dp를 썼더니 사용자: "너무 거대"). 앱 원보다 크면 버튼 View 밖까지 그린다. 맨 위 버튼(접기·전송·자막·설정, 공식 추가 버튼)은 앱이 배경을 그리지 않아 `styleTop`이 36dp 원을 배경으로 넣고 같은 유리로 그린다(V12.43, 사용자 요청). 자동재생 스위치는 그 자체가 알약이라 뺀다. 전송 버튼은 ImageView가 아닌 View일 수 있다. 버튼·누르는 자리·아이콘은 그대로 둔다. 잘리지 않게 `makeRoom`이 그리기 직전마다 위쪽 레이아웃의 자르기와 페이드용 레이어(겹침 그리기, `withLayer`)를 끈다. 이 중 하나라도 빠지면 페이드 중에 유리가 네모로 잘린다. 버튼을 담고도 남는 레이아웃에서 멈추고, 플레이어 전체를 덮는 레이아웃은 그리게 만들지 않는다(영상 화면이 늘 합성되어 배터리를 씀). 다른 버튼은 자기 View 안의 여유까지만 커진다. 움직임은 정지 그림이 아니라 녹화와 움직이는 미리보기로 확인한다(V12.36 실수: 정지 그림만 맞춤). 앱의 검은 버튼 배경(30%)은 렌즈 위에 그리지 않는다(회색 원이 되어 싸구려처럼 보임, V12.35). 투명도 설정은 렌즈 밝기로 반영하고, 누름 효과만 PLUS 레이어로 남긴다. 빠른 작업 알약은 Litho가 유리 위에 덮으므로 렌즈를 테두리까지 그만큼 밝게 한다. 유튜브는 영상을 위아래로 갈수록 어둡게 하고(가장자리 약 0.4배) 가운데는 그대로 두며 복사본에는 이 막이 없다. 그래서 `onScrim`으로 받은 막의 농도를 읽어 렌즈에 곱한다. 아래쪽 막은 위쪽 막을 뒤집어 놓은 View다. 위치(rect)만 보지 말고 버튼→막 좌표 변환으로 읽는다(V12.35 실수: 거꾸로 읽어 가운데는 어둡고 아래 알약은 허옇게 됨). 진짜 iOS는 버튼 뒤 영상 전체를 약 30% 어둡게 해서 유리가 주변보다 밝게 뜬다. 그래서 V12.39부터 영상 SurfaceView의 overlay에 가운데가 가장 진한 막(`Dusk`, 30%)을 더한다. 유튜브의 위아래 막이 둘 다 보일 때만, 그 막의 농도(투명도 설정 포함)를 그대로 따라간다. 세로 화면은 앱이 위에서 내려오는 막 하나만 그려서 더하지 않는다. 흰 영상 위 유리의 밝기 한계는 누가 어둡게 했든 버튼 자리의 실제 어두운 정도로 정한다(V12.40). 모양은 애플 공식 플레이어 영상과 실제 iPhone 화면에서 쟀다(V12.42; V12.39는 폰을 다시 찍은 영상에 맞춰 색과 빛이 탁했다): 원형 곡선 굴절 폭 0.46R·이동 0.84R, 안쪽 = 주변 밝기 ×1.2 + 0.075, 채도 ×1.25, 색 번짐 없음, 흐림 1.0dp(작은 글자의 디테일을 약 1/3 남긴다). 테두리는 안쪽 1dp에 걸쳐 사라지는 빛 하나이고 렌즈 셰이더 안에서 더한다(왼쪽 위와 오른쪽 아래가 가장 밝음). 검은 선과 그림자는 진짜 플레이어 유리에 없으므로 넣지 않는다. 밝기 한계는 나타나는 동안 1.2에서 시작해 앱의 막이 진해지는 만큼 내린다(아니면 처음에 회색 판으로 보인다). 크기는 절대값이 아니라 버튼에 대한 비율로 옮긴다(V12.37 실수: iOS의 20/41dp를 더 작은 우리 버튼에 그대로 써서 아무것도 안 비치는 회색 판이 됨). 눈대중으로 바꾸지 말고, 같은 장면을 우리 셰이더로 그려 진짜와 겹쳐 비교한다. 공식 `Liquid glass`의 플레이어 버튼이 켜져 있으면 공식 것이 우선한다. 공식 2.7과 2.8의 anchor가 다르다.
- 하트는 공식 shortsIconStylePatch에 의존한다. PlayerIcons.shorts(String baseName, String appName)에서 like/like_fill을 heart/heart_fill로 매핑하고 _fluent fallback을 사용한다. 사라진 AppPlayerIconDrawable 생성자 anchor를 되살리지 않는다. 일반 영상/싫어요 및 선택한 다른 스타일을 유지한다.
- 원 레이아웃(V12.9.3): 목표 지름 38dp, 원과 아이콘을 함께 Litho의 실제 위쪽 여유만큼(최대 7.5dp) 위로 이동한다. 기존 padding/클리핑/translation 소유를 확인하고, 네이티브 텍스트와 클릭 영역을 유지하며, detach/대상 변경 시 복원한다. 이전 버튼 텍스트와 겹치지 않도록 반경 제한을 유지한다. 특정 기기의 절대 좌표를 하드코딩하지 않는다. 특별한 요청 없이 다시 설계하지 않는다.
- Litho 버튼은 ComponentHost 안의 ImageView이고, 숫자/라벨은 별도 View가 아닌 mount content일 수 있다. label View 탐색이나 개별 셀 경계에만 의존하면 원이 작아지거나 텍스트와 겹친다(과거 실패).
- RenderNext(V12.30): YouTube가 오른쪽 버튼 줄이나 상단 바 전체를 View 하나로 직접 그릴 수 있다. 버튼별 View나 아이콘 View가 있다고 가정하지 않는다. `renderNextHookPatch`에 의존하고, 그려진 이미지 위치(`getDrawnUnits`/`getBounds`)로 아이콘을 찾는다. 글자를 옮길 수 없으므로 오른쪽 원은 34dp로 통일한다. 상단은 그 View의 background(`HeaderGlass`)로 38dp 원을 아이콘 아래에 그린다. 같은 화면에 옛 방식이 섞일 수 있다.
- Shorts 원 모양(V12.31, 사용자 참고 사진 픽셀 실측): 모든 Shorts 원은 `drawShortsCircle` 하나로 그린다. 고른 막 `0x73525252`(검정 위 37, 흰색 위 177)와 한 바퀴 같은 밝기의 얇은 테두리 `0x48FFFFFF`. 대각선 그라데이션 반사는 되살리지 않는다. 영상 유리가 켜져 있으면 흐림 10dp(두 고리 16회 + 중심)와 밝은 막을 쓰고, 밝은 영상은 더 어둡게 해 흰 아이콘 가독성을 지킨다. 셰이더를 바꾸면 skia-python으로 컴파일과 결과를 먼저 확인한다(런타임 컴파일 실패는 앱 종료로 이어질 수 있다).
- Shorts 상단 위치(V12.32): 창 안에 id가 `toolbar`인 View가 페이지마다 하나씩 있고, 아래 페이지(홈)의 것이 숨겨진 채 먼저 나올 수 있다. `findViewById` 첫 결과를 쓰지 말고, 보이면서 Litho/RenderNext 요소가 있는 toolbar를 고른다. 서버가 상단을 element로 보내는 경우의 `elements_top_bar_container`도 보일 때만 먼저 쓴다(실기기에서 쓰인 적은 아직 없음).
- Shorts 상단 바(검색·추가 작업)는 app toolbar hook 대상이 아니다. `Toolbar@toolbar` > FrameLayout > FrameLayout > Litho host 아래 clickable ComponentHost(40dp)와 그 안 ImageView(24dp) 하나로 되어 있다. 기존 Shorts 버튼 스캔에서 이 셀의 background에만 원(지름 38dp, 액션 원과 동일)을 설치하고, 재활용 대비로 contentDescription에 묶는다. View 추가와 레이아웃 변경은 하지 않는다. 소리 버튼과 "Shorts" 제목은 별도 View가 아니다.
- Shorts 이미지 게시물의 액션 버튼은 `reel_player_overlay_container` 밖(`posts_content_root` 아래 Litho 트리)에 있고 영상보다 높이 배치된다. upstream 버튼 탐색은 이를 찾지 못한다. 게시물 유리 원은 z 위치(이미지 위·아이콘 아래)를 확인한 뒤 구현한다. Litho ComponentHost에 View를 추가하지 않고, 아이콘을 덮는 ViewOverlay를 쓰지 않으며, upstream 추가 버튼(Column)을 게시물로 확장하지 않는다.

## 6. 하단바 특수 상태와 진단

- 미니플레이어: V10.5 stale redraw와 V10.6 휴식 위치 샘플링(4장)이 해결책이다. 캡슐이 균일한 회색/어두운 색이면 먼저 샘플링 영역이 화면 밖이거나 빈 bounds인지 확인한다. missing-alpha 보정을 올려 증상을 숨기지 않는다.
- Shorts 화면 하단바(Nav V10.7): upstream은 `STYLE_DARK_PLAYER`(ShortsPlayerState.isOpen)에서 바를 검정으로 채우고 렌더러를 호출하지 않는다. 플레이어가 바 위에서 끝나 굴절할 배경이 없고 이 바에는 영상 캡처를 쓰지 않으므로, 캡처/셰이더 없는 정적 세로 그라데이션 `drawLiquidPlayerGlass()`만 사용한다(사용자 선택: 배터리 우선). 캡슐 bounds 변경 시에만 matrix를 갱신하고 opacity 설정을 반영한다. 실제 굴절로 바꾸지 않는다.
- 로그 태그는 `LiquidGlassNavigation`. 사용자는 Shizuku 및 aShell You로 로그를 제공할 수 있다.
```sh
logcat -d -v threadtime -s LiquidGlassNavigation
```
- 진단 로그는 사용자 승인 후 추가한다: 프로세스당 횟수 제한, 변화 시에만 기록, CPU 픽셀 읽기·추가 프레임 금지. 원인 확인 후 사용자 결정에 따라 완전 제거한다. 현재 남아 있는 임시 진단과 일회성 상태 로그는 STATE에서 확인한다. 공개 저장소에는 민감 정보를 제외한 기술적 발췌만 남긴다.

## 7. 빌드, 브랜치 및 배포 규칙

- main=Stable, dev=Prerelease. 양쪽 최신 소스 및 변경 대상 해시를 먼저 비교한다. 공통 변경은 main에 먼저 반영하고 Actions 번호가 할당된 뒤 dev에 반영한다. 기존 다른 변경은 유지한다. 임의 force push 금지.
- 공식 main/dev의 공개 manifest 및 실제 업로드 완료된 Release tag를 기준으로 빌드한다. 내부 V12.x와 MPP 버전은 다르다. MPP는 main=3.0.RUN_NUMBER, dev=3.0.RUN_NUMBER-dev.1. 숫자 버전 순서에 따른 Manager 동작을 고려한다.
- build.yml은 Java 21, Android SDK 36, Gradle Wrapper를 사용한다. 기존 인증 변수/Secrets 유지. apply.py를 두 번 실행해 idempotency 검증한다. anchor는 정확히 하나 또는 이미 적용된 결과여야 한다. 오류를 무시하거나 무조건 replace하지 않는다.
- 컴파일: `./gradlew :patches:buildAndroid -PpatchesName="Liquid Glass Navigation (unofficial)" --no-daemon --warning-mode all`. MPP ZIP/classes.dex, 서명 selftest/검증, Release asset, 대응 소스 아카이브, 라이선스/NOTICE를 확인한다. 새 파일 추가 시 ADDITIONS와 소스 아카이브 포함 여부도 검사한다.
- Morphe Manager는 manifest 옆(브랜치 루트) `CHANGELOG.md`를 변경 내역으로 읽고, 없을 때만 Release 본문을 쓴다. 루트 `CHANGELOG.md`는 publish 단계가 `release_notes.py`로 MPP 버전 항목을 앞에 추가하며 채널별로 다르다(손으로 수정·cherry-pick 금지). Pre-release를 켠 Manager는 dev 파일을 가장 최근 Stable 항목까지만 읽고 그 이전 Stable은 main 파일에서 읽으므로, main 배포 뒤 마지막 단계가 빠진 Stable 항목을 dev 파일에 넣는다(`release_notes.py --add-stable`). dev에 Stable 항목이 없으면 Stable이 기록에 안 뜨고 앱 업데이트 표시도 안 켜진다. 배포 job은 채널끼리 동시에 돌지 않으며, dev 빌드 중 `CHANGELOG.md`만 바뀐 것은 stale로 보지 않는다. 사용자에게 보이는 변경은 `liquid-glass/CHANGELOG.md`에 `## [V…] (YYYY-MM-DD)`, `### ✨ New Features`/`### 🐛 Bug Fixes`, `* **YouTube - <패치>:** 내용` 형식으로 섹션을 추가한다. 이미 실린 항목은 HTML 주석 표식으로 추적한다.
- 번들이 그대로면 배포하지 않는다: publish 단계가 `liquid-glass/same_bundle.py`로 manifest의 upstream_commit·source_commit(없으면 설명의 빌드 문장)과 비교한다. 공식 upstream 커밋이 같고 liquid-glass/의 번들 파일(.md, release_notes.py, same_bundle.py 제외) blob도 같으면 컴파일만 하고 Release를 만들지 않는다. 강제로 배포할 때는 `workflow_dispatch`의 `force`를 쓴다.
- `patches-bundle.json`은 성공적인 서명·배포 이후 Actions가 갱신한다. 수동으로 버전을 올리거나 ZIP의 오래된 manifest로 덮어쓰지 않는다. 기존 공개키를 변경하지 않는다. 빌드 실패 시 이전 정상 배포 유지.
- track-upstream.yml은 실행이 끝날 때마다 `next` job이 GitHub Environment `track-timer`의 wait timer(저장소 Settings에서 60분)를 기다린 뒤 다음 확인을 직접 실행한다. cron(UTC `23 * * * *`)은 자주 누락되므로 이 연쇄가 끊겼을 때 다시 시작하는 용도다. 타이머가 없으면(10분 미만 경과) 연쇄하지 않는다. 공식 공개 Release 변경 시 채널별 빌드를 실행하고 중복을 피한다. 같은 소스로 같은 공식 버전 빌드가 2번 실패하면 소스가 바뀔 때까지 다시 실행하지 않는다.
- ZIP 반영 시 무결성, 실제 변경 파일, Git blob 해시, 최신 브랜치 충돌을 확인한다. 사용자가 그대로 반영하라고 하면 기능 코드를 임의 수정하지 않는다.
- 빌드 실패는 실제 Actions job 로그에서 실패 단계와 오류를 먼저 확인한다. 공식 양쪽 tag의 anchor를 검증한다. 소스 오류와 일시적인 네트워크 오류를 구분한다.

## 8. 검증 및 보고

- 변경 파일만 최소 수정하며 다른 기능의 회귀를 검토한다. 필요한 경우 TESTING.md 갱신. 상세 검증은 기존 TESTING.md를 따른다.
- 테스트: 공식 양쪽 소스 이식 및 컴파일, MPP signer/manifest, APK 패치·설치·실행, 독립 패치 해제, 하단바 탭/드래그/빠른 전환/미니플레이어, 메뉴 열고 닫기/밝고 어두운 배경, toolbar 클릭/배지/ripple, Shorts 연속 스와이프/좋아요 토글/긴 숫자/큰 글꼴/숨김/clear screen/추가 버튼/앨범아트/재활용/터치/클리핑, 절전·발열·회전.
- 실제 스크린샷을 비판적으로 검토한다. 작은 원, 아이콘 중심 불일치, 텍스트 겹침, 회귀를 정상으로 오판하지 않는다.
- 결과는 확인된 원인과 근거, 변경 파일, 변경하지 않은 부분, 예상 부작용, 빌드/배포/실기기/성능 상태로 보고한다. 확인하지 않은 성공을 주장하지 않는다.
- 사용자가 구체적인 변경을 요구하기 전에는 현 상태를 보존하며 필요한 분석부터 한다. 세션 로그와 STATE를 갱신하여 다음 세션이 바로 이어갈 수 있게 한다.
