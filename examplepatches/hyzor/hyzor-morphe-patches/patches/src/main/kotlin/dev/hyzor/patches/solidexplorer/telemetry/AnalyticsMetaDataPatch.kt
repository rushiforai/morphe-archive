/*
 * Copyright 2026 BholeyKaBhakt
 * https://github.com/BholeyKaBhakt/android-patches-xtra
 *
 * Ported from the shared "Disable Firebase(Google) Analytics" patch in
 * BholeyKaBhakt/android-patches-xtra (GPLv3), applied to Solid Explorer.
 */

package dev.hyzor.patches.solidexplorer.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_BETA
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_STABLE
import org.w3c.dom.Element

/**
 * Manifest meta-data keys consumed by the Firebase Analytics, Crashlytics, Performance,
 * In-App Messaging and Google Analytics SDKs at init time. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * An app that embeds these SDKs sometimes ships a flag and sometimes does not — if it is absent
 * the SDK falls back to "on", which is why this patch both flips the keys that are present and
 * inserts the canonical "off" set when they are missing.
 *
 * Solid Explorer is the second case: its manifest declares no `<meta-data>` at all, so all
 * [FORCE_OFF_KEYS] are added. They are inert until the SDKs read them, but they mean a future
 * build that starts reading the flags still collects nothing.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
)

private fun forcedOffValueFor(name: String): String? {
    FORCE_OFF_KEYS.firstOrNull { it.first == name }?.let { return it.second }
    if (name.startsWith("firebase_crashlytics_") ||
        name.startsWith("firebase_analytics_") ||
        name.startsWith("firebase_performance_") ||
        name.startsWith("google_analytics_")
    ) {
        return if (name.endsWith("_deactivated")) "true" else "false"
    }
    return null
}

/** Internal helper for [disableTelemetryPatch]; it never appears in the patch list. */
internal val analyticsMetaDataPatch = patch(
    description = "Pins the Firebase and Google Analytics collection flags off in the manifest.",
) {
    compatibleWith(SOLID_EXPLORER_BETA, SOLID_EXPLORER_STABLE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Solid Explorer: AndroidManifest.xml has no <application> element.",
                )

            val present = mutableSetOf<String>()
            val declared = application.getElementsByTagName("meta-data")
            for (index in 0 until declared.length) {
                val element = declared.item(index) as? Element ?: continue
                val name = element.getAttribute("android:name")
                val off = forcedOffValueFor(name) ?: continue
                element.setAttribute("android:value", off)
                present += name
            }

            FORCE_OFF_KEYS.forEach { (name, value) ->
                if (name !in present) {
                    application.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        },
                    )
                }
            }
        }
    }
}
