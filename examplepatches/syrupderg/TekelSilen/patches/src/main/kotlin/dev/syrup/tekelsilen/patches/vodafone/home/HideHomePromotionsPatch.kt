package dev.syrup.tekelsilen.patches.vodafone.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.BUSINESS_HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.FIXED_HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturn
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.fieldOfType
import dev.syrup.tekelsilen.patches.vodafone.shared.ifOn
import dev.syrup.tekelsilen.patches.vodafone.shared.keepGone
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch
import dev.syrup.tekelsilen.patches.vodafone.shared.returnNull

private const val STORIES_RESPONSE =
    "Lcom/vodafone/selfservis/core/model/squad/growth/stories/GetCategorizedStoryResponse;"

/** Views that only ever hold a promotion, and are only used on the home screen. */
private val promotionViews =
    listOf(
        "Lcom/vodafone/selfservis/core/ui/growth/common/homepageofferbox/MainPageOfferBoxDialog;",
        "Lcom/vodafone/selfservis/core/ui/components/reminderBadge/ReminderBadge;",
        "Lcom/vodafone/selfservis/feature/squad/growth/ui/marketPlace/VfMallMarketplaceCustomView;",
    )

private const val HOME_OFFER =
    "Lcom/vodafone/selfservis/feature/squad/growth/model/offerbox/GetMainPageOfferModel;"
private const val HOME_OFFER_BOX =
    "Lcom/vodafone/selfservis/feature/squad/growth/model/offerbox/OfferBoxModel;"
internal const val POSTPAID_BILL =
    "Lcom/vodafone/selfservis/core/ui/growth/postpaid/lastinvoicelarge/LastInvoiceLargeComponent;"

/** Constructor of the view binding of the home screen. */
internal object HomeBindingFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.name == "<init>" &&
            method.parameterTypes.map { it.toString() }.containsAll(
                listOf(POSTPAID_BILL, SUPER_APP_CATEGORIES, "Landroidx/recyclerview/widget/RecyclerView;"),
            )
    },
)

private const val SWITCH = "hide_home_promotions"

@Suppress("unused")
val hideHomePromotionsPatch =
    patch(
        name = "Hide home promotions",
        description = "Hides the offer banner, stories, shop products, the cards next to the bill, the floating " +
            "campaign badge and all promotional sections below the bill on the home screen.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch(SWITCH)

            listOf(
                "getStoryResponse",
                "getMccmMainPageOffer",
                "getProductCardsResponse",
                "getReminderBadgeResponse",
            ).forEach { returnNull(HOME_RESPONSE, it, SWITCH) }

            returnNull(FIXED_HOME_RESPONSE, "getOfferboxFixedPopup", SWITCH)

            returnNull(BUSINESS_HOME_RESPONSE, "getOfferBoxResponse", SWITCH)
            returnNull(BUSINESS_HOME_RESPONSE, "getHomePageBanner", SWITCH)

            // Stories also come from Vodafone's own API.
            returnNull(STORIES_RESPONSE, "getCategoryList", SWITCH)

            // The badge and the products have fallbacks that do not depend on the responses above.
            promotionViews.forEach { keepGone(it, SWITCH) }

            // Without a result the app behaves as if there is no offer for this customer.
            returnNull(HOME_OFFER, "getResult", SWITCH)
            returnNull(HOME_OFFER_BOX, "getOfferboxDisplaymodeJoined", SWITCH)

            // The list below the bill: devices, travel guide, "discover Vodafone" and campaigns.
            HomeBindingFingerprint.let {
                val list = it.classDef.fieldOfType("Landroidx/recyclerview/widget/RecyclerView;")
                it.method.addInstructionsBeforeReturn(
                    ifOn(
                        SWITCH,
                        """
                            iget-object v0, p0, $list
                            const/16 p1, 0x8
                            invoke-virtual { v0, p1 }, Landroid/view/View;->setVisibility(I)V
                    """,
                    ),
                )
            }

            // The two cards next to the bill share a column. Without a fixed sum of weights,
            // the bill shares the row with whatever is still visible next to it.
            val bill = mutableClassDefBy(POSTPAID_BILL)
            val offerCard = bill.fieldOfType("Landroidx/cardview/widget/CardView;")
            bill.methods.single { it.name == "<init>" }.addInstructionsBeforeReturn(
                ifOn(
                    SWITCH,
                    """
                        iget-object v0, p0, $offerCard
                        invoke-virtual { v0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                        move-result-object v0
                        check-cast v0, Landroid/view/View;
                        const/16 p1, 0x8
                        invoke-virtual { v0, p1 }, Landroid/view/View;->setVisibility(I)V
                        invoke-virtual { v0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                        move-result-object v0
                        check-cast v0, Landroid/widget/LinearLayout;
                        const/4 p1, 0x0
                        invoke-virtual { v0, p1 }, Landroid/widget/LinearLayout;->setWeightSum(F)V
                """,
                ),
            )
        }
    }
