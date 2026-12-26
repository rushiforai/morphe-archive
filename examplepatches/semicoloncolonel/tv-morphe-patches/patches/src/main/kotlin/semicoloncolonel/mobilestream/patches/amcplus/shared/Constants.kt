package semicoloncolonel.mobilestream.patches.amcplus.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    // AMC+ for Android TV is an Expo / React Native app (Hermes bytecode) on
    // the DICE / Endeavor Streaming "Vesper" platform. Its screens are in the
    // Hermes bundle, but the player (com.diceplatform.doris), the playback
    // API client (com.vesper.sdk.android), and all of the ad code are Java
    // and are not obfuscated.
    val COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcandroidtv",
        description = "The AMC+ Android TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x171717,
        targets = listOf(
            AppTarget("2.1.0", versionCode = 200001206),
            AppTarget("2.2.0", versionCode = 200001234),
        ),
        formFactor = FormFactor.TV,
    )
}
