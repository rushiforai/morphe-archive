package id.karisma.morphepatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PR13 = Compatibility(
        name = "PR 13 Amalan 354",
        packageName = "com.every_bits.pr_13",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x008577,
        targets = listOf(
            AppTarget(
                version = "3.11.0"
            )
        )
    )
}
