package app.lupus.wearos.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val WRIST_CHESS = Compatibility(
        name = "Wrist Chess",
        packageName = "net.kusik.wristchess",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2B2118,
        formFactor = FormFactor.WEARABLE,
        targets = listOf(
            AppTarget(version = "1.12.0", minSdk = 32),
        ),
    )

    val FINGER_GUN = Compatibility(
        name = "FingerGun-MotionGame",
        packageName = "com.MustBeFun.FingerGunMotionGame",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE8590C,
        formFactor = FormFactor.WEARABLE,
        targets = listOf(
            AppTarget(version = "0.5.1", minSdk = 24),
        ),
    )
}
