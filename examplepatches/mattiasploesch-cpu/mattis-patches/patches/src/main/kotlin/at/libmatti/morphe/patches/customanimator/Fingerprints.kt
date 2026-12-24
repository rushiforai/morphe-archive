package at.libmatti.morphe.patches.customanimator

import app.morphe.patcher.Fingerprint

object BillingStatusFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/List;"
    ),
    strings = listOf("purchaseState"),
)
