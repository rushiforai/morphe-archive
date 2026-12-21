package mightymich.morphe.patches.com.captha.didymoi

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object HiTVCompatibility {
    val HITV = Compatibility(
        name = "HiTV",
        packageName = "com.captha.didymoi",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.1.1"),
            // Issue #100 reported 4.3.0 — add when a matching APK is available
            AppTarget(version = "4.3.0", isExperimental = true),
        ),
        appIconColor = 0xE91E63,
    )
}
