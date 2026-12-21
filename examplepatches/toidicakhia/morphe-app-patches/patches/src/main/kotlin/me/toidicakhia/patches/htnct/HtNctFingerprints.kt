package me.toidicakhia.patches.htnct

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Cold-launch ad factory invoked by zr9. It builds the cold-start ad wrapper
 * from WelcomeData; returning before setup leaves the wrapper null and every
 * caller takes its existing no-ad branch.
 */
val HtNctColdAdFactoryFingerprint = Fingerprint(definingClass = "Lae3;", name = "l",
    parameters = listOf("Lht/nct/data/models/ads/WelcomeData;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * Hot-launch ad factory invoked by zr9 and SplashActivity. Same contract as
 * the cold factory: callers null-check the wrapper it builds.
 */
val HtNctHotAdFactoryFingerprint = Fingerprint(definingClass = "Llt6;", name = "h",
    parameters = listOf("Lht/nct/data/models/ads/WelcomeData;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * Banner container attach paths. hf.b attaches an already-built banner,
 * hf.e creates and loads a banner through the mediation SDK and hf.f swaps
 * the banner wrapper. Early return keeps getBannerAd() null so callers do
 * not reserve space for an ad view.
 */
val HtNctBannerAttachFingerprint = Fingerprint(definingClass = "Lhf;", name = "b",
    parameters = listOf("Lzw0;", "Landroid/app/Activity;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctBannerLoadFingerprint = Fingerprint(definingClass = "Lhf;", name = "e", parameters = listOf("Lbx0;", "Lrl8;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val HtNctBannerSwapFingerprint = Fingerprint(definingClass = "Lhf;", name = "f",
    parameters = listOf("Lzw0;", "Landroid/app/Activity;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * App log uploader. kh8.v receives batched LogRequest records from the UI
 * and worker classes, formats them and hands them to kh8.q or the coroutine
 * worker. kh8.q is also called directly by q3 with queued records. Returning
 * early stops both queueing paths before any network upload is prepared.
 */
val HtNctLogBatchFingerprint = Fingerprint(definingClass = "Lkh8;", name = "v",
    parameters = listOf("[Lht/nct/data/models/log/LogRequest;", "Z"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctLogQueueFingerprint = Fingerprint(definingClass = "Lkh8;", name = "q", parameters = listOf("Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * VIP state getters in f90 back all premium checks in the app. Forcing them
 * on makes h0() (paid VIP) and f0() (base VIP) true, i0() (overall VIP) true,
 * and p0() return a far-future expiry without touching stored preferences.
 */
val HtNctVipBaseFlagFingerprint = Fingerprint(definingClass = "Lf90;", name = "f0", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipPayFlagFingerprint = Fingerprint(definingClass = "Lf90;", name = "h0", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipOverallFlagFingerprint = Fingerprint(definingClass = "Lf90;", name = "i0", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val HtNctVipExpiryFingerprint = Fingerprint(definingClass = "Lf90;", name = "p0", parameters = emptyList(),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

/**
 * UserObject VIP getters feed n06's preference sync and UI account state.
 * The primary getters are patched alongside the legacy aliases so synced
 * preference values and in-memory user checks agree with f90's forced state.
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
 * Google Play Services availability check (y06.b in 8.5.04). Returns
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
 * GooglePlayServicesUtil service check (y06.c in 8.5.04): runs the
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
 * Facebook LoginRequest constructor (com.facebook.login.q in 8.5.04).
 * Sets the login behavior field "a" to NATIVE_WITH_FALLBACK (1) and the
 * request state field "n" to 1; patched so field "a" becomes WEB_ONLY (4).
 */
val HtNctFacebookLoginBehaviorFingerprint = Fingerprint(
    definingClass = "Lcom/facebook/login/q;",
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
 * Shared storage path builder (m03.z in 8.5.04). Returns the absolute path
 * under the supplied context's files directory; patched to resolve against
 * shared external storage so songs, videos and lyrics land in
 * /storage/emulated/0/NhacCuaTui instead of app-private storage.
 */
val HtNctStoragePathFingerprint = Fingerprint(definingClass = "Lm03;", name = "z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

/**
 * Audio storage permission request (z78.q in 8.5.04). Requests
 * READ_MEDIA_AUDIO through XXPermissions; patched to request
 * MANAGE_EXTERNAL_STORAGE on Android 11+ and WRITE_EXTERNAL_STORAGE on
 * Android 10 so shared-storage writes are allowed.
 */
val HtNctStoragePermissionRequestFingerprint = Fingerprint(definingClass = "Lz78;", name = "q",
    parameters = emptyList(), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Storage permission callback (o78.onGranted in 8.5.04). Checks the
 * STORAGE_PERMISSION_ANDROID_NOTE preference once before deciding whether
 * to show the Android 11+ storage note dialog or start the scan.
 */
val HtNctStorageGrantedFingerprint = Fingerprint(definingClass = "Lo78;", name = "onGranted",
    parameters = listOf("Ljava/util/List;", "Z"), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

/**
 * Download recovery coroutine (pf2.invokeSuspend in 8.5.04). Looks for a
 * legacy downloaded song under getFilesDir()/NhacCuaTui/song before
 * falling back to cache and updating the song path.
 */
val HtNctSongRecoveryFingerprint = Fingerprint(definingClass = "Lpf2;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Download entry point (p64.e in 8.5.04). Called from the download buttons
 * and the quality sheet callback. When a song's status is DOWNLOAD_FOR_LOGIN
 * and the user is signed out, it shows the login sheet instead of opening the
 * quality chooser.
 */
val HtNctDownloadEntryFingerprint = Fingerprint(
    definingClass = "Lp64;",
    name = "e",
    parameters = listOf(
        "Lp64;",
        "Lht/nct/data/models/song/SongObject;",
        "Lnbd;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Download request builder (mbd.h in 8.5.04). Calls URLUtil.guessFileName for
 * the saved filename; patched to substitute the song title while preserving
 * the guessed extension.
 */
val HtNctDownloadFilenameFingerprint = Fingerprint(
    definingClass = "Lmbd;",
    name = "h",
    parameters = listOf(
        "Ljv2;",
        "Lnbd;",
        "Ljava/lang/String;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
