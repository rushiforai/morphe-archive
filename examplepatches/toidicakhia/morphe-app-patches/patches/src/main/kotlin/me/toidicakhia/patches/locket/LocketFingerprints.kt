package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.literal
import app.morphe.patcher.string

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Chat message unsend-window check in 2.2.0: own message within 24 hours.
 * The Unsend any message patch drops the window while keeping ownership.
 */
internal object LocketUnsendWindowFingerprint : Fingerprint(
    definingClass = "Lbc5;",
    name = "p",
    parameters = listOf(
        "Luy3;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Gold badge switch state (`GoldBadgeSwitchState` in 2.2.0): server value
 * plus the pending local toggle. The Gold badge patch keeps the local
 * toggle authoritative while it is pending.
 */
internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lj66;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * History reaction sender in 2.2.0. Its suspend body launches the shared
 * reactToMoment coroutine; the History-reaction patch marks that launch.
 */
internal object LocketHistoryReactionSenderFingerprint : Fingerprint(
    definingClass = "Lkc;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("expanded_picker"))
)

/**
 * ReactToMoment request (`mob` in 2.2.0) synthetic constructor. The
 * History-reaction patch sets `from_memory` here when the request was
 * launched from History.
 */
internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Lmob;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Li0g;",
        "Li0g;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * App theme holder in 2.2.0. Its static `b` field is the Gold accent colour
 * (an ARGB packed long); the Gold colour patch overwrites it during class
 * initialization.
 */
internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lyu8;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

/**
 * Media3 player volume handler in 2.2.0. One case writes the volume field of
 * the player wrapper; the Unmute patch forces it to 1.0.
 */
internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lr49;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Generic Firebase callable invoker in 2.2.0 (`callable(name, jsonData)`).
 * The username-search patch intercepts `getUserByUsername` here.
 */
internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Ln55;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Le43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Firebase Functions App Check token provider in 2.2.0 (`Lt25;->e0`, the
 * flattened `FirebaseAppCheckTokenProvider.getToken`). Every callable starts
 * here and pays a Play Integrity exchange when no token is cached; the
 * Play Integrity bypass patch short-circuits it with the placeholder token
 * once the build is known to be unable to obtain a real one.
 */
internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Lt25;",
    name = "e0",
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
)

/**
 * Native share-image composer in 2.2.0: decodes the share watermark, scales
 * it and draws it onto the shared image. Identified by the output file name
 * prefix it writes.
 */
internal object LocketShareComposerFingerprint : Fingerprint(
    definingClass = "Lju;",
    filters = listOf(string("Locket-share-"))
)

/**
 * Group-chat mark-as-read flow in 2.2.0. It builds the `markAsRead` command
 * at two sites; Ghost mode for chat returns CONFIRMED there instead of
 * sending the read receipt.
 */
internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Lcc;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Le43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Merged coroutine lambda that sends the `markMomentAsViewed` callable in
 * 2.2.0. Ghost mode for Lockets returns early right before the callable name
 * is loaded.
 */
internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Lrj;",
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
 * The single producer of the signing-certificate SHA-1 digest in 2.2.0. Every
 * consumer (Firebase Installations, Remote Config fetch, App Check, Firebase
 * Auth) reads the digest from this method and hex-encodes it into the
 * X-Android-Cert header, so replacing its result covers all of them. The class
 * is R8-flattened in 2.2.0.
 */
val LocketCertDigestFingerprint = Fingerprint(
    definingClass = "Lpuc;",
    name = "z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * The Support-section lambda in Locket's profile/settings sheet (2.2.0).
 * It renders Help Center, Parent Center, Safety Center, suggestions and the
 * report-a-problem row through `kcf.c`.
 */
internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lmx5;",
    name = "invoke",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;"
)

/**
 * Locket's single host activity (2.2.0 native rewrite). Used to track the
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
 * configuration snapshot is built. In 2.2.0 the application class is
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
 * Builds the native feature-configuration snapshot (`mq4`) from the
 * FirebaseRemoteConfig values. The returned snapshot backs every native
 * feature-gate read (`mq4.a(key)` / `mq4.b(key)`), so injecting Extra
 * overrides into its map before construction replaces the old React Native
 * `getConstants()` bridge. The class is R8-flattened in 2.2.0; the parameter
 * type is the flattened FirebaseRemoteConfig holder and the return type is the
 * flattened snapshot class.
 */
internal object LocketConfigSnapshotFingerprint : Fingerprint(
    definingClass = "Lfb0;",
    name = "t0",
    parameters = listOf("Lb95;"),
    returnType = "Lmq4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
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

/**
 * Compose's resource-font resolver in 2.2.0: creates the Typeface for a
 * bundled `font/...` resource. The Custom font patch substitutes the chosen
 * system font here.
 */
internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Ln86;",
    name = "c",
    parameters = listOf("La9c;"),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * The native camera state (`CameraState` in 2.2.0). Its fourth constructor
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch rewrites that first value.
 */
internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Lcp1;",
    name = "<init>",
    parameters = listOf(
        "Lhn1;",
        "Lom1;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lds1;",
        "Ljava/lang/Boolean;",
        "Z",
        "Lwz1;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * The native camera controller (`CameraController` in 2.2.0). Its second
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch chooses the lens every new controller starts with here.
 */
internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Las1;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Lim1;",
        "Lra0;",
        "Lom1;",
        "Z",
        "Lg02;",
        "Lwz1;",
        "Lau3;",
        "Lap1;",
        "Lfh;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the feature-gate status map in 2.2.0 (`FeatureGate` enum to status).
 * The Record video patch flips the video gates in the returned map.
 */
internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Lok5;",
    name = "X",
    parameters = listOf("Lmq4;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * GoldAccess data-class constructor in 2.2.0. Parameters 5 and 6 (wide longs)
 * are the standard/gold video duration limits in milliseconds; the Record
 * video patch raises both to 60 seconds here so every construction path
 * (including the stock default instance) carries the extended limits.
 */
internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lu56;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Lm76;",
        "Ljava/lang/Long;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Recording-start validation in 2.2.0: the requested video duration must be
 * within 500..10000 ms before it is handed to the recorder output options.
 * The Record video patch raises the upper bound to 60001.
 */
internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Las1;",
    filters = listOf(literal(10001))
)

/**
 * Capture-trigger validation in 2.2.0: the requested video duration must be
 * within 500..10000 ms before a capture starts. Raised alongside the
 * recording-start bound in `as1`.
 */
internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Ls02;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

/**
 * Capture-state constructor in 2.2.0 (`CaptureState` in 2.2.0). Its
 * `videoDurationMillis` long parameter defaults to 2500 through the
 * synthetic constructor all callers use; the Record video patch raises it
 * to 60 seconds here.
 */
internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Lg42;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lj0b;",
        "Lsn8;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Lhdb;",
        "Z",
        "Z",
        "Lzlf;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the GoldAccess value in 2.2.0 from the subscriber state and the
 * feature-configuration snapshot. The Record video patch extends the video
 * duration limits in the returned value.
 */
internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Lok5;",
    name = "V",
    parameters = listOf("Lmq4;", "Lm66;"),
    returnType = "Lu56;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Camera session methods in 2.2.0 that configure the still-capture output,
 * including the hardcoded JPEG quality. The class is R8-flattened; the string
 * anchor is the capture-config validation key.
 */
internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Las1;",
    filters = listOf(string("jpegQuality"))
)

/**
 * Builds the resolved device camera settings from the native camera config
 * (`CameraConfig` to `DeviceCameraSettings` in 2.2.0). Every resolved-settings
 * return site is adjusted by the settings-aware helper. The classes are
 * R8-flattened in 2.2.0.
 */
internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lkj1;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Lau3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * CameraX's zoom-ratio setter implementation in 2.2.0. It rejects requests
 * outside the lens range; the clamp patch pulls requests into range first.
 * The class is R8-flattened.
 */
internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Ltj1;",
    name = "e",
    parameters = listOf("F"),
    returnType = "Lil8;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Chat message action item (`MessageAction` in 2.2.0). Its `enabled` flag is
 * the fifth constructor parameter; the unsend patch rewrites it for the
 * "unsend" action.
 */
internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Lba9;",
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
 * Amplitude's track entry point in 2.2.0 (`Amplitude.track(name, properties)`
 * with default arguments lowered to this static helper). Guarding it keeps
 * events from being enqueued while telemetry is blocked.
 */
internal object LocketAmplitudeTrackFingerprint : Fingerprint(
    definingClass = "Lct;",
    name = "j",
    parameters = listOf(
        "Lct;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** AppsFlyer's native SDK init implementation in 2.2.0. */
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
 * Sentry Android's init entry point in 2.2.0. The SDK is R8-flattened; the
 * last parameters are the app's internal options holder, the environment
 * string and the sample rate, and the result is the app's Sentry facade.
 */
internal object LocketSentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lot6;",
    name = "j",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lkz9;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lrcd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Firebase Storage `putFile` in 2.2.0 (`StorageReference.putFile(Uri, metadata)`
 * returning the upload task; the SDK classes are R8-renamed). The Upload size
 * debug patch reports the local file size at this entry point.
 */
internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lr2e;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Lg2e;"
    ),
    returnType = "Ls8f;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Friend-row composable (`ef3.i`) in 2.2.0. Its subtitle picks the mutual-
 * friends line when the mutual count is at least 1 and the username otherwise;
 * the Show usernames patch forces the username branch.
 */
internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lef3;",
    name = "i",
    parameters = listOf(
        "Lzx6;",
        "Lux6;",
        "Z",
        "Lj26;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Direct-message Firestore mapper (`l45.d`) in 2.2.0: parses a
 * `DirectMessageRecord` map into the UI `DirectMessage` model. The
 * `deleted_moment` flag is compared against `Boolean.TRUE` twice here; the
 * Keep unsent messages patch never matches it.
 */
/**
 * Group-update applier (`so6.invokeSuspend`) in 2.2.0: replays ledger
 * commands (including `messageDeleted` updates) onto the stored group
 * messages. The Keep unsent messages patch nulls the `instanceof` result
 * for the deleted-update branch so it is never applied.
 */
internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Lso6;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Ll45;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Luy3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Caption text validator in 2.2.0 (`q6a.a`): rejects text longer than the
 * character limit or with more lines than the (multi-line) line limit. The
 * Unlimited captions patch raises both literal limits it hoists.
 */
internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lq6a;",
    name = "a",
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
 * Caption input sanitizer lambda in 2.2.0 (`uqa.invoke`): replaces newlines
 * and caps the incoming text at `Math.max(200, currentLength)` before the
 * shared validator runs. The Unlimited captions patch raises that literal.
 */
internal object LocketCaptionInputFilterFingerprint : Fingerprint(
    definingClass = "Luqa;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

/**
 * Deleted-moments query in 2.2.0 (`nr4` case 3): fetches the
 * `users/{uid}/deleted_moments` Firestore subcollection for a batch of ids
 * and returns them as a set the History loader filters against. The Keep
 * deleted Lockets patch discards every id it collects.
 */
internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Lnr4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("deleted_moments"))
)

/**
 * Camera-control visibility animator in 2.2.0 (`zj1.a`): wraps the flash
 * and zoom buttons in an AnimatedVisibility. The Microphone toggle patch
 * hooks its entry to mirror the flash button's visibility state.
 */
internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Lzj1;",
    name = "a",
    parameters = listOf(
        "Z",
        "Ldf9;",
        "Z",
        "Lgu2;",
        "Lj26;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Stock zoom button composable (`is1.a`) in 2.2.0: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
/**
 * CameraX zoom controller constructor (`tj1.<init>`) in 2.2.0. Its eighth
 * parameter is the zoom-state holder (`w5g`) carrying the lens range; the
 * Clamp patch captures the controller there so the zoom button can drive
 * it before the first pinch or toggle.
 */
internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Ltj1;",
    name = "<init>",
    parameters = listOf(
        "Lmn1;",
        "Lii4;",
        "Lyd5;",
        "Lci5;",
        "Ly1e;",
        "Lixe;",
        "Lwy8;",
        "Lw5g;",
        "Lb6g;",
        "Lzf1;",
        "Lqaf;",
        "Lvaf;",
        "Lbnf;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Native video transformer entry (`pfe.g`) in 2.2.0: (input file, output
 * file, poster file, duration millis, square size, continuation). The Skip
 * redundant video crop patch guards its first-entry branch and adjusts the
 * encoder settings it builds for the transcode path.
 */
/**
 * Camera library-import launch site (`h7.invokeSuspend` case 1) in 2.2.0:
 * builds the photo picker's request via `y4a.c()` and launches it. The
 * Upload videos patch widens that one request to images+videos.
 */
internal object LocketLibraryImportLaunchFingerprint : Fingerprint(
    definingClass = "Lh7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Picker result dispatcher (`hl.d`) in 2.2.0: a merged synthetic callback
 * whose mode 6 branch delivers the camera-library-import pick to the
 * camera screen's handler. The Upload videos patch intercepts that mode.
 */
internal object LocketLibraryPickResultFingerprint : Fingerprint(
    definingClass = "Lhl;",
    name = "d",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time local video preparation (`w8d.d`) in 2.2.0: copies the draft
 * video into the outgoing media directory, rejecting files >= 6 MB. The
 * Skip redundant video crop patch raises that limit for gallery imports.
 */
internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(
    definingClass = "Lw8d;",
    name = "d",
    parameters = listOf("Lsn8;", "Ljava/lang/String;"),
    returnType = "Lbkf;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Upload-stage video size check (`qd2.invokeSuspend`) in 2.2.0: guards the
 * `upload_video` branch with the same 6 MB ceiling. Raised alongside the
 * other checks for gallery imports.
 */
internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Lqd2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lpfe;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "J",
        "I",
        "Lf43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Media3 audio encoder factory entry (`jk3.d`) in 2.2.0: builds the audio
 * encoder from the requested format, defaulting its bitrate to 128 kbps
 * when the format carries none. The Skip redundant video crop patch
 * rewrites that format's bitrate with the staged adaptive audio rate.
 */
/**
 * Post-transform output validation (`ew4.invokeSuspend`) in 2.2.0: rejects
 * outputs of 6 MB or more (`0x600000`) and non-square dimensions. The stock
 * recorder targets clips small enough to pass, but gallery imports are
 * transcoded down to the 10 MB Storage ceiling instead, so the byte check is
 * raised by the Skip redundant video crop patch.
 */
internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Lew4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Ljk3;",
    name = "d",
    parameters = listOf(
        "Lzl5;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "Lqj3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time video length check in 2.2.0 (`hk`, a send coroutine): the real
 * media duration is compared against the Gold allowance and the request is
 * aborted with "Gold access changed" when it is too long. The Skip redundant
 * video crop patch neutralises this single check for long gallery imports
 * without touching the shared GoldAccess limit used by the camera.
 */
internal object LocketSendDurationCheckFingerprint : Fingerprint(
    definingClass = "Lhk;",
    filters = listOf(string("Gold access changed"))
)

/**
 * Stock zoom button composable (`is1.a`) in 2.2.0: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
internal object LocketZoomButtonFingerprint : Fingerprint(
    definingClass = "Lis1;",
    name = "a",
    parameters = listOf(
        "Lds1;",
        "Z",
        "Z",
        "Ldf9;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lj26;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

