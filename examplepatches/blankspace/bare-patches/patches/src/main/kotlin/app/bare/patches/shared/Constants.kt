package app.bare.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BARE = Compatibility(
        name = "Bare",
        packageName = "org.barebrowser",
        // Bare ships plain APKs on its GitHub releases.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            // The fingerprints match obfuscated code, so only the version they were checked
            // against is listed. Check each new Bare release before adding it.
            AppTarget(version = "2.2.0", minSdk = 29),
        ),
    )
}
