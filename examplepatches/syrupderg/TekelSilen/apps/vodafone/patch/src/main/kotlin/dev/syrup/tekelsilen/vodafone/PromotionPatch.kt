package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.extension.bindings.Views
import dev.syrup.tekelsilen.vodafone.settings.AdSettings
import dev.syrup.tekelsilen.vodafone.settings.HomeSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

/** Views that only ever hold a promotion, and are only used on the home screen. */
private val promotionViews =
    listOf(
        "com.vodafone.selfservis.core.ui.growth.common.homepageofferbox.MainPageOfferBoxDialog",
        "com.vodafone.selfservis.core.ui.components.reminderBadge.ReminderBadge",
        "com.vodafone.selfservis.feature.squad.growth.ui.marketPlace.VfMallMarketplaceCustomView",
    )

private const val OFFERS = "com.vodafone.selfservis.feature.squad.growth.model.offerbox"

val hideHomePromotions = patch(PatchStrings.hideHomePromotions) {
    description(PatchStrings.hideHomePromotionsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionHome, HomeSettings.hideHomePromotions))

    execute {
        val setting = HomeSettings.hideHomePromotions
        returnNull(
            HOME_RESPONSE,
            "getStoryResponse", "getMccmMainPageOffer", "getProductCardsResponse", "getReminderBadgeResponse",
            setting = setting,
        )
        returnNull(FIXED_HOME_RESPONSE, "getOfferboxFixedPopup", setting = setting)
        returnNull(BUSINESS_HOME_RESPONSE, "getOfferBoxResponse", "getHomePageBanner", setting = setting)
        // Stories also come from Vodafone's own API.
        returnNull(
            "com.vodafone.selfservis.core.model.squad.growth.stories.GetCategorizedStoryResponse",
            "getCategoryList",
            setting = setting,
        )
        // The badge and the products have fallbacks that do not depend on the responses above.
        promotionViews.forEach { keepGone(it, setting) }
        // Without a result the app behaves as if there is no offer for this customer.
        returnNull("$OFFERS.GetMainPageOfferModel", "getResult", setting = setting)
        returnNull("$OFFERS.OfferBoxModel", "getOfferboxDisplaymodeJoined", setting = setting)

        // The list below the bill: devices, travel guide, "discover Vodafone" and campaigns.
        val list = homeBindingClass.fieldOfType(RECYCLER_VIEW)
        // The two cards next to the bill share a column, which the extension hides.
        val offerCard = klass(POSTPAID_BILL).fieldOfType("androidx.cardview.widget.CardView")
        val bill = methodOf(POSTPAID_BILL, "<init>")
        gate(setting) {
            homeBinding.after { Views.hide(thisObject.field(list)) }
            bill.after { Views.hideOfferColumn(thisObject.field(offerCard)) }
        }
        log.info("Home: ${homeBinding.descriptor} hides ${list.descriptor}.")
        log.info("Home: ${bill.descriptor} hides the column of ${offerCard.descriptor}.")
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
        val menuItems =
            methodOf(
                "com.vodafone.selfservis.core.model.squad.growth.profile.account.releatedmenu.ReleatedMenuItems",
                "getMenuItems",
            )
        gate(AdSettings.hideAccountPromotions) { menuItems.after { returnValue(Filters.accountTiles(result)) } }
        log.info("Account menu: ${menuItems.descriptor} leaves out Yanımda Premium and Puanlar Yanımda.")
    }
}

private const val TARIFF_MODEL = "com.vodafone.selfservis.feature.squad.shared.model.tariff"

val hideTariffBanner = patch(PatchStrings.hideTariffBanner) {
    description(PatchStrings.hideTariffBannerDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.hideTariffBanners))

    execute {
        val setting = AdSettings.hideTariffBanners
        // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
        returnNull("$TARIFF_MODEL.TariffAndBannerResponse", "getItems", setting = setting)
        returnNull("$TARIFF_MODEL.TariffAndPackagesComponentResponse", "getTariffAndPackagesComponent", setting = setting)
        returnNull("$TARIFF_MODEL.ContractBannerResponse", "getTariffAndPackagesDetailComponent", setting = setting)
        // Without a banner the page falls back to Happy campaigns. Only this page's list is
        // emptied, so the Happy pages keep working.
        val create = tariffPageState.method("<init>")
        gate(setting) { create.after { thisObject.set(loyaltyCampaigns, nullObject) } }
        log.info("Tariff page: ${create.descriptor} leaves ${loyaltyCampaigns.descriptor} empty.")
    }
}

private const val REMAINING_MODEL = "com.vodafone.selfservis.feature.squad.care.model.remaining"

val hideUsageBanner = patch(PatchStrings.hideUsageBanner) {
    description(PatchStrings.hideUsageBannerDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.hideUsageBanner))

    execute {
        // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
        returnNull("$REMAINING_MODEL.RemainingUsageBannerResponse", "getItems", setting = AdSettings.hideUsageBanner)
        returnNull(
            "$REMAINING_MODEL.RemainingUsageBannerComponentResponse",
            "getRemainingUsageBannerComponent",
            setting = AdSettings.hideUsageBanner,
        )
    }
}
