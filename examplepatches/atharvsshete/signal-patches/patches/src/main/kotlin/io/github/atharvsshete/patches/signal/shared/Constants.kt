package io.github.atharvsshete.patches.signal.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SIGNAL = Compatibility(
        name = "Signal",
        packageName = "org.thoughtcrime.securesms",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3A76F0,
        targets = listOf(
            // Compatible across Signal Android versions that use Signal's Material 3 dark tokens
            // and SignalTheme Compose color scheme (inspected against Signal Android v8.38.4).
            AppTarget(
                version = null
            )
        )
    )
}
