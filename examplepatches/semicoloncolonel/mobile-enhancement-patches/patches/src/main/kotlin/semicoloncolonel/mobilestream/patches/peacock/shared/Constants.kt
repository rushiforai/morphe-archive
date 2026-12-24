package semicoloncolonel.mobilestream.patches.peacock.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Peacock",
        packageName = "com.peacocktv.peacockandroid",
        description = "The Peacock phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget("7.11.11", versionCode = 124071111),
            AppTarget("7.11.22", versionCode = 124071122),
            AppTarget("7.11.25", versionCode = 124071125),
            devTarget("7.12.12", versionCode = 124071212),
            // No version code: predates the version code rule.
            AppTarget(version = "7.10.30"),
        )
    )
}
