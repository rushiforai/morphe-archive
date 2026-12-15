package app.zdrgon.patches.divtracker.misc

import app.morphe.patcher.Fingerprint

object PremiumLevelFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("LF4/i;", "Lkotlin/coroutines/Continuation;"),
    definingClass = "LA4/b;",
    name = "f"
)
