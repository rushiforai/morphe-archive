package com.nth.patches.gaminik.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching RewardedAdActivity onCreate.
 */
object GaminikRewardedAdActivityFingerprint : Fingerprint(
    definingClass = "Lcom/gaminik/ui/home/RewardedAdActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)
