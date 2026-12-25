package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BRAVE = Compatibility(
        name = "Brave",
        packageName = "com.brave.browser",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFB542B,
        targets = listOf(
            // Beide am HiBreak bzw. PC geprüft; die neueste zuerst, sie empfiehlt die Morphe-App.
            AppTarget(version = "1.102.72"),
            AppTarget(version = "1.101.67"),
            // Andere Versionen: experimentell, die Patches melden selbst, was nicht passt.
            AppTarget(version = null, isExperimental = true)
        )
    )
}
