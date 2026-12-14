package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.literal
import app.morphe.patcher.string

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Chat message unsend-window check in 2.4.1: own message within 24 hours.
 * The Unsend any message patch drops the window while keeping ownership.
 */
internal object LocketUnsendWindowFingerprint : Fingerprint(
    definingClass = "Le5h;",
    name = "G",
    parameters = listOf(
        "Lmf4;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Gold badge switch state (`GoldBadgeSwitchState` in 2.4.1): server value
 * plus the pending local toggle. The Gold badge patch keeps the local
 * toggle authoritative while it is pending.
 */
internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lwp6;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * History reaction sender in 2.4.1. Its suspend body launches the shared
 * reactToMoment coroutine; the History-reaction patch marks that launch.
 */
internal object LocketHistoryReactionSenderFingerprint : Fingerprint(
    definingClass = "Lwc;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("expanded_picker"))
)

/**
 * ReactToMoment request (`n9c` in 2.4.1) synthetic constructor. The
 * History-reaction patch sets `from_memory` here when the request was
 * launched from History.
 */
internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Ln9c;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lfog;",
        "Lfog;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * App theme holder in 2.4.1. Its static `b` field is the Gold accent colour
 * (an ARGB packed long); the Gold colour patch overwrites it during class
 * initialization.
 */
internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lbf9;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

/**
 * Media3 player volume handler in 2.4.1. One case writes the volume field of
 * the player wrapper; the Unmute patch forces it to 1.0.
 */
internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lxo9;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Generic Firebase callable invoker in 2.4.1 (`callable(name, jsonData)`).
 * The username-search patch intercepts `getUserByUsername` here.
 */
internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Lkp5;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lal3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Firebase Functions App Check token provider in 2.4.1 (`Llm5;->W`, the
 * flattened `FirebaseAppCheckTokenProvider.getToken`). Every callable starts
 * here and pays a Play Integrity exchange when no token is cached; the
 * Play Integrity bypass patch short-circuits it with the placeholder token
 * once the build is known to be unable to obtain a real one.
 */
internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Llm5;",
    name = "d0",
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
)

/**
 * Native share-image composer in 2.4.1: decodes the share watermark, scales
 * it and draws it onto the shared image. Identified by the output file name
 * prefix it writes.
 */
internal object LocketShareComposerFingerprint : Fingerprint(
    definingClass = "Lfk;",
    filters = listOf(string("Locket-share-"))
)

/**
 * Group-chat mark-as-read flow in 2.4.1. It builds the `markAsRead` command
 * at two sites; Ghost mode for chat returns CONFIRMED there instead of
 * sending the read receipt.
 */
internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Loc;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Lal3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Merged coroutine lambda that sends the `markMomentAsViewed` callable in
 * 2.4.1. Ghost mode for Lockets returns early right before the callable name
 * is loaded.
 */
internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Lgr5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("markMomentAsViewed"))
)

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
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * The single producer of the signing-certificate SHA-1 digest in 2.4.1. Every
 * consumer (Firebase Installations, Remote Config fetch, App Check, Firebase
 * Auth) reads the digest from this method and hex-encodes it into the
 * X-Android-Cert header, so replacing its result covers all of them. The class
 * is R8-flattened in 2.4.1.
 */
val LocketCertDigestFingerprint = Fingerprint(
    definingClass = "Ltb8;",
    name = "r",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * The Support-section lambda in Locket's profile/settings sheet (2.4.1).
 * It renders Help Center, Parent Center, Safety Center, suggestions and the
 * report-a-problem row through `wzf.c`.
 */
internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lzg6;",
    name = "invoke",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;"
)

/**
 * Locket's single host activity (2.4.1 native rewrite). Used to track the
 * activity that opens the Extra menu and to keep the deep-link fallback.
 */
internal object LocketMainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Runs once when the host activity is created. */
internal object LocketMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Receives the synthetic Extra deep link while Locket is running. */
internal object LocketMainActivityOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/** Sentry's screenshot attachment setter; the privacy patch makes it a no-op. */
internal object LocketSentryAttachScreenshotFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroidOptions;",
    name = "setAttachScreenshot",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/**
 * Initializes the Extra settings at process start, before the native feature
 * configuration snapshot is built. In 2.4.1 the application class is
 * `com.locket.app.LocketApplication`.
 */
internal object LocketMainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/LocketApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Builds the native feature-configuration snapshot (`q85`) from the
 * FirebaseRemoteConfig values. The returned snapshot backs every native
 * feature-gate read (`q85.a(key)` / `q85.b(key)`), so injecting Extra
 * overrides into its map before construction replaces the old React Native
 * `getConstants()` bridge. The class is R8-flattened in 2.4.1; the parameter
 * type is the flattened FirebaseRemoteConfig holder and the return type is the
 * flattened snapshot class.
 */
