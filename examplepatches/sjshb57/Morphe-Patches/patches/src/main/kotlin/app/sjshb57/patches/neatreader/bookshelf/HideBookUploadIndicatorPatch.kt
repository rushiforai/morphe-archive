package app.sjshb57.patches.neatreader.bookshelf

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UPLOAD = "Lcom/gzhi/neatreader/r2/main/R${'$'}drawable;->shape_bg_upload:I"
private const val DOWNLOAD = "Lcom/gzhi/neatreader/r2/main/R${'$'}drawable;->shape_bg_download:I"
private const val SET_STATUS = "Lcom/gzhi/neatreader/r2/view/CircleProgressBar;->setStatus(I)V"

private val displayFingerprint = Fingerprint(
    returnType = "V",
    isStatic = true,
    custom = { method, owner ->
        val parameters = method.parameterTypes.map { it.toString() }
        val instructions = method.instructionsOrNull ?: emptyList()
        parameters == listOf(owner.type, "Z", "Ljava/lang/Integer;", "Ljava/lang/Integer;", "Ljava/lang/Integer;", "I") &&
            instructions.any { it.getReference<FieldReference>()?.toString() == DOWNLOAD } &&
            instructions.any { it.getReference<MethodReference>()?.toString() == SET_STATUS }
    },
)

@Suppress("unused")
val hideBookUploadIndicatorPatch = patch(
    name = "Hide Book Upload Indicator",
    description = "Hides upload indicators without disabling uploads or download indicators.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Bookshelf")

    execute {
        val display = displayFingerprint.matchAll().single().method
        fun MethodReference.isDisplay() = definingClass == display.definingClass && name == display.name &&
            returnType == display.returnType && parameterTypes.map { it.toString() } == display.parameterTypes.map { it.toString() }

        val uploadSites = Fingerprint(
            returnType = "V",
            custom = { method, _ ->
                val instructions = method.instructionsOrNull ?: emptyList()
                instructions.any { it.getReference<FieldReference>()?.toString() == UPLOAD } &&
                    instructions.any { it.getReference<MethodReference>()?.isDisplay() == true }
            },
        ).matchAll()

        uploadSites.forEach { match ->
            val method = match.method
            val code = method.implementation!!.instructions
            val fields = code.indices.filter { index ->
                code[index].getReference<FieldReference>()?.toString() == UPLOAD
            }
            val visibilityConstants = fields.map { field ->
                val callIndex = ((field + 1)..minOf(field + 16, code.lastIndex)).firstOrNull { index ->
                    code[index].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                        code[index].getReference<MethodReference>()?.isDisplay() == true
                } ?: error("Upload display call not found")
                val registers = code[callIndex].registersUsed
                check(registers.size == 6)
                val visibilityRegister = registers[1]
                (field + 1 until callIndex).lastOrNull { index ->
                    val instruction = code[index]
                    instruction.opcode == Opcode.CONST_4 &&
                        instruction.registersUsed.singleOrNull() == visibilityRegister &&
                        (instruction as NarrowLiteralInstruction).narrowLiteral == 1
                } ?: error("Upload visibility flag not found")
            }
            check(visibilityConstants.distinct().size == fields.size)
            visibilityConstants.asReversed().forEach { index ->
                val register = code[index].registersUsed.single()
                method.replaceInstruction(index, "const/4 v$register, 0x0")
            }
        }
    }
}
