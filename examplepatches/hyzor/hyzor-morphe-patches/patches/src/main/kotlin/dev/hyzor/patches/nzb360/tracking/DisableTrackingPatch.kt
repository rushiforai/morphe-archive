/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the permission-removal list and the
 * "disable the upload services" approach are adapted from the Trakt "Disable tracking",
 * FolderSync "Disable tracking", Solid Explorer "Disable telemetry" and Nova Launcher
 * "Disable telemetry" patches in this repository, whose manifest helpers come from
 * BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.nzb360.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.hyzor.patches.nzb360.shared.Constants.NZB360
import dev.hyzor.patches.nzb360.shared.Constants.TOGGLE_PREF
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 25.5.1 only ships `firebase_crashlytics_collection_enabled` (already `false`), so the patch
 * inserts the rest. Without them Firebase Analytics still reports `first_open`,
 * `session_start`, `user_engagement` and screen views by itself, whatever the app logs.
 *
 * `firebase_sessions_enabled` stops the Sessions component, which otherwise reports session
 * data through Analytics and Crashlytics. `google_analytics_adid_collection_enabled` and the
 * SSA-ID/consent-storage flags stop the advertising-ID read and the consent defaults that
 * feed it.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * `BILLING`, `INTERNET`, `ACCESS_FINE_LOCATION` (local-network switching) and the rest of the
 * app's permissions stay: this patch removes tracking identifiers, not functionality.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

/**
 * Services and receivers that only exist to upload or schedule the two SDKs the flags above
 * switch off. They are disabled rather than removed so the manifest stays valid, and nothing
 * else in the app binds to them.
 */
private val SDK_COMPONENTS_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.firebase.sessions.SessionLifecycleService",
)

private const val ANALYTICS_PREF = "general_app_analytics_preference"

private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"

/**
 * Pins the Firebase/Google Analytics and Crashlytics flags off, removes the advertising-ID
 * and installer-attribution permissions, and disables the analytics upload components.
 *
 * This is the manifest half of [disableTrackingPatch]. `FirebaseInitProvider` stays enabled:
 * the app calls `FirebaseAnalytics.getInstance()` in `MyApp.onCreate`, and without FirebaseApp
 * initialised that call throws. With collection switched off in code, the provider only
 * initialises an idle SDK.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics and Sessions collection off, removes " +
        "the advertising-ID and installer-attribution permissions, and disables the analytics " +
        "upload components.",
) {
    compatibleWith(NZB360)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "nzb360: AndroidManifest.xml has no <application> element.",
                )

            val present = mutableSetOf<String>()
            val declared = application.getElementsByTagName("meta-data")
            for (index in 0 until declared.length) {
                val element = declared.item(index) as? Element ?: continue
                val name = element.getAttribute("android:name")
                val off = FORCE_OFF_KEYS.firstOrNull { it.first == name } ?: continue
                element.setAttribute("android:value", off.second)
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
                    "nzb360: none of the advertising-ID or install-referrer permissions were " +
                        "found in AndroidManifest.xml. Re-resolve this patch against the " +
                        "current APK.",
                )
            }

            var disabledComponents = 0
            for (tag in listOf("service", "receiver")) {
                val components = document.getElementsByTagName(tag)
                for (index in 0 until components.length) {
                    val element = components.item(index) as? Element ?: continue
                    if (element.getAttribute("android:name") in SDK_COMPONENTS_TO_DISABLE) {
                        element.setAttribute("android:enabled", "false")
                        disabledComponents++
                    }
                }
            }

            if (disabledComponents == 0) {
                throw PatchException(
                    "nzb360: none of the Google Analytics / Firebase Sessions components were " +
                        "found in AndroidManifest.xml. Re-resolve SDK_COMPONENTS_TO_DISABLE " +
                        "against the current APK.",
                )
            }
        }
    }
}

/**
 * Clears the "Crash logs and analytics" toggle in the map the settings screen renders.
 *
 * `reload()` loops over every `TogglePref` and stores
 * `prefs.getBoolean(key, default)` in that map; the analytics row is the only `getBoolean`
 * call in the method, so the loop's single `SharedPreferences.getBoolean` is the anchor. The
 * compiler keeps two copies of the key around the call and the second one is dead until the
 * `Pair` is built, which gives the patch a scratch register without growing the frame.
 *
 * The comparison is folded in without a branch: `equals` yields 0/1, `xor 1` inverts it, and
 * `and` clears the value only for the analytics key, leaving every other toggle untouched.
 */
