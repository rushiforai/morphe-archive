package dev.jason.gboardpatches.patches.gboard.features.biggertoolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val MAX_ACCESS_POINTS_FLAG = "config_max_access_points"

// Gboard's built-in default is -1, which fails the constructor's lower bound and falls back to the
// styled attribute (5 icons).
private const val STOCK_FLAG_DEFAULT = -1L

// The constructor accepts the flag only within [3, 8]; 8 is the capacity ceiling.
private const val STOCK_CEILING = 8
private const val STOCK_LOWER_BOUND = 3

private const val BIGGER_TOOLBAR_CAPACITY = 12

private val BIGGER_TOOLBAR_CONST_WIDE_OPCODES = setOf(
    Opcode.CONST_WIDE_16,
    Opcode.CONST_WIDE_32,
    Opcode.CONST_WIDE,
)

/**
 * Raises the bar's capacity, and nothing else.
 *
 * Gboard renders `min(access_points_count_on_bar, capacity)`: the capacity is the flag default
 * clamped in `AccessPointsBar.<init>`, and the count is the user's own preference, which Gboard
 * writes when icons are dragged on or off the toolbar. Writing that preference (or overriding the
 * count) would fight the user's removals, so this patch only rewrites the two immediates that bound
 * the capacity. An unset preference then yields the full capacity, and any count the user sets is
 * still honoured by the min.
 */
internal val gboardBiggerToolbarPatch = bytecodePatch(
    name = "Bigger Toolbar",
    description = "Raises how many icons Gboard's toolbar can hold - five on a stock build - to 12. " +
        "How many actually show stays yours, set by dragging them in Gboard's toolbar settings. " +
        "Force-stop Gboard afterwards: a cached keyboard view can go on showing the old capacity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        // 1. The flag's built-in default. The string cannot be renamed by R8, so it anchors the
        //    constant that immediately follows it, which becomes the capacity the flag reports.
        val flag = Fingerprint(
            name = "<clinit>",
            returnType = "V",
            filters = listOf(string(MAX_ACCESS_POINTS_FLAG)),
        )
        val flagBody = flag.method.instructions.toList()
        val nameIndex = flag.instructionMatches.first().index
        val defaultIndex = (nameIndex + 1 until minOf(nameIndex + 4, flagBody.size))
            .firstOrNull { flagBody[it].opcode in BIGGER_TOOLBAR_CONST_WIDE_OPCODES }
            ?: throw PatchException(
                "[Bigger Toolbar] No const-wide default follows \"$MAX_ACCESS_POINTS_FLAG\"",
            )
        val stockDefault = (flagBody[defaultIndex] as WideLiteralInstruction).wideLiteral
        if (stockDefault != STOCK_FLAG_DEFAULT) {
            throw PatchException(
                "[Bigger Toolbar] \"$MAX_ACCESS_POINTS_FLAG\" default is $stockDefault, " +
                    "expected $STOCK_FLAG_DEFAULT",
            )
        }
        val flagReg = (flagBody[defaultIndex] as OneRegisterInstruction).registerA
        flag.method.replaceInstruction(
            defaultIndex,
            "const-wide/16 v$flagReg, $BIGGER_TOOLBAR_CAPACITY",
        )

        // 2. The constructor's [3, 8] clamp. Only the ceiling changes: the lower bound is reused as
        //    the styled-attribute index further down, so rewriting it would corrupt the bar padding.
        val barInit = Fingerprint(
            definingClass = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;",
            name = "<init>",
            parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
            returnType = "V",
        )
        val initBody = barInit.method.instructions.toList()
        val ceilingIndices = initBody.indices.filter { index ->
            val candidate = initBody[index]
            candidate.opcode == Opcode.CONST_16 &&
                (candidate as NarrowLiteralInstruction).narrowLiteral == STOCK_CEILING &&
                initBody.getOrNull(index + 1)?.let { next ->
                    next.opcode == Opcode.IF_GT &&
                        (next as TwoRegisterInstruction).registerB ==
                        (candidate as OneRegisterInstruction).registerA
                } == true
        }
        val ceilingIndex = ceilingIndices.singleOrNull() ?: throw PatchException(
            "[Bigger Toolbar] Expected one const/16 $STOCK_CEILING feeding an if-gt in " +
                "AccessPointsBar.<init>, found ${ceilingIndices.size}",
        )
        if (initBody.none { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == STOCK_LOWER_BOUND }) {
            throw PatchException(
                "[Bigger Toolbar] AccessPointsBar.<init> no longer tests a $STOCK_LOWER_BOUND lower bound",
            )
        }
        val ceilingReg = (initBody[ceilingIndex] as OneRegisterInstruction).registerA
        barInit.method.replaceInstruction(
            ceilingIndex,
            "const/16 v$ceilingReg, $BIGGER_TOOLBAR_CAPACITY",
        )

        println(
            "[Bigger Toolbar] Raised the toolbar capacity from 5 to $BIGGER_TOOLBAR_CAPACITY " +
                "(\"$MAX_ACCESS_POINTS_FLAG\" default and the constructor ceiling); " +
                "the displayed count is untouched.",
        )
    }
}
