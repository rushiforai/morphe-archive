package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ---------------------------------------------------------------------------
// Wiinvent ads (TV360 SmartTV uses Wiinvent's Android TV IMA/VMAP integration)
// ---------------------------------------------------------------------------

/**
 * Remote Wiinvent enable switch in 6.5. Returning 0 makes the app skip the
 * startup welcome ad, disable banner eligibility and cancel the ad tracking
 * worker. In-stream ads are gated separately in [InStreamAdsSetupFingerprint].
 */
internal object WiinventConfigEnableFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/network/model/WiinventConfig;",
    name = "getEnable",
    parameters = emptyList(),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Lcom/viettel/tv360/tv/network/model/WiinventConfig;" &&
                    reference.name == "enable" &&
                    reference.type == "I"
            } == true
        } == true
    },
)

/**
 * In-stream ad setup in 6.5 (`playerV2.c.o(boolean)`). It builds the
 * AdsRequestData stored in `playerV2.c.t`, initializes the Wiinvent/IMA ad
 * loader through `D4.xImMz.e(...)` and marks the stream as playing an ad.
 * The player's `p(Uri, int)` wraps the content media source in
 * `AdsMediaSource` only when that field is non-null, so returning early
 * removes pre-roll and mid-roll ads without touching playback.
 */
internal object InStreamAdsSetupFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/media/playerV2/c;",
    name = "o",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "LD4/xImMz;" &&
                    reference.name == "e" &&
                    reference.parameterTypes.size == 10
            } == true
        } == true
    },
)

// ---------------------------------------------------------------------------
// Server-driven update prompts
// ---------------------------------------------------------------------------

private const val APP_SETTINGS_TYPE = "Lcom/viettel/tv360/tv/network/sModel/AcQh0;"

/**
 * `AcQh0.b()` returns the raw `isForceUpdateApp` flag used by the home
 * activity broadcast receiver to show the blocking update dialog.
 */
internal object AppSettingsForceUpdateFlagFingerprint : Fingerprint(
    definingClass = APP_SETTINGS_TYPE,
    name = "b",
    parameters = emptyList(),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == APP_SETTINGS_TYPE &&
                    reference.name == "k" &&
                    reference.type == "I"
            } == true
        } == true
    },
)

/**
 * `AcQh0.k()` reports whether `isForceUpdateApp` is set; the splash flow
 * shows a non-cancelable dialog when true.
 */
internal object AppSettingsForceUpdatePredicateFingerprint : Fingerprint(
    definingClass = APP_SETTINGS_TYPE,
    name = "k",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == APP_SETTINGS_TYPE &&
                    reference.name == "k" &&
                    reference.type == "I"
            } == true
        } == true
    },
)

/**
 * `AcQh0.l()` reports whether `isUpdateApp` is set; the splash flow shows a
 * dismissible update prompt when true.
 */
internal object AppSettingsUpdatePromptFingerprint : Fingerprint(
    definingClass = APP_SETTINGS_TYPE,
    name = "l",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == APP_SETTINGS_TYPE &&
                    reference.name == "j" &&
                    reference.type == "I"
            } == true
        } == true
    },
)

// ---------------------------------------------------------------------------
// Analytics / telemetry
// ---------------------------------------------------------------------------

/** WorkManager worker that uploads TV360 KPI logs. */
internal object KpiLogWorkerFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/logKPI/SendLogKPIWorker;",
    name = "doWork",
    parameters = emptyList(),
    returnType = "Landroidx/work/ListenableWorker\$Result;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/** WorkManager worker that uploads queued API error logs. */
internal object ApiErrorLogWorkerFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/screen/workers/SendLogAPIErrorWorker;",
    name = "doWork",
    parameters = emptyList(),
    returnType = "Landroidx/work/ListenableWorker\$Result;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/** Periodic WorkManager worker that uploads queued API error logs. */
internal object ApiErrorPeriodicLogWorkerFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/screen/workers/SendLogAPIErrorPeriodicallyWorker;",
    name = "doWork",
    parameters = emptyList(),
    returnType = "Landroidx/work/ListenableWorker\$Result;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/** WorkManager worker that posts Bitmovin player analytics events. */
internal object BitmovinAnalyticsWorkerFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/tv/media/bitmovin/BitmovinAnalyticsWorker;",
    name = "doWork",
    parameters = emptyList(),
    returnType = "Landroidx/work/ListenableWorker\$Result;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "https://analytics-ingress-global.bitmovin.com/analytics"
        } == true
    },
)

// ---------------------------------------------------------------------------
// Firebase signing-certificate digest
// ---------------------------------------------------------------------------

/**
 * GMS helper that hashes the app's first signing certificate with SHA-1 and
 * returns the raw digest bytes. Firebase Installations, Remote Config and FCM
 * read `X-Android-Cert` from this method.
 */
internal object FirebaseCertDigestFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/util/AndroidUtilsLight;",
    name = "getPackageCertificateHashBytes",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val hasSha1Literal = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "SHA1"
        } == true
        val readsSignatures = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/content/pm/PackageInfo;" &&
                    reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)
