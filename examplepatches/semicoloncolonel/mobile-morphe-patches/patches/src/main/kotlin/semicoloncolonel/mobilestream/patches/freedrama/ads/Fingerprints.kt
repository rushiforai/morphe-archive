package semicoloncolonel.mobilestream.patches.freedrama.ads

import app.morphe.patcher.Fingerprint

// FreeDrama asks its server which ad units to show and parses the reply into two
// kept model classes (AdUnits, per screen; AdUnitIds, per episode). The ad
// orchestrator reads one unit-id getter per format and null-guards each (if-eqz):
// a null id is the app's own "no ad unit configured" path, so no ad is requested.
// Returning null from the forced-format getters below takes that path. The
// rewarded getters are left intact, so the opt-in "watch to earn coins" ads keep
// working and no paid content is unlocked.

private const val AD_UNITS = "Lcom/vlv/aravali/adsmanager/data/dto/AdUnits;"
private const val AD_UNIT_IDS = "Lcom/vlv/aravali/common/models/ads/AdUnitIds;"

private fun getter(classType: String, name: String) = Fingerprint(
    returnType = "Ljava/lang/String;",
    custom = { method, classDef -> classDef.type == classType && method.name == name },
)

internal val AdUnitsInterstitial = getter(AD_UNITS, "getInterstitialUnitId")
internal val AdUnitsSwipeableInterstitial = getter(AD_UNITS, "getSwipeableInterstitialUnitId")
internal val AdUnitsNative = getter(AD_UNITS, "getNativeUnitId")
internal val AdUnitsAppOpen = getter(AD_UNITS, "getAppOpenUnitId")
internal val AdUnitIdsInterstitial = getter(AD_UNIT_IDS, "getInterstitialUnitId")
internal val AdUnitIdsSwipeableInterstitial = getter(AD_UNIT_IDS, "getSwipeableInterstitialUnitId")
internal val AdUnitIdsNative = getter(AD_UNIT_IDS, "getNativeUnitId")
internal val AdUnitIdsHorizontalInterstitial = getter(AD_UNIT_IDS, "getHorizontalInterstitialUnitId")
