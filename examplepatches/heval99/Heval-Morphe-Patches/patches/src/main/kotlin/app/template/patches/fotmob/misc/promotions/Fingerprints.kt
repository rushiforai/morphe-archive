package app.template.patches.fotmob.misc.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// The FotMob+ promo config model keeps its name.
internal const val PLUS_PROMO_CONFIG = "Lcom/fotmob/android/feature/billing/model/PlusPromoConfig;"

// The static reader that parses the "fotmobplus_promo" Remote Config value into a PlusPromoConfig
// (239: jnb.a()). Both callers null-check its result: the promo eligibility coroutine then answers
// false, and the RevenueCat experiment attribute is not set.
internal const val CARD_OFFER_APP_MESSAGE = "Lcom/fotmob/android/feature/appmessage/model/CardOfferAppMessage;"
internal const val NETWORK_RESULT = "Lcom/fotmob/android/network/model/NetworkResult;"

// The flow method that turns a CardOffer network result into a CardOfferAppMessage (242: n10.a):
// (NetworkResult, Continuation)Object, and the only method that constructs the kept-name
// CardOfferAppMessage from a CardOffer. Without a CardOffer it falls through to the stock fallback.
internal object CardOfferProducerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(NETWORK_RESULT, "L"),
    filters = listOf(
        methodCall(
            definingClass = CARD_OFFER_APP_MESSAGE,
            name = "<init>",
            parameters = listOf("Lcom/fotmob/models/CardOffer;"),
            returnType = "V",
        ),
    ),
)

// 243 inlined the 242 static PlusPromoConfig getter into its two callers; each reads the
// "fotmobplus_promo" value through the shared typed Remote Config reader and null-checks the cast:
//  - the RevenueCat attribute setter (243: billing.service.b.i()V), the only method that also names
//    "trial_popup_experiment_group";
//  - the promo eligibility coroutine (243: pk4.invokeSuspend), the only method that also logs
//    "Promo not enabled in config: %s" (null config -> that log and false).
internal object PlusPromoAttributeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf(
        string("fotmobplus_promo", StringComparisonType.EQUALS),
        string("trial_popup_experiment_group", StringComparisonType.EQUALS),
    ),
)

internal object PlusPromoEligibilityFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        string("fotmobplus_promo", StringComparisonType.EQUALS),
        string("Promo not enabled in config: %s", StringComparisonType.EQUALS),
    ),
)
