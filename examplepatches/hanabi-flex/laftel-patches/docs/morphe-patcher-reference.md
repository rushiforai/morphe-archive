# Morphe Patcher API 레퍼런스 (이 프로젝트용)

이 프로젝트에서 패치를 쓸 때 매일 참고하는 레퍼런스입니다. 모든 내용은 아래 버전을 기준으로 합니다.

| 항목 | 값 |
|---|---|
| `morphe-patcher` | **2.9.0** (`gradle/libs.versions.toml`). Desktop 2.7.0에 번들된 버전이라 이보다 올리지 않습니다 |
| Gradle plugin | `software.morphe.patches` **2.3.1** |
| 대상 앱 | `laftel.net.laftel` **3.124.0** (versionCode 4194491). 3.123.0은 참고용이며 Compatibility에 넣지 않습니다 |
| Kotlin 패키지 | `app.laftel.patches.<category>.<feature>` |
| 확장 | `extensions/extension` → `extensions/extension.mpe`, Java 패키지 `app.laftel.extension` |

- 규칙의 근거는 [AGENTS.md](../AGENTS.md) §5에 있습니다. 이 문서는 그 규칙을 API 수준에서 풀어 씁니다.
- 함께 읽을 문서: [docs/analysis/laftel-3.124.0.md](analysis/laftel-3.124.0.md) (앵커), [docs/react-native-hermes.md](react-native-hermes.md) (JS 레이어), [docs/workflow.md](workflow.md) (빌드·패치 루프).
- 범위: UX, 개인정보·텔레메트리, 안정성. DRM 우회와 유료 멤버십·결제·이용권 검증 우회는 이 프로젝트의 범위가 아니며, 이 문서도 다루지 않습니다.
- 표기: "(미검증)"은 소스나 실제 실행으로 확인하지 못한 내용입니다. 나머지는 patcher 2.9.0 소스와 대조했습니다(§12 출처).

## 목차

