package app.patches.crex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AdsEligible : Fingerprint(
    definingClass = Constants.MY_APPLICATION,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("expiry_date"),
        string("0000-00-00"),
        methodCall(definingClass = "Ljava/util/Date;", name = "after"),
    ),
)

internal object HomeExpiryCheck : Fingerprint(
    definingClass = Constants.HOME_ACTIVITY,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("payment"),
        string("expiry_date"),
        methodCall(definingClass = "Ljava/util/Date;", name = "after"),
        opcode(Opcode.SPUT_BOOLEAN),
    ),
)

internal object SplashLoader : Fingerprint(
    definingClass = Constants.SPLASH_ACTIVITY,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("splash_screen_url"),
        string("splash_lottie"),
    ),
)

internal object SplashTimer : Fingerprint(
    definingClass = Constants.SPLASH_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("splash_time"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getInt"),
    ),
)

internal object SplashBackground : Fingerprint(
    definingClass = Constants.SPLASH_ACTIVITY,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(type = "Landroid/graphics/drawable/Drawable;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Landroid/view/Window;", name = "setBackgroundDrawable"),
    ),
)

internal object FanCodeTrialEnd : Fingerprint(
    name = "onFinish",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("00:00 Free"),
        string("00:00"),
        methodCall(definingClass = "Landroid/view/View;", name = "setVisibility"),
    ),
)

internal object FanCodeTrialStart : Fingerprint(
    definingClass = Constants.FANCODE_LIVE_STREAM_ACTIVITY,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("onFreeTrialStart: "),
    ),
)

internal object FanCodeTrialGuard : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("too_many_session"),
    ),
)

internal object FanCodeTrialUid : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("tp-uid"),
        methodCall(
            definingClass = "Lcom/apollographql/apollo/api/http/HttpHeader;",
            name = "<init>",
        ),
    ),
)

internal object FanCodeTrialView : Fingerprint(
    definingClass = "Lcom/fancode/livestream/controls/FCFreeTrialView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/util/AttributeSet;",
        "I",
        "Landroid/util/AttributeSet;",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
    ),
)

internal object FanCodeTrialOverlay : Fingerprint(
    definingClass = "Lcom/fancode/livestream/container/FCLiveStreamView;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/app/Activity;"),
    filters = listOf(
        fieldAccess(
            type = "Lcom/fancode/livestream/controls/FCFreeTrialOverView;",
            opcode = Opcode.IGET_OBJECT,
        ),
    ),
)

internal object FanCodeError : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/fancode/livestream/PlayerError;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("Error loading video! Hit Retry."),
        string("Error loading media"),
    ),
)
