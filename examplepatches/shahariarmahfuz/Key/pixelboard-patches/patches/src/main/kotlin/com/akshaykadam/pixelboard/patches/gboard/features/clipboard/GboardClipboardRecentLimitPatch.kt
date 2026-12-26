package com.akshaykadam.pixelboard.patches.gboard.features.clipboard

import com.akshaykadam.pixelboard.patches.gboard.shared.GboardMethodTarget
import com.akshaykadam.pixelboard.patches.gboard.shared.findMutableMethodOrNull
import com.akshaykadam.pixelboard.patches.gboard.shared.isOpcode
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.MutableMethod
import com.akshaykadam.pixelboard.patches.shared.addInstruction
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import com.akshaykadam.pixelboard.patches.shared.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Stock Gboard only shows unpinned clips from the 5 most recent copies, however long the
// retention is, so older clips vanish while they are still stored. Raise that to the
// clipboard's existing 100-item cap.
private const val STOCK_RECENT_COPY_LIMIT = 5
private const val OLD_CLIPBOARD_CAP = 100
private const val RECENT_COPY_LIMIT = 300

// Gboard 18.5.3: fqr.k builds the clip list, fpn.call is the older list builder used when
// enable_clipboard_query_refactoring is off, and fqn.F trims the open clipboard after a copy.
private val CLIPBOARD_LIST_BUILDER = GboardMethodTarget(
    "Lfqr;",
    "k",
    listOf("Landroid/content/Context;", "Z"),
    "Lwns;",
)
private val CLIPBOARD_LEGACY_LIST_BUILDER = GboardMethodTarget(
    "Lfpn;",
    "call",
    emptyList(),
    "Ljava/lang/Object;",
)
private val CLIPBOARD_LIVE_TRIM = GboardMethodTarget("Lfqn;", "F", emptyList(), "V")

// Gboard 18.6.3: fof.k builds the clip list, fnb.call is the older list builder,
// and fob.F trims the open clipboard after a copy.
private val CLIPBOARD_LIST_BUILDER_1863 = GboardMethodTarget(
    "Lfof;",
    "k",
    listOf("Landroid/content/Context;", "Z"),
    "Lwhe;",
)
private val CLIPBOARD_LEGACY_LIST_BUILDER_1863 = GboardMethodTarget(
    "Lfnb;",
    "call",
    emptyList(),
    "Ljava/lang/Object;",
)
private val CLIPBOARD_LIVE_TRIM_1863 = GboardMethodTarget("Lfob;", "F", emptyList(), "V")

private val CLIPBOARD_LIST_BUILDER_18610 = GboardMethodTarget(
    "Ljbi;",
    "k",
    listOf("Landroid/content/Context;", "Z"),
    "Lzty;",
)
private val CLIPBOARD_LEGACY_LIST_BUILDER_18610 = GboardMethodTarget(
    "Ljae;",
    "call",
    emptyList(),
    "Ljava/lang/Object;",
)
private val CLIPBOARD_LIVE_TRIM_18610 = GboardMethodTarget("Ljbe;", "F", emptyList(), "V")

internal val gboardClipboardRecentLimitPatch = bytecodePatch(
    description = "Show unpinned clips from the last 300 copies instead of 5/100.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        findMutableMethodOrNull(CLIPBOARD_LIST_BUILDER)?.raiseLimitReusedByArray()
        findMutableMethodOrNull(CLIPBOARD_LEGACY_LIST_BUILDER)?.raiseLimitBeforeCompare("IF_GT")
        findMutableMethodOrNull(CLIPBOARD_LIVE_TRIM)?.raiseLimitBeforeCompare("IF_GT")

        findMutableMethodOrNull(CLIPBOARD_LIST_BUILDER_1863)?.raiseLimitReusedByArray()
        findMutableMethodOrNull(CLIPBOARD_LEGACY_LIST_BUILDER_1863)?.raiseLimitBeforeCompare("IF_GT")
        findMutableMethodOrNull(CLIPBOARD_LIVE_TRIM_1863)?.raiseLimitBeforeCompare("IF_GT")

        findMutableMethodOrNull(GboardMethodTarget(
            "Lfsg;", "k", listOf("Landroid/content/Context;", "Z"), "Lwyx;",
        ))?.apply {
            raiseLimitReusedByArray()
            raiseExistingCap100To300()
        }
        findMutableMethodOrNull(GboardMethodTarget("Lfsc;", "F", emptyList(), "V"))?.apply {
            raiseLimitBeforeCompare("IF_GT")
            raiseLiveTrim100To300()
        }

        findMutableMethodOrNull(CLIPBOARD_LIST_BUILDER_18610)?.raiseLimitReusedByArray()
        findMutableMethodOrNull(CLIPBOARD_LEGACY_LIST_BUILDER_18610)?.raiseLimitBeforeCompare("IF_GT")
        findMutableMethodOrNull(CLIPBOARD_LIVE_TRIM_18610)?.raiseLimitBeforeCompare("IF_GT")
    }
}

