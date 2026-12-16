package dev.syrup.tekelsilen.patches.vodafone.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_VODAFONE =
        Compatibility(
            name = "Vodafone Yanımda",
            packageName = "com.vodafone.selfservis",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0xE40000,
            targets = listOf(AppTarget(version = "21.3.1", minSdk = 26)),
        )

    private const val TEALIUM_MODEL = "Lcom/vodafone/selfservis/core/analytics/tealium/model"

    // Responses of the remote commands that decide which promotions are shown.
    const val HOME_RESPONSE = "$TEALIUM_MODEL/HomePageTealiumItemResponse;"
    const val FIXED_HOME_RESPONSE = "$TEALIUM_MODEL/FixedHomePagePayload;"
    const val IN_APP_RESPONSE = "$TEALIUM_MODEL/InAppPopUpResponse;"
    const val BUSINESS_HOME_RESPONSE =
        "Lcom/vodafone/selfservis/feature/squad/vbu/model/analytics/VbuHomePageTealiumItemResponse;"
    const val IN_APP_ITEMS = "$TEALIUM_MODEL/GetInAppItems;"
}
