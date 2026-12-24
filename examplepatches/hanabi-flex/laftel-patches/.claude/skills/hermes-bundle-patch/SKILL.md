---
name: hermes-bundle-patch
description: Patch Laftel's Hermes JavaScript bundle (bytecode v99 in 3.126.0, v98 in 3.124.0) (assets/index.android.bundle) with same-length byte replacements via morphe-patches-library hermesPatch. Use only when the behavior cannot be changed from the Java/native-module side; covers CodePush pinning, pattern derivation, uniqueness and per-version variants.
---

# Hermes 번들 바이트 패치 (최후 수단)

먼저 [docs/react-native-hermes.md](../../../docs/react-native-hermes.md)를 읽습니다.
Java 쪽에서 해결할 수 있는지 다시 확인합니다. 예: 네이티브 모듈 반환값, OkHttp interceptor.
번들 패치는 다음 이유로 비용이 큽니다:
- 버전마다 패턴을 다시 만들어야 합니다.
- CodePush OTA가 패치를 무력화할 수 있습니다.

## 0. 선행 조건: 내장 번들 고정

- 앱 자체 CodePush(`com.laftelteam.codepush.CodePushModule`, JS 이름 `LaftelCodePush`)가 OTA로 받은 번들을 `files/bundle/...`에 풀고 APK의 번들 대신 로드할 수 있습니다.
- 그래서 **"내장 번들 고정" 내부 패치**가 먼저 있어야 합니다. 이 패치는 OTA 적용을 막거나 원본 번들 경로를 강제합니다.
  - 앵커 후보: `CodePushModule`의 `applyBundle`, `downloadBundle`, `rollbackToOriginBundle` 메서드와 문자열 `CodePushPrefs`, `LaftelCodePush`
  - 경로 선택 로직(`ad/b` 등)은 난독화돼 있어 앵커로 쓰지 않습니다.
- 이 패치가 아직 없으면 `laftel-analyze`로 먼저 분석하고 만듭니다.

## 1. 의존성 추가 (처음 한 번)

`gradle/libs.versions.toml`:

```toml
[versions]
morphe-library = "2.4.1"   # patcher 2.9.0과 짝. dev 버전(2.5.0-dev.*)은 쓰지 않음

[libraries]
morphe-patches-library = { module = "io.github.morpheapp:morphe-patches-library", version.ref = "morphe-library" }
```

`patches/build.gradle.kts`의 `dependencies { }`에 `implementation(libs.morphe.patches.library)`를 넣습니다. 그 다음 `pwsh scripts/build.ps1`로 빌드되는지 확인합니다.

## 2. 패턴 도출

1. `work/<ver>/hermes/bundle.hasm`에서 바꾸려는 함수와 명령어를 찾습니다. 이 파일은 `prepare-apk.ps1`이 만든 `hermesc -b -dump-bytecode` 결과입니다.
2. 바꿀 바이트열을 정합니다. 두 가지 경우가 있습니다:
   - 문자열: 같은 바이트 수의 다른 문자열로 바꿉니다. 짧으면 공백 등 합법 문자로 채웁니다.
   - 명령어: 같은 폭의 완전한 명령어 시퀀스로 바꿉니다. 예: 조건 점프 → 무조건 점프나 `Mov` 계열, 피연산자 폭을 맞춥니다.
3. **교체 길이는 패턴 길이와 정확히 같아야 합니다.** 라이브러리 `Replacement`는 짧은 교체를 0x00으로 채우는데, v98에서 0x00은 `Unreachable` opcode입니다. 긴 교체는 예외가 납니다.
4. **패턴은 번들에서 유일해야 합니다.** 첫 번째 일치만 교체됩니다. 확인 방법:

```powershell
python -I -c "import sys;d=open(sys.argv[1],'rb').read();p=bytes.fromhex(sys.argv[2]);print(d.count(p))" work\3.124.0\hermes\index.android.bundle "C61FBC03"
```

   결과가 `1`이어야 합니다. 1보다 크면 앞뒤 바이트를 더 붙여 유일하게 만듭니다.
5. 패턴마다 주석을 남깁니다: 무엇을 바꾸는지, 원래 명령어와 새 명령어, 기준 버전.

## 3. 패치 작성

```kotlin
import app.morphe.patches.all.misc.hermes.hermesPatch

// 3.124.0 기준. 문자열 ID와 오프셋은 릴리스마다 바뀐다.
private val exampleHermesPatch = hermesPatch {
    setOf(
        // <설명>: <원래 명령> -> <새 명령>
        "AA BB CC DD" to "AA BB CC EE",
    )
}

@Suppress("unused")
val exampleJsPatch = patch(name = "...", description = "...") {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(codePushPinPatch, exampleHermesPatch)
}
```

- `hermesPatch`는 이름 없는 패치이므로 `dependsOn`으로 연결합니다.
- 이 패치가 하는 일:
  - 매직 바이트를 확인합니다.
  - 첫 일치를 교체합니다.
  - SHA-1 footer를 다시 계산합니다 (v98의 release 런타임은 footer를 검사하지 않지만 계산은 유지됩니다).
- 여러 버전을 동시에 지원해야 하면 버전별 패턴 세트를 따로 둡니다. 모든 패턴이 존재하는 세트를 고르는 방식은 hxreborn의 `hermesVariantsPatch` 방식을 참고합니다.

## 4. 검증

1. `pwsh scripts/patch.ps1 -Include "..." -Exclusive -Validate`를 실행합니다. `Pattern not found`가 나오면 버전이나 패턴이 어긋난 것입니다.
2. 출력 APK에서 `assets/index.android.bundle`이 **STORED이고 길이가 그대로**인지 확인합니다. `check_apk.py`가 자동으로 실행됩니다.
3. 기기에서 확인합니다. JS 오류는 `logcat.ps1`의 `ReactNativeJS` 태그에 나옵니다.
4. 앱을 한 번 재시작해도 패치가 유지되는지 확인합니다. CodePush OTA가 덮어쓰지 않는지 보려는 것입니다.
