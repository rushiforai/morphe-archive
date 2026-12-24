package semicoloncolonel.mobilestream.patches.bookclubz.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.bookclubz.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Bookclubs 3.0.129 is a React Native (Hermes) app. Its analytics and tracking
// come from the bundled Java SDKs, which this patch covers:
//   Firebase Analytics (react-native-firebase): the manifest ships collection
//     enabled, with the advertising ID, the Android ID (SSAID), automatic
//     screen reporting, and the ad-personalization and storage signals all on.
//     The kill switches deactivate the SDK and turn off the ID and ad signals,
//     and the host blocklist drops its uploads to app-measurement.com.
//   Meta (Facebook) SDK: auto-logged app events and advertiser-id collection
//     are already off in the stock manifest; the kill switches keep them off,
//     and the blocklist drops the Meta pixel's connect.facebook.net calls.
//
// The app talks over OkHttp (React Native's networking) and the SDKs' own
// java.net calls, so the OkHttp, URL, and DNS layers all attach.
//
// Firebase Crashlytics (and its NDK) are present but ship with
// firebase_crashlytics_collection_enabled=false in the stock manifest, so
// crash reporting is already off and is left alone.
//
// Not touched: Google and Facebook sign-in, push notifications, and the app's
// own book-club content.

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Bookclubs analytics & tracking",
    description = "Stops the app's analytics and ad-measurement services. Sign-in and push alerts still work.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
        blockTrackersAtDns()
    }
}
