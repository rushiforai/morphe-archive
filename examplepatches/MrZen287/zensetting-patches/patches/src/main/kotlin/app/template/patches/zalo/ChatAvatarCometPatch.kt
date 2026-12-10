package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val chatAvatarCometPatch = bytecodePatch(
    name = "Viền sao băng cho avatar",
    description = "Thêm viền ánh sáng chuyển động và tùy chọn màu.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))
    extendWith("extensions/extension.mpe")
    execute { installChatAvatarComet() }
}

context(context: BytecodePatchContext)
internal fun installChatAvatarComet() {
    val avatar = context.mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRow;")
    val draw = avatar.methods.single {
        it.name == "onDraw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;")
    }
    val hook = "Lapp/template/extension/zalo/ui/ChatAvatarComet;->drawRowAvatarAndRestore(Landroid/view/View;Landroid/graphics/Canvas;)V"
    val references = draw.implementation!!.instructions.map {
        (it as? ReferenceInstruction)?.reference?.toString()
    }
    if (hook !in references) {
        val restore = references.indices.single { references[it] == "Landroid/graphics/Canvas;->restore()V" }
        val original = draw.implementation!!.instructions.elementAt(restore) as FiveRegisterInstruction
        check(original.registerCount == 1 && original.registerC == 2)
        draw.replaceInstruction(restore, "invoke-static {v1, v2}, $hook")
    }
    val normalRow = context.mutableClassDefBy("Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;")
    val create = normalRow.methods.single { it.name == "V" && it.returnType == "Lt3h;" }
    val marker = "Lapp/template/extension/zalo/ui/ChatAvatarComet;->markListAvatar(Landroid/view/View;Ljava/lang/Object;)V"
    val createCode = create.implementation!!.instructions.toList()
    if (createCode.none { (it as? ReferenceInstruction)?.reference?.toString() == marker }) {
        val setAvatar = createCode.indices.single {
            (createCode[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;->setMAvatar(Lhx0;)V"
        }
        val call = createCode[setAvatar] as FiveRegisterInstruction
        check(call.registerCount == 2)
        create.addInstructions(setAvatar + 1, "invoke-static {v${call.registerC}, v${call.registerD}}, $marker")
    }

    val module = context.mutableClassDefBy("Lhx0;")
    val drawAvatar = module.methods.single { it.name == "t" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") }
    val drawList = "Lapp/template/extension/zalo/ui/ChatAvatarComet;->drawListAvatar(Ljava/lang/Object;Landroid/graphics/Canvas;II)V"
    val drawCode = drawAvatar.implementation!!.instructions.toList()
    if (drawCode.none { (it as? ReferenceInstruction)?.reference?.toString() == drawList }) {
        val drawChildren = drawCode.indices.single {
            drawCode[it].opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER &&
                (drawCode[it] as? ReferenceInstruction)?.reference?.toString()?.endsWith("->t(Landroid/graphics/Canvas;)V") == true
        }
        check(drawAvatar.implementation!!.registerCount == 9)
        drawAvatar.addInstructions(drawChildren + 1, """
            iget v0, p0, Lt3h;->l:I
            iget v1, p0, Lt3h;->m:I
            invoke-static {p0, p1, v0, v1}, $drawList
        """.trimIndent())
    }
    attachZenSettings("attachAvatarComet")
}
