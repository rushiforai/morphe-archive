# 개발 워크플로 (Windows 10 / PowerShell 7)

라프텔(`laftel.net.laftel`) 3.126.0과 3.124.0용 Morphe 패치를 만드는 로컬 개발 루프입니다. 처음 환경을 만들 때, 그리고 빌드·패치·설치가 안 될 때 이 문서를 봅니다.

- 범위: UX, 프라이버시/텔레메트리, 안정성 수정. DRM 우회와 유료 멤버십·결제·권한 확인 우회는 이 프로젝트에서 다루지 않습니다.
- 규칙(필수): [AGENTS.md](../AGENTS.md). 패처 API: [morphe-patcher-reference.md](morphe-patcher-reference.md). JS/Hermes 레이어: [react-native-hermes.md](react-native-hermes.md). 앱 프로파일: [analysis/laftel-3.124.0.md](analysis/laftel-3.124.0.md), [analysis/laftel-3.126.0.md](analysis/laftel-3.126.0.md).
- 모든 스크립트는 `Get-Help .\scripts\<name>.ps1 -Detailed`로 도움말을 볼 수 있습니다. 이 문서와 다르면 스크립트 도움말이 우선입니다.

## 0. 한눈에 보기

```
[1회] setup-tools ──> [버전마다] prepare-apk ──> 분석 ──> 패치 작성 ──> build ──> patch -Validate ──> install ──> logcat
                                                      ^                                                          |
                                                      └──────────────────────── 반복 ────────────────────────────┘
```

| 단계 | 명령 | 결과 |
|---|---|---|
| 환경/도구 | `.\scripts\setup-tools.ps1` | `tools\…`, 상태 표 |
| 분석 준비 | `.\scripts\prepare-apk.ps1 [-Version 3.126.0]` | `work\<ver>\{splits,hermes,jadx,info.json}` |
| 빌드 | `.\scripts\build.ps1` | `patches\build\libs\patches-<version>.mpp` |
| 패치 | `.\scripts\patch.ps1 [-Version 3.126.0] -Include "<이름>" -Exclusive -Validate` | `work\out\laftel-<ver>-patched.apk`, `work\out\result-<ver>.json` |
| 설치 | `.\scripts\install.ps1` (첫 회: `-UninstallFirst`) | 기기에 설치 |
| 로그 | `.\scripts\logcat.ps1 -Clear` | Laftel PID + 패치 태그만 표시 |

모든 명령은 저장소 루트에서 실행합니다. `pwsh scripts/<name>.ps1 …`로 실행해도 같습니다.

## 1. 일회성 설정

### 1.1 요구 사항

| 항목 | 버전 | 이유 | 확인 |
|---|---|---|---|
| JDK | **21** (Temurin 권장, CI 와 동일) | Gradle 9.9.4 는 JVM 17–27, AGP 9.5 는 17+, morphe-desktop 2.7.0 은 `jvmToolchain(21)` | 상태 표 `Java 21+` |
| Android SDK | `platforms;android-37.0`, `build-tools;36.0.0`, `platform-tools` | extension 모듈이 AGP 9.5.3 로 빌드됨 (compileSdk 37). SDK 없으면 패치만 빌드하는 것도 불가 | 상태 표 |
| SDK 위치 지정 | `local.properties`의 `sdk.dir` 또는 `ANDROID_HOME` | gradle plugin 2.3.1 의 SDK 탐색에는 **Windows 기본 경로가 없음** | 상태 표 `local.properties sdk.dir` |
| Python | 3.10+ (현재 3.12) | `scripts\analysis\*.py` (stdlib 전용, 항상 `python -I`) | 상태 표 |
| adb | 아무 최신 버전 | 설치/로그 | 상태 표 |
| Git | 선택 | 커밋. 빌드에는 불필요 | 상태 표 (`WARN`) |
| GitHub 토큰 | **불필요** | 의존성은 Plugin Portal, Maven Central, google(), JitPack 에서 받음 | — |

### 1.2 setup-tools.ps1