private fun MutableMethod.forceAnalyticsToggleOff() {
    val body = instructions
    val getBooleanIndex = body.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_INTERFACE &&
            instruction is Instruction35c &&
            (instruction.reference as? MethodReference)?.let {
                it.definingClass == SHARED_PREFERENCES && it.name == "getBoolean"
            } == true
    }
    if (getBooleanIndex < 0) {
        throw PatchException(
            "nzb360: $definingClass->$name has no SharedPreferences.getBoolean call. " +
                "Re-resolve SettingsReloadFingerprint against the current APK.",
        )
    }

    val call = body[getBooleanIndex] as Instruction35c
    if (call.registerCount != 3) {
        throw PatchException(
            "nzb360: the toggle map's getBoolean takes ${call.registerCount} registers, " +
                "expected 3 (receiver, key, default).",
        )
    }
    // invoke-interface {prefs, key, default}: the key is the second argument register.
    val keyRegister = call.registerD

    val moveResult = body.getOrNull(getBooleanIndex + 1)
    if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT) {
        throw PatchException(
            "nzb360: the toggle map's getBoolean has no move-result right after it.",
        )
    }
    val resultRegister = (moveResult as Instruction11x).registerA

    // The receiver is the other copy of the key: the compiler reads getKey() twice, once for
    // the Pair and once for the getBoolean call.
    val keyCopies = (getBooleanIndex - 1 downTo 0).take(12).mapNotNull { index ->
        val move = body[index]
        if (move.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val producer = body.getOrNull(index - 1) ?: return@mapNotNull null
        val reference = (producer as? ReferenceInstruction)?.reference as? MethodReference
        if (producer.opcode == Opcode.INVOKE_VIRTUAL &&
            reference?.definingClass == TOGGLE_PREF &&
            reference.name == "getKey"
        ) {
            (move as Instruction11x).registerA
        } else {
            null
        }
    }
    val receiver = keyCopies.firstOrNull { it != keyRegister } ?: throw PatchException(
        "nzb360: could not find the second TogglePref.getKey() copy around the toggle map's " +
            "getBoolean. Re-derive forceAnalyticsToggleOff against the current APK.",
    )
    val scratch = keyRegister

    if (receiver > 15 || scratch > 15) {
        throw PatchException(
            "nzb360: the toggle map's key registers are v$receiver/v$scratch, which do not fit " +
                "the 4-bit invoke form. Re-derive forceAnalyticsToggleOff against the current APK.",
        )
    }
    if (resultRegister > 15) {
        throw PatchException(
            "nzb360: the toggle map's value register is v$resultRegister, which does not fit " +
                "the 4-bit and-int form. Re-derive forceAnalyticsToggleOff.",
        )
    }

    addInstructions(
        getBooleanIndex + 2,
        """
            const-string v$scratch, "$ANALYTICS_PREF"
            invoke-virtual {v$receiver, v$scratch}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v$scratch
            xor-int/lit8 v$scratch, v$scratch, 0x1
            and-int/2addr v$resultRegister, v$scratch
        """.trimIndent(),
    )
}

