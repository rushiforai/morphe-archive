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

/**
 * The match activity's fragment attach listener (245: qf8.x, the FragmentOnAttachListener the activity
 * registers after super.onCreate). It logs "Fragment attached: ", moves the pager to the Facts page when
 * that page attaches, and handles the notification requests ("show_lineup"). Those two strings occur
 * together nowhere else. The first parameter is the (R8-renamed) FragmentManager, so only "L" is given.
 */
internal object MatchFragmentAttachFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Landroidx/fragment/app/Fragment;"),
    strings = listOf("Fragment attached: ", "show_lineup"),
)
