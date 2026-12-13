package app.sjshb57.patches.baidumap.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideVersionUpdateDialogPatch = patch(
    name = "Hide Version Update Dialog",
    description = "Hides the optional application update dialog without changing the update-check flow.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Misc")

    execute {
        val owner = "Lcom/baidu/baidumaps/common/upgrade/VersionUpdateController;"
        val showDialog = "Lcom/baidu/mapframework/widget/BMAlertDialog;->show()V"
        val homeDialog = "Lcom/baidu/baidumaps/aihome/common/HomeDialogManager;->a()V"
        val redirect = "Lcom/baidu/baidumaps/duhelper/commute/DuMainCardOpenApiRedirectHelper;->d()V"
        val popupDate = "Lcom/baidu/mapframework/common/customize/util/CstmUtility;->recordLastPopupDate()V"
        val utility = "Lcom/baidu/mapframework/common/customize/util/CstmUtility;"

        fun reference(instruction: Instruction?) = instruction?.getReference<MethodReference>()?.toString()

        val method = mutableClassDefBy(owner).methods.single { candidate ->
            val instructions = (candidate as Method).instructionsOrNull ?: return@single false
            candidate.returnType == "V" && candidate.parameterTypes.isEmpty() &&
                instructions.any { reference(it) == showDialog } &&
                instructions.any { reference(it) == homeDialog } &&
                instructions.any { reference(it) == redirect } &&
                instructions.any { reference(it) == popupDate }
        }
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            val call = instructions[i].getReference<MethodReference>()
            instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                call != null && call.definingClass == owner && call.parameterTypes.isEmpty() &&
                call.returnType == "Landroid/view/View;" &&
                instructions.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                instructions.getOrNull(i + 2)?.opcode == Opcode.IF_NEZ &&
                instructions.getOrNull(i + 3)?.opcode == Opcode.RETURN_VOID
        }

        check(!instructions.hasBranchTargetIn(index..index)) { "Unexpected branch into update dialog creation" }

        method.addInstructions(index, """
            invoke-static {}, $utility->getInstance()$utility
            move-result-object t0
            invoke-virtual {t0}, $utility->recordLastPopupDate()V
            return-void
        """.trimIndent())
    }
}
