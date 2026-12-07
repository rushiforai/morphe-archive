package app.surfline.patches.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches Surfline's `EntitlementsManager.hasAdFreeCamAccess(Context)` method
 * (obfuscated by R8 as `Lw53;->h(Lw4;)Z` in v13.3.2).
 *
 * Matched via unobfuscated log strings so it survives R8 renaming across app updates.
 */
internal object AdFreeCamAccessFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    strings = listOf(
        "EntitlementsManager",
        "AdFreeCamAccess result=%s",
    ),
)

/**
 * Matches Surfline's `EntitlementsManager.hasFeatureAccess(Feature, Context)` method
 * (obfuscated by R8 as `Lw53;->g(Lu53;Lw4;)Z` in v13.3.2).
 *
 * Used to disable client-side ad placements (`HOME_SUPERHEADER_AD`, `HOME_BANNER_AD`,
 * `BRAND_PARTNERS_FOOTER`) and client-side cam/content paywall prompts without spoofing
 * server-validated Premium tiers (which would break 5-day forecasts).
 */
internal object FeatureAccessFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    strings = listOf(
        "EntitlementsManager",
        "FeatureAccess.PAYWALL feature=%s baseEntitlement=%s remotePermission=%s context=%s",
        "FeatureAccess.ON feature=%s baseEntitlement=%s remotePermission=%s context=%s",
    ),
)
