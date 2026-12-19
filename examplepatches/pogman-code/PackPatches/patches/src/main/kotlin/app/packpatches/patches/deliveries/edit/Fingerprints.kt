package app.packpatches.patches.deliveries.edit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Builds the delivery form (creation and edition).
 */
object DeliveryFormFingerprint : Fingerprint(
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    filters = listOf(
        string("orrs:PROVIDER"),
        string("orrs:CATEGORY_ID")
    )
)
