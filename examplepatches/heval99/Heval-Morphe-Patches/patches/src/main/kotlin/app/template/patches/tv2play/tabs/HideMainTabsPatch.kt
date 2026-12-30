package app.template.patches.tv2play.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_TV2PLAY
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide main tabs"
internal const val TV2PLAY_BAR = "Ldk/tv2/tv2play/ui/main/MainBottomBarKt;"
internal const val TV2PLAY_TAB = "Ldk/tv2/tv2play/utils/compose/navigation/BottomNavigationItem;"

private fun Instruction.called() = (this as? ReferenceInstruction)?.reference as? MethodReference

// Draws the tabs in a loop. A lambda, so its own name can change.
internal object BottomBarFingerprint : Fingerprint(
    definingClass = TV2PLAY_BAR,
    returnType = "Lkotlin/Unit;",
    custom = { method, _ -> method.implementation?.instructions?.any { it.called()?.name == "getBottomNavigationItems" } == true },
)

/** A bottom tab "Hide main tabs" can remove. Home (or Kids) and My page always stay. */
private class HideableTab(val id: String, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("LIVE", "hideLive", "Live"),
    HideableTab("SEARCH", "hideSearch", "Search", default = true),
)

// 2026-12-23, 2026.12-1: a chosen tab is passed over while the bar is drawn. The app's own list stays whole: links
// to Live and Search look the tab up in it.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TV2PLAY)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        BottomBarFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            fun fail(what: String): Nothing = throw PatchException("$PATCH: $what in $definingClass->$name")
            val cast = code.indices.singleOrNull {
                code[it].opcode == Opcode.CHECK_CAST && ((code[it] as ReferenceInstruction).reference as TypeReference).type == TV2PLAY_TAB
            } ?: fail("the tab is not read exactly once")
            val tab = (code[cast] as OneRegisterInstruction).registerA
            // Stock reads the tab's screen next, into a register that is free until then.
            val scratch = (code[cast + 2] as? OneRegisterInstruction)?.takeIf { code[cast + 1].called()?.name == "getScreen" && it.opcode == Opcode.MOVE_RESULT_OBJECT }?.registerA
                ?: fail("the tab's screen is not read next")
            // The counter: "next = index + 1" before the tab is read, "index = next" at the end of the loop.
            val count = (0 until cast).last { code[it].opcode == Opcode.ADD_INT_LIT8 }
            val (next, index) = (code[count] as TwoRegisterInstruction).let { it.registerA to it.registerB }
            val tail = (cast until code.size).singleOrNull {
                code[it].opcode == Opcode.MOVE && (code[it] as TwoRegisterInstruction).run { registerA == index && registerB == next }
            } ?: fail("the end of the loop was not found")
            if (tab > 15 || scratch > 15 || scratch == tab || code.subList(tail, tail + 3).none { it.opcode == Opcode.GOTO || it.opcode == Opcode.GOTO_16 }) {
                fail("the loop changed")
            }
            requireNoBranchTargetAt(cast + 1, "$PATCH (tab loop)")
            addInstructionsWithLabelsChecked(
                cast + 1,
                hidden.joinToString("\n") { "sget-object v$scratch, $TV2PLAY_TAB->$it:$TV2PLAY_TAB\nif-eq v$tab, v$scratch, :next_tab" },
                ExternalLabel("next_tab", code[tail]),
            )
        }
    }
}
