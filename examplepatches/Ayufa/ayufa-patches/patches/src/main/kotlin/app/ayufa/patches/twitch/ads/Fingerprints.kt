package app.ayufa.patches.twitch.ads

import app.ayufa.patches.twitch.shared.TWITCH_SETTINGS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.ClassDef

internal const val AD_EDGE_API = "Ltv/twitch/android/shared/ad/edge/api/AdEdgeApi;"
private const val RN_PLAYBACK_COMMANDS = "Lcom/twitchrn/player/PlaybackCommands;"
private const val RN_PLAYER_LISTENER_TARGET = "Lcom/twitchrn/player/PlayerListenerTarget;"

private fun isRnPlaybackSession(classDef: ClassDef) =
    classDef.interfaces.containsAll(listOf(RN_PLAYBACK_COMMANDS, RN_PLAYER_LISTENER_TARGET))

internal object PatchedServerUrlFingerprint : Fingerprint(
    definingClass = TWITCH_SETTINGS,
    name = "patchedServerUrl",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object FallbackRelayStubFingerprint : Fingerprint(
    definingClass = TWITCH_SETTINGS,
    name = "fallbackRelayPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object LivePlaylistUrlFingerprint : Fingerprint(
    returnType = "Landroid/net/Uri;",
    parameters = listOf("Ljava/lang/String;", "Ltv/twitch/android/models/AccessTokenResponse;", "L", "Z"),
    strings = listOf("api/v2/channel/hls/", "api/channel/hls/"),
)

internal object RnPlayerStreamUrlFingerprint : Fingerprint(
    name = "setStreamUrl",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    custom = { _, classDef -> isRnPlaybackSession(classDef) },
)

internal object RnPreloadFingerprint : Fingerprint(
    definingClass = "Lcom/twitchrn/player/PreloadHolder;",
    name = "preload",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.map { it.toString() }.take(3) ==
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z")
    },
)

internal object AdEdgeApiCreatorFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(string("https://edge.ads.twitch.tv/"), checkCast(AD_EDGE_API)),
)

internal object RnNetworkRequestFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/network/NetworkingModule;",
    name = "sendRequest",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "D",
        "Lcom/facebook/react/bridge/ReadableArray;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Ljava/lang/String;",
        "Z",
        "D",
        "Z",
    ),
)

internal object ClientAdEligibilityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("bypass_ad_eligibility", "skip_preroll", "decline_all_ads"),
)
