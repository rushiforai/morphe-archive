package semicoloncolonel.mobilestream.patches.gowish.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "GoWish",
        packageName = "com.gowish.app",
        description = "The GoWish digital wishlist app. A React Native app, so its native code is " +
            "in a separate part of the bundle: patch the Google Play copy with \"Use installed " +
            "app\", or the full .apkm, not a single .apk.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x023C69,
        // Matched by version name alone: Google Play gives each ABI its own
        // version code, so pinning one would miss the arm64 build most phones
        // install.
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("9.3.8"),
            devTarget("9.3.9", versionCode = 1796656646),
            devTarget("9.3.10", versionCode = 1796737955),
            devTarget("9.3.11", versionCode = 1796908658),
            // No version code: predates the version code rule.
            AppTarget("9.3.7"),
        ),
    )
}
