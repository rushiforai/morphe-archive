package app.notknownn.patches.smartlauncher

import app.morphe.patcher.Fingerprint

// ===== Premium =====

// uf9.b()Z - subscription/activation state of a purchasable item.
object PremiumActiveFingerprint : Fingerprint(
    definingClass = "Luf9;",
    name = "b",
)

// o1a.<init>(ZZ)V - license status state, constructed with two booleans.
object LicenseStatusCtorFingerprint : Fingerprint(
    definingClass = "Lo1a;",
    name = "<init>",
    parameters = listOf("Z", "Z"),
)

// ===== Telemetry =====

// App.p()Z - reports the analytics collection setting.
object AnalyticsFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "p",
)

// hm4.d(Z)V - toggles Crashlytics collection.
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = "Lhm4;",
    name = "d",
    parameters = listOf("Z"),
)

// ===== Signature check =====

// la8.n([B)Ljava/lang/String; - converts certificate bytes to a hex hash (SHA-1 helper).
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lla8;",
    name = "n",
    parameters = listOf("[B"),
)

// ===== Promotions =====

// k0a.<init>(...45 params...) - remote-config promo snapshot constructor; promo flags live here.
object PromoConfigCtorFingerprint : Fingerprint(
    definingClass = "Lk0a;",
    name = "<init>",
)

// tod.G()Z - promotion eligibility gate.
object PromoGateFingerprint : Fingerprint(
    definingClass = "Ltod;",
    name = "G",
)

// tod.w(Landroid/app/Activity;)V - shows the promotion screen.
object PromoScreenFingerprint : Fingerprint(
    definingClass = "Ltod;",
    name = "w",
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

// i1b.b()Z - seasonal promotion gate.
object SeasonalPromoFingerprint : Fingerprint(
    definingClass = "Li1b;",
    name = "b",
)

// ===== Privacy / terms =====

// bp2.<init>()V - seeds the onboarding/privacy state (terms acceptance flags).
object OnboardingInitFingerprint : Fingerprint(
    definingClass = "Lbp2;",
    name = "<init>",
    parameters = emptyList(),
)

// mo2.invoke()Ljava/lang/Object; - gates the "continue/accept" action.
object ConsentGateFingerprint : Fingerprint(
    definingClass = "Lmo2;",
    name = "invoke",
    parameters = emptyList(),
)

// lw9.s(ZLl15;ZLr82;I)V - terms/privacy composable block.
object TermsUiFingerprint : Fingerprint(
    definingClass = "Llw9;",
    name = "s",
    parameters = listOf("Z", "Ll15;", "Z", "Lr82;", "I"),
)
