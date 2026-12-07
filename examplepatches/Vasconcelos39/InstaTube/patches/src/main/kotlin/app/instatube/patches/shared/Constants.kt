package app.instatube.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Versão fixada do YouTube (ver design: "Fixar uma versão").
     * 21.30.216 é a mais nova que o Morphe Patches 2.3.0 marca como estável.
     * Baixar o APK completo (não o bundle) no APKMirror.
     */
    val COMPATIBILITY_YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        targets = listOf(
            AppTarget(
                version = "21.30.216",
                minSdk = 29
            )
        )
    )
}