internal object LocketConfigSnapshotFingerprint : Fingerprint(
    definingClass = "Lto0;",
    name = "t0",
    parameters = listOf("Lat5;"),
    returnType = "Lq85;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Widget-refresh alarm scheduling in the merged `dd0` lambda: both alarm
 * branches enqueue the periodic work (`widget_refresh_hold`) and call
 * `AlarmManager.setRepeating` with the stock eight-minute interval. The
 * interval appears three times as a wide literal: once before the dispatch
 * (the first-trigger offset shared by both branches) and once per branch
 * (the repeat interval).
 */
internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(
    definingClass = "Ldd0;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("widget_refresh_periodic"))
)

/**
 * Compose's resource-font resolver in 2.4.1: creates the Typeface for a
 * bundled `font/...` resource. The Custom font patch substitutes the chosen
 * system font here.
 */
internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Lds6;",
    name = "c",
    parameters = listOf("Lhuc;"),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * The native camera state (`CameraState` in 2.4.1). Its fourth constructor
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch rewrites that first value.
 */
internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Li62;",
    name = "<init>",
    parameters = listOf(
        "Lm32;",
        "Lt22;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Ll92;",
        "Ljava/lang/Boolean;",
        "Z",
        "Ldh2;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * The native camera controller (`CameraController` in 2.4.1). Its second
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch chooses the lens every new controller starts with here.
 */
internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Li92;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Ln22;",
        "Lfo0;",
        "Lt22;",
        "Z",
        "Lkh2;",
        "Ldh2;",
        "Lva4;",
        "Lz52;",
        "Lvh;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the feature-gate status map in 2.4.1 (`FeatureGate` enum to status).
 * The Record video patch flips the video gates in the returned map.
 */
internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Lmpg;",
    name = "U",
    parameters = listOf("Lq85;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * GoldAccess data-class constructor in 2.4.1. Parameters 5 and 6 (wide longs)
 * are the standard/gold video duration limits in milliseconds; the Record
 * video patch sets both to the maximum recording time chosen in Locket
 * Extra here so every construction path (including the stock default
 * instance) carries the chosen limit.
 */
internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lep6;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Lcr6;",
        "Ljava/lang/Long;",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Recording-start validation in 2.4.1: the requested video duration must be
 * within 500..10000 ms before it is handed to the recorder output options.
 * The Record video patch raises the upper bound to 60001.
 */
internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Li92;",
    filters = listOf(literal(10001))
)

/**
 * Capture-trigger validation in 2.4.1: the requested video duration must be
 * within 500..10000 ms before a capture starts. Raised alongside the
 * recording-start bound in `i92`.
 */
internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Lxh2;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

/**
 * Capture-state constructor in 2.4.1 (`CaptureState` in 2.4.1). Its
 * `videoDurationMillis` long parameter defaults to 2500 through the
 * synthetic constructor all callers use; the Record video patch sets it
 * to the maximum recording time chosen in Locket Extra here.
 */
internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Lel2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lhlb;",
        "Ls79;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Leyb;",
        "Z",
        "Z",
        "Lm9g;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the GoldAccess value in 2.4.1 from the subscriber state and the
 * feature-configuration snapshot. The Record video patch extends the video
 * duration limits in the returned value.
 */
internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Lmpg;",
    name = "S",
    parameters = listOf("Lq85;", "Lzp6;"),
    returnType = "Lep6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Camera session methods in 2.4.1 that configure the still-capture output,
 * including the hardcoded JPEG quality. The class is R8-flattened; the string
 * anchor is the capture-config validation key.
 */
internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Li92;",
    filters = listOf(string("jpegQuality"))
)

/**
 * Builds the resolved device camera settings from the native camera config
 * (`CameraConfig` to `DeviceCameraSettings` in 2.4.1). Every resolved-settings
 * return site is adjusted by the settings-aware helper. The classes are
 * R8-flattened in 2.4.1.
 */
internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lqz1;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Lva4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * CameraX's zoom-ratio setter implementation in 2.4.1. It rejects requests
 * outside the lens range; the clamp patch pulls requests into range first.
 * The class is R8-flattened.
 */
internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Lzz1;",
    name = "e",
    parameters = listOf("F"),
    returnType = "Lh59;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Chat message action item (`MessageAction` in 2.4.1). Its `enabled` flag is
 * the fifth constructor parameter; the unsend patch rewrites it for the
 * "unsend" action.
 */
internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Lku9;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Amplitude's track entry point in 2.4.1 (`Amplitude.track(name, properties)`
 * with default arguments lowered to this static helper). Guarding it keeps
 * events from being enqueued while telemetry is blocked.
 */
