package com.nth.patches.phonewalls.premium

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for PhoneWalls - Stock Wallpapers (com.phonewalls.stockwallpapers).
 *
 * Root cause: The entire app (45+ call sites across 18+ classes including AdManager,
 * Brand Kit, FlipCardPicker, and Billing UI) reads directly from
 * SharedPreferences("BillingEntitlementPrefs", 0) checking "isPurchased" || "isSubscribed".
 * Only patching z30.m.t() left all direct readers and server sync writers unpatched.
 */

// 1. Root SharedPreferences("BillingEntitlementPrefs", 0) getter (t40.b0.a0)
internal object PhoneWallsBillingPrefsGetterFingerprint : Fingerprint(
    returnType = "Landroid/content/SharedPreferences;",
    parameters = emptyList(),
    strings = listOf("BillingEntitlementPrefs")
)

// 2. Root writer: Confirmed entitlement check (t40.b0.b0)
internal object PhoneWallsConfirmEntitlementFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Confirmed entitlement [", "isPurchased", "isSubscribed", "confirmed_active")
)

// 3. Root writer: Failure fallback that can revert entitlement to false (t40.b0.d0)
internal object PhoneWallsFallbackEntitlementFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Failure fallback [", "fallback_kept", "fallback_unavailable")
)

// 4. Root writer: Server/Firestore snapshot overwrite (t40.b0.e0)
internal object PhoneWallsApplySnapshotFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Applied entitlement snapshot [", "server_active", "server_inactive")
)

// 5. Root writer: Full entitlement reset / clear (t40.b0.i0)
internal object PhoneWallsClearEntitlementFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "isPurchased",
        "isSubscribed",
        "guest_lifetime_rejection_token",
        "lifetime_play_revoked_at"
    )
)

// 6. Root writer: Updates billing_last_known_premium flag (t40.b0.n1)
internal object PhoneWallsUpdateLastKnownPremiumFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("billing_last_known_premium", "billing_last_check_at", "billing_last_success_at")
)

// 7. Jahir Frames preferences manager pro check (z30.m.t)
internal object PhoneWallsIsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("BillingEntitlementPrefs", "isPurchased", "isSubscribed")
)

// 8. Wallpaper model getters (un-obfuscated data model)
internal object PhoneWallsWallpaperGetLockFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/Wallpaper;",
    name = "getLock",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList()
)

internal object PhoneWallsWallpaperGetWatchAdFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/Wallpaper;",
    name = "getWatch_ad",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList()
)

internal object PhoneWallsWallpaperGetDownloadableFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/Wallpaper;",
    name = "getDownloadable",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList()
)

// 9. DepthStyle model getters (un-obfuscated data model)
internal object PhoneWallsDepthStyleGetProFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/DepthStyle;",
    name = "getPro",
    returnType = "Z",
    parameters = emptyList()
)

internal object PhoneWallsDepthStyleGetFreeAccessFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/DepthStyle;",
    name = "getFreeAccess",
    returnType = "Z",
    parameters = emptyList()
)

internal object PhoneWallsDepthStyleGetWatchAdFingerprint : Fingerprint(
    definingClass = "Ldev/jahir/frames/data/models/DepthStyle;",
    name = "getWatchAd",
    returnType = "Z",
    parameters = emptyList()
)
