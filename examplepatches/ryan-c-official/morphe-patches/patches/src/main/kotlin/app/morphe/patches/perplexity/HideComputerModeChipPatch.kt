/*
 * Perplexity (ai.perplexity.app.android) - remove the Computer mode chip from the search input bar.
 *
 * The composer's mode row is `Lklf;->k(...)`. For each mode it decides which chip to emit by
 * consulting that mode's UI state (`Lig9`) and then calling one of three renderers:
 *
 *   Lfmf;->x(...)   chip renderer        (emitted as invoke-static/range)
 *   Lsmf;->r(...)   wide variant         (emitted as invoke-static/range)
 *   Lxlf;->s(...)   focused variant      (emitted as invoke-static/range)
 *
 * The Computer branch is the only one gated on a boolean field:
 *
 *   iget-boolean v2, v1, Lig9;->g:Z
 *   if-eqz v2, :cond_ba          ; v2 == 0 -> skip
 *   ...  Lfmf;->x(..., "search-mode-item-computer", ...)
 *   :cond_ba
 *
 * Rewriting that single read to `const/4 v2, 0x0` makes the guard always take `:cond_ba`, so the
 * Computer chip is never emitted, while the Search chip, the Research chip and the model picker -
 * which do not test this field in this method - are untouched.
 *
 * The rewrite is confined to this one method on purpose. `Lig9.g` is a general-purpose field read in
 * about fifteen places across the APK (the state class's own equals/hashCode/toString plus unrelated
 * screens); neutralising it globally corrupts the value class and changes unrelated behaviour.
 *
 * No branch is added or removed and no label is rewritten: only the value the branch tests changes,
 * so registers and stack maps stay valid.
 *
 * The row is a Compose Row, so dropping one child makes the remaining children reflow by
 * themselves: the model picker and the other mode chips close the gap and the bar keeps its height
 * and spacing. Nothing is repositioned by hand.
 *
 * The site is located by structure, not by name: it is the one method that both calls a chip
 * renderer and reads `Lig9;->g:Z`. R8 renames classes and methods between builds, so no obfuscated
 * name is hard-coded here.
 *
 * Deliberately NOT touched:
 *   - AuthorizationSource.ModeSelectorComputer - also drives navigation and analytics
 *   - Lx0u.x ("Computer") in the mode enum - switched on exhaustively elsewhere
 *   - the mode mapping in the state -> search-mode converter - backs deep links and thread restore
 * Suppressing any of those throws NoWhenBranchMatchedException or breaks Computer's own tab.
 * Only the composer affordance disappears; Computer stays reachable from its tab.
 */
package app.morphe.patches.perplexity

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPATIBLE_PACKAGE = "ai.perplexity.app.android"

/** Per-mode composer state carrying the Computer-chip visibility flag. */
private const val COMPUTER_CHIP_STATE = "Lig9;"

/** Field on that class that gates the Computer chip inside the mode row. */
private const val COMPUTER_CHIP_FLAG = "g"

/** The three chip renderers the mode row dispatches to. */
private val CHIP_RENDERERS = setOf("Lfmf;", "Lsmf;", "Lxlf;")

/** True when this instruction reads `Lig9;->g:Z`. */
private fun Instruction.isComputerChipFlagRead(): Boolean =
    opcode == Opcode.IGET_BOOLEAN &&
        ((this as? ReferenceInstruction)?.reference as? FieldReference)?.let {
            it.definingClass == COMPUTER_CHIP_STATE && it.name == COMPUTER_CHIP_FLAG
        } == true

/**
 * True when this instruction calls one of the chip renderers.
 *
 * These are emitted as `invoke-static/range` because of their wide argument lists, so both opcodes
 * have to be accepted - matching only plain `invoke-static` silently finds nothing.
 */
private fun Instruction.isChipRendererCall(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass in CHIP_RENDERERS
}

/** True when this method is the composer mode row: renders chips and consults the chip flag. */
private fun MutableMethod.isModeRow(): Boolean {
    if (implementation == null) return false
    val list = instructions
    return list.any { it.isChipRendererCall() } && list.any { it.isComputerChipFlagRead() }
}

/**
 * Neutralises the Computer-chip flag inside this row method.
 *
 * Each `iget-boolean vX, vY, Lig9;->g:Z` becomes `const/4 vX, 0x0`, so the pre-existing `if-eqz`
 * always takes its "chip hidden" path. The destination register is taken from the original
 * instruction, so nothing else has to be recomputed.
 *
 * @return how many flag reads were rewritten.
 */
private fun MutableMethod.hideComputerChipFlag(): Int {
    val list = instructions
    var patched = 0

    for (index in list.indices.reversed()) {
        val instruction = list[index]
        if (!instruction.isComputerChipFlagRead()) continue
        val destination = (instruction as OneRegisterInstruction).registerA
        replaceInstruction(index, "const/4 v$destination, 0x0")
        patched++
    }
    return patched
}

/** The composer mode row, located structurally. */
private fun BytecodePatchContext.modeRow(): MutableMethod {
    var declaringType: String? = null
    var methodName: String? = null
    var count = 0

    classDefForEach { classDef ->
        // The state class's own equals/hashCode/toString read every field; never a candidate.
        if (classDef.type == COMPUTER_CHIP_STATE) return@classDefForEach
        classDef.methods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            val list = impl.instructions.toList()
            if (list.none { it.isChipRendererCall() }) return@forEach
            if (list.none { it.isComputerChipFlagRead() }) return@forEach
            declaringType = classDef.type
            methodName = method.name
            count++
        }
    }

    check(count == 1) {
        "expected exactly one composer mode row, found $count - unsupported build"
    }
    val type = declaringType ?: error("unreachable")
    val name = methodName ?: error("unreachable")
    return mutableClassDefBy(type).methods.first { it.name == name }
}

@Suppress("unused")
val hideComputerModeChip: Patch = bytecodePatch(
    name = "Hide Computer mode chip",
    description = "Removes the Computer mode button from the search input bar. The remaining " +
        "mode chips and the model picker shift into its place, so the bar keeps its original " +
        "height and spacing. Computer stays available from its own tab.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Perplexity",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        val patched = modeRow().hideComputerChipFlag()
        check(patched > 0) { "Computer chip flag read vanished during patching" }
    }
}
