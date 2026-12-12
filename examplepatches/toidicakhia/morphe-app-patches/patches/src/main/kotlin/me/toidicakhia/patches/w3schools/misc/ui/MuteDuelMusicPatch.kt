// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/MuteDuelMusicPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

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

internal const val DUEL_MUSIC_STORAGE_KEY = "w3s-duel-music-muted"

private val DUEL_MUSIC_DEFAULT_REGEX = Regex(
    """(\.storage\.getItem\($IDENT\.STORAGE_KEYS\.duelMusicMuted\)\.then\(($IDENT)=>($IDENT)\()"true"===\2(\),\(\)=>\3\()!1(\)\))""",
)

internal val MUTE_DUEL_MUSIC_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_MUTE_DUEL_MUSIC,
    title = "Mute Code Duel music",
    description = "Start Code Duel background music muted by default",
    category = CATEGORY_INTERFACE,
    defaultEnabled = false,
    requiresReload = true,
)

internal fun muteDuelMusicRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        MUTE_DUEL_MUSIC_TOGGLE.key,
        MUTE_DUEL_MUSIC_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "MuteDuelMusic.defaultMuted",
            prefilter = { it.contains("duelMusicMuted") && it.contains("STORAGE_KEYS") },
            regex = DUEL_MUSIC_DEFAULT_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val valVar = match.groupValues[2]
                val mid = match.groupValues[4]
                val suffix = match.groupValues[5]
                "${prefix}null===$valVar?$enabledCheck:\"true\"===$valVar$mid$enabledCheck$suffix"
            },
        ),
    )
}

@Suppress("unused")
val muteDuelMusicPatch = rawResourcePatch(
    name = "Mute Code Duel music",
    description = "Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(MUTE_DUEL_MUSIC_TOGGLE)
        JsChunkWorkspace.registerPreservedStorageKey(DUEL_MUSIC_STORAGE_KEY)
        JsChunkWorkspace.registerRules("Mute Code Duel music", muteDuelMusicRules())
    }
}
