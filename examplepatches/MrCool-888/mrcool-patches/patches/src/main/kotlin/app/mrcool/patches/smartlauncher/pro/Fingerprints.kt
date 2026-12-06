/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package app.mrcool.patches.smartlauncher.pro

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private object PurchasableItemClassFingerprint : Fingerprint(
    strings = listOf("PurchasableItem(activationString=")
)

object PurchasableItemGetFingerprint : Fingerprint(
    classFingerprint = PurchasableItemClassFingerprint,
    name = "b",
    parameters = listOf(),
    returnType = "Z"
)

private object LicenseStatusClassFingerprint : Fingerprint(
    strings = listOf("LicenseStatus(hasSL3ProLicense=")
)

object LicenseStatusConstructorFingerprint : Fingerprint(
    classFingerprint = LicenseStatusClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Z", "Z"),
    returnType = "V"
)
