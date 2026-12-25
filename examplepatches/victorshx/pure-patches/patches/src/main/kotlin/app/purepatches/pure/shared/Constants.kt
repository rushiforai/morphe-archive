package app.purepatches.pure.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

const val PREFS_CLASS = "Lapp/purepatches/extension/Prefs;"

object Constants {
    val COMPATIBILITY_PURE = Compatibility(
        name = "Pure",
        packageName = "com.getpure.pure",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        signatures = setOf("eebbb2ac0457269e9a33b52d879c387d3197beaf39f8909f61421414aae46e5b"),
        targets = listOf(AppTarget(version = "3.39.583", minSdk = 28))
    )
}
