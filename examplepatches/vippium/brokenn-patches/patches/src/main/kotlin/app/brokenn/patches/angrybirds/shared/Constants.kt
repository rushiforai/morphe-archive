package app.brokenn.patches.angrybirds.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    /**
     * Amazon Appstore build. The Play build does not carry the Kiwi framework, so patching it
     * only makes sense when this exact distribution is the source APK.
     */
    val COMPATIBILITY_ANGRY_BIRDS = Compatibility(
        name = "Angry Birds Classic",
        packageName = "com.rovio.angrybirds",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x709020,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "8.0.3")
        )
    )
}
