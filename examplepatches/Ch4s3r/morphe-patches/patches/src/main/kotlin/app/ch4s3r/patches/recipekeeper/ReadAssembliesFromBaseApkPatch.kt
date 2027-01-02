package app.ch4s3r.patches.recipekeeper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SPLIT_APK_PATHS_FIELD = "splitSourceDirs"

private val loadApplicationFingerprint = Fingerprint(
    definingClass = "Lmono/MonoPackageManager;",
    name = "LoadApplication",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private fun readsSplitApkPaths(instruction: Instruction) =
    instruction.opcode == Opcode.IGET_OBJECT &&
        ((instruction as ReferenceInstruction).reference as FieldReference).name == SPLIT_APK_PATHS_FIELD

internal val readAssembliesFromBaseApkPatch = bytecodePatch {
    execute {
        loadApplicationFingerprint.method.apply {
            val splitApkPathReads = instructions.withIndex().filter { readsSplitApkPaths(it.value) }
            if (splitApkPathReads.isEmpty()) {
                throw PatchException("MonoPackageManager.LoadApplication no longer reads $SPLIT_APK_PATHS_FIELD")
            }
            splitApkPathReads.forEach { (index, instruction) ->
                val targetRegister = (instruction as TwoRegisterInstruction).registerA
                replaceInstruction(index, "const/16 v$targetRegister, 0x0")
            }
        }
    }
}
