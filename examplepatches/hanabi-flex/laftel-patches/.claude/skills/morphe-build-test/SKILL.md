---
name: morphe-build-test
description: Build the patches bundle, apply it to the Laftel .apks with Morphe Desktop CLI, validate fingerprints, check the output APK, install it and read logcat. Use to test a patch change end to end or when a build/patch/install step fails.
---

# 빌드 → 패치 → 검증 → 설치 → 로그

자세한 설명과 트러블슈팅은 [docs/workflow.md](../../../docs/workflow.md)에 있습니다. 이 스킬은 실행 순서와 판단 기준만 다룹니다.

## 0. 환경 확인

- `pwsh scripts/setup-tools.ps1`을 옵션 없이 실행합니다. 상태표가 나옵니다.
- 필요한 것: Java 21, Android SDK(`platforms;android-37.0`, `build-tools;36.0.0`), `tools/`의 morphe-desktop jar
- 빠진 것이 있으면 사용자에게 알리고 설치 명령을 안내합니다. 시스템 전역 설치는 동의 없이 실행하지 않습니다.

## 1. 빌드

```powershell
pwsh scripts/build.ps1          # .\gradlew.bat buildAndroid → patches\build\libs\patches-<ver>.mpp
```

- 첫 빌드는 Gradle 9.9.4와 의존성을 받으므로 오래 걸립니다. 백그라운드로 실행합니다.
- animalsniffer(`checkAndroidApi`)가 실패하면 패치 코드가 Android API 26에 없는 JDK API를 쓴 것입니다. 해당 API를 바꿉니다.
- `SDK location not found`가 나오면 `local.properties`의 `sdk.dir`이나 `ANDROID_HOME`을 확인합니다.

## 2. 패치

```powershell
pwsh scripts/patch.ps1 -Include "<Patch name>" -Exclusive -Validate
```

- `-Validate`는 모든 핑거프린트가 정확히 1개만 매치하는지 강제합니다. 개발 중에는 항상 켭니다.
- 결과물은 다음 위치에 생깁니다:
  - `work\out\laftel-<ver>-patched.apk`
  - `work\out\result-<ver>.json`
- 스크립트가 끝나면 `check_apk.py`를 자동으로 실행합니다. 번들이 STORED 상태로 정렬돼 있는지, `.so`가 STORED이고 page-aligned인지 확인합니다.
- 실패 메시지별 원인은 [docs/morphe-patcher-reference.md](../../../docs/morphe-patcher-reference.md)의 에러 표를 봅니다. 자주 나오는 것:
  - `Failed to match the fingerprint` / `Expected a single match but found N`: 핑거프린트를 다시 설계합니다. 실패를 숨기지 않습니다.
  - `Extension "extensions/extension.mpe" not found`: 확장 모듈이 빌드되지 않았거나 이름이 다릅니다.
  - Smali 컴파일 오류: 레지스터나 디스크립터 문법 오류입니다. `$`가 `${'$'}`로 이스케이프됐는지 확인합니다.

## 3. 설치 (사용자 확인 필요)

```powershell
pwsh scripts/install.ps1
```

- 기기 조건: arm64-v8a, 3.126.0은 Android 12L(API 32) 이상, 3.124.0은 Android 8.0(API 26) 이상
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE`은 Play 스토어 원본과 서명이 다르다는 뜻입니다.
  - `-UninstallFirst`가 필요하고, 이때 **앱 데이터와 로그인이 지워집니다**.
  - 반드시 사용자 동의를 받은 뒤 실행합니다.
- 같은 keystore(`tools/morphe-desktop/morphe-data/morphe.keystore`)를 계속 쓰면 이후에는 삭제 없이 업데이트됩니다.

- **x86_64 에뮬레이터:** `pwsh scripts/emulator-apk.ps1 -Install -Serial emulator-5554`. 에뮬레이터 전용 사본을 `install -r`로 설치하므로 데이터가 유지됩니다. 이것도 사용자 확인 후에 합니다.

## 4. 런타임 확인

```powershell
pwsh scripts/logcat.ps1 -Clear
```

- `LaftelPatches`: 확장 로그입니다. `Context set`이 보이면 `sharedExtensionPatch`가 동작한 것입니다.
- `AndroidRuntime`의 `VerifyError`: 레지스터 타입이나 크기를 잘못 썼거나 p-register를 덮어썼습니다.
- `NoSuchMethodError` / `ClassNotFoundException`: `dependsOn(sharedExtensionPatch)`가 빠졌거나 디스크립터에 오타가 있습니다.
- `IncompatibleClassChangeError`: invoke 종류가 잘못됐습니다.
- `ReactNativeJS`: JS 레이어 오류입니다.
- 소셜 로그인이나 결제가 실패하는 것은 재서명 때문에 예상되는 현상입니다 (AGENTS.md §6). 패치 버그와 구분합니다.

## 4.1 기능 테스트 (Codex CLI)

구현이 끝나면 기능 테스트는 Codex CLI(`gpt-6.1-terra`)로 진행합니다 (사용자 지정). 절차는 [docs/device-testing.md](../../../docs/device-testing.md)에 있습니다.

1. **시나리오 작성:** `work/test/<name>.md`에 씁니다. 템플릿의 Environment / Expected behavior / Test steps / End state / Rules / Report 절을 모두 채웁니다. Rules에는 §3.1 금지 사항을 그대로 넣습니다.
2. **실행:** `pwsh scripts/codex-test.ps1 -Prompt work/test/<name>.md -Name <name>`을 `run_in_background`로 실행하고, 완료 알림을 기다립니다.
3. **결과 검토:**
   - `work/test/<name>/report.md`를 읽습니다.
   - 핵심 스크린샷(`shots/`)은 직접 열어 확인합니다.
   - FAIL이나 NOT TESTED는 원인을 확인합니다. 로그, 정적 확인, 재시도 중 맞는 방법을 씁니다.
4. **수정 후 재검증:** 코드를 고쳤다면 다시 빌드·패치·설치한 뒤, 바뀐 부분만 회귀 시나리오로 한 번 더 실행합니다.

## 5. 결과 보고

다음 내용을 사용자에게 보고하고, 관련 findings 문서의 "검증 상태"를 업데이트합니다:
- 실행한 명령
- 성공·실패와 핵심 로그 몇 줄
- 기기에서 확인한 동작
