package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these flags before the app's Application starts, so they stay
 * effective even when the app or its SDKs call the collection setters. The
 * Facebook flags disable automatic event logging and advertising-ID
 * collection while keeping Facebook Login auto-init intact.
 */
internal val tv360AnalyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_ssaid_collection_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            document.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
        }
    }
}

/**
 * TV360 routes its app events through `fr7` (Firebase Analytics plus the
 * CleverTap wrapper) and initializes CleverTap through `dm0`. `App.onCreate`
 * also calls CleverTapAPI.getDefaultInstance (`Lyl0;->f`) directly, so that
 * entry point is stubbed too; otherwise the SDK creates its session state and
 * sends its app-launched event even with the `dm0` wrappers disabled. Stubbing
 * those methods stops app event reporting at the source, while the manifest
 * flags above turn off Firebase and Facebook collection in their SDKs.
 */
@Suppress("unused")
val tv360DisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, CleverTap and Facebook event logging.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch, tv360AnalyticsManifestPatch)

    execute {
        // fr7: Firebase Analytics / CleverTap event wrappers.
        FirebaseAnalyticsPurchaseStartFingerprint.matchSingle().method.addInstructions(0, "return-void")
        FirebaseAnalyticsEventFingerprint.matchSingle().method.addInstructions(0, "return-void")
        FirebaseAnalyticsEventSuccessFingerprint.matchSingle().method.addInstructions(0, "return-void")
        FirebaseAnalyticsNamedEventFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // dm0: CleverTap entry points (getInstance, identify user, notify
        // preference listener).
        CleverTapGetInstanceFingerprint.matchSingle().method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn-object v0",
        )
        CleverTapIdentifyUserFingerprint.matchSingle().method.addInstructions(0, "return-void")
        CleverTapNotifyListenerFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // CleverTapAPI.getDefaultInstance called directly by App.onCreate.
        CleverTapDirectGetInstanceFingerprint.matchSingle().method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn-object v0",
        )
    }
}
