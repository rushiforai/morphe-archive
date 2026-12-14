package app.template.patches.flashscore.matchtab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Default match tab (2026-12-13, 26.12.1). Opening a match goes through the navigator method that takes the
// destination and an OpenedFrom (kept class): for a match destination it reads the destination's tab
// (DetailTabs, kept enum) and, when that is null, loads DetailTabs.SUMMARY before building the page arguments
// ("actualTab"). Match lists pass a null tab; notifications and deep links pass their own tab and branch past
// the SUMMARY load, so they stay stock. Before that load MatchTab.pick answers with the chosen tab; when it
// answers, the code jumps straight to the arguments call, otherwise the stock SUMMARY load runs. The match page
// itself checks the tab against the tabs the match has (Statistics, Commentary, Match history and Player
// statistics fall back to their newer variants, anything else to Summary), so a missing tab stays harmless.

internal const val FLASHSCORE_MATCH_TAB = "Lapp/template/extension/flashscore/MatchTab;"
internal const val DETAIL_TABS = "Leu/livesport/multiplatform/navigation/DetailTabs;"
private const val OPENED_FROM = "Leu/livesport/multiplatform/navigation/OpenedFrom;"

/** DetailTabs constant -> title; MatchTab.TABS lists the same constants. */
internal val FLASHSCORE_MATCH_TAB_TITLES = listOf(
    "STATISTICS" to "Statistics",
    "LINEUPS" to "Lineups",
    "LIVE_COMMENTS" to "Commentary",
    "H2H" to "Head-to-head",
    "STANDINGS" to "Standings",
    "MATCH_HISTORY" to "Match history",
)

internal val FLASHSCORE_MATCH_TAB_FEATURES: List<Pair<String, HevalFeature>> = FLASHSCORE_MATCH_TAB_TITLES.map { (tab, title) ->
    tab to HevalFeature(
        id = "flashscore.match_tab_${tab.lowercase()}",
        name = title,
        description = "Matches open on $title when the match has it.",
        category = FlashscoreControlsCategory.MATCH_PAGE,
        default = false,
        icon = "tabs",
        choice = "Default match tab",
    )
}

/**
 * Index of the `sget-object DetailTabs.SUMMARY` that is the null-tab fallback, or -1: the tab getter's result is
 * tested by if-nez, which jumps straight past the SUMMARY load into the same register (the join the patch's goto
 * reuses).
 */
internal fun summaryFallbackIndex(method: Method): Int {
    val code = method.implementation?.instructions?.toList() ?: return -1
    val offsets = code.runningFold(0) { at, insn -> at + insn.codeUnits }
    fun register(i: Int) = (code[i] as OneRegisterInstruction).registerA
    return code.indices.firstOrNull { i ->
        i >= 3 && i + 1 < code.size && code[i].opcode == Opcode.SGET_OBJECT &&
            ((code[i] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == DETAIL_TABS && it.name == "SUMMARY" } &&
            code[i - 1].opcode == Opcode.IF_NEZ && code[i - 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
            code[i - 3].opcode == Opcode.INVOKE_VIRTUAL &&
            ((code[i - 3] as ReferenceInstruction).reference as MethodReference).let { it.returnType == DETAIL_TABS && it.parameterTypes.isEmpty() } &&
            register(i - 2) == register(i - 1) && register(i - 1) == register(i) &&
            offsets[i - 1] + (code[i - 1] as OffsetInstruction).codeOffset == offsets[i + 1]
    } ?: -1
}

/** The navigator: (destination, OpenedFrom)V with the one null-tab SUMMARY fallback of a match destination. */
internal object MatchNavigatorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", OPENED_FROM),
    custom = { method, _ -> summaryFallbackIndex(method) >= 0 },
)

@Suppress("unused")
val defaultMatchTabPatch = bytecodePatch(
    name = "Default match tab",
    description = "Adds a setting to open matches on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    dependsOn(flashscoreControls.patch)

    execute {
        val navigator = MatchNavigatorFingerprint.method
        val at = summaryFallbackIndex(navigator)
        val tab = (navigator.getInstruction(at) as OneRegisterInstruction).registerA
        if (tab > 255) throw PatchException("the SUMMARY fallback uses v$tab, out of range for const-class")

        val known = mutableClassDefBy(DETAIL_TABS).methods.single { it.name == "<clinit>" }.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        val missing = FLASHSCORE_MATCH_TAB_TITLES.map { it.first }.filter { it !in known }
        if (missing.isNotEmpty()) throw PatchException("$DETAIL_TABS no longer lists $missing")

        // The fall-through slot after if-nez (the non-null tab jumps to the instruction after the SUMMARY load).
        navigator.requireNoBranchTargetAt(at, "default match tab")
        navigator.addInstructionsWithLabelsChecked(
            at,
            """
                const-class v$tab, $DETAIL_TABS
                invoke-static/range { v$tab .. v$tab }, $FLASHSCORE_MATCH_TAB->pick(Ljava/lang/Class;)Ljava/lang/Enum;
                move-result-object v$tab
                if-eqz v$tab, :heval_stock
                check-cast v$tab, $DETAIL_TABS
                goto :heval_chosen
            """.trimIndent(),
            ExternalLabel("heval_stock", navigator.getInstruction(at)),
            ExternalLabel("heval_chosen", navigator.getInstruction(at + 1)),
        )

        FLASHSCORE_MATCH_TAB_FEATURES.forEach { (_, feature) -> flashscoreControls.register(feature) }
    }
}
