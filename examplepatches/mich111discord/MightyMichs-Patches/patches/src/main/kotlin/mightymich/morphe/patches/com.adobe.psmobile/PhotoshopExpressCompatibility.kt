package mightymich.morphe.patches.com.adobe.psmobile

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PhotoshopExpressCompatibility {
    val PHOTOSHOP_EXPRESS = Compatibility(
        name = "Photoshop Express",
        packageName = "com.adobe.psmobile",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x31A8FF,
        targets = listOf(
            AppTarget(version = "18.5.45"),
            AppTarget(version = "18.5.0", isExperimental = true),
        ),
    )
}
