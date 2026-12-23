package app.kyra.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SHEIN = Compatibility(
        name = "SHEIN",
        packageName = "com.zzkko",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        signatures = setOf("be886afbc7a9a11de152974fbb028c8a7bb83a456253602a18c713c93fe7e520"),
        targets = listOf(AppTarget(version = "15.0.1"))
    )
}
