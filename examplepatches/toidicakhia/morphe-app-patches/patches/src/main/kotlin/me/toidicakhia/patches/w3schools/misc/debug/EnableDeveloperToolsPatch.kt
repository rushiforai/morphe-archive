// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/debug/EnableDeveloperToolsPatch.kt
package me.toidicakhia.patches.w3schools.misc.debug

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch
import me.toidicakhia.patches.w3schools.shared.stubReturnBoolean

private const val PATCH_NAME = "Enable developer tools"

private val DEBUG_TOOLS_ENV_REGEX = Regex(
    """function ($IDENT)\(($IDENT)\)\{return((?:"develop"===\2|\2==="develop")\|\|(?:"staging"===\2|\2==="staging")|(?:"staging"===\2|\2==="staging")\|\|(?:"develop"===\2|\2==="develop"))\}""",
)

private val MAP_DEBUG_OVERLAY_REGEX = Regex(
    """(debugMap:)("true"===$IDENT)(,isReturningFromCurriculum:)""",
)

internal fun enableDeveloperToolsToggle(
    mapDebugDefault: Boolean = false,
): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_ENABLE_DEV_TOOLS,
    title = "Developer tools",
    description = "Show Billing Debug and Developer Console in Settings, plus optional Phaser map debug",
    category = CATEGORY_SYSTEM,
    defaultEnabled = true,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_DEV_TOOLS_MAP_DEBUG,
            title = "Phaser map debug overlay (reload)",
            defaultBoolean = mapDebugDefault,
        ),
    ),
)

internal val ENABLE_DEV_TOOLS_TOGGLE: AkiraToggleSpec = enableDeveloperToolsToggle()

internal fun enableDeveloperToolsRules(
    mapDebugDefault: Boolean = false,
): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_ENABLE_DEV_TOOLS,
        defaultEnabled = true,
    )
    val mapDebugCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_DEV_TOOLS_MAP_DEBUG,
        defaultEnabled = mapDebugDefault,
    )
    return listOf(
        ChunkRule(
            id = "EnableDeveloperTools.debugToolsEnv",
            prefilter = { it.contains("isDebugToolsEnv") },
            regex = DEBUG_TOOLS_ENV_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val fnName = match.groupValues[1]
                val argName = match.groupValues[2]
                val origCond = match.groupValues[3]
                "function $fnName($argName){return $enabledCheck||$origCond}"
            },
        ),
        ChunkRule(
            id = "EnableDeveloperTools.mapDebugOverlay",
            prefilter = { it.contains("\"w3s-map-debug\"") && it.contains("debugMap:") },
            regex = MAP_DEBUG_OVERLAY_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}(($enabledCheck&&$mapDebugCheck)||${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val enableDeveloperToolsPatch = bytecodePatch(
    name = PATCH_NAME,
    description = "Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    val mapDebugOverlay by booleanOption(
        key = "mapDebugOverlay",
        default = false,
        title = "Phaser map debug overlay",
        description = "Enable W3Schools' built-in w3s-map-debug Phaser telemetry overlay on the curriculum map (off by default; can be toggled in Settings -> W3Schools patches).",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        if (!CapConfigWebContentsDebuggingFingerprint.stubReturnBoolean(true)) {
            throw PatchException("Could not find CapConfig.isWebContentsDebuggingEnabled()Z.")
        }

        val mapDebug = mapDebugOverlay == true
        JsChunkWorkspace.registerToggle(enableDeveloperToolsToggle(mapDebug))
        JsChunkWorkspace.registerRules(PATCH_NAME, enableDeveloperToolsRules(mapDebug))
    }
}
