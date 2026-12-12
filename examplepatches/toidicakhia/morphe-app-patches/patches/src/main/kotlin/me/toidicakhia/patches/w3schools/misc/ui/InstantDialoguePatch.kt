// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/InstantDialoguePatch.kt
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

private val TYPEWRITER_ENABLED_REGEX = Regex(
    """(\{speedMs:$IDENT,startDelayMs:$IDENT,enabled:)($IDENT&&$IDENT)(,punctuationPauseMs:$IDENT\})""",
)

internal val INSTANT_DIALOGUE_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_INSTANT_DIALOGUE,
    title = "Instant dialogue",
    description = "Render Lynx and lesson speech bubbles immediately without typing delay",
    category = CATEGORY_INTERFACE,
    defaultEnabled = false,
)

internal fun instantDialogueRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        INSTANT_DIALOGUE_TOGGLE.key,
        INSTANT_DIALOGUE_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "InstantDialogue.typewriter",
            prefilter = { it.contains("TypewriterDialog") && it.contains("punctuationPauseMs") },
            regex = TYPEWRITER_ENABLED_REGEX,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val instantDialoguePatch = rawResourcePatch(
    name = "Instant dialogue",
    description = "Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(INSTANT_DIALOGUE_TOGGLE)
        JsChunkWorkspace.registerRules("Instant dialogue", instantDialogueRules())
    }
}
