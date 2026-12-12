// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/update/BypassForcedUpdatesPatch.kt
package me.toidicakhia.patches.w3schools.misc.update

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val MIN_CLIENT_BUILD_GATE_REGEX = Regex(
    """(!$IDENT\.bypass)&&($IDENT\.Capacitor\.isNativePlatform\(\)&&$IDENT\?\.currentBuild&&$IDENT\.versionConfig\?\.minimumClientBuild)""",
)

private val IN_APP_REVIEW_PREPARE_REGEX = Regex(
    """(async function $IDENT\($IDENT,$IDENT\)\{if\()((?:$IDENT|\(0,$IDENT\.$IDENT\))\(\)&&!$IDENT\)try\{let $IDENT=await $IDENT\()""",
)

internal val BYPASS_FORCED_UPDATES_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_BYPASS_FORCED_UPDATES,
    title = "Bypass forced updates",
    description = "Skip remote minimumClientBuild lockouts and review prompts",
    category = CATEGORY_SYSTEM,
    defaultEnabled = true,
    requiresReload = true,
)

internal fun bypassForcedUpdatesRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        BYPASS_FORCED_UPDATES_TOGGLE.key,
        BYPASS_FORCED_UPDATES_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "BypassForcedUpdates.minClientBuildGate",
            prefilter = { it.contains("W3SAppUpdateProvider") },
            regex = MIN_CLIENT_BUILD_GATE_REGEX,
            transform = { match ->
                "!$enabledCheck&&${match.groupValues[1]}&&${match.groupValues[2]}"
            },
        ),
        ChunkRule(
            id = "BypassForcedUpdates.inAppReviewPrepare",
            prefilter = { it.contains("prepareChapterReview") },
            regex = IN_APP_REVIEW_PREPARE_REGEX,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}"
            },
        ),
    )
}

@Suppress("unused")
val bypassForcedUpdatesPatch = rawResourcePatch(
    name = "Bypass forced updates",
    description = "Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(BYPASS_FORCED_UPDATES_TOGGLE)
        JsChunkWorkspace.registerRules("Bypass forced updates", bypassForcedUpdatesRules())
    }
}
