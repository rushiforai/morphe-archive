package at.libmatti.morphe.patches.minesweeper

import app.morphe.patcher.Fingerprint

object MyBillingConstantsGetSubscriptionFingerprint : Fingerprint(
    definingClass = "Lminesweeper/Button/Mines/subscription/MyBillingConstants;",
    //accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    //returnType = "B",
    name = "getSubscription",
    // parameters = listOf("Landroid/content/Context;"),
)