| 플래그 | 하는 일 | 비고 |
|---|---|---|
| (없음) | morphe-desktop 2.7.0, jadx 1.5.7, hermesc 260318099.0.5(v99)와 250829098.0.16(v98) 다운로드·검증, `local.properties` 생성(SDK 발견 + 파일 없음), 상태 표 | `tools\README.md` |
| `-WhatIf` | 모든 다운로드/설치/환경 변경을 미리 보기만 | 변경 없음 |
| `-InstallPrereqs` | `winget install --id EclipseAdoptium.Temurin.21.JDK --exact --source winget`, `Git.Git` (없을 때만) | winget 약관 동의 플래그를 넘김, UAC 가능. 끝나면 **새 PowerShell 창** |
| `-InstallAndroidSdk` | cmdline-tools zip(sha1 검증) → `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest`, `sdkmanager --licenses`, 패키지 3개 설치, 사용자 `ANDROID_HOME` 설정 | 라이선스는 **직접 읽고 동의** (유일한 대화형 단계). JDK 먼저 필요 |
| `-WithApkEditor` | APKEditor 1.4.9 | `prepare-apk.ps1 -Merge` 용 |
| `-WithHermesDec` | `tools\hermes-dec\venv`에 `hermes-dec==0.1.8` | `prepare-apk.ps1 -Decompile` 용 |
| `-SkipJadx` / `-SkipHermesc` | 해당 도구 생략 | |

권장 순서:

```powershell
.\scripts\setup-tools.ps1 -WhatIf               # 미리 보기
.\scripts\setup-tools.ps1 -InstallPrereqs       # JDK 21 + Git (UAC)
# --- 새 PowerShell 창 (PATH 갱신) ---
.\scripts\setup-tools.ps1 -InstallAndroidSdk    # SDK + 라이선스 동의 + ANDROID_HOME
.\scripts\setup-tools.ps1                       # 도구 + 최종 상태 표 (MISSING 이 없어야 함)
```

- Android Studio(`winget install --id Google.AndroidStudio --exact --source winget`)로 SDK 를 관리해도 됩니다. 이때 Settings > Build Tools > Gradle > **Gradle JDK = 21**로 둡니다.
- Temurin MSI 기본 설정은 PATH 만 추가하고 `JAVA_HOME`은 설정하지 않습니다. 스크립트는 `JAVA_HOME` → PATH → Android Studio `jbr` → `C:\Program Files\{Eclipse Adoptium,Microsoft,Zulu,Java}\jdk-*` 순으로 찾고, Gradle/jadx/sdkmanager 에는 찾은 JDK 를 자식 프로세스의 `JAVA_HOME`으로만 넘깁니다.
- 도구 해시는 `tools\tools.lock.json`에 고정됩니다. 처음 받은 값을 기록(TOFU)하고 이후 검증합니다. 기록이 바뀌면 lock 파일을 커밋합니다.

### 1.3 Git 저장소와 GitHub

저장소는 2026-12-15에 만들었습니다. 원격은 https://github.com/hanabi-flex/laftel-patches (Public, 2026-12-16 전환), 작업 브랜치는 `dev`입니다. 기본 브랜치는 2026-12-17부터 `main`이므로 클론할 때 `-b dev`를 꼭 붙입니다 (빠뜨렸다면 `git switch dev`). 규칙은 [AGENTS.md §7.1](../AGENTS.md)에 있습니다.

**새 PC에서 클론할 때**

```powershell
winget install --id GitHub.cli -e      # 없을 때만. 전역 설치이므로 사용자 확인 후 (UAC)
& "C:\Program Files\GitHub CLI\gh.exe" auth login --hostname github.com --git-protocol https --web
& "C:\Program Files\GitHub CLI\gh.exe" auth setup-git
git clone -b dev https://github.com/hanabi-flex/laftel-patches.git
cd laftel-patches
git config core.longpaths true          # 저장소 로컬
git config user.name  "<이름>"           # 저장소 로컬. 사용자에게 받은 GitHub noreply 주소
git config user.email "<id+name@users.noreply.github.com>"
```

- 로그인은 사용자가 직접 합니다. 에이전트는 명령을 백그라운드로 실행하고, 출력된 일회용 코드와 `https://github.com/login/device`를 사용자에게 전달합니다.
- `.github/workflows/`를 바꾼 커밋을 push하려면 `workflow` 범위가 필요합니다: `gh auth refresh -h github.com -s workflow`.
- 그다음 §1.2(`setup-tools.ps1`)로 도구를 받습니다. `apks/`에 `.apks`를 두고 `prepare-apk.ps1`을 실행합니다.

**처음 `git init`할 때 했던 것 (기록용, 다시 할 필요 없음)**

```powershell
git init -b dev
git config core.longpaths true
git add -A
git add -f gradle.properties          # .gitignore 에 걸려 있지만 version= 때문에 필수
git add --chmod=+x gradlew            # Linux CI 실행 권한 (확인: git ls-files -s gradlew -> 100755)
```

