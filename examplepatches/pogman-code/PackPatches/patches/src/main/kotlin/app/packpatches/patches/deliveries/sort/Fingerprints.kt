package app.packpatches.patches.deliveries.sort

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Builds the query of the delivery list, with its sort order.
 */
object DeliveryListQueryFingerprint : Fingerprint(
    isStatic = true,
    returnType = "LJ5/A;",
    filters = listOf(
        string("laststatus"),
        string("SORT_DELIVERIES"),
        string("latestStatus")
    )
)
