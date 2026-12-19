package io.github.slyakotdev.patches.unolingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_UNOLINGO = Compatibility(
        name = "Unolingo",
        packageName = "com.equazi.unolingo",
        apkFileType = ApkFileType.APK,
        // Centre colour of the app's blue gradient (unolingo_gradient drawable).
        appIconColor = 0x0087E6,
        targets = listOf(
            AppTarget(
                version = "1.9.8",
            ),
        ),
    )
}
