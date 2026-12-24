package app.x70ny0.patches.expresso

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.APPLICATION
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp

private const val ONE_SIGNAL_MODULE = "Lcom/geektime/rnonesignalandroid/RNOneSignal;"
private const val AUDIENCE_EVENT = "Lcom/gemius/sdk/audience/AudienceEvent;"
private const val ACRA = "Lorg/acra/ACRA;"

private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "com.onesignal.FCMBroadcastReceiver",
        "com.onesignal.HmsMessageServiceOneSignal",
        "com.onesignal.NotificationOpenedActivityHMS",
        "com.onesignal.FCMIntentService",
        "com.onesignal.FCMIntentJobService",
        "com.onesignal.SyncService",
        "com.onesignal.SyncJobService",
        "com.onesignal.PermissionsActivity",
        "com.onesignal.NotificationDismissReceiver",
        "com.onesignal.BootUpReceiver",
        "com.onesignal.UpgradeReceiver",
        "com.onesignal.NotificationOpenedReceiver",
        "com.onesignal.NotificationOpenedReceiverAndroid22AndOlder",
        "com.facebook.internal.FacebookInitProvider",
        "com.facebook.CurrentAccessTokenExpirationBroadcastReceiver",
        "com.facebook.AuthenticationTokenManager\$CurrentAuthenticationTokenChangedBroadcastReceiver",
        "org.acra.sender.LegacySenderService",
        "org.acra.sender.JobSenderService",
        "org.acra.attachment.AcraContentProvider",
    ),
    addMetaData = mapOf(
        "com.facebook.sdk.AutoInitEnabled" to false,
        "com.facebook.sdk.AutoLogAppEventsEnabled" to false,
        "com.facebook.sdk.AdvertiserIDCollectionEnabled" to false,
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Stops OneSignal, Gemius audience measurement, the Facebook SDK's event " +
        "logging and ACRA crash reporting from starting, and removes their components.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXPRESSO)

    dependsOn(trackingManifestPatch)

    execute {
        // OneSignal. j4.g1 is the SDK's context initialisation (obfuscated, pinned to 7.0.4).
        noOp(ONE_SIGNAL_MODULE, "initOneSignal")
        noOp(ONE_SIGNAL_MODULE, "setAppId", STRING)
        noOp("Lcom/onesignal/j4;", "g1", "Landroid/content/Context;")

        // Gemius.
        noOp("Lcom/gemius/sdk/GemiusSdk;", "init", "Landroid/content/Context;")
        noOp(AUDIENCE_EVENT, "flushBuffer", "Z")
        noOp(AUDIENCE_EVENT, "sendEvent")

        // Facebook: No access token tracker, no App Events logger.
        noOp("Lcom/facebook/reactnative/androidsdk/FBAccessTokenModule;", "initialize")
        noOp("Lcom/facebook/reactnative/androidsdk/FBAppEventsLoggerModule;", "initialize")

        // ACRA.
        noOp(ACRA, "init", APPLICATION)
        noOp(ACRA, "init", APPLICATION, "Lxs/h;")
        noOp(ACRA, "init", APPLICATION, "Lxs/h;", "Z")
        noOp(ACRA, "init", APPLICATION, "Lxs/i;")
        noOp(ACRA, "init", APPLICATION, "Lxs/i;", "Z")
    }
}
