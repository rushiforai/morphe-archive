// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/DefaultStartTabPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraChoiceSpec
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Default start tab"

internal val VALID_START_TABS = linkedSetOf(
    "/home",
    "/duel",
    "/daily-quests",
    "/league",
    "/profile",
    "/advent",
)

private val COLD_START_HOME_REDIRECT_REGEX = Regex(
    """(\(0,$IDENT\.fetchAuthSession\)\(\)\.then\(($IDENT)=>\{$IDENT\|\|\(\2\.tokens\?\.accessToken\?$IDENT\.replace\()"/home"(\):$IDENT\(!1\)\)\}\))""",
)

internal fun isValidStartTab(value: String?): Boolean =
    value?.trim() in VALID_START_TABS

internal fun defaultStartTabToggle(defaultRoute: String = "/home"): AkiraToggleSpec {
    val safeRoute = if (defaultRoute in VALID_START_TABS) defaultRoute else "/home"
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_DEFAULT_START_TAB,
        title = "Default start tab",
        description = "Open a chosen tab directly on cold app launch when signed in",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        requiresReload = true,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_DEFAULT_START_TAB_ROUTE,
                title = "Start tab",
                defaultValue = safeRoute,
                choices = listOf(
                    AkiraChoiceSpec("Home", "/home"),
                    AkiraChoiceSpec("Code Duel", "/duel"),
                    AkiraChoiceSpec("Daily Quests", "/daily-quests"),
                    AkiraChoiceSpec("League", "/league"),
                    AkiraChoiceSpec("Profile", "/profile"),
                    AkiraChoiceSpec("Advent", "/advent"),
                ),
            ),
        ),
    )
}

internal val DEFAULT_START_TAB_TOGGLE: AkiraToggleSpec = defaultStartTabToggle()

internal fun defaultStartTabRules(defaultRoute: String = "/home"): List<ChunkRule> {
    val safeRoute = if (defaultRoute in VALID_START_TABS) defaultRoute else "/home"
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_DEFAULT_START_TAB,
        defaultEnabled = true,
    )
    val routeExpr = AkiraRuntime.stringExpr(
        AkiraRuntime.SUBKEY_DEFAULT_START_TAB_ROUTE,
        safeRoute,
    )
    val allowedRoutesJs = VALID_START_TABS.joinToString(prefix = "[", postfix = "]") {
        "\"${AkiraRuntime.jsEscape(it)}\""
    }

    return listOf(
        ChunkRule(
            id = "DefaultStartTab.coldStartRedirect",
            prefilter = {
                it.contains("fetchAuthSession") &&
                    it.contains("""replace("/home")""")
            },
            regex = COLD_START_HOME_REDIRECT_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val resolvedTarget =
                    "((__r=>$enabledCheck&&$allowedRoutesJs.includes(__r)?__r:\"/home\")(String($routeExpr)))"
                "${match.groupValues[1]}$resolvedTarget${match.groupValues[3]}"
            },
        ),
    )
}

@Suppress("unused")
val defaultStartTabPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Can be changed in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val startTab by stringOption(
        key = "startTab",
        default = "/home",
        values = mapOf(
            "Home (Default)" to "/home",
            "Code Duel" to "/duel",
            "Daily Quests" to "/daily-quests",
            "League" to "/league",
            "Profile" to "/profile",
            "Advent" to "/advent",
        ),
        title = "Start tab",
        description = "Initial tab opened on cold launch when signed in (can also be changed in Settings -> W3Schools patches).",
        validator = { isValidStartTab(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val resolvedRoute = startTab?.trim()?.takeIf { it in VALID_START_TABS } ?: "/home"
        JsChunkWorkspace.registerToggle(defaultStartTabToggle(resolvedRoute))
        JsChunkWorkspace.registerRules(PATCH_NAME, defaultStartTabRules(resolvedRoute))
    }
}
