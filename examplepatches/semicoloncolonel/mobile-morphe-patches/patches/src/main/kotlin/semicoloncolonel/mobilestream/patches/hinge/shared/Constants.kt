package semicoloncolonel.mobilestream.patches.hinge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Hinge",
        packageName = "co.hinge.app",
        description = "The Hinge dating app for phones. Warning: the patched app is re-signed, " +
            "which Hinge's security checks can detect and which may get your account permanently " +
            "banned. Hinge verifies app integrity on its servers, which has not been tested here, so " +
            "the risk is real and cannot be ruled out. Do not use an account you would mind losing.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget("10.16.0", versionCode = 168201370),
            AppTarget("10.15.0", versionCode = 168201361),
        )
    )
}
