package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ChatModeFlagsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        literal(29),
        literal(30),
        literal(26),
        literal(33),
    ),
)

private object MiniChatReceiverFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/IntentFilter;", name = "addAction"),
        methodCall(definingClass = "Landroid/content/Context;", name = "registerReceiver", parameters = listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;")),
    ),
)

private object ChatPostureFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroidx/lifecycle/l0;", "Lkb1/a;"),
    filters = listOf(
        methodCall(definingClass = "Lw6/h;", name = "a", parameters = listOf("Landroid/content/Context;")),
        methodCall(definingClass = "Lw6/k;", name = "<init>", parameters = listOf("Lw6/m;", "Landroid/content/Context;", "Lkotlin/coroutines/Continuation;")),
    ),
)

private object CurrentChatInfoCommitFingerprint : Fingerprint(
    returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lcom/zing/zalo/ui/chat/rightmenu/ChatInfoView;"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "clear"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "addAll"),
    ),
)

private object CurrentChatInfoClickFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView;", "I", "Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lcom/zing/zalo/ui/chat/rightmenu/ChatInfoView;"),
        methodCall(parameters = listOf("I", "Ljava/util/List;"), returnType = "Ljava/lang/Object;"),
    ),
)

private object CurrentChatPostureFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ZPF-DevicePostureInfo"),
        methodCall(definingClass = "Landroid/app/UiModeManager;", name = "getCurrentModeType"),
    ),
)

@Suppress("unused")
val chatHeadsPatch = bytecodePatch(
    name = "Cửa sổ chat nổi",
    description = "Hiện cửa sổ chat nổi thay cho bong bóng Android.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES)
        check(ChatModeFlagsFingerprint.matchAll(1..1).size == 1)
        val initializer = ChatModeFlagsFingerprint.method
        val instructions = initializer.implementation!!.instructions.toList()
        check(initializer.implementation!!.registerCount >= 2)
        val legacyFlag = "${initializer.definingClass}->a:Z"
        val nativeFlag = "${initializer.definingClass}->b:Z"
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == legacyFlag } == 1)
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == nativeFlag } == 1)
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIndex == instructions.lastIndex)
        initializer.addInstructionsWithLabels(returnIndex, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1e
            if-lt v0, v1, :zalo_original_chat_mode
            const/4 v0, 0x1
            sput-boolean v0, $legacyFlag
            const/4 v0, 0x0
            sput-boolean v0, $nativeFlag
        """.trimIndent(), ExternalLabel("zalo_original_chat_mode", instructions[returnIndex]))

            check(CurrentChatInfoCommitFingerprint.matchAll(1..1).size == 1)
            val commit = CurrentChatInfoCommitFingerprint.method
            val commitIndex = commit.implementation!!.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z"
            }
            val addAll = commit.implementation!!.instructions.elementAt(commitIndex) as FiveRegisterInstruction
            check(addAll.registerCount == 2)
            commit.addInstructionsWithLabels(commitIndex,
                "invoke-static {v${addAll.registerD}}, $CHAT_HEAD_ACTION->addOption(Ljava/util/ArrayList;)V")

            check(CurrentChatInfoClickFingerprint.matchAll(1..1).size == 1)
            val click = CurrentChatInfoClickFingerprint.method
            check(click.implementation!!.registerCount == 4)
            val dispatchIndex = click.implementation!!.instructions.indexOfLast { it.opcode == Opcode.INVOKE_VIRTUAL }
            val dispatch = click.implementation!!.instructions.elementAt(dispatchIndex) as FiveRegisterInstruction
            check(dispatch.registerCount == 2)
            val dispatchReceiver = dispatch.registerC
            val dispatchOption = dispatch.registerD
            // A parameter register that is neither operand; dead after the dispatch call.
            val dispatchScratch = (0 until 4).first { it != dispatchReceiver && it != dispatchOption && it != 0 }
            val dispatchReference = (dispatch as ReferenceInstruction).reference
            val clickReturn = click.implementation!!.instructions.elementAt(dispatchIndex + 1)
            check(clickReturn.opcode == Opcode.RETURN_VOID)
            click.replaceInstruction(dispatchIndex,
                "invoke-static {v$dispatchReceiver, v$dispatchOption}, $CHAT_HEAD_ACTION->handleOption(Ljava/lang/Object;Ljava/lang/Object;)Z")
            click.addInstructionsWithLabels(dispatchIndex + 1, """
                move-result v$dispatchScratch
                if-nez v$dispatchScratch, :zalo_chat_info_handled
                invoke-virtual {v$dispatchReceiver, v$dispatchOption}, $dispatchReference
            """.trimIndent(), ExternalLabel("zalo_chat_info_handled", clickReturn))
            click.addInstructionsWithLabels(dispatchIndex, """
                invoke-static {v$dispatchReceiver, v$dispatchOption}, Lapp/template/extension/zalo/messages/FoldMessages;->traceInfoOption(Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent())
            click.addInstructionsWithLabels(0, """
                invoke-static {p1}, Lapp/template/extension/zalo/messages/FoldMessages;->traceInfoClick(Landroid/view/View;)V
            """.trimIndent())

            check(MiniChatReceiverFingerprint.matchAll(1..1).size == 1)
            val service = MiniChatReceiverFingerprint.method
            check(service.implementation!!.registerCount == 3)
            val receiverIndex = service.implementation!!.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;"
            }
            check(receiverIndex >= 0)
            service.addInstructionsWithLabels(receiverIndex,
                "invoke-static {p0, v1, v0}, $CHAT_HEAD_ACTION->registerMiniChatReceiver(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)V")
            service.removeInstruction(receiverIndex + 1)

            check(CurrentChatPostureFingerprint.matchAll(1..1).size == 1)
            val posture = CurrentChatPostureFingerprint.method
            check(posture.implementation!!.registerCount == 19)
            val postureInstructions = posture.implementation!!.instructions.toList()
            val flowIndices = postureInstructions.indices.filter { index ->
                val call = (postureInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                postureInstructions[index].opcode == Opcode.INVOKE_STATIC &&
                    call?.parameterTypes == listOf("Landroid/content/Context;") &&
                    index > 0 && (postureInstructions[index - 1] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Object;->getClass()Ljava/lang/Class;"
            }
            check(flowIndices.size == 1)
            val flowIndex = flowIndices.single()
            check((postureInstructions[flowIndex] as FiveRegisterInstruction).registerC == 1)
            posture.addInstructionsWithLabels(flowIndex, """
                invoke-static {v1}, $CHAT_HEAD_ACTION->canObservePosture(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :zalo_observe_posture
                return-void
            """.trimIndent(), ExternalLabel("zalo_observe_posture", postureInstructions[flowIndex]))
            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, commit, click, service, posture)
            return@execute
    }
}
