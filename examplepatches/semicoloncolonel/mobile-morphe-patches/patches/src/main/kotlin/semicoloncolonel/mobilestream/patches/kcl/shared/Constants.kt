package semicoloncolonel.mobilestream.patches.kcl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Krazy Coupon Lady",
        packageName = "com.thekrazycouponlady.kcl",
        description = "The Krazy Coupon Lady deal, coupon, and price-drop app. APKMirror does not carry it, so " +
            "install it from Google Play and patch it with \"Use installed app\".",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFDD40D,
        targets = listOf(AppTarget("2026.36.0", versionCode = 22226076)),
    )
}
