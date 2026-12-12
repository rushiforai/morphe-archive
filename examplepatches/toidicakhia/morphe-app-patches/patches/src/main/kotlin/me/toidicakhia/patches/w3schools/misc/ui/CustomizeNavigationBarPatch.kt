// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/CustomizeNavigationBarPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Customize navigation bar"

private val BOTTOM_TAB_BAR_REGEX = Regex(
    """(role:"tablist",children:\[\(0,$IDENT\.jsx\)\($IDENT,\{href:"/home",icon:"home",label:"Home / Learning path"\}\),)""" +
        """(($IDENT)\?(\(0,$IDENT\.jsx\)\($IDENT,\{href:"/duel",icon:"clash",label:"Code Clash"\}\)):(\(0,$IDENT\.jsx\)\($IDENT,\{href:"/weekly-quests",icon:"quests",label:"Weekly quests"\}\)))""" +
        """(,(?:$IDENT\?\(0,$IDENT\.jsx\)\($IDENT,\{href:"/advent"[^}]*\}\):null,)?)""" +
        """(($IDENT\|\|$IDENT)\?null:(\(0,$IDENT\.jsx\)\($IDENT,\{href:"/league",icon:"leaderboard",label:"Leaderboard",alsoSelectedOn:\3\?\["/weekly-quests"\]:void 0\}\)))""",
)

private val SIDE_NAV_REGEX = Regex(
    """(label:"Adventure"\}\),)""" +
        """($IDENT\?\(0,$IDENT\.jsx\)\($IDENT,\{href:"/duel",icon:\(0,$IDENT\.jsx\)\($IDENT\.ClashTabIcon,\{\}\),label:"Code Clash"\}\):null)""" +
        """,($IDENT\|\|$IDENT\?null:\(0,$IDENT\.jsx\)\($IDENT,\{href:"/league",icon:\(0,$IDENT\.jsx\)\($IDENT\.LeaderboardTabIcon,\{\}\),label:"League"\}\))""" +
        """,(\(0,$IDENT\.jsx\)\($IDENT,\{href:"/weekly-quests",icon:\(0,$IDENT\.jsx\)\($IDENT\.QuestsTabIcon,\{\}\),label:"Weekly Quests"\}\))""" +
        """(,(?:$IDENT\?\(0,$IDENT\.jsx\)\($IDENT,\{href:"/advent"[\s\S]{0,160}?label:"Advent"[^}]*\}\):null,)?)""" +
        """(\(0,$IDENT\.jsx\)\($IDENT,\{href:\(0,$IDENT\.getPathfinderExamsUrl\)\(\),icon:\(0,$IDENT\.jsx\)\($IDENT,\{\}\),label:"Certificates"\}\))""",
)

internal fun focusNavigationToggle(
    hideClashAndQuests: Boolean = true,
    hideLeaderboard: Boolean = true,
    hideCertificates: Boolean = true,
): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_FOCUS_NAVIGATION,
    title = "Focus navigation",
    description = "Hide selected competitive and promotional navigation tabs",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
    requiresReload = true,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_FOCUS_NAV_CLASH,
            title = "Hide Code Clash & Quests",
            defaultBoolean = hideClashAndQuests,
        ),
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_FOCUS_NAV_LEAGUE,
            title = "Hide Leaderboard / League",
            defaultBoolean = hideLeaderboard,
        ),
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_FOCUS_NAV_CERTS,
            title = "Hide Certificates (tablet)",
            defaultBoolean = hideCertificates,
        ),
    ),
)

internal val FOCUS_NAVIGATION_TOGGLE: AkiraToggleSpec = focusNavigationToggle()

