package app.notknownn.patches.smartlauncher

import app.morphe.patcher.Fingerprint

// ===== Premium =====

// zi9.b()Z - subscription/activation state of a purchasable item (6.6 build 031: ze9).
object PremiumActiveFingerprint : Fingerprint(
    definingClass = "Lzi9;",
    name = "b",
)

// d5a.<init>(ZZ)V - license status state (LicenseStatus), constructed with two booleans
// (6.6 build 031: b1a).
object LicenseStatusCtorFingerprint : Fingerprint(
    definingClass = "Ld5a;",
    name = "<init>",
    parameters = listOf("Z", "Z"),
)

// ===== Telemetry =====

// App.p()Z - reports the analytics collection setting.
object AnalyticsFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "p",
)

// wo4.d(Z)V - toggles Crashlytics collection (6.6 build 031: il4).
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = "Lwo4;",
    name = "d",
    parameters = listOf("Z"),
)

// ===== Signature check =====

// ie8.l([B)Ljava/lang/String; - converts certificate bytes to a hex hash (SHA-1 helper;
// 6.6 build 031: qa8).
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lie8;",
    name = "l",
    parameters = listOf("[B"),
)

// ===== Promotions =====

// z3a.<init>(...49 params...) - remote-config promo snapshot constructor; promo flags live in
// fields f/j/k/x/y (ctor params p6/p12/p13/p26/p27; 6.6 build 031: xz9 41 params).
object PromoConfigCtorFingerprint : Fingerprint(
    definingClass = "Lz3a;",
    name = "<init>",
)

// gw4.L()Z - rating-activity eligibility gate (6.6 build 031: j66.I()Z).
object PromoGateFingerprint : Fingerprint(
    definingClass = "Lgw4;",
    name = "L",
)

// gw4.A(Landroid/app/Activity;)V - opens the Play Store rating page (6.6 build 031: j66.C).
object PromoScreenFingerprint : Fingerprint(
    definingClass = "Lgw4;",
    name = "A",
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

// k6b.b()Z - seasonal promotion gate (6.6 build 031: s0b).
object SeasonalPromoFingerprint : Fingerprint(
    definingClass = "Lk6b;",
    name = "b",
)

// ===== Privacy / terms =====

// ir2.<init>()V - seeds the onboarding state (terms acceptance flag in hr2; 6.6 build 031: dp2).
object OnboardingInitFingerprint : Fingerprint(
    definingClass = "Lir2;",
    name = "<init>",
    parameters = emptyList(),
)

// tq2.invoke()Ljava/lang/Object; - gates the "continue/accept" action (6.6 build 031: no2).
object ConsentGateFingerprint : Fingerprint(
    definingClass = "Ltq2;",
    name = "invoke",
    parameters = emptyList(),
)

// ===== Dual light/dark wallpaper (6.6 build 031+ only) =====

// te0.invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object; - shared wallpaper-apply coroutine
// (6.6 build 031: ce0); the capture hook goes right before WallpaperManager.getInstance.
object WallpaperApplyCoroutineFingerprint : Fingerprint(
    definingClass = "Lte0;",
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

// WallpaperSelectorActivity.onResume() - adds the dual-wallpaper switch card + reload button.
object WallpaperSelectorResumeFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/wallpaperPicker/WallpaperSelectorActivity;",
    name = "onResume",
    parameters = emptyList(),
)

// ===== App page: no category bar by default (opt-in) =====

// ss3.J(Lai3;)V - handles the auto-app-sorting consent events (6.6 build 031: cp3.I(Lke3;)V).
// Its EnableCategories branch (:pswitch_7) writes the "enableCategory" pref (Lf59->O:La59 =
// Boolean.TRUE); the patch swaps that argument to Boolean.FALSE so a fresh install keeps the
// plain "All apps" app page.
object CategoryAutoEnableFingerprint : Fingerprint(
    definingClass = "Lss3;",
    name = "J",
    parameters = listOf("Lai3;"),
)
