// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/SkipOnboardingToursPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT

private const val PATCH_NAME = "Skip onboarding tours"

private val HOME_TOUR_EFFECT_REGEX = Regex(
    """(\(0,$IDENT\.useEffect\)\(\(\)=>\{if\()(!$IDENT\|\|!$IDENT)(\)return void $IDENT\((?:null|!1)\);let $IDENT=!1;return\(async\(\)=>\{try\{[^}]*HOME_TOUR_SEEN_PREFIX)""",
)

private val ADVENT_TOUR_EFFECT_REGEX = Regex(
    """(\(0,$IDENT\.useEffect\)\(\(\)=>\{if\()(!$IDENT\|\|!$IDENT)(\)return void $IDENT\((?:null|!1)\);let $IDENT=!1;return\(async\(\)=>\{try\{[^}]*$IDENT\.storage\.getItem\($IDENT\($IDENT\)\))""",
)

private val MAP_CHEST_DIALOG_REGEX = Regex(
    """(\(async\(\)=>\{)(let $IDENT=`\$\{$IDENT\.CHEST_DIALOG_SEEN_PREFIX\}\$\{$IDENT\}-\$\{$IDENT\}`,$IDENT=[^;]*WELCOME_CHEST_SEEN_PREFIX)""",
)

private val DUEL_INTRO_MODAL_REGEX = Regex(
    """(if\()(!await $IDENT\.storage\.getItem\($IDENT\.STORAGE_KEYS\.duelIntroSeen\))(\)\{)""",
)

private val LEAGUE_WELCOME_REDIRECT_REGEX = Regex(
    """(await $IDENT\()($IDENT)(\?"/home":"/curriculum/league-welcome"\))""",
)

internal fun skipOnboardingToursToggle(skipLeagueWelcomeDefault: Boolean = true): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_SKIP_ONBOARDING_TOURS,
    title = "Skip onboarding tours",
    description = "Suppress Home, Advent, chest, Code Duel, and League-welcome prompts",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_SKIP_ONBOARDING_LEAGUE,
            title = "Skip League join screen",
            defaultBoolean = skipLeagueWelcomeDefault,
        ),
    ),
)

internal val SKIP_ONBOARDING_TOURS_TOGGLE: AkiraToggleSpec = skipOnboardingToursToggle()

internal fun skipOnboardingToursRules(skipLeagueWelcomeDefault: Boolean = true): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(AkiraRuntime.KEY_SKIP_ONBOARDING_TOURS, defaultEnabled = true)
    val skipLeagueCheck = AkiraRuntime.enabledExpr(AkiraRuntime.SUBKEY_SKIP_ONBOARDING_LEAGUE,
        defaultEnabled = skipLeagueWelcomeDefault)
    return listOf(
        ChunkRule(
            id = "SkipOnboardingTours.homeTour",
            prefilter = { it.contains("HOME_TOUR_SEEN_PREFIX") && it.contains("useEffect") },
            regex = HOME_TOUR_EFFECT_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}$enabledCheck||${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.adventTour",
            prefilter = { it.contains("useEffect") && it.contains(".storage.getItem(") },
            regex = ADVENT_TOUR_EFFECT_REGEX,
            // W3Schools 1.0.11/1.0.12 combine Home and Advent tours in the homeTour useEffect; keep optional if split.
            minHits = 0,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}$enabledCheck||${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.mapChestDialogs",
            prefilter = { it.contains("CHEST_DIALOG_SEEN_PREFIX") && it.contains("WELCOME_CHEST_SEEN_PREFIX") },
            regex = MAP_CHEST_DIALOG_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}if($enabledCheck)return;${match.groupValues[2]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.duelIntroModal",
            prefilter = { it.contains("duelIntroSeen") && it.contains("STORAGE_KEYS") },
            regex = DUEL_INTRO_MODAL_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "SkipOnboardingTours.leagueWelcomeRedirect",
            prefilter = {
                it.contains("/curriculum/league-welcome") && it.contains("returningFromCurriculumAutoWalk")
            },
            regex = LEAGUE_WELCOME_REDIRECT_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}(($enabledCheck&&$skipLeagueCheck)||${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val skipOnboardingToursPatch = patch(
    name = PATCH_NAME,
    description = "Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val skipLeagueWelcome by booleanOption(
        key = "skipLeagueWelcome",
        default = true,
        title = "Skip League join screen",
        description = "Return directly to /home after finishing a lesson instead of redirecting to /curriculum/league-welcome.",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val skipLeague = skipLeagueWelcome != false
        JsChunkWorkspace.registerToggle(skipOnboardingToursToggle(skipLeague))
        JsChunkWorkspace.registerRules(PATCH_NAME, skipOnboardingToursRules(skipLeague))
    }
}
