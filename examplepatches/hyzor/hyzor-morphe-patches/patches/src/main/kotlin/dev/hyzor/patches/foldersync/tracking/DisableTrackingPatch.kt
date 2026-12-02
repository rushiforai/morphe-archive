/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags and the "disable the initialising providers"
 * approach are adapted from the Solid Explorer "Disable telemetry" and Nova Launcher
 * "Remove internet & tracking permissions" patches in this repository, whose manifest helpers
 * come from BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.foldersync.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.foldersync.shared.Constants.FOLDERSYNC
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * FolderSync already ships the first two keys as `false`, but they can be flipped by a future
 * build, so this patch both flips the keys that are present and inserts the full "off" set
 * when one is missing. `firebase_sessions_enabled` is included because the Firebase Sessions
 * component otherwise still reports session data to Crashlytics/Analytics.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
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

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * `BILLING` is deliberately kept: it is the premium purchase, not tracking. The core sync
 * permissions and `INTERNET` are untouched so sync providers keep working.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

/**
 * Sentry's manifest providers. The APK embeds the Sentry SDK but never calls `Sentry.init`, so
 * these are dormant; disabling them stops the app-start timing provider and the NDK preload
 * from running at all. They are disabled rather than removed so the manifest stays valid.
 */
private val SENTRY_PROVIDERS = listOf(
    "io.sentry.kotlin.multiplatform.SentryContextProvider",
    "io.sentry.android.core.SentryPerformanceProvider",
    "io.sentry.ndk.SentryNdkPreloadProvider",
)

/** Forces the Settings list's `send_analytics` row to read `false`, whatever the preference is. */
private fun MutableMethod.forceFalsePreferenceResult(key: String) {
    val all = instructions
    val keyIndex = all.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            (instruction.reference as? StringReference)?.string == key
    }
    if (keyIndex < 0) {
        throw PatchException(
            "FolderSync: $definingClass->$name has no \"$key\" preference read. Re-resolve " +
                "AnalyticsSettingsEntriesFingerprint against the current APK.",
        )
    }

    val invokeIndex = (keyIndex + 1 until all.size).firstOrNull { index ->
        val instruction = all[index]
        val reference = (instruction as? ReferenceInstruction)?.reference
        instruction.opcode == Opcode.INVOKE_INTERFACE &&
            reference is MethodReference &&
            reference.definingClass == "Landroid/content/SharedPreferences;" &&
            reference.name == "getBoolean"
    } ?: throw PatchException(
        "FolderSync: $definingClass->$name reads \"$key\" but has no getBoolean call after it.",
    )

    val moveResultIndex = (invokeIndex + 1 until all.size).firstOrNull {
        all[it].opcode == Opcode.MOVE_RESULT
    } ?: throw PatchException(
        "FolderSync: $definingClass->$name has no move-result after its getBoolean call.",
    )

    val register = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
    // These builders use locals above v15, so the 4-bit form does not always assemble.
    replaceInstruction(moveResultIndex, "const/16 v$register, 0x0")
}

private fun forcedOffValueFor(name: String): String? {
    FORCE_OFF_KEYS.firstOrNull { it.first == name }?.let { return it.second }
    if (name.startsWith("firebase_crashlytics_") ||
        name.startsWith("firebase_analytics_") ||
        name.startsWith("firebase_performance_") ||
        name.startsWith("firebase_sessions_") ||
        name.startsWith("google_analytics_")
    ) {
        return if (name.endsWith("_deactivated")) "true" else "false"
    }
    return null
}

