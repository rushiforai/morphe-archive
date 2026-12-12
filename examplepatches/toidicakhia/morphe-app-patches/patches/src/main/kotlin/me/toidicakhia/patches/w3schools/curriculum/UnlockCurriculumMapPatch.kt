// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/curriculum/UnlockCurriculumMapPatch.kt
package me.toidicakhia.patches.w3schools.curriculum

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val AVAILABILITY_REGEX = Regex(
    """(function $IDENT\($IDENT,$IDENT,($IDENT)\)\{let $IDENT=Math\.max\(0,Math\.floor\($IDENT\)\);if\()!\2(\)return\{sequentialBoundaryIndex:$IDENT,bonusUnlockedIndex:null,isLocked:\(\)=>!1,isAccessible:\(\)=>!0\})""",
)

private val OVERVIEW_UPSELL_REGEX = Regex(
    """(\(0,$IDENT\.jsx\)\($IDENT,\{percent:$IDENT\}\),)($IDENT)(&&\(0,$IDENT\.jsx\)\($IDENT,\{\}\))""",
)

internal val UNLOCK_CURRICULUM_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_UNLOCK_CURRICULUM,
    title = "Unlock curriculum map",
    description = "Unlock sequential lessons, exercises, checkpoints, and milestones",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

internal fun unlockCurriculumRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        UNLOCK_CURRICULUM_TOGGLE.key,
        UNLOCK_CURRICULUM_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "UnlockCurriculumMap.availability",
            prefilter = { it.contains("resolveCurriculumAvailability") },
            regex = AVAILABILITY_REGEX,
            transform = { match ->
                "${match.groupValues[1]}($enabledCheck||!${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "UnlockCurriculumMap.overviewUpsell",
            prefilter = { it.contains("UNLOCK ALL ACTIVITIES") },
            regex = OVERVIEW_UPSELL_REGEX,
            transform = { match ->
                "${match.groupValues[1]}(!$enabledCheck&&${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val unlockCurriculumMapPatch = rawResourcePatch(
    name = "Unlock curriculum map",
    description = "Unlocks sequential lessons, checkpoints, and milestones on the curriculum map and removes overview unlock upsell banners. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(UNLOCK_CURRICULUM_TOGGLE)
        JsChunkWorkspace.registerRules("Unlock curriculum map", unlockCurriculumRules())
    }
}
