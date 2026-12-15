package app.brokenn.patches.jiohotstartv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_HOTSTAR_TV = Compatibility(
        name = "JioHotstar TV",
        packageName = "in.startv.hotstar",
        apkFileType = ApkFileType.APKM,
        formFactor = FormFactor.TV,
        appIconColor = 0x002434,
        targets = listOf(
            AppTarget(
                version = "26.11.09.3",
                description = "Android TV build",
            )
        )
    )
}
