package app.v4n1x.patches.abrp.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3_VERSION_CODE
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.v4n1x.patches.abrp.shared.HERMES_BUNDLE_PATH
import app.v4n1x.patches.abrp.shared.androidAttribute
import app.v4n1x.patches.abrp.shared.metaDataElements
import app.v4n1x.patches.abrp.shared.noopFunction
import app.v4n1x.patches.abrp.shared.patchHermesBundle
import app.v4n1x.patches.abrp.shared.setAndroidAttribute
import app.v4n1x.patches.abrp.updates.disableExpoOtaPatch

/**
 * Firebase Analytics reads its collection switches from AndroidManifest.xml at SDK
 * initialization. Setting all known collection/consent defaults avoids sending
 * analytics events, the advertising ID and SSAID, and ad-personalization signals.
 *
 * On top of the manifest defaults, the JS wrappers that call the native Firebase
 * Analytics module are replaced with no-ops in the Hermes bundle, so a runtime call to
 * setAnalyticsCollectionEnabled(true) or logEvent() cannot re-enable collection or send
 * events. The Sentry SDK init function is also replaced with a no-op, which turns off
 * Sentry crash/error/performance telemetry for the session. The embedded bundle edit
 * therefore depends on disabling expo-updates.
 *
 * The current ABRP manifest still leaves SSAID collection, the three default consent
 * storage/ad flags and app_data_collection_default_enabled enabled even though
 * firebase_analytics_collection_enabled is already false. Entries that do not exist in
 * a given build (for example google_analytics_default_allow_google_signals) are skipped.
 */
private val ANALYTICS_FLAGS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_google_signals" to "false",
    "app_data_collection_default_enabled" to "false",
)

// These flags are present in every supported build and prove that the patch really
// matched the app's analytics configuration instead of silently doing nothing.
private val REQUIRED_FLAGS = listOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_ssaid_collection_enabled",
    "google_analytics_default_allow_ad_personalization_signals",
)

private data class FunctionNoop(
    val name: String,
    val prefixHex: String,
    val size: Int,
    val sha256Hex: String,
)

// Function bodies are identified by a unique bytecode prefix, exact size and SHA-256 of
// the complete original function. The replacements keep each function's bytecode size.
private val ANALYTICS_NOOP_FUNCTIONS = mapOf(
    ABRP_8_0_3 to listOf(
        FunctionNoop(
            "internalLogScreenView",
            "3401003b0201029400d05302008902013b030100450503001e913b04010202033d150000cee9010045060201cf845203",
            96,
            "2dc2aaf8cdbf009f11ebfda8b6dc2d6358fdf8dd53debcb77b924dd9d31afb09",
        ),
        FunctionNoop(
            "internalLogEvent",
            "3401003b0201029400d03b02008902013b030100450503001e913b040102450302010989450202024884930070030500",
            72,
            "2855710184726ef0d0a1a3daa4f99b56dbe364290d57bb66edf8c045ce3e0c20",
        ),
        FunctionNoop(
            "internalSetUserProperties",
            "3401009300930893073b0201029406d1cd000000020689090105043d05480305000b00440203017b6e09020309100209",
            222,
            "aa628ad2f3e972ea91193ae6bad0026d741f1f8f8ca215be27d1244e60bcb2d4",
        ),
        FunctionNoop(
            "internalUpdateAnalytics",
            "340100890601b321063b0201029400d21802003b02010045020200bdbe93006c020200370102023b0201029400d04d02",
            126,
            "071e5f8c6e38803efceaafc9b8e8102acde75f34bdc6def79d0ddbc1b05af540",
        ),
        FunctionNoop(
            "initializeAnalytics",
            "3401003b0101014502010094b389010144010101bd93006e020200014501020281c06c0101027601",
            40,
            "20b2af849a1d4d5cd8b7a4ef8ba6c10866f97e39e526891d084d7f5f7228e8f9",
        ),
        FunctionNoop(
            "setAnalyticsCollectionEnabled",
            "890401890302450204002b8e44000201523401003b0101004501010248d6d80d390070000002040301af086f00020403",
            51,
            "5d9550cd39316344927458fc951f2726a2a1b368b8c9af598cd34a2649fd0543",
        ),
        FunctionNoop(
            "Sentry init",
            "3403003b06031045040600caf493006c040400b20606000004890a013b040312450404013fb16c0d04003d0748090702",
            1563,
            "897c32738e66e11dcc3e6432407a8bee001ae7e7924f6a88b4e485af2b6acb79",
        ),
    ),
)

internal fun patchAnalyticsBundle(input: ByteArray, version: String): ByteArray =
    patchHermesBundle(input) {
        val functions = ANALYTICS_NOOP_FUNCTIONS[version]
            ?: throw PatchException("Unsupported ABRP version: $version")
        functions.forEach { function ->
            noopFunction(function.prefixHex, function.size, function.sha256Hex, function.name)
        }
    }

@Suppress("unused")
val disableAnalyticsPatch = resourcePatch(
    name = "Disable analytics collection",
    description = "Turns off Firebase/Google Analytics manifest collection, ad-ID/SSAID and ad-personalization " +
        "flags, replaces the JS analytics event/update wrappers with no-ops in the Hermes bundle, and disables " +
        "Sentry initialization (crash/error/performance telemetry). Push messaging stays enabled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ABRP)
    dependsOn(disableExpoOtaPatch)

    execute {
        check(packageMetadata.packageName == "com.iternio.abrpapp" &&
            packageMetadata.versionName == ABRP_8_0_3 &&
            packageMetadata.versionCode == ABRP_8_0_3_VERSION_CODE) {
            "This patch requires the original ABRP $ABRP_8_0_3 APKM (com.iternio.abrpapp, version code $ABRP_8_0_3_VERSION_CODE)."
        }
        document("AndroidManifest.xml").use { document ->
            val changed = mutableListOf<String>()
            document.metaDataElements().forEach { metaData ->
                val name = metaData.androidAttribute("name") ?: return@forEach
                val value = ANALYTICS_FLAGS[name] ?: return@forEach
                metaData.setAndroidAttribute("value", value)
                changed += name
            }
            val missing = REQUIRED_FLAGS.filterNot(changed::contains)
            check(missing.isEmpty()) {
                "ABRP analytics manifest flags not found: ${missing.joinToString()}"
            }
        }
        val bundle = get(HERMES_BUNDLE_PATH)
        check(bundle.isFile) { "ABRP Hermes bundle not found: $HERMES_BUNDLE_PATH" }
        bundle.writeBytes(patchAnalyticsBundle(bundle.readBytes(), packageMetadata.versionName))
    }
}
