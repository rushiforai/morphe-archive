/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.tarot.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.smtgpm.patches.coinche.shared.Constants.COMPATIBILITY_COINCHE
import app.smtgpm.patches.tarot.shared.Constants.COMPATIBILITY_TAROT
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

/** Manifest flags read by Firebase and Google Analytics at startup. */
private val FIREBASE_FLAGS = mapOf(
    // Analytics never starts, so the game's events and user properties are dropped.
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    // The app ships this as "true".
    "firebase_crashlytics_collection_enabled" to "false",
)

/** Without these the advertising ID reads as zeros. */
private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val disableAnalyticsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val packageName = manifest.getAttribute("package")
            if (packageName != COMPATIBILITY_TAROT.packageName && packageName != COMPATIBILITY_COINCHE.packageName) {
                throw PatchException("Unexpected package $packageName")
            }
            val application = document.getElementsByTagName("application").item(0) as Element

            val metaData = document.getElementsByTagName("meta-data")
            val existing = (0 until metaData.length)
                .map { metaData.item(it) as Element }
                .filter { it.parentNode == application }
                .associateBy { it.getAttribute("android:name") }
            FIREBASE_FLAGS.forEach { (name, value) ->
                val element = existing[name] ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                element.setAttribute("android:value", value)
            }

            val permissions = document.getElementsByTagName("uses-permission")
            (0 until permissions.length)
                .map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

/**
 * Turns off Firebase Analytics, Crashlytics and the advertising ID. None of them is covered by
 * the ads consent form; the privacy policy collects them under "legitimate interest".
 *
 * - Manifest: analytics deactivated, Crashlytics collection off, all Google Analytics consent
 *   defaults denied, AD_ID permissions removed.
 * - The in-game "Crash reports" option calls `setCrashlyticsCollectionEnabled(option)` (when it
 *   is loaded and when it changes), which would override the manifest. It now always passes false.
 */
@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics and crash reports",
    description = "Turns off Firebase Analytics, crash reports and the advertising ID, " +
        "which the app collects without asking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TAROT, COMPATIBILITY_COINCHE)

    dependsOn(disableAnalyticsManifestPatch)

    execute {
        CrashReportsOptionFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.last().index
                val enabledRegister = getInstruction<FiveRegisterInstruction>(index).registerD
                addInstruction(index, "const/4 v$enabledRegister, 0x0")
            }
        }
    }
}
