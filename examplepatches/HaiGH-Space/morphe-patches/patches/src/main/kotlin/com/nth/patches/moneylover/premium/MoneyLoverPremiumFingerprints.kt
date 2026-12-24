package com.nth.patches.moneylover.premium

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Money Lover (com.bookmark.money) Premium unlock.
 * Fully dynamic string-anchored fingerprints without hardcoded obfuscated class or method names.
 */

/**
 * Fingerprint matching root subscription check method (preference.a.l0()).
 * Unlocks Premium and No-Ads across the entire app dynamically.
 * Anchored by unique strings: "app_pref.SUBSCRIPTION_EXPIRE_DATE", "KEY_PURCHASE_TYPE", and "subs".
 */
object MoneyLoverIsSubscriptionActiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("app_pref.SUBSCRIPTION_EXPIRE_DATE", "KEY_PURCHASE_TYPE", "subs")
)

/**
 * Fingerprint matching linked wallet subscription check method (preference.a.e0()).
 * Unlocks Linked Wallet (bank sync) features dynamically.
 * Anchored by unique string: "app_pref.SUBSCRIPTION_LINK_WALLET_EXPIRE_DATE".
 */
object MoneyLoverIsSubscriptionLinkWalletActiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("app_pref.SUBSCRIPTION_LINK_WALLET_EXPIRE_DATE")
)

/**
 * Fingerprint matching BP feature expiration check method (preference.a.b0()).
 * Unlocks BP (Business/Budget Plan) features dynamically.
 * Anchored by unique string: "KEY_BP_EXPIRE".
 */
object MoneyLoverIsBpActiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("KEY_BP_EXPIRE")
)
