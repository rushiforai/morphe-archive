package com.nth.patches.locus.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints for Locus Map subscription domain models.
 */
object ActiveSubscriptionPlanFingerprint : Fingerprint(
    returnType = "Lcom/asamm/android/library/store/domain/model/product/SubscriptionPlan;",
    custom = { method, classDef ->
        classDef.type == "Lcom/asamm/android/library/store/domain/model/purchase/ActiveSubscriptionParams;" &&
            method.name == "getSubscriptionPlan"
    }
)

object ActiveSubscriptionStateFingerprint : Fingerprint(
    returnType = "Lcom/asamm/android/library/store/domain/model/purchase/SubscriptionState;",
    custom = { method, classDef ->
        classDef.type == "Lcom/asamm/android/library/store/domain/model/purchase/ActiveSubscriptionParams;" &&
            method.name == "getSubscriptionState"
    }
)

object SubscriptionEntitlementCheckFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("requestFreshUserDataOncePerStart(), no matching cached subs, one-shot refresh")
)
