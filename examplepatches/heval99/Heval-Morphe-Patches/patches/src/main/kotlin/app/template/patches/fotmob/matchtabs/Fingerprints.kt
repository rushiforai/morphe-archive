package app.template.patches.fotmob.matchtabs

import app.morphe.patcher.Fingerprint

/**
 * The match page's tab list builder (243: dg8.invokeSuspend, a coroutine of the match view model): it
 * adds one tab descriptor per tab, each built with its key string ("Facts", "Ltc", "Lineup", "Table",
 * "Stats", "Playoff", "H2H", "Odds"), and publishes the list. Those keys and the odds log line are the
 * anchors; no other method has them.
 */
internal object MatchTabsBuilderFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("Should show odds tab, building url", "Facts", "Ltc", "Lineup", "Table", "Stats", "Playoff", "H2H", "Odds"),
)
