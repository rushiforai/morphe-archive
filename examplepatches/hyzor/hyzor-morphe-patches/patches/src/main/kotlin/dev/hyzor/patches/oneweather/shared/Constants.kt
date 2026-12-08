/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** `CommonPrefManager`: the app-wide preferences owner; both premium flags live here. */
    const val COMMON_PREF_MANAGER = "Lcom/oneweather/common/preference/CommonPrefManager;"

    /** `UserPlan`'s sealed `LifetimePlan` singleton, the plan returned for a premium user. */
    const val LIFETIME_PLAN = "Lcom/oneweather/premium/domain/model/UserPlan\$LifetimePlan;"

    /** `TodayCardsOderMap` (sic): the remote-config order map of the Today screen's cards. */
    const val TODAY_CARDS_ORDER = "Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;"

    /** `SkylaRemoteConfig`: the AI assistant's remote-config gate. */
    const val SKYLA_REMOTE_CONFIG = "Lcom/oneweather/remotelibrary/sources/firebase/models/SkylaRemoteConfig;"

    /** `AppsFlyerSdk`: the app's own wrapper that starts the AppsFlyer SDK. */
    const val APPSFLYER_SDK = "Lcom/oneweather/common/others/AppsFlyerSdk;"

    val ONE_WEATHER = Compatibility(
        name = "1Weather",
        packageName = "com.handmark.expressweather",

        // The tested artifact is the plain 13.2.0 APK. Upstream's hxreborn bundle declares
        // ApkFileType.APKS; widen it if a bundle is ever tested here.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x089AED,

        targets = listOf(
            // The APK declares minSdkVersion 26 and Morphe needs the target to say so.
            AppTarget(version = "13.2.0", versionCode = 130020, minSdk = 26),
        ),
    )
}
