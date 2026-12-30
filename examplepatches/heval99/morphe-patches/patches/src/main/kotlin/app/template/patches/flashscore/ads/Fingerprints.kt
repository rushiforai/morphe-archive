package app.template.patches.flashscore.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// AdvertZone is the app's ad slot view (kept: it is inflated from layouts; it moved from
// eu/livesport/core/ui/adverts to eu/livesport/ads in 26.12.1, so the package is not pinned). Its
// single load entry point picks the provider for the slot (Google, the "revive" bookmaker WebView
// banners, ...) and is the only method that throws "Unsupported ad provider: ". That is the head of
// a concatenated message, so it is matched by prefix: patcher 2.0 compares raw `strings` with the
// whole constant.
internal object AdvertZoneLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Unsupported ad provider: ", StringComparisonType.STARTS_WITH)),
)

// Meta Audience Network's manifest-declared ContentProvider (kept: it is a library component named
// in the manifest; new in 26.12.1). Its onCreate() starts the SDK's dynamic loader at process
// start, before any ad is requested. Matched by its own class name and method.
internal object MetaAudienceNetworkProviderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

// The video player's media item (R8-renamed, com.zentity.ottplayer.b in 26.10.2): stream URLs,
// DRM data and the VMAP ad response. Found through its data-class toString(). The field label is
// a concatenation piece, so it is matched with CONTAINS, as patcher 1.8.0 matched raw `strings`
// (patcher 2.0 compares raw `strings` with the whole constant).
internal object VideoMediaToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(", vmapResponse=", StringComparisonType.CONTAINS)),
)

// The app's interstitial manager (R8-renamed, neb in 26.11.4). Its constructor opens the display
// counter preferences under these two keys, which nothing else uses.
internal object InterstitialManagerConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("ads_interstitial_display_date", "ads_interstitial_display_count"),
)

// Its constructor (streams, drm, vmapResponse). The player only creates the IMA ads loader when
// vmapResponse is non-null, so a null VMAP means no pre-roll or mid-roll is ever requested.
internal object VideoMediaConstructorFingerprint : Fingerprint(
    classFingerprint = VideoMediaToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/ArrayList;",
        "Lcom/zentity/ottplayer/MediaProvider\$DrmData;",
        "Ljava/lang/String;",
    ),
)

// The state of the "Upgrade to Flashscore+ / Remove banner ads" row on the Settings screen (HIDDEN,
// SUBSCRIBE or MANAGE; R8-renamed, wvn in 26.12.2). Enum names survive R8, and no other class's
// static initialiser names all three.
internal object UpgradeOfferStateFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("HIDDEN", "SUBSCRIBE", "MANAGE"),
)
