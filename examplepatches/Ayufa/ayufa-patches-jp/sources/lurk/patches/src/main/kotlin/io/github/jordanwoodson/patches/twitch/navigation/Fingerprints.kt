package io.github.jordanwoodson.patches.twitch.navigation

import app.morphe.patcher.Fingerprint

// The router every launch and link goes through: it stores the destination in the intent for the main
// screen, or sends a signed-out user to the login screen. A plain launch asks for the Default destination.
internal object DestinationRouterFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("destinationOrdinal", "intent_router"),
    custom = { method, _ -> method.parameterTypes.size == 3 && method.parameterTypes[1].toString() == "Landroid/os/Bundle;" },
)

// The React Native Home feed's mount props: DiscoveryFeedRNInitialPropsBuilder.buildFeedMountProps(isFromDeeplink,
// benchmarkRunId, benchmarkTrial, subfeedTab, subfeedSlug, subfeedContentType, clipSlug, seedClipSlug, pushReferral,
// discoverySurface, consumeFeedPreload). buildFeedMount and both $default bridges end here, so it sees every feed.
// Twitch keeps the class and method names; subfeedTab is matched against the wire values of
// TwitchRNFeedPageSubfeedTab ("following", "live", "clips").
internal object FeedInitialPropsFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/feed/DiscoveryFeedRNInitialPropsBuilder;",
    name = "buildFeedMountProps",
    returnType = "Ltv/twitch/android/feature/discovery/feed/rn/runtime/TwitchRNMountProps;",
    strings = listOf("discovery-feed"),
    custom = { method, _ ->
        method.parameterTypes.size == 11 && method.parameterTypes[0].toString() == "Z" &&
            (1..3).all { method.parameterTypes[it].toString() == "Ljava/lang/String;" }
    },
)

// The native Home feed's navigation destination (tablets get that Home; its toString names it
// DiscoveryFeedHome). Its constructor takes the page to open on, then showStoriesShelf, isFromDeeplink,
// isFromPushNotif, notificationId and clipSlug.
internal object NativeHomeDestinationFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("DiscoveryFeedHome(location=", ", isFromPushNotif="),
)