- `gradlew`는 LF 를 유지합니다 (`.gitattributes`: `/gradlew text eol=lf`, `*.bat eol=crlf`). Windows 에서는 항상 `.\gradlew.bat`을 씁니다.
- `apks/`, `work/`, `tools/*`(README/lock 제외), `*.keystore`, `*.p12`가 든 `work/emu/`, `local.properties`, `morphe-signing.key`, `.kotlin/`, `.claude/settings.local.json`, `.claude/sessions/`는 커밋하지 않습니다. 모두 `.gitignore`에 들어 있습니다.
- GitHub Actions는 2026-12-16에 켰습니다. 그 전의 첫 사전 릴리스 `v1.0.0-dev.1`은 수동으로 만들었습니다. 템플릿의 "Allow GitHub Actions to create and approve pull requests" 설정은 `Open a PR to main` 워크플로에 필요합니다 ([template-README](reference/template-README.md)).

### 1.4 기기 준비

| 조건 | 확인 |
|---|---|
| arm64-v8a | `adb shell getprop ro.product.cpu.abi` (결과 APK 는 arm64 네이티브 라이브러리만 포함) |
| 3.126.0: Android 12L+ (API 32+), 3.124.0: Android 8.0+ (API 26+) | `adb shell getprop ro.build.version.sdk` (3.126.0의 minSdk 32, Morphe `MIN_SUPPORTED_SDK = 26`) |
| USB 디버깅 | 개발자 옵션. 처음 연결 시 RSA 지문 승인 |
| Play 스토어 자동 업데이트 끄기 | 라프텔 앱 페이지 메뉴 |
| 첫 설치 전 원본 제거 | 서명이 달라 업데이트 불가. **앱 데이터·로그인·다운로드·CodePush 캐시 삭제**. 보안 폴더/업무 프로필 사본도 제거 |

- **에뮬레이터:** x86_64 AVD도 됩니다. 단 결과 APK를 그대로 설치하면 시작 직후 `couldn't find DSO`로 죽습니다.
  - `scripts\emulator-apk.ps1`로 에뮬레이터 전용 사본을 만들어 설치합니다.
  - 기기 테스트는 Codex CLI로 합니다. 절차는 [device-testing.md](device-testing.md)에 있습니다.

## 2. prepare-apk: 분석 작업공간

```powershell
.\scripts\prepare-apk.ps1                         # 3.126.0: splits + hermes(hasm) + jadx + info.json
.\scripts\prepare-apk.ps1 -Version 3.124.0       # 함께 지원하는 버전
.\scripts\prepare-apk.ps1 -Decompile -Merge       # 선택 산출물 추가
.\scripts\prepare-apk.ps1 -Force                  # 전부 다시
```

| 산출물 | 만드는 방법 | 메모 |
|---|---|---|
| `work\<ver>\splits\*.apk` | `%SystemRoot%\System32\tar.exe -xf <apks>` | `Expand-Archive`는 `.zip` 확장자만 받음. Git 의 GNU tar 는 `C:`를 원격 호스트로 해석하므로 System32 bsdtar 사용 |
| `work\<ver>\hermes\index.android.bundle` | `splits\base.apk`에서 System.IO.Compression 으로 복사 | HBC 99(3.126.0) / 98(3.124.0), zip 에서 STORED |
| `work\<ver>\hermes\bundle.hasm` | `hermesc -b -dump-bytecode <bundle>` (stdout 을 바이트 그대로 저장) | 약 76 MB(LF), 약 3초. `-b` 없으면 JS 로 파싱하려다 실패 |
| `work\<ver>\hermes\bundle.decompiled.js` | `-Decompile`: venv python `-I`로 `hermes_dec.decompilation.hbc_decompiler` | 읽기 전용 의사 JS, 약 77 MB. v98 "not formally supported" 경고는 정상 |
| `work\<ver>\jadx\{sources,resources}` | `jadx -d … --show-bad-code --rename-flags case,printable --use-source-name-as-class-name-alias never base.apk` | `--deobf` 없음. `JADX_OPTS=-Xmx<N>g`(RAM 의 절반, 4–16 GB) 자동 설정. 종료 코드 3(일부 디컴파일 오류)은 정상 |
| `work\<ver>\merged.apk` | `-Merge`: `java -jar APKEditor m -i <apks> -o …` | 분석 전용, 서명 없음. 패치에는 불필요 |
| `work\<ver>\AndroidManifest.xml`, `apkinfo.txt` | `scripts\analysis\manifest.py`, `apkinfo.py` (있을 때) | 실패해도 계속 진행 |
| `work\<ver>\info.json` | 메타데이터(versionName/Code, 형식 SAI/Swift Backup), split/번들 SHA-256, hasm 헤더, jadx 실행 정보 | 매 실행 갱신 |

