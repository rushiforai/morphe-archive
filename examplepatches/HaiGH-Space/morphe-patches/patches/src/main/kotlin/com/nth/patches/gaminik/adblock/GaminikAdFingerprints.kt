package com.nth.patches.gaminik.adblock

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
