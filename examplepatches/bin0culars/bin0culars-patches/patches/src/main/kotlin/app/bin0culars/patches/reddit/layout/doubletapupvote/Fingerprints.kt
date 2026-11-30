package app.bin0culars.patches.reddit.layout.doubletapupvote

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/DoubleTapUpvotePatch;"

object VoteButtonLambdaFingerprint : Fingerprint(
    filters = listOf(
        newInstance("Lcom/reddit/feeds/ui/events/OnVoteClicked;"),
        methodCall(definingClass = "Lcom/reddit/feeds/ui/events/OnVoteClicked;", name = "<init>"),
        methodCall(definingClass = "Lkotlin/jvm/functions/Function1;", name = "invoke"),
    ),
)

object OnClickLinkCtorFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/ui/events/OnClickLink;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;", "Ljava/lang/String;", "Z", "L", "Z",
        "Lcom/reddit/ads/analytics/ClickLocation;", "L", "Ljava/lang/Integer;", "I",
    ),
)
