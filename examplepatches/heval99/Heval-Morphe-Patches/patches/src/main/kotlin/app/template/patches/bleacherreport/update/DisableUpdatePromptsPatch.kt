package app.template.patches.bleacherreport.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BLEACHER_REPORT
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Disable update prompts"

// The launch task that compares the app version with the remote minimum and latest versions.
internal object AppUpdateTaskFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("br-force-upgrade", "Error parsing version information"),
)

// The task's "an optional update is available" result.
internal object OptionalUpdateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("OptionalAppUpdate(playStoreUrl="),
)

// 2026-12-23, 11.16.0.40: `if (version.compareTo(latest) < 0) return optional update; else return up to
// date`. The comparison's result is set to 0 in front of its test, so the task ends as up to date. The
// comparison with the minimum version before it, which leads to the blocking screen, is unchanged.
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_BLEACHER_REPORT)

    execute {
        val optional = OptionalUpdateFingerprint.classDef.type
        val task = AppUpdateTaskFingerprint.method
        val insns = task.implementation!!.instructions.toList()
        val create = insns.indices.filter {
            insns[it].opcode == Opcode.NEW_INSTANCE && ((insns[it] as ReferenceInstruction).reference as TypeReference).type == optional
        }.singleOrNull() ?: throw PatchException("$PATCH: the optional update is not created once")
        val test = (create - 1 downTo maxOf(1, create - 5)).firstOrNull { insns[it].opcode == Opcode.IF_GEZ }
            ?: throw PatchException("$PATCH: no version test right before the optional update")
        val register = (insns[test] as OneRegisterInstruction).registerA
        val compared = insns[test - 1]
        if (register > 15 || compared.opcode != Opcode.MOVE_RESULT || (compared as OneRegisterInstruction).registerA != register) {
            throw PatchException("$PATCH: the version test does not read a comparison result")
        }
        task.addInstructionsAtControlFlowLabelChecked(test, "const/4 v$register, 0x0")
    }
}
