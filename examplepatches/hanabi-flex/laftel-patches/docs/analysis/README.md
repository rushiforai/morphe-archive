# docs/analysis

라프텔 앱 분석 결과를 두는 폴더입니다. 패치를 만들기 전에 여기서 대상 버전의 프로파일과 기존 발견 기록을 읽습니다.

## 구성

| 경로 | 내용 | 갱신 시점 |
|---|---|---|
| `laftel-<version>.md` | 대상 버전 프로파일. 식별 정보, 아키텍처, 안정 앵커, 모듈 목록, SDK, 매니페스트, CodePush, 무결성, 재서명 위험, 이전 버전 대비 diff, 훅 후보, 미해결 질문 | 지원 버전을 추가할 때 (`laftel-version-bump` 스킬) |
| `findings/<yyyy-mm-dd>-<topic>.md` | 기능 하나를 어디서 바꿀지 조사한 기록 | 새 패치를 만들기 전 (`laftel-analyze` 스킬) |
| `README.md` | 이 문서. 규칙과 재생성 방법 | 규칙·스크립트가 바뀔 때 |

현재 프로파일: [laftel-3.126.0.md](laftel-3.126.0.md) (3.124.0 대비 바뀐 점), [laftel-3.124.0.md](laftel-3.124.0.md) (전체).

## 프로파일 규칙 (버전당 하나)

- 파일 이름은 `laftel-<versionName>.md`입니다. `Constants.kt`의 Compatibility 대상 버전마다 하나씩 둡니다.
- 새 버전은 이전 프로파일을 복사해서 시작하고, §1 식별 정보와 §10 diff를 먼저 다시 만듭니다. 그다음 §3 앵커와 §12 훅 후보가 아직 유효한지 `patch.ps1 -Validate`로 확인하고 결과를 반영합니다.
- 더 이상 지원하지 않는 버전의 프로파일은 지우지 않습니다. 맨 위에 "지원 종료: <날짜>, 후속: laftel-<new>.md" 한 줄을 붙입니다.
- 같은 사실이 프로파일과 finding에 둘 다 있으면 프로파일이 기준입니다. finding에서 확인된 사실은 프로파일에 옮겨 적습니다.

## findings 기록 규칙

파일 이름: `findings/<yyyy-mm-dd>-<topic>.md` (예: `findings/2026-12-15-codepush-pinning.md`). topic은 영어 kebab-case로 짧게 씁니다. 한 파일에는 목표 하나만 담습니다.

### 템플릿

~~~markdown
# <한 줄 제목>

- 목표: <바꾸려는 동작. 사용자 관점에서 한두 문장>
- 레이어 결정: <1st-party Java/Kotlin | RN 네트워킹·호스트 | SDK RN 모듈 | 리소스·매니페스트 | Hermes JS> — <이 레이어를 고른 이유, 버린 대안>
- 버전: <분석한 versionName (versionCode)>, <비교한 다른 버전이 있으면 함께>
- 검증 상태: <아래 단계 중 하나>

## 관찰 근거

| 종류 | 위치 | 내용 |
|---|---|---|
| 파일 | base.apk!classes3.dex / assets/index.android.bundle / AndroidManifest.xml | |
| 클래스 | `Llaftel/net/…;` | 난독화 여부 |
| 메서드 | `Llaftel/net/…;->name(…)V` | 전체 디스크립터 |
| 문자열 | `"…"` | dex const-string 또는 Hermes 문자열 ID |

재현 명령:
    python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-<ver>.apks strxref "<regex>"

## 핑거프린트 후보

```kotlin
internal object ExampleFingerprint : Fingerprint(
    definingClass = "Llaftel/net/…;",
    name = "…",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("…"),
)
```

- 유일성: <-Validate 결과 또는 정적 판단 근거>
- 이전 버전에서도 맞는지: <예/아니오/미확인>
- Hermes 패턴이면: 원본 바이트, 교체 바이트(같은 길이), 번들 안 출현 횟수

## 메모

- 범위 확인: UX·개인정보·안정성 목적인지 한 줄
- 열린 질문, 다음 단계
~~~

### 검증 상태 단계

