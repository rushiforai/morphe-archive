package com.nth.patches.lwpplus.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for LWP+ (com.lb.lwp_plus) premium unlock & ad removal.
 */

// 1. Matches MainActivity.onRequestedToRemoveAds(ut1) -> void
object LwpPlusMainActivityOnRemoveAdsFingerprint : Fingerprint(
    definingClass = "Lcom/lb/lwp_plus/activities/main/MainActivity;",
    name = "onRequestedToRemoveAds"
)

// 2. Matches AdFragment.X() -> boolean
object LwpPlusAdFragmentIsAdAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/lb/lwp_plus/activities/main/ad_fragment/AdFragment;",
    name = "X",
    returnType = "Z"
)

// 3. Matches BillingDataSource.c() -> void (queries purchases from BillingClient)
object LwpPlusBillingQueryPurchasesFingerprint : Fingerprint(
    definingClass = "Lcc0;",
    name = "c",
    returnType = "V"
)

// 4. Matches BillingDataSource.b(BillingResult, List, HashSet) -> void (processes Google Play purchase results)
object LwpPlusBillingProcessPurchasesFingerprint : Fingerprint(
    definingClass = "Lcc0;",
    name = "b",
    parameters = listOf(
        "Lcom/android/billingclient/api/BillingResult;",
        "Ljava/util/List;",
        "Ljava/util/HashSet;"
    ),
    returnType = "V"
)