- 이미 있는 산출물은 건너뜁니다. 각 단계는 `*.part`에 쓴 뒤 이름을 바꾸므로 중단돼도 불완전한 결과가 남지 않습니다.
- jadx 이름 규칙: 난독화 해제 없이 dex 이름 그대로입니다. 대소문자만 다른 클래스(NTFS 충돌)나 출력 불가 문자는 jadx 가 바꾸고 `/* renamed from: X */` 주석을 남깁니다. 핑거프린트에는 주석의 원래 이름을 씁니다 (애초에 난독화 이름은 핑거프린트에 쓰지 않음).

분석 예:

```powershell
Select-String -Path work\3.124.0\hermes\bundle.hasm -Pattern 'LaftelCodePush' -SimpleMatch | Select-Object -First 20
Get-ChildItem work\3.124.0\jadx\sources\laftel\net -Recurse -Filter *.java | Select-String 'getBundleList'
python -I scripts\analysis\dexsearch.py apks\laftel.net.laftel-3.124.0.apks strxref "CodePushPrefs"
python -I scripts\analysis\hermes.py strings work\3.124.0\hermes\index.android.bundle "codepush"
python -I scripts\analysis\diffapks.py apks\laftel.net.laftel-3.123.0.apks apks\laftel.net.laftel-3.124.0.apks
```

분석 CLI 상세: [scripts/analysis/README.md](../scripts/analysis/README.md). 발견 사항은 `docs/analysis/findings/<yyyy-mm-dd>-<topic>.md`에 기록합니다.

## 3. 패치 작성

| 위치 | 내용 |
|---|---|
| `patches/src/main/kotlin/app/laftel/patches/<category>/<feature>/Fingerprints.kt` | `internal object XxxFingerprint : Fingerprint(...)` |
| `patches/src/main/kotlin/app/laftel/patches/<category>/<feature>/<Feature>Patch.kt` | `val xxxPatch = patch(name = "...", description = "...") { … }` |
| `extensions/extension/src/main/java/app/laftel/extension/<feature>/` | 런타임 로직 (Java, `public static` 진입점, try/catch) |
| `patches/.../shared/Constants.kt` | `Constants.COMPATIBILITY_LAFTEL` (3.126.0, 3.124.0), `COMPATIBILITY_LAFTEL_WITH_MOMENTS` (3.124.0) |
| `patches/.../shared/misc/extension/SharedExtensionPatch.kt` | `sharedExtensionPatch`: `extensions/extension.mpe` 병합 + `MainApplication.onCreate()` index 0 에 `Utils.setContext` 주입 |

핵심 규칙 (전체는 AGENTS.md §5):

- 앵커는 비난독화 이름만: `laftel.net.*`, `net.laftel.player.*`, `laftel.net.laftel.{MainActivity,MainApplication}`, `com.laftelteam.codepush.*`, `com.facebook.react.*` public API / `Native*Spec`, `expo.modules.*`, 문자열 리터럴. `La/b;` 같은 짧은 R8 이름은 릴리스마다 바뀝니다.
- 핑거프린트는 정확히 1개 메서드에 매치 (`patch.ps1 -Validate`). `matchOrNull()` 등 실패를 숨기는 코드 금지.
- 확장 코드를 부르는 패치는 `dependsOn(sharedExtensionPatch)`. 확장 로그 태그는 `LaftelPatches`.
- Hermes 번들 바이트 치환은 **패턴과 같은 길이**로만 (짧은 치환은 0x00 = `Unreachable` 로 채워짐). 번들 패치는 CodePush OTA 가 덮어쓸 수 있습니다 ([react-native-hermes.md](react-native-hermes.md)).

최소 골격 (import 와 API 세부는 [morphe-patcher-reference.md](morphe-patcher-reference.md)):

```kotlin
package app.laftel.patches.misc.example

import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val exampleFeaturePatch = patch(
    name = "Example feature",
    description = "Does X.",
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)

    execute {
        ExampleFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/laftel/extension/example/ExamplePatch;->onStart()V
            """,
        )
    }
}
```

## 4. build

```powershell
.\scripts\build.ps1            # .\gradlew.bat :patches:buildAndroid
.\scripts\build.ps1 -Clean     # clean 먼저
.\scripts\build.ps1 -Full      # + :patches:build (checkAndroidApi, sources/javadoc .mpp)
```

스크립트가 하는 일:

