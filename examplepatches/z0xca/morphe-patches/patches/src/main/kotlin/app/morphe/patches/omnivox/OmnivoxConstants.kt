package app.morphe.patches.omnivox

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object OmnivoxConstants {
    /**
     * Omnivox Mobile 3.8.9 (versionCode 1139), Skytech Communications.
     *
     * The store file is an App Bundle, so the declaration is APKM: Manager then points
     * users at the bundle on APKMirror instead of a single APK.
     */
    val COMPATIBILITY_OMNIVOX = Compatibility(
        name = "Omnivox",
        packageName = "com.skytech.omnivoxmobile",
        apkFileType = ApkFileType.APKM,
        // 0xRRGGBB, no alpha: the patcher rejects a colour whose top byte is not zero.
        appIconColor = 0xF58220,
        targets = listOf(
            AppTarget(version = "3.8.9"),
        ),
    )

    /** Class the patch adds through its extension (precompiled DEX). */
    const val EXTENSION_CLASS = "Lapp/z0xca/extension/Dark;"

    /** Assets the patch writes into the APK; the extension reads them at runtime. */
    const val ASSET_DIR = "assets/omnivox"
}
