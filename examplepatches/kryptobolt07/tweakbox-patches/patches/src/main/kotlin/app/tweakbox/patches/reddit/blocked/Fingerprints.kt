package app.tweakbox.patches.reddit.blocked

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

internal const val INTERSTITIAL_FLOW =
    "Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel\$subscribeGenerateLoadedState\$showBlockedProfileInterstitialFlow\$1;"

/** Reddit's `!continued && profile.isBlocked`, which decides whether the "You have blocked" screen shows. */
internal object BlockedInterstitialFlowFingerprint : Fingerprint(
    definingClass = INTERSTITIAL_FLOW,
    name = "invokeSuspend",
)

private const val CLICK = "Lkotlin/jvm/functions/Function0;"

/** The "You have blocked" screen: username, three actions, and its three content slots by their Compose keys. */
internal object BlockedInterstitialFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", CLICK, CLICK, CLICK, "L", "I"),
    returnType = "V",
    filters = listOf(
        literal(0x39742fa4),
        literal(0x273c92c3),
        literal(0x1504f5e2),
    ),
)
