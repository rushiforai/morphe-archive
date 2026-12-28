package app.notknownn.patches.smartlauncher

import app.morphe.patcher.Fingerprint

// ===== Premium =====

// ze9.b()Z - subscription/activation state of a purchasable item.
object PremiumActiveFingerprint : Fingerprint(
    definingClass = "Lze9;",
    name = "b",
)

// b1a.<init>(ZZ)V - license status state, constructed with two booleans.
object LicenseStatusCtorFingerprint : Fingerprint(
    definingClass = "Lb1a;",
    name = "<init>",
    parameters = listOf("Z", "Z"),
)

// ===== Telemetry =====

// App.p()Z - reports the analytics collection setting.
object AnalyticsFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "p",
)

// il4.d(Z)V - toggles Crashlytics collection.
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = "Lil4;",
    name = "d",
    parameters = listOf("Z"),
)

// ===== Signature check =====

// qa8.n([B)Ljava/lang/String; - converts certificate bytes to a hex hash (SHA-1 helper).
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lqa8;",
    name = "n",
    parameters = listOf("[B"),
)

// ===== Promotions =====

// xz9.<init>(...41 params...) - remote-config promo snapshot constructor; promo flags live here.
object PromoConfigCtorFingerprint : Fingerprint(
    definingClass = "Lxz9;",
    name = "<init>",
)

// j66.I()Z - rating-activity eligibility gate.
object PromoGateFingerprint : Fingerprint(
    definingClass = "Lj66;",
    name = "I",
)

// j66.C(Landroid/app/Activity;)V - opens the Play Store rating page.
object PromoScreenFingerprint : Fingerprint(
    definingClass = "Lj66;",
    name = "C",
    parameters = listOf("Landroid/app/Activity;"),
)

// TipsArea.d(Z)V - renders the tips/promotion area.
object TipsAreaFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/preferences/prefMenu/tips/TipsArea;",
    name = "d",
    parameters = listOf("Z"),
)

// PrefMenuActivity.s()V - builds the preferences menu, including the promo rows.
object PrefMenuPromoFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/preferences/prefMenu/PrefMenuActivity;",
    name = "s",
)

// s0b.b()Z - seasonal promotion gate.
object SeasonalPromoFingerprint : Fingerprint(
    definingClass = "Ls0b;",
    name = "b",
)

// ===== Privacy / terms =====

// dp2.<init>()V - seeds the onboarding state (terms acceptance flag in cp2).
object OnboardingInitFingerprint : Fingerprint(
    definingClass = "Ldp2;",
    name = "<init>",
    parameters = emptyList(),
)

// no2.invoke()Ljava/lang/Object; - gates the "continue/accept" action.
object ConsentGateFingerprint : Fingerprint(
    definingClass = "Lno2;",
    name = "invoke",
    parameters = emptyList(),
)

// ===== Dual light/dark wallpaper (6.6 build 031 only) =====

// ce0.invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object; - shared wallpaper-apply coroutine;
// the capture hook goes right before WallpaperManager.getInstance / setBitmap.
object WallpaperApplyCoroutineFingerprint : Fingerprint(
    definingClass = "Lce0;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
)

// App.onConfigurationChanged(Configuration) - night-mode flip trigger.
object AppConfigurationChangedFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "onConfigurationChanged",
    parameters = listOf("Landroid/content/res/Configuration;"),
)

// App.onCreate() - cold-start mode reconciliation.
object AppCreateFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "onCreate",
    parameters = emptyList(),
)

// WallpaperSelectorActivity.onResume() - adds the dual-wallpaper switch card under "Wallpaper".
object WallpaperSelectorResumeFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/wallpaperPicker/WallpaperSelectorActivity;",
    name = "onResume",
    parameters = emptyList(),
)

// ===== App page: no category bar by default (opt-in) =====

// cp3.I(Lke3;)V - handles the auto-app-sorting consent events. Its EnableCategories branch
// (ke3 ordinal 1) writes the "enableCategory" pref (Lj19->O = Boolean.TRUE); the patch swaps
// that argument to Boolean.FALSE so a fresh install keeps the plain "All apps" app page.
object CategoryAutoEnableFingerprint : Fingerprint(
    definingClass = "Lcp3;",
    name = "I",
    parameters = listOf("Lke3;"),
)
