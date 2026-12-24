package app.x70ny0.patches.cm

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// Correio da Manhã is Cofina's flagship daily, built by the vendor mobinteg / Media Livre on a
// modern native stack (Jetpack Compose, Hilt, Kotlin, Retrofit). It is a different generation from
// its sibling Record, so the two take separate patch packages rather than one shared set. The app
// ships as a single APK. The application class is com.mobinteg.medialivre.cmjornal
// .MedialivreApplication.
val COMPATIBILITY_CM = Compatibility(
    name = "Correio da Manhã",
    packageName = "pt.cofina.cmandroid",
    apkFileType = ApkFileType.APK,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "5.0.4", versionCode = 237, minSdk = 29)),
)
