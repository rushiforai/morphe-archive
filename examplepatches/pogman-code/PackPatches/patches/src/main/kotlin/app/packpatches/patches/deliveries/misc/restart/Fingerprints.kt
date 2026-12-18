package app.packpatches.patches.deliveries.misc.restart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Starts RestartActivity, which then kills the app process.
 */
object RestartAppFingerprint : Fingerprint(
    definingClass = "Lde/orrs/deliveries/RestartActivity;",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("orrs:RESTART_INTENTS")
    )
)
