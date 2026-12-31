package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

// MobileConfig boolean flags gating InboxThreadPreviewDialogFragment on long press.
// Supports Messenger 589.x (0x0532 / 0x055d), 590.x (0x0531 / 0x055c), and 591.x (0x052d / 0x0558).
private val MC_INBOX_PREVIEW_ENABLED_SET = setOf(
    0x0101051e00004662L, // 593.0.0.0.56
    0x0101052d000046f9L, // 591.1.0.72.94
    0x0101053100004676L, // 590.0.0.61.199
    0x010105320000451eL, // 589.0.0.118.98
)
private val MC_INBOX_PREVIEW_E2EE_SET = setOf(
    0x0101055800004a84L, // 591.1.0.72.94
    0x0101055c000049b1L, // 590.0.0.61.199
    0x0101055d000047f5L, // 589.0.0.118.98
)
// Both cold-start flags hold the preview back until a chat has opened; both must evaluate to false.
private val MC_INBOX_PREVIEW_COLD_BLOCK_1_SET = setOf(
    0x2101051e00044665L, // 593.0.0.0.56
    0x2101052d000446fcL, // 591.1.0.72.94
    0x2101053100044679L, // 590.0.0.61.199
    0x2101053200044521L, // 589.0.0.118.98
)
private val MC_INBOX_PREVIEW_COLD_BLOCK_2_SET = setOf(
    0x2101051e00084668L, // 593.0.0.0.56
    0x2101052d000846ffL, // 591.1.0.72.94
    0x210105310008467cL, // 590.0.0.61.199
    0x2101053200084524L, // 589.0.0.118.98
)

private fun com.android.tools.smali.dexlib2.iface.Method.hasAnyWideLiteral(values: Set<Long>): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { (it as? WideLiteralInstruction)?.wideLiteral in values }
}

// 593 outlines dialog creation and moves the click handler into a Function1.
private object PreviewClick593 : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        method.hasAnyWideLiteral(setOf(0x0101051e00004662L)) &&
            method.hasAnyWideLiteral(setOf(0x2101051e00084668L))
    },
)

private object DefaultThreadListClickHandlerPreviewFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Ljava/lang/Object;"),
    filters = listOf(
        string("InboxThreadPreviewDialogFragment"),
    ),
    custom = { method, _ ->
        method.hasAnyWideLiteral(MC_INBOX_PREVIEW_ENABLED_SET)
    },
)

private object ThreadListPreviewPrewarmFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, _ ->
        method.hasAnyWideLiteral(MC_INBOX_PREVIEW_ENABLED_SET) &&
            method.hasAnyWideLiteral(MC_INBOX_PREVIEW_COLD_BLOCK_1_SET)
    },
)

private object ThreadListPreviewEligibilityGateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.hasAnyWideLiteral(MC_INBOX_PREVIEW_COLD_BLOCK_1_SET)
            && method.hasAnyWideLiteral(MC_INBOX_PREVIEW_ENABLED_SET)
            && method.hasAnyWideLiteral(MC_INBOX_PREVIEW_COLD_BLOCK_2_SET)
    },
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

private fun hookPreviewGates(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val insertTargets = mutableListOf<Triple<Int, Int, Boolean>>() // (insertIdx, resultReg, isBlockGate)

    for (i in insns.indices) {
        val wide = insns[i] as? WideLiteralInstruction ?: continue
        val lit = wide.wideLiteral
        val isBlockGate = when {
            lit in MC_INBOX_PREVIEW_ENABLED_SET || lit in MC_INBOX_PREVIEW_E2EE_SET -> false
            lit in MC_INBOX_PREVIEW_COLD_BLOCK_1_SET || lit in MC_INBOX_PREVIEW_COLD_BLOCK_2_SET -> true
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

@Suppress("unused")
val messengerPreviewChatOnLongPressPatch = patch(
    name = "Preview chat on long press",
    description = "Unlocks Messenger's native long-press chat preview in Inbox, E2EE, and Message Requests with smooth drag-to-scroll inside the preview without marking conversations as read.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachPreviewChat")
        attachMessengerSettings("attachBiggerPreview")

        if (PreviewClick593.matchAll(0..1).isNotEmpty()) {
            hookPreviewGates(PreviewClick593.method)
        } else {
            check(DefaultThreadListClickHandlerPreviewFingerprint.matchAll(1..1).size == 1)
            hookPreviewGates(DefaultThreadListClickHandlerPreviewFingerprint.method)
        }

        check(ThreadListPreviewPrewarmFingerprint.matchAll(1..1).size == 1)
        hookPreviewGates(ThreadListPreviewPrewarmFingerprint.method)

        check(ThreadListPreviewEligibilityGateFingerprint.matchAll(1..1).size == 1)
        hookPreviewGates(ThreadListPreviewEligibilityGateFingerprint.method)

        // Allow Message Requests ("tin nhắn chờ"), Spam, Restricted, Disappearing, and AI threads.
        check(PreviewEligibilityCheckFingerprint.matchAll(1..1).size == 1)
        hookEligibilityCheck(PreviewEligibilityCheckFingerprint.method)

        // Also wire the idempotent preview size + drag-to-scroll hook so scrolling works cleanly
        // even if Preview chat on long press is selected on its own.
        check(InboxPreviewOnCreateViewFingerprint.matchAll(1..1).size == 1)
        InboxPreviewOnCreateViewFingerprint.method.injectChatPreviewSizeAndScroll()
    }
}
