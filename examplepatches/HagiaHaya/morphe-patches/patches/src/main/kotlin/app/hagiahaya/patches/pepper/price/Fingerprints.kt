package app.hagiahaya.patches.pepper.price

import app.morphe.patcher.Fingerprint

/**
 * Deals in lists and with their details, as the REST API returns them. Their names are kept,
 * because kotlinx.serialization needs them, and the app reads them through the getters only.
 */
internal class GetShippingCostsDisplayFingerprint(threadClass: String) : Fingerprint(
    definingClass = threadClass,
    name = "getShippingCostsDisplay",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
