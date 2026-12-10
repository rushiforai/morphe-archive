/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CHAT_DIALOG_VIEW = "Lcom/zing/zalo/ui/chat/dialog/ChatDialogView;"

private object ChatDialogDispatchFingerprint : Fingerprint(
    definingClass = CHAT_DIALOG_VIEW,
    parameters = listOf("Landroid/os/Bundle;"),
)

private val DELETE_FOR_ME_MARKER_FIELDS = setOf(
    "str_zcloud_dialog_title_delete_single_msg_for_me",
    "str_zcloud_dialog_title_delete_multi_msgs_for_me",
    "str_dialog_confirm_delete_msg_content",
)

@Suppress("unused")
val instantDeleteEffectPatch = patch(
    name = "Instant delete effect",
    description = "Opt-in toggles in Zaxor Settings to skip the 'Delete for me' confirmation dialog & undo snackbar and play a smooth Thanos dust particle disintegration animation when deleting messages.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.INSTANT_DELETE_EFFECT)

        val dialogClass = mutableClassDefBy(CHAT_DIALOG_VIEW)
        val chatViewCls = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val presenterType = chatViewCls.fields.single { it.name == "H1" }.type
        val presenterFieldOnDialog = dialogClass.fields.single { it.type == presenterType }

        // Structurally identify the 5 delete-for-me confirmation dialog builders on ChatDialogView.
        val deleteBuilders = dialogClass.methods.filter { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference
                    (ref is FieldReference && ref.name in DELETE_FOR_ME_MARKER_FIELDS) ||
                        (ref is StringReference && (ref.string == "popup_single_delete" || ref.string == "popup_multi_delete"))
                } == true &&
                // Exclude delete-conversation dialog (contains str_confirm_delete_dialog_single_conversation_title).
                m.implementation?.instructions?.none { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name ==
                        "str_confirm_delete_dialog_single_conversation_title"
                } == true
        }.map { "${it.definingClass}->${it.name}(Ljava/lang/Object;)${it.returnType}" }.toSet()
        check(deleteBuilders.size == 5) { "Expected 5 delete-for-me dialog builders, found ${deleteBuilders.size}: $deleteBuilders" }

        // Locate ChatDialogView's main Bundle -> Dialog dispatcher (g6 on 26.12.01).
        val dialogDispatch = ChatDialogDispatchFingerprint.matchAll(1..4)
            .map { it.method }
            .single { it.returnType != "V" }
        val dispatchCode = checkNotNull(dialogDispatch.implementation).instructions.toList()
        val callIndices = dispatchCode.indices.filter { idx ->
            (dispatchCode[idx] as? ReferenceInstruction)?.reference?.toString() in deleteBuilders
        }
        check(callIndices.size == deleteBuilders.size) {
            "Expected ${deleteBuilders.size} delete-for-me calls in ${dialogDispatch.name}, found ${callIndices.size}"
        }

        for ((seq, idx) in callIndices.asReversed().withIndex()) {
            val call = dispatchCode[idx] as FiveRegisterInstruction
            val nullInit = dispatchCode[idx - 2]
            check(nullInit.opcode == Opcode.CONST_4 &&
                (nullInit as OneRegisterInstruction).registerA == 6 &&
                (nullInit as NarrowLiteralInstruction).narrowLiteral == 0) {
                "Unexpected scratch register setup before delete-for-me call at $idx"
            }
            check(call.registerC < 16 && call.registerD < 16)
            dialogDispatch.addInstructions(idx, "const/4 v6, 0x0")
            val restoreNull = checkNotNull(dialogDispatch.implementation).instructions[idx]
            dialogDispatch.addInstructionsWithLabels(
                idx,
                """
                    invoke-static {v${call.registerC}, v${call.registerD}}, $INSTANT_DELETE_EFFECT->deleteForMeImmediately(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v6
                    if-eqz v6, :zaxor_restore_del_null_$seq
                    const/4 v6, 0x0
                    return-object v6
                """.trimIndent(),
                ExternalLabel("zaxor_restore_del_null_$seq", restoreNull),
            )
        }

        // Hook chat presenter's delete method (T4: (Object, Z, Z)V) & delete snackbar (U9: (List, Z)V).
        val presenterClass = mutableClassDefBy(presenterType)
        val deleteMethod = presenterClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Z", "Z") &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "csc_msgmenu_delete"
                } == true
        }
        deleteMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $INSTANT_DELETE_EFFECT->captureDeletedMessages(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // Also hook multi-select delete (U4(List, Z)V, "csc_multiselect_delete") so Thanos Dust plays
        // on multi-message delete even when Instant Delete is OFF.
        val multiDeleteMethod = presenterClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z") &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "csc_multiselect_delete"
                } == true
        }
        multiDeleteMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $INSTANT_DELETE_EFFECT->captureDeletedMessages(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val snackbarMethod = presenterClass.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z") &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name ==
                        "str_snackbar_title_undo_deleting_multiple_messages"
                } == true
        }
        check(snackbarMethod.implementation!!.registerCount <= 16)
        snackbarMethod.addInstructions(
            0,
            """
                invoke-static {p2}, $INSTANT_DELETE_EFFECT->filterShowDeleteSnackbar(Z)Z
                move-result p2
            """.trimIndent(),
        )

        bakeStringStub(INSTANT_DELETE_EFFECT, "bakedDialogPresenterField", presenterFieldOnDialog.name)
        bakeStringStub(INSTANT_DELETE_EFFECT, "bakedPresenterDeleteMethod", deleteMethod.name)

        registerHooks(PatchId.INSTANT_DELETE_EFFECT, dialogDispatch, deleteMethod, multiDeleteMethod, snackbarMethod)
        attachZaxorSettings("attachInstantDeleteEffect")
    }
}
