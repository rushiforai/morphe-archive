package at.libmatti.morphe.patches.timetree

import app.morphe.patcher.Fingerprint

object TimeTreePremiumCheckFingerprints : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("is_premium_enabled"),
)

// Subscription state class: identified by its unique plan SKU string and by
// exposing exactly two no-argument boolean status checks (active + purchased).
object TimeTreePremiumStateClassFingerprint : Fingerprint(
    strings = listOf("develop_plus_monthly"),
    custom = { _, classDef ->
        classDef.methods.count { it.returnType == "Z" && it.parameterTypes.isEmpty() } == 2
    },
)

object TimeTreeSubscriptionStatusFingerprint : Fingerprint(
    classFingerprint = TimeTreePremiumStateClassFingerprint,
    returnType = "Z",
    parameters = emptyList(),
)

// Billing class: identified by the unique dummy offer ids of its DEBUG fallback.
object TimeTreeBillingClassFingerprint : Fingerprint(
    strings = listOf("dummy_offer_id"),
)

object TimeTreeBillingProductsFingerprint : Fingerprint(
    strings = listOf("dummy_offer_id"),
)

object TimeTreeBillingPurchasesFingerprint : Fingerprint(
    classFingerprint = TimeTreeBillingClassFingerprint,
    returnType = "Ljava/io/Serializable;",
)

object TimeTreeApplicationClinitFingerprint : Fingerprint(
    definingClass = "Ltimetree/application/TimeTreeApplication;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

object TimeTreeApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Ltimetree/application/TimeTreeApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)
