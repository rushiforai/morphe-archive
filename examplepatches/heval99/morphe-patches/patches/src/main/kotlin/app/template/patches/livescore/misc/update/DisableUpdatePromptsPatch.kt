package app.template.patches.livescore.misc.update

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CONFIG_SESSION = "Lcom/livescore/architecture/session/ConfigSessionUseCase;"
internal const val APP_UPDATE_SETTINGS = "Lcom/livescore/architecture/config/entities/AppUpdateSettings;"
internal const val UPDATE_DUE = "Lcom/livescore/architecture/utils/PreferencesHelper;->isTimeToShowUpdateDialog(J)Z"

private val MethodReference.smali get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

// ConfigSessionUseCase.isAppUpdateRequired(settings) (kept names) answers
// isForceUpdate(settings) || isTimeToShowUpdateDialog(interval); true moves the session into the
// AppUpdate state, which shows the update screen. The optional half is forced false right after it is
// read, so only a forced update (the server's minimum version) still shows the screen.
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Disables the optional update prompts.",
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)

    execute {
        val method = mutableClassDefBy(CONFIG_SESSION).methods.singleOrNull {
            it.name == "isAppUpdateRequired" && it.returnType == "Z" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf(APP_UPDATE_SETTINGS)
        } ?: throw PatchException("$CONFIG_SESSION has no single isAppUpdateRequired($APP_UPDATE_SETTINGS)Z")
        val insns = method.instructions.toList()
        fun callsAt(signature: String) = insns.withIndex().filter { (_, insn) ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.smali == signature
        }.map { it.index }

        // The force check stays: make sure it is still there, so a refactor that folds both halves
        // into one call fails here instead of losing forced updates.
        val force = insns.count { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == APP_UPDATE_SETTINGS && ref.name.startsWith("isForceUpdate") && ref.returnType == "Z"
        }
        if (force != 1) throw PatchException("isAppUpdateRequired: $force isForceUpdate calls, expected 1")

        val dueAt = callsAt(UPDATE_DUE).singleOrNull()
            ?: throw PatchException("isAppUpdateRequired: no single $UPDATE_DUE call")
        val result = insns.getOrNull(dueAt + 1)
        if (result?.opcode != Opcode.MOVE_RESULT) throw PatchException("isAppUpdateRequired: the update-due result is not moved")
        val register = (result as OneRegisterInstruction).registerA
        if (register >= 16) throw PatchException("isAppUpdateRequired: update-due result in v$register, out of 4-bit range")
        method.requireNoBranchTargetAt(dueAt + 2, "optional update")

        method.addInstructionsChecked(dueAt + 2, "const/4 v$register, 0x0")
    }
}
