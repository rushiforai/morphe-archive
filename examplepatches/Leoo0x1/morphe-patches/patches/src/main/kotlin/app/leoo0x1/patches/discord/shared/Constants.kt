package app.leoo0x1.patches.discord.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /**
     * Discord 351.11 for Android.
     *
     * The APK reports its version name as "351.11 - Stable", so that is the exact target.
     * Discord ships as an APKM with splits, which the patcher merges.
     */
    val COMPATIBILITY_DISCORD = Compatibility(
        packageName = "com.discord",
        name = "Discord",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5865F2, // Discord blurple.
        targets = listOf(
            AppTarget(
                version = "351.11 - Stable",
                minSdk = 24
            )
        )
    )
}
