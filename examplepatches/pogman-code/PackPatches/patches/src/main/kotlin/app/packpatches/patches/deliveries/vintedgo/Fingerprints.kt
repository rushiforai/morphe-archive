package app.packpatches.patches.deliveries.vintedgo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fills the list of carriers, then indexes them by name with a few former names.
 */
object CarrierListFingerprint : Fingerprint(
    definingClass = "LQ5/i;",
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("DPDDetailed"),
        string("Liefery")
    )
)

/**
 * The extension's empty class that the patch turns into a carrier.
 */
object VintedGo : Fingerprint(
    definingClass = PROVIDER_CLASS,
    name = "<init>"
)

/**
 * Fills the navigation drawer, with a menu entry for each carrier in use.
 */
object DrawerMenuFingerprint : Fingerprint(
    definingClass = "LL/g;",
    isStatic = true,
    returnType = "V",
    parameters = listOf("LL/g;", "Ljava/util/List;"),
    filters = listOf(
        methodCall(definingClass = "LQ5/i;", name = "t")
    )
)
