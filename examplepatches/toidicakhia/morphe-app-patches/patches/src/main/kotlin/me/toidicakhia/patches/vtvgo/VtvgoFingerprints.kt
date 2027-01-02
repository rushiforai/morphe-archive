package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * BetterPlayer accepts a VAST tag through the "attachAds" platform-channel
 * method and wraps the content media source in an IMA AdsMediaSource.
 * No-oping this method plays the content directly.
 */
internal object BetterPlayerAttachAdsFingerprint : Fingerprint(
    definingClass = "Luz/shs/better_player_plus/BetterPlayer;", name = "attachAds",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * IMA AdsLoader.requestAds implementation in 13.01.01 (obfuscated to Lu46;,
 * unchanged from 12.12.27). It is called from the Pigeon handler, which
 * catches the PlatformException (Lrs1; in 13.01.01) and returns it to Dart.
 */
internal object ImaAdsLoaderRequestAdsFingerprint : Fingerprint(
    definingClass = "Lu46;",
    name = "c",
    parameters = listOf("Lx8;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Ljava/util/UUID;" && reference.name == "randomUUID"
                } == true
        } == true
    },
)

/**
 * IMA AdsLoader.requestStreamAds implementation for live streams.
 */
internal object ImaAdsLoaderRequestStreamAdsFingerprint : Fingerprint(
    definingClass = "Lu46;",
    name = "d",
    parameters = listOf("Lxm4;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Ljava/util/UUID;" && reference.name == "randomUUID"
                } == true
        } == true
    },
)

/**
 * R8-synthesized Runnable shared by the Flutter Firebase plugin to apply
 * setAnalyticsCollectionEnabled / setCrashlyticsCollectionEnabled /
 * setPerformanceCollectionEnabled, obfuscated to Lvs1; in 13.01.01. The
 * constructor argument is stored in the boolean field "I"; forcing it to
 * false keeps all collectors disabled even when Dart explicitly enables them.
 */
internal object FirebaseCollectionToggleFingerprint : Fingerprint(
    definingClass = "Lvs1;",
    name = "run",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? FieldReference)?.let { reference ->
                    reference.definingClass == "Lvs1;" && reference.name == "I" && reference.type == "Z"
                } == true
        } == true
    },
)

internal object SetTrackParametersFingerprint : Fingerprint(name = "setTrackParameters",
    definingClass = "Luz/shs/better_player_plus/BetterPlayer;", returnType = "V", parameters = listOf("I", "I", "I"))

internal object BetterPlayerSetDataSourceFingerprint : Fingerprint(
    definingClass = "Luz/shs/better_player_plus/BetterPlayer;",
    name = "setDataSource",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
        "Ljava/util/Map;",
        "Z",
        "J",
        "J",
        "J",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Luz/shs/better_player_plus/drm/DrmConfiguration;",
        "Ljava/lang/String;",
        "Z",
    ),
)

internal object BetterPlayerConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Landroid/content/Context;",
        "Ldg1;",
        "Lio/flutter/view/TextureRegistry\$SurfaceProducer;",
        "Luz/shs/better_player_plus/CustomDefaultLoadControl;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
    ),
    returnType = "V",
    custom = { _, classDef -> classDef.type == "Luz/shs/better_player_plus/BetterPlayer;" },
)

internal object BetterPlayerDisposeFingerprint : Fingerprint(definingClass = "Luz/shs/better_player_plus/BetterPlayer;",
    name = "dispose", parameters = emptyList(), returnType = "V")

internal object MainFlutterActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lvn/vtv/vtvgo/MainFlutterActivity;", name = "onResume", parameters = emptyList(), returnType = "V")

/**
 * package_info_plus plugin, obfuscated to Llj3; in 13.01.01. Its onMethodCall
 * "getAll" branch builds the result map Dart reads as PackageInfo: "version"
 * from PackageInfo.versionName and "buildNumber" from getLongVersionCode() /
 * versionCode, then hands the map to MethodChannel.Result.success. The string
 * literals pin this method even though the class name is obfuscated.
 */
internal object PackageInfoPluginOnMethodCallFingerprint : Fingerprint(
    definingClass = "Llj3;",
    name = "onMethodCall",
    parameters = listOf(
        "Lio/flutter/plugin/common/MethodCall;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        }
        strings != null && "getAll" in strings && "version" in strings && "buildNumber" in strings
    },
)

/**
 * The single producer of the signing-certificate SHA-1 digest in 13.01.01
 * (GMS/Firebase common util, obfuscated to Li67;). Every consumer (Firebase
 * Installations, Remote Config fetch, FCM, Firebase Auth) reads the digest
 * from this method and hex-encodes it into the X-Android-Cert header, so
 * replacing its result covers all of them. Pinned by the "SHA1" digest
 * algorithm literal and the PackageInfo.signatures field read.
 */
internal object FirebaseCertDigestFingerprint : Fingerprint(
    definingClass = "Li67;",
    name = "a",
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
 * GoogleApiAvailability.isGooglePlayServicesAvailable(Context, int) in
 * 13.01.01 (GMS common, obfuscated to Lg52;). The google_sign_in_android
 * plugin and CredentialProviderPlayServicesImpl both gate on this result,
 * so returning SUCCESS (0) makes them talk to the MicroG vendor package
 * (after the package-string rewrite) instead of requiring real Google Play
 * services. Pinned by the "GooglePlayServicesUtil" log tag plus the
 * "com.google.android.gms" and "com.google.android.gms.version" literals.
 */
internal object VtvgoGooglePlayServicesCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
        "com.google.android.gms.version",
    ),
)

/**
 * GoogleApiAvailability.ensureAllServicesAvailable equivalent in 13.01.01:
 * Lg52;->d(Context) runs the check above against a minimum GMS version and
 * throws when it reports an error. The 1-parameter signature differs from
 * other apps' two-parameter variant because the minimum version is baked
 * into the method body. Pinned by its error log literal.
 */
internal object VtvgoServiceCheckFingerprint : Fingerprint(accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V", parameters = listOf("Landroid/content/Context;"),
    strings = listOf("GooglePlayServices not available due to error "))

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice in 13.01.01
 * (credentials core, obfuscated to Lsx0;). The credential factory prefers
 * this Android 14+ system Credential Manager provider when it reports
 * available; returning false forces the factory back to the Play Services
 * provider, whose GMS intents are rewritten to the MicroG vendor package.
 * Pinned by the Build.VERSION.SDK_INT availability check.
 */
internal object VtvgoFrameworkCredentialProviderFingerprint : Fingerprint(
    definingClass = "Lsx0;",
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/os/Build\$VERSION;" && reference.name == "SDK_INT"
            } == true
        } == true
    },
)

/**
 * Firebase DataTransport's CCT HTTP upload in 13.01.01 (R8-merged into the
 * synthetic class Lvs0;). It POSTs gzipped JSON batches to
 * firebaselogging.googleapis.com with a "datatransport/3.3.0 android/"
 * User-Agent for Firebase Analytics/Crashlytics and Play Billing telemetry.
 * Pinned by the POST and User-Agent string literals.
 */
internal object VtvgoCctUploadFingerprint : Fingerprint(
    definingClass = "Lvs0;",
    name = "b",
    parameters = listOf("Lnl;"),
    returnType = "Lmb0;",
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        }.orEmpty()
        "POST" in strings && "datatransport/3.3.0 android/" in strings
    },
)
