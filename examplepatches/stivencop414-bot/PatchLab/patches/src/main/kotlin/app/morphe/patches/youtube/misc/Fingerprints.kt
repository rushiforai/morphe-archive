package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val FIREBASE_ANALYTICS_DESCRIPTOR = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
internal const val FIREBASE_HELPER_DESCRIPTOR = "Lito;"
internal const val FIREBASE_TOGGLE_DESCRIPTOR = "Laldk;"
internal const val NEW_VERSION_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/application/upgrade/NewVersionAvailableActivity;"
internal const val SURFACE_VIEW_SECURE_DESCRIPTOR = "Laqbl;"

/**
 * `Laldk;->a()V` is the analytics collection toggler.
 *
 * Observed in 21.46.523: reads an `Integer` feature flag, compares it against
 * `0xf73140`, then calls `FirebaseAnalytics.a(Z)` with `1` or `0`. The class also
 * declares a `(Landroid/content/Context;Laldm;Lbwqg;Lbwqg;)V` constructor and
 * the `b:Z` / `c:Z` state fields.
 */
internal object FirebaseCollectionToggleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Integer;", name = "intValue"),
        methodCall(definingClass = FIREBASE_ANALYTICS_DESCRIPTOR, name = "a"),
    ),
)

/**
 * `NewVersionAvailableActivity.onCreate(Bundle)`.
 *
 * Observed in 21.46.523 and 21.46.524: a static call, `invoke-super ... Lizm;->onCreate`,
 * `Lrd;->setContentView(I)`, then `Intent.getParcelableExtra("forward_intent")` and
 * `Intent.getBooleanExtra("show_force_upgrade", false)`.
 *
 * The activity must call through to `super.onCreate()`, otherwise Android throws
 * `SuperNotCalledException` and the app crashes.
 */
internal object NewVersionActivityOnCreateFingerprint : Fingerprint(
    definingClass = NEW_VERSION_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("forward_intent", "show_force_upgrade"),
)

/**
 * Startup routing that decides whether the forced-upgrade screen is shown.
 *
 * Observed in 21.46.524 (`Lryk;->a(Ljava/lang/Object;)Ljava/lang/Object;`): compares the installed
 * version with the minimum version sent by the server (`Lagfo;->a(Lagfo;)I`), loads
 * `"show_force_upgrade"`, then `if-gez` skips building the
 * `Intent(context, NewVersionAvailableActivity.class)` when the installed version is new enough.
 * `onCreate` above is the only other method that holds this string, and its signature differs.
 */
internal object ForcedUpgradeRoutingFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("show_force_upgrade"),
)

/**
 * Secure surface wrapper `Laqbl;-><init>(Landroid/content/Context;Laqan;)`.
 *
 * Observed: the only `SurfaceView.setSecure` call site in the APK. It reads the
 * inherited `e:Landroid/view/SurfaceView;` field and calls `setSecure(true)`.
 */
internal object SecureSurfaceViewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/view/SurfaceView;", name = "setSecure"),
    ),
)