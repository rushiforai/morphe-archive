package at.libmatti.morphe.patches.zooba

import app.morphe.patcher.Fingerprint

object IsSignatureValidFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Lcom/wildlifestudios/platform/services/purchases/google/verifier/ReceiptVerifierResponse;",
    ),
    strings = listOf("Exception_Reading_Signature"),
)