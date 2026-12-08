package app.lostprc.patches.qq.english

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val titles = mapOf(
    "空间动态" to "Qzone Updates",
    "脑洞秀" to "Imagination Show",
    "游戏中心" to "Game Center",
    "小游戏" to "Mini Games",
    "QQ经典农场" to "QQ Classic Farm",
    "漫剧" to "Comic Dramas",
    "小说与动漫" to "Novels & Anime",
    "意见反馈" to "Feedback",
)

internal val feedsTitlesPatch = bytecodePatch {
    execute {
        val binder = mutableClassDefBy("Lcom/tencent/mobileqq/leba/utils/f;").methods.single {
            it.name == "e" && it.returnType == "V" && it.parameterTypes.joinToString("") ==
                "Landroid/widget/ImageView;Landroid/widget/TextView;Landroid/view/View;Lcom/tencent/mobileqq/leba/entity/m;ZF"
        }
        val impl = binder.implementation!!
        val code = impl.instructions
        fun ref(i: Int) = (code[i] as? ReferenceInstruction)?.reference?.toString()
        val sink = code.indices.single { i -> i >= 2 &&
            ref(i - 2) == "Lcom/tencent/mobileqq/leba/entity/LebaPluginInfo;->getPluginName(Z)Ljava/lang/String;" &&
            ref(i) == "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
        }
        // QQ 9.3.95, classes8.dex: v6 is unassigned here, v11 is the resolved name.
        val setter = code[sink] as FiveRegisterInstruction
        check(impl.registerCount == 13 && code[sink - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            (code[sink - 1] as OneRegisterInstruction).registerA == 11 && code[sink].opcode == Opcode.INVOKE_VIRTUAL &&
            setter.registerCount == 2 && setter.registerC == 8 && setter.registerD == 11) { "Unexpected Leba title binding" }

        // Exact, null-safe comparisons on the display argument only. No extension DEX to merge.
        binder.addInstructionsWithLabels(sink, buildString {
            titles.entries.forEachIndexed { index, (source, english) ->
                appendLine(":title$index")
                appendLine("const-string/jumbo v6, \"$source\"")
                appendLine("invoke-virtual {v6, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
                appendLine("move-result v6")
                val next = if (index == titles.size - 1) "display" else "title${index + 1}"
                appendLine("if-eqz v6, :$next")
                appendLine("const-string/jumbo v11, \"$english\"")
                appendLine("goto :display")
            }
        }, ExternalLabel("display", code[sink]))
    }
}
