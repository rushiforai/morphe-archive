/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/RecalledMessageVaultPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room zero-obfuscation Zalo recalled-message keeper & local vault

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val RECALL_CORE_UTILITY = "Lcom/zing/zalocore/CoreUtility;"
private const val RECALL_STRING = "Ljava/lang/String;"
private const val RECALL_OBJECT = "Ljava/lang/Object;"
private const val RECALL_RICH_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatLeftRichMessageMC;"
private const val RECALL_WEB_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowWebContentPlus;"
private const val RECALL_SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"

private object RecallUndoProcessorFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "UNDO"),
        string("SpecialMessageProcessor"),
    ),
)

private object RecallDeleteControlFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "DFE"),
        string("CLIENT_CONTROL_NOTIF_DELETE_MSG"),
    ),
)

private object RecallSendTextBuilderFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(RECALL_STRING, RECALL_STRING, "L", "L", "L", "Z", "Z", "L", "L"),
    filters = listOf(
        methodCall(definingClass = RECALL_STRING, name = "trim"),
        string("ENABLE_REMINDER_FROM_MESSAGE"),
        string("SRC_DETECT_TIME_REMINDER_FROM_MESSAGE"),
        string("1000403"),
    ),
)

/**
 * Clean-room Zalo recalled-message retention & local searchable vault patch.
 *
 * <p>Zero hardcoded R8 class/method/field names: every Zalo message entity, control payload,
 * deferred batch handler, message repository lookup, and ChatRow/non-ChatRow footer surface is
 * resolved structurally at patch time and baked into the extension runtime.</p>
 *
 * <p>Bundled inside the Recommended Ghost Mode &amp; Stealth Privacy Suite while defaulting cleanly
 * to OFF in-app so users enable/disable live without re-patching.</p>
 */
