package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

/** The promotions of the home screen, by the response that holds them. */
internal val homePromotions =
    methodsOf(
        HOME_RESPONSE,
        "getStoryResponse", "getMccmMainPageOffer", "getProductCardsResponse", "getReminderBadgeResponse",
    ) +
        methodsOf(FIXED_HOME_RESPONSE, "getOfferboxFixedPopup") +
        methodsOf(BUSINESS_HOME_RESPONSE, "getOfferBoxResponse", "getHomePageBanner") +
        // Stories also come from Vodafone's own API.
        methodsOf("com.vodafone.selfservis.core.model.squad.growth.stories.GetCategorizedStoryResponse", "getCategoryList")

private const val OFFERS = "com.vodafone.selfservis.feature.squad.growth.model.offerbox"

internal val homeOffers =
    methodsOf("$OFFERS.GetMainPageOfferModel", "getResult") +
        methodsOf("$OFFERS.OfferBoxModel", "getOfferboxDisplaymodeJoined")

/** Views that only ever hold a promotion, and are only used on the home screen. */
internal val promotionViews =
    listOf(
        "com.vodafone.selfservis.core.ui.growth.common.homepageofferbox.MainPageOfferBoxDialog",
        "com.vodafone.selfservis.core.ui.components.reminderBadge.ReminderBadge",
        "com.vodafone.selfservis.feature.squad.growth.ui.marketPlace.VfMallMarketplaceCustomView",
    )

/** Constructor of the view binding of the home screen, the only class that holds both the bill and the tiles. */
internal val homeBinding =
    method("homeBinding") {
        name("<init>")
        hasParam(POSTPAID_BILL)
        hasParam(SUPER_APP_CATEGORIES)
    }

/** The list below the bill: devices, travel guide, "discover Vodafone" and campaigns. */
internal val homePromotionList =
    classTarget("homeBindingClass") { homeBinding.method.classDef }
        .fieldOfType("androidx.recyclerview.widget.RecyclerView")

/** One of the two small cards next to the bill, which share a column. */
internal val offerCard = klass(POSTPAID_BILL).fieldOfType("androidx.cardview.widget.CardView")

/** The tiles at the top of the account menu. */
internal val accountTiles =
    methodOf(
        "com.vodafone.selfservis.core.model.squad.growth.profile.account.releatedmenu.ReleatedMenuItems",
        "getMenuItems",
    )

private const val TARIFF_MODEL = "com.vodafone.selfservis.feature.squad.shared.model.tariff"

/** The banners come from Vodafone's own API and, aimed at the customer, from Tealium. */
internal val tariffBanners =
    methodsOf("$TARIFF_MODEL.TariffAndBannerResponse", "getItems") +
        methodsOf("$TARIFF_MODEL.TariffAndPackagesComponentResponse", "getTariffAndPackagesComponent") +
        methodsOf("$TARIFF_MODEL.ContractBannerResponse", "getTariffAndPackagesDetailComponent")

private const val REMAINING_MODEL = "com.vodafone.selfservis.feature.squad.care.model.remaining"

/** Also from both. */
internal val usageBanners =
    methodsOf("$REMAINING_MODEL.RemainingUsageBannerResponse", "getItems") +
        methodsOf("$REMAINING_MODEL.RemainingUsageBannerComponentResponse", "getRemainingUsageBannerComponent")

/** The state of the "Tarifem ve Paketlerim" page. */
private val tariffPageState =
    classTarget("tariffPageState") {
        method("tariffPageToString") { stringsStartingWith("TariffMainUIState(tariff=") }.method.classDef
    }

internal val createTariffPageState = tariffPageState.method("<init>")

/** The lists that the page shows. Their names are obfuscated, but not the classes of what they hold. */
internal val tariffPageLists get() = tariffPageState.classDef.instanceFields.filter { it.fieldType == descriptor(LIST) }

/** A campaign of Vodafone Happy, which the extension recognizes. */
internal val loyaltyCampaign = klass("com.vodafone.selfservis.feature.squad.shared.model.loyalty.LoyaltyCampaign")
