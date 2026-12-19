[English](README.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh-Hans.md) | [繁體中文](README.zh-Hant.md) | [Español](README.es.md) | [Русский](README.ru.md)

<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Morphe Patches. TV 플레이어에서 에피소드를 재생하면 Skip Intro 버튼이 슬라이드로 나타나고 재생 헤드가 인트로를 건너뛴다.">
</picture>
</p>

Stremio와 Vimu에서 인트로, 지난 내용 요약(recap), 크레딧을 건너뜁니다. 어떤 데이터베이스도 시간을 기록하지 않은 에피소드까지 포함해서요. 이 패치는 기기 내 스킵 감지, 스트림 자동 선택, 작품별 오디오·자막 기억, SDH 자막 필터(SDH: 청각 장애인용 자막), 외부 플레이어 연동을 추가합니다. Android TV용으로 만들었고 1.7부터는 휴대폰도 지원합니다. Morphe 앱 패처로 직접 APK에 적용하세요.

> **이 포크에 대해.** [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches)의 포크로, Stremio 휴대폰 2.7.1 지원과 세 가지 플레이어 기능을 추가합니다:
> * [기기에서 자막 불러오기](#load-subtitles-from-device): 플레이어의 자막 패널에서 휴대폰 저장소의 `.srt`, `.smi`, `.ass`, `.ssa`, `.vtt` 파일을 선택합니다.
> * [자막 글꼴 폴더](#subtitle-font-folder): ASS/SSA 자막이 휴대폰의 폴더에 있는 글꼴을 사용하도록 합니다.
> * [ASS 자막과 ExoPlayer 오디오](#exoplayer-audio-with-ass-subtitles): 실험적 "SSA / ASS Subtitles" 옵션이 켜져 있어도 DTS·TrueHD 오디오가 무음이 되지 않습니다.
>
> 그 밖의 모든 기능은 업스트림 그대로입니다.

<a id="at-a-glance"></a>
## 한눈에 보기

| 기능 | 얻는 것 | 켜는 곳 |
|---|---|---|
| [Fingerprint Lookahead](#fingerprint-lookahead) | 온라인 소스가 다루지 않는 에피소드의 스킵 시간을, 이전 에피소드를 보는 동안 시즌 오디오로 계산합니다. | Mod settings, `Fingerprint Lookahead` (기본값 꺼짐) |
| [챕터 기반 스킵 소스](#chapter-aware-skip-sources) | 인트로·요약·크레딧을 파일의 챕터에서 먼저 찾고, 그다음 이 프로젝트의 타임스탬프와 온라인 소스 4곳을 사용합니다. | `Intro Skip` 패치 |
| [챕터 빌려오기](#borrowed-chapters-with-audio-proof-alignment) | 챕터가 없는 릴리스에 다른 릴리스의 인트로·크레딧 표시를 복사합니다. 오디오로 두 파일이 같은 작품임이 확인된 경우에만요. | Mod settings, `Borrow chapters from other releases` (기본값 꺼짐) |
| [애니 주제가 매칭](#anime-theme-song-matching) | 애니메이션 인트로와 크레딧을 작품의 공식 주제가로 찾습니다. 에피소드 하나만으로 동작합니다. | `Fingerprint Lookahead`와 함께 실행 |
| [조기 아웃트로 가드](#early-outro-guard) | 이른 아웃트로가 "Skip intro"로 제안되지 않습니다. | 항상 켜짐 |
| [최적 스트림 자동 선택](#auto-pick-best-stream) | 재생을 누르면 선택 목록 없이 최적의 스트림이 바로 시작됩니다. | `Auto-pick best stream` 패치 (기본값 켜짐) |
| [작품별 트랙 기억](#per-show-track-memory) | 오디오·자막 언어를 한 번만 고르면 이후 그 작품의 모든 에피소드가 그 설정으로 시작합니다. | `Remember tracks per show` 패치 |
| [외부 플레이어 연동](#external-player-hand-off) | 에피소드, 재생 위치, 자막을 외부 플레이어로 넘깁니다. 진행률이 돌아오고 다음 에피소드도 그 지점에서 시작합니다. | `External player progress` 및 `Binge with external players` 패치 |
| [기기에서 자막 불러오기](#load-subtitles-from-device) | 플레이어의 자막 패널에서 휴대폰 저장소의 자막 파일을 일반적인 모든 인코딩으로 불러옵니다. | `Load subtitles from device` 패치 (기본값 켜짐) |
| [자막 글꼴 폴더](#subtitle-font-folder) | ASS/SSA 자막이 지정한 글꼴을 선택한 폴더에서 찾아 그 글꼴로 렌더링됩니다. | `Subtitle font folder` 패치 (기본값 켜짐) |
| [ASS 자막과 ExoPlayer 오디오](#exoplayer-audio-with-ass-subtitles) | "SSA / ASS Subtitles"가 켜져 있어도 ExoPlayer에서 DTS·TrueHD가 재생됩니다. | `Fix ExoPlayer audio with ASS subtitles` 패치 (기본값 켜짐) |
| [스포일러 가리기](#spoiler-shield) | 다음에 벌어질 일을 보지 않고 시리즈를 둘러봅니다. | `Hide spoilers` 패치 |

<a id="install"></a>
## 설치

1. Morphe Manager에서 이 패치 소스를 추가합니다: https://morphe.software/add-source?github=KW1J/stremio-morphe-patches
2. Stremio 또는 Vimu를 선택하고 "Intro Skip" 등 원하는 패치를 고릅니다.
3. APK를 패치한 뒤 설치합니다.

**원본 Stremio 앱은 그대로 두세요.** 패치된 APK는 기본적으로 기존 Stremio 설치를 대체합니다. `Side-by-side install` 패치(기본값 꺼짐)를 켜면 원본 앱과 나란히 "Stremio Morphe"(`com.stremio.one.morphe`)로 설치됩니다.

**순정 Vimu 12.00 APK를 패치하세요.** 서드파티가 미리 손댄 APK는 쓰지 마세요. 이런 APK에는 이 패치가 제거하지 못하는 추가 무결성 검사가 들어 있습니다. 순정 Vimu는 서명 인증서가 바뀌어도 종료되므로, 재서명한 빌드가 실행되도록 `Re-sign check (Vimu)` 패치를 켜 두세요.

**Mod settings를 여세요.** 모든 패치 옵션은 Mod settings 화면에 있습니다:
* **Android TV:** Stremio 설정 상단 행에서 Mod settings를 선택하거나, 리모컨의 `MENU` 키를 누릅니다.
* **휴대폰:** 홈 화면의 Stremio 아이콘을 길게 누릅니다.

<a id="supported-versions"></a>
## 지원 버전

이 포크는 Stremio 휴대폰 2.7.1을 권장합니다. 2.7.1에서 기본 선택은 Stremio 패치 15개를 적용하며, `Side-by-side install`과 `Hide spoilers`는 기본적으로 꺼져 있습니다. 2.7.1 이전 버전은 업스트림에서 물려받은 것으로 실험적 대상으로 여전히 패치할 수 있지만, 이 포크의 새 패치는 2.7.1에서만 빌드하고 테스트했습니다.

| 앱 | 버전 | 비고 |
|---|---|---|
| Stremio TV (`com.stremio.one`, Android TV) | 1.6.12 | 지원이 가장 안정적인 빌드. 모든 기능, 정확한 탐색, 진행 바의 스킵 표시를 지원합니다. |
| Stremio TV | 1.10.4 | `arm64`, `armeabi-v7a` 빌드. |
| Stremio TV | 1.12.0 | `arm64`, `armeabi-v7a`(번들). |
| Stremio 휴대폰 (`com.stremio.one`, 터치 UI) | 2.4.0, 2.5.0 | 터치 스킵 버튼. Mod settings는 런처 바로가기에서 엽니다. |
| Stremio 휴대폰 | **2.7.1** | 이 포크의 권장 대상(`arm64-v8a`, 버전 코드 23845729). 기기에서 자막 불러오기, 자막 글꼴 폴더, ExoPlayer ASS 오디오 수정이 추가됩니다. |
| Vimu Media Player (`net.gtvbox.videoplayer`) | 12.00 | Vimu 전용 패치 7개. |

1.6.12를 제외한 모든 Stremio 버전에서는 스킵이 키프레임에 맞춰져 1~2초 일찍 이동하고, 진행 바에는 스킵 표시가 나타나지 않습니다. 버전별 자세한 내용은 [기능 가이드](docs/FEATURES.md)를 참고하세요.

<a id="features"></a>
## 기능

<a id="fingerprint-lookahead"></a>
### Fingerprint Lookahead

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="4화를 재생하는 동안 5화의 오디오 지문이 만들어진다. 2화와 3화의 오디오 파형이 그 위로 밀려와 정렬되고, 세 파일이 공유하는 구간이 인트로로 표시된다.">
</picture>
</p>

어떤 데이터베이스도 시간을 기록하지 않은 에피소드 — 신작, 마이너 작품, 온라인 소스에 색인되지 않은 파일 — 에도 Skip 버튼이 나타납니다. 다음 에피소드는 시청하는 동안 백그라운드에서 분석되므로, 재생을 시작할 때 인트로와 크레딧 정보가 이미 준비되어 있습니다.

저희가 확인한 바로는 Fingerprint Lookahead가 Android TV용 Stremio에서 유일한 기기 내 스킵 감지 기능입니다. <img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio는 비디오 파일에 저장된 챕터와 온라인 데이터베이스 세 곳을 읽을 뿐 스스로 감지하지는 않습니다. Jellyfin Intro Skipper는 플레이어가 아니라 미디어 서버에서 감지합니다.

별도의 백그라운드 프로세스가 다음 에피소드의 시작과 끝에서 오디오 지문을 만들고, 같은 작품의 다른 에피소드와 대조해 다른 에피소드가 최소 2개 일치하면 인트로나 크레딧으로 보고합니다. 감지된 시간은 다른 모든 소스보다 낮은 우선순위를 가지며 Auto/Manual 설정을 따릅니다.

**<img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper와 비교.** 배포된 v1.8.0 감지기와 기본 설정의 Intro Skipper v12.0.6.0을 같은 150개 에피소드(인트로·크레딧)에 실행하고, 같은 수동 검증 시간과 대조했습니다. 잘못된 스킵은 본편을 1초 넘게 잘라낸 경우를 말합니다.

**실수로 건너뛴 본편 시간, 초 단위 (낮을수록 좋음)**

| 작품 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 서양 시리즈, 72개 에피소드 | **45.6** | 2,052.2 |
| 튜닝에 쓰지 않은 서양 작품, 18개 에피소드 | **0.0** | 21.4 |
| 한국 드라마 세트 1, 36개 에피소드 | **124.8** | 1,567.0 |
| 한국 드라마 세트 2, 18개 에피소드 | **104.6** | 1,269.3 |
| 한국 드라마 세트 3, 6개 에피소드 | **42.8** | 70.0 |

**잘못된 스킵 (낮을수록 좋음)**

| 작품 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 서양 시리즈, 72개 에피소드 | **6** | 46 |
| 튜닝에 쓰지 않은 서양 작품, 18개 에피소드 | **0** | 8 |
| 한국 드라마 세트 1, 36개 에피소드 | **18** | 42 |
| 한국 드라마 세트 2, 18개 에피소드 | **8** | 29 |
| 한국 드라마 세트 3, 6개 에피소드 | 5 | 5 |

**찾은 인트로·크레딧 (높을수록 좋음)**

| 작품 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 서양 시리즈, 72개 에피소드 | 50 | **55** |
| 튜닝에 쓰지 않은 서양 작품, 18개 에피소드 | **17** | 16 |
| 한국 드라마 세트 1, 36개 에피소드 | **16** | 8 |
| 한국 드라마 세트 2, 18개 에피소드 | **4** | 0 |
| 한국 드라마 세트 3, 6개 에피소드 | 0 | **6** |

Intro Skipper는 두 세트에서 인트로와 크레딧을 더 많이 찾았지만, 그 대가로 위에 나온 잘못된 스킵이 있었습니다. 서양 시리즈에서는 Intro Skipper가 55개, Fingerprint Lookahead가 50개를 찾았습니다. 세 번째 한국 드라마 세트에서는 Intro Skipper가 6개, Fingerprint Lookahead가 0개를 찾았습니다.

**<img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0과 비교, 인트로만.** 이 테스트는 v1.8.1 감지기로 마지막 소규모 업데이트 직전에 진행했습니다. 두 도구 모두 같은 오디오와 같은 수동 검증 시간을 사용했고, 시즌당 6개 에피소드인 32개 작품의 인트로 183개를 대상으로 각 에피소드를 나머지 5개와 비교했습니다.

| 항목 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| 건너뛴 본편, 초 단위 | **0** | 331 |
| 잘못된 스킵 | **0** | 37 |
| 찾은 인트로 | **125** | 113 |
| 인트로가 없는 에피소드에서 스킵한 횟수 | **0** | 7 |
| 표시되지 않은 인트로 | 58 | **33** |

각 에피소드를 3개 에피소드와만 비교하면(여러 회차 평균), Fingerprint Lookahead는 인트로 112.2개를 찾고 잘못된 스킵 3.8회, 건너뛴 본편 64.5초를 기록했습니다. Skiptro는 인트로 111.8개, 잘못된 스킵 30.0회, 건너뛴 시간 271.8초입니다. Plex는 테스트하지 않았습니다.

| 스트리머 하드웨어 테스트(실제 스트림) | 에피소드당 시간 | 디브리드 데이터 사용량 | 결과 |
|---|---:|---:|---|
| 1080p, 비교 에피소드가 로컬에 캐시됨 | 약 6분 | 약 0.4 GB | 인트로 자동 스킵 |
| 1080p, 비교 에피소드 1개를 받아와야 함 | 약 19분 | 약 0.9 GB | 인트로·크레딧 감지, 프레임 정확 |
| 4K 리먹스, 로컬 캐시 없음 | 약 40분 | 약 5 GB | 분석 완료, 해당 작품에서 일치 없음 |

결과는 분석한 바로 그 파일에만 적용되며, 에피소드당 하루 한 번 시도합니다. 감지된 인트로나 크레딧 구간에 들어가 있는 동안 분석이 끝나면 플레이어는 Skip 버튼만 표시하고 절대 점프하지 않습니다.

<a id="chapter-aware-skip-sources"></a>
### 챕터 기반 스킵 소스

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="진행 바에 챕터 표시가 있는 TV 플레이어. Skip Intro 버튼이 슬라이드로 나타나고 재생 헤드가 Opening 챕터의 끝으로 점프한다. 목록에는 스킵 소스 일곱 개가 순서대로 표시되고 파일 챕터가 사용된 것으로 나온다.">
</picture>
</p>

인트로·요약·크레딧은 고정된 우선순위의 일곱 소스로 자동 스킵되거나, Manual 모드에서는 버튼을 눌러 스킵합니다. API 키는 필요 없습니다. 커뮤니티 타임스탬프는 릴리스마다 어긋나므로 모든 온라인 시간을 먼저 내 파일과 검증합니다. 영화와 크레딧 후 장면은 절대 스킵하지 않습니다. 크레딧은 파일 끝이 아니라 크레딧이 끝나는 지점까지 건너뜁니다.

| 순서 | 소스 | 비고 |
|---:|---|---|
| 1 | 내장 비디오 챕터 | `http(s)`로 스트리밍되는 Matroska·WebM 파일. 온라인 타임스탬프는 챕터 시작·종료 시간에 맞춰집니다. |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | 이 프로젝트가 배포하는 타임스탬프 |
| 3 | AniSkip | 애니메이션 전용, 정확한 시즌과 방송 구간을 먼저 맞춥니다 |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | 인트로·요약·크레딧 중 빠진 항목을 채웁니다 |
| 6 | SkipDB | 마지막 온라인 대체 소스 |
| 7 | Fingerprint Lookahead | 우선순위 최하, 켰을 때만 |

온라인 타임스탬프는 파일 길이가 소스의 러닝타임과 2초 이내로 일치할 때만 적용됩니다. 느리거나 오프라인인 서버 때문에 재생이 기다리는 일은 없습니다. 실패한 소스는 5초, 20초, 60초 뒤에 다시 시도합니다.

<a id="borrowed-chapters-with-audio-proof-alignment"></a>
### 오디오로 증명한 정렬을 쓰는 챕터 빌려오기

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="같은 에피소드의 다른 두 릴리스. 릴리스 A에는 인트로와 크레딧 챕터가 있고 릴리스 B에는 없다. 두 오디오가 밀려와 정렬되고, 오프셋이 검증된 뒤 챕터 표시가 릴리스 B 위로 옮겨간다.">
</picture>
</p>

챕터가 없는 릴리스는 같은 에피소드의 다른 릴리스에서 인트로·크레딧 표시를 받아옵니다. 같은 에피소드라도 릴리스마다 컷이 달라서, 복사한 타임스탬프는 오디오로 두 파일의 오프셋이 증명된 뒤에야 안전합니다. 표시를 복사하기 전에 두 파일을 정렬하고 일치 여부를 검사합니다. 정렬할 수 없으면 아무것도 복사하지 않습니다. `Borrow chapters from other releases`는 기본값이 꺼짐이며 `Fingerprint Lookahead`와 별개로 동작합니다.

| 오프라인 테스트, 파일 쌍 40개 | 결과 |
|---|---:|
| 1초 이내로 맞아떨어진 인트로·크레딧 복사 | 45개 중 44개 |
| 중앙값 오차, 초 | 0.001 |
| 본편이 잘린 횟수 | 0 |
| 의도적으로 어긋나게 만든 쌍 거부 | 62개 중 62개 |

<a id="anime-theme-song-matching"></a>
### 애니 주제가 매칭

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="공식 오프닝곡이 한 에피소드의 스펙트로그램 위를 가로지른다. 일치 점수가 고정되는 지점에서 최고점을 찍고, 그 구간이 오프닝으로 표시된다.">
</picture>
</p>

어떤 소스도 시간을 기록하지 않은 애니메이션 에피소드의 인트로·크레딧을 작품 자체의 주제가로 찾습니다. 에피소드 하나만 있으면 되므로 에피소드끼리 비교할 수 없는 경우에도 동작합니다. AnimeThemes.moe의 공식 오프닝·엔딩곡을 에피소드 오디오와 대조하며, `Fingerprint Lookahead`와 함께 실행되고, Kitsu id가 필요하며, 빠진 인트로나 크레딧만 채우고 다른 소스를 덮어쓰지 않습니다.

| 단독 PC 테스트, 에피소드 123개 | 결과 |
|---|---:|
| 찾은 인트로 | 114개 중 82개 |
| 찾은 크레딧 | 105개 중 80개 |
| 실제 잘못된 스킵 | 0 |
| Blood+ 인트로 | 5개 중 0개, 이후 5개 중 5개 |
| 앱 매처와 일치한 에피소드 | 비교한 99개 중 99개 |

<a id="early-outro-guard"></a>
### 조기 아웃트로 가드

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="에피소드가 시작될 때 인트로가 없는 0:38 크레딧 항목이 온라인에서 들어온다. 조기 아웃트로 가드가 이를 막고, Skip Intro 버튼은 표시되지 않는다.">
</picture>
</p>

"Skip intro"는 아웃트로에서 절대 나타나지 않습니다. 인트로가 없는 에피소드에서는 시작 지점 근처의 온라인 크레딧 항목이 인트로처럼 제안될 수 있는데, 가드가 그 항목을 버립니다. 반대로 TheIntroDB가 크레딧으로 잘못 붙인 오프닝은 유지합니다. Stremio 플레이어와 Vimu에서 자체 테스트로 검증합니다.

<a id="auto-pick-best-stream"></a>
### 최적 스트림 자동 선택

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="한 에피소드의 스트림 목록. CAM과 텔레신 행에 줄이 그어지고 나머지 순위가 다시 매겨진 뒤, 목록이 캐시된 2160p 단일 에피소드 스트림으로 접히며 재생이 시작된다.">
</picture>
</p>

재생을 누르면 최적의 스트림이 시작됩니다. 애드온 결과에는 CAM 사본, 잘못된 에피소드, 경고 카드가 섞여 있어서, 필터가 CAM·텔레신·스크리너 사본, 잘못된 시즌·에피소드 번호, 애드온 경고 카드, 외부 웹 링크를 제거한 다음 나머지의 순위를 매깁니다. 모든 스트림이 실패하면 목록이 화면에 그대로 남습니다.

| 순위 | 기준 |
|---:|---|
| 1 | 시즌 팩보다 단일 에피소드 파일 |
| 2 | 캐시된 것 > 캐시되지 않은 것 |
| 3 | 해상도(`2160p`, `4K` 같은 명시적 4K 표기가 필요하며, 단독 `UHD` 태그는 인정되지 않음) |
| 4 | HDR 또는 Dolby Vision, 그다음 파일 크기, 코덱, 시더 수 |

다음 에피소드 미리 받기(`Prepare next episode`)는 다음 에피소드의 최적 스트림을 백그라운드에서 미리 확인해 두므로, 다음 버튼을 누르거나, 에피소드가 끝나거나, Binge를 사용하면 즉시 시작됩니다.

<a id="per-show-track-memory"></a>
### 작품별 트랙 기억

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="오디오·자막 패널이 있는 플레이어. 일본어 오디오와 영어 자막을 한 번 고르면, 그 작품의 다음 에피소드들이 기본 트랙 대신 그 선택으로 바뀐다.">
</picture>
</p>

일본어 오디오와 영어 자막을 한 번 고르면, 그 작품의 이후 모든 에피소드가 Stremio 플레이어와 Vimu에서 그 설정으로 시작합니다. SDH 자막 필터(`Avoid SDH subtitles`)는 청각 장애인용 자막 대신 일반 대사 트랙을 선택합니다.

<a id="external-player-hand-off"></a>
### 외부 플레이어 연동

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio가 에피소드, 시작 위치, 자막을 외부 플레이어 창으로 넘긴다. 위치는 10초마다 되돌아오고, 에피소드가 끝나면 같은 플레이어에서 다음 에피소드가 시작된다.">
</picture>
</p>

자신이 쓰는 플레이어로 보고 Stremio의 진행률과 연속 시청을 그대로 유지합니다. 제목, 에피소드, 시작 위치, 자막이 플레이어로 전달되고 진행률이 기록되며, 다음 에피소드도 같은 플레이어에서 시작됩니다. Vimu는 10초마다 위치를 기록하므로 앱이 강제 종료되어도 진행률이 남습니다. 뒤로 가기, 홈, 또는 중간에 정지를 하면 다음 에피소드는 절대 실행되지 않습니다. Vimu, mpv, Just Player를 테스트했습니다.

<a id="load-subtitles-from-device"></a>
### 기기에서 자막 불러오기

플레이어의 자막 패널 언어 목록에 `📂 Load from device` 항목이 나타납니다(한국어 휴대폰에서는 `📂 기기에서 불러오기`). 항목을 누르고 시스템 파일 선택기에서 파일을 고르면 현재 비디오에 자막이 추가되고 선택됩니다. Stremio의 세 플레이어 모두에서 동작합니다: ExoPlayer, mpv, VLC.

| 입력 | 처리 |
|---|---|
| `.srt`, `.vtt` | 그대로 사용 |
| `.ass`, `.ssa` | 그대로 사용, 플레이어가 스타일 적용 |
| `.smi` (SAMI) | SRT로 변환. 여러 언어 클래스(예: `KRCC`, `ENCC`)가 있는 파일은 언어별로 트랙 하나가 됩니다. 줄바꿈, 기울임, 굵게, 밑줄, 글꼴 색상은 유지됩니다 |
| 텍스트 인코딩 | 자동 감지: UTF-8(BOM 유무), UTF-16(BOM 유무), CP949 / EUC-KR, 그다음 Windows-1252 |

불러온 파일은 파일 이름과 함께 같은 `Load from device` 그룹에 표시되고 앱 캐시로 복사되므로, 원본 파일은 나중에 옮겨도 됩니다. 파일 크기는 16 MB로 제한됩니다. 파일은 먼저 이름으로 형식을 검사하고, 알려진 확장자가 없으면 내용으로 검사합니다.

<a id="subtitle-font-folder"></a>
### 자막 글꼴 폴더

ASS/SSA 자막은 사용할 글꼴을 지정합니다(예: `맑은 고딕`, `Meiryo`). Android에는 이런 글꼴이 없어서 플레이어가 기본 글꼴로 대체하고, 스타일이 있는 자막은 본래 모습을 잃습니다. 이 패치는 `.ttf`, `.otf`, `.ttc` 파일이 있는 폴더(예: `/sdcard/Fonts`)를 지정하게 해 주며, 세 플레이어 모두 그 폴더를 먼저 찾습니다.

* **설정 위치:** 플레이어 자막 패널의 `🔤 자막 폰트 폴더` 항목, Stremio 설정 > 자막, 또는 Mod settings. 화면에 찾은 글꼴 파일 수(하위 폴더 포함)가 표시됩니다. 변경 사항은 다음 재생부터 적용됩니다.
* **권한:** Stremio에 Android의 "모든 파일 접근" 권한이 필요합니다. 플레이어가 폴더를 복사하지 않고 제자리에서 읽기 위해서입니다.
* **플레이어:** mpv(권장), VLC, 그리고 "SSA / ASS Subtitles"가 켜진 ExoPlayer.
* **끄기:** 같은 화면의 `Reset`으로 기본 글꼴을 되돌립니다.

**기기에서 불러온 ASS 자막에는 mpv를 사용하세요.** ExoPlayer에서는 Stremio가 `.ass` 파일이 추가되는 순간 파일 전체를 미리 렌더링합니다. 긴 파일은 표시되기까지 시간이 걸리고, 그 과정에서 트랙이 전환되면 앞부분이 비어 나올 수 있으며, 렌더링된 글자는 mpv보다 약간 넓습니다. mpv와 VLC는 ASS를 실시간으로 렌더링하므로 영향이 없습니다.

<a id="exoplayer-audio-with-ass-subtitles"></a>
### ASS 자막과 ExoPlayer 오디오

Stremio의 실험적 "SSA / ASS Subtitles" 옵션(설정 > 플레이어, Exo Player를 선택했을 때만 표시)을 켜면 Stremio는 FFmpeg 디코더 없이 ExoPlayer를 빌드합니다. 하드웨어 DTS·TrueHD 디코딩이 없는 휴대폰에서는 해당 오디오 트랙이 무음이 되고 오디오 트랙 버튼도 사라졌습니다. 이 패치는 ASS 자막 경로에, 옵션이 꺼져 있을 때 Stremio가 쓰는 것과 같은 FFmpeg 지원 디코더 팩토리를 넘겨, 휴대폰이 하드웨어로 처리하지 못하는 오디오를 소프트웨어로 디코딩합니다.

<a id="spoiler-shield"></a>
### 스포일러 가리기

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="에피소드 목록. 시청한 에피소드는 이미지와 제목이 보인다. 시청하지 않은 에피소드는 흐려진 채 Episode 3, Episode 4로 표시된다. 3화를 시청하면 흐림이 걷히고 제목이 나타난다.">
</picture>
</p>

`Hide spoilers`는 시청하지 않은 에피소드의 썸네일과 줄거리를 숨기고 제목을 `Episode N`으로 바꿉니다. 각 에피소드는 시청하면 공개됩니다.

<a id="also-included"></a>
### 그 밖에 포함된 기능

| 기능 | 하는 일 |
|---|---|
| 부드러운 재생 | Stremio 자체 플레이어에서 프레임레이트 맞춤: `Seamless only`, `Always`, `Off`. |
| 더 큰 재생 버퍼 | 최대 256 MB까지 50~120초 앞을 미리 버퍼링합니다. 기본값 켜짐이며 고비트레이트 스트림의 끊김을 줄입니다. |
| Mod settings | 모든 패치 옵션을 한 화면에 모았습니다. |
| Side-by-side install | 패치된 앱을 Stremio Morphe로 원본 옆에 설치합니다. 기본값 꺼짐. |

<a id="known-limits"></a>
## 알려진 제한

* **내장 챕터:** `http(s)`로 스트리밍되는 Matroska·WebM 파일에서 읽습니다.
* **표시 없는 장면:** 온라인 크레딧 타임스탬프는 표시가 없는 미드 크레딧·포스트 크레딧 장면을 건너뛸 수 있습니다.
* **기기에서 자막 불러오기:** 불러온 파일은 비디오를 닫을 때까지 유지됩니다. 비트맵 자막(`.sub`/`.idx`, `.sup`)은 지원하지 않습니다. ExoPlayer에서는 파일을 추가할 때 비디오가 잠깐 다시 버퍼링되고, `.ass`/`.ssa` 파일은 mpv보다 불안정합니다([자막 글꼴 폴더](#subtitle-font-folder) 참고).
* **필요한 설정:** `Remember tracks`는 1.6.12 이후 빌드에서 Stremio 기본 제공 "auto select" 옵션이 켜져 있어야 합니다. `Auto-pick`은 `Always show stream list`를 꺼야 합니다.

<a id="network-connections"></a>
## 네트워크 연결

일반적인 Stremio 트래픽, 사용자의 애드온, 디브리드 서비스를 제외하면 패치가 연결하는 호스트는 다음과 같습니다:

* **스킵 타임스탬프:** `api.aniskip.com`, `api.theintrodb.org`, `api.introdb.app`, `api.skipdb.tv`, `raw.githubusercontent.com`(이 프로젝트가 배포하는 타임스탬프 파일용).
* **애니 주제가 백업(`Fingerprint Lookahead`가 켜져 있을 때만):** `kitsu.app`, `graphql.anilist.co`, `graphql.animethemes.moe`, 그리고 AnimeThemes의 오디오 호스트.
* **작품 매칭:** `graphql.anilist.co`, `kitsu.app`, `v3-cinemeta.strem.io`.

요청에는 작품 id 또는 제목, 시즌, 에피소드 번호, 파일 길이(소스가 요구하는 경우)만 포함됩니다. 패치는 계정 자격 증명, 스트림 URL, 디브리드 키를 절대 전송하지 않습니다.

<a id="help"></a>
## 도움말

패치가 실패하거나 기능이 오작동하면 앱 버전, 기기 모델, Morphe 로그, 관련 logcat 로그를 첨부해 이슈를 열어 주세요(기기에서 자막 불러오기와 ExoPlayer 오디오 수정은 [이 포크](https://github.com/KW1J/stremio-morphe-patches/issues), 그 외는 [업스트림](https://github.com/tikkamasalla/stremio-morphe-patches/issues)). logcat 필터 태그는 [기능 가이드](docs/FEATURES.md)를 참고하세요. 기기에서 자막 불러오기는 `LocalSubs`로 로그를 남깁니다.

소스에서 패치를 빌드하려면 `./gradlew :patches:build`를 실행하고 `patches/build/libs/patches-*.mpp`를 Morphe Desktop에서 불러오세요.

전체 패치 목록은 [English README](README.md#help) 하단의 Patches 섹션을 참고하세요.

<a id="credits"></a>
## 크레딧

모든 업스트림 기능은 [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches)가 만들었습니다.

AzukiSensei의 [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio)에서 시작했으며 GPLv3입니다. 챕터 기반 스킵, IntroDB 지원, 새로운 스킵 로직으로 다시 작성했습니다. SDH 주석 규칙은 liongalahad-nuviotv-morphe-patches(GPLv3)에서 가져왔습니다.

<a id="license"></a>
## 라이선스

GPLv3, [LICENSE](LICENSE) 참고.
