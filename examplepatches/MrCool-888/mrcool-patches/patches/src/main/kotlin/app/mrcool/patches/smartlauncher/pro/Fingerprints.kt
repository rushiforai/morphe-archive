/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package app.mrcool.patches.smartlauncher.pro

import app.morphe.patcher.Fingerprint

private object PurchasableItemClassFingerprint : Fingerprint(
    strings = listOf("PurchasableItem(activationString=")
)

object PurchasableItemGetFingerprint : Fingerprint(
    classFingerprint = PurchasableItemClassFingerprint,
    name = "b",
    parameters = listOf(),
    returnType = "Z"
)
