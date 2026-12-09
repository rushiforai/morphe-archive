// SeenAckFingerprint & piggybacked delivery-ACK seen clamp adapted from Nezumi-2711/morphe-patches (GPL-3.0).
package io.github.segfawlt.zalo.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"
private const val UI_CLASS = "Lcom/zing/zalo/patch/ZaloTweaksUI;"
private const val REQUEST_PACKET_CLASS = "Lcom/zing/zalocore/connection/socket/RequestPacket;"

private val sendSeenToServerFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        string("sendSeenToServer(). From group: "),
    ),
)

private val seenAckFingerprint = Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("seen"),
        string("data"),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET_CLASS, name = "g"),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET_CLASS, name = "h"),
    ),
)

private val mainTabCreateMenuFingerprint = Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    parameters = listOf("Lcom/zing/zalo/zview/actionbar/ActionBarMenu;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/zing/zalo/zview/actionbar/ActionBarMenu;",
            name = "k",
        ),
    ),
)

private val touchListViewDispatchDrawFingerprint = Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/widget/recyclerview/TouchListView;",
    name = "dispatchDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
)

private val reactionSeenSendFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/LinkedList;", "Z"),
    filters = listOf(
        literal(1789),
        literal(1788),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET_CLASS, name = "g"),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET_CLASS, name = "h"),
    ),
)

