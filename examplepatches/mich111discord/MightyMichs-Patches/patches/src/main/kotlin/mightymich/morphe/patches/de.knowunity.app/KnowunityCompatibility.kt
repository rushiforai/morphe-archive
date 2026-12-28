package mightymich.morphe.patches.de.knowunity.app

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object KnowunityCompatibility {
    val KNOWUNITY = Compatibility(
        name = "Knowunity",
        packageName = "de.knowunity.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x7C4DFF,
        targets = listOf(
            AppTarget(version = "6.49.6"),
            AppTarget(version = "6.49.5", isExperimental = true),
            AppTarget(version = "6.49.4", isExperimental = true),
            AppTarget(version = "6.48.5", isExperimental = true),
            // Sideload gate reported on current builds (#96)
            AppTarget(version = "6.50.0", isExperimental = true),
            AppTarget(version = "6.51.0", isExperimental = true),
        ),
    )
}
