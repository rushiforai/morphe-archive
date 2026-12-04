package app.brokenn.patches.angrybirds.tracking

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Flurry is driven by the native engine (`libAngryBirdsClassic.so`), which looks the SDK up by
 * name over JNI instead of linking against it. Stubbing the static entry points therefore kills
 * every session, event and page view before an upload is queued, and no session is ever started
 * for the engine to log into.
 */
internal object FlurryInitFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "init",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "V",
)

internal object FlurryStartSessionFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onStartSession",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

internal object FlurryStartSessionWithKeyFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onStartSession",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "V",
)

internal object FlurryEndSessionFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onEndSession",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

internal object FlurryEventFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onEvent",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

internal object FlurryEventWithMapFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onEvent",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    returnType = "V",
)

internal object FlurryPageViewFingerprint : Fingerprint(
    definingClass = "Lcom/flurry/android/FlurryAgent;",
    name = "onPageView",
    parameters = listOf(),
    returnType = "V",
)

/**
 * Firebase Analytics and Facebook App Events read their switches from manifest meta-data, so
 * they are turned off declaratively. FCM is left enabled because the game uses it for its own
 * push messages.
 */
private val TRACKER_SWITCHES = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/**
 * The install referrer receiver only exists to read Play/Amazon install attribution on first
 * launch. The receiver is dropped from the manifest, so no attribution is collected even
 * though the libs are still linked in.
 */
private const val INSTALL_REFERRER_RECEIVER = "com.rovio.rcs.InstallReferrerReceiver"

private val removeTrackingManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.documentElement
                .getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("No <application> in manifest")

            val metaData = application.getElementsByTagName("meta-data")
            val declared = buildMap {
                for (index in 0 until metaData.length) {
                    val meta = metaData.item(index) as? Element ?: continue
                    put(meta.getAttribute("android:name"), meta)
                }
            }

            for ((name, value) in TRACKER_SWITCHES) {
                val existing = declared[name]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                    continue
                }

                val meta = manifest.createElement("meta-data")
                meta.setAttribute("android:name", name)
                meta.setAttribute("android:value", value)
                application.appendChild(meta)
            }

            val receivers = manifest.documentElement.getElementsByTagName("receiver")
            (0 until receivers.length)
                .mapNotNull { receivers.item(it) as? Element }
                .filter { it.getAttribute("android:name") == INSTALL_REFERRER_RECEIVER }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val removeTrackingPatch = bytecodePatch(
    name = "Remove tracking",
    description = "Disables Flurry, Firebase Analytics, Facebook App Events, and install " +
        "referrer tracking.",
) {
    compatibleWith(COMPATIBILITY_ANGRY_BIRDS)

    dependsOn(removeTrackingManifestPatch)

    execute {
        listOf(
            FlurryInitFingerprint,
            FlurryStartSessionFingerprint,
            FlurryStartSessionWithKeyFingerprint,
            FlurryEndSessionFingerprint,
            FlurryEventFingerprint,
            FlurryEventWithMapFingerprint,
            FlurryPageViewFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }
    }
}
