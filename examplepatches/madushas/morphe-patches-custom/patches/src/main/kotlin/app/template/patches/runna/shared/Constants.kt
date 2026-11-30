package app.template.patches.runna.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RUNNA = Compatibility(
        name = "Runna",
        packageName = "com.runbuddy.prod",
        // APKCUBE distributes Runna as an APKS split container (base APK plus ABI
        // and density splits); the base APK alone is not installable.
        apkFileType = ApkFileType.APKS,
        // Charcoal of the launcher icon background.
        appIconColor = 0x1B1B1B,
        targets = listOf(
            AppTarget(
                // 8.63.0 as reported by the APKS container header (versionCode 2090).
                version = "8.63.0",
                versionCode = 2090,
            )
        )
    )
}
