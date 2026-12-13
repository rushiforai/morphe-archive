/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/WriteLongerNotesPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.applyMessengerDefault
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val NOTES_CREATION_FRAGMENT = "Lcom/facebook/presence/note/ui/creation/NotesCreationFragment;"
private const val INPUT_FILTER = "Landroid/text/InputFilter;"
private const val STOCK_NOTE_LIMIT = 60

private fun Instruction.writesReg(reg: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == reg || (opcode.setsWideRegister() && registerA + 1 == reg)
}

@Suppress("unused")
val writeLongerNotesPatch = bytecodePatch(
    name = "Extended character limit for Notes",
    description = "Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger Aurora: 60 / 120 / 250 / 500). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val noteLimit by intOption(
        key = "noteLimit",
        default = 250,
        title = "Default Note character limit",
        description = "Default character cap for Messenger Notes (60 to 500, adjustable live inside Messenger Aurora).",
        required = true,
    ) { it in 60..500 }

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.WRITE_LONGER_NOTES)
        applyMessengerDefault("msg_note_char_limit", (noteLimit ?: 250).toString())

        val cls = mutableClassDefByOrNull(NOTES_CREATION_FRAGMENT)
            ?: throw PatchException("Messenger writeLongerNotes: Missing $NOTES_CREATION_FRAGMENT")

        var hooked = 0
        for (method in cls.methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            val targets = method.jumpTargets()
            for (storeAt in code.indices) {
                val store = code[storeAt]
                if (store.opcode != Opcode.IPUT_OBJECT) continue
                val filterField = (store as ReferenceInstruction).reference as? FieldReference ?: continue
                if (filterField.type != INPUT_FILTER) continue
                val twoStore = store as TwoRegisterInstruction
                val filterReg = twoStore.registerA
                val composerReg = twoStore.registerB

                var at = storeAt - 1
                while (at >= 0) {
                    val ins = code[at]
                    val f = (ins as? ReferenceInstruction)?.reference as? FieldReference
                    if (ins.opcode == Opcode.IPUT &&
                        f?.definingClass == filterField.definingClass &&
                        f.type == "I" &&
                        (ins as TwoRegisterInstruction).registerB == composerReg
                    ) {
                        break
                    }
                    if (ins.writesReg(filterReg) || ins.writesReg(composerReg)) {
                        at = -1
                        break
                    }
                    at--
                }
                if (at < 0) continue

                val limitReg = (code[at] as TwoRegisterInstruction).registerA
                val loadAt = (at - 1 downTo 0).firstOrNull { code[it].writesReg(limitReg) } ?: continue
                val load = code[loadAt]
                if (load.opcode != Opcode.CONST_16 ||
                    (load as NarrowLiteralInstruction).narrowLiteral != STOCK_NOTE_LIMIT
                ) continue
                if ((loadAt + 1..storeAt).any { it in targets || code[it] is OffsetInstruction }) continue
                if (filterReg == limitReg || filterReg > 15 || limitReg > 15) continue

                method.addInstructions(
                    at,
                    """
                        invoke-static {v$filterReg, v$limitReg}, $MEDIA_CLASS->wrapNoteInputFilter(${INPUT_FILTER}I)$INPUT_FILTER
                        move-result-object v$filterReg
                        invoke-static {v$filterReg, v$limitReg}, $MEDIA_CLASS->raiseNoteLimit(${INPUT_FILTER}I)I
                        move-result v$limitReg
                    """.trimIndent(),
                )
                hooked++
                break
            }
            if (hooked > 0) break
        }

        if (hooked == 0) {
            throw PatchException("Messenger writeLongerNotes: Could not find 60-char note limit assignment in $NOTES_CREATION_FRAGMENT")
        }
    }
}
