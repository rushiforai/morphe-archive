package app.sanket.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // version = null means any app version (experimental). The exact Meta AI
    // version this was developed against is not declared, so all versions are allowed.
    val COMPATIBILITY_META_AI = Compatibility(
        name = "Meta AI",
        packageName = "com.facebook.aura",
        description = "Meta AI app (Muse).",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0082FB,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
