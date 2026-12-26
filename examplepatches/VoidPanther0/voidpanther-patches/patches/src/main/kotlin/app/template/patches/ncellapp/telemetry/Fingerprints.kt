package app.template.patches.ncellapp.telemetry

import app.morphe.patcher.Fingerprint

object ClarityInitializeActivityFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/clarity/Clarity;",
    name = "initialize",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/app/Activity;", "Lcom/microsoft/clarity/ClarityConfig;"),
)

object ClarityInitializeContextFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/clarity/Clarity;",
    name = "initialize",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/content/Context;", "Lcom/microsoft/clarity/ClarityConfig;"),
)