internal fun customizeNavigationBarRules(
    hideClashAndQuests: Boolean = true,
    hideLeaderboard: Boolean = true,
    hideCertificates: Boolean = true,
): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_FOCUS_NAVIGATION,
        defaultEnabled = true,
    )
    val hideClashExpr = "($enabledCheck&&${AkiraRuntime.enabledExpr(AkiraRuntime.SUBKEY_FOCUS_NAV_CLASH, hideClashAndQuests)})"
    val hideLeagueExpr = "($enabledCheck&&${AkiraRuntime.enabledExpr(AkiraRuntime.SUBKEY_FOCUS_NAV_LEAGUE, hideLeaderboard)})"
    val hideCertsExpr = "($enabledCheck&&${AkiraRuntime.enabledExpr(AkiraRuntime.SUBKEY_FOCUS_NAV_CERTS, hideCertificates)})"

    return listOf(
        ChunkRule(
            id = "CustomizeNavigationBar.bottomTabBar",
            prefilter = {
                it.contains("Home / Learning path") &&
                    it.contains("Code Clash") &&
                    it.contains("Leaderboard")
            },
            regex = BOTTOM_TAB_BAR_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val prefix = match.groupValues[1]
                val clashSlot = match.groupValues[2]
                val clashCond = match.groupValues[3]
                val questsEl = match.groupValues[5]
                val midSep = match.groupValues[6]
                val leagueHideCond = match.groupValues[8]
                val leagueEl = match.groupValues[9]

                val newClashSlot = "($hideClashExpr?null:($clashSlot))"
                val newLeagueSlot = "$leagueHideCond?null:($hideLeagueExpr?($hideClashExpr?null:($clashCond?$questsEl:null)):$leagueEl)"

                "$prefix$newClashSlot$midSep$newLeagueSlot"
            },
        ),
        ChunkRule(
            id = "CustomizeNavigationBar.sideNav",
            prefilter = {
                it.contains("ClashTabIcon") &&
                    it.contains("LeaderboardTabIcon") &&
                    it.contains("getPathfinderExamsUrl")
            },
            regex = SIDE_NAV_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val prefix = match.groupValues[1]
                val clashItem = match.groupValues[2]
                val leagueItem = match.groupValues[3]
                val questsItem = match.groupValues[4]
                val midSep = match.groupValues[5]
                val certsItem = match.groupValues[6]

                val newClash = "($hideClashExpr?null:($clashItem))"
                val newLeague = "($hideLeagueExpr?null:($leagueItem))"
                val newQuests = "($hideClashExpr?null:$questsItem)"
                val newCerts = "($hideCertsExpr?null:$certsItem)"

                "$prefix$newClash,$newLeague,$newQuests$midSep$newCerts"
            },
        ),
    )
}

@Suppress("unused")
val customizeNavigationBarPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Initial choices can be toggled live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val hideClashAndQuests by booleanOption(
        key = "hideClashAndQuests",
        default = true,
        title = "Hide Code Clash & Quests",
        description = "Initial default for hiding Code Clash and Weekly Quests tabs (can also be toggled live in Settings -> W3Schools patches).",
    )

    val hideLeaderboard by booleanOption(
        key = "hideLeaderboard",
        default = true,
        title = "Hide Leaderboard / League",
        description = "Initial default for hiding Leaderboard / League tabs while preserving Weekly Quests access if Code Clash & Quests stay visible.",
    )

    val hideCertificates by booleanOption(
        key = "hideCertificates",
        default = true,
        title = "Hide Certificates (tablet/landscape)",
        description = "Initial default for hiding the external Certificates link in the tablet/landscape side navigation.",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val clash = hideClashAndQuests != false
        val league = hideLeaderboard != false
        val certs = hideCertificates != false

        JsChunkWorkspace.registerToggle(
            focusNavigationToggle(
                hideClashAndQuests = clash,
                hideLeaderboard = league,
                hideCertificates = certs,
            ),
        )
        JsChunkWorkspace.registerRules(
            PATCH_NAME,
            customizeNavigationBarRules(
                hideClashAndQuests = clash,
                hideLeaderboard = league,
                hideCertificates = certs,
            ),
        )
    }
}