internal object LocketAmplitudeTrackFingerprint : Fingerprint(
    definingClass = "Lfu;",
    name = "j",
    parameters = listOf(
        "Lfu;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** AppsFlyer's native SDK init implementation in 2.4.1. */
internal object LocketAppsFlyerInitFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1ySDK;",
    name = "init",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Landroid/content/Context;"
    ),
    returnType = "Lcom/appsflyer/AppsFlyerLib;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Sentry Android's init entry point in 2.4.1. The SDK is R8-flattened; the
 * last parameters are the app's internal options holder, the environment
 * string and the sample rate, and the result is the app's Sentry facade.
 */
internal object LocketSentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lxyc;",
    name = "a",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Luka;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lpzd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Firebase Storage `putFile` in 2.4.1 (`StorageReference.putFile(Uri, metadata)`
 * returning the upload task; the SDK classes are R8-renamed). The Upload size
 * debug patch reports the local file size at this entry point.
 */
internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lwpe;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Llpe;"
    ),
    returnType = "Ldwf;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Friend-row composable (`sn1.i`) in 2.4.1. Its subtitle picks the mutual-
 * friends line when the mutual count is at least 1 and the username otherwise;
 * the Show usernames patch forces the username branch.
 */
internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lsn1;",
    name = "H",
    parameters = listOf(
        "Lih7;",
        "Leh7;",
        "Z",
        "Ltl6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Direct-message Firestore mapper (`go5.d`) in 2.4.1: parses a
 * `DirectMessageRecord` map into the UI `DirectMessage` model. The
 * `deleted_moment` flag is compared against `Boolean.TRUE` twice here; the
 * Keep unsent messages patch never matches it.
 */
/**
 * Group-update applier (`e87.invokeSuspend`) in 2.4.1: replays ledger
 * commands (including `messageDeleted` updates) onto the stored group
 * messages. The Keep unsent messages patch nulls the `instanceof` result
 * for the deleted-update branch so it is never applied.
 */
internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Le87;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Lgo5;",
    name = "e",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Lmf4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Caption text validator in 2.4.1 (`p0a.a`): rejects text longer than the
 * character limit or with more lines than the (multi-line) line limit. The
 * Unlimited captions patch raises both literal limits it hoists.
 */
internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lp0a;",
    name = "g",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Z",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Caption input sanitizer lambda in 2.4.1 (`tbb.invoke`): replaces newlines
 * and caps the incoming text at `Math.max(200, currentLength)` before the
 * shared validator runs. The Unlimited captions patch raises that literal.
 */
internal object LocketCaptionInputFilterFingerprint : Fingerprint(
    definingClass = "Ltbb;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

/**
 * Deleted-moments query in 2.4.1 (`yf4` case 3): fetches the
 * `users/{uid}/deleted_moments` Firestore subcollection for a batch of ids
 * and returns them as a set the History loader filters against. The Keep
 * deleted Lockets patch discards every id it collects.
 */
internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Lyf4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("deleted_moments"))
)

/**
 * Camera-control visibility animator in 2.4.1 (`e02.a`): wraps the flash
 * and zoom buttons in an AnimatedVisibility. The Microphone toggle patch
 * hooks its entry to mirror the flash button's visibility state.
 */
internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Le02;",
    name = "a",
    parameters = listOf(
        "Z",
        "La0a;",
        "Z",
        "Lwa3;",
        "Ltl6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Stock zoom button composable (`q92.a`) in 2.4.1: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
/**
 * CameraX zoom controller constructor (`zz1.<init>`) in 2.4.1. Its eighth
 * parameter is the zoom-state holder (`vtg`) carrying the lens range; the
 * Clamp patch captures the controller there so the zoom button can drive
 * it before the first pinch or toggle.
 */
internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Lzz1;",
    name = "<init>",
    parameters = listOf(
        "Lr32;",
        "Lk05;",
        "Lyx5;",
        "Lv16;",
        "Ldpe;",
        "Lskf;",
        "Lyi9;",
        "Lvtg;",
        "Laug;",
        "Lfw1;",
        "Lcyf;",
        "Lhyf;",
        "Lqag;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Native video transformer entry (`hjd.g`) in 2.4.1: (input file, output
 * file, poster file, duration millis, square size, continuation). The Skip
 * redundant video crop patch guards its first-entry branch and adjusts the
 * encoder settings it builds for the transcode path.
 */
/**
 * Camera library-import launch site (`h7.invokeSuspend` case 1) in 2.4.1:
 * builds the photo picker's request via `fy9.c()` and launches it. The
 * Upload videos patch widens that one request to images+videos.
 */
internal object LocketLibraryImportLaunchFingerprint : Fingerprint(
    definingClass = "Ln7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Picker result dispatcher (`hl.d`) in 2.4.1: a merged synthetic callback
 * whose mode 6 branch delivers the camera-library-import pick to the
 * camera screen's handler. The Upload videos patch intercepts that mode.
 */
internal object LocketLibraryPickResultFingerprint : Fingerprint(
    definingClass = "Lgm;",
    name = "i",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time local video preparation (`tvd.d`) in 2.4.1: copies the draft
 * video into the outgoing media directory, rejecting files >= 6 MB. The
 * Skip redundant video crop patch raises that limit for gallery imports.
 */
internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(
    definingClass = "Ltvd;",
    name = "d",
    parameters = listOf("Ls79;", "Ljava/lang/String;"),
    returnType = "Lo7g;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Upload-stage video size check (`ju2.invokeSuspend`) in 2.4.1: guards the
 * `upload_video` branch with the same 6 MB ceiling. Raised alongside the
 * other checks for gallery imports.
 */
internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Lju2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lhjd;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "J",
        "I",
        "Lbl3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Media3 audio encoder factory entry (`b14.d`) in 2.4.1: builds the audio
 * encoder from the requested format, defaulting its bitrate to 128 kbps
 * when the format carries none. The Skip redundant video crop patch
 * rewrites that format's bitrate with the staged adaptive audio rate.
 */
/**
 * Post-transform output validation (`he5.invokeSuspend`) in 2.4.1: rejects
 * outputs of 6 MB or more (`0x600000`) and non-square dimensions. The stock
 * recorder targets clips small enough to pass, but gallery imports are
 * transcoded down to the 10 MB Storage ceiling instead, so the byte check is
 * raised by the Skip redundant video crop patch.
 */
internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Lhe5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lb14;",
    name = "d",
    parameters = listOf(
        "Lr56;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "Lk04;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time video length check in 2.4.1 (`hk`, a send coroutine): the real
 * media duration is compared against the Gold allowance and the request is
 * aborted with "Gold access changed" when it is too long. The Skip redundant
 * video crop patch neutralises this single check for long gallery imports
 * without touching the shared GoldAccess limit used by the camera.
 */
internal object LocketSendDurationCheckFingerprint : Fingerprint(
    definingClass = "Lal;",
    filters = listOf(string("Gold access changed"))
)

/**
 * Stock zoom button composable (`q92.a`) in 2.4.1: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
internal object LocketZoomButtonFingerprint : Fingerprint(
    definingClass = "Lq92;",
    name = "a",
    parameters = listOf(
        "Ll92;",
        "Z",
        "Z",
        "La0a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ltl6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Upload-preparation bitmap writer (`qj7.V` in 2.4.1; `kc7.U` in 2.2.0):
 * scales the bitmap, writes it to a `.pending` file and compresses it to
 * JPEG/WebP. Used for both the full-size upload and its thumbnail. The
 * Auto-save sent moments patch copies the finished main file after this
 * writer moves it into place.
 */
internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lqj7;",
    name = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Ltbd;"
    ),
    returnType = "Li8d;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

/**
 * Draft-media processor (`tvd.c` in 2.4.1; `w8d.c` in 2.2.0): decodes the
 * captured media file, applies orientation/crop, scales it square and
 * compresses it to a `.pending` file for upload. The Auto-save sent
 * moments patch copies the finished file after this writer moves it
 * into place.
 */
internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Ltvd;",
    name = "c",
    parameters = listOf("Ls79;", "Lycb;"),
    returnType = "Lsvd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

/**
 * CameraX PendingRecording start (`xp.A` in 2.4.1): creates the recording
 * record and forces its audio-enabled flag to false (the stock app never
 * calls the audio-enable API, so R8 folded the flag to a constant). The
 * Microphone toggle patch replaces that constant with the Extra switch
 * value so the toggle decides whether the recorder opens an audio track.
 */
internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lar;",
    name = "G",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Ll82;"
    ),
    returnType = "Leec;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Push-message handler (`WidgetPushService.d(Map)` in 2.2.0): processes
 * incoming FCM data payloads into widget updates and notifications.
 * The Notification privacy shield patch returns early here while its
 * switch is on, so no notification previews are shown.
 */
internal object LocketWidgetPushHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/locket/data/firebase/WidgetPushService;",
    name = "d",
    parameters = listOf("Ljava/util/Map;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)
