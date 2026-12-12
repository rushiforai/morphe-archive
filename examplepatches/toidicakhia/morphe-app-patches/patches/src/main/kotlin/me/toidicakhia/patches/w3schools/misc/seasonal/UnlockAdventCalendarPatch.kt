// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/seasonal/UnlockAdventCalendarPatch.kt
package me.toidicakhia.patches.w3schools.misc.seasonal

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val ADVENT_DEV_DATE_REGEX = Regex(
    """(function $IDENT\(\)\{if\()("dev"!==\(0,$IDENT\.getEnv\)\(\))(\)return null;try\{let $IDENT=window\.localStorage\.getItem\($IDENT\))""",
)

private val ADVENT_DECEMBER_DAY_REGEX = Regex(
    """(function $IDENT\(($IDENT)\)\{return )(2026!==\2\.getFullYear\(\)\|\|11!==\2\.getMonth\(\))\?null:(\2\.getDate\(\)\})""",
)

private val ADVENT_DOOR_STATE_REGEX = Regex(
    """(return\{day:($IDENT)\+1,state:\(($IDENT)=\2\+1,($IDENT)=$IDENT\.has\(\2\+1\),)(\3>$IDENT\?"locked":\4\?"open":\3===$IDENT\?"today":"frozen")(\)\})""",
)

internal val UNLOCK_ADVENT_CALENDAR_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_UNLOCK_ADVENT_CALENDAR,
    title = "Unlock Lynx Advent calendar",
    description = "Unlock and unfreeze all 24 Advent calendar doors year-round",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
    requiresReload = true,
)

internal fun unlockAdventCalendarRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        UNLOCK_ADVENT_CALENDAR_TOGGLE.key,
        UNLOCK_ADVENT_CALENDAR_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "UnlockAdventCalendar.devDateOverride",
            prefilter = { it.contains("w3s-advent-dev-date") },
            regex = ADVENT_DEV_DATE_REGEX,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "UnlockAdventCalendar.decemberDayGate",
            prefilter = { it.contains("isAdventVisible") && it.contains("getAdventDecemberDay") },
            regex = ADVENT_DECEMBER_DAY_REGEX,
            transform = { match ->
                val header = match.groupValues[1]
                val dateArg = match.groupValues[2]
                val dateCond = match.groupValues[3]
                val tail = match.groupValues[4]
                "$header$dateCond?($enabledCheck?Math.min(24,$dateArg.getDate()):null):$tail"
            },
        ),
        ChunkRule(
            id = "UnlockAdventCalendar.unfreezeAndUnlockDoors",
            prefilter = { it.contains("ADVENT_DAYS") && it.contains("\"frozen\"") },
            regex = ADVENT_DOOR_STATE_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val isCompletedVar = match.groupValues[4]
                val origStateExpr = match.groupValues[5]
                val suffix = match.groupValues[6]
                // Treat all uncompleted doors (both past frozen and future locked) as playable "today" doors.
                "$prefix($enabledCheck?($isCompletedVar?\"open\":\"today\"):($origStateExpr))$suffix"
            },
        ),
    )
}

@Suppress("unused")
val unlockAdventCalendarPatch = rawResourcePatch(
    name = "Unlock Lynx Advent calendar",
    description = "Unlocks the 24-door Lynx Advent Calendar tab year-round, unfreezes missed past doors, unlocks future doors so all 24 activities are playable, and enables w3s-advent-dev-date outside dev builds. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(UNLOCK_ADVENT_CALENDAR_TOGGLE)
        JsChunkWorkspace.registerRules("Unlock Lynx Advent calendar", unlockAdventCalendarRules())
    }
}
