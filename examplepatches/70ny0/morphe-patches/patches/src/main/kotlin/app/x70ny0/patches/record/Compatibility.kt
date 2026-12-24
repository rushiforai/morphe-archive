package app.x70ny0.patches.record

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// Record (Jornal Record) is Cofina's sports daily, built by the vendor mobinteg / Media Livre on
// an older native stack (classic Views and Fragments, Volley, Realm, Java). It shares the vendor
// and the Cofina backend shapes with Correio da Manhã, but it is a different generation of app, so
// it takes its own patch package. The app ships as a single APK. The application class is
// com.mobinteg.record.AppController.
val COMPATIBILITY_RECORD = Compatibility(
    name = "Record",
    packageName = "pt.cofina.adroidrec",
    apkFileType = ApkFileType.APK,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "4.5.13", versionCode = 1587415202, minSdk = 21)),
)
