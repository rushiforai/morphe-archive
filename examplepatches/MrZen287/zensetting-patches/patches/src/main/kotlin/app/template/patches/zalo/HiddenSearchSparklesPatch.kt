package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SPARKLES = "Lapp/template/extension/zalo/ui/HiddenSearchSparkles;"
private const val SET_COLOR = "Landroid/widget/ImageView;->setColorFilter(I)V"
private const val CLEAR_COLOR = "Landroid/widget/ImageView;->clearColorFilter()V"

@Suppress("unused")
val hiddenSearchSparklesPatch = bytecodePatch(
    name = "Sparkling hidden-message search icon",
    description = "Shows a bold white search icon with three white sparkles on the native hidden-message alert.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))
    extendWith("extensions/extension.mpe")
    execute {
        for ((type, update) in listOf(
            "Lcom/zing/zalo/ui/maintab/MainTabView;" to "u6",
            "Lcom/zing/zalo/ui/maintab/msg/MessagesView;" to "f7",
        )) {
            val host = mutableClassDefBy(type)
            val signal = host.methods.single { it.name == update && it.parameterTypes == listOf("Z") }
            val instructions = signal.implementation!!.instructions.toList()
            val on = instructions.indices.single {
                (instructions[it] as? ReferenceInstruction)?.reference?.toString() == SET_COLOR
            }
            val off = instructions.indices.single {
                (instructions[it] as? ReferenceInstruction)?.reference?.toString() == CLEAR_COLOR
            }
            val set = instructions[on] as FiveRegisterInstruction
            val clear = instructions[off] as FiveRegisterInstruction
            check(set.registerCount == 2 && clear.registerCount == 1)
            signal.replaceInstruction(on, "invoke-static {v${set.registerC}, v${set.registerD}}, $SPARKLES->show(Landroid/widget/ImageView;I)V")
            signal.replaceInstruction(off, "invoke-static {v${clear.registerC}}, $SPARKLES->clear(Landroid/widget/ImageView;)V")

            val click = host.methods.single { it.name == "onClick" && it.parameterTypes == listOf("Landroid/view/View;") }
            val clickCode = click.implementation!!.instructions.toList()
            val reset = clickCode.indices.single {
                ((clickCode[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "HAS_MSG_HIDDEN_CHAT_NEW"
            }
            val clearIndex = (maxOf(0, reset - 10) until reset).single {
                (clickCode[it] as? ReferenceInstruction)?.reference?.toString() == CLEAR_COLOR
            }
            val reg = (clickCode[clearIndex] as FiveRegisterInstruction).registerC
            click.replaceInstruction(clearIndex, "invoke-static {v$reg}, $SPARKLES->clear(Landroid/widget/ImageView;)V")
        }
    }
}
