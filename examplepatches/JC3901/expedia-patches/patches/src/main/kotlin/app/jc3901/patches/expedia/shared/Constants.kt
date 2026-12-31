package app.jc3901.patches.expedia.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.expedia.bookings"

    /**
     * SHA-1 of Expedia's original signing certificate (from the Play/APKMirror base.apk). MicroG-RE
     * presents the patched app to Google with it, so Google sign-in, Maps and push accept it even
     * though the patched app is signed with a different key.
     */
    const val SIGNATURE = "465006d02c8186462b5e0afee4ce794161f4b3d7"

    val COMPATIBILITY_EXPEDIA = Compatibility(
        name = "Expedia",
        packageName = PACKAGE_NAME,
        // APKMirror ships Expedia as a bundle (APKM).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x191E3B,
        targets = listOf(
            AppTarget(version = "2026.50.0"),
            AppTarget(version = "2026.46.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
