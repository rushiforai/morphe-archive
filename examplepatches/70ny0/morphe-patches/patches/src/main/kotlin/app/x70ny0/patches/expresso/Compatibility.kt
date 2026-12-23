package app.x70ny0.patches.expresso

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Expresso is a React Native phone app that shows its articles in a WebView. It ships as one APK.
//
// The SDK classes (Didomi, Google Ads, Firebase, OneSignal, Gemius, Facebook, ACRA) keep their
// names. OkHttp (as/a0), the WebView client (pn/h) and a few SDK internals (ce/d, com/onesignal/j4)
// are obfuscated, so the patches that touch them are pinned to 7.0.4.
val COMPATIBILITY_EXPRESSO = Compatibility(
    name = "Expresso",
    packageName = "pt.impresapub.expresso",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A1A1A,
    targets = listOf(
        AppTarget(version = "7.0.4", minSdk = 25),
    ),
)

internal const val EXTENSION = "extensions/expresso.mpe"
internal const val STRING = "Ljava/lang/String;"
internal const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
