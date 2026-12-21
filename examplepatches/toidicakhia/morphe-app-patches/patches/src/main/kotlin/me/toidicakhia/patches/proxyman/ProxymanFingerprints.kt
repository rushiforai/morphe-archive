package me.toidicakhia.patches.proxyman

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * LicenseEntitlement.toString(), which prints the entitlement's premium flag,
 * active plan and status. The obfuscated data class name changes between
 * builds, so match the generated toString() by its output strings.
 */
internal object LicenseEntitlementToStringFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        "LicenseEntitlement(isPremium=",
        ", activePlan=",
        ", status=",
    ),
)
