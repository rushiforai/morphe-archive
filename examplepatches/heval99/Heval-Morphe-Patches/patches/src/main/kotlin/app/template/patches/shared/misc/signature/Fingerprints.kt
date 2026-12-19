package app.template.patches.shared.misc.signature

import app.morphe.patcher.Fingerprint

internal fun attachBaseContextFingerprint(applicationClass: String) = Fingerprint(
    definingClass = applicationClass,
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
