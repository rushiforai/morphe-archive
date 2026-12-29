package app.x70ny0.patches.noticiasaominuto

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// Notícias ao Minuto is a native Kotlin app with Hilt and OkHttp, shipped as a split APK set.
// The application class is com.noticiasaominuto.App and the launcher is
// com.noticiasaominuto.ui.MainActivity. Content is open without an account, so the patch set is
// privacy only. Some app and SDK method names are obfuscated, so the patches that touch them are
// pinned to 2.0.7.
val COMPATIBILITY_NOTICIASAOMINUTO = Compatibility(
    name = "Notícias ao Minuto",
    packageName = "com.noticiasaominuto.pt",
    apkFileType = ApkFileType.APKS,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "2.0.7", versionCode = 47, minSdk = 26)),
)

internal const val EXTENSION = "extensions/noticiasaominuto.mpe"
