package app.packpatches.patches.deliveries.colisprive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Parses the Colis Privé detail page: its history table, then the recipient.
 */
object ColisPriveParseFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L", "I", "L"),
    filters = listOf(
        string("\"bandeauTitre\""),
        string("\"divDesti\"")
    )
)
