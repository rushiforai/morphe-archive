package farm911tech.morphe.patches.com.mobilexsoft.ezanvakti

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object EzanVaktiCompatibility {
    val EZAN_VAKTI = Compatibility(
        name = "Ezan Vakti",
        packageName = "com.mobilexsoft.ezanvakti",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0E7C3A,
        targets = listOf(
            AppTarget(version = "9.5.22-ps"),
            AppTarget(version = "9.5.22"),
        )
    )
}
