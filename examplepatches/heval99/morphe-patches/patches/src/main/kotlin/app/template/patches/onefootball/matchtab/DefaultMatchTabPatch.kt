package app.template.patches.onefootball.matchtab

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.findFreeRegisterChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags

/** The match tabs the Flutter match page maps to a start page; Overview is the stock start. */
private val MATCH_TABS = mapOf(
    "Ticker" to "TICKER",
    "Line-up" to "LINE_UP",
    "Stats" to "LIVE_STATISTICS",
    "Table" to "TABLE",
    "Head-to-head" to "H2H",
)

private val matchTabOption = stringOption(
    key = "matchTab",
    default = "LINE_UP",
    values = MATCH_TABS,
    title = "Match tab",
    description = "The tab match pages open on.",
    required = true,
) { it in MATCH_TABS.values }

// 2026-12-20, 15.155.0: Activities$MatchOverview.newIntent (static, 11 parameters; the page type is
// p11) builds every match page intent: match lists (newIntent$default, page type null), match
// notifications (OVERVIEW, TICKER or LINE_UP by event), live updates and match deep links (the type
// from the link). A null or OVERVIEW page type becomes the chosen tab before anything reads it; every
// other type (a ticker notification, a deep link to a tab) stays. Notifications whose event opens the
// overview and deep links that name the overview explicitly open the chosen tab too.
@Suppress("unused")
val defaultMatchTabPatch = bytecodePatch(
    name = "Default match tab",
    description = "Opens match pages on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    matchTabOption()

    execute {
        val chosen = matchTabOption.value
        if (chosen == null || chosen !in MATCH_TABS.values) {
            throw PatchException("Default match tab: unknown match tab \"$chosen\"")
        }
        val pageType = classDefBy(MATCH_PAGE_TYPE)
        for (name in listOf("OVERVIEW", chosen)) {
            if (pageType.fields.none { it.name == name && it.type == MATCH_PAGE_TYPE && AccessFlags.STATIC.isSet(it.accessFlags) }) {
                throw PatchException("Default match tab: MatchPageType.$name is missing")
            }
        }

        val newIntent = MatchOverviewNewIntentFingerprint.method
        newIntent.requireNoBranchTargetAt(0, "Default match tab")
        val overview = newIntent.findFreeRegisterChecked(0)
        val copy = newIntent.findFreeRegisterChecked(0, overview)
        if (overview > 15 || copy > 15) {
            throw PatchException("Default match tab: no free registers below v16 (v$overview, v$copy)")
        }
        // p11 = the MatchPageType parameter (Context, 3 x long, String, String, boolean, String, type).
        newIntent.addInstructionsWithLabelsChecked(
            0,
            """
                if-eqz p11, :default_tab
                sget-object v$overview, $MATCH_PAGE_TYPE->OVERVIEW:$MATCH_PAGE_TYPE
                move-object/from16 v$copy, p11
                if-ne v$copy, v$overview, :stock
                :default_tab
                sget-object v$overview, $MATCH_PAGE_TYPE->$chosen:$MATCH_PAGE_TYPE
                move-object/from16 p11, v$overview
            """,
            ExternalLabel("stock", newIntent.getInstruction(0)),
        )
    }
}
