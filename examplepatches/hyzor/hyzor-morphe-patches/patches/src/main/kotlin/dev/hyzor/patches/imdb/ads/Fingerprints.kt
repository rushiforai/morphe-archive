/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.ads

import app.morphe.patcher.Fingerprint
import dev.hyzor.patches.imdb.shared.Constants.AD_PARAMETERS_APP
import dev.hyzor.patches.imdb.shared.Constants.AMAZON_AD_INITTER
import dev.hyzor.patches.imdb.shared.Constants.APS_COORDINATOR
import dev.hyzor.patches.imdb.shared.Constants.BOXED_BOOLEAN
import dev.hyzor.patches.imdb.shared.Constants.CONSUMER_ADS_SERVICE
import dev.hyzor.patches.imdb.shared.Constants.FLOW
import dev.hyzor.patches.imdb.shared.Constants.IDENTIFIER
import dev.hyzor.patches.imdb.shared.Constants.IMDB_ADS_DATA_SERVICE
import dev.hyzor.patches.imdb.shared.Constants.INLINE_AD_LAYOUT
import dev.hyzor.patches.imdb.shared.Constants.JAVA_LIST
import dev.hyzor.patches.imdb.shared.Constants.JAVA_STRING

// IMDb keeps its own class and method names (com.imdb.*), so these anchors name them
// directly and fail the patch loudly if a future build renames one.

/**
 * `AmazonAdInitter.init()V` — the single ad-network init entry, called from
 * `ConsumerSpecificApplicationInitializer`. It starts Amazon Publisher Services
 * (`AdRegistration.getInstance`) and, through it, Google Mobile Ads (`MobileAds.initialize`).
 */
internal object AmazonAdInitterInitFingerprint : Fingerprint(
    definingClass = AMAZON_AD_INITTER,
    name = "init",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `AmazonPublisherServiceCoordinator.updateThirdPartyAdsEligibility(Boolean)V` —
 * the only writer of the `thirdPartyAdsEligible` field that gates the whole render path,
 * fed by the server's GraphQL `ThirdPartyAdsEligibilityQuery`. No-opping it pins the field
 * at its default `false`, so `getGoogleAdFlow` takes the app's own "ads not active" branch.
 */
internal object ThirdPartyAdsEligibilityFingerprint : Fingerprint(
    definingClass = APS_COORDINATOR,
    name = "updateThirdPartyAdsEligibility",
    returnType = "V",
    parameters = listOf(BOXED_BOOLEAN),
)

/**
 * `ConsumerIMDbAdsZukoDataService.displayAdsForApp(InlineAdLayout, String, String,
 * String, Identifier, List, String)Flow` — IMDb's own "Sponsored" banners come from the
 * GraphQL `DisplayAdsForApp` query. The IMDbPro service answers an empty flow, which every
 * page already handles as "no ads".
 */
internal object DisplayAdsForAppFingerprint : Fingerprint(
    definingClass = CONSUMER_ADS_SERVICE,
    name = "displayAdsForApp",
    returnType = FLOW,
    parameters = listOf(
        INLINE_AD_LAYOUT,
        JAVA_STRING,
        JAVA_STRING,
        JAVA_STRING,
        IDENTIFIER,
        JAVA_LIST,
        JAVA_STRING,
    ),
)

/**
 * `IMDbAdsDataService.videoPlayback(String, AdParametersApp, Z, Z, Z)Flow` — the video ad
 * request before a trailer. Its third argument, the first boolean, is `showPreroll`.
 */
internal object VideoPlaybackFingerprint : Fingerprint(
    definingClass = IMDB_ADS_DATA_SERVICE,
    name = "videoPlayback",
    returnType = FLOW,
    parameters = listOf(
        JAVA_STRING,
        AD_PARAMETERS_APP,
        "Z",
        "Z",
        "Z",
    ),
)
