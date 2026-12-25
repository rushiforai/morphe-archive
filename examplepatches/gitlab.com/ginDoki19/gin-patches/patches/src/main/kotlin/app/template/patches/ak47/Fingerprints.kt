package app.template.patches.ak47

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// 2. Config Parse, External Ad & Banner Gates
// ============================================================================

/**
 * Matches `c6/d.s(Context, ProApplication, JSONObject)w5/a`, the central `app.txt` JSON parser that
 * populates `banner_ad`, `banner_ad_action`, `supportAd`, `external_ad_url`, `message`, and
 * `app_version` into the `w5/a` config POJO (writes `tv_external_ad_enabled` to prefs too).
 */
internal object ParseAppConfigFingerprint : Fingerprint(
    definingClass = "Lc6/d;",
    name = "s",
    returnType = "Lw5/a;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lapp/aksports/live/app/ProApplication;",
        "Lorg/json/JSONObject;",
    ),
    filters = listOf(
        string("app_version"),
        string("banner_ad"),
        string("external_ad_url"),
        string("supportAd"),
    ),
)

/**
 * Matches `SupportActivity.A()Z`, which reads `external_ad_url` from prefs and decides whether to
 * launch the external Chrome / CustomTabs popunder ad.
 */
internal object LaunchExternalAdFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/SupportActivity;",
    name = "A",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("external_ad_url"),
    ),
)

/**
 * Matches `p5/i.g()Z`, which decides whether the feed RecyclerView adapter injects `"adpro*"`
 * banner cards (checks the card URL field for an `http(s)://` prefix).
 */
internal object MatchAdapterBannerEnabledFingerprint : Fingerprint(
    definingClass = "Lp5/i;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("http://"),
    ),
)

/**
 * Matches `SupportActivity.G()V`, which converts `w5/a.p` (sponsor seconds) through
 * `TimeUnit.toMillis` and `Handler.postDelayed`s the sponsor-done runnable — the 10-second
 * `SupportActivity` sponsor countdown gate.
 */
internal object SponsorDelayFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/SupportActivity;",
    name = "G",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/concurrent/TimeUnit;",
            name = "toMillis",
        ),
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed",
        ),
    ),
)

// ============================================================================
// 3. Activities: Notification Prompts, Anti-Tamper & Update Gates
// ============================================================================

/**
 * Matches `SplashActivity.onCreate(Bundle)V`, isolating the Android 13+ `POST_NOTIFICATIONS`
 * permission prompt (`if-lt` immediately before the permission string).
 */
internal object SplashOnCreateFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

/**
 * Matches `SplashActivity.A()V`, which compares `w5/a.r` (server version) against the local
 * version field `E` and diverts startup to the forced/optional update flow instead of
 * `MainActivity` / `TvActivity`.
 */
internal object SplashUpdateGateFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/SplashActivity;",
    name = "A",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_LE),
    ),
)

/**
 * Matches `MainActivity.onCreate(Bundle)V`, anchoring:
 * - the Android 13+ `POST_NOTIFICATIONS` permission check (`if-lt` immediately before the string),
 * - the `is_tv` anti-tamper crash-bomb gate (`if-eqz` followed by `goto/16`).
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
        string("is_tv"),
    ),
)

/**
 * Matches `PlayerActivity.w()V`, which intercepts back/exit navigation from deeplink playback
 * when the server version `w5/a.r` differs from the local versionCode and shows the update
 * overlay instead of leaving.
 */
internal object PlayerExitUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/PlayerActivity;",
    name = "w",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_LE),
    ),
)

/**
 * Matches `PlayerActivity.onCreate(Bundle)V`, where the `message_card` promo marquee
 * MaterialCardView is bound (register v12 after the check-cast).
 */
internal object PlayerOnCreateFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/PlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Matches the home feed fragment's `onCreateView(LayoutInflater, ViewGroup, Bundle)View`
 * (`v5/k`), the second `message_card` binder (register v16 after the check-cast).
 */
internal object HomeFeedOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lv5/k;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

// ============================================================================
// 4. Push Notifications (`PushService`)
// ============================================================================

