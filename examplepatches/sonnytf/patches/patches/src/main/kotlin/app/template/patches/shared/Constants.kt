package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {

val CALLRECORDER_SGS_COMPATIBILITY = Compatibility(
        name = "Cube ACR (Samsung)",
        packageName = "com.catalinagroup.callrecorder.sgs",
        appIconColor = 0xE53935,
        apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "2.2.289-sgs", versionCode = 289))
    )
}
