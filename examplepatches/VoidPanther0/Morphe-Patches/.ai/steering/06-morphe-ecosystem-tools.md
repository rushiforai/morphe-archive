# Morphe Ecosystem and Resource Tooling

Use the official MorpheApp tools instead of re-implementing them. Read
`docs/4_apis.md` and `docs/5_patcher_changes.md` before using an API.

## morphe-patches-library

Repository: <https://github.com/MorpheApp/morphe-patches-library>

Common utilities and shared code for Morphe patch bundles. It publishes two
Maven Central artifacts with one shared version:

| Artifact | Contains |
|---|---|
| `io.github.morpheapp:morphe-patches-library` | Patch utilities such as `sharedExtensionPatch`, `resourceMappingPatch` and instruction helpers in `app.morphe.util` |
| `io.github.morpheapp:morphe-extensions-library` | Android extension code such as `Logger`, `Utils`, `ResourceUtils` and settings classes in `app.morphe.extension.shared` |

Declare the version in `gradle/libs.versions.toml`:

```toml
[versions]
morphe-patches-library = "<latest>"

[libraries]
morphe-patches-library = { module = "io.github.morpheapp:morphe-patches-library", version.ref = "morphe-patches-library" }
morphe-extensions-library = { module = "io.github.morpheapp:morphe-extensions-library", version.ref = "morphe-patches-library" }
```

Add the patches library in `patches/build.gradle.kts`:

```kt
dependencies {
    implementation(libs.morphe.patches.library)
}
```

Use a shared extension so library extension classes are added to the app once:

```kt
val sharedExtensionPatch = sharedExtensionPatch(
    "extension", // Also adds extensions/extension.mpe.
    activityOnCreateExtensionHook("/MainActivity;"),
)
```

Patches that call extension code depend on it:

```kt
val examplePatch = patch(
    name = "Example patch",
    description = "Example patch that uses shared extension code.",
) {
    compatibleWith(COMPATIBILITY_EXAMPLE)
    dependsOn(sharedExtensionPatch)
    execute { /* ... */ }
}
```

The shared extension bundles the extensions library:

```kt
// extensions/shared/build.gradle.kts
dependencies {
    implementation(libs.morphe.extensions.library)
}
```

Other extensions use it with `compileOnly`:

```kt
// extensions/extension/build.gradle.kts
dependencies {
    compileOnly(libs.morphe.extensions.library)
}
```

For local library development, check out the library next to the patches
project and add a conditional composite build in `settings.gradle.kts`:

```kt
file("../morphe-patches-library").let { libDir ->
    if (libDir.exists()) {
        includeBuild(libDir) {
            dependencySubstitution {
                substitute(module("io.github.morpheapp:morphe-patches-library")).using(project(":patch-library"))
                substitute(module("io.github.morpheapp:morphe-extensions-library")).using(project(":extension-library"))
            }
        }
    }
}
```

Rules:

- Search the library source before writing a helper.
- Keep one shared extension per app.
- Do not copy library code into this repository.
- Read the library version you depend on; APIs change between releases.

## ARSCLib resource and manifest editing

Repository: <https://github.com/MorpheApp/ARSCLib>

Morphe decodes resources on demand and uses ARSCLib to read and write compiled
XML and `resources.arsc`. Details are in `docs/4_apis.md`.

| Need | API |
|---|---|
| Edit compiled XML or values | `resourceXml(path)` |
| Edit the manifest | `resourceXml("AndroidManifest.xml")` |
| Change one value resource | `resourceXml("res/values/strings.xml").use { it.resource("app_name").text = "..." }` |
| Add or replace a file without decoding | `resourceFile(path, false)` |
| Delete a file or directory | `deleteResource(path)` |
| List APK entries | `listApkEntries(prefix)` |
| List decodable paths | `listDecodableFiles(glob)` |
| Decode before walking | `decode(glob)` |
| Slower DOM editing | `document(path)` |

Example values edit:

```kt
execute {
    resourceXml("res/values/strings.xml").use { strings ->
        strings.resource("app_name").text = "Morphe"
    }
}
```

Rules:

