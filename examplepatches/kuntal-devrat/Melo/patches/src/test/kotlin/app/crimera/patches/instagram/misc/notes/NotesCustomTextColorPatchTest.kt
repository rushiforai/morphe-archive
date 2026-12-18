/*
 * Copyright (C) 2026 Melo
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.notes

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class NotesCustomTextColorPatchTest {
    @Test
    fun `resolves 458 constructor slots without hardcodes`() {
        // In IG 458.0.0.58.163, an extra Integer param shifted string fields to p6..p11.
        val fieldToSlot = mapOf(
            "A05" to 6,
            "A06" to 7,
            "A07" to 8,
            "A08" to 9,
            "A09" to 10,
            "A0A" to 11,
        )
        val slots = resolveSlotsFromMap(
            fieldToSlot = fieldToSlot,
            bgFieldName = "A05",
            primaryFieldName = "A0A",
            stringSlots = setOf(6, 7, 8, 9, 10, 11),
            themeClass = "Lcom/instagram/direct/inbox/notes/models/domain/notecustomtheme/NoteCustomTheme;",
        )
        assertEquals(NoteCustomThemeSlots(bgSlot = 6, primarySlot = 11, secondarySlot = 9), slots)
    }

    @Test
    fun `resolves legacy constructor slots when no extra prefix parameter exists`() {
        val fieldToSlot = mapOf(
            "A04" to 5,
            "A07" to 8,
            "A09" to 10,
        )
        val slots = resolveSlotsFromMap(
            fieldToSlot = fieldToSlot,
            bgFieldName = "A04",
            primaryFieldName = "A09",
            stringSlots = setOf(5, 6, 7, 8, 9, 10),
            themeClass = "Lcom/instagram/direct/inbox/notes/models/domain/NoteCustomTheme;",
        )
        assertEquals(NoteCustomThemeSlots(bgSlot = 5, primarySlot = 10, secondarySlot = 8), slots)
    }

    @Test
    fun `skips secondary slot when layout spacing differs and fails cleanly on missing field`() {
        val slots = resolveSlotsFromMap(
            fieldToSlot = mapOf("bg" to 4, "primary" to 6),
            bgFieldName = "bg",
            primaryFieldName = "primary",
            stringSlots = setOf(4, 6),
            themeClass = "Lfixture/NoteCustomTheme;",
        )
        assertEquals(4, slots.bgSlot)
        assertEquals(6, slots.primarySlot)
        assertNull(slots.secondarySlot)

        assertFailsWith<PatchException> {
            resolveSlotsFromMap(
                fieldToSlot = mapOf("A0A" to 11),
                bgFieldName = "A05",
                primaryFieldName = "A0A",
                stringSlots = setOf(6, 11),
                themeClass = "Lfixture/NoteCustomTheme;",
            )
        }
    }

    @Test
    fun `resolves music playback MutableState and primary color bindings from bytecode`() {
        val fragClass = "LX/0bWe;"
        val stateField = ImmutableFieldReference(fragClass, "A1a", "Landroidx/compose/runtime/MutableState;")
        val primaryMethod = ImmutableMethodReference(fragClass, "A00", listOf(fragClass), "I")
        val colorCtor = ImmutableMethodReference("LX/06sU;", "<init>", listOf("J"), "V")
        val setStateMethod = ImmutableMethodReference(
            "Landroidx/compose/runtime/MutableState;",
            "Hg0",
            listOf("Ljava/lang/Object;"),
            "V",
        )

        val insns = listOf(
            ImmutableInstruction31i(Opcode.CONST, 4, 0x7f0b29e5),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 13, 0, stateField),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, primaryMethod),
            ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 3, 9, 4, 5, 0, 0, colorCtor),
            ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 2, 13, 9, 0, 0, 0, setStateMethod),
        )

        val bindings = resolvePlaybackColorBindings(insns, 0, fragClass)
        assertEquals(primaryMethod, bindings.primaryColorMethod)
        assertEquals(stateField, bindings.playbackColorStateField)
        assertEquals(colorCtor, bindings.composeColorCtor)
        assertEquals(setStateMethod, bindings.setStateMethod)

        assertFailsWith<PatchException> {
            resolvePlaybackColorBindings(
                insns.filterNot { it == insns[1] },
                0,
                fragClass,
            )
        }
    }
}
