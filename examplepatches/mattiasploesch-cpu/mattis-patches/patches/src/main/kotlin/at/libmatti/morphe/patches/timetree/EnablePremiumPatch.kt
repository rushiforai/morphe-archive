package at.libmatti.morphe.patches.timetree

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import at.libmatti.morphe.patches.shared.CheckLicenseFingerprint
import at.libmatti.morphe.patches.shared.Constants.COMPATABILITY_TIMETREE
import at.libmatti.morphe.patches.shared.HandleTrialEndFingerprint
import at.libmatti.morphe.patches.shared.IsForegroundFingerprint
import at.libmatti.morphe.patches.shared.IsIsolatedProcessFingerprint
import at.libmatti.morphe.patches.shared.IsLocalCheckPassedFingerprint
import at.libmatti.morphe.patches.shared.PerformLocalInstallerCheckFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

val enablePremiumPatch = patch(name = "Enable Premium", description = "Enable premium for the user", default = true) {
    compatibleWith(COMPATABILITY_TIMETREE)
    dependsOn(removeSignatureCheck, removePairipPatch)
    execute {
        CheckLicenseFingerprint.method.returnEarly()
        TimeTreePremiumCheckFingerprints.method.returnEarly(true)
        PerformLocalInstallerCheckFingerprint.method.returnEarly(true)
        IsIsolatedProcessFingerprint.method.returnEarly(false)
        IsLocalCheckPassedFingerprint.method.returnEarly(true)
        IsForegroundFingerprint.method.returnEarly(true)
        HandleTrialEndFingerprint.method.returnEarly()

        // Subscription state checks always report an active subscription.
        val statusMatches = TimeTreeSubscriptionStatusFingerprint.matchAllOrNull().orEmpty()
        check(statusMatches.size == 2) {
            "Expected 2 subscription status checks, found ${statusMatches.size}"
        }
        statusMatches.forEach { it.method.returnEarly(true) }
        TimeTreeSubscriptionStatusFingerprint.clearMatch()

        // Force the billing layer into its built-in DEBUG mode so it returns
        // dummy subscription plans and an empty purchase list without Play Billing.
        TimeTreeBillingProductsFingerprint.matchAllOrNull().orEmpty().forEach {
            forceBillingDebug(it.method)
        }
        TimeTreeBillingProductsFingerprint.clearMatch()

        TimeTreeBillingPurchasesFingerprint.matchAllOrNull().orEmpty().forEach {
            forceBillingDebug(it.method)
        }
        TimeTreeBillingPurchasesFingerprint.clearMatch()
    }
}

/**
 * Overwrites the billing mode field with the enum's DEBUG constant.
 * Field names are discovered from the method itself, so no obfuscated names
 * are hardcoded.
 */
private fun forceBillingDebug(method: MutableMethod) {
    val classType = method.definingClass
    val instructions = method.implementation?.instructions ?: return

    val modeField = instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.definingClass == classType }
        ?: error("Billing mode field not found in ${method.name}")

    val debugField = instructions
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.type == modeField.type && it.definingClass != classType }
        ?: error("Billing DEBUG constant not found in ${method.name}")

    method.addInstructions(
        0,
        "sget-object v0, ${debugField.definingClass}->${debugField.name}:${debugField.type}\n" +
            "iput-object v0, p0, ${modeField.definingClass}->${modeField.name}:${modeField.type}",
    )
}
