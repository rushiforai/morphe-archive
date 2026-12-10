// patches/src/main/kotlin/app/w3s/patches/w3schools/curriculum/RememberLessonPositionPatch.kt
package app.w3s.patches.w3schools.curriculum

import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.AkiraToggleSpec
import app.w3s.patches.w3schools.shared.ChunkRule
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.IDENT
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.MatchMode
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Remember lesson position"

private val SAVE_LAST_VISITED_REGEX = Regex(
    """(autoMoveToLesson\($IDENT\),[\s\S]{0,160}?,)($IDENT\.current)\|\|($IDENT\($IDENT\.current,$IDENT\.current,$IDENT\)\})""",
)

private val RESTORE_LAST_VISITED_REGEX = Regex(
    """(if\()(!$IDENT\.current)(&&!$IDENT\.current\)\{let $IDENT=await $IDENT\($IDENT\.current,$IDENT\.current\),$IDENT=$IDENT\.getLessonCount\(\);)""",
)

internal val REMEMBER_LESSON_POSITION_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_REMEMBER_LESSON_POSITION,
    title = "Remember lesson position",
    description = "Save and snap Lynx back to your last visited lesson on map launch",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

internal fun rememberLessonPositionRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        REMEMBER_LESSON_POSITION_TOGGLE.key,
        REMEMBER_LESSON_POSITION_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "RememberLessonPosition.saveOnStart",
            prefilter = { it.contains("LAST_VISITED_LESSON_PREFIX") && it.contains("autoMoveToLesson") },
            regex = SAVE_LAST_VISITED_REGEX,
            minHits = 2,
            maxHits = 2,
            mode = MatchMode.ALL,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}(!$enabledCheck&&${match.groupValues[2]})||${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "RememberLessonPosition.restoreOnReady",
            prefilter = { it.contains("LAST_VISITED_LESSON_PREFIX") && it.contains("snapLynxToLesson") },
            regex = RESTORE_LAST_VISITED_REGEX,
            minHits = 1,
            maxHits = 1,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}($enabledCheck||${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val rememberLessonPositionPatch = patch(
    name = PATCH_NAME,
    description = "Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> Akira patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(REMEMBER_LESSON_POSITION_TOGGLE)
        JsChunkWorkspace.registerRules(PATCH_NAME, rememberLessonPositionRules())
    }
}
