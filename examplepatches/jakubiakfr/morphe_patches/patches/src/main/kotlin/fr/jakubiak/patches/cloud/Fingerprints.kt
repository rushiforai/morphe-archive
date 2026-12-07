package fr.jakubiak.patches.cloud

import app.morphe.patcher.Fingerprint

object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/remarkable/mobile/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