| 상태 | 뜻 |
|---|---|
| 미검증 | 문자열·이름만 보고 세운 가설. 근거가 간접적임 |
| 정적 확인 | dex/Hermes/매니페스트에서 직접 확인함 (jadx 코드 확인 포함) |
| `--validate` 통과 | `patch.ps1 -Validate`에서 핑거프린트가 대상 버전마다 정확히 하나로 매칭됨 |
| 기기 확인 | 패치 APK를 설치해 동작 변화를 logcat이나 화면으로 확인함 (기기 모델·API 레벨 기록) |
| 반증됨 | 가설이 틀린 것으로 확인됨. 이유를 남기고 파일은 지우지 않음 |

### 작성 규칙

- 모든 주장에 근거(파일·클래스·메서드·문자열과 재현 명령)를 붙입니다. 근거가 없거나 해석이면 "(미검증)" 또는 "(추정)"을 붙입니다.
- 난독화 이름(`Lad/b;`, `LUh/s;` 같은 짧은 이름)은 "찾는 법"과 함께 기록만 하고, 핑거프린트 후보에는 쓰지 않습니다. 후보에는 비난독화 클래스, 프레임워크 타입 호출, 고유 문자열을 씁니다.
- 앱에서 찾은 키·토큰·DSN·앱 ID(react-native-keys 블롭, Braze·Facebook·Sentry·Kakao 값 등)는 적지 않습니다. 분석 스크립트는 기본으로 이런 값을 가립니다(`[redacted:N]`). `--no-redact` 출력은 파일에 붙여 넣지 않습니다.
- 범위: UX, 개인정보·텔레메트리, 안정성·디버깅. DRM 우회와 유료 멤버십·결제·이용권 검증 우회는 다루지 않습니다.
- 산문은 한국어, 코드·식별자·명령·경로는 영어로 씁니다.

## 사실 재생성

모든 명령은 저장소 루트에서 실행합니다. Python은 항상 `python -I`로 실행합니다(분석 대상 폴더의 파일이 import되지 않도록). 분석 스크립트는 표준 라이브러리만 쓰고 `.apks`를 직접 읽습니다.

### 준비

```powershell
.\scripts\setup-tools.ps1                       # morphe-desktop, jadx, hermesc (tools\tools.lock.json 기준)
.\scripts\setup-tools.ps1 -WithHermesDec        # 선택: hermes-dec (디컴파일)
.\scripts\setup-tools.ps1 -WithApkEditor        # 선택: APKEditor (병합 APK)
.\scripts\prepare-apk.ps1 -Version 3.124.0      # work\3.124.0\ 에 split 추출, jadx 디컴파일, Hermes 덤프
```

`prepare-apk.ps1` 옵션 (스크립트 도움말 `Get-Help .\scripts\prepare-apk.ps1 -Detailed`가 우선입니다):

