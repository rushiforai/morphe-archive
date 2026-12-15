package app.morphe.patches.ltlk

import app.morphe.patcher.Fingerprint

private const val ENDING_FRAGMENT = "Lmar/sx2/t0/business/ending/ui/fragment/EndingSuperFragment;"
private const val BOX_DATA = "Lmar/sx2/t0/business/ending/model/BoxData;"

/** com.pairip.application.Application.attachBaseContext(Context) - calls LicenseClient.checkLicense. */
internal object PairipAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** BoxData.w() - returns the BoxTypeEnum of the reward box. */
internal object BoxDataGetTypeFingerprint : Fingerprint(
    definingClass = BOX_DATA,
    name = "w",
    returnType = "Lmar/sx2/t0/business/ending/model/BoxTypeEnum;",
    parameters = listOf(),
)

/** EndingSuperFragment.D5(EndingSuperFragment) - loads / shows the ending banner ad. */
internal object EndingShowBannerAdFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "D5",
    returnType = "V",
    parameters = listOf(ENDING_FRAGMENT),
)

/** EndingSuperFragment.d3(EndingSuperFragment) - (re)creates the BidmadBannerAd. */
internal object EndingReloadBannerAdFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "d3",
    returnType = "V",
    parameters = listOf(ENDING_FRAGMENT),
)

/** EndingSuperFragment.e3() - launches AdmobRewardedAdActivity (reward ad). */
internal object EndingRewardAdFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "e3",
    returnType = "V",
    parameters = listOf(),
)

/** EndingSuperFragment.e5() - builds and shows the "more" medium ad area. */
internal object EndingMediumAdFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "e5",
    returnType = "V",
    parameters = listOf(),
)

/** EndingSuperFragment.k5(boolean) - shows the lock overlay and the "상자 만드는 중" text (SV_2_000982). */
internal object EndingBoxRefreshingFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "k5",
    returnType = "V",
    parameters = listOf("Z"),
)

/** ed.a.k(Context) - returns true when one of ~100 auto clicker / macro apps is installed. */
internal object AutoClickerInstalledFingerprint : Fingerprint(
    definingClass = "Led/a;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/** he.j.X(String) - stores the captcha pattern key sent by the server (he.j.C() reads it back). */
internal object CaptchaPatternKeySetterFingerprint : Fingerprint(
    definingClass = "Lhe/j;",
    name = "X",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** EndingSuperFragment.j4() - shows the loading overlay and requests a new captcha pattern from the server. */
internal object EndingRequestCaptchaPatternFingerprint : Fingerprint(
    definingClass = ENDING_FRAGMENT,
    name = "j4",
    returnType = "V",
    parameters = listOf(),
)
