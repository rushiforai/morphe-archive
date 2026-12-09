package semicoloncolonel.mobilestream.patches.mgm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "MGM+",
        packageName = "com.epix.epix.now",
        description = "The MGM+ phone app (formerly Epix).",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC9A227,
        targets = listOf(
            AppTarget("240.0.2026240000"),
        )
    )

    // Auto-skip and Respect rotation lock were built against 243 and checked
    // on it only. The other MGM+ patches do not all apply to 243 yet.
    val PLAYER_FEATURES_COMPATIBILITY = Compatibility(
        name = "MGM+",
        packageName = "com.epix.epix.now",
        description = "The MGM+ phone app (formerly Epix).",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC9A227,
        targets = listOf(devTarget("243.0.2026243000", minSdk = 32)),
    )
}
