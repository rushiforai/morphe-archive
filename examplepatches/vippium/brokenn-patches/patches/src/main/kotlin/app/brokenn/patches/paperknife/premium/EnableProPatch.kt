package app.brokenn.patches.paperknife.premium

import app.brokenn.patches.paperknife.shared.Constants.COMPATIBILITY_PAPERKNIFE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

private const val BILLING_LISTENER = "Lcom/android/billingclient/api/PurchasesUpdatedListener;"
private const val BOOLEAN_FALSE = "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"

private fun billingManagerMethod(name: String, vararg parameters: String) = Fingerprint(
    name = name,
    parameters = parameters.toList(),
    returnType = "V",
    custom = { _, classDef -> classDef.interfaces.any { it == BILLING_LISTENER } },
)

private val billingStateInitFingerprint = billingManagerMethod("<clinit>")
private val billingErrorFingerprint =
    billingManagerMethod("b", "Lcom/android/billingclient/api/BillingResult;")

private val isProSubscriberFingerprint = Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
    filters = listOf(string("is_pro_subscriber")),
)

private val closesApp: (Method, ClassDef) -> Boolean = { method, _ ->
    method.implementation?.instructions?.any { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.endsWith("->finishAffinity()V") == true
    } == true
}

private val updateFlowFingerprint = Fingerprint(
    parameters = listOf("Lcom/google/android/play/core/appupdate/AppUpdateInfo;"),
    returnType = "V",
    custom = closesApp,
)

private val installStateFingerprint = Fingerprint(
    name = "onStateUpdate",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    custom = closesApp,
)

private val updateFailureFingerprint = Fingerprint(
    name = "onFailure",
    parameters = listOf("Ljava/lang/Exception;"),
    returnType = "V",
    custom = closesApp,
)

@Suppress("unused")
val enableProPatch = bytecodePatch(
    name = "Enable Pro",
    description = "Unlocks all Pro features and removes the paywall and upsell banners.",
) {
    compatibleWith(COMPATIBILITY_PAPERKNIFE)

    execute {

        val init = billingStateInitFingerprint.method
        val instructions = init.implementation!!.instructions.toList()
        val falseIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == BOOLEAN_FALSE
        }
        check(falseIndex >= 0) { "Enable Pro: Pro state initialiser not found" }

        val register = init.getInstruction<OneRegisterInstruction>(falseIndex).registerA
        init.replaceInstruction(
            falseIndex,
            BuilderInstruction21c(
                Opcode.SGET_OBJECT,
                register,
                ImmutableFieldReference("Ljava/lang/Boolean;", "TRUE", "Ljava/lang/Boolean;"),
            ),
        )

        billingErrorFingerprint.method.returnEarly()

        isProSubscriberFingerprint.method.returnEarly(true)

        val updateFlow = updateFlowFingerprint.method
        check(updateFlow.implementation != null) { "Enable Pro: update handler has no body" }
        updateFlow.returnEarly()

        listOf(installStateFingerprint, updateFailureFingerprint).forEach { fingerprint ->
            runCatching { fingerprint.method.returnEarly() }
        }
    }
}
