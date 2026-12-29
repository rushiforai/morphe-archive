package app.crimera.patches.newx.misc.calm

import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.setNewXFeatureFlag
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private val PERMISSIONS =
    setOf(
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.READ_CALENDAR",
        "android.permission.READ_PHONE_STATE",
        "android.permission.WRITE_CALENDAR",
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        "com.google.android.gms.permission.AD_ID",
    )

/** Switches that Google Analytics, Crashlytics, Performance Monitoring and Sentry read from the manifest. */
private val SETTINGS =
    mapOf(
        "firebase_analytics_collection_deactivated" to "true",
        "firebase_analytics_collection_enabled" to "false",
        "firebase_crashlytics_collection_enabled" to "false",
        "firebase_performance_collection_deactivated" to "true",
        "google_analytics_adid_collection_enabled" to "false",
        "google_analytics_ssaid_collection_enabled" to "false",
        "io.sentry.auto-init" to "false",
        "io.sentry.send-default-pii" to "false",
    )

@Suppress("unused")
val lessTrackingPatch =
    patch(
        name = "NewX: Less tracking",
        description = "Turns off Google Analytics, crash reports to Google and Sentry, and Braze marketing messages, and " +
            "removes the permissions for your advertising ID, calendar and phone state.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        execute {
            // Marketing messages. Notifications from X itself do not use Braze.
            setNewXFeatureFlag("subscriptions_braze_enabled", enabled = false)

            resourceXml("AndroidManifest.xml").use { manifest ->
                val permissions = manifest.elements("uses-permission").filter { it.attribute("android:name") in PERMISSIONS }.toList()
                if (permissions.isEmpty()) throw PatchException("NewX no longer asks for any of the removed permissions")
                permissions.forEach(XmlElement::remove)

                val application = manifest.elements("application").first()
                SETTINGS.forEach { (name, value) ->
                    val existing = application.children("meta-data").firstOrNull { it.attribute("android:name") == name }
                    (existing ?: application.appendChild("meta-data") { setAttribute("android:name", name) })
                        .setAttribute("android:value", value)
                }
            }
        }
    }
