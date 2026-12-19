package me.toidicakhia.patches.universalcopy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_APKM_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_COMPATIBILITY

@Suppress("unused")
val unlockPlusPatch = bytecodePatch(
    name = "Unlock Plus",
    description = "Unlocks Plus.",
    default = true
) {
    compatibleWith(UNIVERSAL_COPY_COMPATIBILITY, UNIVERSAL_COPY_APKM_COMPATIBILITY)
    // The repacked app only starts with the PairIP license check bypassed,
    // so Unlock Plus always pulls it in.
    dependsOn(bypassPairIpPatch)

    execute {
        // ── Unlock Plus ───────────────────────────────────────────────────────
        // The entitlement check lives in the shared activity. It scans the Play
        // Billing purchases and updates the premium flag.
        val purchaseCheck = PlusStatusCheckFingerprint.matchSingle()
        val baseActivity = purchaseCheck.classDef

        // Find the premium flag updated at the end of the entitlement check.
        val statusIndex = purchaseCheck.method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_BOOLEAN && getReference<FieldReference>()?.type == "Z"
        }
        val premiumField = purchaseCheck.method.getInstruction(statusIndex)
            .getReference<FieldReference>()
            ?: throw PatchException("Premium status field not found")

        // The UI callback is an obfuscated void method that takes the new
        // premium state as its only argument. Its name changes between builds,
        // so match the signature instead.
        // Force the flag to true right before the call, covering both fresh
        // purchases and the cached premium path.
        val updateIndex = purchaseCheck.method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.let {
                        it.returnType == "V" &&
                                it.parameterTypes.singleOrNull()?.toString() == "Z"
                    } == true
        }
        val update = purchaseCheck.method.getInstruction<FiveRegisterInstruction>(updateIndex)
        purchaseCheck.method.addInstructions(
            updateIndex,
            """
                const/4 v${update.registerD}, 0x1
                iput-boolean v${update.registerD}, v${update.registerC}, ${baseActivity.type}->${premiumField.name}:Z
            """
        )

        // onCreate restores the cached status before the billing response
        // arrives, so set the flag there as well to unlock the UI early.
        val onCreate = baseActivity.methods.single {
            it.name == "onCreate" &&
                    it.parameterTypes.singleOrNull()?.toString() == "Landroid/os/Bundle;"
        }
        val onCreateIndex = onCreate.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_BOOLEAN && getReference<FieldReference>()?.name == premiumField.name
        }
        val onCreateRegister = onCreate.getInstruction<OneRegisterInstruction>(onCreateIndex).registerA
        onCreate.addInstruction(onCreateIndex, "const/4 v$onCreateRegister, 0x1")
    }
}