1. [Patch DSL과 실행 순서](#1-patch-dsl과-실행-순서)
2. [Compatibility, AppTarget, ApkFileType](#2-compatibility-apptarget-apkfiletype)
3. [옵션](#3-옵션)
4. [Fingerprint](#4-fingerprint)
5. [Instruction filter와 InstructionLocation](#5-instruction-filter와-instructionlocation)
6. [InstructionExtensions와 레지스터 규칙](#6-instructionextensions와-레지스터-규칙)
7. [util 헬퍼](#7-util-헬퍼)
8. [리소스와 에셋](#8-리소스와-에셋)
9. [확장 (extensions/extension)](#9-확장-extensionsextension)
10. [패치 코드는 Android에서도 실행된다](#10-패치-코드는-android에서도-실행된다)
11. [디버깅과 오류 표](#11-디버깅과-오류-표)
12. [출처](#12-출처)

### 자주 쓰는 import

| 심볼 | import |
|---|---|
| `patch`, `PatchException`, `compareVersions`, 전역 함수(`classDefBy`, `packageMetadata`, `resourceFile`, `replaceStrings` …) | `app.morphe.patcher.patch.*` |
| `Compatibility`, `AppTarget`, `ApkFileType` | `app.morphe.patcher.patch.*` |
| 옵션 팩토리 (`booleanOption`, `intOption` …) | `app.morphe.patcher.patch.*` |
| `Fingerprint`, `StringComparisonType`, 필터 (`string`, `literal`, `methodCall`, `fieldAccess`, `opcode`, `newInstance`, `checkCast`, `instanceOf`, `anyInstruction`, `resourceLiteral`) | `app.morphe.patcher.*` |
| `InstructionLocation.MatchAfterWithin` 등 | `app.morphe.patcher.InstructionLocation.*` |
| `addInstructions`, `removeInstruction`, `getInstruction`, `instructions` | `app.morphe.patcher.extensions.InstructionExtensions.*` |
| `returnEarly`, `returnLate`, `addMethod`, `addPatchInterface`, `findFreeRegister`, `getReference` … | `app.morphe.patcher.util.*` |
| `ExternalLabel` | `app.morphe.patcher.util.smali.ExternalLabel` |
| `resourceId`, `hasResourceId`, `ResourceType` | `app.morphe.patcher.resource.*` |
| `Opcode`, `AccessFlags`, 명령어 인터페이스 | `com.android.tools.smali.dexlib2.*` |
| `COMPATIBILITY_LAFTEL` | `app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL` |
| `sharedExtensionPatch` | `app.laftel.patches.shared.misc.extension.sharedExtensionPatch` |

---

## 1. Patch DSL과 실행 순서

### 1.1 선언

```kotlin
fun patch(
    name: String? = null,
    description: String? = null,
    default: Boolean = true,
    block: PatchDefinition.() -> Unit = {},
): Patch
```

| `PatchDefinition` 멤버 | 설명 |
|---|---|
| `compatibleWith(vararg Compatibility)` | 사용자용 패치는 항상 `compatibleWith(COMPATIBILITY_LAFTEL)` |
| `dependsOn(vararg Patch)` | 의존 패치를 먼저 실행합니다. 확장 코드를 부르면 `sharedExtensionPatch` 필수 |
| `extendWith("extensions/extension.mpe")` | inline 함수. 패치 번들 classloader에서 리소스를 읽습니다. 없으면 `PatchException("Extension \"…\" not found")` |
| `extendWith(Supplier<InputStream>)`, `extendWithAll(...)` | 스트림을 직접 넘기는 형태. 이 프로젝트는 쓰지 않습니다 |
| `execute { }` | 본 작업. **receiver 없음**: 전역 함수(`classDefBy`, `resourceFile` …)를 그대로 부릅니다 |
| `finalize { }` | 모든 패치의 execute가 끝난 뒤 실행됩니다(§1.3) |
| `category(name)`, `availability { }` | 존재합니다. 이 프로젝트에서는 아직 쓰지 않습니다 (세부 동작 미검증) |
| 옵션 팩토리 | §3 |

- `bytecodePatch`, `resourcePatch`, `rawResourcePatch`, `fingerprint { }` DSL, `get(path)`는 deprecated입니다. 쓰지 않습니다.
- `name = null`인 패치는 PatchLoader가 목록에 올리지 않습니다. `dependsOn`으로만 실행됩니다(내부 배관용).
- 위험하거나 실험적인 패치는 `default = false`로 둡니다 (AGENTS.md §5.1).
- 의도적인 실패는 `throw PatchException("...")`로 냅니다. 생성자: `(String)`, `(String, Throwable?)`, `(Throwable)`.

```kotlin
package app.laftel.patches.misc.example

import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val exampleFeaturePatch = patch(
    name = "Example feature",                     // sentence case, 동작 이름
    description = "예시 이벤트를 보내지 않고 로그로만 남깁니다.",  // 한국어 현재형 문장 (AGENTS.md §5.1)
    default = true,                               // 위험하거나 실험적이면 false (AGENTS.md §5.1)
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)

    execute {
        // §4~§7 참고
    }
}
```

### 1.2 전역 함수 (`PatchFunctions.kt`)

`execute`/`finalize` 밖(패치나 핑거프린트 **선언 시점**)에서 부르면 다음 예외가 납니다.
`This is only available while an APK is being patched. If this is from declaring a patch or a fingerprint, then use a lambda …`
선언 시점에 다른 핑거프린트 값이 필요하면 람다를 씁니다. 예: `newInstance(type = { OtherFingerprint.originalClassDef.type })`.

| 분류 | 함수 |
|---|---|
| 메타데이터 | `packageMetadata` (`packageName`, `versionName`, `versionCode: String`, `signingCertificates` …), `validate`(검증 모드 여부), `fileWorkspace` |
| 클래스 조회 | `classDefBy(type)` / `classDefByOrNull`, `mutableClassDefBy(type)` / `mutableClassDefByOrNull`, `classDefByStrings(literal, comparison = EQUALS)` |
| 클래스 순회 | `classDefForEach { }`, `getAllClassesWithStrings()`. 느리므로 피합니다(AGENTS.md §5.2) |
| 클래스 제거 | `removeClasses(vararg String)`, `removeClasses(Collection)`, `removeClasses { predicate }` → 제거 개수 `Int` |
| 문자열 치환 | `replaceStrings(vararg Pair<StringFilter, String>): Int`, `replaceStrings(vararg filters) { method, index, string -> String? }` |
| 리소스 | `resourceFile`, `resourceXml`, `resourceXmlOrNull`, `readXml`, `document`, `listDecodableFiles`, `decode`, `listApkEntries`, `deleteResource` (§8) |
| 서명 | `retainOriginalV1Signature()`, `retainOriginalV2Signature()` (minSdk 28 필요). 쓰지 않습니다 |
| 버전 비교 | `compareVersions(v1: String?, v2: String?): Int`. 숫자 단위로 비교합니다(`3.99 < 3.100`, `1.2 == 1.2.0`, `-dev` 접미사는 릴리스보다 앞) |

`replaceStrings`는 매치가 0개여도 예외를 던지지 않습니다. 반환값을 확인합니다. annotation 값과 static 필드 초기값은 바꾸지 않습니다(`const-string` 명령어만 대상).

```kotlin
execute {
    val replaced = replaceStrings(string("old_value") to "new_value")
    if (replaced == 0) throw PatchException("old_value not found")
}
```

### 1.3 실행 순서 (`Patcher.kt`)

```
선택된 패치를 name 순으로 정렬 (sortedBy { it.name })
 └ 각 패치 P (아직 실행 전이면):
     1. P의 의존 패치를 재귀적으로 먼저 실행 (각 의존 패치도 2~3 단계를 거침)
     2. P의 extendWith 확장을 병합 (mergeExtension)
     3. P.execute
모든 execute 후: 성공한 패치의 finalize를 실행 역순(asReversed)으로 호출
검증 모드(--validate)에서만: checkAppTargetMinSdk(), checkPatchInterfaces()
```

- 결과는 패치 단위로 캐시됩니다. 여러 패치가 같은 의존 패치를 가져도 한 번만 실행됩니다.
- 의존 패치가 실패하면: `The patch "X" depends on "Y", which raised an exception`.
- 이미 실패한 패치를 다시 요청하면: `The patch 'X' failed previously`.
- 확장은 그 패치의 execute **직전에** 병합됩니다. 확장 클래스를 쓰는 패치가 `sharedExtensionPatch`에 의존하지 않으면 클래스가 아직 없습니다.
- finalize가 역순이므로, 먼저 실행된 의존 패치(`sharedExtensionPatch`)의 finalize가 가장 나중에 실행됩니다. 그래서 index 0에 넣은 `setContext` 호출이 다른 패치가 index 0에 넣은 코드보다 앞에 옵니다(§9.4).
- 검증 모드에서는 100ms를 넘는 패치가 `Patch took … to execute: X`로 기록됩니다(`SLOW_PATCH_NANOS`).

---

## 2. Compatibility, AppTarget, ApkFileType

### 2.1 시그니처 (`Compatibility.kt`)

```kotlin
Compatibility(
    packageName: String,
    name: String,                       // packageName이 있으면 필수. 런처 이름 사용
    description: String? = null,
    apkFileType: ApkFileType? = null,
    appIconColor: Int? = null,          // 0xRRGGBB. 알파는 0이어야 함 ("#RRGGBB" String 오버로드도 있음)
    signatures: Set<String>? = null,    // 원본 서명 인증서 SHA-256 hex 64자, 콜론 없음
    targets: List<AppTarget> = listOf(AppTarget(null)),
    formFactor: FormFactor? = MOBILE,   // MOBILE, TV, WEARABLE, AUTOMOTIVE
)

AppTarget(
    version: String?,                   // null = 모든 버전. 이 프로젝트에서는 금지
    versionCodes: Map<SupportedAbi, Int>? = null,  // version 없이 선언하면 예외
    isExperimental: Boolean = false,
    minSdk: Int? = null,                // 생략 (아래 참고)
    description: String? = null,
)
AppTarget(version: String, versionCode: Int, ...)  // 모든 ABI에 같은 versionCode
```

| `ApkFileType` | 의미 |
|---|---|
| `APK`, `APKM`, `APKS`, `XAPK` | 권장 형식. 강제하지 않습니다 ("a recommendation but not strictly enforced") |
| `APK_REQUIRED`, `APKM_REQUIRED`, `APKS_REQUIRED`, `XAPK_REQUIRED` | 해당 형식을 강제합니다 |

`SupportedAbi`: `ARM64_V8A`, `ARMEABI_V7A`, `X86_64`, `X86`.

검증 규칙(생성 시 예외):
- 패키지 이름 정규식을 검사합니다.
- `appIconColor`에 알파가 있으면 `App icon color must be 0xRRGGBB format`.
- `signatures`는 `^[0-9a-fA-F]{64}$`만 허용합니다.
- `targets`는 비어 있으면 안 되고, 같은 version이 중복되면 안 됩니다.

### 2.2 이 프로젝트의 `COMPATIBILITY_LAFTEL`

[`patches/src/main/kotlin/app/laftel/patches/shared/Constants.kt`](../patches/src/main/kotlin/app/laftel/patches/shared/Constants.kt):

```kotlin
val COMPATIBILITY_LAFTEL = Compatibility(
    name = "라프텔",                    // manifest android:label 해석값
    packageName = "laftel.net.laftel",
    apkFileType = ApkFileType.APKS,     // 입력이 .apks split bundle. Morphe가 직접 병합
    appIconColor = 0x816BFF,
    signatures = setOf("…"),            // 실제 값은 Constants.kt 참조
    targets = listOf(AppTarget(version = "3.124.0")),
)
```

패치에서는 `compatibleWith(COMPATIBILITY_LAFTEL)`만 씁니다. 패치마다 버전을 따로 적지 않습니다.

새 버전 추가(절차는 `.claude/skills/laftel-version-bump/SKILL.md`):

```kotlin
targets = listOf(
    AppTarget(version = "3.125.0", isExperimental = true),  // 모든 핑거프린트 --validate 통과 후 플래그 제거
    AppTarget(version = "3.124.0"),
),
```

주의:
- **`minSdk`는 생략합니다.** `AppTargetMinSdkCheck`는 `effective = max(declared ?: 26, 26)`으로 계산합니다. 24를 선언해도 26과 같고, 26보다 크게 선언하면 WARNING이 납니다. `MIN_SUPPORTED_SDK = 26`.
- `excluding(vararg versions)`로 모든 target을 빼면 `listOf(AppTarget(null))`, 즉 **모든 버전**으로 되돌아갑니다. 함정입니다. `including(vararg AppTarget)`은 버전 내림차순으로 정렬합니다.
- `supports(versionName, versionCode)`로 지원 여부를 직접 확인할 수 있습니다.
- `version = null`은 쓰지 않습니다(AGENTS.md §5.8).
- 선언되지 않은 버전의 APK에는 패치가 호환되지 않는 것으로 처리됩니다(정확한 동작과 메시지는 미검증). CLI `-f/--force`는 버전 검사를 건너뛰지만, 핑거프린트가 맞는다는 보장은 없습니다.

---

## 3. 옵션

모든 팩토리는 **`key`가 첫 인자**입니다. 공식 문서 예제의 `stringOption(name = …)`은 2.9.0에서 컴파일되지 않습니다.

```kotlin
fun <T> xxxOption(
    key: String,
    default: T? = null,
    values: Map<String, T?>? = null,     // 표시 이름 → 값 (프리셋)
    title: String? = null,
    description: String? = null,
    required: Boolean = false,
    validator: Option<T>.(T?) -> Boolean = { true },
): Option<T>
```

| 종류 | 팩토리 |
|---|---|
| 단일 값 | `stringOption`, `intOption`, `booleanOption`, `floatOption`, `longOption` |
| 리스트 | `stringsOption`, `intsOption`, `booleansOption`, `floatsOption`, `longsOption` |
| 제네릭 | `option<T>(...)` |
| 경로 계열 | `folderOption`, `filePathOption`, `filesOption`, `imageOption`, `colorOption` |
| 슬라이더 | `intSliderOption`, `floatSliderOption`, `intRangeOption`, `floatRangeOption` |

- 각 팩토리는 최상위 함수와 `PatchBuilder<*>` 확장 두 가지로 있습니다(`floatsOption`은 확장만 있음). `patch { }` 블록 안에서 부르면 확장이 선택되고, `.also { it() }`로 **자동 등록**됩니다.
- 델리게이트로 읽으면 타입이 `T?`입니다. 값은 execute 시점에만 확정됩니다.
- 옵션의 식별자는 `key`입니다(UI에는 `title`이 보임). key를 바꾸면 사용자의 저장된 옵션이 깨집니다.
- 예외: `OptionException.InvalidValueTypeException`, `ValueValidationException`, `ValueRequiredException`(`required = true`인데 null), `OptionNotFoundException("No option with key $key")`.
- CLI에서는 `scripts/patch.ps1 -OptionsFile <json>` → `--options-file`로 넘깁니다. 파일 형식은 `morphe-desktop options-create`로 만든 것을 기준으로 합니다(세부 형식 미검증).

옵션 값은 패치 시점에 바이트코드로 **구워 넣습니다**. 확장에 stub 메서드를 두고 `returnEarly`로 덮는 방식이 가장 단순합니다.

```kotlin
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

// 확장(가상의 예): public static int getLogLevel() { return 1; }
internal object LogLevelStubFingerprint : Fingerprint(
    definingClass = "Lapp/laftel/extension/example/ExampleSettings;",
    name = "getLogLevel",
    returnType = "I",
    parameters = listOf(),
)

val exampleLoggingPatch = patch(name = "Example logging", default = false) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)

    val logLevel by intOption(
        key = "logLevel",
        default = 1,
        values = mapOf("끔" to 0, "정보" to 1, "디버그" to 2),
        title = "로그 수준",
        description = "LaftelPatches logcat 태그의 로그 수준입니다.",
        required = true,
        validator = { it != null && it in 0..2 },
    )

    execute {
        LogLevelStubFingerprint.method.returnEarly(logLevel!!)
    }
}
```

stub 본문이 유지되는 것은 `extensions/proguard-rules.pro`의 `-dontoptimize`와 전체 keep 덕분입니다. 규칙을 좁히면 R8이 호출부에 상수를 인라인해 패치가 효과를 잃을 수 있습니다(미검증).

---

## 4. Fingerprint

### 4.1 생성자 파라미터

`internal object XxxFingerprint : Fingerprint(...)`로 `Fingerprints.kt`에 선언합니다.

| 파라미터 | 매칭 방식 | 메모 |
|---|---|---|
| `classFingerprint` | 다른 핑거프린트가 찾은 클래스 안에서만 검색 | `definingClass`와 동시 사용 불가 |
| `definingClass` | 클래스 타입. §4.2 비교 규칙 | 비난독화 1st-party 클래스만 완전형으로 |
| `superclass`, `interfaces` | 클래스의 상위 타입 | |
| `name` | **정확히 일치** | `<init>`, `<clinit>`도 여기로 |
| `accessFlags` | **모든 비트 일치** | `isStatic`과 동시 사용 불가 |
| `isStatic` | static 비트만 검사 | |
| `returnType` | §4.2 | 생성자(`V` + CONSTRUCTOR 플래그)는 returnType을 무시 |
| `parameters: List<CharSequence>` | §4.2, **개수 정확히 일치** | 난독화 타입은 `"L"` |
| `filters: List<InstructionFilter>` | §5 | 넘기면 비어 있으면 안 됨 |
| `strings: List<String>` | EQUALS, 순서 무관, 위치 지정 불가 | 새 코드는 `string()` 필터를 권장 |
| `custom` | 람다 | 인덱싱 불가, 사용 금지(AGENTS.md §5.2) |

- 하나 이상 지정해야 합니다(`At least one field must be set`).
- `strings`의 EQUALS 비교는 2.x의 `EXACT_FINGERPRINT_STRINGS` 동작입니다(예전 1.x는 CONTAINS).

### 4.2 `StringComparisonType` 추론 (타입 선언)

`definingClass`, `returnType`, `parameters`, 필터의 타입 인자에 적용됩니다. 값 `EQUALS`, `CONTAINS`, `STARTS_WITH`, `ENDS_WITH`.

| 선언 값 | 비교 | 예 |
|---|---|---|
| primitive 한 글자 `B C D F I J S V Z` | EQUALS | `"Z"`, `"V"` |
| `"L"` 또는 `"["` 단독 | STARTS_WITH | `"L"` = 아무 객체 |
| `[`로 시작하고 `;`로 끝남, 또는 primitive 배열 | EQUALS | `"[Ljava/lang/String;"`, `"[B"` |
| 그 밖의 `[`로 시작 | STARTS_WITH | `"[Lcom/facebook/"` |
| `L`로 시작하고 `;`로 끝남 | EQUALS | `"Ljava/lang/String;"` |
| `L`로 시작, `;` 없음 | STARTS_WITH | `"Lcom/laftelteam/codepush/"` |
| `;`로만 끝남 | ENDS_WITH | `"/CodePushModule;"` |
| 그 밖 | CONTAINS | `"codepush"` |
| 빈 문자열 | 예외 `type cannot be empty` | |
| 다른 한 글자 | 예외 `Unknown type declaration` | |

### 4.3 매치 API

| API | 반환 / 동작 |
|---|---|
| `match()` | `Match`. 실패 시 `PatchException("Failed to match the fingerprint: $this")` |
| `match(classDef)`, `match(method)`, `match(method, classDef)` | 범위를 지정해 매치 |
| `matchAll()`, `matchAll(range)`, `matchAll(classDef[, range])` | 여러 매치. `range`로 개수 기대치 지정 |
| `matchAllClasses()`, `matchAllClasses(range)` | 클래스 단위 |
| `originalClassDef`, `originalMethod` | **읽기 전용**. 읽기만 할 때 이것을 씁니다(mutable 변환 비용·메모리 절약) |
| `classDef: MutableClass`, `method: MutableMethod` | 수정용 |
| `instructionMatches: List<Match.InstructionMatch>` | 필터별 매치. 필터가 없으면 `Fingerprint declared no instruction filters` |
| `stringMatches` | `strings` 파라미터의 매치 |
| `clearMatch()` | 캐시된 매치를 지웁니다 |
| `patchException()` | 위 실패 메시지의 `PatchException`을 만듭니다 |

`Match.InstructionMatch(filter, index, instruction)`: `getInstruction<T>()`, `methodReference`, `fieldReference`, `getMethodCalled(): MutableMethod`, `getFieldAccessed(): MutableField`.

**`matchOrNull()`과 `*OrNull` 계열로 실패를 숨기지 않습니다** (critic C3, 공식 CONTRIBUTING: "Assume fingerprints always match"). 버전마다 코드 모양이 다르면 버전 게이트와 `…LegacyFingerprint`를 씁니다.

```kotlin
execute {
    // 3.124.0만 지원하는 지금은 필요 없음. target이 둘 이상일 때의 형태.
    val fingerprint =
        if (compareVersions(packageMetadata.versionName, "3.125.0") >= 0) FooFingerprint
        else FooLegacyFingerprint
    fingerprint.method.returnEarly()
}
```

### 4.4 캐시와 인덱스 이동

- 매치 결과는 `clearMatch()` 전까지 캐시됩니다. `instructionMatches[i].index`는 **수정 전** 인덱스입니다.
- 한 메서드에 여러 군데 주입할 때는 **뒤 인덱스부터** 수정합니다. 또는 수정 후 `clearMatch()`하고 다시 매치합니다.
- 검증 모드에서 `match()`가 2개 이상 찾으면: `Fingerprint validation failed. Expected a single match but found N matches: … Matched methods: …`.

### 4.5 속도와 인덱싱

검색 순서(앞 단계에서 후보가 정해지면 뒤 단계는 건너뜀):

1. `classFingerprint` → 그 클래스만
2. `definingClass` → 접두어 후보 클래스
3. 필터의 `string()` → const-string 인덱스로 후보 클래스
4. `literal`/참조(`methodCall`, `fieldAccess`, 타입)/선언 인덱스 후보
5. `anyInstruction` 안의 문자열 → 문자열이 있는 모든 클래스
6. 메서드 선언(이름·시그니처)으로 `classesDeclaring`, 그래도 없으면 **전체 스캔**

팁:
- `definingClass` 완전형 또는 고유 `string()` 하나면 거의 즉시 매치됩니다.
- `custom` 람다와 사용자 정의 `InstructionFilter`는 인덱싱되지 않습니다.
- 검증 모드에서 10ms를 넘는 핑거프린트는 `Fingerprint took … to resolve`로 기록됩니다(`SLOW_MATCH_NANOS`). 나오면 앵커를 보강합니다.
- Manager(Android)에서는 메모리가 작습니다. 읽기는 `originalMethod`, `originalClassDef`로 합니다.

### 4.6 라프텔 앵커 예

안정 앵커: `laftel.net.*`, `net.laftel.player.*`, `laftel.net.laftel.{MainActivity,MainApplication,BuildConfig}`, `com.laftelteam.codepush.*`, `com.facebook.react.*` public API, `Native*Spec`, keep된 `expo.modules.*`, 문자열 리터럴.
**난독화 이름(`La/b;`, `Lad/b;`, `LUh/s;` 등)은 매 릴리스 바뀌므로 절대 쓰지 않습니다.**

```kotlin
package app.laftel.patches.misc.codepush

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Matches `CodePushModule.downloadBundle(String, String, Promise)`: OTA bundle download entry. */
internal object CodePushDownloadBundleFingerprint : Fingerprint(
    definingClass = "Lcom/laftelteam/codepush/CodePushModule;",
    name = "downloadBundle",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
    filters = listOf(string("DOWNLOAD_ERROR")),
)
```

3.124.0 dex에서 `downloadBundle`이 `"DOWNLOAD_ERROR"`를 참조하는 것을 확인했습니다. 같은 문자열을 난독화 클래스 `Lad/f;`도 쓰므로 `definingClass`+`name`이 유일성을 보장합니다. 새 버전에서는 `dexsearch.py <apks> strxref '^DOWNLOAD_ERROR$'`로 다시 확인합니다.

---

## 5. Instruction filter와 InstructionLocation

### 5.1 필터

| 필터 | 시그니처 요약 | 메모 |
|---|---|---|
| `string` | `string(string, comparison = EQUALS, location)`, `string({ … })` | 가장 강한 앵커 |
| `literal` | `literal(Long \| Int \| Double \| Float \| () -> Long?, opcodes: List<Opcode>? = null, location)` | 상수 값. Float/Double은 raw bits로 비교 |
| `resourceLiteral` | `resourceLiteral(ResourceType, name, exceptionIfResourceNotFound = true, location)` | 리소스 ID. **FULL 디코드 유발**(§8) |
| `methodCall` | `methodCall(definingClass?, name?, parameters?, returnType?, opcodes? \| opcode, location)` | `name`은 정확히 일치. `definingClass = "this"`는 둘러싼 클래스(상위 클래스 제외) |
| | `methodCall(smali = "Lfoo;->bar(I)V")`, `methodCall(reference)`, 람다형 | |
| `fieldAccess` | `fieldAccess(definingClass?, name?, type?, opcodes? \| opcode, location)`, `fieldAccess(smali = "Lfoo;->f:I")` | |
| `newInstance` | `newInstance(type)` (`String`, `() -> String`, `() -> ClassDef`) | `NEW_INSTANCE`, `NEW_ARRAY` |
| `instanceOf` | `instanceOf(type)` | `INSTANCE_OF` |
| `checkCast` | `checkCast(type)` | `CHECK_CAST` |
| `opcode` | `opcode(Opcode, location)` | 단독으로는 약함 |
| `OpcodesFilter.opcodesToFilters(vararg Opcode?)` | `null` = 와일드카드 | 첫 필터는 아무 위치, 나머지는 `MatchAfterImmediately` |
| `anyInstruction` | `anyInstruction(vararg filters, location)` | OR |
| 사용자 정의 | `fun interface InstructionFilter { fun matches(enclosingMethod: Method, instruction: Instruction): Boolean }` | 인덱싱 불가. 피합니다 |

```kotlin
// 문법 예시. 실제 순서와 유일성은 -Validate로 확인합니다.
filters = listOf(
    string("DOWNLOAD_ERROR"),
    methodCall(
        definingClass = "Lcom/facebook/react/bridge/Promise;",
        name = "reject",
        parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        returnType = "V",
    ),
)
```

### 5.2 `InstructionLocation`

| 위치 | 의미 | 첫 필터로 |
|---|---|---|
| `MatchAfterAnywhere()` | **기본값**. 이전 매치 뒤 어디든, 가까운 것부터 | 가능 |
| `MatchFirst()` | 메서드의 첫 명령어(index 0) | 첫 필터 전용 |
| `MatchAfterImmediately()` | 이전 매치 바로 다음 | 불가 |
| `MatchAfterWithin(n)` | 이전 매치 뒤 n개 이내. 첫 필터면 앞쪽 n+1개 이내 | 가능 |
| `MatchAfterLast()` | 이전 매치 뒤, 가장 먼 것부터 | 가능 |
| `MatchBeforeAnywhere()` | 이전 매치 앞 어디든 | 불가 |
| `MatchBeforeFirst()`, `MatchBeforeImmediately()`, `MatchBeforeWithin(n)` | 앞쪽 버전 | 불가 |

- `MatchAfterAtLeast`, `MatchAfterRange`는 HIDDEN deprecated입니다.
- 기본값을 씁니다. `MatchAfterImmediately()`는 invoke → move-result처럼 실제로 붙어 있을 때만 씁니다. 간격이 필요하면 `MatchAfterWithin(n)`에 1~5의 여유를 둡니다(공식 CONTRIBUTING).
- 뒤 필터가 실패하면 앞 필터들을 다음 후보로 다시 시도합니다(`RETRY_ALL_INSTRUCTION_FILTERS`, `Fingerprint.retryAllFilters = true`).
- 필요한 명령어 인덱스는 수동 순회 대신 필터로 추가하고 `instructionMatches[i].index`로 얻습니다(공식 conventions).

```kotlin
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

filters = listOf(
    methodCall(definingClass = "Landroid/content/Context;", name = "getPackageName"),
    opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
)

// execute 안
val resultIndex = FooFingerprint.instructionMatches[1].index
val register = FooFingerprint.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA
```

---

## 6. InstructionExtensions와 레지스터 규칙

### 6.1 API (`app.morphe.patcher.extensions.InstructionExtensions`)

| 함수 | t-레지스터 | 메모 |
|---|---|---|
| `addInstructions(index, smali: String, vararg ExternalLabel)` | 가능 | 기본 도구 |
| `addInstructions(index, List<BuilderInstruction>)` | 불가 | |
| `addInstruction(index, String \| BuilderInstruction)`, `addInstruction(String)`(끝에 추가) | **불가** | 레지스터 복사가 필요하면 실패 |
| `replaceInstructions(index, smali \| List)` | 문자열형만 가능 | |
| `replaceInstruction(index, String \| BuilderInstruction)` | **불가** | |
| `removeInstruction(index)`, `removeInstructions(index, count)`, `removeInstructions(count)` | | |
| `getInstruction(index)`, `getInstruction<T>(index)`, `getInstructionOrNull(index)` | | |
| `instructions`, `instructionsOrNull` | | `Method`는 읽기용, `MutableMethod`는 `MutableList` |

- `addInstructionsWithLabels`는 deprecated입니다. `addInstructions(index, smali, ExternalLabel(...))`를 씁니다.
- 인덱스 없는 `addInstructions(String)`은 HIDDEN입니다.

### 6.2 레지스터 규칙

**t-레지스터 (`t0`, `t1`, …)**
- 문자열형 `addInstructions`/`replaceInstructions`에서만 씁니다.
- 패처가 liveness 분석(예외 핸들러 포함)으로 빈 레지스터를 고릅니다. v16 미만을, 파라미터보다 로컬을 우선합니다.
- `t0`에 long/double을 넣으면 `t1`도 차지합니다.
- 쓰기 전에 읽으면 `PatchException`입니다. 블록이 끝나면 값은 보존되지 않습니다.
- 빈 레지스터가 없으면 명령어 추가 없이 레지스터 수를 늘립니다. 이때 p-레지스터 번호가 밀리므로 숫자로 저장해 둔 p 레지스터는 `p0Register`로 다시 계산합니다. 기존 `iget`의 p0가 v15를 넘게 되면 예외가 납니다.

**v0 == p0 함정**
로컬이 없는 메서드의 index 0에서는 `v0`가 곧 `p0`입니다. 하드코딩한 `v0`에 결과를 쓰고 원래 코드로 돌아가면 `this`(또는 첫 파라미터)가 깨져 `VerifyError`나 오동작이 납니다. 즉시 `return`하는 경우가 아니면 `t0`를 씁니다.

```kotlin
// 나쁨: 원래 코드로 계속 진행하는데 v0를 덮어씀
"""
    invoke-static {}, $EXTENSION_CLASS->isEnabled()Z
    move-result v0
    if-eqz v0, :keep
    return-void
    :keep
    nop
"""
// 좋음: t0
"""
    invoke-static {}, $EXTENSION_CLASS->isEnabled()Z
    move-result t0
    if-eqz t0, :keep
    return-void
    :keep
    nop
"""
```

**v15를 넘는 레지스터**
- 대부분 자동으로 맞춥니다(더 넓은 포맷, `/range` 호출 변환, 복사).
- `if-eq`/`if-ne` 같은 두 레지스터 비교는 직접 복사합니다: `move-object/from16 t0, p1`.
- `addInstruction`(단수)·`replaceInstruction`(단수)은 복사가 필요하면 실패합니다. 그래서 `sharedExtensionPatch`는 `invoke-static/range { p0 .. p0 }`를 씁니다. `/range`는 레지스터 번호 제한이 없습니다.

**Kotlin raw string의 `$`**
`"""…"""` 안에서 `$name`은 문자열 보간입니다. 내부 클래스 디스크립터는 `${'$'}`로 씁니다.

```kotlin
"invoke-static { p0 }, Llaftel/net/example/Outer${'$'}Inner;->run(Ljava/lang/Object;)V"
```

**invoke 종류**

| 대상 | 명령 |
|---|---|
| static 메서드 | `invoke-static` |
| 일반 인스턴스 메서드(클래스) | `invoke-virtual` |
| 인터페이스 메서드 | `invoke-interface` |
| private 메서드, 생성자 `<init>` | `invoke-direct` |
| 상위 클래스 구현 | `invoke-super` |
| 레지스터 5개 초과 또는 v15 초과 | 위 명령의 `/range` 형 |

종류가 틀리면 런타임에 `IncompatibleClassChangeError`가 납니다. 반환값은 타입에 맞게 `move-result`(int 계열), `move-result-object`, `move-result-wide`로 받습니다. 틀리면 `VerifyError`입니다.

**smali 오류 메시지**
- 문법 오류: `Encountered N parser syntax errors and M lexer syntax errors!`. 임시 레지스터 관련 힌트가 붙습니다(단수 함수에서 t0를 쓴 경우 등).
- 레지스터가 포맷에 맞지 않음: `Could not compile the instructions:` (`UncompilableInstructionsException`).

### 6.3 예: 인스턴스 메서드 앞에서 조기 반환

`downloadBundle(String, String, Promise)`는 인스턴스 메서드입니다. `p0 = this`, `p1 = url`, `p2 = version`, `p3 = promise`.

```kotlin
// 예시: OTA 번들 다운로드를 거절해 내장 번들을 유지한다 (안정성 목적).
// JS 쪽이 이 reject를 어떻게 처리하는지는 미검증. 실제 패치는 findings 기록 후 작성.
CodePushDownloadBundleFingerprint.method.addInstructions(
    0,
    """
        const-string t0, "DOWNLOAD_ERROR"
        const-string t1, "Disabled by patch"
        invoke-interface { p3, t0, t1 }, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
        return-void
    """,
)
```

`Promise.reject(String, String)`는 3.124.0 dex에 abstract로 있고, `downloadBundle` 자체도 이 메서드를 호출합니다(확인함).

### 6.4 라벨

- 블록 안의 분기는 인라인 `:label` + `nop`을 씁니다(공식 CONTRIBUTING).
- 기존 명령어로 점프하려면 `ExternalLabel`을 씁니다. 생성자: `ExternalLabel(name, instruction)`, `ExternalLabel(name, targetIndex)`, `ExternalLabel(name, Match.InstructionMatch)`. 인덱스는 **삽입 전** 기준입니다.

```kotlin
val method = FooFingerprint.method
val target = FooFingerprint.instructionMatches.last()
method.addInstructions(
    0,
    """
        invoke-static {}, $EXTENSION_CLASS->shouldSkip()Z
        move-result t0
        if-nez t0, :skip
    """,
    ExternalLabel("skip", target),
)
```

---

## 7. util 헬퍼

모두 `app.morphe.patcher.util` 패키지입니다.

### 7.1 반환값 고정

| 함수 | 조건 |
|---|---|
| `returnEarly()` | 반환 타입 `V` |
| `returnEarly(Boolean \| Byte \| Short \| Char \| Int \| Long \| Float \| Double)` | 반환 타입 첫 글자가 각각 `Z B S C I J F D` |
| `returnEarly(String)` | `Ljava/lang/String;` 또는 `Ljava/lang/CharSequence;` |
| `returnEarly(null)` (`Void?`) | `L…` 또는 `[…` → `null` 반환 |
| `returnBoxedBooleanEarly(Boolean)` | `Ljava/lang/Boolean;` 또는 `Ljava/lang/Object;` |
| `returnLate(같은 타입들)` (void용 `returnLate()`는 없음) | 모든 `return`/`return-wide`/`return-object` **직전에** 값을 덮어씀. return이 없으면 `No matching instructions found in:` |

- 타입이 안 맞으면 `Mismatch between override type and Method return type`.
- `returnEarly`는 index 0에 `const … v0` + `return`을 넣고 바로 반환하므로 v0 함정과 무관합니다.
- 메서드를 통째로 무력화할 때 확장이 필요 없습니다.

```kotlin
import app.morphe.patcher.util.returnEarly

execute {
    SomeTelemetrySenderFingerprint.method.returnEarly()      // void
    IsFeatureEnabledFingerprint.method.returnEarly(false)    // boolean
}
```

### 7.2 메서드·클래스 추가

```kotlin
fun MutableClass.addMethod(
    name: String,
    accessFlags: List<AccessFlags> = listOf(AccessFlags.PUBLIC),
    returnType: String = "V",
    parameters: List<String> = emptyList(),
    smali: String,
): MutableMethod
```

- v 레지스터와 p 레지스터는 분리됩니다. 인스턴스 메서드의 `p0`는 `this`입니다.
- 같은 메서드가 이미 있으면 예외입니다. 이름은 `patch_…`로 짓습니다.

```kotlin
fun MutableClass.addPatchInterface(
    interfaceName: String,          // "Lapp/laftel/extension/foo/FooAccess;" 또는 "app.laftel.extension.foo.FooAccess"
    methodName: String,
    smali: String,                  // 또는 reference: MethodReference / field: FieldReference
    parameters: List<String>? = null,  // 같은 이름 메서드가 여럿일 때만
): MutableMethod
```

- 확장이 인터페이스를 선언하고, 패치가 앱 클래스에 그 인터페이스와 구현을 붙입니다. 확장은 앱 객체를 인터페이스로 캐스트해 씁니다. **리플렉션 대신 이것을 씁니다.**
- `reference`/`field` 형은 앱의 기존 메서드·필드로 위임합니다. 객체 타입은 캐스트되고 primitive는 정확히 같아야 합니다.
- 인터페이스의 모든 메서드를 구현하지 않으면 검증 모드에서 `Patch interfaces are not fully implemented`, 런타임에서는 `AbstractMethodError`입니다.
- 공개 `addClass` API는 없습니다. 새 클래스는 확장에서 옵니다(ClassMerger가 없는 메서드·필드를 추가하고 계층을 public으로 만듭니다).

### 7.3 매치·탐색

| 함수 | 설명 |
|---|---|
| `InstructionFilter.matchAllMethodIndicesForEach(requireMatches = true) { index -> }` | 필터 하나에 맞는 모든 메서드·인덱스. 블록 receiver는 `MutableMethod` |
| `Fingerprint.matchAllMethodIndicesForEach(...)` | 필터가 정확히 1개인 핑거프린트. 인덱스를 역순으로 순회 |
| `Fingerprint.matchSingle()` | `matchAll(1..1).first()`. 느립니다. 유일성 확인은 `--validate`로 합니다 |
| `Method.findInstructionIndicesReversed(filter)` / `…OrThrow` | 뒤에서부터 인덱스 목록. OrThrow는 `No matching instructions found in:` |
| `MutableClass.findMutableMethodOf(MethodReference)` | 클래스 안의 같은 시그니처 메서드 |
| `MethodReference.getMutableMethod()` | 호출 대상 메서드를 mutable로 |
| `Instruction.getReference<T>()` | `MethodReference`, `FieldReference`, `StringReference`, `TypeReference` 등. 아니면 null |
| `MutableMethod.addInstructionsAtControlFlowLabel(index, smali, vararg ExternalLabel)` | 기존 라벨이 붙은 위치 앞에 삽입(분기 대상도 새 코드로 들어옴) |

### 7.4 레지스터

| 함수 | 설명 |
|---|---|
| `Method.findFreeRegister(index, vararg exclude)` | index에서 덮어써도 되는 레지스터 1개(4-bit 우선). 없으면 `IllegalArgumentException` |
| `Method.getFreeRegisterProvider(index, count, vararg exclude)` | `getFreeRegister()`, `getFreeRegister4Bit()`, `availableCount`, `hasFreeRegisters`, `getAllocatedFreeRegisters()`, `getUsedAndUnAvailableRegisters()` |
| `Instruction.registersUsed`, `Instruction.writeRegister` | 명령어가 쓰는 레지스터 |
| `Method.p0Register` | p0의 실제 v 번호 |
| `numberOfParameterRegisters` / `numberOfParameterRegistersLogical` | wide를 2개로 셈 / 1개로 셈 |
| `Method.cloneParameters()`, `MutableMethod.addFreeRegisters(n)` | 메서드를 복제본으로 **교체**합니다. 저장해 둔 인덱스·레지스터 번호를 다시 계산합니다 |
| `MutableField.removeFlags(vararg AccessFlags)` | 필드 플래그 제거(예: `FINAL`) |

대부분은 t-레지스터로 충분합니다. 위 함수는 `List<BuilderInstruction>`을 직접 만들 때 씁니다.

---

## 8. 리소스와 에셋

### 8.1 RAW와 FULL

리소스는 패치가 요청할 때 디코드합니다(2.x `ON_REQUEST_RESOURCE_DECODING`). 무엇을 건드리느냐에 따라 비용이 크게 다릅니다.

| 접근 | 모드 | 로그 | 비용 |
|---|---|---|---|
| `resourceFile("assets/…")`, `lib/**` 등 비디코드 엔트리 | RAW_ONLY | `Extracting raw resources on request` | 해당 엔트리만 추출. manifest·`resources.arsc`는 원본 그대로 복사 |
| `AndroidManifest.xml` | FULL | `Decoding the manifest` | 매니페스트 디코드·재컴파일 |
| `res/**`, `resourceXml`, `document`, `resourceId`, `resourceLiteral` | FULL | `Decoding all resources` … `Compiling modified resources` | 전체 리소스 디코드·재빌드. 느리고 위험 |

- 무압축 여부는 입력 APK의 uncompressed 목록을 따릅니다. `assets/index.android.bundle`은 STORED로 유지됩니다.
- 출력 APK는 `scripts/analysis/check_apk.py`로 확인합니다: 번들 STORED·4바이트 정렬, `.so` STORED·페이지 정렬, dex 존재, v2+ 서명.

### 8.2 함수

| 함수 | 설명 |
|---|---|
| `resourceFile(path, copy = true): File` | `copy = true`: 아직 없으면 APK에서 꺼내 디코드·추출한 파일. 제자리 수정용. `copy = false`: 기존 내용을 꺼내지 않고 **교체·추가**용 빈 경로 |
| `resourceXml(path, copy = true, packageName = null): ResourceXml` | 바이너리 XML과 arsc를 직접 편집. `document`보다 빠름. `.use { }`로 닫음. 없으면 `Could not find the XML file $path` |
| `resourceXmlOrNull(path)` | 없으면 null (기능 분기에 쓰지 않습니다) |
| `readXml(InputStream): ResourceXml` | 번들에 넣은 XML 텍스트를 읽기(쓰지 않음) |
| `document(path)` | 텍스트로 디코드한 DOM. 느림 |
| `listDecodableFiles(pattern = "**")`, `decode(vararg patterns)`, `listApkEntries(prefix = "")` | 목록·선택 디코드 |
| `deleteResource(name)` | 삭제 표시. manifest와 `resources.arsc`는 삭제 불가 |
| `resourceId(ResourceType, name): Long`, `hasResourceId(...)` | `app.morphe.patcher.resource`. FULL 유발 |

`rn-hermes` 보고서의 "`resourceFile(path, decode: Boolean)`에 false를 넘겨 raw 파일을 교체" 설명은 틀렸습니다. 파라미터 이름은 `copy`이고, 기존 파일을 수정하려면 기본값 `true`를 씁니다(`hermesPatch`도 `resourceFile(path, true)`).

### 8.3 규칙

- **매니페스트 변경은 피합니다.** root(mount) 설치는 원본 매니페스트를 유지하므로 반영되지 않고, FULL 모드 비용도 듭니다(공식 CONTRIBUTING).
- `res/` 변경이 꼭 필요하면 `resourceXml`을 씁니다. `document`는 마지막 수단입니다.
- 확장의 리소스는 병합되지 않습니다. 새 리소스가 필요하면 리소스 패치로 넣고, 확장에서는 `getIdentifier`로 찾습니다(§9.5).

### 8.4 Hermes 번들 (`assets/index.android.bundle`)

- HBC v98, STORED, RAW 모드로 접근합니다.
- **파일 길이를 바꾸지 않습니다.** 교체는 같은 길이여야 합니다. `morphe-patches-library`의 `Replacement`는 짧은 교체를 0x00으로 채우는데, v98에서 0x00은 `Unreachable` opcode입니다. 긴 교체는 예외입니다.
- 첫 번째 일치만 교체됩니다. 패턴은 번들 전체에서 유일해야 합니다.
- release 런타임은 SHA-1 footer를 검사하지 않지만(`HERMES_SLOW_DEBUG`에서만), footer는 다시 계산합니다.
- 직접 구현하지 않고 `morphe-patches-library` 2.4.1의 `hermesPatch`를 씁니다. **현재 이 프로젝트는 이 의존성을 넣지 않았습니다.** 필요해질 때 추가합니다(`.claude/skills/hermes-bundle-patch/SKILL.md`).
- 앱 자체 CodePush(`com.laftelteam.codepush`, JS 이름 `LaftelCodePush`)가 OTA 번들로 덮어쓸 수 있습니다. 번들 패치 전에 내장 번들 고정이 필요합니다. 자세한 내용은 [docs/react-native-hermes.md](react-native-hermes.md).

---

## 9. 확장 (extensions/extension)

### 9.1 `.mpe` 파이프라인

```
extensions/extension (AGP com.android.application, compileSdk 37, plugin 기본 minSdk 23, Java 17)
  → minifyReleaseWithR8 (proguard-android-optimize.txt + extensions/proguard-rules.pro)
  → syncExtension: 결과 **/*.dex 를 extension { name } 이름으로 복사 → extensions/extension.mpe
  → PatchesPlugin이 .mpe를 .mpp 안에 classpath 리소스로 포함
  → 패치 시: extendWith("extensions/extension.mpe")가 classloader에서 읽음
  → 그 패치의 execute 직전에 ClassMerger가 앱 dex에 병합
```

- `extensions/extension/build.gradle.kts`: `extension { name = "extensions/extension.mpe" }`, `android { namespace = "app.laftel.extension" }`.
- 확장은 **dex 하나**로 유지합니다. multidex가 되면 하나만 남을 수 있습니다(미검증). Kotlin stdlib을 끌어오지 않도록 Java로 씁니다.
- 앱 클래스는 확장에 번들하지 않습니다. 필요하면 `compileOnly` stub 모듈을 쓰거나 `Object`로 받습니다.

### 9.2 R8 keep 규칙

`extensions/proguard-rules.pro`:

```
-dontobfuscate
-dontoptimize
-keepattributes *
-keep class !kotlin.**,!kotlinx.**,** { *; }
```

- smali에서만 호출되는 메서드는 R8 입장에서 사용처가 없으므로, keep이 없으면 제거됩니다 → 런타임 `NoSuchMethodError`.
- `-dontobfuscate`: smali에 적는 이름이 그대로 유지돼야 합니다.
- `-dontoptimize`: `returnEarly`로 덮을 stub 본문과 호출이 인라인되지 않게 합니다.
- **규칙을 좁히지 않습니다.**

### 9.3 호출 규약

```java
package app.laftel.extension.example;

import app.laftel.extension.shared.Utils;

@SuppressWarnings("unused")
public final class ExamplePatch {
    /** Injection point. @return true to skip the original method. */
    public static boolean shouldSkip(Object target) {
        try {
            Utils.logDebug("shouldSkip: " + target);
            return true;
        } catch (Exception ex) {
            Utils.logException("shouldSkip failure", ex);
            return false;   // 실패하면 원래 동작 유지
        }
    }
}
```

| 규칙 | 이유 |
|---|---|
| 진입점은 `public static`, `/** Injection point. */` | `invoke-static`으로 부르기 쉽고 R8·리뷰에서 식별 가능 |
| 모든 진입점을 try/catch로 감싸고 `Utils.logException` | 확장 예외는 앱 크래시. 삼키지 말고 기록 |
| 파라미터·반환은 primitive, `String`, `Object`, Android SDK 타입 | 난독화 앱 타입을 시그니처에 넣지 않음 |
| smali의 디스크립터와 Java 시그니처를 정확히 맞춤 | 틀리면 `NoSuchMethodError` |
| 앱 객체 접근은 `addPatchInterface` | 리플렉션 금지(공식 CONTRIBUTING) |

### 9.4 `Utils.setContext` 훅

[`SharedExtensionPatch.kt`](../patches/src/main/kotlin/app/laftel/patches/shared/misc/extension/SharedExtensionPatch.kt) 요약:

```kotlin
val sharedExtensionPatch = patch {
    extendWith("extensions/extension.mpe")
    execute { classDefBy(EXTENSION_UTILS_CLASS) }   // 병합 실패를 일찍 드러냄
    finalize {
        MainApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_UTILS_CLASS->setContext(Landroid/content/Context;)V",
        )
    }
}
```

- 훅 위치: `Llaftel/net/laftel/MainApplication;->onCreate()V` index 0. 앱에서 가장 이른 안정 진입점입니다.
- finalize는 실행 역순이므로 이 삽입이 마지막에 일어나고, `setContext`가 onCreate의 맨 앞에 옵니다(§1.3).
- `Utils.getContext()`는 그 전(ContentProvider 초기화, `attachBaseContext`)에는 null이고 오류 로그를 남깁니다. 그 시점에 실행되는 코드에서는 Context를 파라미터로 받습니다.
- 그 밖의 `Utils`: `isMainThread()`, `runOnMainThread(Runnable)`, `logDebug`, `logInfo`, `logException(String, Throwable)`. 로그 태그는 `LaftelPatches`.

### 9.5 리소스와 API 수준

- **`R.*`를 쓰지 않습니다.** 확장의 리소스와 AndroidManifest는 앱에 병합되지 않습니다.
- 앱 리소스는 이름으로 찾습니다. 0이면 없는 것입니다.

```java
Context ctx = Utils.getContext();
int id = ctx.getResources().getIdentifier("some_name", "string", ctx.getPackageName());
if (id != 0) { /* use */ }
```

- **API 24(앱 minSdk) 기준**으로 씁니다. 확장 모듈의 minSdk는 플러그인 기본값 23입니다. `build.ps1`(`:patches:buildAndroid` → `syncExtension` → `minifyReleaseWithR8`)이 lint를 돌리는지는 미검증이므로, 빌드 통과를 API 호환의 근거로 삼지 않습니다. Morphe의 `MIN_SUPPORTED_SDK`는 26이지만 규칙은 보수적으로 24를 유지합니다.
- 더 높은 API는 `Build.VERSION.SDK_INT >= …`로 감쌉니다. `java.time`(API 26)처럼 24에 없는 JDK API는 피합니다. core library desugaring은 켜져 있지 않습니다(미검증).

---

## 10. 패치 코드는 Android에서도 실행된다

`.mpp`는 Morphe Desktop뿐 아니라 **Morphe Manager(Android)** 안에서도 로드·실행됩니다.

| 단계 | 내용 |
|---|---|
| 컴파일 | 패치 Kotlin은 jvmTarget 11 |
| `buildAndroid` | D8(RELEASE, minApi 26)로 dex를 만들어 `.mpp`에 넣음 |
| `checkAndroidApi` | animalsniffer가 **gummy-bears-api-26** 시그니처로 검사. D8 desugar 후 클래스(`desugarPatchesClasses`)를 검사하므로 D8이 backport하는 API(`List.of`, `Optional.isEmpty` 등)는 통과 |
| 의존 관계 | `buildAndroid`가 `checkAndroidApi`에 의존 → 위반 시 빌드 실패 |

피할 것:

| 피할 API | 대체 |
|---|---|
| `InputStream.readAllBytes()` (Android API 33) | Kotlin `inputStream.readBytes()` |
| `java.util.HexFormat` (API 34) | `joinToString("") { "%02x".format(it) }` |
| 데스크톱 전용 경로·외부 실행 파일 의존 | 패처 API(`resourceFile` 등)만 사용 |

- 메모리가 작으므로 읽기는 `originalMethod`/`originalClassDef`로 하고, `classDefForEach` 같은 전체 순회와 대량 mutable 변환을 피합니다.
- `gson`은 `compileOnly`라 `.mpp`에 들어가지 않습니다. 런타임에 제공되는지는 미검증이므로 패치 코드에서 쓰기 전에 확인합니다.

---

## 11. 디버깅과 오류 표

### 11.1 기본 루프

```powershell
pwsh scripts/build.ps1                                            # .\gradlew.bat :patches:buildAndroid
pwsh scripts/patch.ps1 -Include "Example feature" -Exclusive -Validate   # 이 패치만, 검증 모드
python -I scripts/analysis/check_apk.py work\out\laftel-3.124.0-patched.apk
pwsh scripts/install.ps1                                          # 설치 전 사용자 확인
pwsh scripts/logcat.ps1 -Clear                                    # LaftelPatches, AndroidRuntime, ReactNativeJS 등 (-All: 전체)
```

`--validate`(`patch.ps1 -Validate`)가 하는 일:
- 모든 `match()`가 정확히 1개인지 확인합니다.
- 10ms 넘는 핑거프린트, 100ms 넘는 패치를 기록합니다.
- `AppTarget.minSdk`를 APK와 대조합니다(`checkAppTargetMinSdk`).
- `addPatchInterface`로 붙인 인터페이스가 다 구현됐는지 확인합니다(`checkPatchInterfaces`).
- 공식 권장: 최신 일반 target과 최신 실험 target을 각각 검증합니다.

그 밖:
- `patch.ps1 -KeepTemp`: `work/tmp/`의 임시 파일을 남깁니다.
- 결과 확인: 패치된 APK를 jadx로 열거나 `python -I scripts/analysis/dexsearch.py work\out\laftel-3.124.0-patched.apk methods '<regex>'`로 주입 결과를 봅니다.
- 패치 코드에서의 로깅: 패처 `Logger`는 `java.util.logging` 레코드를 받는 handler를 가집니다. `java.util.logging.Logger.getLogger(...)`로 남긴 로그가 CLI 출력에 보이는지는 미검증입니다.
- 디버거 연결은 `android:debuggable` 매니페스트 변경이 필요하므로 기본 루프에서 쓰지 않습니다(§8.3).

### 11.2 패치 시점 오류

| 메시지 | 원인 | 조치 |
|---|---|---|
| `Failed to match the fingerprint: XFingerprint` | 앵커가 바뀜, 디스크립터 오타, 난독화 이름 사용 | `dexsearch.py`·jadx로 재확인. 버전 차이면 버전 게이트 + `…LegacyFingerprint` |
| `Fingerprint validation failed. Expected a single match but found N matches` | 앵커가 약함 | `definingClass`, `string()`, `classFingerprint`, 파라미터 추가 |
| `This is only available while an APK is being patched…` | 선언 시점에 `match`/`classDefBy` 등 호출 | 람다 형태로 지연 평가 |
| `At least one field must be set`, `type cannot be empty`, `Unknown type declaration` | 핑거프린트 선언 오류 | §4.1, §4.2 |
| `Fingerprint declared no instruction filters` | 필터 없는 핑거프린트에서 `instructionMatches` | 필터 추가 |
| `Extension "extensions/extension.mpe" not found` | `.mpe`가 번들에 없음, 이름 불일치 | `build.ps1` 재실행, `extension { name }` 확인 |
| `Encountered N parser syntax errors and M lexer syntax errors!` | smali 문법, `$` 보간, 단수 함수에서 t-레지스터 | §6.2 |
| `Could not compile the instructions:` | 레지스터가 명령 포맷 범위 밖 | t-레지스터, 복수형 함수, `/range` |
| `Mismatch between override type and Method return type` | `returnEarly` 타입 불일치 | §7.1 |
| `No matching instructions found in: …` | `returnLate`/`findInstructionIndicesReversedOrThrow` 대상 없음 | 메서드 확인 |
| `Could not find the XML file <path>` | 경로 오타, 없는 리소스 | `listDecodableFiles`로 확인 |
| `Pattern not found in target file: …` | Hermes 패턴 불일치(버전 차이) | 패턴 재도출 |
| `The patch "X" depends on "Y", which raised an exception` | 의존 패치 실패 | Y부터 수정 |
| `The patch 'X' failed previously` | 앞선 실패의 반복 | 최초 오류를 봄 |
| `Patch interfaces are not fully implemented` (검증 모드) | 인터페이스 메서드 누락 | 모든 메서드에 `addPatchInterface` |
| `No option with key <key>` | 옵션 파일의 key 불일치 | §3 |
| `ValueRequiredException`, `ValueValidationException` | 필수 옵션 누락, validator 실패 | 옵션 값 확인 |
| minSdk WARNING (검증 모드) | `AppTarget.minSdk` > 26 | `minSdk` 생략 |
| `Patch took … to execute` / `Fingerprint took … to resolve` | 느림(경고) | §4.5 |

### 11.3 런타임 오류 (logcat)

| 예외 | 흔한 원인 |
|---|---|
| `java.lang.VerifyError` | 레지스터 타입 불일치(v0==p0 함정, 객체/정수 혼용), 잘못된 `move-result` 종류, 반환 경로 누락 |
| `NoSuchMethodError`, `NoSuchFieldError` | 디스크립터 오타, R8이 제거한 확장 메서드(keep 규칙 축소), 잘못된 클래스 |
| `ClassNotFoundException`, `NoClassDefFoundError` | `dependsOn(sharedExtensionPatch)` 누락으로 확장 미병합, 패키지 경로 오타 |
| `IncompatibleClassChangeError` | invoke 종류 오류(static/virtual/interface) |
| `AbstractMethodError` | `addPatchInterface` 구현 누락 |
| `Utils.getContext()`의 `Context is not set` 로그 | `MainApplication.onCreate` 이전 호출, `sharedExtensionPatch` 누락 |
| `Resources$NotFoundException` | `getIdentifier`가 0을 반환했는데 사용 |
| Google/Kakao/Facebook 로그인, Play Billing 실패 | 패치 버그가 아니라 재서명 영향(AGENTS.md §6). 기기에서 확인 전까지는 고장으로 간주 |
| JS 오류 (`ReactNativeJS` 태그) | 번들 패치, 네이티브 모듈 반환값 변경 |

---

## 12. 출처

**morphe-patcher v2.9.0** (https://github.com/MorpheApp/morphe-patcher, `src/main/kotlin/app/morphe/patcher/` 아래)
- `patch/Patch.kt` (`patch`, `PatchDefinition`, `PatchBuilder`, `extendWith`)
- `patch/PatchFunctions.kt` (전역 함수, `resourceFile`, `resourceXml`, `replaceStrings`, `removeClasses`)
- `Patcher.kt` (실행 순서, finalize 역순, `checkPatchInterfaces`, `checkAppTargetMinSdk`, `SLOW_PATCH_NANOS`)
- `PatcherBehavior.kt` (`ON_REQUEST_RESOURCE_DECODING`, `EXACT_FINGERPRINT_STRINGS`, `RETRY_ALL_INSTRUCTION_FILTERS`)
- `patch/Compatibility.kt`, `patch/AppTargetMinSdkCheck.kt`, `patch/Option.kt`, `patch/Versions.kt`, `PackageMetadata.kt`
- `Fingerprint.kt`, `InstructionFilter.kt`, `StringComparisonType.kt`
- `extensions/InstructionExtensions.kt`, `util/BytecodeUtils.kt`, `util/FreeRegisterProvider.kt`, `util/AddMethod.kt`, `util/PatchInterfaces.kt`, `util/smali/ExternalLabel.kt`, `util/smali/InlineSmaliCompiler.kt`, `util/ClassMerger.kt`
- `resource/ResourceIds.kt`, `patch/ResourcePatchContext.kt`, `resource/ResourceMode.kt`, `logging/Logger.kt`
- 문서: `docs/2_2_patch_anatomy.md`, `docs/2_2_1_fingerprinting.md`, `docs/3_structure_and_conventions.md`, `docs/4_apis.md`, `docs/5_patcher_changes.md`

**Gradle plugin v2.3.1** (https://github.com/MorpheApp/morphe-patches-gradle-plugin)
- `src/main/kotlin/app/morphe/patches/gradle/ExtensionPlugin.kt` (compileSdk 37, minSdk 23, R8, `syncExtension`)
- `src/main/kotlin/app/morphe/patches/gradle/PatchesPlugin.kt` (`buildAndroid`, D8 minApi 26)

**공식 규칙·라이브러리**
- https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md (`matchOrNull` 금지, 매니페스트 회피, t-레지스터, 라벨+nop, `addPatchInterface`, `MatchAfterWithin` 여유)
- https://github.com/MorpheApp/morphe-patches-library (`patch-library/src/main/kotlin/app/morphe/patches/all/misc/hermes/HermesPatch.kt`, `hex/HexPatchBuilder.kt`)
- https://github.com/MorpheApp/morphe-desktop (v2.7.0 `PatchCommand.kt`: `--validate`, `-f/--force`, `--options-file`)
- Hermes `lib/BCGen/HBC/BCProvider.cpp` (tag `hermes-v250829098.0.16`): https://github.com/facebook/hermes

**이 프로젝트 파일**
- `AGENTS.md` §5, §6, §8
- `gradle/libs.versions.toml`, `patches/build.gradle.kts`, `settings.gradle.kts`
- `patches/src/main/kotlin/app/laftel/patches/shared/Constants.kt`
- `patches/src/main/kotlin/app/laftel/patches/shared/misc/extension/SharedExtensionPatch.kt`
- `extensions/extension/build.gradle.kts`, `extensions/proguard-rules.pro`
- `extensions/extension/src/main/java/app/laftel/extension/shared/Utils.java`
- `.claude/skills/morphe-new-patch/SKILL.md`, `.claude/skills/hermes-bundle-patch/SKILL.md`

**조사 보고서** (세션 scratchpad, 커밋 대상 아님): `reports/critic.md` (C1~C8, 다른 보고서보다 우선), `reports/patcher-api.md`, `reports/reference-repos.md`, `reports/build-tooling.md`, `reports/laftel-recon.md`, `reports/rn-hermes.md`.

**3.124.0 dex 확인** (읽기 전용 스캔): `CodePushModule` 메서드 목록, `downloadBundle`/`applyBundle`의 `DOWNLOAD_ERROR`/`APPLY_ERROR` 참조, `Promise.reject(String, String)` 존재와 `CodePushModule`의 호출.
