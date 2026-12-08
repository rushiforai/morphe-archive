# Adding a new app

This repo is a [Morphe](https://morphe.software) patches project for music apps.
It currently ships Amazon Music patches; this guide explains how to add patches
for a new app (Apple Music, Spotify, SoundCloud, ...).

Each app is made up of two optional pieces:

- **Patches** (Kotlin) — the actual modifications, in `patches/src/main/kotlin/`.
- **An extension** (Java) — extra code injected into the app, in `extensions/<app>/`.
  Not every patch needs one; only patches that must run code *inside* the app do
  (e.g. skip-ads logic that calls back into the app).

> **Before you start:** local builds need read access to the Morphe packages.
> Run `gh auth refresh -s read:packages` (or put `gpr.user`/`gpr.key` in
> `~/.gradle/gradle.properties`). See the
> [Morphe setup docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md).
> CI does not need this.

## Repo layout

```
patches/src/main/kotlin/app/morphe/
├── patches/
│   ├── amznmusic/            # example app: Amazon Music
│   │   ├── ads/SkipAdsPatch.kt
│   │   ├── misc/extension/SharedExtensionPatch.kt
│   │   ├── misc/skips/UnlimitedSkipsPatch.kt
│   │   └── ...
│   └── shared/               # shared helpers (compatibility, extension infra)
│       ├── compat/AppCompatibilities.kt
│       └── misc/extension/SharedExtensionPatch.kt
└── util/                     # app.morphe.util helpers (BytecodeUtils, etc.)

extensions/
├── amznmusic/                # example app extension
│   ├── build.gradle.kts
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   └── java/app/morphe/extension/amznmusic/...
│   └── stub/                 # compile-time stubs of the app's classes
└── shared/                   # base extension used by all app extensions
```

Patches and extensions are **auto-discovered** — there is nothing to register in
`settings.gradle.kts` or `patches/build.gradle.kts`. The build tooling picks up:

- every top-level `val xxxPatch` of type `Patch` (e.g. `bytecodePatch`, `resourcePatch`)
  compiled into the patches jar, and
- every folder under `extensions/` that has an `extension { name = "..." }` block
  in its `build.gradle.kts`.

## Step 1 — Declare the app

Add a `Compatibility` entry for the app in
`patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt`.
This is what Morphe Manager shows to users.

```kotlin
val APPLE_MUSIC = Compatibility(
    name = "Apple Music",
    packageName = "com.apple.android.music",
    appIconColor = 0xFA233B,
    // Optional: restrict to specific versions.
    targets = listOf(AppTarget("5.3.0")),
)
```

`name` and `packageName` are required; `appIconColor` and `targets` are optional
(omit `targets` to support any version).

## Step 2 — Write the patches

Create a package for the app and at least one patch file, e.g.
`patches/src/main/kotlin/app/morphe/patches/applemusic/...`.

There are two patch types:

### `bytecodePatch` — modifies app bytecode

```kotlin
package app.morphe.patches.applemusic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities

// Fingerprints identify a method/class inside the app so the patch can target it.
internal object FooMethodFingerprint : Fingerprint(
    definingClass = "Lcom/apple/music/Foo;",
    name = "bar",
    returnType = "V",
)

@Suppress("unused")
val somePatch = bytecodePatch(
    name = "Some patch",
    description = "What it does.",
) {
    compatibleWith(AppCompatibilities.APPLE_MUSIC)

    execute {
        FooMethodFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )
    }
}
```

See `patches/src/main/kotlin/app/morphe/patches/amznmusic/misc/skips/UnlimitedSkipsPatch.kt`
for a minimal example and the template's
[Fingerprints.kt](https://github.com/MorpheApp/morphe-patches-template/blob/main/patches/src/main/kotlin/app/template/patches/example/Fingerprints.kt)
for fingerprint filters (literals, strings, method calls, opcodes).

> **Fingerprinting tips**
> - App classes are often obfuscated. Match on stable strings/literals/method
>   calls rather than exact class names when possible.
> - For obfuscated types in `parameters`/`returnType`, declare only the object
>   type: `"L"` instead of a concrete class.
> - If a fingerprint fails to match, make it an `object` (as in the example above)
>   so the failure stack trace includes its name.

### `resourcePatch` — modifies app resources (e.g. AndroidManifest.xml)

```kotlin
@Suppress("unused")
val manifestPatch = resourcePatch(
    name = "Some resource patch",
    description = "Tweaks the manifest.",
) {
    compatibleWith(AppCompatibilities.APPLE_MUSIC)

    execute {
        document("AndroidManifest.xml").use { document ->
            // edit XML nodes here
        }
    }
}
```

See `patches/src/main/kotlin/app/morphe/patches/amznmusic/misc/permissions/RenameSharedPermissionsPatch.kt`
for a complete example.

## Step 3 — (Optional) Add an extension

An extension is injected into the app so the patches can call custom logic at
runtime. The Amazon Music "Skip ads" patch is the reference example.

### 3a. Create `extensions/<app>/`

```
extensions/<app>/
├── build.gradle.kts
├── src/main/
│   ├── AndroidManifest.xml            # must be in src/main/ (AGP requirement)
│   └── java/app/morphe/extension/<app>/patches/...
└── stub/                              # only if you reference the app's classes
```

`extensions/<app>/build.gradle.kts`:

```kotlin
dependencies {
    compileOnly(project(":extensions:shared:library"))
    compileOnly(project(":extensions:<app>:stub")) // only if a stub is needed
}

extension {
    name = "extensions/<app>.mpe"
}

android {
    // Unique per extension to avoid install-time package collisions.
    namespace = "app.morphe.extension.<app>"
}
```

`extensions/<app>/src/main/AndroidManifest.xml`:

```xml
<manifest/>
```

The extension code is plain Java. Reference the app's classes only through stubs
(see below).

### 3b. Create a stub (if the extension references app classes)

A stub is a tiny Android library that declares the app classes/methods the
extension calls, so it compiles without the real APK. They must match the real
signatures at patch time — verify against the actual app.

```
extensions/<app>/stub/
├── build.gradle.kts
└── src/main/
    ├── AndroidManifest.xml
    └── java/com/.../YourClass.java   # mirror of the app class
```

`extensions/<app>/stub/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.morphe.extension"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
    }
}
```

Example: `extensions/amznmusic/stub/` mirrors classes like
`com.amazon.digitalmusicxp.inputs.GetNextEntityInput` with stub methods that
return `null`/throw.

### 3c. Wire the extension into your patches

Two things must happen for the extension to be injected:

1. The patch must **depend on** a patch that extends with your `.mpe` file
   (`extendWith("extensions/<app>.mpe")`).
2. If your extension needs the application `Context` (common for hooks into an
   activity's `onCreate`), register an `ExtensionHook`.

For an app that already has an extension (like `amznmusic`), create a
`SharedExtensionPatch.kt` in your app's `misc/extension/` package:

```kotlin
package app.morphe.patches.applemusic.misc.extension

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.misc.extension.ExtensionHook
import app.morphe.patches.shared.misc.extension.sharedExtensionPatch

internal object MainActivityOnCreateFingerprint : Fingerprint(
    custom = { method, classDef ->
        method.name == "onCreate" && classDef.endsWith("/MainActivity;")
    },
)

private val applicationInitHook = ExtensionHook(
    fingerprint = MainActivityOnCreateFingerprint,
)

val sharedExtensionPatch = sharedExtensionPatch(
    extensionName = "applemusic",
    isYouTubeOrYouTubeMusic = false,
    applicationInitHook,
)
```

Then your patch uses it:

```kotlin
dependsOn(sharedExtensionPatch)
```

Inside the extension, `Utils.setContext(...)` gives you the app context (from
the shared extension), and you can add static entry points that the patches call:

```java
package app.morphe.extension.applemusic.patches;

public final class SomePatch {
    public static void doSomething() { /* ... */ }
}
```

and reference it from a `bytecodePatch` with `replaceInstruction(...)` /
`addInstructions(...)` using the descriptor
`Lapp/morphe/extension/applemusic/patches/SomePatch;->doSomething()V`.

> **Access flags gotcha:** if a patch needs to widen a field's access so the
> extension can write it, use `removeFlags`/`addFlags` from `app.morphe.util`
> (in `patches/src/main/kotlin/app/morphe/util/BytecodeUtils.kt`). They were fixed
> to combine flags with bitwise OR — do not hand-roll `accessFlags` math.

## Step 4 — Build and test locally

```bash
./gradlew :patches:buildAndroid
```

This produces the patch bundle at `patches/build/libs/patches-<version>.mpp`.
Apply it with the Morphe CLI or Manager against a fresh copy of the app APK and
test the patches on a device/emulator.

Quick checks before pushing:

- `./gradlew :patches:compileKotlin` compiles the patches.
- The extension compiles when `buildAndroid` builds the `.mpe` files.

## Step 5 — Release

Releases are handled entirely by CI (`.github/workflows/release.yml`):

- Development happens on **`dev`**; pushes produce **pre-releases**.
- Merging `dev` into **`main`** produces a **stable** release and publishes the
  `.mpp` bundle + updates `patches-list.json` / `patches-bundle.json` /
  `CHANGELOG.md`.

Use semantic commit messages:

- `feat: ...` → minor release (new patch/app)
- `fix: ...` → patch release
- `chore: ...` → no release

Do not edit generated files by hand: `patches-list.json`, `patches-bundle.json`,
`CHANGELOG.md`.

## Checklist

- [ ] `AppCompatibilities` entry added for the app
- [ ] Patch files created under `patches/src/main/kotlin/app/morphe/patches/<app>/`
- [ ] Patches `compatibleWith(AppCompatibilities.<APP>)`
- [ ] Extension module created under `extensions/<app>/` (if needed)
  - [ ] `AndroidManifest.xml` under `src/main/`
  - [ ] `extension { name = "extensions/<app>.mpe" }` set
  - [ ] unique `namespace`
  - [ ] stub module added if the extension references app classes
- [ ] Patches `dependsOn` an extension patch where required
- [ ] `./gradlew :patches:buildAndroid` succeeds
- [ ] Patched app tested and installs without dex verification errors
