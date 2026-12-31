package app.x70ny0.patches.folha

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// Folha de S.Paulo is a native Kotlin app. The website content and articles load in a WebView
// whose paywall overlay is injected client-side, while the digital edition reader uses a
// separate API and client-side access checks.
val COMPATIBILITY_FOLHA = Compatibility(
    name = "Folha de S.Paulo",
    packageName = "br.com.folha.app",
    apkFileType = ApkFileType.APK,
    formFactor = FormFactor.MOBILE,
    appIconColor = 0x0078A4,
    targets = listOf(AppTarget(version = "5.15.4", versionCode = 285, minSdk = 23)),
)

internal const val EXTENSION = "extensions/folha.mpe"
