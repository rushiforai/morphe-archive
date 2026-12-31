/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/UnsendSeveralMessagesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Batch unsend multi-message picker on UnsendMessageDialogFragment

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MESSAGE_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val UNSEND_DIALOG = "Lcom/facebook/messaging/deletemessage/ui/UnsendMessageDialogFragment;"
private const val CONFIRM_DIALOG = "Lcom/facebook/messaging/dialog/ConfirmActionDialogFragment;"

@Suppress("unused")
val unsendSeveralMessagesPatch = bytecodePatch(
    name = "Multi-select batch message unsend",
    description = "Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.UNSEND_SEVERAL_MESSAGES)
        val dlgCls = classDefByOrNull(UNSEND_DIALOG)
            ?: throw PatchException("Messenger unsendSeveralMessages: Missing $UNSEND_DIALOG")
        val onCreate = dlgCls.methods.firstOrNull {
            it.name == "onCreate" && it.implementation != null &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("Messenger unsendSeveralMessages: Missing onCreate(Bundle)V")

        // Verify unsend failure callback anchor exists
        var hasUnsendFailure = false
        classDefForEach { cls ->
            if (hasUnsendFailure || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { "UnsendMessageUIController::unsendMessage::onFailure" in it.stringConstants() }) {
                hasUnsendFailure = true
            }
        }
        if (!hasUnsendFailure) {
            throw PatchException("Messenger unsendSeveralMessages: Missing UnsendMessageUIController failure anchor")
        }

        val m = mutableClassDefBy(dlgCls).methods.first { it.hookId() == onCreate.hookId() }
        val code = m.implementation!!.instructions.toList()
        val paramsCtorIdx = code.indexOfFirst { ins ->
            (ins.opcode == Opcode.INVOKE_DIRECT || ins.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.name == "<init>" && ref.definingClass.endsWith("ConfirmActionParams;") &&
                        ref.parameterTypes.count { it.toString() == "Ljava/lang/String;" } >= 5
                } == true
        }
        if (paramsCtorIdx < 0) {
            throw PatchException("Messenger unsendSeveralMessages: Could not locate ConfirmActionParams.<init>")
        }
        val ref = (code[paramsCtorIdx] as ReferenceInstruction).reference as MethodReference
        val regs = code[paramsCtorIdx].invokeRegisters()
        // 3rd String parameter in ConfirmActionParams.<init> (A04 = Neutral button; A06 = Title is 5th!)
        var strSeen = 0
        var slot = 1 // offset +1 for `this`
        var neutralReg = -1
        for (pt in ref.parameterTypes) {
            val s = pt.toString()
            if (s == "Ljava/lang/String;") {
                strSeen++
                if (strSeen == 3) {
                    neutralReg = regs.getOrNull(slot) ?: -1
                    break
                }
            }
            slot += if (s == "J" || s == "D") 2 else 1
        }
        if (neutralReg < 0) {
            throw PatchException("Messenger unsendSeveralMessages: Could not resolve neutral label register")
        }
        m.addInstructions(
            paramsCtorIdx,
            """
                invoke-static/range {v$neutralReg .. v$neutralReg}, $INBOX_CHAT_CLASS->unsendPickMoreLabel(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$neutralReg
            """.trimIndent(),
        )

        // Resolve real unsend controller fields & executor method dynamically from confirm handler ("isCutoverThread")
        val confirmMethod = dlgCls.methods.firstOrNull { cm ->
            !AccessFlags.STATIC.isSet(cm.accessFlags) &&
                cm.parameterTypes.isEmpty() &&
                cm.returnType == "V" &&
                ("isCutoverThread" in cm.stringConstants() || cm.callsUnsendExecutor())
        } ?: throw PatchException("Messenger unsendSeveralMessages: Could not locate UnsendMessageDialogFragment confirm handler")

        val confirmInsns = confirmMethod.implementation!!.instructions.toList()
        val unsendCallIdx = confirmInsns.indexOfFirst { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@indexOfFirst false
            val mRef = (ins as ReferenceInstruction).reference as? MethodReference ?: return@indexOfFirst false
            val pts = mRef.parameterTypes.map { it.toString() }
            mRef.returnType == "V" &&
                pts == listOf("Landroid/content/Context;", FB_USER_SESSION, MESSAGE_TYPE, "Z", "Z")
        }
        if (unsendCallIdx < 0) {
            throw PatchException("Messenger unsendSeveralMessages: Could not locate real MSYS unsend executor call")
        }
        val unsendCallIns = confirmInsns[unsendCallIdx]
        val unsendCall = (unsendCallIns as ReferenceInstruction).reference as MethodReference

        val controllerType = unsendCall.definingClass
        val unsendMethodName = unsendCall.name
        val sessionField = dlgCls.instanceFields.firstOrNull { it.type == FB_USER_SESSION }?.name
            ?: throw PatchException("Messenger unsendSeveralMessages: Missing FbUserSession field")
        val messageField = dlgCls.instanceFields.firstOrNull { it.type == MESSAGE_TYPE }?.name
            ?: throw PatchException("Messenger unsendSeveralMessages: Missing Message field")
        val boolArgReg = unsendCallIns.invokeRegisters().getOrNull(5)
        var boolField: String? = null
        if (boolArgReg != null) {
            for (k in (unsendCallIdx - 1) downTo maxOf(0, unsendCallIdx - 12)) {
                val prev = confirmInsns[k]
                if (prev.opcode == Opcode.IGET_BOOLEAN &&
                    (prev as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.registerA == boolArgReg
                ) {
                    val fRef = (prev as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef != null && fRef.definingClass == UNSEND_DIALOG && fRef.type == "Z") {
                        boolField = fRef.name
                        break
                    }
                }
            }
        }
        if (boolField == null) {
            boolField = dlgCls.instanceFields.singleOrNull { it.type == "Z" }?.name
                ?: throw PatchException("Messenger unsendSeveralMessages: Missing unambiguous boolean flag field")
        }

        var callbackField: String? = null
        var controllerField: String? = null
        for (f in dlgCls.instanceFields) {
            val cbCls = classDefByOrNull(f.type) ?: continue
            val ctrlF = cbCls.instanceFields.firstOrNull { it.type == controllerType }
            if (ctrlF != null) {
                callbackField = f.name
                controllerField = ctrlF.name
                break
            }
        }
        if (callbackField == null || controllerField == null) {
            throw PatchException("Messenger unsendSeveralMessages: Could not resolve callback->controller field path for $controllerType")
        }

        val appOnCreate = ensureMessengerLifecycleHooked()
        if (appOnCreate.localRegisterCount() < 1) {
            throw PatchException("Messenger unsendSeveralMessages: Application.onCreate needs >= 1 local register")
        }
        val packedMeta = "$callbackField|$controllerField|$sessionField|$messageField|$boolField|$unsendMethodName"
        appOnCreate.addInstructions(
            0,
            """
                const-string v0, "$packedMeta"
                invoke-static {v0}, $INBOX_CHAT_CLASS->setUnsendExecutorMeta(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // Hook ConfirmActionDialogFragment neutral-button handler (588/589 DownloadAttachmentDialogFragment, 590+ PaymentsConfirmDialogFragment)
        var neutralHooked = false
        classDefByOrNull(CONFIRM_DIALOG)?.let { confirmCls ->
            val neutralHandler = confirmCls.methods.firstOrNull { cm ->
                !AccessFlags.STATIC.isSet(cm.accessFlags) &&
                    cm.parameterTypes.isEmpty() &&
                    cm.returnType == "V" &&
                    cm.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.INSTANCE_OF &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type?.let { t ->
                                t.endsWith("DownloadAttachmentDialogFragment;") ||
                                    t.endsWith("PaymentsConfirmDialogFragment;")
                            } == true
                    } == true
            }
            if (neutralHandler != null) {
                val mutHandler = mutableClassDefBy(confirmCls).methods.first { it.hookId() == neutralHandler.hookId() }
                mutHandler.addInstruction(
                    0,
                    "invoke-static/range {p0 .. p0}, $INBOX_CHAT_CLASS->onConfirmActionNeutralClicked(Ljava/lang/Object;)V",
                )
                neutralHooked = true
            }
        }
        // 591+: the neutral button calls an empty base method that the unsend dialog does not override.
        if (!neutralHooked) {
            classDefByOrNull(CONFIRM_DIALOG)?.let { confirmCls ->
                val overridden = dlgCls.methods.filter { it.parameterTypes.isEmpty() }.map { it.name }.toSet()
                val empty = confirmCls.methods.singleOrNull { cm ->
                    !AccessFlags.STATIC.isSet(cm.accessFlags) &&
                        cm.parameterTypes.isEmpty() &&
                        cm.returnType == "V" &&
                        cm.name !in overridden &&
                        cm.implementation?.instructions?.singleOrNull()?.opcode == Opcode.RETURN_VOID
                }
                if (empty != null && dlgCls.superclass == CONFIRM_DIALOG) {
                    mutableClassDefBy(confirmCls).methods.first { it.hookId() == empty.hookId() }.addInstruction(
                        0,
                        "invoke-static/range {p0 .. p0}, $INBOX_CHAT_CLASS->onConfirmActionNeutralClicked(Ljava/lang/Object;)V",
                    )
                    neutralHooked = true
                }
            }
        }
        if (!neutralHooked) {
            throw PatchException("Messenger unsendSeveralMessages: ConfirmActionDialogFragment neutral click handler not found")
        }
    }
}

/**
 * Structural anchor for the unsend confirm handler. Meta removed the "isCutoverThread" string in 590.0.0.61.199,
 * so the handler is also recognised by its call to the MSYS unsend executor (Context, FbUserSession, Message, Z, Z) -> V.
 */
private fun com.android.tools.smali.dexlib2.iface.Method.callsUnsendExecutor(): Boolean =
    implementation?.instructions?.any { ins ->
        if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: return@any false
        ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } ==
            listOf("Landroid/content/Context;", FB_USER_SESSION, MESSAGE_TYPE, "Z", "Z")
    } == true
