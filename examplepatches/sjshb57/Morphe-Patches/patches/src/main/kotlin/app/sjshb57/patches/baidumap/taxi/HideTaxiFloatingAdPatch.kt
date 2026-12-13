package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiFloatingAdPatch = patch(
    name = "Hide Taxi Floating Ad",
    description = "Hides the floating promotion on the phone taxi map page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val component = "Lmap/android/baidu/rentcaraar/newhome/mid/MidMapUICoponent;"
        val presenter = "Lmap/android/baidu/rentcaraar/newhome/mid/MidMapPresenter;"
        val info = "Lmap/android/baidu/rentcaraar/detail/model/OperationDraggingInfo;"
        val view = "Lmap/android/baidu/rentcaraar/common/view/widget/OperationDraggingView;"
        val controller = classDefBy(component).fields.single { it.name == "dragViewController" }.type
        val methods = classDefBy(controller).methods

        fun Instruction.methodReference() = getReference<MethodReference>()?.toString()
        fun Instruction.fieldReference() = getReference<FieldReference>()?.toString()
        fun Instruction.referencesFieldType(type: String) =
            getReference<FieldReference>()?.type == type
        fun Instruction.isControllerBooleanField() =
            getReference<FieldReference>()?.let { it.definingClass == controller && it.type == "Z" } == true
        fun Instruction.isControllerNoArgVoidCall() =
            getReference<MethodReference>()?.let {
                it.definingClass == controller && it.parameterTypes.isEmpty() && it.returnType == "V"
            } == true
        fun Method.signature() =
            "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

        val display = methods.single { method ->
            val instructions = method.instructionsOrNull ?: return@single false
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                instructions.any { it.referencesFieldType(info) } &&
                instructions.any { it.referencesFieldType(view) } &&
                instructions.any { it.opcode == Opcode.IGET_BOOLEAN && it.isControllerBooleanField() }
        }
        val displayInstructions = checkNotNull(display.instructionsOrNull)
        val enabledField = displayInstructions.single {
            it.opcode == Opcode.IGET_BOOLEAN && it.isControllerBooleanField()
        }.fieldReference()!!
        val hide = displayInstructions.single {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.isControllerNoArgVoidCall()
        }.methodReference()!!

        val disable = methods.single { method ->
            val instructions = method.instructionsOrNull ?: return@single false
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                instructions.any {
                    it.opcode == Opcode.IPUT_BOOLEAN && it.fieldReference() == enabledField
                } &&
                instructions.count {
                    it.opcode == Opcode.INVOKE_VIRTUAL && it.methodReference() == hide
                } == 1
        }

        val displayReference = display.signature()
        val disableReference = disable.signature()
        val target = classDefBy(presenter).methods.single { method ->
            val instructions = method.instructionsOrNull ?: return@single false
            method.name == "onEvent" && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                instructions.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL && it.methodReference() == displayReference
                } &&
                instructions.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL && it.methodReference() == hide
                } &&
                instructions.any { it.referencesFieldType(info) }
        }.getMutableMethod()

        val instructions = checkNotNull((target as Method).instructionsOrNull)
        val hideMatch = instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference() == hide
        }
        val displayMatch = instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference() == displayReference
        }
        val hideIndex = hideMatch.index
        val displayIndex = displayMatch.index
        check(hideIndex < displayIndex) { "Unexpected taxi floating promotion event flow" }

        val hideRegister = hideMatch.value.registersUsed.single()
        val displayRegister = displayMatch.value.registersUsed.single()
        check(hideRegister == displayRegister) { "Controller receiver mismatch" }

        target.replaceInstruction(
            displayIndex,
            "invoke-virtual { v$displayRegister }, $disableReference"
        )

        val updatedInstructions = checkNotNull((target as Method).instructionsOrNull)
        check(
            updatedInstructions.none { it.methodReference() == displayReference } &&
                updatedInstructions.any { it.methodReference() == disableReference }
        )
    }
}
