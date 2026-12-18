package app.packpatches.patches.deliveries.dpdfr

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Builds the DPD France tracking link.
 */
object DpdFrTrackingLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "I", "Ljava/lang/String;"),
    filters = listOf(
        string("https://trace.dpd.fr/")
    )
)
