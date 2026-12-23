package io.github.jordanwoodson.patches.twitch.home

import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File

/**
 * No automatic feed refresh on React Native Home, whose feed needs an account: HermesMachine renders the pinned stock
 * bundle's useFeedStaleRefresh as React does when the app goes to the background and comes back, with Twitch's code and
 * with the edit, and counts how often the feed is loaded again.
 *
 * Usage: FeedRefreshProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    bundle.keepFeedOnReturn()
    val edit = bundle.edits.single()
    check(edit.key == NO_FEED_REFRESH && !edit.defaultEnabled) { "No automatic feed refresh must default off" }
    val edited = stock.copyOf().also { edit.replacement.copyInto(it, edit.offset) }

    check(returns(bundle, stock, stale = true) == 1) { "stock Twitch no longer reloads an old feed on return" }
    check(returns(bundle, stock, stale = false) == 0) { "stock Twitch reloads a new feed on return" }
    println("PASS: stock Twitch loads React Native Home again when the app returns to an old feed")
    check(returns(bundle, edited, stale = true) == 0) { "an old feed is still loaded again" }
    println("PASS: with No automatic feed refresh the feed stays")
}

/** How often the feed loads again after the app was left and opened again. */
private fun returns(bundle: HermesBundle, bytes: ByteArray, stale: Boolean): Int {
    var loads = 0
    val refs = mutableListOf<JsObject>()
    var ref = 0
    val effects = mutableListOf<Any?>()
    val machine = HermesMachine(bundle, bytes).apply {
        // A component's refs are the same objects in every render.
        names["useRef"] = Fn("useRef") { _, a -> refs.getOrElse(ref) { JsObject("current" to a[0]).also(refs::add) }.also { ref++ } }
        names["useEffectEvent"] = Fn("useEffectEvent") { _, a -> a[0] }
        names["useEffect"] = Fn("useEffect") { _, a -> effects += a[0]; Undefined }
    }
    val isStale = Fn("isStale") { _, _ -> stale }
    val refresh = Fn("refresh") { _, _ -> loads++; Undefined }
    for (foreground in listOf(true, false, true)) {
        ref = 0
        effects.clear()
        machine.invoke(bundle.function("useFeedStaleRefresh"), Env(label = "refresh"), JsObject("enabled" to true,
            "appForegrounded" to foreground, "feedShown" to true, "isStale" to isStale, "refresh" to refresh))
        effects.forEach { machine.call(it, Undefined, emptyList()) }
    }
    return loads
}
