package app.template.patches.bold.betting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// Bold's API models keep their names (dk.bold.networking.*): Match carries the bookmaker odds list,
// OddsItem is one bookmaker's 1/X/2 row.
internal const val MATCH = "Ldk/bold/networking/Match;"
internal const val ODDS_ITEM = "Ldk/bold/networking/OddsItem;"

// The match page's odds block binder (6.5.2: dk.bold.matchdetails.q.t()V, R8 name) is the only reader
// of Match.getOdds(). It reads the list, then (data-binding lateinit "binding" check) either shows
// the odds container and inflates one row per OddsItem, or hides the container when the list is null
// or empty.
internal object MatchOddsBinderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("binding"),
    filters = listOf(
        methodCall(definingClass = MATCH, name = "getOdds"),
        methodCall(definingClass = ODDS_ITEM, name = "getOdds1"),
    ),
)
