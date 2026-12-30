// Based on dh6k/morphe-patches (GPL-3.0), https://github.com/dh6k/morphe-patches:
// patches/src/main/kotlin/app/morphe/patches/brave/BraveNtpFourColumnTilesPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored; the gate before the grid flag is skipped.

package app.template.patches.brave.ntp.tiles

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Brave lays the new tab page tiles out as a four-column grid only while the background image is off; with a
 * background image (the default) they sit in one row that scrolls sideways. The NTP constructor sets the
 * layout's grid flag behind an `if-nez` on that pref; the branch becomes a `nop`, so the flag is always set and
 * the stock grid code runs unchanged. The pref read, the layout lookup and the measure pass stay stock.
 */
@Suppress("unused")
val fourColumnTilesPatch = bytecodePatch(
    name = "Four-column new tab tiles",
    description = "Shows the new tab page tiles as a four-column grid instead of one scrolling row.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        val method = NtpTilesGridGateFingerprint.method
        val matches = NtpTilesGridGateFingerprint.instructionMatches
        val moveResult = matches[2].index
        val gate = matches[3].index
        val write = matches[4].index

        // ── 1. The gate tests the pref result, and skipping it lands right after the flag write ────
        val prefRegister = method.getInstruction<OneRegisterInstruction>(moveResult).registerA
        val branch = method.getInstruction<BuilderOffsetInstruction>(gate)
        if ((branch as OneRegisterInstruction).registerA != prefRegister) {
            throw PatchException("${method.name}: the if-nez does not test the $SHOW_BACKGROUND_IMAGE result")
        }
        if (branch.target.location.index != write + 1) {
            throw PatchException("${method.name}: the $SHOW_BACKGROUND_IMAGE branch does not skip exactly the grid flag write")
        }

        // ── 2. The write stores a constant true, and it is the only write of a layout flag here ────
        val insns = method.instructions.toList()
        val flagWrites = insns.count {
            val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
            it.opcode == Opcode.IPUT_BOOLEAN && ref?.definingClass == MOST_VISITED_TILES_LAYOUT
        }
        if (flagWrites != 1) throw PatchException("${method.name}: expected one grid flag write, found $flagWrites")
        val valueRegister = (insns[write] as TwoRegisterInstruction).registerA
        val constTrue = insns[write - 1]
        if (constTrue.opcode != Opcode.CONST_4 || (constTrue as OneRegisterInstruction).registerA != valueRegister ||
            (constTrue as NarrowLiteralInstruction).narrowLiteral != 1
        ) {
            throw PatchException("${method.name}: the grid flag write does not store a constant true")
        }

        // ── 3. In-place swap (the builder recomputes offsets; every label in the constructor stays valid) ───────
        method.replaceInstruction(gate, "nop")
    }
}
