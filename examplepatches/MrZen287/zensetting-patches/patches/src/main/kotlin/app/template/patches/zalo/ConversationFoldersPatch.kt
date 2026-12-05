package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FOLDERS = "Lapp/template/extension/zalo/navigation/ConversationFolders;"

private object FoldersTabSetup : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;",
    name = "v7",
    parameters = emptyList(),
    returnType = "V",
)

private object FoldersMenuSetup : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "W6",
    parameters = listOf("Lpup;"),
    returnType = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;",
)

private object FoldersMenuClick : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "X6",
    parameters = emptyList(),
    returnType = "V",
)

private object FoldersAdapterUpdate : Fingerprint(
    definingClass = "Lgug;", name = "W", parameters = listOf("Ljava/util/List;"), returnType = "V",
)

@Suppress("unused")
val conversationFoldersPatch = bytecodePatch(
    name = "Tab hội thoại tùy chọn",
    description = "Tạo tối đa 8 tab hội thoại tùy chỉnh, có nhãn màu và số tin chưa đọc. Nhấn giữ để đổi tên, sắp xếp hoặc xóa tab. Chạm lại tab đang chọn để đổi màu. Phễu lọc ở cạnh Tất cả trên Blur nhẹ và Liquid Glass. Vuốt vùng tin nhắn để chuyển tab. Bật trong Zen Setting → Hội thoại.",
    default = true,
) {
    compatibleWith(Compatibility(name = "Zalo", packageName = "com.zing.zalo",
        targets = listOf(AppTarget(version = "26.11.01"))))
    extendWith("extensions/extension.mpe")

    execute {
        val pager = mutableClassDefBy("Lcom/zing/zalo/uicontrol/ViewPagerCustomSwipeable;")
        for (name in listOf("onInterceptTouchEvent", "onTouchEvent")) {
            val touch = pager.methods.single {
                it.name == name && it.parameterTypes == listOf("Landroid/view/MotionEvent;") && it.returnType == "Z"
            }
            val flag = if (name == "onTouchEvent") 1 else 0
            check(touch.implementation!!.registerCount == 4)
            touch.addInstructionsWithLabels(0, """
                const/4 v0, $flag
                invoke-static {p0, p1, v0}, $FOLDERS->folderSwipe(Landroid/view/View;Landroid/view/MotionEvent;Z)I
                move-result v0
                if-ltz v0, :stock_touch
                return v0
                :stock_touch
                nop
            """.trimIndent())
        }
        attachZenSettings("attachConversationFolders")
        FoldersAdapterUpdate.matchAll(1..1).single().method.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $FOLDERS->filterRows(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """.trimIndent())
        val row = mutableClassDefBy("Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;")
            .methods.single { it.name == "R" && it.parameterTypes == listOf("Lpup;", "Z") }
        val previewSetter = mutableClassDefBy("Lv1q;").methods.single {
            it.name == "G0" && it.parameterTypes == listOf("Ljava/lang/CharSequence;") && it.returnType == "V"
        }
        val previewWrite = previewSetter.implementation!!.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.IPUT_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference.toString() == "Lp1q;->d:Ljava/lang/CharSequence;"
        }
        val preview = (previewWrite.value as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
        previewSetter.addInstructions(previewWrite.index, """
            invoke-static {p0, v$preview}, $FOLDERS->withFolderLabel(Ljava/lang/Object;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v$preview
        """.trimIndent())
        val equality = previewSetter.implementation!!.instructions.withIndex().single { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.toString() == "Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z"
        }
        val same = previewSetter.implementation!!.instructions[equality.index + 1]
        check(same.opcode == Opcode.MOVE_RESULT)
        val sameRegister = (same as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        previewSetter.addInstructions(equality.index + 2, """
            invoke-static {p0, v$sameRegister}, $FOLDERS->previewUnchanged(Ljava/lang/Object;Z)Z
            move-result v$sameRegister
        """.trimIndent())
        val moduleMeasure = mutableClassDefBy("Lcom/zing/zalo/uidrawing/ModulesView;").methods.single {
            it.name == "onMeasure" && it.parameterTypes == listOf("I", "I")
        }
        moduleMeasure.addInstruction(0,
            "invoke-static/range {p0 .. p0}, Lapp/template/extension/zalo/messages/FoldMessages;->beforeConversationRowMeasure(Landroid/view/View;)V")
        row.addInstruction(0, "invoke-static/range {p0 .. p1}, $FOLDERS->bindFolderColor(Landroid/view/View;Ljava/lang/Object;)V")
        val unread = mutableClassDefBy("La71;").methods.single {
            it.name == "y0" && it.parameterTypes.isEmpty()
        }
        val unreadCode = unread.implementation!!.instructions
        val shape = unreadCode.withIndex().single { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.toString() ==
                "Lfog;->X(Landroid/graphics/drawable/Drawable;)V"
        }
        val state = unreadCode.single {
            (it as? ReferenceInstruction)?.reference.toString() == "La71;->I1:Lv61;"
        } as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        val drawable = (shape.value as FiveRegisterInstruction).registerD
        unread.addInstructions(shape.index, """
            invoke-static {v${state.registerA}, v$drawable}, $FOLDERS->styleUnreadBadge(Ljava/lang/Object;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
            move-result-object v$drawable
        """.trimIndent())
        val unreadBind = mutableClassDefBy("La71;").methods.single {
            it.name == "z0" && it.parameterTypes == listOf("Lr61;")
        }
        val unreadReturn = unreadBind.implementation!!.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.RETURN_VOID
        }
        unreadBind.addInstruction(unreadReturn.index,
            "invoke-static/range {p0 .. p0}, $FOLDERS->styleUnreadBadgeText(Ljava/lang/Object;)V")
        val tabs = FoldersTabSetup.matchAll(1..1).single().method
        val setup = checkNotNull(tabs.implementation).instructions.toList()
        val listener = setup.indices.single {
            (setup[it] as? ReferenceInstruction)?.reference?.toString()?.contains(
                "Lcom/zing/zalo/zdesign/component/tab/ZdsTabBar;->setOnItemLongClickListener(") == true
        }
        tabs.addInstruction(listener + 1, "invoke-static/range {p0 .. p0}, $FOLDERS->attachTabs(Ljava/lang/Object;)V")

        val nativeMove = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/msg/TabMsgContextMenuView;")
            .methods.single { it.name == "e7" && it.parameterTypes == listOf("Ljava/util/ArrayList;") }
        nativeMove.addInstructionsWithLabels(0, """
            invoke-static {}, $FOLDERS->hideNativeMoveAction()Z
            move-result v0
            if-eqz v0, :native_move
            return-void
            :native_move
            nop
        """.trimIndent())
        val menu = FoldersMenuSetup.matchAll(1..1).single().method
        val instructions = checkNotNull(menu.implementation).instructions.toList()
        val listResult = instructions.indices.single {
            (instructions[it] as? ReferenceInstruction)?.reference?.toString()?.endsWith(
                "->Y6(Lpup;)Ljava/util/List;") == true
        } + 1
        val items = (instructions[listResult] as OneRegisterInstruction).registerA
        menu.addInstructionsWithLabels(listResult + 1, """
            invoke-static {v$items, p0, p1}, $FOLDERS->addMenuAction(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;
            move-result-object v$items
        """.trimIndent())
        val click = FoldersMenuClick.matchAll(1..1).single().method
        click.addInstructionsWithLabels(0, """
            invoke-static {p0}, $FOLDERS->handleMenuAction(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            nop
        """.trimIndent())
    }
}