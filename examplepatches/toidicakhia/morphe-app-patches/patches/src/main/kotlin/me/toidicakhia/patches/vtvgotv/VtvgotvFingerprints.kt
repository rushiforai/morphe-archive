package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Startup/welcome ad controller in 13.01.01 (obfuscated to Lm9;). The
 * constructor resolves the welcome TVC config and starts the IMA session;
 * pinned by its "StartupAdvertisement" logger and resolve log literal.
 */
internal object StartupAdControllerConstructorFingerprint : Fingerprint(
    definingClass = "Lm9;",
    name = "<init>",
    parameters = listOf("Ler;", "Lk10;", "Lr88;", "Lic3;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "startup_ad resolve hasTag=true skipTimeSec="
        } == true
    },
)

/**
 * VAST ad config repository in 13.01.01 (obfuscated to Lb9;). Every video ad
 * tag, including the startup ad and in-player pre/mid-roll, comes from this
 * single display/v21.0/advertisement request. Returning null makes playback
 * skip ads and prevents the request entirely.
 */
internal object DisplayAdConfigFingerprint : Fingerprint(
    definingClass = "Lb9;",
    name = "a",
    parameters = listOf("Lcq5;", "Lgb1;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "no_ad reason=empty_data id="
        } == true
    },
)

/**
 * In-player commerce/product ad repository in 13.01.01 (obfuscated to
 * Lsy0;). It calls advertiser/v21.0/ads and maps the returned products into
 * the player's overlay/banner slots. Returning an empty list hides them and
 * avoids the network call.
 */
internal object CommerceAdFetcherFingerprint : Fingerprint(
    definingClass = "Lsy0;",
    name = "a",
    parameters = listOf("Lcq5;", "Leb1;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "advertiser.ads"
        } == true
    },
)

/**
 * App event tracker in 13.01.01 (obfuscated to Lr88;). Every analytics event
 * passes through this method, which adds the device/session identifiers and
 * forwards the map to Firebase Analytics. No-oping it drops app events before
 * any provider sees them without touching push messaging.
 */
internal object TrackingEventFingerprint : Fingerprint(
    definingClass = "Lr88;",
    name = "a",
    parameters = listOf("Lh3;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        }?.toSet()
        strings != null && "device_id" in strings && "vtvgo_next_id" in strings
    },
)

/**
 * VTVgoApplication Firebase startup lambda in 13.01.01 (obfuscated into
 * Lpi8;->c). Its Crashlytics case checks Lpi1;->j() and, when collection
 * looks disabled, runs an inlined setCrashlyticsCollectionEnabled(true) that
 * overrides firebase_crashlytics_collection_enabled=false and turns Firebase
 * Sessions collection on. Pinned by that check plus the preference key the
 * inlined override writes.
 */
internal object CrashlyticsStartupEnableFingerprint : Fingerprint(
    definingClass = "Lpi8;",
    name = "c",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val checksCollectionGate = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lpi1;" && reference.name == "j"
            } == true
        } == true
        val writesCollectionFlag = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "firebase_crashlytics_collection_enabled"
        } == true
        checksCollectionGate && writesCollectionFlag
    },
)

/**
 * Analytics DI provider lambda in 13.01.01 (synthesized into Lac1;->l). It
 * obtains FirebaseAnalytics and queues setAnalyticsCollectionEnabled(true),
 * overriding the manifest's firebase_analytics_collection_enabled=false; the
 * patch flips that Boolean.TRUE to FALSE so the runtime API agrees with the
 * manifest instead of re-enabling collection.
 */
internal object FirebaseAnalyticsEnableFingerprint : Fingerprint(
    definingClass = "Lac1;",
    name = "l",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val methods = method.implementation?.instructions?.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
            }
        }?.toSet()
        methods != null &&
            "Lcom/google/firebase/analytics/FirebaseAnalytics;->getInstance(Landroid/content/Context;)Lcom/google/firebase/analytics/FirebaseAnalytics;" in methods &&
            "Lko9;-><init>(Ldr9;Ljava/lang/Boolean;)V" in methods
    },
)

/**
 * Manual Sentry options callback in 13.01.01 (synthesized into Lem4;). It
 * installs the sentry.vtvdigital.org DSN and tracing configuration; disabling
 * the SDK here keeps crash/trace uploads off even though VTVgoApplication
 * still calls SentryAndroid.init.
 */
internal object SentryOptionsFingerprint : Fingerprint(
    definingClass = "Lem4;",
    name = "k",
    parameters = listOf("Lio/sentry/SentryOptions;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(
                "sentry.vtvdigital.org",
            ) == true
        } == true
    },
)

/**
 * Force-update severity calculation in 13.01.01 (shared Kotlin utility,
 * obfuscated to Lo89;->I). Returns NONE/SOFT/HARD from the remote min/latest
 * version codes and the build's version code. Both the startup gate and
 * MainActivity call this same method.
 */
internal object ForceUpdateLevelFingerprint : Fingerprint(
    definingClass = "Lo89;",
    name = "I",
    parameters = listOf("Ljr2;", "I"),
    returnType = "Lkr2;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Single signing-certificate SHA-1 producer in 13.01.01 (GMS common util,
 * obfuscated to Lvk1;->E). Firebase Installations, Remote Config and FCM
 * read this digest for X-Android-Cert. Pinned by the "SHA1" algorithm literal
 * and PackageInfo.signatures read.
 */
internal object FirebaseCertDigestFingerprint : Fingerprint(
    definingClass = "Lvk1;",
    name = "E",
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
                reference.definingClass == "Landroid/content/pm/PackageInfo;" && reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)

/**
 * Account-plan check in 13.01.01 (obfuscated to Lk10;->j). It checks whether
 * the SharedPreferences "plans" list is non-empty; several screens use it to
 * skip preview-trial locks and subscription prompts.
 */
internal object HasAnyActivePlanFingerprint : Fingerprint(
    definingClass = "Lk10;",
    name = "j",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "plans"
        } == true
    },
)

/**
 * Specific-plan check in 13.01.01 (obfuscated to Lk10;->k(List)). It returns
 * true when any requested plan ID is present in the stored "plans" list.
 * Pinned by its "User hasActivePlan " log literal.
 */
internal object HasActivePlanListFingerprint : Fingerprint(
    definingClass = "Lk10;",
    name = "k",
    parameters = listOf("Ljava/util/List;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "User hasActivePlan "
        } == true
    },
)

/**
 * Quality-option lock predicate in 13.01.01 (Lmn8;->a). The picker model
 * stores required plan IDs in lockedContentIds and a() reports whether that
 * list is present; returning false unlocks the 1080p/2K/4K rows.
 */
internal object QualityOptionLockFingerprint : Fingerprint(
    definingClass = "Lmn8;",
    name = "a",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Lmn8;" && reference.name == "b"
            } == true
        } == true
    },
)

/**
 * Player engine constructor in 13.01.01 (obfuscated to Lnp1;). It applies
 * the low-RAM 1280x720 video-track cap and stores the 720p auto-quality cap;
 * pinned by its "init: low-RAM device" log literal.
 */
internal object PlayerEngineConstructorFingerprint : Fingerprint(
    definingClass = "Lnp1;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Li12;", "Ltx5;", "Lnr;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lmg4;" && reference.name == "w"
            } == true
        } == true
    },
)
