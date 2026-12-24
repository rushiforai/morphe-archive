package app.tweakbox.patches.reddit.blocked

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val INTERSTITIAL_FLOW =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$subscribeGenerateLoadedState\$showBlockedProfileInterstitialFlow\$1;"

/** Reddit's `!continued && profile.isBlocked`, which decides whether the "You have blocked" screen shows. */
internal object BlockedInterstitialFlowFingerprint : Fingerprint(
    definingClass = INTERSTITIAL_FLOW,
    name = "invokeSuspend",
)

private const val CLICK = "Lkotlin/jvm/functions/Function0;"

private const val CONTENT_SLOT = "Lkotlin/jvm/functions/Function2;"

/**
 * The "You have blocked" screen: username and three actions, which it passes on with four content slots to its
 * container composable (modifier, flag, four slots, composer, two Compose flags).
 */
internal object BlockedInterstitialFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", CLICK, CLICK, CLICK, "L", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(
            parameters = listOf("L", "Z", CONTENT_SLOT, CONTENT_SLOT, CONTENT_SLOT, CONTENT_SLOT, "L", "I", "I"),
            returnType = "V",
        ),
    ),
)
