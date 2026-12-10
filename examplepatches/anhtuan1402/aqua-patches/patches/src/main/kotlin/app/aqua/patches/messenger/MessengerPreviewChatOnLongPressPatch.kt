package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// MobileConfig boolean flags gating InboxThreadPreviewDialogFragment on long press & prewarm.
private const val MC_INBOX_PREVIEW_ENABLED = 72344781321159966L         // 0x10105320000451e (must be true)
private const val MC_INBOX_PREVIEW_E2EE = 72344966004754421L            // 0x101055d000047f5 (must be true)
private const val MC_INBOX_PREVIEW_PREWARM = 2378187790535116065L       // 0x2101053200044521 (must be true)
private const val MC_INBOX_PREVIEW_COLD_START_BLOCK = 2378187790535378212L // 0x2101053200084524 (must be false)

private const val INBOX_PREVIEW_DIALOG_CLASS =
    "Lcom/facebook/messaging/threadlist/threaditemmenu/preview/InboxThreadPreviewDialogFragment;"

private object DefaultThreadListClickHandlerPreviewFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Ljava/lang/Object;"),
    filters = listOf(
        literal(MC_INBOX_PREVIEW_ENABLED),
        string("InboxThreadPreviewDialogFragment"),
        string("InboxThreadPreviewDialogFragment.arg_is_prewarm"),
    ),
)

private object ThreadListPreviewPrewarmFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        literal(MC_INBOX_PREVIEW_ENABLED),
        string("InboxThreadPreviewDialogFragment"),
    ),
)

private object ThreadListPreviewEligibilityGateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        literal(MC_INBOX_PREVIEW_PREWARM),
        literal(MC_INBOX_PREVIEW_ENABLED),
        literal(MC_INBOX_PREVIEW_COLD_START_BLOCK),
    ),
)

// Static eligibility check returning null when preview is allowed, or a disallow reason enum
// (e.g. MESSAGE_REQUEST_OR_SPAM, RESTRICTED, DISAPPEARING_MESSAGES, AI_THREAD).
private object PreviewEligibilityCheckFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Lcom/facebook/messaging/model/threads/ThreadSummary;", "L"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/facebook/xapp/messaging/msys/threadsummary/metadata/thread/MsysThreadTypeMetadata;",
            opcode = Opcode.SGET_OBJECT,
        ),
        literal(306),
        methodCall(
            definingClass = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;",
            parameters = listOf("I"),
            returnType = "Z",
        ),
        literal(314),
    ),
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) != 0
    },
)

private object InboxPreviewCreateViewFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

private object InboxPreviewRevealFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "animate",
        ),
        methodCall(
            definingClass = "Landroid/view/ViewPropertyAnimator;",
            name = "setDuration",
            parameters = listOf("J"),
        ),
    ),
)

private object InboxPreviewOnDismissFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    name = "onDismiss",
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;"),
)

private object InboxPreviewOnDestroyViewFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    name = "onDestroyView",
    returnType = "V",
    parameters = emptyList(),
)

private object InboxPreviewBuildMenuFingerprint : Fingerprint(
    definingClass = INBOX_PREVIEW_DIALOG_CLASS,
    returnType = "V",
    parameters = listOf(INBOX_PREVIEW_DIALOG_CLASS, "L"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "isEmpty",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "iterator",
            returnType = "Ljava/util/Iterator;",
        ),
    ),
)

private fun hookPreviewGates(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val insertTargets = mutableListOf<Triple<Int, Int, Boolean>>() // (insertIdx, resultReg, isBlockGate)

    for (i in insns.indices) {
        val wide = insns[i] as? WideLiteralInstruction ?: continue
        val isBlockGate = when (wide.wideLiteral) {
            MC_INBOX_PREVIEW_ENABLED,
            MC_INBOX_PREVIEW_E2EE,
            MC_INBOX_PREVIEW_PREWARM -> false
            MC_INBOX_PREVIEW_COLD_START_BLOCK -> true
            else -> continue
        }
        // Look ahead up to 3 instructions for move-result after the MobileConfig boolean lookup.
        for (j in (i + 1)..minOf(i + 3, insns.lastIndex)) {
            if (insns[j].opcode == Opcode.MOVE_RESULT) {
                val resReg = (insns[j] as OneRegisterInstruction).registerA
                insertTargets += Triple(j + 1, resReg, isBlockGate)
                break
            }
        }
    }

    check(insertTargets.isNotEmpty()) { "No preview MobileConfig gate move-result found in $method" }

    insertTargets.asReversed().forEach { (insertIdx, reg, isBlockGate) ->
        val helper = if (isBlockGate) "overridePreviewBlockGate(Z)Z" else "overridePreviewGate(Z)Z"
        val smali = if (reg < 16) {
            """
                invoke-static {v$reg}, $MESSENGER_CHAT_PREVIEW->$helper
                move-result v$reg
            """.trimIndent()
        } else {
            """
                invoke-static/range {v$reg .. v$reg}, $MESSENGER_CHAT_PREVIEW->$helper
                move-result v$reg
            """.trimIndent()
        }
        method.addInstructions(insertIdx, smali)
    }
}