| 옵션 | 효과 |
|---|---|
| `-Version <ver>` | `apks\laftel.net.laftel-<ver>.apks`를 입력으로 사용 |
| `-SkipJadx` / `-SkipHermes` | jadx 디컴파일 / hermesc 덤프 생략 |
| `-Decompile` | `hbc-decompiler`로 `bundle.decompiled.js` 생성 (`-WithHermesDec` 필요, v98 비공식 지원 경고가 나옴) |
| `-Merge` | APKEditor로 `merged.apk` 생성 (`-WithApkEditor` 필요). Morphe 입력에는 필요 없음 |
| `-Force` | 기존 `work\<ver>\` 결과를 덮어씀 |
| `-JadxPath` / `-HermescPath` | 도구 경로 직접 지정 |

출력: `work\<ver>\splits\`, `work\<ver>\jadx\`, `work\<ver>\hermes\index.android.bundle`, `work\<ver>\hermes\bundle.hasm`, `work\<ver>\hermes\bundle.decompiled.js`(선택), `work\<ver>\merged.apk`(선택), `work\<ver>\info.json`.

Hermes 디스어셈블을 직접 만들 때는 `tools\hermesc\250829098.0.16\package\hermesc\win64-bin\hermesc.exe -b -dump-bytecode -out=<file.hasm> <bundle>`를 씁니다. `-b`가 없으면 hermesc는 확장자가 `.hbc`가 아닌 입력을 JS 소스로 읽으려다 실패합니다. (`prepare-apk.ps1`은 `-out` 대신 표준 출력을 파일로 받습니다.)

### 분석 스크립트 (`scripts/analysis/`)

| 스크립트 | 용도 | 예시 |
|---|---|---|
| `apkinfo.py` | 패키지·버전·SDK, 번들 엔트리와 압축·정렬, `.so` 정렬, dex 수치, Hermes 버전, 서명 블록·인증서 | `python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-3.124.0.apks [--json]` |
| `manifest.py` | 바이너리 매니페스트를 XML로 디코드, 요약 | `python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks --summary`<br>`python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks -o work/3.124.0/AndroidManifest.xml` |
| `dexsearch.py` | dex 검색. 하위 명령 `classes`, `strings`, `methods [--fields]`, `strxref [--in CLASS_REGEX]`, `callers [--in CLASS_REGEX]`, `subclasses`. 공통 `-i`, `--limit`, `--width`, `-v` | `python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks strxref "^CodePushPrefs$"`<br>`python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks callers "ExpoReactHostFactory;->getDefaultReactHost"`<br>`python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks methods "^Llaftel/net/engage/EngageGate;$"` |
| `hermes.py` | HBC 헤더·세그먼트, 문자열 테이블 검색 (`--kind id|str`, `--occurrences`) | `python -I scripts/analysis/hermes.py header apks/laftel.net.laftel-3.124.0.apks`<br>`python -I scripts/analysis/hermes.py strings apks/laftel.net.laftel-3.124.0.apks "codepush\.laftel"` |
| `diffapks.py` | 두 버전 비교: split별 엔트리 변경, `.so` 변경, Hermes 헤더, dex 클래스 집합·메서드 시그니처·문자열 풀 | `python -I scripts/analysis/diffapks.py apks/laftel.net.laftel-3.123.0.apks apks/laftel.net.laftel-3.124.0.apks` |
| `check_apk.py` | 패치 결과 APK 점검: 번들 STORED·4바이트 정렬, `.so` STORED·페이지 정렬(4K/16K), `classes*.dex`, v2+ 서명 블록. `--expect-cert SHA256`, `--json` | `python -I scripts/analysis/check_apk.py work/out/<patched>.apk` |

연구 단계에서 쓰던 `strof`, `callsof`, `consts`, `sub` 같은 하위 명령은 이 저장소 CLI에 없습니다. 같은 일은 `strxref`, `callers`, `methods`, `subclasses`와 jadx 출력으로 합니다.

### 프로파일 절과 명령 대응

| 프로파일 절 | 다시 만드는 명령 |
|---|---|
| §1 식별 정보, 번들 형식, 서명 | `apkinfo.py` |
| §2 R8 통계, §3 앵커 | `apkinfo.py`(dex 수치), `dexsearch.py classes|methods|strxref|callers`, jadx(`work\<ver>\jadx\`) |
| §4 모듈과 JS 이름 | `dexsearch.py subclasses "ReactContextBaseJavaModule|expo/modules/kotlin/modules/Module"`, `strxref`로 `getName()`/`definition()` 문자열 확인 |
| §5 SDK | `dexsearch.py classes "^L(com/braze|com/appsflyer|io/sentry|com/kakao|co/adison|androidx/media3)/" --limit 20` |
| §6 매니페스트 | `manifest.py --summary`, `-o`로 전체 XML |
| §7 CodePush | `hermes.py strings "codepush|CODEPUSH"`, `dexsearch.py strxref "CodePushPrefs|archive\.zip|bundle/assets"` |
| §8 무결성 | `dexsearch.py callers "getPackageInfo|checkSignatures|hasSigningCertificate" --in "^L(laftel|net/laftel|com/laftelteam)/"`, `strxref "laftel\.integrity"` |
| §10 diff | `diffapks.py <old> <new>`, `hermes.py header` (두 버전) |
| §11 호스트 | `hermes.py strings "https?://[a-z0-9.-]*laftel"` |

## 관련 문서

- 작업 흐름과 스킬: `AGENTS.md`, `.claude/skills/laftel-analyze/SKILL.md`, `.claude/skills/laftel-version-bump/SKILL.md`
- Hermes 패치 방법: `docs/react-native-hermes.md`
- Morphe API: `docs/morphe-patcher-reference.md`