/**
 * Stops nzb360's third-party telemetry: Firebase Analytics, Crashlytics, Firebase Sessions and
 * the advertising-ID / install-attribution identifiers that feed them.
 *
 * ### What the app actually reports
 *
 * 25.5.1 has no ad SDK, no Amplitude, Sentry, Segment, AppsFlyer, Facebook or OneSignal SDK. The
 * telemetry is Google's:
 *
 * - **Firebase Analytics** — the app logs events through `AnalyticsManager.logEvent` (38 invoke
 *   sites including `logEvent$default`) and directly on the SDK in 92 classes (242
 *   `FirebaseAnalytics.a(String, Bundle)` call sites). The SDK additionally reports
 *   `first_open`, `session_start`, `user_engagement` and screen views by itself.
 * - **Crashlytics** — `MyApp.onCreate` calls
 *   `AnalyticsManager.applyDataCollectionEnabled(context, GENERAL_ENABLE_APP_ANALYTICS)`.
 *   Nowhere else in the app mentions Crashlytics. The preferred default is `true`, so the
 *   manifest's `firebase_crashlytics_collection_enabled=false` is overridden on every start
 *   and the SDK installs its crash handler and uploads.
 * - **Firebase Sessions / Installations** — the session reporter and the installation ID the
 *   other components authenticate with.
 *
 * ### Hooks
 *
 * 1. **`AnalyticsManager.Companion.applyDataCollectionEnabled`** — its `boolean` argument is
 *    forced to `false` at method entry, so the existing body runs its disable path on every
 *    start and from the Settings toggle: `FirebaseAnalytics.setAnalyticsCollectionEnabled(false)`,
 *    `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(false)` and the Crashlytics
 *    preference rewrite. This is the functional gate; nothing else in the app can re-enable
 *    collection.
 * 2. **`FirebaseAnalytics.logEvent(String, Bundle)`** — one `return-void` in front of the SDK
 *    method. Every app event goes through it, including the events a future build adds, so
 *    the analytics queue never receives anything reportable even if collection state changes.
 * 3. **Manifest flags** — `firebase_analytics_collection_enabled=false`,
 *    `firebase_analytics_collection_deactivated=true`, `firebase_crashlytics_collection_enabled=false`,
 *    `firebase_sessions_enabled=false`, `firebase_data_collection_default_enabled=false`, the
 *    GA ad-ID/SSA-ID switches and the consent-storage defaults. These stop the SDKs' own
 *    automatic reporting and the advertising-ID read, which `logEvent` alone cannot do.
 * 4. **Identifiers** — the AD_ID, `ACCESS_ADSERVICES_*` and Play install-referrer permissions
 *    are removed, so the advertising ID and the install attribution cannot be read at all.
 * 5. **Upload components** — the Google Analytics measurement service/job service/receiver
 *    and the Firebase Sessions service are disabled.
 * 6. **Settings display** — `SettingsSectionsViewModel.reload()` is forced to report the
 *    "Crash logs and analytics" toggle as off, so the screen does not claim collection is on
 *    after the app stopped collecting.
 *
 * ### What is deliberately left alone
 *
 * `FirebaseInitProvider` stays enabled: `MyApp.onCreate` calls
 * `FirebaseAnalytics.getInstance()`, which throws if FirebaseApp was not initialised. Billing
 * (Play Billing, the Upgrade Center), shortcuts, notifications, the media/download notifiers
 * and every per-service connection are untouched. The app's first-party calls to
 * nzb360.com (account status, license validation, credits and Feature Bounties, which hash
 * the device's Google account names) are part of the app's own entitlement flow, not a third
 * party, and are not changed here.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops nzb360's Firebase Analytics event reporting and turns off Google " +
        "Analytics, Crashlytics and Firebase Sessions collection. Removes the advertising-ID " +
        "and Play installer-attribution permissions. Billing, shortcuts and the rest of the " +
        "app keep working.",
    default = true,
) {
    compatibleWith(NZB360)

    dependsOn(trackingManifestPatch)

    execute {
        // `applyDataCollectionEnabled(Context, boolean)` is an instance method, so p0 is the
        // Companion; p2 is the collection flag the body then reads everywhere.
        ApplyDataCollectionEnabledFingerprint.method.addInstructions(0, "const/4 p2, 0x0")
        FirebaseLogEventFingerprint.method.returnEarlyVoid()
        SettingsReloadFingerprint.method.forceAnalyticsToggleOff()
    }
}
