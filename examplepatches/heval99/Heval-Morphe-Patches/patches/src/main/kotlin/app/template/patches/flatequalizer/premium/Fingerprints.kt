package app.template.patches.flatequalizer.premium

import app.morphe.patcher.Fingerprint

// Flat Equalizer bundles zipoapps PremiumHelper, R8-merged: class and method names rotate, so the
// anchor is the preference key and the method shape.

// PremiumHelper's local entitlement flag: the only ()Z among the methods that mention
// "has_active_purchase" (the others return Object or void). It reads the shared preference
// "premium_helper_data" and every premium gate in the app asks it.
internal object ActivePurchaseFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("has_active_purchase"),
)
