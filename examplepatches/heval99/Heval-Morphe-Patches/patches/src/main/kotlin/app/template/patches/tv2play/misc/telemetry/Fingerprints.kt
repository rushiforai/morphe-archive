package app.template.patches.tv2play.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// Besides Google Analytics for Firebase, TV 2 Play reports to three more services, all through
// TV 2's own wrappers (kept names):
//   - Adobe Experience Platform: AdobeWrapper.trackState / trackAction (page views and actions) and
//     lifecycleStart (lifecycle hits), and AdobeMediaTrackerWrapper, the only caller of the Adobe
//     Media tracker (video heartbeats). registerExtensions / configureWithAppID stay: the same SDK
//     carries Adobe Campaign Classic and Messaging push (setPushIdentifier, registerDevice).
//   - Nielsen DCR: NielsenSDKWrapper builds the AppSdk in onSessionStarted (the only path to
//     NielsenAppFactory, the only AppSdk constructor) and forwards play / loadMetadata /
//     setPlayheadPosition / stop / end, each of which throws when the AppSdk is missing.
//   - NPAW (Youbora): NpawManager.initNpaw (from Tv2Player.initializeNpaw in
//     PlayApplication.initPlayer) and the feature-flag NpawPlugin's components (castlabs
//     YouboraPlugin for the Presto player plus a tracker).

internal const val ADOBE_WRAPPER = "Ldk/tv2/play/adobe/AdobeWrapper;"
internal val ADOBE_TRACKING_METHODS = listOf("trackState", "trackAction", "lifecycleStart")

internal const val ADOBE_MEDIA_TRACKER_WRAPPER = "Ldk/tv2/play/adobe/AdobeMediaTrackerWrapper;"

internal const val NIELSEN_SDK_WRAPPER = "Ldk/tv2/player/nielsen/NielsenSDKWrapper;"
internal val NIELSEN_TRACKING_METHODS =
    listOf("onSessionStarted", "play", "loadMetadata", "setPlayheadPosition", "stop", "end")

// initNpaw initialises the NPAW plugin with analytics options only: no BalancerOptions are passed
// and no app class touches com.npaw.balancer, so the CDN balancer is not in use. Without the plugin,
// NpawPluginProvider.getInstance() is null; every app caller null-checks it and
// Media3NpawAnalytics.start logs "NPAW is not initialized" and finishes.
internal object NpawInitFingerprint : Fingerprint(
    definingClass = "Ldk/tv2/player/core/analytics/npaw/NpawManager;",
    name = "initNpaw",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/npaw/NpawPluginProvider;", name = "initialize\$default"),
    ),
)

// The feature-flag NpawPlugin's createComponents returns [castlabs YouboraPlugin, NpawVideoTracker];
// PluginComponents.init registers each by type and nothing else reads them.
internal object NpawPluginComponentsFingerprint : Fingerprint(
    definingClass = "Ldk/tv2/featureflag/plugin_npaw/NpawPlugin;",
    name = "createComponents",
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ldk/tv2/player/core/token/IUserCredentialsProvider;",
        "Ldk/tv2/player/core/utils/device/DeviceIdPersistentStorage;",
    ),
)