- Prefer `resourceXml` over `document`.
- Close every document with `use`.
- `decode` a directory before listing or walking it.
- `deleteResource` cannot delete the manifest or `resources.arsc`.
- Never edit binary `resources.arsc` by hand.
- Keep resource changes minimal and explain non-obvious ones with KDoc.

## find-smali-usages-plugin

Repository: <https://github.com/MorpheApp/find-smali-usages-plugin>

Android Studio plugin that treats DEX class descriptors in Kotlin strings, such
as `"Lexample/Hooks;"`, as class usages. Standalone method descriptor strings
such as `"Lexample/Hooks;->bind(I)V"` count as usages of that exact JVM
overload.

Use it in the IDE:

- **Find Usages** on a class or method to jump to matching descriptors or call
  sites.
- **Go to Declaration or Usages** (`Ctrl+B`) on a complete method descriptor.
- **Rename** (`Shift+F6`) to update recognized Smali references, only for the
  matching overload.
- **Move** / **Change Package** to update class descriptors in method
  parameters and return types.
- **Change Signature** only when registers and result handling stay valid.

Build it with the installed IDE and JDK 25:

```bash
export ANDROID_STUDIO_HOME=/path/to/android-studio
export JAVA_HOME="$ANDROID_STUDIO_HOME/jbr"
./gradlew buildPlugin
```

Install `build/distributions/*.zip` from **Settings > Plugins > Install Plugin
from Disk**. It needs Kotlin K2 mode. It does not update descriptors assembled
only at patch time, and it does not change shrinking rules.

## morphe-desktop verification

Repository: <https://github.com/MorpheApp/morphe-desktop>

Morphe Desktop is the reference CLI/desktop patcher. Use it alongside
`bin/morphe-cli.jar` when you need an independent verification of the MPP.

```bash
# Build the desktop CLI once.
git clone https://github.com/MorpheApp/morphe-desktop
cd morphe-desktop
./gradlew build
cd ..

# Patch with the built MPP.
java -Xms1024m -jar morphe-desktop/build/libs/morphe-desktop*-all.jar patch \
  --patches patches/build/libs/patches*.mpp \
  --out analysis/<app>/builds/<app>-desktop-check.apk \
  "<input.apk>"
```

Add `--install` only when a device is connected. Use `--help` to confirm flags
for the current build. Treat a non-zero exit or a patch failure as a failed gate
and route back to `patch-writer` with the exact error.

## Refreshing docs/ from morphe-documentation

`docs/` is a vendored snapshot of
<https://github.com/MorpheApp/morphe-documentation>. Refresh it when Morphe
changes, never from memory.

```bash
DOCS_REF="${TMPDIR:-/tmp}/morphe-documentation"
git clone --depth 1 https://github.com/MorpheApp/morphe-documentation "$DOCS_REF"
# or, if the checkout already exists:
git -C "$DOCS_REF" pull --ff-only

# Review before copying.
diff -ru docs "$DOCS_REF/docs"
```

Rules:

- Read the upstream diff first. Copy only Markdown documentation.
- Never overwrite project-specific steering notes in `.ai/steering/`.
- Keep local indexer/Morphe notes in `.ai/steering/`, not in vendored `docs/`,
  so a refresh stays clean. If a local note must live in `docs/`, reapply it
  after reviewing the diff.
- Do not edit vendor docs to “fix” an API you dislike. Update the code to the
  documented API or open an upstream issue.
- After refreshing, re-read the affected docs before the next patch.

## morphe-patches conventions

- Read `docs/2_2_patch_anatomy.md` and `docs/3_structure_and_conventions.md`
  before adding a patch.
- One behavior per patch file, named after the behavior.
- Fingerprints live in the feature's `Fingerprints.kt`.
- Compatibility lives in `shared/Constants.kt` with the exact package, version
  and `minSdk`.
- Use `patch { }`; do not use legacy `bytecodePatch`, `resourcePatch` or
  `rawResourcePatch`.
- Prefer `returnEarly()`/`returnLate()` for constant returns and temporary
  registers `t0`, `t1`, ... for injected smali.
- Use `_reference/morphe-patches` for examples, never as a source of truth over
  `docs/`.
