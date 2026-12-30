package app.gngpatch.patches.oqee.ads

import app.morphe.patcher.Fingerprint

private const val MODEL_PACKAGE = "Lnet/oqee/core/repository/model"

/** Ads of a `playback_infos` response. Its payload is the VMAP document given to the Google IMA SDK. */
internal object PlaybackInfoGetAdsInfoFingerprint : Fingerprint(
    definingClass = "$MODEL_PACKAGE/PlaybackInfo;",
    name = "getAdsInfo",
    returnType = "$MODEL_PACKAGE/AdsInfo;",
    parameters = listOf(),
)

/** Ad videos of a `playback_infos` response that are played before the content, without the IMA SDK. */
internal object PlaybackInfoGetPreAdsFingerprint : Fingerprint(
    definingClass = "$MODEL_PACKAGE/PlaybackInfo;",
    name = "getPreAds",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

internal object HomeAdResponseGetAdsFingerprint : Fingerprint(
    definingClass = "$MODEL_PACKAGE/HomeAdResponse;",
    name = "getAds",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)
