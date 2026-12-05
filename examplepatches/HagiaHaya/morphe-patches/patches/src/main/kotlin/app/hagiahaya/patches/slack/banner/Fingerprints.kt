package app.hagiahaya.patches.slack.banner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Shows the banner at the start of a conversation of a free workspace, saying that messages and
 * files older than 90 days are hidden on the current plan, with an offer of a Pro trial.
 * R8 merged its class, MessageLimitEmptyStateHelperImpl, into another one, but kept the name.
 *
 * It is a suspend method taking the banner and a continuation; its unobfuscated name
 * presentFreePlanBanner survives into the merged class. The banner's analytics string
 * (pro_trial_awareness_banner) used to live here but moved into MessageLimitEmptyStateClogger,
 * which this method still calls to log the impression, so the call anchors the method instead.
 */
internal object PresentFreePlanBannerFingerprint : Fingerprint(
    name = "presentFreePlanBanner",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lslack/uikit/components/banner/SKBanner;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
    filters = listOf(
        methodCall(
            definingClass =
                "Lslack/services/messagelimitemptystate/clogs/MessageLimitEmptyStateClogger;",
            name = "trackMessageLimitEmptyStateBannerImpression",
        ),
    ),
)
