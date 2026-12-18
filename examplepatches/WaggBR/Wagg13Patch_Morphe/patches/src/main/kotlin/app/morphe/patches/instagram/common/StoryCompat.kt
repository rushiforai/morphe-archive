package app.morphe.patches.instagram.common

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A

/** Instagram 452 arm64 base. All obfuscated names of the 452-only legacy patches belong to this build. */
internal val COMPATIBILITY_INSTAGRAM_452 = Compatibility(
    name = "Instagram",
    packageName = "com.instagram.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFC483C,
    targets = listOf(
        AppTarget(
            version = "452.1.0.53.64",
            versionCodes = mapOf(ARM64_V8A to 385811006),
        ),
    ),
)

/** Instagram 457 arm64 base, the build the 457 migration targets. */
internal val COMPATIBILITY_INSTAGRAM_457 = Compatibility(
    name = "Instagram",
    packageName = "com.instagram.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFC483C,
    targets = listOf(
        AppTarget(
            version = "457.0.0.55.73",
            versionCodes = mapOf(ARM64_V8A to 386314341),
        ),
    ),
)

/** Patches whose anchors are durable across both 452 and 457 (verified to apply on 457). */
internal val COMPATIBILITY_INSTAGRAM_452_457 = Compatibility(
    name = "Instagram",
    packageName = "com.instagram.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFC483C,
    targets = listOf(
        AppTarget(
            version = "452.1.0.53.64",
            versionCodes = mapOf(ARM64_V8A to 385811006),
        ),
        AppTarget(
            version = "457.0.0.55.73",
            versionCodes = mapOf(ARM64_V8A to 386314341),
        ),
    ),
)

internal const val EXTENSION_FILE = "extensions/extension.mpe"
internal const val STORIES_PACKAGE = "Lapp/morphe/extension/wagg13/stories"
