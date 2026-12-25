package app.template.patches.hamrokeyboard.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * dd.a is the subscription feature cache. Its suspend gate e() returns the
 * cached DISABLE_BANNER_AD flag read by MiniAppBrowserActivity, and falls
 * through to the subscription setter i() when the cache is cold.
 */
object MiniAppBannerAdGateFingerprint : Fingerprint(
    definingClass = "Ldd/a;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lee/f;"),
    filters = listOf(
        string("call to 'resume' before 'invoke' with coroutine"),
        methodCall(
            definingClass = "Ldd/a;",
            name = "i",
            returnType = "V",
            parameters = listOf("Lcom/hamropatro/subscription/SubscriptionDTO;", "Z"),
        ),
    ),
)