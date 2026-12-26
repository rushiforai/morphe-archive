package com.nth.patches.translator.premium

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching BillingStatus.b() which returns boolean premium/VIP status.
 */
object TranslatorBillingStatusIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/niven/translate/data/vo/billing/BillingStatus;",
    name = "b",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching BillingStatus.g() which checks for Pro+ subscription SKU ("pro_plus_next_monthly").
 */
object TranslatorBillingStatusIsProPlusFingerprint : Fingerprint(
    definingClass = "Lcom/niven/translate/data/vo/billing/BillingStatus;",
    name = "g",
    returnType = "Z",
    parameters = emptyList()
)
