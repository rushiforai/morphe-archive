package app.bin0culars.patches.reddit.layout.snapscroll

import app.morphe.patcher.Fingerprint

object FlingAnimationInvokeSuspendFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/gestures/ScrollingLogic\$doFlingAnimation\$2;",
    name = "invokeSuspend",
)
