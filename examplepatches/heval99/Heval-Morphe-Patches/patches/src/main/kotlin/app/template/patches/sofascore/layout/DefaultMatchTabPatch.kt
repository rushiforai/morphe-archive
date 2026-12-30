package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_MATCH_TAB
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val EVENT_ACTIVITY_CLASS = "Lcom/sofascore/results/event/EventActivity;"

/** The tabs offered, as tab enum names (the extension's MatchTab.TABS lists the same ones). */
internal val DEFAULT_MATCH_TAB_TITLES = listOf(
    "LINEUPS" to "Lineups", "STATISTICS" to "Statistics", "COMMENTARY" to "Commentary or play-by-play",
    "STANDINGS" to "Standings", "MATCHES" to "Matches", "MEDIA" to "Media",
)

/** One option per tab of the "Default match tab" choice (stock is "Normal": the page's own first tab). */
internal val DEFAULT_MATCH_TAB_FEATURES: List<Pair<String, HevalFeature>> = DEFAULT_MATCH_TAB_TITLES.map { (tab, title) ->
    tab to HevalFeature(
        id = "sofascore.match_tab_" + tab.lowercase(),
        name = title,
        description = "Match pages open on $title when the match has it and the tab is not hidden.",
        category = SofascoreControlsCategory.MATCH_PAGE,
        default = false,
        icon = "tabs",
        choice = "Default match tab",
    )
}

/**
 * EventActivity.onCreate reads the "initialTab" extra (the tab enum, Serializable) into a field;
 * once the tab list is built the page selects that tab if the match has it (LINEUPS also maps to the
 * box score or pre-match lineups), else its saved tab or the first one, and clears the field.
 */
internal object EventActivityCreateFingerprint : Fingerprint(
    definingClass = EVENT_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(string("initialTab", StringComparisonType.EQUALS)),
)

// Right after the field store: when no tab came with the intent and there is no saved state (so a
// deep link, a notification, the user's own tab after a rotation all stay stock), MatchTab.pick
// answers with the chosen tab constant, which goes into the same register and field.
@Suppress("unused")
val defaultMatchTabPatch = bytecodePatch(
    name = "Default match tab",
    description = "Adds a setting to open match pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val onCreate = EventActivityCreateFingerprint.method
        val instructions = onCreate.instructions.toList()
        val keyIndex = instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "initialTab"
        }
        val storeIndex = (keyIndex + 1 until instructions.size).firstOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == Opcode.IPUT_OBJECT && field?.definingClass == EVENT_ACTIVITY_CLASS && field.type != "Ljava/lang/Object;"
        } ?: throw PatchException("$EVENT_ACTIVITY_CLASS->onCreate no longer stores the initialTab extra in a field")
        val store = instructions[storeIndex] as TwoRegisterInstruction
        val field = (instructions[storeIndex] as ReferenceInstruction).reference as FieldReference
        val tabEnum = field.type

        // Every offered tab must still be a constant of the page's tab enum.
        val known = mutableClassDefBy(tabEnum).methods.single { it.name == "<clinit>" }.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        val missing = DEFAULT_MATCH_TAB_TITLES.map { it.first }.filter { it !in known }
        if (missing.isNotEmpty()) throw PatchException("$tabEnum no longer lists the match tabs $missing")

        val value = store.registerA
        val activity = store.registerB
        val bundle = onCreate.implementation!!.registerCount - 1 // p1: (this, Bundle)
        // The saved-state test reads p1 at the store, so nothing before it may reuse that register as a temp.
        val clobber = instructions.take(storeIndex + 1).indexOfFirst { insn ->
            val a = (insn as? OneRegisterInstruction)?.registerA
            insn.opcode.setsRegister() && a != null && (a == bundle || (insn.opcode.setsWideRegister() && a + 1 == bundle))
        }
        if (clobber >= 0) throw PatchException("$EVENT_ACTIVITY_CLASS->onCreate reuses the Bundle register v$bundle at $clobber, before the initialTab store")
        val at = storeIndex + 1
        onCreate.requireNoBranchTargetAt(at, "default match tab")
        val scratch = onCreate.findFreeRegister(at, value, activity, bundle)
        onCreate.addInstructionsWithLabelsChecked(
            at,
            """
                if-nez v$value, :heval_stock
                if-nez v$bundle, :heval_stock
                const-class v$scratch, $tabEnum
                invoke-static/range { v$scratch .. v$scratch }, $SOFASCORE_MATCH_TAB->pick(Ljava/lang/Class;)Ljava/lang/Enum;
                move-result-object v$scratch
                if-eqz v$scratch, :heval_stock
                check-cast v$scratch, $tabEnum
                move-object/from16 v$value, v$scratch
                iput-object v$value, v$activity, $field
            """.trimIndent(),
            ExternalLabel("heval_stock", onCreate.getInstruction(at)),
        )

        DEFAULT_MATCH_TAB_FEATURES.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
