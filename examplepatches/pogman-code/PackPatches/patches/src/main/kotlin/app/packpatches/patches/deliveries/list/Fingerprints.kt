package app.packpatches.patches.deliveries.list

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Binds a delivery of the main list, with its estimated date.
 */
object DeliveryListItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("hasUnread"),
        string("childMinEstimated")
    )
)