/**
 * Pins the Firebase/Google Analytics flags off, removes the advertising-ID and install-referrer
 * permissions, and disables the dormant Sentry providers.
 *
 * This is the manifest half of [disableTrackingPatch]. It does not touch `INTERNET` or any core
 * sync permission: FolderSync still syncs; it just stops the SDKs from initialising with
 * collection enabled and removes the identifiers used for ad/install tracking.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase and Google Analytics collection off, removes ad/install " +
        "tracking permissions, and disables the dormant Sentry providers.",
) {
    compatibleWith(FOLDERSYNC)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "FolderSync: AndroidManifest.xml has no <application> element.",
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

            var removedPermissions = 0
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = document.getElementsByTagName(tag)
                val matches = (0 until permissions.length).mapNotNull { index ->
                    val element = permissions.item(index) as? Element ?: return@mapNotNull null
                    element.takeIf { it.getAttribute("android:name") in PERMISSIONS_TO_REMOVE }
                }
                matches.forEach {
                    it.parentNode.removeChild(it)
                    removedPermissions++
                }
            }

            if (removedPermissions == 0) {
                throw PatchException(
                    "FolderSync: none of the ad-ID or install-referrer permissions were found " +
                        "in AndroidManifest.xml. Re-resolve this patch against the current APK.",
                )
            }

            val providers = document.getElementsByTagName("provider")
            for (index in 0 until providers.length) {
                val element = providers.item(index) as? Element ?: continue
                if (element.getAttribute("android:name") in SENTRY_PROVIDERS) {
                    element.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}

/**
 * Stops FolderSync's third-party telemetry and ad tracking.
 *
 * ### Hooks
 *
 * 1. **Crashlytics** — `AppErrorReportingManager.a(Z)` is forced to `false` (the method then
 *    disables the collection it may already have enabled), and the `"send_error_reports"`
 *    preference getter is forced to `false` so the Settings toggle reads off and the logger's
 *    exception-forwarding path stays inert.
 * 2. **Firebase Analytics / Sessions** — pinned off in the manifest together with the global
 *    Firebase data-collection default and the GA ad-ID/SSA-ID flags. The app never calls
 *    Firebase Analytics itself, so the flags are the whole story.
 * 3. **Sentry** — its three manifest providers are disabled. The app never calls
 *    `Sentry.init`, so this only stops the app-start timing provider and the NDK preload.
 * 4. **Ad tracking** — the AD_ID and Play install-referrer permissions are removed, the Google
 *    UMP consent form is skipped, and the two ad-request paths return before touching the ad
 *    SDK. The consent form is advertising consent, not telemetry, but with ad requests gone it
 *    has nothing left to consent to.
 *
 * ### Why the ad methods are hooked
 *
 * `MainActivity.B` shows the UMP form on startup even when the premium state means no ad will
 * ever load. Skipping `AdManagerAdMob.d` removes that dialog; the `c`/`e` hooks make sure an
 * install that already has an old `consent_status` value still cannot request an ad. This is
 * the only functional change: free users no longer see ads. Everything else (sync providers,
 * premium purchase, remote-config feature flags, update checks) is untouched.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops FolderSync's Firebase Analytics, Crashlytics and Sentry reporting, " +
        "removes the advertising-ID and install-referrer permissions, and skips the Google " +
        "ad-consent form and ad requests.",
    default = true,
) {
    compatibleWith(FOLDERSYNC)

    dependsOn(trackingManifestPatch)

    execute {
        // The "send_error_reports" getter is obfuscated; the fingerprint matches the key.
        SendErrorReportsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Overwrite the argument register so the original body still runs its disable path:
        // it tells an already-created Crashlytics instance to stop collecting.
        CrashlyticsCollectionFingerprint.method.addInstructions(0, "const/4 p1, 0x0")

        ConsentFormFingerprint.method.returnEarlyVoid()
        InterstitialFingerprint.method.returnEarlyVoid()
        AdLoadFingerprint.method.returnEarlyVoid()

        val analyticsEntries = AnalyticsSettingsEntriesFingerprint.matchAll()
        if (analyticsEntries.isEmpty()) {
            throw PatchException(
                "FolderSync: no Settings list builder reads \"send_analytics\". Re-resolve " +
                    "AnalyticsSettingsEntriesFingerprint against the current APK.",
            )
        }
        analyticsEntries.forEach { match ->
            match.method.forceFalsePreferenceResult("send_analytics")
        }
    }
}
