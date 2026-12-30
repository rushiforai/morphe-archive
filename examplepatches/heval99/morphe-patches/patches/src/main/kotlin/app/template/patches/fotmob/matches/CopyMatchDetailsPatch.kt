package app.template.patches.fotmob.matches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.misc.screen.MATCH_ACTIVITY
import app.template.patches.fotmob.models.COPY_NAMES_STUB
import app.template.patches.fotmob.models.T_MATCH
import app.template.patches.fotmob.models.T_MATCH_STATUS
import app.template.patches.fotmob.models.fieldOfType
import app.template.patches.fotmob.models.matchStatusConstants
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.resolveCopyNames
import app.template.patches.fotmob.models.writeModelNames
import app.template.patches.fotmob.spoiler.menuBuilder
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.AccessFlags

internal const val COPY_MATCH = "Lapp/template/extension/fotmob/CopyMatch;"

internal val COPY_MATCH_DETAILS = HevalFeature(
    id = "fotmob.copy_match",
    name = "Copy match details",
    description = "Adds an entry that copies the teams, score, date and link to the match menus.",
    category = FotMobControlsCategory.MATCH_PAGE,
    default = false,
    keywords = "share text clipboard long press",
)

/** The statuses FotMob shows no score for (CopyMatch.WITHOUT_SCORE); the patch checks that they still exist. */
internal val STATUSES_WITHOUT_SCORE = listOf("NotStarted", "Postponed", "Cancelled", "ToBeFinished", "KickOffDelayed")

/** The parameters after the activity in the builder of the match rows' context menu. */
internal val ROW_MENU_PARAMETERS = listOf("Landroid/view/ContextMenu;", "Landroid/view/View;", T_MATCH)

/**
 * The one builder of the long-press menu of a match row (245: yn8.h; every match list calls it): static
 * (FragmentActivity, ContextMenu, View, Match, ...)V. It shows nothing while the activity or the match is null.
 */
internal object MatchRowMenuFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.drop(1).take(ROW_MENU_PARAMETERS.size).map(CharSequence::toString) == ROW_MENU_PARAMETERS
    },
)

// 2026-12-24. Both menu builders start with one call that hands their own parameters to CopyMatch, which adds the
// entry while the switch is on; nothing else changes, so the call sits next to Spoiler-free's own entry. CopyMatch
// reads the Match when the entry is tapped: the row's one, or the one the match page holds at that moment.
@Suppress("unused")
val copyMatchDetailsPatch = fotMobControls.featurePatch(COPY_MATCH_DETAILS, default = true) {
    classDefBy(COPY_MATCH)
    val rowMenu = MatchRowMenuFingerprint.method
    val pageMenu = menuBuilder("activity_match_facts_v2")
    // CopyMatch.only finds these two fields by their type.
    classDefBy(pageMenu.definingClass).fieldOfType(MATCH_ACTIVITY)
    classDefBy(MATCH_ACTIVITY).fieldOfType(T_MATCH)
    val missing = STATUSES_WITHOUT_SCORE - matchStatusConstants(classDefBy(T_MATCH_STATUS)).names
    if (missing.isNotEmpty()) throw PatchException("$T_MATCH_STATUS no longer has the constants $missing")
    writeModelNames(COPY_NAMES_STUB, resolveCopyNames(modelSource()))

    rowMenu.addInstructionsChecked(
        0,
        "invoke-static/range { p0 .. p3 }, $COPY_MATCH->addRowItem(Ljava/lang/Object;Landroid/view/Menu;Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    pageMenu.addInstructionsChecked(
        0,
        "invoke-static/range { p0 .. p1 }, $COPY_MATCH->addPageItem(Ljava/lang/Object;Landroid/view/Menu;)V",
    )
}
