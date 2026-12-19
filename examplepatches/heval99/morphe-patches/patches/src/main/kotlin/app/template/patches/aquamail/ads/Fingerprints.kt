package app.template.patches.aquamail.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// The promo classes are R8-renamed except PromoManager_Market (built by the Play flavour's
// promo factory) and AppExitAdActivity (a manifest activity), so the anchors are those kept
// classes, the unlocker package names and the LicenseManager API.

internal const val PROMO_MANAGER = "Lorg/kman/AquaMail/promo/PromoManager_Market;"
private const val APP_EXIT_AD_ACTIVITY = "Lorg/kman/AquaMail/promo/AppExitAdActivity"

// The free-user check every ad path ends in (i40.v0.h in 2.8.2): true unless an unlocker app is
// installed or a licence snapshot exists. Also used by non-ad code (config, upgrade promos), so
// it is only an anchor here, not a hook.
internal object FreeUserCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("org.kman.AquaMail.UnlockerMarket", "org.kman.AquaMail.UnlockerPayPro"),
)

// The exit ad's "show it now" check on AppExitAdActivity's companion (AppExitAdActivity$a.b in
// 2.8.2): an (Activity)Z that returns false for licensed users and otherwise asks the exit ad
// controller whether an ad is ready. Only the account list's back handling reaches it (plus a
// debug menu entry that shows the ad directly and is not in release builds).
internal object AppExitAdShouldShowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(definingClass = "Lorg/kman/AquaMail/data/LicenseManager;", name = "isLicensedVersion"),
    ),
    custom = { _, classDef -> classDef.type.startsWith("$APP_EXIT_AD_ACTIVITY\$") },
)
