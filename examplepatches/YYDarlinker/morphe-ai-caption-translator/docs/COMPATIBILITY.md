# Compatibility

The mirror-sync candidate requires **Morphe Patches 2.7.0** and either **Morphe Manager 2.11.0+** or **Morphe Desktop 2.7.0+**. The candidate uses **Morphe Patcher 2.9.0** and the `software.morphe.patches` **2.3.1** Gradle plugin.

Use an original unpatched YouTube APK with the matching package, signature and ABI. These targets require Android API 29 or newer.

| Official companion bundle | Original YouTube APK | Status |
| --- | --- | --- |
| Morphe Patches 2.7.0 | 21.35.448 | Stable |
| Morphe Patches 2.7.0 | 21.47.485 | Experimental |
| Morphe Patches 2.7.0 | 21.49.128 | Experimental |
| Morphe Patches 2.7.0 | 21.50.524 | Experimental |

Desktop composition verifies patch application, settings resources and the final DEX. On-device playback is pending for the mirror-sync candidate.

Patch declarations are in [Constants.kt](../patches/src/main/kotlin/app/yydarlinker/patches/shared/Constants.kt). The [project state](PROJECT-STATE.md) records build and verification evidence. In these compositions, the settings entry is **Playback → Captions → AI caption translation**.

## Validate a composition

Freeze the add-on MPP with [full verification](DEVELOPMENT.md). For each target, run Desktop CLI `patch --validate --unsigned --save-original=OFF --exclusive` with separate `-p` arguments for the official MPP and the same frozen add-on MPP, followed by the original APK. Use `-t`, `-o` and `-r` for the run's temporary directory, output APK and JSON report.

Select official **Captions**, **Shorts autoplay**, **Mark as watched** and **Autoplay control** with **AI caption translator** for the composition audit. Check all three rebuilt settings variants with `:patches:verifyCaptionSettingsResources` and `-PcaptionResources.expect=composed`. Audit the final APK using `:patches:auditComposition`. The [patch build script](../patches/build.gradle.kts) defines the task arguments.
