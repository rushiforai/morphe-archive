---
name: morphe-new-patch
description: Create a new Morphe patch for Laftel in this repo (Fingerprints.kt + <Feature>Patch.kt + optional extension Java) following AGENTS.md rules, then build and validate it. Use when the user asks to add or implement a patch.
---

# 새 패치 만들기

선행 조건: 훅 지점이 `docs/analysis/findings/`에 근거와 함께 기록돼 있어야 합니다. 없으면 `laftel-analyze` 스킬을 먼저 실행합니다.
범위(AGENTS.md §8)를 벗어나는 요청이면 진행하지 않습니다. §8.1(이용권·멤버십·결제·DRM 우회, 콘텐츠 추출 등)은 사용자가 요청해도 하지 않습니다.

## 1. 위치와 이름 정하기

- 위치: `patches/src/main/kotlin/app/laftel/patches/<category>/<feature>/`
  - `<category>`: `ad`, `layout`, `interaction`, `misc` 중 하나
  - `<feature>`: 소문자 한 단어
- 파일: `Fingerprints.kt`, `<Feature>Patch.kt`
- 확장 Java: `extensions/extension/src/main/java/app/laftel/extension/<feature>/<Feature>Patch.java`
- 패치 이름은 동작을 나타내는 sentence case로 짓습니다. 예: "Disable telemetry". 설명은 한국어 현재형 문장("~합니다.")으로 씁니다 (AGENTS.md §5.1).
- Kotlin 값 이름은 `<camelCase>Patch`입니다. 예: `disableTelemetryPatch`.

## 2. Fingerprints.kt

```kotlin
package app.laftel.patches.misc.example

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Matches `laftel.net.example.Foo.bar(String)`: sends the example event. */
internal object FooBarFingerprint : Fingerprint(
    definingClass = "Llaftel/net/example/Foo;",   // 비난독화 1st-party 클래스만 이렇게 직접 지정
    name = "bar",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),     // 난독화 타입이면 "L"만
    filters = listOf(
        string("example_event"),                   // 고유 문자열이 가장 강한 앵커
    ),
)
```

체크리스트:
- 난독화 이름(`La/b;`, 짧은 메서드·필드 이름)은 쓰지 않습니다.
- 버전 간에도 정확히 1개 메서드에만 매치해야 합니다. 3.123.0에서도 같은 앵커가 있으면 더 좋습니다.
- 클래스는 찾았는데 메서드가 여럿이면 `classFingerprint = OtherFingerprint`로 범위를 좁힙니다.

## 3. `<Feature>Patch.kt`

```kotlin
package app.laftel.patches.misc.example

import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/laftel/extension/example/ExamplePatch;"

@Suppress("unused")
val examplePatch = patch(
    name = "Example",
    description = "예시 이벤트를 보내지 않고 로그로만 남깁니다.",
    default = true,   // 위험하거나 실험적이면 false (AGENTS.md §5.1)
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)   // 확장 코드를 부르는 경우 필수

    execute {
        FooBarFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->onBar(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :keep
                return-void
                :keep
                nop
            """,
        )
    }
}
```

- 단순히 반환값을 고정할 때는 확장이 필요 없습니다: `FooBarFingerprint.method.returnEarly(...)`. import는 `app.morphe.patcher.util.returnEarly`입니다.
- `t0` 같은 임시 레지스터는 문자열형 `addInstructions`/`replaceInstructions`에서만 쓸 수 있습니다.
- Kotlin raw string 안에서 `$`는 `${'$'}`로 씁니다. 내부 클래스 디스크립터에서 주의하세요.
- 옵션은 `booleanOption(key = "...", default = ..., title = "...")`처럼 첫 인자로 `key`를 씁니다.

## 4. 확장 Java (필요할 때)

```java
package app.laftel.extension.example;

import app.laftel.extension.shared.Utils;

@SuppressWarnings("unused")
public final class ExamplePatch {
    /** Injection point. @return true to skip the original method. */
    public static boolean onBar(String value) {
        try {
            Utils.logDebug("onBar: " + value);
            return true;
        } catch (Exception ex) {
            Utils.logException("onBar failure", ex);
            return false;   // 실패하면 원래 동작을 유지
        }
    }
}
```

- 진입점은 `public static`으로 만들고, try/catch로 감싸고, API 24에서 동작하는 API만 씁니다. `R.*`는 쓰지 않습니다.
- Context가 필요하면 `Utils.getContext()`를 씁니다. 이 값은 `sharedExtensionPatch`가 `MainApplication.onCreate()`에서 설정합니다.

## 5. 빌드와 검증

`morphe-build-test` 스킬의 절차를 따릅니다.
1. `pwsh scripts/build.ps1`
2. `pwsh scripts/patch.ps1 -Include "Example" -Exclusive -Validate`: 핑거프린트마다 매치가 1개인지 검증합니다.
3. 설치하고 logcat을 확인합니다. 설치 전에 사용자에게 확인합니다.

## 6. 리뷰와 커밋

- `patch-reviewer` 서브에이전트로 diff를 검토합니다.
- 분석 기록(findings)의 검증 상태를 업데이트합니다.
- 커밋 메시지: `feat(Laftel - Example): <무엇이 바뀌는지 한국어로>` (예: `feat(Laftel - Example): 예시 기능 추가`. 설명은 한국어, AGENTS.md §7) (git이 설치돼 있고 사용자가 요청했을 때만 커밋합니다)
