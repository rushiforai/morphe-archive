package app.mfietz.sensate.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val SENSATE = Compatibility(
        name = "Sensate",
        packageName = "com.bioself.sensatepebble",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4BA093,
        signatures = setOf(
            "a48d3ced56b0a78e75e2d11a3346186bcaee6f4859ba5158b9c6ff4e25d88404",
        ),
        targets = listOf(
            AppTarget(
                version = "1.9.9.3",
            ),
        ),
    )
}
