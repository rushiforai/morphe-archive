package app.noam.patches.bump.club

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.wrapStreamDecoder

@Suppress("unused")
val hideClubBannerPatch = bytecodePatch(
    name = "Hide Bump Club banner",
    description = "Bump's banner that advertises Bump Club, its paid subscription, never shows.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("clubBanner")
        // Bump reads the banner to show (an optional record) from a core stream; the app reads "no banner".
        wrapStreamDecoder(
            "mobile_api_commerce_banner", "CoreCommerceBannerInternal_banner",
            "${Constants.CORE_ANSWERS}->none(Lkotlin/jvm/functions/Function1;)Lkotlin/jvm/functions/Function1;",
        )
    }
}
