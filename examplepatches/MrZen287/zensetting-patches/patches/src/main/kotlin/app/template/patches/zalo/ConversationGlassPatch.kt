package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ConversationPopup : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "W6",
    returnType = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;",
    parameters = listOf("Lpup;"),
)

@Suppress("unused")
val conversationGlassPatch = bytecodePatch(
    name = "Menu hội thoại kính lỏng",
    description = "Làm mờ nền menu khi nhấn giữ một hội thoại. Dùng cùng công tắc Kính lỏng trong Zen Setting.",
    default = true,
) {
    compatibleWith(Compatibility(name = "Zalo", packageName = "com.zing.zalo",
        targets = listOf(AppTarget(version = "26.11.01"))))
    dependsOn(liquidGlassNavigationBarPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val menuClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
        val layout = mutableClassDefBy(menuClass).methods.single {
            it.name == "d7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val layoutBody = checkNotNull(layout.implementation).instructions
        val previewPosition = layoutBody.indices.single {
            (layoutBody[it] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference.toString() == "${menuClass}->O6(${menuClass}Z)V"
        }
        layout.addInstructions(previewPosition,
            "invoke-static {v0}, Lapp/template/extension/zalo/navigation/ConversationGlass;->fitFoldPreview(Ljava/lang/Object;)V")

        val method = ConversationPopup.matchAll(1..1).single().method
        val code = checkNotNull(method.implementation).instructions.toList()
        val index = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
        val popup = (code[index] as OneRegisterInstruction).registerA
        method.replaceInstruction(index,
            "invoke-static/range {v$popup .. v$popup}, Lapp/template/extension/zalo/navigation/ConversationGlass;->attach(Landroid/view/View;)V")
        method.addInstructions(index + 1, "return-object v$popup")
    }
}
