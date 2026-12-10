package app.morphe.patches.instagram.common

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A

/** Single supported target of these patches. All obfuscated names below belong to this build. */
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

internal const val EXTENSION_FILE = "extensions/extension.mpe"
internal const val STORIES_PACKAGE = "Lapp/morphe/extension/wagg13/stories"
