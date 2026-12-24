package semicoloncolonel.mobilestream.patches.target.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Target",
        packageName = "com.target.ui",
        description = "The Target shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xCC0000,
        targets = listOf(AppTarget("2026.44.0", versionCode = 1906002918), devTarget("2026.44.1", versionCode = 1906002926), AppTarget("2026.43.0", versionCode = 1906002917))
    )
}
