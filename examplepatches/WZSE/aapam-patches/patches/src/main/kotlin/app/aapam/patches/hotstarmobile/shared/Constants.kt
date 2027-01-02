package app.aapam.patches.hotstarmobile.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_HOTSTAR_MOBILE = Compatibility(
        packageName = "in.startv.hotstar",
        name = "JioHotstar",
        description = "JioHotstar (Mobile)",
        apkFileType = ApkFileType.APKM_REQUIRED,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0x09162B,
        signatures = setOf(
            "b2e6bc0c730b88aaffbd5bf522f792dda5c82f5fb814e5c3688c32670c28681e",
        ),
        targets = listOf(
            AppTarget(
                version = "26.12.07.1",
                minSdk = 21,
                description = "Mobile app",
            ),
        ),
    )
}
