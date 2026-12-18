package app.packpatches.patches.deliveries.amazon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Signs in to an Amazon account: gets the order history, then posts the sign-in form to /ap/signin.
 */
object AmazonCheckLoginFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("checkLogin for "),
        string("/ap/signin")
    )
)

/**
 * Adds the packages of an Amazon order from its order details page, keyed by the itemId of their tracking link.
 */
object AmazonOrderPackagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/util/Date;", "I", "L", "L"),
    filters = listOf(
        string("shipment-top-row"),
        string("itemId")
    )
)

/**
 * Returns the tracking link of an Amazon package.
 */
object AmazonTrackingLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "I", "Ljava/lang/String;"),
    filters = listOf(
        string("/progress-tracker/package/?itemId=")
    )
)
