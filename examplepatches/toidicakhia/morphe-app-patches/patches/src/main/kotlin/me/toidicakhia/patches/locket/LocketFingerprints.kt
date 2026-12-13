package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.literal
import app.morphe.patcher.string

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Chat message unsend-window check in 2.2.3: own message within 24 hours.
 * The Unsend any message patch drops the window while keeping ownership.
 */
internal object LocketUnsendWindowFingerprint : Fingerprint(
    definingClass = "Lgc5;",
    name = "s",
    parameters = listOf(
        "Lxy3;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Gold badge switch state (`GoldBadgeSwitchState` in 2.2.3): server value
 * plus the pending local toggle. The Gold badge patch keeps the local
 * toggle authoritative while it is pending.
 */
internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lr66;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * History reaction sender in 2.2.3. Its suspend body launches the shared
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
 * ReactToMoment request (`bpb` in 2.2.3) synthetic constructor. The
 * History-reaction patch sets `from_memory` here when the request was
 * launched from History.
 */
internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Lbpb;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lw0g;",
        "Lw0g;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * App theme holder in 2.2.3. Its static `b` field is the Gold accent colour
 * (an ARGB packed long); the Gold colour patch overwrites it during class
 * initialization.
 */
internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lmv8;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

/**
 * Media3 player volume handler in 2.2.3. One case writes the volume field of
 * the player wrapper; the Unmute patch forces it to 1.0.
 */
internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Le59;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Generic Firebase callable invoker in 2.2.3 (`callable(name, jsonData)`).
 * The username-search patch intercepts `getUserByUsername` here.
 */
internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Lr55;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Li43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Firebase Functions App Check token provider in 2.2.3 (`Lw25;->W`, the
 * flattened `FirebaseAppCheckTokenProvider.getToken`). Every callable starts
 * here and pays a Play Integrity exchange when no token is cached; the
 * Play Integrity bypass patch short-circuits it with the placeholder token
 * once the build is known to be unable to obtain a real one.
 */
internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Lw25;",
    name = "W",
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
)

/**
 * Native share-image composer in 2.2.3: decodes the share watermark, scales
 * it and draws it onto the shared image. Identified by the output file name
 * prefix it writes.
 */
internal object LocketShareComposerFingerprint : Fingerprint(
    definingClass = "Liu;",
    filters = listOf(string("Locket-share-"))
)

/**
 * Group-chat mark-as-read flow in 2.2.3. It builds the `markAsRead` command
 * at two sites; Ghost mode for chat returns CONFIRMED there instead of
 * sending the read receipt.
 */
internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Lcc;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Li43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Merged coroutine lambda that sends the `markMomentAsViewed` callable in
 * 2.2.3. Ghost mode for Lockets returns early right before the callable name
 * is loaded.
 */
internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Ln75;",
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
 * The single producer of the signing-certificate SHA-1 digest in 2.2.3. Every
 * consumer (Firebase Installations, Remote Config fetch, App Check, Firebase
 * Auth) reads the digest from this method and hex-encodes it into the
 * X-Android-Cert header, so replacing its result covers all of them. The class
 * is R8-flattened in 2.2.3.
 */
val LocketCertDigestFingerprint = Fingerprint(
    definingClass = "Levc;",
    name = "z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * The Support-section lambda in Locket's profile/settings sheet (2.2.3).
 * It renders Help Center, Parent Center, Safety Center, suggestions and the
 * report-a-problem row through `adf.c`.
 */
internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lsx5;",
    name = "invoke",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;"
)

/**
 * Locket's single host activity (2.2.3 native rewrite). Used to track the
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
 * configuration snapshot is built. In 2.2.3 the application class is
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
 * Builds the native feature-configuration snapshot (`pq4`) from the
 * FirebaseRemoteConfig values. The returned snapshot backs every native
 * feature-gate read (`pq4.a(key)` / `pq4.b(key)`), so injecting Extra
 * overrides into its map before construction replaces the old React Native
 * `getConstants()` bridge. The class is R8-flattened in 2.2.3; the parameter
 * type is the flattened FirebaseRemoteConfig holder and the return type is the
 * flattened snapshot class.
 */
internal object LocketConfigSnapshotFingerprint : Fingerprint(
    definingClass = "Leb0;",
    name = "t0",
    parameters = listOf("Lg95;"),
    returnType = "Lpq4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Widget-refresh alarm scheduling in the merged `h37` lambda: both alarm
 * branches enqueue the periodic work (`widget_refresh_hold`) and call
 * `AlarmManager.setRepeating` with the stock eight-minute interval. The
 * interval appears three times as a wide literal: once before the dispatch
 * (the first-trigger offset shared by both branches) and once per branch
 * (the repeat interval).
 */
internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(
    definingClass = "Lh37;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("widget_refresh_periodic"))
)

/**
 * Compose's resource-font resolver in 2.2.3: creates the Typeface for a
 * bundled `font/...` resource. The Custom font patch substitutes the chosen
 * system font here.
 */
internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Lz86;",
    name = "c",
    parameters = listOf("Lp9c;"),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * The native camera state (`CameraState` in 2.2.3). Its fourth constructor
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch rewrites that first value.
 */
internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Lfp1;",
    name = "<init>",
    parameters = listOf(
        "Lkn1;",
        "Lrm1;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lhs1;",
        "Ljava/lang/Boolean;",
        "Z",
        "La02;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * The native camera controller (`CameraController` in 2.2.3). Its second
 * parameter is the initial `frontFacing` flag; the Default to back camera
 * patch chooses the lens every new controller starts with here.
 */
internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Les1;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Llm1;",
        "Lqa0;",
        "Lrm1;",
        "Z",
        "Lk02;",
        "La02;",
        "Ldu3;",
        "Ldp1;",
        "Leh;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the feature-gate status map in 2.2.3 (`FeatureGate` enum to status).
 * The Record video patch flips the video gates in the returned map.
 */
internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Ltk5;",
    name = "X",
    parameters = listOf("Lpq4;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * GoldAccess data-class constructor in 2.2.3. Parameters 5 and 6 (wide longs)
 * are the standard/gold video duration limits in milliseconds; the Record
 * video patch sets both to the maximum recording time chosen in Locket
 * Extra here so every construction path (including the stock default
 * instance) carries the chosen limit.
 */
internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lz56;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Ly76;",
        "Ljava/lang/Long;",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Recording-start validation in 2.2.3: the requested video duration must be
 * within 500..10000 ms before it is handed to the recorder output options.
 * The Record video patch raises the upper bound to 60001.
 */
internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Les1;",
    filters = listOf(literal(10001))
)

/**
 * Capture-trigger validation in 2.2.3: the requested video duration must be
 * within 500..10000 ms before a capture starts. Raised alongside the
 * recording-start bound in `es1`.
 */
internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Lw02;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

/**
 * Capture-state constructor in 2.2.3 (`CaptureState` in 2.2.3). Its
 * `videoDurationMillis` long parameter defaults to 2500 through the
 * synthetic constructor all callers use; the Record video patch sets it
 * to the maximum recording time chosen in Locket Extra here.
 */
internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Ll42;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lx0b;",
        "Lgo8;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Lvdb;",
        "Z",
        "Z",
        "Lomf;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Builds the GoldAccess value in 2.2.3 from the subscriber state and the
 * feature-configuration snapshot. The Record video patch extends the video
 * duration limits in the returned value.
 */
internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Ltk5;",
    name = "V",
    parameters = listOf("Lpq4;", "Lu66;"),
    returnType = "Lz56;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Camera session methods in 2.2.3 that configure the still-capture output,
 * including the hardcoded JPEG quality. The class is R8-flattened; the string
 * anchor is the capture-config validation key.
 */
internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Les1;",
    filters = listOf(string("jpegQuality"))
)

/**
 * Builds the resolved device camera settings from the native camera config
 * (`CameraConfig` to `DeviceCameraSettings` in 2.2.3). Every resolved-settings
 * return site is adjusted by the settings-aware helper. The classes are
 * R8-flattened in 2.2.3.
 */
internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lnj1;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Ldu3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * CameraX's zoom-ratio setter implementation in 2.2.3. It rejects requests
 * outside the lens range; the clamp patch pulls requests into range first.
 * The class is R8-flattened.
 */
internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Lwj1;",
    name = "e",
    parameters = listOf("F"),
    returnType = "Lxl8;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Chat message action item (`MessageAction` in 2.2.3). Its `enabled` flag is
 * the fifth constructor parameter; the unsend patch rewrites it for the
 * "unsend" action.
 */
internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Loa9;",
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
 * Amplitude's track entry point in 2.2.3 (`Amplitude.track(name, properties)`
 * with default arguments lowered to this static helper). Guarding it keeps
 * events from being enqueued while telemetry is blocked.
 */
internal object LocketAmplitudeTrackFingerprint : Fingerprint(
    definingClass = "Lbt;",
    name = "j",
    parameters = listOf(
        "Lbt;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** AppsFlyer's native SDK init implementation in 2.2.3. */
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
 * Sentry Android's init entry point in 2.2.3. The SDK is R8-flattened; the
 * last parameters are the app's internal options holder, the environment
 * string and the sample rate, and the result is the app's Sentry facade.
 */
internal object LocketSentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lau6;",
    name = "j",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lzz9;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lhdd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Firebase Storage `putFile` in 2.2.3 (`StorageReference.putFile(Uri, metadata)`
 * returning the upload task; the SDK classes are R8-renamed). The Upload size
 * debug patch reports the local file size at this entry point.
 */
internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lh3e;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Lw2e;"
    ),
    returnType = "Lg9f;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Friend-row composable (`jf3.i`) in 2.2.3. Its subtitle picks the mutual-
 * friends line when the mutual count is at least 1 and the username otherwise;
 * the Show usernames patch forces the username branch.
 */
internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Ljf3;",
    name = "i",
    parameters = listOf(
        "Lmy6;",
        "Lhy6;",
        "Z",
        "Lo26;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Direct-message Firestore mapper (`p45.d`) in 2.2.3: parses a
 * `DirectMessageRecord` map into the UI `DirectMessage` model. The
 * `deleted_moment` flag is compared against `Boolean.TRUE` twice here; the
 * Keep unsent messages patch never matches it.
 */
/**
 * Group-update applier (`ep6.invokeSuspend`) in 2.2.3: replays ledger
 * commands (including `messageDeleted` updates) onto the stored group
 * messages. The Keep unsent messages patch nulls the `instanceof` result
 * for the deleted-update branch so it is never applied.
 */
internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Lep6;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Lp45;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Lxy3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Caption text validator in 2.2.3 (`f7a.a`): rejects text longer than the
 * character limit or with more lines than the (multi-line) line limit. The
 * Unlimited captions patch raises both literal limits it hoists.
 */
internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lf7a;",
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
 * Caption input sanitizer lambda in 2.2.3 (`ira.invoke`): replaces newlines
 * and caps the incoming text at `Math.max(200, currentLength)` before the
 * shared validator runs. The Unlimited captions patch raises that literal.
 */
internal object LocketCaptionInputFilterFingerprint : Fingerprint(
    definingClass = "Lira;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

/**
 * Deleted-moments query in 2.2.3 (`qr4` case 3): fetches the
 * `users/{uid}/deleted_moments` Firestore subcollection for a batch of ids
 * and returns them as a set the History loader filters against. The Keep
 * deleted Lockets patch discards every id it collects.
 */
internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Lqr4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("deleted_moments"))
)

/**
 * Camera-control visibility animator in 2.2.3 (`ck1.a`): wraps the flash
 * and zoom buttons in an AnimatedVisibility. The Microphone toggle patch
 * hooks its entry to mirror the flash button's visibility state.
 */
internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Lck1;",
    name = "a",
    parameters = listOf(
        "Z",
        "Lrf9;",
        "Z",
        "Lku2;",
        "Lo26;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Stock zoom button composable (`ms1.a`) in 2.2.3: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
/**
 * CameraX zoom controller constructor (`wj1.<init>`) in 2.2.3. Its eighth
 * parameter is the zoom-state holder (`k6g`) carrying the lens range; the
 * Clamp patch captures the controller there so the zoom button can drive
 * it before the first pinch or toggle.
 */
internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Lwj1;",
    name = "<init>",
    parameters = listOf(
        "Lpn1;",
        "Lli4;",
        "Lde5;",
        "Lhi5;",
        "Lo2e;",
        "Lwxe;",
        "Lkz8;",
        "Lk6g;",
        "Lp6g;",
        "Lcg1;",
        "Lgbf;",
        "Llbf;",
        "Lqnf;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

/**
 * Native video transformer entry (`ege.g`) in 2.2.3: (input file, output
 * file, poster file, duration millis, square size, continuation). The Skip
 * redundant video crop patch guards its first-entry branch and adjusts the
 * encoder settings it builds for the transcode path.
 */
/**
 * Camera library-import launch site (`h7.invokeSuspend` case 1) in 2.2.3:
 * builds the photo picker's request via `n5a.c()` and launches it. The
 * Upload videos patch widens that one request to images+videos.
 */
internal object LocketLibraryImportLaunchFingerprint : Fingerprint(
    definingClass = "Lg7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Picker result dispatcher (`hl.d`) in 2.2.3: a merged synthetic callback
 * whose mode 6 branch delivers the camera-library-import pick to the
 * camera screen's handler. The Upload videos patch intercepts that mode.
 */
internal object LocketLibraryPickResultFingerprint : Fingerprint(
    definingClass = "Lgl;",
    name = "d",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time local video preparation (`m9d.d`) in 2.2.3: copies the draft
 * video into the outgoing media directory, rejecting files >= 6 MB. The
 * Skip redundant video crop patch raises that limit for gallery imports.
 */
internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(
    definingClass = "Lm9d;",
    name = "d",
    parameters = listOf("Lgo8;", "Ljava/lang/String;"),
    returnType = "Lqkf;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Upload-stage video size check (`ud2.invokeSuspend`) in 2.2.3: guards the
 * `upload_video` branch with the same 6 MB ceiling. Raised alongside the
 * other checks for gallery imports.
 */
internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Lud2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lege;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "J",
        "I",
        "Lj43;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Media3 audio encoder factory entry (`mk3.d`) in 2.2.3: builds the audio
 * encoder from the requested format, defaulting its bitrate to 128 kbps
 * when the format carries none. The Skip redundant video crop patch
 * rewrites that format's bitrate with the staged adaptive audio rate.
 */
/**
 * Post-transform output validation (`hw4.invokeSuspend`) in 2.2.3: rejects
 * outputs of 6 MB or more (`0x600000`) and non-square dimensions. The stock
 * recorder targets clips small enough to pass, but gallery imports are
 * transcoded down to the 10 MB Storage ceiling instead, so the byte check is
 * raised by the Skip redundant video crop patch.
 */
internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Lhw4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lmk3;",
    name = "d",
    parameters = listOf(
        "Lem5;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "Ltj3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Send-time video length check in 2.2.3 (`hk`, a send coroutine): the real
 * media duration is compared against the Gold allowance and the request is
 * aborted with "Gold access changed" when it is too long. The Skip redundant
 * video crop patch neutralises this single check for long gallery imports
 * without touching the shared GoldAccess limit used by the camera.
 */
internal object LocketSendDurationCheckFingerprint : Fingerprint(
    definingClass = "Lgk;",
    filters = listOf(string("Gold access changed"))
)

/**
 * Stock zoom button composable (`ms1.a`) in 2.2.3: a 34dp circle showing
 * the current ratio, shown only for lenses reporting a usable zoom range
 * and toggling between the minimum and neutral ratios when tapped. The
 * Camera zoom picker patch silences it and substitutes its own cycling button.
 */
internal object LocketZoomButtonFingerprint : Fingerprint(
    definingClass = "Lms1;",
    name = "a",
    parameters = listOf(
        "Lhs1;",
        "Z",
        "Z",
        "Lrf9;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lo26;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Upload-preparation bitmap writer (`zc7.U` in 2.2.3; `kc7.U` in 2.2.0):
 * scales the bitmap, writes it to a `.pending` file and compresses it to
 * JPEG/WebP. Used for both the full-size upload and its thumbnail. The
 * Auto-save sent moments patch copies the finished main file after this
 * writer moves it into place.
 */
internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lzc7;",
    name = "U",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Lqqc;"
    ),
    returnType = "Lcnc;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

/**
 * Draft-media processor (`m9d.c` in 2.2.3; `w8d.c` in 2.2.0): decodes the
 * captured media file, applies orientation/crop, scales it square and
 * compresses it to a `.pending` file for upload. The Auto-save sent
 * moments patch copies the finished file after this writer moves it
 * into place.
 */
internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Lm9d;",
    name = "c",
    parameters = listOf("Lgo8;", "Lmsa;"),
    returnType = "Ll9d;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

/**
 * CameraX PendingRecording start (`xp.A` in 2.2.3): creates the recording
 * record and forces its audio-enabled flag to false (the stock app never
 * calls the audio-enable API, so R8 folded the flag to a constant). The
 * Microphone toggle patch replaces that constant with the Extra switch
 * value so the toggle decides whether the recorder opens an audio track.
 */
internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lxp;",
    name = "A",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Lfr1;"
    ),
    returnType = "Lqtb;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)