1. JDK 21+, Android SDK, `gradle.properties` 확인. 없으면 설치 방법을 출력하고 exit 1.
2. Gradle 자식 프로세스에만 `JAVA_HOME`=찾은 JDK, (SDK 가 기본 위치에서만 발견되면) `ANDROID_HOME` 전달. `GITHUB_ACTOR`+`GITHUB_TOKEN`이 둘 다 있으면 자식에서 제거.
3. 이전 `patches\build\libs\patches*.mpp` 삭제 후 빌드.
4. 결과 `.mpp` 점검: `extensions/*.mpe` 존재, `classes*.dex` 존재, `META-INF/MANIFEST.MF`의 `Patcher-Version`이 2.9.0 (morphe-desktop 2.7.0 번들 patcher) 인지.

- 첫 빌드는 Gradle 9.9.4 배포본과 의존성을 내려받습니다. 이후에는 `%USERPROFILE%\.gradle\caches`를 쓰고 `--offline`도 가능합니다.
- `generatePatchesList`(→ 루트 `patches-list.json`)는 릴리스가 만드는 파일이므로 손으로 고치거나 로컬에서 커밋하지 않습니다.
- 서명 키(`generateSigningKey`)는 로컬 개발에 만들지 않습니다 (§9 stale `.mpp`/GUI TOFU 참고).

패치 목록 확인 (`list-patches`에서는 `-p`가 `--with-packages`이므로 반드시 `--patches`):

```powershell
$jar = 'tools\morphe-desktop\morphe-desktop-2.7.0-all.jar'
java -jar $jar list-patches --patches patches\build\libs -f laftel.net.laftel --with-options
java -jar $jar options-create -p patches\build\libs -o work\options.json -f laftel.net.laftel
```

## 5. patch

```powershell
.\scripts\patch.ps1 -Validate                                         # 기본 활성 패치 전부
.\scripts\patch.ps1 -Include "Example feature" -Exclusive -Validate   # 이 패치만
.\scripts\patch.ps1 -Exclude "Some patch" -KeepTemp
.\scripts\patch.ps1 -OptionsFile work\options.json
```

