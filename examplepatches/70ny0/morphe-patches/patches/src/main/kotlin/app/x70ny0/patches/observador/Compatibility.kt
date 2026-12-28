package app.x70ny0.patches.observador

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// Observador is a React Native app with its business logic in compiled Hermes bytecode. The
// paywall is a client-side overlay drawn on top of the article that the API returns in full.
// The patch hooks the native React Native OkHttp client, the same way the A Bola patch does,
// and edits article detail responses before the JavaScript runtime reads them.
// The app ships as a split bundle (base plus config splits), hence APKS.
val COMPATIBILITY_OBSERVADOR = Compatibility(
    name = "Observador",
    packageName = "pt.observador.mobile.android",
    apkFileType = ApkFileType.APKS,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "4.12.3", versionCode = 4120300, minSdk = 29)),
)

internal const val EXTENSION = "extensions/observador.mpe"
