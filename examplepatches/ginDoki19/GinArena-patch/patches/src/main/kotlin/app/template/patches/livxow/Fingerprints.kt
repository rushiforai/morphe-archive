package app.template.patches.livxow

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// 1. Native Signature-Locked Decryption (`DataHelper`) & App Bootstrap
// ============================================================================

/**
 * Matches `DataHelper.<clinit>()V`, which loads `libnative-lib.so` (`DataHelper.MyApp`).
 */
internal object DataHelperClinitFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/utils/DataHelper;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("native-lib"),
    ),
)

// ============================================================================
// 2. Ads, Redirects, Banner Cards, Support Gate & Watermark
// ============================================================================

/**
 * Matches `sc.d.w(Context, App, JSONObject)mc.a`, the central `app.txt` JSON parser that populates
 * `supportAd`, `supportAdTutorial`, `eventBanner`, `external_ad_*` and `app_version`.
 */
internal object ParseAppConfigFingerprint : Fingerprint(
    definingClass = "Lsc/d;",
    name = "w",
    returnType = "Lmc/a;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/livxow/tv/app/App;",
        "Lorg/json/JSONObject;",
    ),
    filters = listOf(
        string("supportAd"),
        string("external_ad_enabled"),
        string("external_ad_url"),
    ),
)

/**
 * Matches `sc.d.B(Context)V`, which launches external Chrome / CustomTabs popunder ads before playback.
 */
internal object LaunchExternalAdFingerprint : Fingerprint(
    definingClass = "Lsc/d;",
    name = "B",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("tv_external_ad_enabled"),
        string("external_ad_enabled"),
        string("external_ad_url"),
    ),
)

/**
 * Matches `ec.b.i()Z`, which decides whether the list adapter injects `"adpro*"` banner cards
 * (`"<script"` / `"*ad"` marker scan).
 */
internal object MatchAdapterBannerEnabledFingerprint : Fingerprint(
    definingClass = "Lec/b;",
    name = "i",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("<script"),
        string("*ad"),
    ),
)

/**
 * Matches `hc.l.U(h.j, String, String, int, boolean, boolean)V`, which intercepts stream opens
 * to launch the `SupportActivity` sponsor countdown gate before `PlayerActivity`.
 */
internal object OpenPlayerOrSupportGateFingerprint : Fingerprint(
    definingClass = "Lhc/l;",
    name = "U",
    returnType = "V",
    parameters = listOf(
        "Lh/j;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Z",
        "Z",
    ),
    filters = listOf(
        string("isPlayerActivity"),
        string("DataPreferences"),
        string("support_time_ms"),
        methodCall(
            definingClass = "Landroid/content/Intent;",
            name = "getBooleanExtra",
        ),
    ),
)

// ============================================================================
// 3. Activities: Notification Prompts, Telegram Dialog & Update Gates
// ============================================================================

/**
 * Matches `SplashActivity.onCreate(Bundle)V`, isolating the Android 13+ `POST_NOTIFICATIONS` prompt.
 */
internal object SplashOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("player_called"),
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

/**
 * Matches `SplashActivity.z()V`, which compares the saved app version against `versionCode`
 * and diverts startup to the update dialog instead of `MainActivity`/`TvActivity`.
 */
internal object SplashUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/SplashActivity;",
    name = "z",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_LE),
        methodCall(
            definingClass = "Laa/k0;",
            name = "p",
        ),
    ),
)

/**
 * Matches `MainActivity.onCreate(Bundle)V`, anchoring:
 * - `[0]` Android 13+ `POST_NOTIFICATIONS` permission check (`if-lt`),
 * - `[2]` startup `"Join Telegram"` dialog check (`"tg_hide"`),
 * - `[3]` the `if-eqz` branch right after it (the dialog gate).
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
        string("tg_hide"),
        opcode(Opcode.IF_EQZ),
    ),
)

/**
 * Matches `TvActivity.onCreate(Bundle)V`, isolating the Android 13+ `POST_NOTIFICATIONS` prompt.
 */
internal object TvActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/TvActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

/**
 * Matches `PlayerActivity.v()V`, which intercepts back/exit navigation from deeplink playback
 * if the saved app version differs from versionCode and shows the update dialog instead of
 * `MainActivity`.
 */
internal object PlayerActivityExitUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/PlayerActivity;",
    name = "v",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_LE),
        string("downloadUrl"),
    ),
)

// ============================================================================
// 4. Promo Announcement Marquee (`hidePromoMarquee`)
// ============================================================================

/**
 * Matches `jc.j.w(LayoutInflater, ViewGroup)View` (Events home setup), which inflates and binds
 * the scrolling `message_card` promo bar (`message_txt` marquee inside it).
 */
