package com.nth.patches.nodemotion.membership

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for NodeMotion (com.shallwaystudio.nodemotion).
 */
internal object NodeMotionPurchasesJsonFingerprint : Fingerprint(
    definingClass = "Lcom/shallwaystudio/nodemotion/play/LumistrPlayBilling;",
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Lcom/android/billingclient/api/BillingResult;",
        "Ljava/util/List;"
    ),
    strings = listOf("purchases json")
)
