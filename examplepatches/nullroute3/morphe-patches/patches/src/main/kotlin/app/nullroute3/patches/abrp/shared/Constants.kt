package app.nullroute3.patches.abrp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val ABRP_7_1_13 = "7.1.13"
    const val ABRP_8_0_1 = "8.0.1"

    val COMPATIBILITY_ABRP = Compatibility(
        name = "A Better Route Planner",
        packageName = "com.iternio.abrpapp",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = ABRP_7_1_13),
            AppTarget(version = ABRP_8_0_1),
        ),
    )
}