private fun hookEligibilityCheck(method: MutableMethod) {
    val returnType = method.returnType
    val insns = method.implementation!!.instructions.toList()
    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
    check(returnIndices.isNotEmpty()) { "No return-object instructions in $method" }

    returnIndices.asReversed().forEach { idx ->
        val reg = (insns[idx] as OneRegisterInstruction).registerA
        val invoke = if (reg < 16) {
            "invoke-static {v$reg}, $MESSENGER_CHAT_PREVIEW->overrideDisallowedReason(Ljava/lang/Object;)Ljava/lang/Object;"
        } else {
            "invoke-static/range {v$reg .. v$reg}, $MESSENGER_CHAT_PREVIEW->overrideDisallowedReason(Ljava/lang/Object;)Ljava/lang/Object;"
        }
        method.addInstructions(
            idx,
            """
                $invoke
                move-result-object v$reg
                check-cast v$reg, $returnType
            """.trimIndent(),
        )
    }
}

private fun hookPreviewCreateView(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val thisReg = method.implementation!!.registerCount - 4
    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
    check(returnIndices.isNotEmpty()) { "No return-object in InboxThreadPreviewDialogFragment.onCreateView" }

    returnIndices.asReversed().forEach { idx ->
        val retReg = (insns[idx] as OneRegisterInstruction).registerA
        check(thisReg < 16 && retReg < 16) {
            "Register index >= 16 in InboxThreadPreviewDialogFragment.onCreateView (this=$thisReg, ret=$retReg)"
        }
        method.addInstructions(
            idx,
            "invoke-static {p0, v$retReg}, $MESSENGER_CHAT_PREVIEW->onPreviewViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )
    }
}

private fun hookPreviewReveal(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val revealReturns = linkedSetOf<Int>()

    // Animated reveal path: first return-void after the last ViewPropertyAnimator.setDuration(J).
    val lastSetDuration = insns.indexOfLast { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/view/ViewPropertyAnimator;" && ref.name == "setDuration"
    }
    if (lastSetDuration >= 0) {
        val retIdx = (lastSetDuration + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.RETURN_VOID }
        if (retIdx != null) revealReturns += retIdx
    }

    // Instant reveal path: first return-void after View.setScaleY(F).
    val lastSetScaleY = insns.indexOfLast { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/view/View;" && ref.name == "setScaleY"
    }
    if (lastSetScaleY >= 0) {
        val retIdx = (lastSetScaleY + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.RETURN_VOID }
        if (retIdx != null) revealReturns += retIdx
    }

    check(revealReturns.isNotEmpty()) { "Could not locate reveal return-void sites in $method" }

    revealReturns.sortedDescending().forEach { idx ->
        method.addInstructions(
            idx,
            "invoke-static {p0}, $MESSENGER_CHAT_PREVIEW->onPreviewReveal(Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val messengerPreviewChatOnLongPressPatch = patch(
    name = "Preview chat on long press",
    description = "Unlocks Messenger's long-press chat preview in Inbox, E2EE, and Message Requests with authentic iPhone Peek & Pop physics, blur, haptics, and a scrollable iOS context menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachPreviewChat")

        check(DefaultThreadListClickHandlerPreviewFingerprint.matchAll(1..1).size == 1)
        hookPreviewGates(DefaultThreadListClickHandlerPreviewFingerprint.method)

        check(ThreadListPreviewPrewarmFingerprint.matchAll(1..1).size == 1)
        hookPreviewGates(ThreadListPreviewPrewarmFingerprint.method)

        check(ThreadListPreviewEligibilityGateFingerprint.matchAll(1..1).size == 1)
        hookPreviewGates(ThreadListPreviewEligibilityGateFingerprint.method)

        // Allow Message Requests ("tin nhắn chờ"), Spam, Restricted, Disappearing, and AI threads.
        check(PreviewEligibilityCheckFingerprint.matchAll(1..1).size == 1)
        hookEligibilityCheck(PreviewEligibilityCheckFingerprint.method)

        // Upgrade InboxThreadPreviewDialogFragment to iPhone-style Peek & Pop aesthetics & motion.
        check(InboxPreviewCreateViewFingerprint.matchAll(1..1).size == 1)
        hookPreviewCreateView(InboxPreviewCreateViewFingerprint.method)

        check(InboxPreviewRevealFingerprint.matchAll(1..1).size == 1)
        hookPreviewReveal(InboxPreviewRevealFingerprint.method)

        check(InboxPreviewOnDismissFingerprint.matchAll(1..1).size == 1)
        InboxPreviewOnDismissFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $MESSENGER_CHAT_PREVIEW->onPreviewDismissed(Ljava/lang/Object;)V",
        )

        check(InboxPreviewOnDestroyViewFingerprint.matchAll(1..1).size == 1)
        InboxPreviewOnDestroyViewFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $MESSENGER_CHAT_PREVIEW->onPreviewDismissed(Ljava/lang/Object;)V",
        )

        // Replace Messenger's Litho menu in A0H with an authentic scrollable iOS Context Menu
        // (no thread-name header row, crisp hairline dividers between every option, scrollable).
        InboxPreviewBuildMenuFingerprint.matchOrNull()?.let { menuMatch ->
            val buildMenu = menuMatch.method
            val insns = buildMenu.implementation!!.instructions.toList()

            // 1. Resolve the wrapped-actions List field stored on InboxThreadPreviewDialogFragment (A0U).
            val wrappedListField = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                val f = (insn as ReferenceInstruction).reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (f.definingClass == INBOX_PREVIEW_DIALOG_CLASS && f.type == "Ljava/util/List;") f.name else null
            } ?: ""

            // 2. Resolve the menu-item class (LX/G2x;) and the Litho menu component (LX/GRm;).
            val grmType = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                val f = (insn as ReferenceInstruction).reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (f.type == "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;") f.definingClass else null
            }

            var itemTitleField = ""
            var itemSubtitleField = ""
            var itemTitleResField = ""
            var itemIconResField = ""
            var itemActionField = ""

            if (grmType != null) {
                val grmClass = mutableClassDefBy(grmType)
                val renderMethod = grmClass.methods.firstOrNull { it.name == "render" && it.implementation != null }
                val renderInsns = renderMethod?.implementation?.instructions?.toList().orEmpty()

                val itemType = renderInsns.firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.CHECK_CAST) return@firstNotNullOfOrNull null
                    val t = ((insn as ReferenceInstruction).reference as? TypeReference)?.type ?: return@firstNotNullOfOrNull null
                    if (t.startsWith("LX/")) t else null
                }
                if (itemType != null) {
                    val itemClass = mutableClassDefBy(itemType)
                    itemActionField = itemClass.instanceFields
                        .firstOrNull { it.type == "Lkotlin/jvm/functions/Function0;" }?.name ?: ""

                    // Read field access order in render(): first String is title (A06), next Integer is titleRes (A04),
                    // second distinct String is subtitle (A05), and Integer right before Context.getDrawable is iconRes (A03).
                    for (i in renderInsns.indices) {
                        val insn = renderInsns[i]
                        if (insn.opcode != Opcode.IGET_OBJECT) continue
                        val f = (insn as ReferenceInstruction).reference as? FieldReference ?: continue
                        if (f.definingClass != itemType) continue
                        if (f.type == "Ljava/lang/String;") {
                            if (itemTitleField.isEmpty()) {
                                itemTitleField = f.name
                            } else if (itemSubtitleField.isEmpty() && f.name != itemTitleField) {
                                itemSubtitleField = f.name
                            }
                        } else if (f.type == "Ljava/lang/Integer;") {
                            val callsGetDrawable = (i + 1..minOf(renderInsns.lastIndex, i + 5)).any { j ->
                                val ref = (renderInsns[j] as? ReferenceInstruction)?.reference as? MethodReference
                                ref?.definingClass == "Landroid/content/Context;" && ref.name == "getDrawable"
                            }
                            if (callsGetDrawable) {
                                itemIconResField = f.name
                            } else if (itemTitleResField.isEmpty() && itemTitleField.isNotEmpty()) {
                                itemTitleResField = f.name
                            }
                        }
                    }
                }
            }

            // Bake resolved menu-item field names into MessengerChatPreview.
            val extClass = mutableClassDefBy(MESSENGER_CHAT_PREVIEW)
            fun bake(methodName: String, value: String) {
                val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
                extClass.methods.single { it.name == methodName }.replaceInstructions(
                    0,
                    """
                        const-string v0, "$escaped"
                        return-object v0
                    """.trimIndent(),
                )
            }
            bake("menuListFieldName", wrappedListField)
            bake("itemTitleFieldName", itemTitleField)
            bake("itemSubtitleFieldName", itemSubtitleField)
            bake("itemTitleResFieldName", itemTitleResField)
            bake("itemIconResFieldName", itemIconResField)
            bake("itemActionFieldName", itemActionField)

            // Hook right before the return-void after A0R/A0S are attached to p1 (LX/YrR).
            val lastStoreViewIdx = insns.indexOfLast { insn ->
                insn.opcode == Opcode.IPUT_OBJECT &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                        f.definingClass == INBOX_PREVIEW_DIALOG_CLASS && f.type == "Landroid/view/View;"
                    } == true
            }
            val hookIdx = if (lastStoreViewIdx >= 0) {
                (lastStoreViewIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.RETURN_VOID }
            } else {
                null
            }
            if (hookIdx != null) {
                buildMenu.addInstructions(
                    hookIdx,
                    "invoke-static/range {p0 .. p1}, $MESSENGER_CHAT_PREVIEW->installIosContextMenu(Ljava/lang/Object;Landroid/view/View;)V",
                )
            }
        }
    }
}
