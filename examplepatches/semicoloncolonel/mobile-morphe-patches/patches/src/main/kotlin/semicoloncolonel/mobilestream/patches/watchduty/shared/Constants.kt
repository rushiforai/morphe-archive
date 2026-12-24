package semicoloncolonel.mobilestream.patches.watchduty.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Watch Duty",
        packageName = "org.watchduty.app",
        description = "Watch Duty wildfire maps and alerts.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFBB92D,
        targets = listOf(
            AppTarget("2026.11.18", versionCode = 1795054080),
            devTarget("2026.12.17", versionCode = 1797536000),
        )
    )
}
