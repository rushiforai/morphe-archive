// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/startup/FastStartupPatch.kt
package me.toidicakhia.patches.w3schools.misc.startup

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

private val CONFIG_INIT_REGEX = Regex(
    """async function ($IDENT)\(\)\{\(0,$IDENT\.w3sConsoleInfo\)\("Fetching initial W3SConfig"\);""" +
        """let ($IDENT)=await ($IDENT)\(\);\(0,$IDENT\.w3sConsoleInfo\)\("Loading W3SConfig from API"\);""" +
        """let ($IDENT)=await ($IDENT)\(\2\);if\(\4\)return\(0,$IDENT\.w3sConsoleInfo\)\("Loaded W3SConfig from API"\),\4;""" +
        """let ($IDENT)=await ($IDENT)\(\);return \6\?\(\(0,$IDENT\.w3sConsoleInfo\)\("Using cached config due to API failure"\),\6\):""" +
        """\(\(0,$IDENT\.w3sConsoleWarn\)\("Using base config as fallback"\),\2\)\}""",
)

internal val FAST_STARTUP_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_FAST_STARTUP,
    title = "Fast startup",
    description = "Boot from cached app config and refresh in the background",
    category = CATEGORY_SYSTEM,
    defaultEnabled = true,
    requiresReload = true,
)

internal fun fastStartupRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        FAST_STARTUP_TOGGLE.key,
        FAST_STARTUP_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "FastStartup.configInit",
            prefilter = { it.contains("Fetching initial W3SConfig") },
            regex = CONFIG_INIT_REGEX,
            transform = { match ->
                val initFn = match.groupValues[1]
                val baseVar = match.groupValues[2]
                val loadBaseFn = match.groupValues[3]
                val apiVar = match.groupValues[4]
                val fetchApiFn = match.groupValues[5]
                val cacheVar = match.groupValues[6]
                val loadCacheFn = match.groupValues[7]

                "async function $initFn(){" +
                    "let $baseVar=await $loadBaseFn();" +
                    "if($enabledCheck){let $cacheVar=await $loadCacheFn();if($cacheVar)return $fetchApiFn($baseVar).catch(()=>{}),$cacheVar}" +
                    "let $apiVar=await $fetchApiFn($baseVar);if($apiVar)return $apiVar;" +
                    "let $cacheVar=await $loadCacheFn();return $cacheVar||$baseVar}"
            },
        ),
    )
}

@Suppress("unused")
val fastStartupPatch = rawResourcePatch(
    name = "Fast startup",
    description = "Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(FAST_STARTUP_TOGGLE)
        JsChunkWorkspace.registerRules("Fast startup", fastStartupRules())
    }
}
