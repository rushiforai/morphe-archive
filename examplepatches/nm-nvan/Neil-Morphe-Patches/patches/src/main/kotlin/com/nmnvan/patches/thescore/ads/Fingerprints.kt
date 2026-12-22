package com.nmnvan.patches.thescore.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

// Since 26.17.0 R8 replaces every class's SourceFile with an "r8-map-id-…" value and merges many
// classes, so these fingerprints rely only on strings, unobfuscated types and code shape.

// region Ad gateway.

/** Parameter types of ScoreAdWrapper.load(AdType, …, EventInfo, callback) after the AdType. */
internal val AD_WRAPPER_LOAD_PARAMETERS_AFTER_AD_TYPE = listOf(
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/util/Map;",
    "Lcom/thescore/repositories/data/EventInfo;",
)

/**
 * ScoreAdWrapper.load(AdType, String, String, String, Map, EventInfo, callback): the abstract
 * method of the interface every theScore ad (any type) is loaded through.
 */
internal fun Method.isAdWrapperLoad() =
    AccessFlags.ABSTRACT.isSet(accessFlags) &&
        returnType == "V" &&
        parameterTypes.size == AD_WRAPPER_LOAD_PARAMETERS_AFTER_AD_TYPE.size + 2 &&
        parameterTypes.subList(1, AD_WRAPPER_LOAD_PARAMETERS_AFTER_AD_TYPE.size + 1)
            .map { it.toString() } == AD_WRAPPER_LOAD_PARAMETERS_AFTER_AD_TYPE

/**
 * AdResult.AdFailed(code: Integer). Its toString() is "AdFailed(code=…)".
 */
internal object AdFailedResultToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("AdFailed(code="),
)

// endregion

// region Splash.

/**
 * AdStorageGateway.getSplashAd(): returns a SplashAd or null.
 * Picks the video or image splash depending on a remote flag.
 */
internal object GetSplashAdFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    strings = listOf(
        "location_region_code",
        "location_country",
        "com.thescore.animated_launch_screens",
    ),
)

// endregion

// region List ad slots.

/**
 * ListAdapter static initializer. Its `data` list is a Kotlin delegated property, so the class
 * keeps the property's name and getter signature as strings.
 */
internal object ListAdapterClassFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("data", "getData()Ljava/util/List;"),
    custom = { _, classDef -> classDef.superclass == "Landroidx/recyclerview/widget/RecyclerView\$Adapter;" }
)

/**
 * ListAdapter.setData(List<? extends AdapterItem>): the shared RecyclerView adapter that
 * every list screen (Scores, News, league lists, Scorecast) uses.
 */
internal object ListAdapterSetDataFingerprint : Fingerprint(
    classFingerprint = ListAdapterClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

// endregion

// region Ad type delegates (extra layer).

/**
 * AdManagerDelegate.loadAd(Context, AdParams, Continuation<Boolean>): Object. The base
 * implementation is just `return Boolean.FALSE`, the normal "no fill" result. Every ad type
 * delegate (masthead, big box, banner, sponsor, …) overrides it.
 */
internal object AdDelegateBaseLoadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE",
        ),
        opcode(Opcode.RETURN_OBJECT),
    ),
    custom = { method, classDef ->
        AccessFlags.ABSTRACT.isSet(classDef.accessFlags) &&
            method.implementation!!.instructions.count() == 2
    }
)

/**
 * DeferredAdLoader.load(MainActivity, AdParams.Page, Continuation<Boolean>): the abstract
 * method of the interface used to preload the masthead. Not present in 26.12.0.
 */
internal fun ClassDef.isDeferredAdLoader() =
    AccessFlags.INTERFACE.isSet(accessFlags) && methods.any { it.isDeferredAdLoad() }

internal fun Method.isDeferredAdLoad() =
    AccessFlags.ABSTRACT.isSet(accessFlags) &&
        returnType == "Ljava/lang/Object;" &&
        parameterTypes.size == 3 &&
        parameterTypes[0].toString() == "Lcom/thescore/base/ui/MainActivity;"

// endregion

// region Video pre-roll (extra layer).

/**
 * Builds the player's media item from the content url and an IMA ad tag Uri. With an ad tag
 * (not null) the video gets a pre-roll; without one it plays as a plain media item.
 * In 26.16.1 and older this is GoogleAdManager.buildMediaItem(contentUrl, adTagUri, muted);
 * in 26.17.0 it is inlined into ExoPlayerView.
 */
internal object VideoMediaItemFingerprint : Fingerprint(
    strings = listOf("vid_d", "vpmute"),
    custom = { method, _ -> method.parameterTypes.any { it.toString() == "Landroid/net/Uri;" } }
)

/**
 * GoogleAdManager.getVideoAdTagUrl(adUnit, EventInfo, Continuation): the IMA ad tag, or null.
 * 26.17.0 replaced it with a loader that returns Unit, which this deliberately does not match.
 */
internal object VideoAdTagFingerprint : Fingerprint(
    returnType = "Ljava/lang/Comparable;",
    parameters = listOf("Ljava/lang/String;", "Lcom/thescore/repositories/data/EventInfo;", "L"),
)

// endregion

// region Interstitials and Teads (extra layer).

/**
 * InterstitialAdManagerDelegate.canShow(Continuation<Boolean>): true once the frequency cap elapsed.
 */
internal object InterstitialCanShowFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    strings = listOf("interstitial_ad_last_shown_timestamp", "interstitial_ad_frequency_cap_ms"),
)

/**
 * TeadsAdManagerDelegate.loadAd(Configs, position, container, InReadAdPlacement, …, callback).
 */
internal object TeadsLoadAdFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/thescore/repositories/data/Configs;",
        "I",
        "Landroid/view/ViewGroup;",
        "Ltv/teads/sdk/InReadAdPlacement;",
        "I",
        "L",
    ),
)

// endregion
