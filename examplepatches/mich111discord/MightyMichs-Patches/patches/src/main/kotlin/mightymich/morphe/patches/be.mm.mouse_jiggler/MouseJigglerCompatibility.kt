package mightymich.morphe.patches.be.mm.mouse_jiggler

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MouseJigglerCompatibility {
    val MOUSE_JIGGLER = Compatibility(
        name = "Mouse Jiggler",
        packageName = "be.mm.mouse_jiggler",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.0.94"),
            AppTarget(version = "1.0.93", isExperimental = true),
            AppTarget(version = "1.0.92", isExperimental = true),
        ),
        appIconColor = 0x4CAF50,
    )
}
