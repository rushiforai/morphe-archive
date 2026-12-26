package app.template.patches.meroshare.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

/*
 * SplashActivity.onCreate posts a delayed navigation runnable (1500 ms).
 * Matching the literal delay keeps the anchor stable across minor changes.
 */
object SplashDelayFingerprint : Fingerprint(
    definingClass = "Lcom/meroshare/app/SplashActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        literal(0x5dc),
    ),
)