// Raises existing `const/16 vX, 100` and `rsub-int/lit8 v8, v9, 100` caps (e.g. Gboard 18.8.3 fsg.k at 002f/00ce/00e8) to 300.
private fun MutableMethod.raiseExistingCap100To300() {
    val instructions = implementation?.instructions ?: return
    for (index in instructions.indices.reversed()) {
        val inst = instructions[index]
        if (inst.isOpcode("CONST_16")) {
            val lit = (inst as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            if (lit != OLD_CLIPBOARD_CAP) continue
            val reg = (inst as? OneRegisterInstruction)?.registerA ?: continue
            if (reg > 15) continue
            replaceInstruction(index, "const/16 v$reg, $RECENT_COPY_LIMIT")
        } else if (inst.isOpcode("RSUB_INT_LIT8")) {
            val lit = (inst as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            val twoReg = inst as? TwoRegisterInstruction ?: continue
            if (lit == OLD_CLIPBOARD_CAP && twoReg.registerA == 8 && twoReg.registerB == 9) {
                // v10 is dead at fsg.k 00e8 (overwritten at 00f6 by List.isEmpty()).
                replaceInstruction(index, "const/16 v10, $RECENT_COPY_LIMIT")
                addInstruction(index + 1, "sub-int v8, v10, v9")
            }
        }
    }
}

// Gboard 18.8.3 fsc.F computes `rsub-int/lit8 v0, v0, 100` (cannot hold 300 in lit8)
// and compares `size <= 100` using `const/16 v4, 100`.
private fun MutableMethod.raiseLiveTrim100To300() {
    val instructions = implementation?.instructions ?: return
    for (index in instructions.indices.reversed()) {
        val inst = instructions[index]
        if (inst.isOpcode("CONST_16")) {
            val lit = (inst as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            if (lit == OLD_CLIPBOARD_CAP) {
                val reg = (inst as? OneRegisterInstruction)?.registerA ?: continue
                if (reg <= 15) {
                    replaceInstruction(index, "const/16 v$reg, $RECENT_COPY_LIMIT")
                }
            }
        } else if (inst.isOpcode("RSUB_INT_LIT8")) {
            val lit = (inst as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            val twoReg = inst as? TwoRegisterInstruction ?: continue
            if (lit == OLD_CLIPBOARD_CAP && twoReg.registerA == 0 && twoReg.registerB == 0) {
                // v4 is dead until the loop's `const/16 v4, 300` at 0025.
                replaceInstruction(index, "const/16 v4, $RECENT_COPY_LIMIT")
                addInstruction(index + 1, "sub-int v0, v4, v0")
            }
        }
    }
}

// fqr.k loads 5 into a register, sizes a query-argument array with it, then compares the
// copy count against it. Reload the register with 300 once the array is built.
private fun MutableMethod.raiseLimitReusedByArray() {
    val instructions = implementation?.instructions ?: return
    val index = instructions.indices.firstOrNull { index ->
        val register = instructions[index].stockLimitRegister() ?: return@firstOrNull false
        val next = instructions.getOrNull(index + 1) ?: return@firstOrNull false
        next.isOpcode("NEW_ARRAY") && (next as TwoRegisterInstruction).registerB == register
    } ?: return
    val register = instructions[index].stockLimitRegister()!!
    val usesLimitLater = instructions.drop(index + 2).any {
        it.isOpcode("IF_GE") && (it as TwoRegisterInstruction).registerB == register
    }
    if (!usesLimitLater) return
    addInstruction(index + 2, "const/16 v$register, $RECENT_COPY_LIMIT")
}

// fpn.call and fqn.F load 5 right before comparing the number of distinct copy times to it.
private fun MutableMethod.raiseLimitBeforeCompare(compareOpcode: String) {
    val instructions = implementation?.instructions ?: return
    val index = instructions.indices.firstOrNull { index ->
        val register = instructions[index].stockLimitRegister() ?: return@firstOrNull false
        val next = instructions.getOrNull(index + 1) ?: return@firstOrNull false
        next.isOpcode(compareOpcode) && (next as TwoRegisterInstruction).registerB == register
    } ?: return
    val register = instructions[index].stockLimitRegister()!!
    replaceInstruction(index, "const/16 v$register, $RECENT_COPY_LIMIT")
}

private fun Instruction.stockLimitRegister(): Int? {
    if (!isOpcode("CONST_4")) return null
    if ((this as NarrowLiteralInstruction).narrowLiteral != STOCK_RECENT_COPY_LIMIT) return null
    return (this as OneRegisterInstruction).registerA
}