/**
 * Matches `PushService.c(qc/o)V` (`onMessageReceived`), which displays promotional FCM
 * notifications (R8-renamed from `onMessageReceived`).
 */
internal object PushServiceMessageReceivedFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/firebase/PushService;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lqc/o;"),
)

/**
 * Matches `PushService.d()V` (`onNewToken`), which subscribes the device to the push topic.
 */
internal object PushServiceNewTokenFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

// ============================================================================
// 5. Root, Sniffer & MITM TrustManager Lockouts
// ============================================================================

/**
 * Matches `x8/e.g(Context, String, gg/p, x5/j, Z)V`, the network request wrapper that runs
 * RootBeer (`a7.e.f()` / `libtoolChecker.so`) and, on a hit, diverts to `x8/e.A(Context)`
 * (the lockout action) instead of dispatching the request through `:cond_20`.
 */
internal object RootMitmGateFingerprint : Fingerprint(
    definingClass = "Lx8/e;",
    name = "g",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lgg/p;",
        "Lx5/j;",
        "Z",
    ),
    filters = listOf(
        methodCall(
            definingClass = "La7/e;",
            name = "f",
        ),
    ),
)

/**
 * Matches `y5/b.a(h/k)V`, which scans installed packages against the decrypted `y5/b.c[]`
 * sniffer-app signature list and stores the detected label into `ProApplication.n`
 * (the playback lockout trigger). Note: the loop bound is a hardcoded `0xf`, so the detection
 * list cannot simply be emptied — the whole scan body is replaced instead.
 */
internal object SnifferScanFingerprint : Fingerprint(
    definingClass = "Ly5/b;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lh/k;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getApplicationInfo",
        ),
    ),
)

/**
 * Matches `x5/b.checkClientTrusted(X509Certificate[], String)V`, which throws
 * `CertificateException("cHJvX2lzX3Bybw==")` if any certificate SubjectDN mentions
 * HttpCanary / SSLCapture / Packet Capture before delegating to `this.a`.
 */
internal object TrustManagerCheckClientFingerprint : Fingerprint(
    definingClass = "Lx5/b;",
    name = "checkClientTrusted",
    returnType = "V",
    parameters = listOf(
        "[Ljava/security/cert/X509Certificate;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("cHJvX2lzX3Bybw=="),
    ),
)

/**
 * Matches `x5/b.checkServerTrusted(X509Certificate[], String)V` — same SubjectDN inspection
 * and `"cHJvX2lzX3Bybw=="` throw as [TrustManagerCheckClientFingerprint].
 */
internal object TrustManagerCheckServerFingerprint : Fingerprint(
    definingClass = "Lx5/b;",
    name = "checkServerTrusted",
    returnType = "V",
    parameters = listOf(
        "[Ljava/security/cert/X509Certificate;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("cHJvX2lzX3Bybw=="),
    ),
)

// ============================================================================
// 1. Native Signature-Locked Events Decrypt (`Dash`)
// ============================================================================

/**
 * Matches `Dash.<clinit>()V`, which `System.loadLibrary`s `libnative-lib.so` — the
 * home of the signer-pinned Tier-1 response decryptor.
 */
internal object DashClinitFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer/Dash;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("native-lib"),
    ),
)

/**
 * Matches `t5/k.a(Context, String)V` — the static launcher of the startup
 * "Join Our Telegram" dialog (`dialog_telegram` layout). All show paths
 * (MainActivity x2 + o5/d) funnel through it; guarded by the `tg_dialog`
 * DataPreferences flag (default true) and skipped on TV.
 */
internal object TelegramDialogFingerprint : Fingerprint(
    definingClass = "Lt5/k;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

/**
 * Matches the native declaration `Dash.dashStr(Context, String)[B` — the Tier-1
 * decryptor `uc/n.l` calls for the events API. A re-signed APK fails its embedded
 * cert-SHA256 check and returns null, so events can never decrypt without this port.
 * No instruction filters: the method is `native` (no implementation) and
 * class + name + parameters are unique.
 */
internal object DashDecryptFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer/Dash;",
    name = "dashStr",
    returnType = "[B",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
    ),
)
