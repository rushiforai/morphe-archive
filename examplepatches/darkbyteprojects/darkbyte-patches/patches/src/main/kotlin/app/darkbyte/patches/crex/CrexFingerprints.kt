package app.darkbyte.patches.crex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AdsEligibleFingerprint : Fingerprint(
    definingClass = "Lin/cricketexchange/app/cricketexchange/utils/application/MyApplication;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("expiry_date"),
        string("0000-00-00"),
        methodCall(definingClass = "Ljava/util/Date;", name = "after"),
    ),
)

internal object HomeExpiryCheckFingerprint : Fingerprint(
    definingClass = "Lin/cricketexchange/app/cricketexchange/activities/HomeActivity;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("payment"),
        string("expiry_date"),
        methodCall(definingClass = "Ljava/util/Date;", name = "after"),
        opcode(Opcode.SPUT_BOOLEAN),
    ),
)

internal object FanCodeTrialEndFingerprint : Fingerprint(
    name = "onFinish",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("00:00 Free"),
        string("00:00"),
        methodCall(definingClass = "Landroid/view/View;", name = "setVisibility"),
    ),
)

internal object FanCodeTrialStartFingerprint : Fingerprint(
    definingClass = "Lin/cricketexchange/app/cricketexchange/fancode/CrexLiveStreamActivity;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("onFreeTrialStart: "),
    ),
)

internal object FanCodeTrialGuardFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("too_many_session"),
    ),
)

internal object FanCodeTrialUidFingerprint : Fingerprint(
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

internal object FanCodeTrialViewFingerprint : Fingerprint(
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

internal object FanCodeTrialOverlayFingerprint : Fingerprint(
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

internal object FanCodeErrorFingerprint : Fingerprint(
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

internal object PremiumPurchasePlanToggleFingerprint : Fingerprint(
    definingClass = "Lin/cricketexchange/app/cricketexchange/premium/view/PremiumPurchaseActivity;",
    name = "H2",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object PremiumPurchaseAlreadyPremiumFingerprint : Fingerprint(
    definingClass = "Lin/cricketexchange/app/cricketexchange/premium/view/PremiumPurchaseActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lin/cricketexchange/app/cricketexchange/utils/StaticHelper;",
            name = "n1",
        ),
        opcode(Opcode.IF_NEZ),
    ),
)