internal val recalledMessageVaultPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.RECALLED_MESSAGE_VAULT)

        check(RecallUndoProcessorFingerprint.matchAll(1..1).size == 1)
        check(RecallDeleteControlFingerprint.matchAll(1..1).size == 1)
        check(RecallSendTextBuilderFingerprint.matchAll(1..1).size == 1)

        val undo = RecallUndoProcessorFingerprint.method
        val control = RecallDeleteControlFingerprint.method
        check(undo.definingClass == control.definingClass) {
            "RecalledMessageVault: undo and delete-control handlers belong to different classes"
        }

        // 1. Dynamically discover message, control payload, and control event descriptors.
        val messageType = undo.parameters.single().type
        check(control.parameters.size == 3 && control.parameters[0].type == messageType) {
            "RecalledMessageVault: unexpected delete-control parameters ${control.parameters.map { it.type }}"
        }
        val controlPayloadType = control.parameters[1].type
        val controlEventType = control.parameters[2].type

        val messageClassDef = classDefBy(messageType)
        val controlPayloadClassDef = classDefBy(controlPayloadType)
        val controlEventClassDef = classDefBy(controlEventType)
        val processorClass = mutableClassDefBy(undo.definingClass)

        // 2. Structurally resolve sender UID String field on messageType via CoreUtility comparison.
        val senderFieldName = resolveSenderFieldName(messageType)
        val msgIdFieldName = messageClassDef.fields.single { it.type == ZALO_MESSAGE_ID }.name
        val controlEventMsgIdField = controlEventClassDef.fields.single { it.type == ZALO_MESSAGE_ID }.name
        val payloadFieldName = messageClassDef.fields.single { it.type == controlPayloadType }.name
        val textFieldName = resolveMessageTextField(messageType)

        // 3. Structurally resolve the undo wrapper field & target MessageId field inside undo().
        val undoInsns = undo.implementation!!.instructions.toList()
        data class UndoTargetChain(val wrapperField: FieldReference, val targetField: FieldReference)
        val undoChains = undoInsns.mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
            if (ref.definingClass != messageType) return@mapNotNull null
            val ft = ref.type
            if (!ft.startsWith("L") || ft.startsWith("Ljava/") || ft.startsWith("Landroid/") ||
                ft == ZALO_MESSAGE_ID || ft == controlPayloadType
            ) return@mapNotNull null
            ref
        }.distinctBy { it.name to it.type }.mapNotNull { wrapperRef ->
            val targetField = undoInsns.mapNotNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                if (ref.definingClass == wrapperRef.type && (ref.type == RECALL_OBJECT || ref.type == ZALO_MESSAGE_ID)) {
                    ref
                } else {
                    null
                }
            }.distinctBy { it.name }.singleOrNull() ?: return@mapNotNull null
            UndoTargetChain(wrapperRef, targetField)
        }
        val undoChain = undoChains.singleOrNull()
            ?: error("RecalledMessageVault: expected 1 undo wrapper target chain, found ${undoChains.size}")

        // 4. Structurally resolve deferred batch delete method & target collection field.
        val deleteBatch = processorClass.methods.filter { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf(messageType, "Z") &&
                m.returnType == "V" &&
                m.implementation != null
        }.singleOrNull { m ->
            m.implementation!!.instructions.any { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == messageType && it.name == payloadFieldName
                    } == true
            }
        } ?: error("RecalledMessageVault: deferred delete batch method not found on ${undo.definingClass}")

        val batchTargetsFieldName = deleteBatch.implementation!!.instructions.mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
            if (ref.definingClass == controlPayloadType &&
                (ref.type == "Ljava/util/List;" || ref.type == "Ljava/util/ArrayList;" || ref.type == "Ljava/util/Collection;")
            ) {
                ref.name
            } else {
                null
            }
        }.distinct().singleOrNull()
            ?: controlPayloadClassDef.fields.single {
                it.type == "Ljava/util/List;" || it.type == "Ljava/util/ArrayList;" || it.type == "Ljava/util/Collection;"
            }.name

        // 5. Structurally resolve local message repository field & (MessageId)->messageType lookup on processor.
        // Prefer the exact (MessageId)->messageType method actually invoked inside undo/control (handles
        // repos that expose multiple (MessageId)->messageType overloads like Zalo 26.12.01's Lxng;.l / .m).
        val invokedLookups = listOf(undo, control)
            .flatMap { it.implementation?.instructions ?: emptyList() }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter {
                it.parameterTypes.map(CharSequence::toString) == listOf(ZALO_MESSAGE_ID) &&
                    it.returnType == messageType
            }
            .map { it.definingClass to it.name }
            .distinct()
            .toSet()

        val repoBinding = processorClass.fields.mapNotNull { f ->
            if (!f.type.startsWith("L") || f.type.startsWith("Ljava/") || f.type.startsWith("Landroid/")) {
                return@mapNotNull null
            }
            val repoCls = classDefByOrNull(f.type) ?: return@mapNotNull null
            val candidates = repoCls.methods.filter { m ->
                m.parameterTypes.map(CharSequence::toString) == listOf(ZALO_MESSAGE_ID) &&
                    m.returnType == messageType &&
                    AccessFlags.PUBLIC.isSet(m.accessFlags)
            }
            val lookupMethod = candidates.singleOrNull { (f.type to it.name) in invokedLookups }
                ?: candidates.singleOrNull()
                ?: return@mapNotNull null
            f.name to lookupMethod.name
        }.singleOrNull()

        // 6. Hook incoming single undo (eventType=0) and delete-control (eventType=1) at entry (index 0).
        check(undo.implementation!!.registerCount >= 6) { "RecalledMessageVault: undo lacks scratch registers" }
        check(control.implementation!!.registerCount >= 8) { "RecalledMessageVault: control lacks scratch registers" }
        listOf(undo, control).forEachIndexed { eventType, method ->
            val originalStart = method.implementation!!.instructions.first()
            val targetIdSmali = if (eventType == 0) {
                """
                    move-object/from16 v3, p1
                    iget-object v0, v3, $messageType->${undoChain.wrapperField.name}:${undoChain.wrapperField.type}
                    if-eqz v0, :zaxor_recall_skip_mark
                    iget-object v0, v0, ${undoChain.targetField.definingClass}->${undoChain.targetField.name}:${undoChain.targetField.type}
                """.trimIndent()
            } else {
                """
                    move-object/from16 v3, p3
                    iget-object v0, v3, $controlEventType->$controlEventMsgIdField:$ZALO_MESSAGE_ID
                """.trimIndent()
            }
            method.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v3, p1
                    iget-object v0, v3, $messageType->$senderFieldName:$RECALL_STRING
                    const/4 v1, $eventType
                    invoke-static {v0, v1}, $RECALLED_MESSAGE_KEEPER->shouldKeepIncomingRecall(Ljava/lang/String;I)Z
                    move-result v0
                    if-eqz v0, :zaxor_recall_orig
                    $targetIdSmali
                    const/4 v1, $eventType
                    move-object/from16 v2, p0
                    move-object/from16 v3, p1
                    invoke-static {v2, v0, v3, v1}, $RECALLED_MESSAGE_KEEPER->markIncomingRecall(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
                    :zaxor_recall_skip_mark
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_recall_orig", originalStart),
            )
        }

        // 7. Hook deferred batch delete-control at entry (range invoke handles any register count).
        check(deleteBatch.implementation!!.registerCount >= 4) { "RecalledMessageVault: deleteBatch lacks registers" }
        val deleteBatchFirst = deleteBatch.implementation!!.instructions.first()
        deleteBatch.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $RECALLED_MESSAGE_KEEPER->interceptDeferredDeleteBatch(Ljava/lang/Object;Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :zaxor_recall_orig_batch
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_recall_orig_batch", deleteBatchFirst),
        )

        // 8. Hook ChatRow: getCurrentTimeText call sites, time visibility, bind tracking, and footer draw.
        val row = mutableClassDefBy(ZALO_CHAT_ROW)
        val timeText = row.methods.single {
            it.name == "getCurrentTimeText" && it.parameterTypes.isEmpty() && it.returnType == RECALL_STRING
        }
        var wrappedTimeSites = 0
        val timeTextCallers = LinkedHashSet<MutableMethod>()
        row.methods.filter { it.implementation != null && it != timeText }.forEach { caller ->
            val list = caller.implementation!!.instructions.toList()
            list.indices.reversed().forEach { index ->
                val invoke = list[index] as? FiveRegisterInstruction ?: return@forEach
                val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.definingClass != ZALO_CHAT_ROW || ref.name != "getCurrentTimeText" || ref.parameterTypes.isNotEmpty()) {
                    return@forEach
                }
                val result = list[index + 1]
                check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
                val resultRegister = (result as OneRegisterInstruction).registerA
                check(invoke.registerCount == 1 && invoke.registerC != resultRegister)
                caller.addInstructions(
                    index + 2,
                    """
                        invoke-static/range {v${invoke.registerC} .. v${invoke.registerC}}, $RECALLED_MESSAGE_KEEPER->beginTimeFormat(Landroid/view/View;)V
                        invoke-static/range {v$resultRegister .. v$resultRegister}, $RECALLED_MESSAGE_KEEPER->formatActiveRecallTime(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$resultRegister
                    """.trimIndent(),
                )
                timeTextCallers += caller
                wrappedTimeSites++
            }
        }
        check(wrappedTimeSites == 2) { "RecalledMessageVault: expected 2 getCurrentTimeText sites, found $wrappedTimeSites" }

        // Structurally resolve rowStyleType, timeVisible, bind, and rowStyle field on ChatRow.
        val timeVisibleCandidates = row.methods.filter { m ->
            if (m.returnType != "Z" || m.parameterTypes.size != 1) return@filter false
            val styleParam = m.parameterTypes[0].toString()
            if (!styleParam.startsWith("L") || styleParam.startsWith("Ljava/") || styleParam.startsWith("Landroid/")) {
                return@filter false
            }
            val impl = m.implementation ?: return@filter false
            if (impl.registerCount != 2) return@filter false
            val ins = impl.instructions.toList()
            ins.size >= 3 &&
                ins[0].opcode == Opcode.IGET_BOOLEAN &&
                (ins[0] as OneRegisterInstruction).registerA == 1 &&
                ((ins[0] as ReferenceInstruction).reference as? FieldReference)?.definingClass == styleParam &&
                ins[1].opcode == Opcode.IF_NEZ &&
                (ins[1] as OneRegisterInstruction).registerA == 1 &&
                row.fields.any { it.type == styleParam } &&
                row.methods.any { bm -> bm.returnType == "V" && bm.parameterTypes.map(CharSequence::toString) == listOf(messageType, styleParam) }
        }
        val timeVisible = timeVisibleCandidates.singleOrNull()
            ?: error("RecalledMessageVault: expected 1 ChatRow time-visibility method, found ${timeVisibleCandidates.size}")
        val rowStyleType = timeVisible.parameterTypes.single().toString()
        val timeVisibleInsns = timeVisible.implementation!!.instructions.toList()
        val rowStyleFlagField = ((timeVisibleInsns[0] as ReferenceInstruction).reference as FieldReference).name

        timeVisible.addInstructionsWithLabels(
            2,
            """
                invoke-static {p0}, $RECALLED_MESSAGE_KEEPER->hasRecallLabel(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :zaxor_recall_orig_vis
                return v1
            """.trimIndent(),
            ExternalLabel("zaxor_recall_orig_vis", timeVisibleInsns[2]),
        )

        val bindCandidates = row.methods.filter { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(messageType, rowStyleType) &&
                m.implementation != null
        }
        fun callsChatRowMethod(m: MutableMethod, targetName: String): Boolean =
            m.implementation!!.instructions.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == ZALO_CHAT_ROW && ref.name == targetName
            }
        val bind = bindCandidates.singleOrNull()
            ?: bindCandidates.singleOrNull { m ->
                callsChatRowMethod(m, timeVisible.name) && callsChatRowMethod(m, "getCurrentTimeText")
            }
            ?: bindCandidates.singleOrNull { m ->
                callsChatRowMethod(m, timeVisible.name) || callsChatRowMethod(m, "getCurrentTimeText")
            }
            ?: error(
                "RecalledMessageVault: ambiguous ChatRow bind method (" +
                    bindCandidates.joinToString { m ->
                        "${m.name}[cVis=${callsChatRowMethod(m, timeVisible.name)},cTime=${callsChatRowMethod(m, "getCurrentTimeText")}]"
                    } + ")",
            )

        val rowStyleFieldName = row.fields.firstOrNull { it.type == rowStyleType }?.name
            ?: generateSequence(row.superclass) { sup -> classDefByOrNull(sup)?.superclass }
                .mapNotNull { sup -> classDefByOrNull(sup)?.fields?.firstOrNull { it.type == rowStyleType }?.name }
                .firstOrNull()
            ?: bind.implementation!!.instructions.mapNotNull { ins ->
                if (ins.opcode != Opcode.IPUT_OBJECT && ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                if (ref.type == rowStyleType) ref.name else null
            }.first()

        bind.addInstructions(0, "invoke-static/range {p0 .. p0}, $RECALLED_MESSAGE_KEEPER->trackRecallRow(Landroid/view/View;)V")

        // Footer draw method: (Canvas, Z)V containing exactly 2 Canvas.drawText(String, F, F, Paint)V sites.
        val drawFooter = row.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;", "Z") &&
                m.implementation != null &&
                m.implementation!!.instructions.count { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.definingClass == "Landroid/graphics/Canvas;" &&
                        ref.name == "drawText" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(RECALL_STRING, "F", "F", "Landroid/graphics/Paint;")
                } == 2
        }
        val footerInsns = drawFooter.implementation!!.instructions.toList()
        val drawTextIndices = footerInsns.indices.filter { idx ->
            val ref = (footerInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            ref.definingClass == "Landroid/graphics/Canvas;" &&
                ref.name == "drawText" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(RECALL_STRING, "F", "F", "Landroid/graphics/Paint;")
        }
        check(drawTextIndices.size == 2) { "RecalledMessageVault: expected 2 Canvas.drawText sites, found ${drawTextIndices.size}" }
        // In-place 5-register replacement: zero scratch register assumptions, works for any register count!
        for ((branchIdx, drawIdx) in drawTextIndices.withIndex().reversed()) {
            val call = footerInsns[drawIdx] as FiveRegisterInstruction
            check(call.registerCount == 5)
            val targetHelper = if (branchIdx == 0) "drawBubbleFooterText" else "drawMediaPillFooterText"
            drawFooter.replaceInstruction(
                drawIdx,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG}}, " +
                    "$RECALLED_MESSAGE_KEEPER->$targetHelper(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;)V",
            )
        }
        // Zero-arg cleanup before every RETURN_VOID so active row ref never lingers.
        val updatedFooterInsns = drawFooter.implementation!!.instructions.toList()
        updatedFooterInsns.indices.reversed().forEach { idx ->
            if (updatedFooterInsns[idx].opcode == Opcode.RETURN_VOID) {
                drawFooter.addInstructions(idx, "invoke-static {}, $RECALLED_MESSAGE_KEEPER->endFooterDraw()V")
            }
        }
        drawFooter.addInstructions(0, "invoke-static/range {p0 .. p0}, $RECALLED_MESSAGE_KEEPER->beginFooterDraw(Landroid/view/View;)V")

        // 9. Non-ChatRow timestamp surfaces (ChatLeftRichMessageMC & ChatRowWebContentPlus).
        fun setTextIndices(method: MutableMethod) = method.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == RECALL_SET_TEXT
                    }
            }.map { it.index }

        fun replaceSetTextInPlace(method: MutableMethod, index: Int, helper: String, ownerReg: String) {
            val impl = method.implementation!!
            check(impl.registerCount <= 16) { "RecalledMessageVault: register overflow in ${method.definingClass}->${method.name}" }
            val invoke = impl.instructions[index] as FiveRegisterInstruction
            check(invoke.registerCount == 2)
            val viewReg = invoke.registerC
            val textReg = invoke.registerD
            check(viewReg < 16 && textReg < 16)
            method.replaceInstruction(
                index,
                "invoke-static {$ownerReg, v$viewReg, v$textReg}, " +
                    "$RECALLED_MESSAGE_KEEPER->$helper(Ljava/lang/Object;Landroid/widget/TextView;Ljava/lang/CharSequence;)V",
            )
        }

        val hookedMethods = mutableListOf<MutableMethod>(
            undo,
            control,
            deleteBatch,
            timeVisible,
            bind,
            drawFooter,
        )
        hookedMethods.addAll(timeTextCallers)

        if (classDefByOrNull(RECALL_RICH_ROW) != null) {
            val richTime = mutableClassDefBy(RECALL_RICH_ROW).methods.single {
                it.parameterTypes.map(CharSequence::toString) == listOf(messageType, "Z") &&
                    it.returnType == "V" &&
                    it.implementation != null &&
                    setTextIndices(it).size == 1
            }
            replaceSetTextInPlace(richTime, setTextIndices(richTime).single(), "setLabeledRecallTime", "p1")
            richTime.addInstructionsWithLabels(
                0,
                """
                    if-nez p2, :zaxor_rich_time_shown
                    invoke-static/range {p1 .. p1}, $RECALLED_MESSAGE_KEEPER->isIncomingRecall(Ljava/lang/Object;)Z
                    move-result p2
                """.trimIndent(),
                ExternalLabel("zaxor_rich_time_shown", richTime.implementation!!.instructions.first()),
            )
            hookedMethods += richTime
        }

        if (classDefByOrNull(RECALL_WEB_ROW) != null) {
            val webTime = mutableClassDefBy(RECALL_WEB_ROW).methods.single {
                it.parameterTypes.map(CharSequence::toString) == listOf(messageType) &&
                    it.returnType == "V" &&
                    it.implementation != null &&
                    it.implementation!!.instructions.count { instruction ->
                        instruction.opcode == Opcode.IGET_BOOLEAN &&
                            ((instruction as ReferenceInstruction).reference as FieldReference).let { field ->
                                field.definingClass == rowStyleType && field.name == rowStyleFlagField
                            }
                    } == 1
            }
            val webList = webTime.implementation!!.instructions.toList()
            val styleIndex = webList.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == rowStyleType && it.name == rowStyleFlagField
                    }
            }
            val webSetText = setTextIndices(webTime).first { it > styleIndex }
            replaceSetTextInPlace(webTime, webSetText, "setLabeledRecallRowTime", "p0")
            val styleRegister = (webList[styleIndex] as OneRegisterInstruction).registerA
            check(styleRegister < 16)
            webTime.addInstructionsWithLabels(
                styleIndex + 1,
                """
                    if-nez v$styleRegister, :zaxor_web_time_shown
                    invoke-static/range {p0 .. p0}, $RECALLED_MESSAGE_KEEPER->hasRecallLabel(Ljava/lang/Object;)Z
                    move-result v$styleRegister
                """.trimIndent(),
                ExternalLabel("zaxor_web_time_shown", webTime.getInstruction(styleIndex + 1)),
            )
            hookedMethods += webTime
        }

        // 10. Bake all structurally discovered field/method names into Java runtime stubs.
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedSenderField", senderFieldName)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedMsgIdField", msgIdFieldName)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedPayloadField", payloadFieldName)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedBatchTargetsField", batchTargetsFieldName)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedControlEventMsgIdField", controlEventMsgIdField)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedChatRowStyleField", rowStyleFieldName)
        bakeStringStub(RECALLED_MESSAGE_KEEPER, "bakedChatRowBindMethod", bind.name)

        bakeStringStub(RECALLED_VAULT_STORE, "bakedSenderField", senderFieldName)
        bakeStringStub(RECALLED_VAULT_STORE, "bakedTextField", textFieldName)
        if (repoBinding != null) {
            bakeStringStub(RECALLED_VAULT_STORE, "bakedRepoField", repoBinding.first)
            bakeStringStub(RECALLED_VAULT_STORE, "bakedRepoLookupMethod", repoBinding.second)
        }

        registerHooks(PatchId.RECALLED_MESSAGE_VAULT, *hookedMethods.toTypedArray())
        attachZaxorSettings("attachRecalledMessageVault")
    }
}

