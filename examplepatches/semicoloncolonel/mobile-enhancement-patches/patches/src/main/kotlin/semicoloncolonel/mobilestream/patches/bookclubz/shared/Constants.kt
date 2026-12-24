package semicoloncolonel.mobilestream.patches.bookclubz.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Bookclubs",
        packageName = "com.bookclubz",
        description = "The Bookclubs book club organizer.",
        // A React Native (Hermes) app whose native libraries live in the
        // per-ABI split, so a single base APK is refused. Patch the full bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x023C69,
        targets = listOf(
            devTarget("3.0.129", versionCode = 314),
            devTarget("3.0.130", versionCode = 315),
        ),
    )
}
