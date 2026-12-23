package io.github.jordanwoodson.patches.twitch.analytics

import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File
import java.security.MessageDigest

/**
 * The React Native half of Disable analytics on the pinned stock bundle: the Spade reporter's queue and its sender
 * return undefined without reading anything, and turning the edits back restores the bundle byte for byte. Before that,
 * the damaged bundles and the edits HermesBundle has to refuse.
 *
 * Usage: PrivacyHermesProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    fun rejects(what: String, block: () -> Unit) = check(runCatching(block).isFailure) { "accepted $what" }
    rejects("a truncated bundle") { HermesBundle(stock.copyOf(100)) }
    rejects("another bytecode version") { HermesBundle(stock.copyOf().also { it[8] = 98 }) }
    rejects("a changed byte") { HermesBundle(stock.copyOf().also { it[500] = (it[500].toInt() xor 1).toByte() }) }
    rejects("a missing function name") { bundle.function("missing") }
    rejects("an ambiguous function name") { bundle.function("get") }

    val sinks = bundle.spadeSinks()
    rejects("a replacement of another length") {
        bundle.replace(sinks.first(), "invalid", sinks.first().body.copyOf(1), byteArrayOf(1, 2))
    }
    bundle.stopSpadeReporter("disable_analytics")
    rejects("two edits of the same bytes") { bundle.returnUndefined(sinks.first(), "overlap") }
    check(bundle.edits.size == 2 && bundle.edits.all { it.key == "disable_analytics" })

    // Twitch's functions read the reporter's environment, which the machine has none of; the edited ones don't.
    for (sink in sinks) {
        val event = JsObject("name" to "minute-watched")
        rejects("Twitch's ${sink.name} without the reporter") { HermesMachine(bundle, stock).invoke(sink, Env(), event) }
        check(HermesMachine(bundle, bundle.preview()).invoke(sink, Env(), event) === Undefined) { "${sink.name} still runs" }
    }

    val patched = bundle.preview()
    fun footer(bytes: ByteArray) = MessageDigest.getInstance("SHA-1").digest(bytes.copyOfRange(0, bytes.size - 20))
    check(patched.size == stock.size && footer(patched).contentEquals(patched.copyOfRange(patched.size - 20, patched.size)))
    bundle.edits.forEach { it.original.copyInto(patched, it.offset) }
    check(footer(patched).copyInto(patched, patched.size - 20).contentEquals(stock)) { "the edits don't turn back" }
    println("PASS: Disable analytics: Spade's enqueue and flush return at once; damaged bundles and unsafe edits are refused")
}