private fun resolveSenderFieldName(messageType: String): String {
    val msgClass = classDefBy(messageType)
    val matches = msgClass.methods.filter { m ->
        m.parameterTypes.isEmpty() &&
            m.returnType == "Z" &&
            m.implementation != null &&
            m.implementation!!.instructions.count() <= 14
    }.mapNotNull { m ->
        val insns = m.implementation!!.instructions.toList()
        val hasUidRead = insns.any { ins ->
            ins.opcode == Opcode.SGET_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == RECALL_CORE_UTILITY && it.type == RECALL_STRING
                } == true
        }
        if (!hasUidRead) return@mapNotNull null
        val senderRead = insns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
            .singleOrNull { it.definingClass == messageType && it.type == RECALL_STRING }
            ?: return@mapNotNull null
        val invokes = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        val onlyStringEquals = invokes.size == 1 &&
            invokes[0].definingClass == RECALL_STRING &&
            invokes[0].name == "equals"
        if (onlyStringEquals) senderRead.name else null
    }.distinct()
    return matches.singleOrNull()
        ?: error("RecalledMessageVault: could not uniquely resolve sender field on $messageType (candidates=$matches)")
}

private fun resolveMessageTextField(messageType: String): String {
    val sendOriginal = RecallSendTextBuilderFingerprint.originalMethod
    val sendCode = sendOriginal.implementation!!.instructions.toList()
    val buildIndex = sendCode.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.returnType == messageType && ref.parameterTypes.isEmpty()
            } == true
    }
    check(buildIndex >= 0) { "RecalledMessageVault: message builder call not found" }
    val textParam = sendOriginal.implementation!!.registerCount - 9
    val buildCall = (sendCode[buildIndex] as ReferenceInstruction).reference as MethodReference
    val builderText = sendCode.take(buildIndex).mapNotNull { insn ->
        if (insn.opcode != Opcode.IPUT_OBJECT || (insn as TwoRegisterInstruction).registerA != textParam) {
            return@mapNotNull null
        }
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { it.definingClass == buildCall.definingClass && it.type == RECALL_STRING }
    }.single().let { "${it.definingClass}->${it.name}:${it.type}" }
    val builderMethod = classDefBy(buildCall.definingClass).methods.single {
        it.name == buildCall.name && it.parameterTypes.isEmpty() && it.returnType == messageType
    }
    val builderCode = builderMethod.implementation!!.instructions.toList()
    return builderCode.indices.mapNotNull { idx ->
        val read = builderCode[idx]
        val write = builderCode.getOrNull(idx + 1) ?: return@mapNotNull null
        if (read.opcode != Opcode.IGET_OBJECT || write.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
        val src = (read as ReferenceInstruction).reference as FieldReference
        if ("${src.definingClass}->${src.name}:${src.type}" != builderText) return@mapNotNull null
        if ((write as TwoRegisterInstruction).registerA != (read as TwoRegisterInstruction).registerA) return@mapNotNull null
        ((write as ReferenceInstruction).reference as FieldReference)
            .takeIf { it.definingClass == messageType && it.type == RECALL_STRING }?.name
    }.single()
}
