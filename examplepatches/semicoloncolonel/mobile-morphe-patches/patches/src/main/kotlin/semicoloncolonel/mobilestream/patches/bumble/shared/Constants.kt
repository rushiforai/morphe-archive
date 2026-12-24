package semicoloncolonel.mobilestream.patches.bumble.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Bumble",
        packageName = "com.bumble.app",
        description = "The Bumble dating app for phones. Warning: the patched app is re-signed, " +
            "which Bumble's security checks can detect and which may get your account permanently " +
            "banned. These checks run on Bumble's servers and have not been tested, so the risk is " +
            "real and cannot be ruled out. Do not use an account you would mind losing.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC629,
        targets = listOf(
            // No version code: Bumble ships one version under more than one code,
            // such as 4158 and 4159 (Android 12L and later) for 5.495.0.
            AppTarget("5.495.0"),
            // No version code: Bumble ships one version under more than one code,
            // such as 4158 and 4159 (Android 12L and later) for 5.495.0.
            devTarget("5.496.0"),
        )
    )

    // Bumble For Friends is built on the same code base as Bumble, with the
    // same Google ad SDK and analytics services, so the same patches apply.
    val BFF_COMPATIBILITY = Compatibility(
        name = "Bumble For Friends",
        packageName = "com.bumblebff.app",
        description = "The Bumble For Friends app for meeting new friends. Warning: the patched app is " +
            "re-signed, which Bumble's security checks can detect and which may get your account " +
            "permanently banned. These checks run on Bumble's servers and have not been tested, so the " +
            "risk is real and cannot be ruled out. Do not use an account you would mind losing.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC629,
        targets = listOf(
            AppTarget("5.439.0", versionCode = 3584),
        )
    )
}
