package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.ref
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.extension.bindings.Views
import dev.syrup.tekelsilen.vodafone.settings.AdSettings
import dev.syrup.tekelsilen.vodafone.settings.HomeSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

val hideHomePromotions = patch(PatchStrings.hideHomePromotions) {
    description(PatchStrings.hideHomePromotionsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionHome, HomeSettings.hideHomePromotions))

    execute {
        val setting = HomeSettings.hideHomePromotions
        returnNull(homePromotions, setting)
        // The badge and the products have fallbacks that do not depend on the responses above.
        promotionViews.forEach { keepGone(it, setting) }
        // Without a result the app behaves as if there is no offer for this customer.
        returnNull(homeOffers, setting)

        gate(setting) {
            homeBinding.after { Views.hide(thisObject.field(homePromotionList)) }
            // The extension hides the whole column.
            createBill.after { Views.hideOfferColumn(thisObject.field(offerCard)) }
        }
        log.info("Home: ${homeBinding.descriptor} hides ${homePromotionList.descriptor}.")
        log.info("Home: ${createBill.descriptor} hides the column of ${offerCard.descriptor}.")
    }
}

val hideCategoryTiles = patch(PatchStrings.hideCategoryTiles) {
    description(PatchStrings.hideCategoryTilesDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionHome, HomeSettings.hideCategories))

    execute { keepGone(SUPER_APP_CATEGORIES, HomeSettings.hideCategories) }
}

val hideAccountPromotions = patch(PatchStrings.hideAccountPromotions) {
    description(PatchStrings.hideAccountPromotionsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.hideAccountPromotions))

    execute {
        gate(AdSettings.hideAccountPromotions) { accountTiles.after { returnValue(Filters.accountTiles(result)) } }
        log.info("Account menu: ${accountTiles.descriptor} leaves out Yanımda Premium and Puanlar Yanımda.")
    }
}

val hideTariffBanner = patch(PatchStrings.hideTariffBanner) {
    description(PatchStrings.hideTariffBannerDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.hideTariffBanners))

    execute {
        val setting = AdSettings.hideTariffBanners
        returnNull(tariffBanners, setting)
        // Without a banner the page falls back to Happy campaigns. Only this page's lists are
        // changed, so the Happy pages keep working.
        check(tariffPageLists.isNotEmpty()) { "${createTariffPageState.owner} holds no lists" }
        gate(setting) {
            createTariffPageState.after {
                tariffPageLists.forEach {
                    thisObject.set(it.ref, Filters.withoutLoyaltyCampaigns(thisObject.field(it.ref)))
                }
            }
        }
        log.info("Tariff page: ${createTariffPageState.descriptor} leaves out each ${loyaltyCampaign.descriptor}.")
    }
}

val hideUsageBanner = patch(PatchStrings.hideUsageBanner) {
    description(PatchStrings.hideUsageBannerDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.hideUsageBanner))

    execute {
        returnNull(usageBanners, AdSettings.hideUsageBanner)
    }
}
