package app.template.patches.fotmob.pagetabs

import app.morphe.patcher.Fingerprint

/**
 * The league page's tab list builder (245: ff7.emit, a flow collector of the league view model): one tab
 * descriptor per tab, each with its key string, then the lookup of the tab the page was opened for.
 */
internal object LeagueTabsBuilderFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "L"),
    strings = listOf("KNOCKOUT", "TABLE", "FIXTURES", "PLAYER_STATS", "TEAM_STATS", "SEASONS", "TOTW4"),
)

/** The team page's tab list builder (245: p9e.emit, a merged flow collector class; this branch emits the list). */
internal object TeamTabsBuilderFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "L"),
    strings = listOf("Overview", "News", "Matches", "Table", "Stats", "Squad", "Trophies", "Transfers"),
)

/** The player page's tab list builder (245: bsd.a0): the Profile tab alone while the player loads. */
internal object PlayerTabsBuilderFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Lcom/fotmob/models/SquadMember;"),
    strings = listOf("Profile", "Matches", "Stats", "History"),
)

/** The league page's observer (245: ie7.onChanged, four merged ones) that moves the pager to the tab to open. */
internal object LeagueTabsObserverFingerprint : Fingerprint(
    name = "onChanged",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("viewPagerAdapter", "SCROLL_TO_FIXTURES_TAB"),
)

/** The team page's observer (245: bie.onChanged) that hands a new tab list to the pager adapter. */
internal object TeamTabsObserverFingerprint : Fingerprint(
    name = "onChanged",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("fragmentFactories: %s", "SCROLL_TO_TROPHIES_TAB"),
)

/** The player page's observer (245: trd.onChanged) that hands a new tab list to the pager adapter. */
internal object PlayerTabsObserverFingerprint : Fingerprint(
    name = "onChanged",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("fragmentList: %s", "ColorOnChanged: %s"),
)
