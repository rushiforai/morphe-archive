/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private object SendGuardActionFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("currentChat"),
        string("qm_send_from_chatbar"),
    ),
)

private object ChatViewActivityResultFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
)

private fun methodParamSlots(isStatic: Boolean, paramTypes: List<CharSequence>): Int =
    (if (isStatic) 0 else 1) + paramTypes.sumOf {
        val s = it.toString()
        if (s == "J" || s == "D") 2 else 1
    }

internal val confirmSendGuardPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CONFIRM_SEND_GUARD, selfReportedHook = true)
        check(SendGuardActionFingerprint.matchAll(1..1).size == 1)
        val sendMethod = SendGuardActionFingerprint.method
        val presenterType = sendMethod.definingClass
        val presenterCls = mutableClassDefBy(presenterType)

        // 1. Structurally resolve conversation ID getter (reads Conversation.b) on ChatPresenter.
        val convIdGetter = presenterCls.methods.single { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                            ref.definingClass == "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;" && ref.name == "b"
                        } == true
                } == true &&
                m.implementation?.instructions?.none { ins ->
                    (ins as? ReferenceInstruction)?.reference?.toString()?.contains("substring") == true
                } == true
        }

        // 2. Resolve ChatView.v8() (input text getter) and presenter's view field structurally.
        val sendInsns = sendMethod.implementation!!.instructions.toList()
        val composerCallIdx = sendInsns.indices.first { idx ->
            val ins = sendInsns[idx]
            (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/zing/zalo/ui/chat/ChatView;" &&
                        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
                } == true
        }
        val composerTextGetter = (sendInsns[composerCallIdx] as ReferenceInstruction).reference as MethodReference
        val presenterTypes = setOfNotNull(presenterCls.type, presenterCls.superclass)
        val viewField = sendInsns.take(composerCallIdx).reversed().mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf { ref ->
                ref.definingClass in presenterTypes &&
                    ref.type.startsWith("L") &&
                    !ref.type.startsWith("Ljava/") &&
                    !ref.type.startsWith("Landroid/")
            }
        }.first()

        // 3. Structurally resolve File (1026), Gallery (1027), and Camera (1029) send handlers on ChatPresenter
        //    from ChatView.onActivityResult(I, I, Intent).
        check(ChatViewActivityResultFingerprint.matchAll(1..1).size == 1)
        val actInsns = ChatViewActivityResultFingerprint.method.implementation!!.instructions.toList()
        fun findPresenterCallAfterCase(caseCode: Int, paramPredicate: (List<String>) -> Boolean): MethodReference {
            val idx = actInsns.indexOfFirst {
                it is NarrowLiteralInstruction && it.narrowLiteral == caseCode
            }
            check(idx >= 0) { "ChatView.onActivityResult missing requestCode $caseCode" }
            val end = minOf(actInsns.size, idx + 25)
            return actInsns.subList(idx, end).mapNotNull { ins ->
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
                val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: return@mapNotNull null
                val p = ref.parameterTypes.map(CharSequence::toString)
                if (ref.definingClass == presenterType && ref.returnType == "V" && paramPredicate(p)) ref else null
            }.first()
        }
        val fileSendRef = findPresenterCallAfterCase(1026) { p ->
            p.size == 1 && p[0].startsWith("L")
        }
        val gallerySendRef = findPresenterCallAfterCase(1027) { p ->
            p == listOf("Ljava/util/ArrayList;", "Z")
        }
        val cameraSendRef = findPresenterCallAfterCase(1029) { p ->
            p.size == 3 && p[0] == "Z" && p[1].startsWith("L") && p[2] == "I"
        }
        val chatViewPresenterField = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;").fields.single {
            it.type == presenterType
        }

        val fileSendMethod = presenterCls.methods.single {
            it.name == fileSendRef.name && it.parameterTypes == fileSendRef.parameterTypes && it.returnType == "V"
        }
        val gallerySendMethod = presenterCls.methods.single {
            it.name == gallerySendRef.name && it.parameterTypes == gallerySendRef.parameterTypes && it.returnType == "V"
        }
        val cameraSendMethod = presenterCls.methods.single {
            it.name == cameraSendRef.name && it.parameterTypes == cameraSendRef.parameterTypes && it.returnType == "V"
        }

        // 4. Structurally resolve Lnr4 (Chat send engine) from ChatPresenter fields by finding the field whose class
        //    holds VoiceBoardView.getDuration()I voice-send method (Ljava/lang/String;)V and MediaItem list-send (List, I, I)V.
        val nr4Type = presenterCls.fields.mapNotNull { f ->
            if (!f.type.startsWith("L") || f.type.startsWith("Ljava/") || f.type.startsWith("Landroid/") || f.type.startsWith("Lcom/zing/")) {
                return@mapNotNull null
            }
            val cls = classDefByOrNull(f.type) ?: return@mapNotNull null
            val hasVoice = cls.methods.any { m ->
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    m.implementation?.instructions?.any { ins ->
                        (ins as? ReferenceInstruction)?.reference?.toString() ==
                            "Lcom/zing/zalo/uicontrol/voice/VoiceBoardView;->getDuration()I"
                    } == true
            }
            if (hasVoice) f.type else null
        }.distinct().single()
        val nr4Cls = mutableClassDefBy(nr4Type)

        val voiceSendMethod = nr4Cls.methods.single { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                m.implementation?.instructions?.any { ins ->
                    (ins as? ReferenceInstruction)?.reference?.toString() ==
                        "Lcom/zing/zalo/uicontrol/voice/VoiceBoardView;->getDuration()I"
                } == true
        }
        val quickMediaSendMethod = nr4Cls.methods.single { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "I", "I") &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CHECK_CAST &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type ==
                        "Lcom/zing/zalo/data/mediapicker/model/MediaItem;"
                } == true
        }
        // Resolve the Ldy3 session field on Lnr4 (read before checking Conversation.b).
        val nr4SessionField = nr4Cls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val convIdx = insns.indexOfFirst { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;" && it.name == "b"
                    } == true
            }
            if (convIdx <= 0) return@firstNotNullOfOrNull null
            insns.take(convIdx).reversed().firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                    it.definingClass == nr4Type && it.type == "Ljava/lang/Object;"
                }?.name
            }
        } ?: "i"

        bakeStringStub(CONFIRM_SEND_GUARD, "bakedSendMethodName", sendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedConvIdMethodName", convIdGetter.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedViewFieldName", viewField.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedComposerTextMethod", composerTextGetter.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedFileSendMethodName", fileSendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedGallerySendMethodName", gallerySendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedCameraSendMethodName", cameraSendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedVoiceSendMethodName", voiceSendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedQuickMediaSendMethodName", quickMediaSendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedNr4SessionFieldName", nr4SessionField)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedChatPresenterFieldName", chatViewPresenterField.name)

        // 5. Inject entry guards with explicit free-local-register checks.
        fun guardEntry(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            lastParam: String,
            helperSig: String,
            labelName: String,
        ) {
            val impl = checkNotNull(method.implementation)
            val paramSlots = methodParamSlots(AccessFlags.STATIC.isSet(method.accessFlags), method.parameterTypes)
            check(impl.registerCount - paramSlots >= 1) {
                "ConfirmSendGuard target ${method.definingClass}->${method.name} lacks free local register v0"
            }
            val first = impl.instructions.first()
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. $lastParam}, $CONFIRM_SEND_GUARD->$helperSig
                    move-result v0
                    if-eqz v0, :$labelName
                    return-void
                """.trimIndent(),
                ExternalLabel(labelName, first),
            )
            registerTouched(PatchId.CONFIRM_SEND_GUARD, method)
        }

        guardEntry(sendMethod, "p0", "interceptSend(Ljava/lang/Object;)Z", "zaxor_send_guard_allow")
        guardEntry(fileSendMethod, "p1", "interceptFileSend(Ljava/lang/Object;Ljava/lang/Object;)Z", "zaxor_file_guard_allow")
        guardEntry(gallerySendMethod, "p2", "interceptGallerySend(Ljava/lang/Object;Ljava/util/ArrayList;Z)Z", "zaxor_gallery_guard_allow")
        guardEntry(cameraSendMethod, "p3", "interceptCameraSend(Ljava/lang/Object;ZLjava/lang/Object;I)Z", "zaxor_camera_guard_allow")
        // Both the present and absent voice board paths converge before the metadata write.
        // Leave the legacy guard usable when a host build lacks this optional shape.
        val voiceBody = checkNotNull(voiceSendMethod.implementation).instructions.toList()
        val metadata = voiceBody.indices.singleOrNull { index ->
            val field = (voiceBody[index] as? ReferenceInstruction)?.reference as? FieldReference
            val setter = (voiceBody.getOrNull(index + 1) as? ReferenceInstruction)?.reference as? MethodReference
            voiceBody[index].opcode == Opcode.IPUT && field?.type == "I" &&
                voiceBody.getOrNull(index + 1)?.opcode == Opcode.INVOKE_VIRTUAL && setter != null &&
                setter.definingClass == field.definingClass && setter.returnType == "V" &&
                setter.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
        }
        if (metadata != null) {
            val store = voiceBody[metadata] as TwoRegisterInstruction
            val call = voiceBody[metadata + 1] as FiveRegisterInstruction
            val duration = store.registerA
            val samples = call.registerD
            if (call.registerCount == 2 && store.registerB == call.registerC && duration != samples &&
                duration != call.registerC && samples != call.registerC) {
                voiceSendMethod.addInstructions(metadata, """
                    invoke-static {v$duration}, $CONFIRM_SEND_GUARD->editedDuration(I)I
                    move-result v$duration
                    invoke-static {v$samples}, $CONFIRM_SEND_GUARD->editedWaveform(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$samples
                """.trimIndent())
                bakeStringStub(CONFIRM_SEND_GUARD, "voiceEditBinding", "ready")
            }
        }
        guardEntry(voiceSendMethod, "p1", "interceptVoiceSend(Ljava/lang/Object;Ljava/lang/String;)Z", "zaxor_voice_guard_allow")
        guardEntry(quickMediaSendMethod, "p3", "interceptQuickMediaSend(Ljava/lang/Object;Ljava/util/List;II)Z", "zaxor_qmedia_guard_allow")

        installSharedConversationMenuHook(PatchId.CONFIRM_SEND_GUARD)
        enableConversationMenuContributor("isSendGuardPatchApplied")
        registerChatInfoRowFeature(PatchId.CONFIRM_SEND_GUARD, CONFIRM_SEND_GUARD)
        attachZaxorSettings("attachConfirmSendGuard")
    }
}
