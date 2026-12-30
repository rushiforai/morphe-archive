package at.libmatti.morphe.patches.icebox

import app.morphe.patcher.Fingerprint

object IceboxPurchaseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Lcom/android/billingclient/api/Purchase;",
    ),
)

object IceboxPurchase2Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Lcom/android/billingclient/api/Purchase;",
    ),
)

object GetPurchaseStateFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf(),
    strings = listOf("purchaseState"),
)