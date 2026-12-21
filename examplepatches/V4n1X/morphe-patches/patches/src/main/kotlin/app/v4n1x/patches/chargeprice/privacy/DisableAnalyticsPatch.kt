package app.v4n1x.patches.chargeprice.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.chargeprice.shared.Constants.COMPATIBILITY_CHARGEPRICE
import app.v4n1x.patches.chargeprice.shared.Constants.SUPPORTED_CHARGEPRICE_VERSIONS
import app.v4n1x.patches.chargeprice.shared.androidAttribute
import app.v4n1x.patches.chargeprice.shared.applicationElement
import app.v4n1x.patches.chargeprice.shared.childElements
import app.v4n1x.patches.chargeprice.shared.ensureMetaDataValue
import app.v4n1x.patches.chargeprice.shared.metaDataElement
import org.w3c.dom.Document

private const val IMPRESSION_TRACKING_SERVICE =
    "Lfr/chargeprice/core/internal/remote/tracking/ImpressionTrackingService;"

private val ANALYTICS_MANIFEST_FLAGS = linkedMapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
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

/**
 * Matches `fr.chargeprice.core.publics.controller.tracking.a.a(String)`, which schedules the
 * custom ad-impression upload in 4.5.1 and 4.5.2. The class name is obfuscated, so match the
 * class by its `ImpressionTrackingService` field and the void method taking the tracking URL.
 */
internal object ImpressionTrackingFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    custom = { method, classDef ->
        method.implementation != null &&
            classDef.fields.any { field -> field.type == IMPRESSION_TRACKING_SERVICE }
    },
)

internal fun applyAnalyticsManifestDefaults(document: Document) {
    ANALYTICS_MANIFEST_FLAGS.forEach { (name, value) ->
        document.ensureMetaDataValue(name, value)
    }
}

private val disableImpressionTrackingPatch = bytecodePatch {
    execute {
        val method = ImpressionTrackingFingerprint.method
        check(method.implementation != null) { "Chargeprice impression tracker has no implementation." }
        method.addInstructions(0, "return-void")
    }
}

@Suppress("unused")
val disableAnalyticsPatch = resourcePatch(
    name = "Disable analytics and Crashlytics",
    description = "Disables Firebase Analytics and Crashlytics collection through manifest defaults and " +
        "turns off Chargeprice's custom ad-impression tracking. Push notifications and Firebase Messaging " +
        "stay enabled; CRM device sync is left untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHARGEPRICE)
    dependsOn(disableImpressionTrackingPatch)

    execute {
        check(packageMetadata.packageName == "fr.chargeprice.app" &&
            SUPPORTED_CHARGEPRICE_VERSIONS[packageMetadata.versionName] == packageMetadata.versionCode) {
            "This patch requires the original Chargeprice 4.5.1 (45100000) or 4.5.2 (45200000) package."
        }

        document("AndroidManifest.xml").use { document ->
            applyAnalyticsManifestDefaults(document)
            // Keep the Firebase init provider and messaging service in place; only the
            // analytics/Crashlytics collection switches are changed.
            val application = document.applicationElement()
            check(application.childElements().any {
                it.tagName == "provider" &&
                    it.androidAttribute("name") == "com.google.firebase.provider.FirebaseInitProvider"
            }) { "Chargeprice FirebaseInitProvider not found." }
            check(application.childElements().any {
                it.tagName == "service" &&
                    it.androidAttribute("name") == "fr.chargeprice.app.utilities.ChargepriceFirebaseMessagingService"
            }) { "Chargeprice Firebase messaging service not found." }
            check(document.metaDataElement("firebase_analytics_collection_enabled")?.androidAttribute("value") == "false")
            check(document.metaDataElement("firebase_crashlytics_collection_enabled")?.androidAttribute("value") == "false")
        }
    }
}
