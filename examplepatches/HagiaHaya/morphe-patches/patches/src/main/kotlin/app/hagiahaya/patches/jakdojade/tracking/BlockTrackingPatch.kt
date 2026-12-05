package app.hagiahaya.patches.jakdojade.tracking

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_JAKDOJADE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Switches of the SDKs that report to Jakdojade, Google and Facebook, set in the manifest.
 */
private val TRACKING_META_DATA = mapOf(
    // Jakdojade sends its analytics events and user properties only to Firebase Analytics.
    // Unlike firebase_analytics_collection_enabled, this cannot be undone while the app runs.
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/**
 * Permissions to read the advertising ID and to use the ad APIs of the Privacy Sandbox. Without the
 * first, Google Play services reports the advertising ID as zeros from Android 13 on.
 */
private val ADVERTISING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Address that refuses connections at once, so requests to it fail without leaving the device.
 */
private const val BLOCKED_URL = "https://127.0.0.1:1"

private val blockTrackingResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            TRACKING_META_DATA.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull { it.attribute("android:name") == name }
                    ?: application.appendChild("meta-data") { setAttribute("android:name", name) }
                metaData.setAttribute("android:value", value)
            }

            manifest.root.children("uses-permission")
                .filter { it.attribute("android:name") in ADVERTISING_PERMISSIONS }
                .forEach { it.remove() }
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = patch(
    name = "Block tracking",
    description = "Blocks the analytics, crash reports and performance traces Jakdojade sends to Firebase, " +
        "Facebook app events, the advertising ID, the start of the Google Mobile Ads SDK, the Onet ad server " +
        "and the trackers Gemius, Koala Metrics, Proxi.cloud and Piano, whatever was chosen in the consent " +
        "form. Route planning, timetables and navigation do not depend on them.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JAKDOJADE)

    dependsOn(blockTrackingResourcePatch)

    execute {
        // Do not start the SDK of Google Mobile Ads when the app starts.
        AdsInitializerCreateFingerprint.method.returnEarly()
        MobileAdsInitProviderOnCreateFingerprint.method.returnEarly(false)

        // Treat every tracking library as turned off by Remote Config: Koala Metrics and Proxi.cloud are
        // stopped, Piano is not set up, and the stored list that Gemius checks before each page view is empty.
        SetUpExternalLibrariesFingerprint.method.addInstruction(
            0,
            "invoke-virtual/range { p1 .. p1 }, Ljava/util/ArrayList;->clear()V"
        )

        // Report that the user consented to no vendor, whatever was chosen in the consent form, so the app
        // keeps those libraries off when the consents change, loads no ad segments and asks only for ads
        // that are not personalized.
        VendorConsentFingerprint.method.returnEarly(false)
        VendorConsentsGivenFingerprint.method.returnEarly(false)

        // Send nothing to the Onet ad server, which gets the start and destination of route searches.
        OnetAdServerClientFingerprint.let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            it.method.replaceInstruction(index, "const-string v$register, \"$BLOCKED_URL\"")
        }
    }
}
