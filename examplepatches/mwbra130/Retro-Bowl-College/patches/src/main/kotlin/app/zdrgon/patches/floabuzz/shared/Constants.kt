package app.zdrgon.patches.floabuzz.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FLOABUZZ = Compatibility(
        name = "Floabuzz",
        packageName = "com.masdim.floabuzz",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF8A00,
        targets = listOf(
            AppTarget(version = "1.0.5"),
        ),
    )
}
