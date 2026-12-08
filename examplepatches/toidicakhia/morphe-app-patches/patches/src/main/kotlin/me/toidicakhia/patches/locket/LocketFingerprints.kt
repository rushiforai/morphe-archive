package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/** OkHttp 5 enforces configured pins here. Locket ships no pins, but stub it defensively. */
val LocketCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "b",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** OkHttp's default hostname verifier; return true so a proxy hostname is accepted. */
val LocketOkHostnameVerifierFingerprint = Fingerprint(
    definingClass = "Lokhttp3/internal/tls/OkHostnameVerifier;",
    name = "verify",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljavax/net/ssl/SSLSession;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Methods that compute the X-Android-Cert header from the APK signing certificate. */
private val certProducers = listOf(
    "LKd/c;" to "g",                                                       // Firebase Installations
    "Lcom/google/firebase/remoteconfig/internal/e;" to "l",                // Remote Config
    "Lcom/google/firebase/remoteconfig/internal/ConfigFetchHttpClient;" to "i",
    "LKc/p;" to "d",                                                       // App Check
    "Lcom/google/android/gms/internal/firebase-auth-api/zzaen;" to "zza"  // Firebase Auth
)

val locketCertProducerFingerprints = certProducers.map { (owner, methodName) ->
    Fingerprint(
        definingClass = owner,
        name = methodName,
        parameters = emptyList(),
        returnType = "Ljava/lang/String;",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
    )
}

/** Locket's single React Native host. Used to install the Extra menu entry point. */
internal object LocketMainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Runs once when the React Native host activity is created. */
internal object LocketMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Receives the synthetic profile-menu deep link while Locket is running. */
internal object LocketMainActivityOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** React Native's modal helper decides whether to set FLAG_SECURE on the dialog. */
internal object LocketModalSecureWindowFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/views/modal/ReactModalHostView;",
    name = "e",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Firebase Functions' callable dispatcher; the username fallback hooks it. */
internal object LocketFunctionsCallFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/functions/b;",
    name = "j",
    parameters = listOf(
        "Ljava/net/URL;",
        "Ljava/lang/Object;",
        "LCd/q;",
        "LCd/p;"
    ),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** React Native Firebase Storage's file-upload entry point. */
internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/storage/ReactNativeFirebaseStorageModule;",
    name = "putFile",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "I",
        "Lcom/facebook/react/bridge/Promise;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Sentry's screenshot attachment setter; the privacy patch makes it a no-op. */
internal object LocketSentryAttachScreenshotFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroidOptions;",
    name = "setAttachScreenshot",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Initializes the Extra settings before React Native reads module constants. */
internal object LocketMainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/MainApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/**
 * VisionCamera's shutter-sound decision. It returns true when the system
 * requires the shutter click (JP/KR) or when the capture asks for it.
 */
internal object LocketPhotoShutterSoundFingerprint : Fingerprint(
    definingClass = "LNf/o;",
    name = "F",
    parameters = listOf("Lcom/margelo/nitro/camera/CapturePhotoSettings;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Locket's repeating widget-refresh alarm scheduler. */
internal object LocketWidgetAlarmConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/c;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/** Starts the repeating widget-refresh alarm. */
internal object LocketWidgetAlarmStartFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/c;",
    name = "a",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Maps VisionCamera's MirrorMode enum to CameraX's mirror flag. */
internal object LocketMirrorModeValueFingerprint : Fingerprint(
    definingClass = "LGf/f;",
    name = "a",
    parameters = listOf("Lcom/margelo/nitro/camera/MirrorMode;"),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/** React Native's font loader; every family/style request passes through it. */
internal object LocketReactFontLoaderFingerprint : Fingerprint(
    definingClass = "LS8/a\$b;",
    name = "b",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Landroid/content/res/AssetManager;"
    ),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** VisionCamera's photo-output options; supplies the JPEG quality to CameraX. */
internal object LocketPhotoOutputGetQualityFingerprint : Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/PhotoOutputOptions;",
    name = "getQuality",
    parameters = emptyList(),
    returnType = "D",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Blocking synchronous React method that applies Locket's camera overrides. */
internal object LocketCameraConfigSetOverridesFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/CameraConfig/CameraConfigModule;",
    name = "setCaptureOverrides",
    parameters = listOf(
        "Ljava/lang/String;",
        "D",
        "D",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** VisionCamera's video-output options; the recorder reads this before recording. */
internal object LocketVideoOutputGetEnableAudioFingerprint : Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/VideoOutputOptions;",
    name = "getEnableAudio",
    parameters = emptyList(),
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Locket's legacy React package; this list supplies NativeModules to JS. */
internal object LocketReactPackageCreateNativeModulesFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/p;",
    name = "createNativeModules",
    parameters = listOf("Lcom/facebook/react/bridge/ReactApplicationContext;"),
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Media3 encoder factory constructor used by the crop transformer. */
internal object LocketVideoEncoderFactoryInitFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/transformer/n;",
    name = "<init>",
    parameters = listOf("Landroidx/media3/transformer/n\$b;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/** Media3 crop entry point for recorded videos. */
internal object LocketVideoTransformerCropFingerprint : Fingerprint(
    definingClass = "Lcom/locket/Locket/VideoTransformer;",
    name = "cropVideo",
    parameters = listOf(
        "Ljava/lang/String;",
        "D",
        "D",
        "Lcom/facebook/react/bridge/Promise;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** RNFirebaseConfigModule's synchronous constants map. */
internal object LocketRemoteConfigGetConstantsFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/config/ReactNativeFirebaseConfigModule;",
    name = "getConstants",
    parameters = emptyList(),
    returnType = "Ljava/util/Map;",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Nitro Camera's controller zoom entry point (`setZoom(double): Promise`). */
internal object LocketCameraSetZoomFingerprint : Fingerprint(
    name = "setZoom",
    parameters = listOf("D"),
    returnType = "Lcom/margelo/nitro/core/Promise;",
    filters = listOf(opcode(Opcode.NEW_INSTANCE))
)

/** Vision Camera's default-camera selector, called by useCameraDevice(position). */
internal object LocketDefaultCameraFingerprint : Fingerprint(
    definingClass = "LFf/J;",
    name = "a",
    parameters = listOf(
        "Ls0/n;",
        "Lcom/margelo/nitro/camera/TargetCameraPosition;"
    ),
    returnType = "LP/u;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/** Locket's native analytics facade; every event method writes to Firebase/Amplitude. */
internal object LocketNativeAnalyticsFingerprint : Fingerprint(
    definingClass = "Ljf/b;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/** Amplitude's obfuscated `initialize(Context, apiKey)` implementation. */
internal object LocketAmplitudeInitializeFingerprint : Fingerprint(
    definingClass = "Lq6/g;",
    name = "Q",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Lq6/g;",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** AppsFlyer's two native React methods that start the SDK. */
internal object LocketAppsFlyerInitCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;",
    name = "initSdkWithCallBack",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Callback;",
        "Lcom/facebook/react/bridge/Callback;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

internal object LocketAppsFlyerInitPromiseFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;",
    name = "initSdkWithPromise",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Sentry's native bridge entry points. */
internal object LocketSentryInitFingerprint : Fingerprint(
    definingClass = "Lio/sentry/react/RNSentryModule;",
    name = "initNativeSdk",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

internal object LocketSentryCaptureEnvelopeFingerprint : Fingerprint(
    definingClass = "Lio/sentry/react/RNSentryModule;",
    name = "captureEnvelope",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** React Native Firebase's early Crashlytics provider; it runs before FirebaseApp. */
internal object LocketRNFBCrashlyticsInitFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/** Whether RNFB auto-collects crashes; also drives the Sessions subscriber check. */
internal object LocketRNFBCrashlyticsEnabledFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;",
    name = "a",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** Crashlytics' authoritative data-collection check, also used by Sessions. */
internal object LocketCrashlyticsDataCollectionFingerprint : Fingerprint(
    definingClass = "LXc/F;",
    name = "d",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.DECLARED_SYNCHRONIZED)
)

/** Firebase Sessions' manifest-backed settings provider. */
internal object LocketSessionConfigFingerprint : Fingerprint(
    definingClass = "Lle/b;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketSessionEnabledFingerprint : Fingerprint(
    definingClass = "Lle/b;",
    name = "a",
    parameters = emptyList(),
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

internal object LocketSessionSamplingRateFingerprint : Fingerprint(
    definingClass = "Lle/b;",
    name = "c",
    parameters = emptyList(),
    returnType = "Ljava/lang/Double;",
    accessFlags = listOf(AccessFlags.PUBLIC)
)
