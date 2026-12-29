package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.tiebaMethod
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableUsageStatisticsPatch = patch(
    name = "Disable Usage Statistics",
    description = "Disables usage events, UBC telemetry and extra home feed logs.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        val stats = "Lcom/baidu/adp/lib/stats/BdStatisticsManager;"
        val event = mutableClassDefBy(stats).methods.single {
            it.name == "eventStatLogTime" && it.returnType == "J" && it.hasString("stat")
        }
        val instructions = checkNotNull(event.implementation).instructions
        event.removeInstruction(instructions.indices.single {
            val call = instructions[it].getReference<MethodReference>()
            call?.definingClass == stats && call.name == "addLog" && call.returnType == "V"
        })

        tiebaMethod("ubc/RDUseUbcLogKt", "uploadUbcLog(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V")
            .returnEarly()
        mutableClassDefBy("Lcom/baidu/tbadk/TbSingleton;").methods.single {
            it.name == "needUploadMoreLog" && it.returnType == "Z" && it.hasString("need_more_logs")
        }.returnEarly(false)
    }
}
