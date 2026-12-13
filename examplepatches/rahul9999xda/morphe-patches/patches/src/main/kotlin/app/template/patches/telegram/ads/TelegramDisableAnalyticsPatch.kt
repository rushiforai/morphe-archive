package app.template.patches.telegram.ads

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import org.w3c.dom.Element

/**
 * Telegram 13.4.6 does not bundle Firebase Analytics, Crashlytics, or App Center.
 * This optional patch only writes the standard manifest collection-disable metadata.
 *
 * It deliberately does not alter Telegram's local StatsController (traffic counters),
 * push registration, Firebase Installations, Google sign-in, or Telegram protocol traffic.
 * Those are not equivalent to analytics and changing them could break normal operation.
 *
 * Default is false until the user completes on-device regression tests.
 */
private val telegramPrivacyManifestPatch = patch(
    name = "Privacy telemetry manifest settings",
    description = "Disables Firebase Analytics and Crashlytics collection through application metadata.",
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val applications = document.getElementsByTagName("application")
            require(applications.length > 0) {
                "AndroidManifest.xml has no application element; cannot apply privacy metadata"
            }
            val application = applications.item(0) as Element

            fun setMetadata(name: String, value: String) {
                val children = application.childNodes
                var existing: Element? = null
                for (index in 0 until children.length) {
                    val element = children.item(index) as? Element ?: continue
                    if (element.tagName == "meta-data" && element.getAttribute("android:name") == name) {
                        existing = element
                        break
                    }
                }

                val element = existing ?: document.createElement("meta-data").also {
                    application.appendChild(it)
                }
                element.setAttribute("android:name", name)
                element.setAttribute("android:value", value)
            }

            // Analytics: disabled and deactivated so application code cannot re-enable it.
            setMetadata("firebase_analytics_collection_enabled", "false")
            setMetadata("firebase_analytics_collection_deactivated", "true")
            setMetadata("google_analytics_adid_collection_enabled", "false")

            // Crashlytics: disables collection by default without removing any registrar.
            setMetadata("firebase_crashlytics_collection_enabled", "false")
        }
    }
}

@Suppress("unused")
val telegramDisableAnalyticsPatch = patch(
    name = "Disable telemetry and analytics",
    description = "Writes Firebase Analytics and Crashlytics collection-disable metadata; Telegram 13.4.6 does not bundle either SDK.",
    default = false,
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramPrivacyManifestPatch)

    execute {
        // Telegram 13.4.6 does not bundle Firebase Analytics or Crashlytics
        // classes; the manifest metadata above is the only applicable change.
    }
}
