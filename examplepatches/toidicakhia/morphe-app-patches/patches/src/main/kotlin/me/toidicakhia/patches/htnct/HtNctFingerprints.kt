package me.toidicakhia.patches.htnct

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Cold-launch ad factory invoked by nu. It builds the cold-start ad wrapper
 * from WelcomeData; returning before setup leaves the wrapper null and every
 * caller takes its existing no-ad branch.
 */
val HtNctColdAdFactoryFingerprint = Fingerprint(definingClass = "Lv57;", name = "f",
    parameters = listOf("Lht/nct/data/models/ads/WelcomeData;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * Hot-launch ad factory invoked by nu and SplashActivity. Same contract as
 * the cold factory: callers null-check the wrapper it builds.
 */
val HtNctHotAdFactoryFingerprint = Fingerprint(definingClass = "Lbd4;", name = "o",
    parameters = listOf("Lht/nct/data/models/ads/WelcomeData;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * Banner container attach paths. xe.b attaches an already-built banner,
 * xe.e creates and loads a banner through the mediation SDK and xe.f swaps
 * the banner wrapper. Early return keeps getBannerAd() null so callers do
 * not reserve space for an ad view.
 */
val HtNctBannerAttachFingerprint = Fingerprint(definingClass = "Lxe;", name = "b",
    parameters = listOf("Liz0;", "Landroid/app/Activity;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctBannerLoadFingerprint = Fingerprint(definingClass = "Lxe;", name = "e", parameters = listOf("Lkz0;", "Lqz8;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctBannerSwapFingerprint = Fingerprint(definingClass = "Lxe;", name = "f",
    parameters = listOf("Liz0;", "Landroid/app/Activity;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * App log uploader and its upload coroutine. w97.H receives batched LogRequest
 * records from the UI and worker classes, formats them and hands them to the
 * upload coroutine. In 8.5.05 the old kh8.q helper is inlined into the shared
 * tb8 lambda (case 0xb), which starts the log worker job and enqueues the
 * WorkManager request. The patch returns from that case before it touches
 * MutopiaLogWorker.j so the coroutine exits without saving or uploading logs.
 */
val HtNctLogBatchFingerprint = Fingerprint(definingClass = "Lw97;", name = "H",
    parameters = listOf("[Lht/nct/data/models/log/LogRequest;", "Z"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctLogQueueFingerprint = Fingerprint(definingClass = "Ltb8;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * VIP state getters in w90 back all premium checks in the app. Forcing them
 * on makes Z() (paid VIP) and X() (base VIP) true, D() (overall VIP) true,
 * and g0() return a far-future expiry without touching stored preferences.
 */
val HtNctVipBaseFlagFingerprint = Fingerprint(definingClass = "Lw90;", name = "X", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipPayFlagFingerprint = Fingerprint(definingClass = "Lw90;", name = "Z", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipOverallFlagFingerprint = Fingerprint(definingClass = "Lw90;", name = "D", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipExpiryFingerprint = Fingerprint(definingClass = "Lw90;", name = "g0", parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * UserObject VIP getters feed n06's preference sync and UI account state.
 * The primary getters are patched alongside the legacy aliases so synced
 * preference values and in-memory user checks agree with w90's forced state.
 */
val HtNctUserVipGetIsVipFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "D1",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipGetIsVipAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "V",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipGetIsBaseVipFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "v1",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipGetIsBaseVipAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;",
    name = "g0", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipGetIsPayVipFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "A1",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipGetIsPayVipAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;",
    name = "m0", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipExpireFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "q1",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipExpireAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "n0",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserBaseVipTimeFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "w0",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserBaseVipTimeAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "o0",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserPayVipTimeFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "a1",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserPayVipTimeAliasFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "p0",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctUserVipExpireEffectiveFingerprint = Fingerprint(definingClass = "Lht/nct/data/models/UserObject;", name = "E1",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Google Play Services availability check (oc6.b in 8.5.05). Returns
 * SUCCESS (0) so callers talk to the MicroG vendor package after GMS
 * string rewriting instead of failing without stock Google Play services.
 * Pinned by the log tag and both GMS package/version literals.
 */
val HtNctGooglePlayServicesCheckFingerprint = Fingerprint(
    returnType = "I",
    parameters = listOf("I", "Landroid/content/Context;"),
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
        "com.google.android.gms.version",
    ),
)

/**
 * GooglePlayServicesUtil service check (uc6.a in 8.5.05): runs the
 * availability check above and throws when it reports an error. No-oping
 * it keeps a path that bypasses the availability check from crashing.
 */
val HtNctServiceCheckFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "GooglePlayServices not available due to error ",
        "GooglePlayServicesUtil",
        "Google Play Services not available",
    ),
)

/**
 * Facebook LoginRequest constructor (com.facebook.login.r in 8.5.05).
 * Sets the login behavior field "a" to NATIVE_WITH_FALLBACK (1) and the
 * request state field "n" to 1; patched so field "a" becomes WEB_ONLY (4).
 */
val HtNctFacebookLoginBehaviorFingerprint = Fingerprint(
    definingClass = "Lcom/facebook/login/r;",
    name = "<init>",
    parameters = listOf(
        "Ljava/util/Set;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Shared storage path builder (y67.G in 8.5.05). Returns the absolute path
 * under the supplied context's files directory; patched to resolve against
 * shared external storage so songs, videos and lyrics land in
 * /storage/emulated/0/NhacCuaTui instead of app-private storage.
 */
val HtNctStoragePathFingerprint = Fingerprint(definingClass = "Ly67;", name = "G",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

/**
 * Audio storage permission request (sl8.q in 8.5.05). Requests
 * READ_MEDIA_AUDIO through XXPermissions; patched to request
 * MANAGE_EXTERNAL_STORAGE on Android 11+ and WRITE_EXTERNAL_STORAGE on
 * Android 10 so shared-storage writes are allowed.
 */
val HtNctStoragePermissionRequestFingerprint = Fingerprint(definingClass = "Lsl8;", name = "q",
    parameters = emptyList(), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Storage permission callback (hl8.onGranted in 8.5.05). Checks the
 * STORAGE_PERMISSION_ANDROID_NOTE preference once before deciding whether
 * to show the Android 11+ storage note dialog or start the scan.
 */
val HtNctStorageGrantedFingerprint = Fingerprint(definingClass = "Lhl8;", name = "onGranted",
    parameters = listOf("Ljava/util/List;", "Z"), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

/**
 * Download recovery coroutine (ffc.invokeSuspend in 8.5.05). Looks for a
 * legacy downloaded song under getFilesDir()/NhacCuaTui/song before
 * falling back to cache and updating the song path.
 */
val HtNctSongRecoveryFingerprint = Fingerprint(definingClass = "Lffc;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Download entry point (ye4.e in 8.5.05). Called from the download buttons
 * and the quality sheet callback. When a song's status is DOWNLOAD_FOR_LOGIN
 * and the user is signed out, it shows the login sheet instead of opening the
 * quality chooser.
 */
val HtNctDownloadEntryFingerprint = Fingerprint(
    definingClass = "Lye4;",
    name = "e",
    parameters = listOf(
        "Lht/nct/data/models/song/SongObject;",
        "Lxsd;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Download request builder (wsd.d in 8.5.05). Calls URLUtil.guessFileName for
 * the saved filename; patched to substitute the song title while preserving
 * the guessed extension.
 */
val HtNctDownloadFilenameFingerprint = Fingerprint(
    definingClass = "Lwsd;",
    name = "d",
    parameters = listOf(
        "Lp23;",
        "Lxsd;",
        "Ljava/lang/String;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
