package app.notknownn.patches.smartlauncher

import app.morphe.patcher.Fingerprint

// ===== Premium =====

// o69.b()Z - subscription/activation state of a purchasable item.
object PremiumActiveFingerprint : Fingerprint(
    definingClass = "Lo69;",
    name = "b",
)

// bt9.b()Lys9; - builds the purchase state object.
object PurchaseStateFingerprint : Fingerprint(
    definingClass = "Lbt9;",
    name = "b",
)

// zs9.invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object; - coroutine that builds the purchase state.
object PurchaseStateCoroutineFingerprint : Fingerprint(
    definingClass = "Lzs9;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
)

// ===== Telemetry =====

// App.p()Z - reports the analytics collection setting.
object AnalyticsFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "p",
)

// hf4.d(Z)V - toggles Crashlytics collection.
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = "Lhf4;",
    name = "d",
    parameters = listOf("Z"),
)

// ===== Signature check =====

// mx.invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object; - contains the "Not genuine apk" anti-tamper block.
object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lmx;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
)

// ===== Promotions =====

// PrefMenuActivity.o()V - binds the preferences menu, including the promo/tips area.
object PrefMenuPromoFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/preferences/prefMenu/PrefMenuActivity;",
    name = "o",
)

// TipsArea.d(Z)V - renders the tips/promotion area.
object TipsAreaFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/preferences/prefMenu/tips/TipsArea;",
    name = "d",
    parameters = listOf("Z"),
)

// vrb.G()Z - promotion eligibility gate.
object PromoGateFingerprint : Fingerprint(
    definingClass = "Lvrb;",
    name = "G",
)

// vrb.C(Landroid/app/Activity;)V - shows the promotion screen.
object PromoScreenFingerprint : Fingerprint(
    definingClass = "Lvrb;",
    name = "C",
    parameters = listOf("Landroid/app/Activity;"),
)

// HomeScreen.onResume()V - opens LeavingPremiumActivity for lapsed promos.
object HomeScreenPromoFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/HomeScreen;",
    name = "onResume",
)

// pj8.h(Lur9;)Z - evaluates whether a promotion should be shown.
object PromoEligibilityFingerprint : Fingerprint(
    definingClass = "Lpj8;",
    name = "h",
    parameters = listOf("Lur9;"),
)

// b8a.a()Lu7a; - returns the active promo item from the seasonal list.
object PromoListFingerprint : Fingerprint(
    definingClass = "Lb8a;",
    name = "a",
)

// ku8.e()V - builds the preference menu rows, including promo rows.
object MenuRowsFingerprint : Fingerprint(
    definingClass = "Lku8;",
    name = "e",
)

// ===== Privacy / terms =====

// ql2.<init>()V - seeds the P12 state (terms acceptance flags).
object Pl2InitFingerprint : Fingerprint(
    definingClass = "Lql2;",
    name = "<init>",
)

// al2.invoke()Ljava/lang/Object; - gates the "continue/accept" action.
object ConsentGateFingerprint : Fingerprint(
    definingClass = "Lal2;",
    name = "invoke",
)

// jdd.s(...) - terms/privacy UI block.
object TermsUiFingerprint : Fingerprint(
    definingClass = "Ljdd;",
    name = "s",
    parameters = listOf(
        "Lac7;", "Lfz9;", "Lpl2;", "Lkotlinx/coroutines/flow/Flow;",
        "Z", "Lku4;", "Lku4;", "La62;", "I",
    ),
)

// jdd.v(ZLku4;ZLa62;I)V - renders the terms text/checkbox container.
object TermsContainerFingerprint : Fingerprint(
    definingClass = "Ljdd;",
    name = "v",
    parameters = listOf("Z", "Lku4;", "Z", "La62;", "I"),
)

// jdd.i(...) - the continue button composable.
object ContinueButtonFingerprint : Fingerprint(
    definingClass = "Ljdd;",
    name = "i",
    parameters = listOf(
        "Lpl2;", "Lkotlinx/coroutines/flow/Flow;", "Lku4;", "Lku4;", "La62;", "I",
    ),
)