| 스크립트 인자 | Morphe `patch` 인자 | 의미 |
|---|---|---|
| (항상) | `-Xmx4g -jar <desktop jar> patch -p patches\build\libs` | 디렉터리를 주면 가장 최근 `.mpp`(sources/javadoc 제외) |
| `-Include a,b` | `-e a -e b` | 활성화 |
| `-Exclude a` | `-d a` | 비활성화 |
| `-Exclusive` | `--exclusive` | `-Include` 것만 실행 (`-Include` 없으면 오류) |
| `-Validate` | `--validate` | 핑거프린트 유일 매치, 느린 패치, minSdk, patch interface 검사 |
| `-Force` | `-f` | 버전 호환성 검사 생략 (새 버전 시험용) |
| `-KeepTemp` | `--disable-purge` | `work\tmp` 임시 파일 보존 |
| `-OptionsFile p` | `--options-file p` | 없으면 Morphe 가 생성 |
| (항상) | `-o work\out\laftel-<ver>-patched.apk -t work\tmp -r work\out\result-<ver>.json` | 기본 출력 위치(`apks\` 옆) 회피 |
| (항상) | `apks\laftel.net.laftel-<ver>.apks` | split 번들 그대로 (Morphe 가 병합, 결과는 arm64 단일 APK) |
| `-Install [-Serial s]` | `-i [s]` (APK 경로 **뒤**) | `-i`는 인자 0..1 개라 앞에 두면 APK 를 serial 로 삼킴 |

- 성공하면 `python -I scripts\analysis\check_apk.py <out.apk>`로 결과를 점검합니다: `assets/index.android.bundle` STORED + 4바이트 정렬, `lib/**/*.so` STORED + 페이지 정렬(4K/16K), `classes*.dex`, v2+ 서명 블록. FAIL 이면 exit 2.
- 시작 전에 이전 `laftel-<ver>-patched.apk`/`result-<ver>.json`을 지우므로, 실패한 실행의 결과를 성공으로 착각하지 않습니다.
- `pwsh -File .\scripts\patch.ps1 -Include a,b`는 배열을 넘기지 못합니다. PowerShell 안에서 `.\scripts\patch.ps1 -Include 'a','b'`로 실행합니다.
- 패치 코드 디버깅 (JDWP, 문서화되지 않은 일반 방법):

  ```powershell
  java -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005 -jar tools\morphe-desktop\morphe-desktop-2.7.0-all.jar patch -p patches\build\libs -o work\out\debug.apk -t work\tmp apks\laftel.net.laftel-3.124.0.apks
  ```
  IDE 의 "Remote JVM Debug"로 5005 에 붙고 `patches/src/main/kotlin`에 중단점을 겁니다.

## 6. install

```powershell
.\scripts\install.ps1                      # 기본: work\out\laftel-3.126.0-patched.apk
.\scripts\install.ps1 -UninstallFirst      # 첫 회: 원본 제거 (확인 프롬프트, 데이터 삭제)
.\scripts\install.ps1 -Apk work\out\laftel-3.124.0-patched.apk -Serial <serial>
```

- 점검: `adb devices`에서 `device` 상태가 정확히 1대(아니면 `-Serial`), `ro.product.cpu.abi`에 `arm64-v8a`, `ro.build.version.sdk >= 26`.
- 설치: `adb -s <serial> install -r -d <apk>`.
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: 기기의 앱이 다른 키(Play 스토어 = Laftel 키)로 서명됨. 스크립트가 원인과 `-UninstallFirst` 재실행을 안내합니다. `-UninstallFirst`는 `ConfirmImpact=High`라 확인을 묻고(`-Confirm:$false`로 생략, `-WhatIf`로 미리 보기), 데이터가 지워집니다.
- 이후에는 같은 `tools\morphe-desktop\morphe-data\morphe.keystore`로 서명되는 한 `-r` 업데이트가 되어 데이터가 유지됩니다.
- 재서명의 부작용: Google Sign-In(GMS 가 서명 인증서 확인 → `DEVELOPER_ERROR` 10), Kakao/Facebook 키 해시, Play Billing, 인증서 제한 API 키가 실패할 수 있습니다. 기기에서 확인 전까지 소셜 로그인과 인앱 결제는 깨진 것으로 간주합니다. 다른 프로세스(GMS, 카카오톡)가 하는 검사는 패치로 고칠 수 없습니다.
- 대안: Morphe Manager(Android)에 로컬 `.mpp` 소스를 추가해 기기에서 패치할 수 있지만, split 번들은 Desktop 이 더 안정적입니다.

## 7. logcat

```powershell
.\scripts\logcat.ps1 -Clear          # 버퍼 비우고 시작 → 앱 실행
.\scripts\logcat.ps1 -All            # 필터 없음
```

- 기본 필터: `pidof laftel.net.laftel`의 PID(앱이 재시작되면 ActivityManager `Start proc <pid>:laftel.net.laftel`로 자동 추적) 또는 태그 `LaftelPatches`, `AndroidRuntime`, `ReactNativeJS`, `ReactNative`, `morphe*`.
- E/F 빨강, W 노랑, `LaftelPatches` 초록. UTF-8 로 디코딩하므로 한국어 로그도 읽힙니다. Ctrl+C 로 종료.
- 확인할 것: `LaftelPatches: Context set`(확장 병합 + Context 주입 성공), `AndroidRuntime: FATAL EXCEPTION`(`VerifyError`/`NoSuchMethodError` 등), `ReactNativeJS`(JS 오류).

## 8. 반복 루프

```powershell
# 코드 수정 후
.\scripts\build.ps1; if ($?) { .\scripts\patch.ps1 -Include "Example feature" -Exclusive -Validate }
.\scripts\install.ps1
.\scripts\logcat.ps1 -Clear
```

- 핑거프린트를 고칠 때는 항상 `-Validate`. 이름이 비슷한 메서드가 여럿이면 `Expected a single match but found N`로 실패합니다.
- 실패 원인 파일: `work\out\result-<ver>.json`, `tools\morphe-desktop\morphe-data\logs\`, `-KeepTemp`의 `work\tmp\`.
- 새 버전 대응: `prepare-apk.ps1 -Version <new>` → `diffapks.py` → `patch.ps1 -Version <new> -Validate -Force`(Compatibility 추가 전) → `Constants.kt`에 `AppTarget` 추가 (`laftel-version-bump` 스킬).

- 기기 테스트(Codex CLI, `gpt-6.1-terra`):

```powershell
.\scripts\emulator-apk.ps1 -Install -Serial emulator-5554    # 사용자 확인 후
.\scripts\codex-test.ps1 -Prompt work\test\<name>.md -Name <name>
```

  - 시나리오 템플릿과 금지 사항은 [device-testing.md](device-testing.md)에 있습니다.

## 9. 문제 해결

| 증상 | 원인 | 해결 |
|---|---|---|
| 클론/CI 에 `gradle.properties`가 없음 (버전이 비거나 release 실패) | 루트 `/gradle.properties`가 `.gitignore`(토큰 방지용)에 걸려 `git add .`가 건너뜀. 하지만 `version=` 때문에 필수 (semantic-release 가 갱신) | `git add -f gradle.properties` 1회. 토큰은 `%USERPROFILE%\.gradle\gradle.properties`에 |
| Linux CI: `/usr/bin/env: 'sh\r'` 또는 `./gradlew: Permission denied` | `gradlew`가 CRLF 로 저장됐거나 git 모드가 100644 | LF 유지(`.gitattributes`), `git add --chmod=+x gradlew` 또는 `git update-index --chmod=+x gradlew`, `git ls-files -s gradlew` = `100755` |
| `-i`/`--install`을 쓰자 APK 를 못 찾음 / 엉뚱한 serial | `-i`와 `--verify-with-sdk`는 인자 0..1 개. `-i input.apks`면 APK 가 serial 로 소비됨 | APK 경로를 `-i` **앞**에 둠 (`patch.ps1 -Install`은 자동 처리) |
| `list-patches -p …`가 엉뚱하게 동작 | `list-patches`에서 `-p`=`--with-packages`, `-o`=`--with-options`, `-i`=`--index` | `list-patches --patches <dir>`. `patch`/`options-create`에서는 `-p`=`--patches` |
| `java -jar morphe-desktop-*-all.jar`, `-p patches-*.mpp` 실패 | PowerShell 은 네이티브 실행 파일 인자의 `*`를 펼치지 않음 | 정확한 파일 이름, `Resolve-Path`, 또는 디렉터리(`patches\build\libs`) 전달 |
| 번들 거부 / 패치 로드 오류 (메시지 예: "needs Morphe patcher X") | `.mpp`의 `Patcher-Version`이 morphe-desktop 번들 patcher(2.9.0)보다 높음. Maven Central 에 `2.9.1-dev.*`가 있음 (정확한 오류 문구는 미검증) | `gradle\libs.versions.toml`의 `morphe-patcher = "2.9.0"` 유지. `build.ps1`이 불일치를 경고 |
| `Could not resolve …ARSCLib…` / `smali…`, HTTP 5xx, 타임아웃 | JitPack 일시 장애 (첫 해석 시 흔함) | 그대로 재실행. 한 번 성공하면 Gradle 캐시 사용 (`--offline` 가능) |
| `401`/`403` from `maven.pkg.github.com` | `GITHUB_ACTOR`+`GITHUB_TOKEN`(또는 `gpr.user`/`gpr.key`)이 있으면 plugin 이 GitHub Packages 를 추가하고, 잘못된 토큰이면 해석 실패 | 로컬 빌드에서 해제 (`build.ps1`은 자식 프로세스에서 자동 제거). 템플릿은 토큰 불필요 |
| `is already signed or not a zip archive`, 예전 패치가 적용됨 | `buildAndroid`가 jar 를 제자리에서 다시 쓰고 캐시가 켜져 있음. 로컬 `morphe-signing.key`가 있으면 재서명 충돌 | `build.ps1`이 이전 `.mpp`를 지움. 그래도면 `build.ps1 -Clean`. 로컬에서는 `generateSigningKey`를 쓰지 않음 |
| Desktop GUI 가 "Review signing key"로 번들 거부 | GUI 는 소스별 번들 서명 키를 TOFU 로 고정. 서명 ↔ 무서명, 키 변경 시 거부 | 한 방식만 유지: 서명하지 않거나(권장) 항상 같은 키로 서명. GUI 는 Settings > Developer options 활성화. CLI 의 로컬 `-p` 강제 여부는 미검증 |
| 패치본을 다시 설치할 때마다 `UPDATE_INCOMPATIBLE` | 결과 APK 서명 키가 바뀜 (`morphe-data\morphe.keystore` 삭제/교체, `--keystore` 변경, 다른 PC) | 같은 `morphe.keystore`를 계속 사용·백업. 키가 바뀌었다면 `install.ps1 -UninstallFirst` (데이터 삭제) |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` (첫 설치) | Play 스토어 원본은 Laftel 키로 서명 | `install.ps1 -UninstallFirst` (사용자 확인 필수, 데이터 삭제) |
| `INSTALL_FAILED_NO_MATCHING_ABIS` | arm64 가 아닌 기기/에뮬레이터 | arm64-v8a 기기 사용 |
| 에뮬레이터에서 시작 직후 `couldn't find DSO to load: libreactnative.so` | x86_64 AVD에서 SoLoader가 APK 안의 `lib/x86_64`를 찾음 (결과 APK 는 arm64 전용 + extractNativeLibs=false) | `scripts\emulator-apk.ps1`로 만든 사본을 설치 ([device-testing.md](device-testing.md)) |
| `SDK location not found. Define … ANDROID_HOME … or sdk.dir` | plugin 에 Windows 기본 SDK 경로 없음 | `setup-tools.ps1`(local.properties 생성) 또는 `ANDROID_HOME` 설정. `build.ps1`은 기본 위치 SDK 를 자동 전달 |
| AGP 가 `platforms;android-37.0`/`build-tools;36.0.0` 누락 또는 라이선스 미동의로 실패 | 패키지 없음 + `licenses\` 기록 없음 (동의돼 있으면 AGP 가 자동 설치 가능, 미검증) | `setup-tools.ps1 -InstallAndroidSdk` (라이선스 직접 동의) |
| `Extension "extensions/extension.mpe" not found` | extension 모듈 미빌드, `extension { name }` 불일치, 소스가 없어 dex 미생성(미검증) | 확장 Java 클래스 1개 이상 유지, `build.ps1` 출력의 `.mpe` 확인 |
| `Failed to match the fingerprint: X` | 버전 변경/앵커 오류 | `work\<ver>\jadx`로 재분석, 비난독화 앵커로 수정. `matchOrNull()` 금지 |
| `Expected a single match but found N matches` (`-Validate`) | 핑거프린트가 너무 느슨함 | `definingClass`, `parameters`, `strings`, filters 추가 |
| 런타임 `VerifyError` / `NoSuchMethodError` / `IncompatibleClassChangeError` | 레지스터 타입, 디스크립터 오타, invoke 종류, R8 이 진입점 제거 | [morphe-patcher-reference.md](morphe-patcher-reference.md)의 smali 규칙, proguard keep 확인 |
| Hermes `Pattern not found in target file` | 패턴이 이 버전 번들에 없음 (문자열 ID 가 릴리스마다 바뀜) | `bundle.hasm`으로 패턴 재도출, 같은 길이 치환 |
| 번들 패치가 기기에서 효과 없음 | CodePush OTA 번들이 내장 번들을 대체 | [react-native-hermes.md](react-native-hermes.md)의 CodePush 고정 방법 |
| hermesc 가 JS 파싱 오류를 냄 | `-b` 없이 실행 (`.hbc` 확장자만 자동 인식) | `hermesc -b -dump-bytecode <bundle>` |
| jadx `OutOfMemoryError` / 매우 느림 | 힙 부족 | `$env:JADX_OPTS = '-Xmx12g'` 후 `prepare-apk.ps1 -Force` (사용자 값이 우선) |
| `Expand-Archive`가 `.apks`를 거부 | 확장자가 `.zip`이 아님 | `tar.exe -xf` (prepare-apk 가 사용) |
| `pwsh -File … -Include a,b`에서 이상한 파라미터 오류 | `-File`은 배열 리터럴을 해석하지 않음 | PowerShell 안에서 `.\scripts\patch.ps1 -Include 'a','b'` |
| logcat 한국어가 깨짐 | 콘솔 코드페이지(CP949) 디코딩 | `logcat.ps1` 사용 (UTF-8 로 디코딩) |
| Google/Kakao/Facebook 로그인 실패, 결제 오류 | 재서명으로 인증서/키 해시 불일치 | 알려진 제한. `Spoof signature` 계열은 앱 내부 조회만 속이며 GMS·카카오톡 쪽 검사는 못 고침 (이 앱에서 동작 미검증) |

## 10. 참고: scripts/_common.ps1 헬퍼

| 함수 | 용도 |
|---|---|
| `Get-RepoRoot` | `scripts\`의 상위 폴더 |
| `Find-Java [-MinimumMajor 21] [-All]` | JAVA_HOME → PATH → Android Studio jbr → 기본 JDK 폴더. `Exe/Home/Major/Version/Source` |
| `Find-AndroidSdk` | `local.properties sdk.dir` → `ANDROID_HOME` → `ANDROID_SDK_ROOT` → `%LOCALAPPDATA%\Android\Sdk`. `Platform/BuildTools/PlatformTools/Licenses` 상태 포함 |
| `Find-Adb` | SDK `platform-tools\adb.exe` → PATH (Morphe 와 같은 우선순위) |
| `Find-Python` | PATH 의 3.10+ (WindowsApps 스텁 제외) |
| `Get-ToolPath <name> [-Required]` | `tools.lock.json`의 `path` → 절대 경로 |
| `Select-AdbDevice`, `Get-AdbProp` | 기기 선택/속성 |
| `Invoke-NativeLive/Capture/ToFile` | 인자 배열 그대로 실행, 환경 변수는 자식에게만 |
| `Write-Step`, `Stop-Script` | 출력, 오류+힌트 후 exit 1 |
