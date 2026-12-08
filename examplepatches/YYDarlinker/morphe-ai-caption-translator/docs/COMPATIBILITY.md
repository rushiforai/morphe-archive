# Compatibility

Anchored AI Captions **v2.0.2** requires **Morphe Manager 2.10.2+** or **Morphe Desktop 2.6.3+**. These are the first stable releases of their respective tools to ship **Morphe Patcher 2.8.2**, the engine used to build and verify the add-on with the `app.morphe.patches` **2.2.0** Gradle plugin. [Manager dependency pin](https://github.com/MorpheApp/morphe-manager/blob/v2.10.2/gradle/libs.versions.toml) · [Desktop dependency pin](https://github.com/MorpheApp/morphe-desktop/blob/v2.6.3/gradle/libs.versions.toml)

Use an original unpatched YouTube APK with the matching package, signature and ABI. These targets require Android API 29 or newer.

| Official companion bundle | Original YouTube APK | Status |
| --- | --- | --- |
| Morphe Patches 2.5.0 | 21.35.448 | Stable |
| Morphe Patches 2.5.0 | 21.47.483 | Experimental |
| Morphe Patches 2.6.0-dev.2 | 21.35.448 | Stable APK with a prerelease bundle |
| Morphe Patches 2.6.0-dev.2 | 21.49.124 | Experimental |

Patch declarations are in [Constants.kt](../patches/src/main/kotlin/app/yydarlinker/patches/shared/Constants.kt). The [project state](PROJECT-STATE.md) records build and verification evidence. In these compositions, the settings entry is **Playback → Captions → AI caption translation**.

## Validate a composition

Freeze the add-on MPP with [full verification](DEVELOPMENT.md). For each target, run Desktop CLI `patch --validate --unsigned --save-original=OFF` with separate `-p` arguments for the official MPP and the same frozen add-on MPP, followed by the original APK. Use `-t`, `-o` and `-r` for the run's temporary directory, output APK and JSON report.

Select official **Captions**, **Shorts autoplay**, **Mark as watched** and **Autoplay control** with **AI caption translator** for the composition audit. Check all three rebuilt settings variants with `:patches:verifyCaptionSettingsResources` and `-PcaptionResources.expect=composed`. Audit the final APK using `:patches:auditComposition`. The [patch build script](../patches/build.gradle.kts) defines the task arguments.
