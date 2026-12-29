package app.sjshb57.patches.tieba.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val VERSION_DATA = "Lcom/baidu/tbadk/coreExtra/data/VersionData;"

@Suppress("unused")
val hideUpdateDialogsPatch = patch(
    name = "Hide Update Dialogs",
    description = "Skips automatic update prompts while keeping manual checks and required updates.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Misc")

    execute {
        mutableClassDefBy("Lcom/baidu/tbadk/core/util/UpgradePopWindowHelper;").methods.single {
            it.name == "isDue" && it.returnType == "Z" && it.hasString("sp_upgrade_pop_window_show_date")
        }.returnEarly(false)

        classDefByStrings("updateDialog").flatMap { it.methods }.single {
            it.parameterTypes == listOf("Ljava/util/Map;") && it.calls(VERSION_DATA)
        }.getMutableMethod().skipAutomaticUpdate()

        val client = classDefByStrings("lcUpdateDialog").single { candidate ->
            candidate.methods.any { it.hasString("is_force_update") }
        }
        val methods = mutableClassDefBy(client).methods
        methods.single {
            it.returnType == "V" && it.parameterTypes.size == 1 && it.calls(VERSION_DATA)
        }.skipAutomaticUpdate()
        methods.single {
            it.returnType == "V" && it.parameterTypes == listOf(
                VERSION_DATA, "Lcom/baidu/clientupdate/appinfo/ClientUpdateInfo;", "Ljava/lang/String;", "Z"
            )
        }.skipAutomaticUpdate(hasManualFlag = true)
    }
}

private fun MutableMethod.skipAutomaticUpdate(hasManualFlag: Boolean = false) {
    val body = checkNotNull(implementation)
    val call = referenceIndex(Opcode.INVOKE_VIRTUAL, "$VERSION_DATA->getStrategy()I")
    val result = body.instructions[call + 1] as OneRegisterInstruction
    val guard = body.instructions[call + 2] as BuilderInstruction21t
    check(result.opcode == Opcode.MOVE_RESULT && guard.opcode == Opcode.IF_NEZ && result.registerA == guard.registerA)
    if (hasManualFlag) {
        addInstruction(call + 2, BuilderInstruction21t(Opcode.IF_EQZ, body.registerCount - 1, guard.target))
    } else {
        replaceInstruction(call + 2, BuilderInstruction20t(Opcode.GOTO_16, guard.target))
    }
}
