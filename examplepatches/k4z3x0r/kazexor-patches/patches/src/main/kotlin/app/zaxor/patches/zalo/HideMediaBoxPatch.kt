/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/HideMediaBoxPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor ZaloMessagesBoxAnchor Media Box filter

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal val hideMediaBoxPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // This UI filter does not require a signing dependency.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_MEDIA_BOX_IN_MESSAGES)
        val method = ZaloMessagesBoxAnchor.resolveBuilderMethod("HideMediaBox")
        val instructions = method.implementation!!.instructions.toList()
        val mediaIndex = instructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString().contains("->MediaBox:")
        }
        check(mediaIndex > 0)
        val startIndex = (0 until mediaIndex).last { instructions[it].opcode == Opcode.RETURN_VOID } + 1
        check(!app.zaxor.patches.shared.isParamRegisterClobbered(method, 6)) {
            "HideMediaBox: p6 clobbered before startIndex"
        }
        check(instructions[startIndex].opcode == Opcode.INVOKE_VIRTUAL)
        check((instructions[startIndex] as ReferenceInstruction).reference.toString().endsWith("()I"))
        check(instructions[startIndex + 1].opcode == Opcode.MOVE_RESULT)
        val originalCall = (instructions[startIndex] as ReferenceInstruction).reference
        method.replaceInstruction(
            startIndex,
            "invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;",
        )
        method.addInstructionsWithLabels(
            startIndex + 1,
            """
                move-result-object p5
                invoke-static {p5}, $MESSAGES_TAB->isMediaBoxHidden(Landroid/content/Context;)Z
                move-result p5
                if-nez p5, :zaxor_hide_media_box
                invoke-virtual {p6}, $originalCall
            """.trimIndent(),
            ExternalLabel("zaxor_hide_media_box", instructions[startIndex - 1]),
        )

        registerHooks(PatchId.HIDE_MEDIA_BOX_IN_MESSAGES, method)
        hookPinStrangerBox()
        attachZaxorSettings("attachMediaBox")
    }
}

/**
 * Optional: lets the user keep the stranger message box above the conversations. The hook sits where
 * the finished Messages list is handed to its consumer. An unmatched build keeps Zalo's order.
 */
private fun hookPinStrangerBox() {
    val rowClasses = mutableListOf<String>()
    val finishers = mutableListOf<Pair<String, Method>>()
    classDefForEach { cls ->
        val code = cls.methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }
        val references = code.mapNotNull { (it as? ReferenceInstruction)?.reference }
        if (references.any { it is StringReference && it.string == "-2" } &&
            references.any { it is FieldReference && it.name == "StrangerBox" }
        ) {
            if (cls.methods.any { isStrangerRowId(it) }) rowClasses += cls.type
        }
        cls.methods.forEach { if (handOffIndex(it) != null) finishers += cls.type to it }
    }
    val row = rowClasses.singleOrNull()
    val finisher = finishers.singleOrNull()
    if (row == null || finisher == null) {
        java.util.logging.Logger.getLogger("KazeXor")
            .warning("Pin stranger box skipped: ${rowClasses.size} row classes, ${finishers.size} list hooks.")
        return
    }
    val method = mutableClassDefBy(finisher.first).methods
        .single { MethodUtil.methodSignaturesMatch(it, finisher.second) }
    val index = handOffIndex(method)!!
    val call = method.implementation!!.instructions.elementAt(index)
    val list = if (call is RegisterRangeInstruction) call.startRegister + 1 else (call as Instruction35c).registerD
    method.addInstructions(index, "invoke-static/range {v$list .. v$list}, $MESSAGES_TAB->pinStrangerBox(Ljava/util/ArrayList;)V")
    mutableClassDefBy(MESSAGES_TAB).methods.single { it.name == "strangerBoxClass" }
        .returnEarly(row.removePrefix("L").removeSuffix(";").replace('/', '.'))
}

/** The stranger row reports the fixed conversation id "-2". */
private fun isStrangerRowId(method: Method): Boolean =
    method.returnType == "Ljava/lang/String;" && method.parameterTypes.isEmpty() &&
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "-2"
        } == true

/** In a {@code (ArrayList)V} method: the final {@code Consumer.get().accept(list)} call. */
private fun handOffIndex(method: Method): Int? {
    if (method.returnType != "V" || method.parameterTypes.map { it.toString() } != listOf("Ljava/util/ArrayList;")) return null
    val code = method.implementation?.instructions?.toList() ?: return null
    val calls = code.indices.filter { code[it].opcode.name.startsWith("invoke") }
    if (calls.size < 2) return null
    val get = (code[calls[calls.size - 2]] as ReferenceInstruction).reference as? MethodReference ?: return null
    val accept = (code[calls.last()] as ReferenceInstruction).reference as? MethodReference ?: return null
    val matches = get.parameterTypes.isEmpty() && get.returnType == get.definingClass &&
        accept.definingClass == get.definingClass && accept.returnType == "V" &&
        accept.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;")
    return if (matches) calls.last() else null
}
