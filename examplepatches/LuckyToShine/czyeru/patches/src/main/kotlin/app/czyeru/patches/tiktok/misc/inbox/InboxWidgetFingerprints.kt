/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * The widget injector fingerprints follow hxreborn/hxreborn-tiktok-patches (GPL-3.0).
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.inbox

import app.morphe.patcher.Fingerprint

/**
 * TikTok builds each Inbox, Activity and New followers section from a widget whose
 * injector answers {@code enable()}. Returning false there keeps the section from being
 * built at all, which is upstream of the row hiding {@code InboxFilter} does once the
 * views exist. All of these class names are real, so they survive obfuscation.
 */
internal object ActivityRecommendUserWidgetEnableFingerprint : Fingerprint(
    definingClass = "/NotificationRecommendUserWidgetV2Injector;",
    name = "enable",
    returnType = "Z",
    parameters = emptyList(),
)

internal object NewFollowersRecommendUserWidgetEnableFingerprint : Fingerprint(
    definingClass = "/FollowerUserCardWidgetV2Injector;",
    name = "enable",
    returnType = "Z",
    parameters = emptyList(),
)

/** The skeleton shown while the suggestion cards load; hidden with the cards themselves. */
internal object NewFollowersRecommendUserSkeletonEnableFingerprint : Fingerprint(
    definingClass = "/FollowerUserCardLoadingWidgetV2Injector;",
    name = "enable",
    returnType = "Z",
    parameters = emptyList(),
)

internal object InboxRecommendUserWidgetEnableFingerprint : Fingerprint(
    definingClass = "/RecommendUserWidgetV2Injector;",
    name = "enable",
    returnType = "Z",
    parameters = emptyList(),
)

private const val NOTIFICATION_WIDGET_CONTAINER_DESCRIPTOR = "/NotificationWidgetContainer;"



