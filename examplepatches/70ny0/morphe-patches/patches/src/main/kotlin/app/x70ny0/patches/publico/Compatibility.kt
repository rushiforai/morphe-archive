package app.x70ny0.patches.publico

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Público is a React Native phone app that shows its articles in a WebView. It ships as one APK.
//
// The SDK and React Native classes keep their names. The OkHttp classes keep their names too
// (okhttp3). The app's own screens hooked through the RNPdf classes are byte-identical across
// 3.5.0 and 3.5.2, so both versions take the same patches.
val COMPATIBILITY_PUBLICO = Compatibility(
    name = "Público",
    packageName = "pt.publico.android",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xD51317,
    targets = listOf(
        AppTarget(version = "3.5.0", minSdk = 24),
        AppTarget(version = "3.5.2", minSdk = 24),
    ),
)

internal const val EXTENSION = "extensions/publico.mpe"
internal const val STRING = "Ljava/lang/String;"
internal const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
internal const val BOOLEAN = "Ljava/lang/Boolean;"
