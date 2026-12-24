package io.github.wertos97.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * App compatibility declarations shared by HudView patches.
 *
 * Policy: every new patch/target is marked `isExperimental = true` until it has been
 * verified end-to-end on a real device and is considered polished. Morphe Manager only
 * offers experimental targets after the user enables "Pre-release patches" and
 * "Experimental app versions" on the wertos97 Patches source card.
 * Remove `isExperimental = true` only when the patch graduates to stable.
 */
object Constants {
    /** Waze 5.29.5.0 (versionCode 1030759), Android 10+. Experimental until the HUD is fully polished. */
    val COMPATIBILITY_WAZE = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            AppTarget(
                version = "5.29.5.0",
                minSdk = 29,
                isExperimental = true,
            ),
        ),
    )
}
