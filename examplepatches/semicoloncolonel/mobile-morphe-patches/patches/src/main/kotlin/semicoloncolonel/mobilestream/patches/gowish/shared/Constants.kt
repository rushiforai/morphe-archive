package semicoloncolonel.mobilestream.patches.gowish.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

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
        targets = listOf(AppTarget("9.3.8", isExperimental = true), AppTarget("9.3.7", isExperimental = true)),
    )
}
