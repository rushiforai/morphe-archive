package app.d3vv3.patches.mifitness.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MI_FITNESS = Compatibility(
        name = "Mi Fitness",
        packageName = "com.xiaomi.wearable",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5A2C,
        targets = listOf(
            AppTarget(version = "3.60.0i"),
        )
    )
}
