package app.x70ny0.patches.tvi

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// TVI Player for Android TV is a small Cordova WebView wrapper. Its class names are not
// obfuscated, and the web app it shows is loaded from TVI's server at run time, so the patches
// are not tied to one build of that web app. 2.0.12 is the version they were written against.
// The Play Store ships it as a split (base plus config APKs), hence APKM.
val COMPATIBILITY_TVI_TV = Compatibility(
    name = "TVI Player",
    packageName = "pt.iol.tviplayer.androidtv",
    apkFileType = ApkFileType.APKM,
    formFactor = FormFactor.TV,
    appIconColor = 0xE4002B,
    targets = listOf(
        AppTarget(version = "2.0.12", minSdk = 28),
    ),
)

internal const val EXTENSION = "extensions/tvi.mpe"

// Cordova's WebView client. Every request the WebView makes passes through this method.
internal const val WEB_VIEW_CLIENT = "Lorg/apache/cordova/engine/SystemWebViewClient;"
internal const val WEB_VIEW = "Landroid/webkit/WebView;"
internal const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
internal const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"
