/*
 * Copyright (C) 2027 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Google's own log id of the account menu's storage card. */
private const val STORAGE_CARD_ID = 0x18ad0

/**
 * The index where the storage card was picked out of the server's list of cards, or -1: the pick is cast, and the
 * list is then walked a second time for the next card.
 */
private fun Method.pickedCard(): Int {
    val code = implementation?.instructions?.toList() ?: return -1
    if (code.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == STORAGE_CARD_ID }) return -1
    return code.indices.firstOrNull { i ->
        code[i].opcode == Opcode.CHECK_CAST &&
            (code[i] as ReferenceInstruction).reference.toString() != "Ljava/util/List;" &&
            ((code.getOrNull(i + 1) as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.name == "iterator" && it.definingClass == "Ljava/lang/Iterable;"
            } == true
    } ?: -1
}

/** Lets the extension leave out the storage card Google's server sends, so Photos shows its own. */
internal val serverStorageCardPatch = bytecodePatch {
    execute {
        val found = mutableListOf<Pair<String, Method>>()
        classDefForEach { def -> def.methods.forEach { if (it.pickedCard() >= 0) found += def.type to it } }
        val (type, picker) = found.singleOrNull()
            ?: throw PatchException("server storage card: expected one place that picks it, found ${found.size}")

        mutableClassDefBy(type).methods.single { it.name == picker.name && it.parameterTypes == picker.parameterTypes }.apply {
            val at = pickedCard()
            val cast = implementation!!.instructions[at]
            val card = (cast as OneRegisterInstruction).registerA
            addInstructions(
                at + 1,
                """
                    invoke-static/range { v$card .. v$card }, Lapp/loki/extension/PhotosStorage;->serverCard(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$card
                    check-cast v$card, ${(cast as ReferenceInstruction).reference}
                """,
            )
        }
    }
}
