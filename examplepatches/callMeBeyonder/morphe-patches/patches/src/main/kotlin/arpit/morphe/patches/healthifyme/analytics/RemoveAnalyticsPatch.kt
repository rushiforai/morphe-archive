package arpit.morphe.patches.healthifyme.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.healthifyme.shared.Constants.COMPATIBILITY_HEALTHIFYME

/**
 * Disables the app's analytics and tracking SDKs, including the direct AppsFlyer calls
 * that bypass the app wrappers.
 *
 * Firebase Analytics is stopped at the app wrapper (`enabled()`), and automatic
 * collection is disabled by forcing `FirebaseAnalytics.setAnalyticsCollectionEnabled`
 * to `false` even when the app asks for `true`. Firebase Messaging and other Firebase
 * components are untouched.
 *
 * CleverTap is stopped before initialisation by default: the SDK bootstrap and lifecycle
 * callbacks are no-ops, the single event funnel plus profile/login/location/FCM-token
 * uploads return early, and push rendering returns before it can dereference the
 * uninitialised SDK. This means CleverTap push/in-app campaigns no longer initialise;
 * ordinary FCM/backend notifications are unaffected. With the `keepCleverTapCampaigns`
 * option, the init/identity/location/lifecycle/push path stays stock so CleverTap
 * push/in-app campaigns work while the event funnel is still disabled.
 *
 * AppsFlyer install attribution is stopped at both the AndroidX initializer and the
 * direct `start` call in `AppLaunchLibsHandler`, the app wrapper's event/property
 * methods are disabled, and the remaining direct calls are no-oped: the property setters
 * in `BaseKotlinActivity` and the UID upload in `UserAttributeUtil`.
 *
 * Facebook app-event reporting is disabled through the app wrapper, and the SDK's own
 * automatic app events and advertiser-ID collection are forced off. The Facebook SDK
 * itself is left initialised because it also backs Facebook login. Crash reporting
 * (Crashlytics/Sentry), Branch deep links, and first-party HME analytics
 * (`analytics.healthifyme.com`) are intentionally left intact; the `blockHmeAnalytics`
 * option additionally turns HME's own uploads off.
 */
@Suppress("unused")
val removeAnalyticsPatch = bytecodePatch(
    name = "Remove analytics",
    description = "Stops Firebase Analytics and CleverTap event reporting, AppsFlyer " +
        "attribution and property/UID collection, and Facebook automatic app " +
        "events/advertiser-ID collection. CleverTap push/in-app initialisation is disabled " +
        "by default (an option keeps CleverTap campaigns with events still off); first-party " +
        "HME analytics is optionally blocked. Crash reporting and Branch deep links are kept.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTHIFYME)

    val keepCleverTapCampaigns by booleanOption(
        key = "keepCleverTapCampaigns",
        default = false,
        title = "Keep CleverTap push/in-app campaigns",
        description = "Initialises CleverTap and keeps login/profile, location, FCM token, " +
            "lifecycle callbacks and push rendering so CleverTap push/in-app campaigns work, " +
            "while still disabling the CleverTap event funnel. Note: CleverTap then still " +
            "receives identity/profile data, location and device token.",
    )

    val blockHmeAnalytics by booleanOption(
        key = "blockHmeAnalytics",
        default = false,
        title = "Block first-party HME analytics",
        description = "Also disables the app's own analytics uploads to analytics.healthifyme.com " +
            "by forcing the hme_analytics_enabled preference check off. Off by default to keep " +
            "existing behaviour.",
    )

    execute {
        val keepCampaigns = keepCleverTapCampaigns ?: false
        val blockHme = blockHmeAnalytics ?: false
        // Firebase Analytics wrapper — all event/profile-property calls are gated here.
        FirebaseAnalyticsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Firebase Analytics automatic collection — force every enable/disable call to
        // disable collection, including the startup call that passes `true`.
        FirebaseAnalyticsCollectionFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x0
            """,
        )

        // CleverTap — the event funnel is always disabled.
        CleverTapSendEventWithMapFingerprint.method.addInstructions(0, "return-void")

        // CleverTap — by default also no-op identity/location/FCM uploads, lifecycle
        // auto-tracking, SDK bootstrap and push rendering.
        if (!keepCampaigns) {
            CleverTapOnUserLoginFingerprint.method.addInstructions(0, "return-void")
            CleverTapPushProfileFingerprint.method.addInstructions(0, "return-void")
            CleverTapSendLocationFingerprint.method.addInstructions(0, "return-void")
            CleverTapPushFcmFingerprint.method.addInstructions(0, "return-void")
            CleverTapInitFingerprint.method.addInstructions(0, "return-void")
            CleverTapRegisterLifecycleFingerprint.method.addInstructions(0, "return-void")
            CleverTapCreateNotificationFingerprint.method.addInstructions(0, "return-void")
        }

        // AppsFlyer — both initialisation paths and the direct tracking start.
        AppsFlyerInitializerFingerprint.method.addInstructions(0, "return-void")
        AppLaunchAppsFlyerStartFingerprint.method.addInstructions(0, "return-void")
        AppsFlyerAnalyticsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        AppsFlyerSetPropertiesFingerprint.method.addInstructions(0, "return-void")

        // AppsFlyer — direct SDK calls bypassing the AFUtils wrapper: property setters in
        // BaseKotlinActivity and the AppsFlyer UID upload in UserAttributeUtil.
        AppsFlyerActivityPropertyFingerprint.method.addInstructions(0, "return-void")
        AppsFlyerUidUploadFingerprint.method.addInstructions(0, "return-void")

        // Facebook app events. The SDK stays initialised for Facebook login, but its
        // explicit events, automatic lifecycle events and advertiser-ID collection are
        // all forced off.
        FacebookAnalyticsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        FacebookAutoLogAppEventsFingerprint.method.addInstructions(0, "const/4 p0, 0x0")
        FacebookAdvertiserIdCollectionFingerprint.method.addInstructions(0, "const/4 p0, 0x0")

        // First-party HME analytics (analytics.healthifyme.com) — optional kill switch.
        if (blockHme) {
            HmeAnalyticsEnabledFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
    }
}
