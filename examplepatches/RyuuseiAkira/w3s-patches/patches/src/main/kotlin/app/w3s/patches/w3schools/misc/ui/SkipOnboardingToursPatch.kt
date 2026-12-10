// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/SkipOnboardingToursPatch.kt
package app.w3s.patches.w3schools.misc.ui

import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.AkiraToggleSpec
import app.w3s.patches.w3schools.shared.ChunkRule
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.IDENT
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch

private val HOME_TOUR_EFFECT_REGEX = Regex(
    """(\(0,$IDENT\.useEffect\)\(\(\)=>\{if\()(!$IDENT\|\|!$IDENT)(\)return void $IDENT\((?:null|!1)\);let $IDENT=!1;return\(async\(\)=>\{try\{[^}]*(?:HOME_TOUR_SEEN_PREFIX|$IDENT\.storage\.getItem\($IDENT\($IDENT\)\)))""",
)

private val MAP_CHEST_DIALOG_REGEX = Regex(
    """(\(async\(\)=>\{)(let $IDENT=`\$\{$IDENT\.CHEST_DIALOG_SEEN_PREFIX\}\$\{$IDENT\}-\$\{$IDENT\}`,$IDENT=[^;]*WELCOME_CHEST_SEEN_PREFIX)""",
)

private val DUEL_INTRO_MODAL_REGEX = Regex(
    """(if\()(!await $IDENT\.storage\.getItem\($IDENT\.STORAGE_KEYS\.duelIntroSeen\))(\)\{)""",
)

internal val SKIP_ONBOARDING_TOURS_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_SKIP_ONBOARDING_TOURS,
    title = "Skip onboarding tours",
    description = "Suppress Home, Advent, chest, and Code Duel spotlight tours",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
)

internal fun skipOnboardingToursRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        SKIP_ONBOARDING_TOURS_TOGGLE.key,
        SKIP_ONBOARDING_TOURS_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "SkipOnboardingTours.homeAndAdventTour",
            prefilter = { it.contains("HOME_TOUR_SEEN_PREFIX") && it.contains("useEffect") },
            regex = HOME_TOUR_EFFECT_REGEX,
            transform = { match ->
                "${match.groupValues[1]}$enabledCheck||${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.mapChestDialogs",
            prefilter = { it.contains("CHEST_DIALOG_SEEN_PREFIX") && it.contains("WELCOME_CHEST_SEEN_PREFIX") },
            regex = MAP_CHEST_DIALOG_REGEX,
            transform = { match ->
                "${match.groupValues[1]}if($enabledCheck)return;${match.groupValues[2]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.duelIntroModal",
            prefilter = { it.contains("duelIntroSeen") && it.contains("STORAGE_KEYS") },
            regex = DUEL_INTRO_MODAL_REGEX,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val skipOnboardingToursPatch = patch(
    name = "Skip onboarding tours",
    description = "Suppresses spotlight tours on Home and Advent, map chest intro popups, and the Code Duel battle intro modal. Can be toggled on/off in Settings -> Akira patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(SKIP_ONBOARDING_TOURS_TOGGLE)
        JsChunkWorkspace.registerRules("Skip onboarding tours", skipOnboardingToursRules())
    }
}
