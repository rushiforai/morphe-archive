package app.patches.crex

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val MY_APPLICATION =
        "Lin/cricketexchange/app/cricketexchange/utils/application/MyApplication;"
    const val HOME_ACTIVITY =
        "Lin/cricketexchange/app/cricketexchange/activities/HomeActivity;"
    const val SPLASH_ACTIVITY =
        "Lin/cricketexchange/app/cricketexchange/activities/SplashActivity;"
    const val FANCODE_LIVE_STREAM_ACTIVITY =
        "Lin/cricketexchange/app/cricketexchange/fancode/CrexLiveStreamActivity;"

    val COMPATIBILITY = Compatibility(
        name = "CREX - Just Cricket",
        packageName = "in.cricketexchange.app.cricketexchange",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x262626,
        targets = listOf(AppTarget(version = "26.12.04", versionCode = 688, minSdk = 24)),
    )
}