internal object EventsFragmentSetupFingerprint : Fingerprint(
    definingClass = "Ljc/j;",
    name = "w",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
    ),
)

/**
 * Matches `PlayerActivity.onCreate(Bundle)V`, which inflates the player screen including the
 * `message_card` promo bar.
 */
internal object PlayerActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/activities/PlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// ============================================================================
// 5. Push Notifications (`PushService`)
// ============================================================================

/**
 * Matches `PushService.c(pb.o)V` (`onMessageReceived`), which displays promotional FCM notifications.
 */
internal object PushServiceMessageReceivedFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/firebase/PushService;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lpb/o;"),
)

/**
 * Matches `PushService.d()V` (`onNewToken`), which subscribes the device to the FCM topic.
 */
internal object PushServiceNewTokenFingerprint : Fingerprint(
    definingClass = "Lcom/livxow/tv/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

// ============================================================================
// 6. Root, Anti-Frida / Sniffer & MITM TrustManager Lockouts
// ============================================================================

/**
 * Matches `ca.b.j(h.j, String, nc.k, boolean)V`, which runs RootBeer (`RootBeerNative` /
 * `libtoolChecker.so`) plus shell `su`/`magisk` checks and blocks requests on rooted devices.
 */
internal object RootCheckRequestWrapperFingerprint : Fingerprint(
    definingClass = "Lca/b;",
    name = "j",
    returnType = "V",
    parameters = listOf(
        "Lh/j;",
        "Ljava/lang/String;",
        "Lnc/k;",
        "Z",
    ),
    filters = listOf(
        string("\\A"),
        methodCall(
            definingClass = "Lcom/scottyab/rootbeer/RootBeerNative;",
            name = "checkForRoot",
        ),
    ),
)

/**
 * Matches `oc.b.<clinit>()V`, which probes `System.loadLibrary` for Frida gadget names and sets
 * the `oc.b.a` / `oc.b.b` anti-tamper canary flags read by `MainActivity`.
 */
internal object SnifferDetectorClinitFingerprint : Fingerprint(
    definingClass = "Loc/b;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("45475a704a6e5a"),
    ),
)

/**
 * Matches `oc.b.a(h.j)V`, which scans installed packages for HTTP-debugging / sniffer /
 * root-patching apps and populates `App.P.K`.
 */
internal object SnifferDetectorScanFingerprint : Fingerprint(
    definingClass = "Loc/b;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lh/j;"),
    filters = listOf(
        methodCall(definingClass = "Lsc/d;", name = "t"),
    ),
)

/**
 * Matches `c8.h.O(PlayerActivity)Z`, which blocks playback with a forced-exit dialog whenever
 * `App.P.K` is non-null.
 */
internal object PlayerSnifferGateFingerprint : Fingerprint(
    definingClass = "Lc8/h;",
    name = "O",
    returnType = "Z",
    parameters = listOf("Lcom/livxow/tv/activities/PlayerActivity;"),
    filters = listOf(
        string("VImZIF=="),
    ),
)

/**
 * Matches `nc.b.checkClientTrusted(X509Certificate[], String)V`, which throws
 * `CertificateException("cHJvX2lzX3Bybw==")` if any certificate SubjectDN mentions
 * HttpCanary, SSLCapture, or Packet Capture.
 */
internal object TrustManagerCheckClientFingerprint : Fingerprint(
    definingClass = "Lnc/b;",
    name = "checkClientTrusted",
    returnType = "V",
    parameters = listOf(
        "[Ljava/security/cert/X509Certificate;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("SHR0cENhbmFyeQ=="),
        string("cHJvX2lzX3Bybw=="),
    ),
)

/**
 * Matches `nc.b.checkServerTrusted(X509Certificate[], String)V`, same SubjectDN lockout as above.
 */
internal object TrustManagerCheckServerFingerprint : Fingerprint(
    definingClass = "Lnc/b;",
    name = "checkServerTrusted",
    returnType = "V",
    parameters = listOf(
        "[Ljava/security/cert/X509Certificate;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("SHR0cENhbmFyeQ=="),
        string("cHJvX2lzX3Bybw=="),
    ),
)

/**
 * Matches `androidx.fragment.app.d.c(String, boolean)V` (`SplashActivity` `app.txt` callback),
 * isolating the `s5.d.H(externalFilesDir)` wipe and `"cHJvX2lzX3Bybw=="` permanent error lockout.
 */
internal object SplashCallbackErrorTrapFingerprint : Fingerprint(
    definingClass = "Landroidx/fragment/app/d;",
    name = "c",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Z",
    ),
    filters = listOf(
        string("new_app_versions"),
        methodCall(
            definingClass = "Ls5/d;",
            name = "H",
        ),
        string("cHJvX2lzX3Bybw=="),
        opcode(Opcode.IF_NEZ),
    ),
)
