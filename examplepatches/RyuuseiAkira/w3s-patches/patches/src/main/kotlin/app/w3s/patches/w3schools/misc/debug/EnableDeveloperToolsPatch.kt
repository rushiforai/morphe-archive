// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/EnableDeveloperToolsPatch.kt
package app.w3s.patches.w3schools.misc.debug

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.AkiraToggleSpec
import app.w3s.patches.w3schools.shared.ChunkRule
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.IDENT
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch
import app.w3s.patches.w3schools.shared.stubReturnBoolean

private val DEBUG_TOOLS_ENV_REGEX = Regex(
    """function ($IDENT)\(($IDENT)\)\{return((?:"develop"===\2|\2==="develop")\|\|(?:"staging"===\2|\2==="staging")|(?:"staging"===\2|\2==="staging")\|\|(?:"develop"===\2|\2==="develop"))\}""",
)

internal val ENABLE_DEV_TOOLS_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_ENABLE_DEV_TOOLS,
    title = "Developer tools",
    description = "Show Billing Debug and Developer Console in Settings",
    category = CATEGORY_SYSTEM,
    defaultEnabled = true,
)

internal fun enableDeveloperToolsRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        ENABLE_DEV_TOOLS_TOGGLE.key,
        ENABLE_DEV_TOOLS_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "EnableDeveloperTools.debugToolsEnv",
            prefilter = { it.contains("isDebugToolsEnv") },
            regex = DEBUG_TOOLS_ENV_REGEX,
            transform = { match ->
                val fnName = match.groupValues[1]
                val argName = match.groupValues[2]
                val origCond = match.groupValues[3]
                "function $fnName($argName){return $enabledCheck||$origCond}"
            },
        ),
    )
}

@Suppress("unused")
val enableDeveloperToolsPatch = patch(
    name = "Enable developer tools",
    description = "Unlocks the hidden Billing Debug and Developer Console screens in Settings and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> Akira patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        if (!CapConfigWebContentsDebuggingFingerprint.stubReturnBoolean(true)) {
            throw PatchException("Could not find CapConfig.isWebContentsDebuggingEnabled()Z.")
        }

        JsChunkWorkspace.registerToggle(ENABLE_DEV_TOOLS_TOGGLE)
        JsChunkWorkspace.registerRules("Enable developer tools", enableDeveloperToolsRules())
    }
}
