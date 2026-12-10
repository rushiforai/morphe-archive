package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object WhatsAppCompatibility {
    val WHATSAPP = Compatibility(
        name = "WhatsApp",
        packageName = "com.whatsapp",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.26.48.72"),
            AppTarget(version = "2.26.47.82"),
            AppTarget(version = "2.26.46.82"),
            AppTarget(version = "2.26.46.0", isExperimental = true),
            AppTarget(version = "2.26.45.99"),
            AppTarget(version = "2.26.45.93"),
            AppTarget(version = "2.26.43.76"),
            AppTarget(version = "2.26.43.75"),
            AppTarget(version = "2.26.43.74", isExperimental = true),
            AppTarget(version = "2.26.43.72", isExperimental = true),
            AppTarget(version = "2.26.44.70", isExperimental = true),
            AppTarget(version = "2.26.42.70", isExperimental = true),
        ),
        appIconColor = 0x25D366,
    )
}
