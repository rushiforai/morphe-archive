package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Filters

// Home screen

private const val RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView"

/** Views that only ever hold a promotion, and are only used on the home screen. */
private val promotionViews =
    listOf(
        "com.vodafone.selfservis.core.ui.growth.common.homepageofferbox.MainPageOfferBoxDialog",
        "com.vodafone.selfservis.core.ui.components.reminderBadge.ReminderBadge",
        "com.vodafone.selfservis.feature.squad.growth.ui.marketPlace.VfMallMarketplaceCustomView",
    )

/** Constructor of the view binding of the home screen. */
private val homeBinding =
    method("homeBinding") {
        hasParam(POSTPAID_BILL)
        hasParam(SUPER_APP_CATEGORIES)
        hasParam(RECYCLER_VIEW)
        custom { name == "<init>" }
    }

private val homeBindingClass = classTarget("homeBindingClass") { homeBinding.method.classDef }

val hideHomePromotions = patch(PatchStrings.hideHomePromotions) {
    description(PatchStrings.hideHomePromotionsDescription)
    compatibleWith(VODAFONE)

    execute {
        val switch = "hide_home_promotions"
        offerSwitch(switch)
        returnNull(
            HOME_RESPONSE,
            "getStoryResponse", "getMccmMainPageOffer", "getProductCardsResponse", "getReminderBadgeResponse",
            switch = switch,
        )
        returnNull(FIXED_HOME_RESPONSE, "getOfferboxFixedPopup", switch = switch)
        returnNull(BUSINESS_HOME_RESPONSE, "getOfferBoxResponse", "getHomePageBanner", switch = switch)
        // Stories also come from Vodafone's own API.
        returnNull(
            "com.vodafone.selfservis.core.model.squad.growth.stories.GetCategorizedStoryResponse",
            "getCategoryList",
            switch = switch,
        )
        // The badge and the products have fallbacks that do not depend on the responses above.
        promotionViews.forEach { keepGone(it, switch) }
        // Without a result the app behaves as if there is no offer for this customer.
        val offers = "com.vodafone.selfservis.feature.squad.growth.model.offerbox"
        returnNull("$offers.GetMainPageOfferModel", "getResult", switch = switch)
        returnNull("$offers.OfferBoxModel", "getOfferboxDisplaymodeJoined", switch = switch)

        // The list below the bill: devices, travel guide, "discover Vodafone" and campaigns.
        val list = homeBindingClass.fieldOfType(RECYCLER_VIEW)
        homeBinding.after { whenOn(switch) { thisObject.field(list).hide(this) } }

        // The two cards next to the bill share a column. Without a fixed sum of weights,
        // the bill shares the row with whatever is still visible next to it.
        val offerCard = klass(POSTPAID_BILL).fieldOfType("androidx.cardview.widget.CardView")
        methodOf(POSTPAID_BILL, "<init>").after {
            whenOn(switch) {
                val column = thisObject.field(offerCard)
                    .callVirtual(VIEW, "getParent", "()Landroid/view/ViewParent;").cast(VIEW)
                column.hide(this)
                column.callVirtual(VIEW, "getParent", "()Landroid/view/ViewParent;").cast("android.widget.LinearLayout")
                    .callVirtual("android.widget.LinearLayout", "setWeightSum", "(F)V", float(0f))
            }
        }
    }
}

val hideCategoryTiles = patch(PatchStrings.hideCategoryTiles) {
    description(PatchStrings.hideCategoryTilesDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_categories")
        keepGone(SUPER_APP_CATEGORIES, "hide_categories")
    }
}

// Other pages

val hideAccountPromotions = patch(PatchStrings.hideAccountPromotions) {
    description(PatchStrings.hideAccountPromotionsDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_account_promotions")
        methodOf(
            "com.vodafone.selfservis.core.model.squad.growth.profile.account.releatedmenu.ReleatedMenuItems",
            "getMenuItems",
        ).after { returnValue(Filters.accountTiles(result)) }
    }
}

/** The state of the "Tarifem ve Paketlerim" page. */
private val tariffPageToString =
    method("tariffPageToString") {
        stringsStartingWith("TariffMainUIState(tariff=")
        returns(Type.String)
        params()
    }

private val tariffPageState = classTarget("tariffPageState") { tariffPageToString.method.classDef }

val hideTariffBanner = patch(PatchStrings.hideTariffBanner) {
    description(PatchStrings.hideTariffBannerDescription)
    compatibleWith(VODAFONE)

    execute {
        val switch = "hide_tariff_banners"
        offerSwitch(switch)
        // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
        val model = "com.vodafone.selfservis.feature.squad.shared.model.tariff"
        returnNull("$model.TariffAndBannerResponse", "getItems", switch = switch)
        returnNull("$model.TariffAndPackagesComponentResponse", "getTariffAndPackagesComponent", switch = switch)
        returnNull("$model.ContractBannerResponse", "getTariffAndPackagesDetailComponent", switch = switch)
        // Without a banner the page falls back to Happy campaigns. Only this page's list is
        // emptied (the parameter before the two banners), so the Happy pages keep working.
        val create = tariffPageState.method("<init>")
        check(create.method.parameterTypes[9] == "Ljava/util/List;") { "Unexpected state of the tariff page" }
        create.before { whenOn(switch) { param(9).assign(nullObject) } }
    }
}

val hideUsageBanner = patch(PatchStrings.hideUsageBanner) {
    description(PatchStrings.hideUsageBannerDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_usage_banner")
        // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
        val model = "com.vodafone.selfservis.feature.squad.care.model.remaining"
        returnNull("$model.RemainingUsageBannerResponse", "getItems", switch = "hide_usage_banner")
        returnNull(
            "$model.RemainingUsageBannerComponentResponse",
            "getRemainingUsageBannerComponent",
            switch = "hide_usage_banner",
        )
    }
}
