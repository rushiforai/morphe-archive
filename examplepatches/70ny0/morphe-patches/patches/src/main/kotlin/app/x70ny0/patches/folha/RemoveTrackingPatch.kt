package app.x70ny0.patches.folha

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method

private const val ANALYTICS_HELPER = "Lbr/com/folha/app/util/AnalyticsHelper;"
private const val GOOGLE_ANALYTICS = "Lcom/google/android/gms/analytics/GoogleAnalytics;"

// The app has two native trackers besides Firebase. AnalyticsHelper sends screen and event hits to
// legacy Universal Analytics, whose tracker is created in init, alongside its Firebase events, and
// the Facebook SDK auto-initialises from the manifest with app-event logging and advertiser-id
// collection on, though app code only references Facebook constants. This patch opts the Google
// Analytics instance out in init so no hit is dispatched, removes the three legacy Analytics
// service components, and removes the Facebook auto-init provider and its two collection flags so
// the SDK never initialises. Firebase is handled by the separate Firebase patch.
private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.gms.analytics.AnalyticsReceiver",
        "com.google.android.gms.analytics.AnalyticsService",
        "com.google.android.gms.analytics.AnalyticsJobService",
        "com.facebook.internal.FacebookInitProvider",
        "com.facebook.sdk.AutoLogAppEventsEnabled",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled",
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Opts the legacy Google Analytics tracker out so no screen or event hit is sent " +
        "and removes its service components, and stops the Facebook SDK from auto-initialising by " +
        "removing its init provider and its app-event logging and advertiser-id collection flags. " +
        "Firebase is handled by a separate patch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOLHA)

    dependsOn(trackingManifestPatch)

    execute {
        // AnalyticsHelper.init creates the GoogleAnalytics tracker. Call setAppOptOut(true) on the
        // GoogleAnalytics singleton first, so every later tracker.send is dropped by the SDK while
        // the tracker field is still assigned and no track method throws. init reassigns p0 with
        // its first instruction, so p0 (this) is free scratch here, and p1 (context) is untouched.
        method(ANALYTICS_HELPER, "init", "V", CONTEXT).addInstructions(
            0,
            "invoke-static { p1 }, $GOOGLE_ANALYTICS->getInstance($CONTEXT)$GOOGLE_ANALYTICS\n" +
                "move-result-object v0\n" +
                "const/4 p0, 0x1\n" +
                "invoke-virtual { v0, p0 }, $GOOGLE_ANALYTICS->setAppOptOut(Z)V",
        )
    }
}
