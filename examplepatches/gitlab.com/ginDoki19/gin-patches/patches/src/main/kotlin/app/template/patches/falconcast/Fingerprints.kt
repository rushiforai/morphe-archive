package app.template.patches.falconcast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ParseAppConfigFingerprint : Fingerprint(
    definingClass = "Lw7/g;",
    name = "h",
    returnType = "Lq7/a;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/falconnew/live/app/ProApplication;",
        "Lorg/json/JSONObject;",
    ),
    filters = listOf(
        string("app_version"),
        string("external_ad_enbled"),
        string("banner_ads"),
        string("support_ads"),
    ),
)

internal object DashClassInitializerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer/Dash;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("native-lib")),
)

internal object DashNativeDecodeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer/Dash;",
    name = "nativeDashStr",
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

internal object DashNativeSelfCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer/Dash;",
    name = "nativeSect",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

internal object MainActivityStartAdFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/activities/MainActivity;",
    name = "y",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("adAction"), string("arg_ad")),
)

internal object SplashUpdateGateFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/activities/SplashActivity;",
    name = "F",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.IF_LE)),
)

internal object MainActivityNotificationPromptFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/activities/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

internal object SplashNotificationPromptFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/activities/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.IF_LT),
        string("android.permission.POST_NOTIFICATIONS", location = MatchAfterImmediately()),
    ),
)

internal object PlayerPromoCardFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/activities/PlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object EventFeedPromoCardFingerprint : Fingerprint(
    definingClass = "Lm7/q;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

internal object PushMessageFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/firebase/PushService;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lwc/q;"),
)

internal object PushTokenFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/firebase/PushService;",
    name = "d",
    returnType = "V",
    parameters = emptyList(),
)

internal object RootRequestWrapperFingerprint : Fingerprint(
    definingClass = "Lr7/m;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lnh/p;",
        "Lr7/l;",
        "Z",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroidx/emoji2/text/o;", name = "d"),
        methodCall(definingClass = "Ljb/b;", name = "N"),
    ),
)
