package io.github.jordanwoodson.patches.rumble.upsells

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.addInstructionsIfEnabled

private const val KEY = "hide_premium_upsells"

@Suppress("unused")
val hidePremiumUpsellsPatch = bytecodePatch(
    name = "Hide Premium upsells",
    description = "Hides Premium offers on videos, feeds, the account screen and in chat.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // suspend fun shouldShowPremiumPromo(): Boolean
        PremiumPromoFingerprint.single("Premium promo check").method.apply {
            Locators.record("rumble.hide_premium_upsells.promo_check", this)
            addInstructionsIfEnabled(
                KEY,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }

        // Composables that draw nothing when they return straight away.
        listOf(
            Triple(PremiumBannerFingerprint, "PremiumBannerView", "premium_banner_view"),
            Triple(PremiumOfferBannerFingerprint, "PremiumOfferBanner", "premium_offer_banner"),
            Triple(DownloadsUpsellFingerprint, "DownloadsUpsellView", "downloads_upsell_view"),
        ).forEach { (fingerprint, name, locator) ->
            fingerprint.single("$name composable").method.apply {
                Locators.record("rumble.hide_premium_upsells.$locator", this)
                addInstructionsIfEnabled(KEY, "return-void")
            }
        }

        PremiumGiftsFingerprint.single("LiveChatConfig.giftList getter").method.addInstructionsIfEnabled(
            KEY,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Hide Premium upsells",
                "The Premium sheet, banners and offer, the downloads pitch and live chat gifts.",
                Section.INTERFACE,
            ),
        )
    }
}
