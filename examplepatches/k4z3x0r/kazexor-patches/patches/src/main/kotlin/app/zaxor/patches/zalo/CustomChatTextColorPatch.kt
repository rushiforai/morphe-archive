/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val CHAT_ROW_HAS_CAPTION = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowHasCaption;"
private const val CORE_UTILITY = "Lcom/zing/zalocore/CoreUtility;"

private object ChatRowHasCaptionDrawFingerprint : Fingerprint(
    definingClass = CHAT_ROW_HAS_CAPTION,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/Layout;",
            name = "draw",
            parameters = listOf("Landroid/graphics/Canvas;"),
        ),
    ),
)

private object ChatRowTimeTextAnchorFingerprint : Fingerprint(
    definingClass = CHAT_ROW,
    name = "getCurrentTimeText",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object ChatRowBubbleDrawFingerprint : Fingerprint(
    definingClass = CHAT_ROW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/graphics/Canvas;", "I", "I", "I", "I"),
    filters = listOf(
        methodCall(
            definingClass = CHAT_ROW,
            name = "getBubbleBackgroundType",
        ),
    ),
)

internal val chatBubbleRendererPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    extendWith(ZALO_EXTENSION_FILE)

    execute {
        check(ChatRowTimeTextAnchorFingerprint.matchAll(1..1).size == 1)
        check(ChatRowBubbleDrawFingerprint.matchAll(1..1).size == 1)

        // Dynamically locate ChatRow's message field and its outgoing-sender check against CoreUtility.
        val timeTextInsns = ChatRowTimeTextAnchorFingerprint.method.implementation!!.instructions.toList()
        val candidateMsgFields = timeTextInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == CHAT_ROW && it.type.startsWith("L") && !it.type.startsWith("Ljava/") && !it.type.startsWith("Landroid/") }
            .distinctBy { it.name to it.type }

        data class SenderBinding(
            val msgFieldName: String,
            val senderFieldName: String,
            val currentUidClass: String,
            val currentUidFieldName: String,
        )

        val bindings = candidateMsgFields.mapNotNull { msgField ->
            val msgClass = mutableClassDefBy(msgField.type)
            val isMeMethods = msgClass.methods.filter { m ->
                m.parameterTypes.isEmpty() &&
                    m.returnType == "Z" &&
                    m.implementation != null &&
                    m.implementation!!.instructions.count() <= 14
            }.mapNotNull { m ->
                val insns = m.implementation!!.instructions.toList()
                val uidRead = insns
                    .filter { it.opcode == Opcode.SGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .singleOrNull { it.definingClass == CORE_UTILITY && it.type == "Ljava/lang/String;" }
                    ?: return@mapNotNull null
                val senderRead = insns
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .singleOrNull { it.definingClass == msgField.type && it.type == "Ljava/lang/String;" }
                    ?: return@mapNotNull null
                val invokes = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                val onlyStringEquals = invokes.size == 1 &&
                    invokes[0].definingClass == "Ljava/lang/String;" &&
                    invokes[0].name == "equals"
                if (!onlyStringEquals) return@mapNotNull null
                SenderBinding(
                    msgFieldName = msgField.name,
                    senderFieldName = senderRead.name,
                    currentUidClass = uidRead.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'),
                    currentUidFieldName = uidRead.name,
                )
            }
            isMeMethods.singleOrNull()
        }
        val binding = bindings.single()

        // Dynamically locate ChatRow's bubble drawable class and its fill color fields via Paint.setColor(I).
        val bubbleMethod = ChatRowBubbleDrawFingerprint.method
        val bubbleImpl = bubbleMethod.implementation!!
        val bubbleInsns = bubbleImpl.instructions.toList()
        val bubbleDrawIdx = bubbleInsns.indices.single { idx ->
            val ins = bubbleInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ref != null &&
                ref.name == "draw" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;") &&
                !ref.definingClass.startsWith("Landroid/") &&
                !ref.definingClass.startsWith("Ljava/")
        }
        val bubbleDrawCall = bubbleInsns[bubbleDrawIdx] as FiveRegisterInstruction
        val bubbleDrawRef = (bubbleInsns[bubbleDrawIdx] as ReferenceInstruction).reference as MethodReference
        val bubbleThisReg = bubbleImpl.registerCount - 6
        val bubbleObjReg = bubbleDrawCall.registerC
        val bubbleCanvasReg = bubbleDrawCall.registerD
        check(bubbleThisReg in 0..15 && bubbleObjReg in 0..15 && bubbleCanvasReg in 0..15) {
            "Unexpected registers in ChatRow bubble draw: this=v$bubbleThisReg bubble=v$bubbleObjReg canvas=v$bubbleCanvasReg"
        }
        check(bubbleDrawCall.registerCount == 2 && bubbleCanvasReg == bubbleThisReg + 1 && bubbleObjReg != bubbleThisReg)
        assertRegistersNotWritten(
            bubbleInsns.take(bubbleDrawIdx), intArrayOf(bubbleThisReg, bubbleCanvasReg), "Zalo bubble draw",
        )

        val bubbleClassDef = mutableClassDefBy(bubbleDrawRef.definingClass)
        val bubbleClassDrawInsns = bubbleClassDef.methods.single { m ->
            m.name == "draw" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;")
        }.implementation!!.instructions.toList()

        val fillFields = mutableListOf<String>()
        var inFillStyle = false
        for (idx in bubbleClassDrawInsns.indices) {
            val ins = bubbleClassDrawInsns[idx]
            if (ins.opcode == Opcode.SGET_OBJECT) {
                val styleRef = (ins as ReferenceInstruction).reference as? FieldReference
                if (styleRef?.definingClass == "Landroid/graphics/Paint\$Style;") {
                    if (styleRef.name == "FILL") {
                        inFillStyle = true
                    } else if (styleRef.name == "STROKE") {
                        inFillStyle = false
                        if (fillFields.isNotEmpty()) break
                    }
                }
                continue
            }
            if (!inFillStyle) continue
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ins.opcode != Opcode.INVOKE_VIRTUAL ||
                ref.definingClass != "Landroid/graphics/Paint;" ||
                ref.name != "setColor" ||
                ref.parameterTypes.map { it.toString() } != listOf("I")
            ) {
                continue
            }
            val colorReg = (ins as FiveRegisterInstruction).registerD
            val fieldName = (idx - 1 downTo maxOf(0, idx - 4)).firstNotNullOfOrNull { back ->
                val prev = bubbleClassDrawInsns[back]
                if (prev.opcode == Opcode.IGET && (prev as TwoRegisterInstruction).registerA == colorReg) {
                    val fRef = (prev as ReferenceInstruction).reference as? FieldReference
                    if (fRef != null && fRef.definingClass == bubbleDrawRef.definingClass && fRef.type == "I") {
                        fRef.name
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
            if (fieldName != null && fieldName !in fillFields) {
                fillFields += fieldName
            }
        }
        check(fillFields.isNotEmpty()) { "Could not resolve bubble fill color field on ${bubbleDrawRef.definingClass}" }

        bakeStringStub(CHAT_TEXT_COLOR, "bakedMsgField", binding.msgFieldName)
        bakeStringStub(CHAT_TEXT_COLOR, "bakedSenderField", binding.senderFieldName)
        bakeStringStub(CHAT_TEXT_COLOR, "bakedCurrentUidClass", binding.currentUidClass)
        bakeStringStub(CHAT_TEXT_COLOR, "bakedCurrentUidField", binding.currentUidFieldName)
        bakeStringStub(
            CHAT_TEXT_COLOR,
            "bakedBubbleClass",
            bubbleDrawRef.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        bakeStringStub(CHAT_TEXT_COLOR, "bakedBubbleFillField", fillFields[0])
        bakeStringStub(CHAT_TEXT_COLOR, "bakedBubbleTopFillField", fillFields.getOrElse(1) { "" })

        bubbleMethod.replaceInstruction(
            bubbleDrawIdx,
            "invoke-static {v$bubbleThisReg, v$bubbleObjReg, v$bubbleCanvasReg}, $CHAT_TEXT_COLOR->drawInstalledBubble(Landroid/view/View;Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V",
        )
    }
}

internal val customChatTextColorPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    dependsOn(chatBubbleRendererPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CUSTOM_CHAT_TEXT_COLOR)
        check(ChatRowHasCaptionDrawFingerprint.matchAll(1..1).size == 1)
        val drawMethod = ChatRowHasCaptionDrawFingerprint.method
        val drawImpl = drawMethod.implementation!!
        val drawInsns = drawImpl.instructions.toList()

        val drawIdx = drawInsns.indices.single { idx ->
            val ins = drawInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ref != null &&
                ref.definingClass == "Landroid/text/Layout;" &&
                ref.name == "draw" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;")
        }
        val drawCall = drawInsns[drawIdx] as FiveRegisterInstruction
        val thisReg = drawImpl.registerCount - 2
        val layoutReg = drawCall.registerC
        val canvasReg = drawCall.registerD
        check(thisReg in 0..15 && layoutReg in 0..15 && canvasReg in 0..15)
        check(drawCall.registerCount == 2 && canvasReg == thisReg + 1 && layoutReg != thisReg)
        assertRegistersNotWritten(drawInsns.take(drawIdx), intArrayOf(thisReg, canvasReg), "Zalo caption draw")

        val dimmedFieldName = (drawIdx - 1 downTo 0).asSequence()
            .filter { drawInsns[it].opcode == Opcode.IGET_BOOLEAN }
            .mapNotNull { (drawInsns[it] as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.definingClass == CHAT_ROW_HAS_CAPTION && it.type == "Z" }
            .name
        bakeStringStub(CHAT_TEXT_COLOR, "bakedDimmedField", dimmedFieldName)
        bakeStringStub(CHAT_TEXT_COLOR, "bakedCustomStyles", "enabled")
        drawMethod.replaceInstruction(
            drawIdx,
            "invoke-static {v$thisReg, v$layoutReg, v$canvasReg}, $CHAT_TEXT_COLOR->drawLayout(Landroid/view/View;Landroid/text/Layout;Landroid/graphics/Canvas;)V",
        )

        // Only text rows override the inherited getters. Keep native media measurement untouched.
        val text = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRowText;")
        val caption = mutableClassDefBy(CHAT_ROW_HAS_CAPTION)
        val base = mutableClassDefBy(CHAT_ROW)
        check(text.superclass == caption.type && caption.superclass == base.type)
        val geometry = mapOf(
            "getBubbleMaxWidth" to "width",
            "getBubbleMarginTop" to "spacing",
            "getBubbleMarginBottom" to "spacing",
        ).map { (getter, helper) ->
            val original = base.methods.single { it.name == getter && it.parameterTypes.isEmpty() && it.returnType == "I" }
            check(AccessFlags.PUBLIC.isSet(original.accessFlags) && !AccessFlags.FINAL.isSet(original.accessFlags) &&
                !AccessFlags.STATIC.isSet(original.accessFlags) && original.implementation != null)
            check(listOf(text, caption).none { cls -> cls.methods.any { it.name == getter && it.parameterTypes.isEmpty() } })
            val method = ImmutableMethod(
                text.type, getter, emptyList(), "I", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(2),
            ).toMutable()
            method.addInstructions(
                0,
                """
                    invoke-super {p0}, ${original.definingClass}->$getter()I
                    move-result v0
                    invoke-static {p0, v0}, Lapp/zaxor/extension/zalo/settings/TextBubbleLayout;->$helper(Landroid/view/View;I)I
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            text.methods.add(method)
            method
        }
        registerHooks(
            PatchId.CUSTOM_CHAT_TEXT_COLOR, drawMethod, ChatRowBubbleDrawFingerprint.method, *geometry.toTypedArray(),
        )
        attachZaxorSettings("attachCustomChatTextColor")
    }
}
