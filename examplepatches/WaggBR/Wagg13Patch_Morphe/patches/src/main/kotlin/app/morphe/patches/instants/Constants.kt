package app.morphe.patches.instants

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal val INSTANTS_COMPATIBILITY = Compatibility(
    name = "Instagram Instants (451)",
    packageName = "com.instagram.moonshot",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xE1306C,
    targets = listOf(
        AppTarget(
            version = "451.0.0.53.106",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 45201468),
        ),
    ),
)

internal const val GALLERY_HELPER =
    "Lapp/morphe/extension/instants/InstantsGalleryHelper;"

internal const val MOD_MARK_HELPER =
    "Lapp/morphe/extension/instants/InstantsModMark;"

// A separate compatibility target for the first 457 migration increment. The legacy
// Instants Mod patch below remains pinned to 451 until its camera/viewer fingerprints are ported.
internal val INSTANTS_457_COMPATIBILITY = Compatibility(
    name = "Instagram Instants (457)",
    packageName = "com.instagram.moonshot",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xE1306C,
    targets = listOf(
        AppTarget(
            version = "457.0.0.56.73",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 45801171),
        ),
    ),
)

internal const val WAGG13_SETTINGS_HELPER =
    "Lapp/morphe/extension/instants/Wagg13Settings;"