@Suppress("unused")
val hideSeenStatusPatch = patch(
    name = "Hide my Seen status",
    description = "Hides your outgoing 'Đã xem' status while still showing others', with a quick toggle in the main chat top bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        if (sendSeenToServerFingerprint.matchAll(1..1).size != 1 ||
            seenAckFingerprint.matchAll(1..1).size != 1 ||
            mainTabCreateMenuFingerprint.matchAll(1..1).size != 1 ||
            touchListViewDispatchDrawFingerprint.matchAll(1..1).size != 1 ||
            reactionSeenSendFingerprint.matchAll(1..1).size != 1
        ) {
            throw PatchException("Expected unique Seen status fingerprint matches")
        }

        val xbnClass = sendSeenToServerFingerprint.classDef
        val dOriginal = xbnClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameters.size == 1 &&
                m.parameters[0].type != "Ljava/util/ArrayList;" &&
                (m.accessFlags and (AccessFlags.SYNCHRONIZED.value or AccessFlags.DECLARED_SYNCHRONIZED.value)) != 0
        }
        val pcType = dOriginal.parameters[0].type

        // Gate 0a: xbn.a(String) — keep pending status untouched when Hide my Seen is ON.
        val aMethod = xbnClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Ljava/lang/String;")
        }
        if ((aMethod.implementation?.registerCount ?: 0) < 3) {
            throw PatchException("Insufficient registers in ${xbnClass.type}->${aMethod.name}")
        }
        aMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v0
                if-eqz v0, :tweaks_xbn_a
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_xbn_a", aMethod.getInstruction(0)),
        )

        // Gate 0b: xbn.h(msg, String) — keep pending status untouched when Hide my Seen is ON.
        val hMethod = xbnClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameters.size == 2 &&
                m.parameters[1].type == "Ljava/lang/String;" &&
                m.parameters[0].type != "J"
        }
        val msgType = hMethod.parameters[0].type
        if ((hMethod.implementation?.registerCount ?: 0) < 4) {
            throw PatchException("Insufficient registers in ${xbnClass.type}->${hMethod.name}")
        }
        hMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v0
                if-eqz v0, :tweaks_xbn_h
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_xbn_h", hMethod.getInstruction(0)),
        )

        // Resolve event-bus dispatcher & seen-state event wrapper class dynamically from xbn bytecode.
        val aInsns = aMethod.implementation!!.instructions.toList()
        val busMatches = (1 until aInsns.size).filter { i ->
            val prev = aInsns[i - 1]
            val cur = aInsns[i]
            if (prev.opcode != Opcode.INVOKE_DIRECT || cur.opcode != Opcode.INVOKE_STATIC) return@filter false
            val prevRef = (prev as ReferenceInstruction).reference as? MethodReference ?: return@filter false
            val curRef = (cur as ReferenceInstruction).reference as? MethodReference ?: return@filter false
            prevRef.name == "<init>" &&
                prevRef.parameterTypes.map(Any::toString) == listOf(xbnClass.type, pcType, "I") &&
                curRef.returnType == "V" &&
                curRef.parameterTypes.size == 1
        }
        if (busMatches.size != 1) {
            throw PatchException("Expected 1 event-bus emit in ${xbnClass.type}->${aMethod.name}, found ${busMatches.size}")
        }
        val eventBusRef = (aInsns[busMatches.single()] as ReferenceInstruction).reference as MethodReference
        val eventBusClass = eventBusRef.definingClass
        val eventBusMethod = eventBusRef.name
        val eventBusParamType = eventBusRef.parameterTypes[0].toString()

        val persistMethod = xbnClass.methods.singleOrNull { m ->
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as? StringReference)?.string == "lastCientMsgIdSeen"
            } == true
        } ?: throw PatchException("Missing lastCientMsgIdSeen persistence method on ${xbnClass.type}")
        val savePcRefs = persistMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter { it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(pcType) }
            .distinct()
        if (savePcRefs.size != 1) {
            throw PatchException("Expected 1 save($pcType)V call in ${xbnClass.type}->${persistMethod.name}, found $savePcRefs")
        }
        val savePcMethodRef = savePcRefs.single()

        val vbnCandidates = mutableListOf<String>()
        classDefForEach { cd ->
            if (cd.superclass != eventBusParamType && eventBusParamType !in cd.interfaces) return@classDefForEach
            val hasCtor = cd.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.map(Any::toString) == listOf(pcType, "I")
            }
            if (!hasCtor) return@classDefForEach
            val callsSave = cd.methods.any { m ->
                m.name != "<init>" &&
                    m.returnType == "V" &&
                    m.parameters.isEmpty() &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.INVOKE_VIRTUAL &&
                            (insn as ReferenceInstruction).reference == savePcMethodRef
                    } == true
            }
            if (callsSave) vbnCandidates += cd.type
        }
        if (vbnCandidates.size != 1) {
            throw PatchException("Expected 1 seen-state event wrapper class, found $vbnCandidates")
        }
        val vbnType = vbnCandidates.single()

        // Gate 0c: TouchListView.dispatchDraw(Canvas) — guard msg.setStatus(4), pc->status=1, and fallback seen-sender while hidden
        // so group messages aren't prematurely marked status=4 and can still send Seen upon re-open.
        val tlvMethod = touchListViewDispatchDrawFingerprint.method
        val tlvInsns = tlvMethod.implementation!!.instructions.toList()
        val tlvOffsets = IntArray(tlvInsns.size)
        var cursor = 0
        for (i in tlvInsns.indices) {
            tlvOffsets[i] = cursor
            cursor += tlvInsns[i].codeUnits
        }
        val igetMatches = (0..tlvInsns.size - 5).filter { i ->
            val insn = tlvInsns[i]
            val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
            val iputRef = (tlvInsns[i + 3] as? ReferenceInstruction)?.reference as? FieldReference
            insn.opcode == Opcode.IGET &&
                fieldRef?.definingClass == pcType &&
                fieldRef.type == "I" &&
                tlvInsns[i + 2].opcode == Opcode.IF_NE &&
                tlvInsns[i + 3].opcode == Opcode.IPUT &&
                iputRef == fieldRef &&
                tlvInsns[i + 4].opcode == Opcode.NEW_INSTANCE
        }
        if (igetMatches.size != 1) {
            throw PatchException("Expected 1 $pcType status check in TouchListView.dispatchDraw, found ${igetMatches.size}")
        }
        val igetIdx = igetMatches.single()
        val pcStatusField = ((tlvInsns[igetIdx] as ReferenceInstruction).reference as FieldReference).name
        val ifNeInsn = tlvInsns[igetIdx + 2] as OffsetInstruction
        val targetOffset = tlvOffsets[igetIdx + 2] + ifNeInsn.codeOffset
        val skipTargetIdx = tlvOffsets.indexOf(targetOffset)
        if (skipTargetIdx < 0) {
            throw PatchException("Unable to resolve TouchListView.dispatchDraw skip target offset $targetOffset")
        }
        val skipTargetInsn = tlvMethod.getInstruction(skipTargetIdx)
        val statusReg = (tlvInsns[igetIdx] as TwoRegisterInstruction).registerA
        if (statusReg !in 0..15) {
            throw PatchException("Unexpected statusReg v$statusReg in TouchListView.dispatchDraw")
        }
        val a7Matches = (3 until igetIdx).filter { i ->
            val insn = tlvInsns[i]
            val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                mRef?.definingClass == msgType &&
                mRef.parameterTypes.map { it.toString() } == listOf("I") &&
                mRef.returnType == "V" &&
                tlvInsns[i - 1].opcode == Opcode.IF_EQ &&
                tlvInsns[i - 2].opcode == Opcode.MOVE_RESULT
        }
        if (a7Matches.size != 1) {
            throw PatchException("Expected 1 $msgType status setter(I)V call in TouchListView.dispatchDraw, found ${a7Matches.size}")
        }
        val a7Idx = a7Matches.single()
        val a7ScratchReg = (tlvInsns[a7Idx - 2] as OneRegisterInstruction).registerA
        if (a7ScratchReg !in 0..15) {
            throw PatchException("Unexpected a7ScratchReg v$a7ScratchReg in TouchListView.dispatchDraw")
        }
        val yx3Type = ((tlvInsns[igetIdx + 4] as ReferenceInstruction).reference as TypeReference).type
        val secondNewMatches = ((igetIdx + 5) until skipTargetIdx).filter { i ->
            val insn = tlvInsns[i]
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as ReferenceInstruction).reference as? TypeReference)?.type == yx3Type
        }
        if (secondNewMatches.size != 1) {
            throw PatchException("Expected 1 fallback $yx3Type in TouchListView.dispatchDraw, found ${secondNewMatches.size}")
        }
        val secondNewIdx = secondNewMatches.single()
        val secondNewReg = (tlvInsns[secondNewIdx] as OneRegisterInstruction).registerA
        if (secondNewReg !in 0..15) {
            throw PatchException("Unexpected secondNewReg v$secondNewReg in TouchListView.dispatchDraw")
        }
        tlvMethod.addInstructionsWithLabels(
            secondNewIdx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v$secondNewReg
                if-nez v$secondNewReg, :tweaks_tlv_skip_2
            """.trimIndent(),
            ExternalLabel("tweaks_tlv_skip_2", skipTargetInsn),
        )
        tlvMethod.addInstructionsWithLabels(
            igetIdx + 3,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v$statusReg
                if-nez v$statusReg, :tweaks_tlv_skip_1
            """.trimIndent(),
            ExternalLabel("tweaks_tlv_skip_1", skipTargetInsn),
        )
        tlvMethod.addInstructionsWithLabels(
            a7Idx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v$a7ScratchReg
                if-nez v$a7ScratchReg, :tweaks_tlv_skip_0
            """.trimIndent(),
            ExternalLabel("tweaks_tlv_skip_0", skipTargetInsn),
        )

        // Gate 1: xbn.d(pc) — return BEFORE monitor-enter p0 and persist status = 3 (pending) so re-open works later.
        val firstFree = dOriginal.implementation!!.registerCount
        val (dMethod, added) = dOriginal.addFreeRegisters(2)
        val pcReg = "v${firstFree - 1}"
        val r0 = "v$firstFree"
        val r1 = "v${firstFree + 1}"
        dMethod.addInstructionsWithLabels(
            added,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result $r0
                if-eqz $r0, :tweaks_send_seen_d
                if-eqz $pcReg, :tweaks_ret_d
                const/4 $r0, 0x3
                iput $r0, $pcReg, $pcType->$pcStatusField:I
                new-instance $r0, $vbnType
                const/4 $r1, 0x0
                invoke-direct {$r0, $pcReg, $r1}, $vbnType-><init>(${pcType}I)V
                invoke-static {$r0}, $eventBusClass->$eventBusMethod($eventBusParamType)V
                :tweaks_ret_d
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_send_seen_d", dMethod.getInstruction(added)),
        )

        // Gate 2: xbn.i(ArrayList, boolean) — catch any batch already queued before toggle-on; keep status = 3 (pending).
        val iMethod = sendSeenToServerFingerprint.method
        iMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v0
                if-eqz v0, :tweaks_send_seen_i
                if-eqz p1, :tweaks_ret_i
                invoke-virtual {p1}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                move-result-object v0
                :tweaks_seen_i_loop
                invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
                move-result v1
                if-eqz v1, :tweaks_ret_i
                invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $pcType
                if-eqz v1, :tweaks_seen_i_loop
                const/4 v2, 0x3
                iput v2, v1, $pcType->$pcStatusField:I
                new-instance v2, $vbnType
                const/4 v3, 0x0
                invoke-direct {v2, v1, v3}, $vbnType-><init>(${pcType}I)V
                invoke-static {v2}, $eventBusClass->$eventBusMethod($eventBusParamType)V
                goto :tweaks_seen_i_loop
                :tweaks_ret_i
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_send_seen_i", iMethod.getInstruction(0)),
        )

        // Hook 3: attach quick eye toggle to MainTabView ActionBarMenu.
        val kIndex = mainTabCreateMenuFingerprint.instructionMatches.first().index
        mainTabCreateMenuFingerprint.method.addInstruction(
            kIndex + 1,
            "invoke-static {p1}, $UI_CLASS->attachSeenQuickToggle(Landroid/widget/LinearLayout;)V",
        )

        // Gate 4: SeenAckFingerprint (Lkqv;->e) — short-circuit direct seen ACKs (0x6b/0xcb)
        // with empty-JSON callback and clamp piggybacked seen flags on delivery ACKs.
        val seenAck = seenAckFingerprint.method
        if (seenAck.parameters.size != 5 ||
            seenAck.parameters.take(4).map { it.type } != listOf("Ljava/util/List;", "Z", "I", "I") ||
            (seenAck.implementation?.registerCount ?: 0) < 8
        ) {
            throw PatchException("Unexpected SeenAck signature in ${seenAck.definingClass}->${seenAck.name}")
        }
        val callbackType = seenAck.parameters.last().type
        val callback = mutableClassDefBy(callbackType).methods.single { m ->
            m.parameterTypes == listOf("Ljava/lang/Object;") &&
                m.returnType == "V" &&
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0
        }
        seenAck.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :tweaks_keep_ack
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v0
                if-eqz v0, :tweaks_keep_ack
                const/16 v0, 0x6b
                if-eq p3, v0, :tweaks_finish_seen
                const/16 v0, 0xcb
                if-ne p3, v0, :tweaks_delivery_ack
                :tweaks_finish_seen
                if-eqz p5, :tweaks_seen_done
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                invoke-virtual {p5, v0}, $callbackType->${callback.name}(Ljava/lang/Object;)V
                :tweaks_seen_done
                return-void
                :tweaks_delivery_ack
                const/16 p2, 0x0
            """.trimIndent(),
            ExternalLabel("tweaks_keep_ack", seenAck.getInstruction(0)),
        )

        // Gate 5: SendSeenReactionWorker socket emit (Lg1v;->H2, cmds 1788/1789).
        val reactionMethod = reactionSeenSendFingerprint.method
        if ((reactionMethod.implementation?.registerCount ?: 0) < 4) {
            throw PatchException("Insufficient registers in ${reactionMethod.definingClass}->${reactionMethod.name}")
        }
        reactionMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideMySeen()Z
                move-result v0
                if-eqz v0, :tweaks_reaction_seen
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_reaction_seen", reactionMethod.getInstruction(0)),
        )
    }
}
