package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOAST = "Landroid/widget/Toast;"

private fun makesToast(instruction: Instruction): Boolean {
    val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return method.definingClass == TOAST && method.name == "makeText"
}

@Suppress("unused")
val popupsPatch = patch(
    name = "Material You messages",
    description = "Shows short pop-up messages in your Material You colors, without the Firefox icon.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    extendWith("extensions/extension.mpe")

    execute {
        val users = mutableListOf<String>()
        classDefForEach { classDef ->
            // Not the replacement itself, or it would call itself forever.
            if (!classDef.type.startsWith("Lapp/template/extension/") &&
                classDef.methods.any { it.instructionsOrNull?.any(::makesToast) == true }
            ) {
                users.add(classDef.type)
            }
        }
        if (users.isEmpty()) throw PatchException("No messages found.")

        users.forEach { type ->
            mutableClassDefBy(type).methods.forEach methods@{ method ->
                val code = method.instructionsOrNull?.toList() ?: return@methods
                code.forEachIndexed { index, instruction ->
                    if (!makesToast(instruction)) return@forEachIndexed
                    val call = (instruction as ReferenceInstruction).reference as MethodReference
                    val text = call.parameterTypes[1].toString()
                    val target = "Lapp/template/extension/Popups;->makeText(" +
                        "Landroid/content/Context;${text}I)$TOAST"
                    val smali = when (instruction) {
                        is Instruction35c -> "invoke-static { v${instruction.registerC}, " +
                            "v${instruction.registerD}, v${instruction.registerE} }, $target"
                        is Instruction3rc -> "invoke-static/range { v${instruction.startRegister} .. " +
                            "v${instruction.startRegister + 2} }, $target"
                        else -> throw PatchException("Unknown call in $type")
                    }
                    method.replaceInstruction(index, smali)
                }
            }
        }
    }
}
