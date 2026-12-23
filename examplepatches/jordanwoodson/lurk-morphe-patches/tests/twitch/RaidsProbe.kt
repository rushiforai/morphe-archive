package io.github.jordanwoodson.patches.twitch.raids

import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.HermesOp
import io.github.jordanwoodson.patches.twitch.shared.JsArray
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Opaque
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File

/**
 * Stop raid redirects in the React Native theatre, which an emulator without an account doesn't show: HermesMachine
 * runs the pinned stock bundle's raid code, as Twitch ships it and with the edits, for a viewer who does nothing, who
 * taps Join and who taps Join and then Leave. What counts is who the raid takes along, what the prompt offers and
 * whether Twitch joins by itself. Then each edit is left out once, which some check has to notice.
 *
 * Usage: RaidsProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    bundle.staysUnlessJoined()
    val edits = bundle.edits.toList()
    check(edits.all { it.key == STAY_ON_RAID && !it.defaultEnabled }) { "Stop raid redirects must default off" }
    fun with(chosen: List<io.github.jordanwoodson.patches.twitch.shared.HermesEdit>) =
        stock.copyOf().also { bytes -> chosen.forEach { it.replacement.copyInto(bytes, it.offset) } }

    Raid(bundle, stock).verify(joinedAtFirst = true)
    println("PASS: stock Twitch joins every viewer by itself and takes along whoever didn't leave")
    Raid(bundle, with(edits)).verify(joinedAtFirst = false)
    println("PASS: with Stop raid redirects nobody is joined by Twitch, and only a tap on Join takes the viewer along")
    val unnoticed = edits.filter { missing -> runCatching { Raid(bundle, with(edits - missing)).verify(false) }.isSuccess }
    check(unnoticed.isEmpty()) { "edits no check needs: " + unnoticed.map { bundle.functions[it.functionId].let { f -> "${f.name} #${f.id}" } } }
    println("ok   leaving out any one of the ${edits.size} edits fails a check")
}

private class Raid(val bundle: HermesBundle, val bytes: ByteArray) {
    private var left = JsObject()
    private val effects = mutableListOf<Any?>()
    private val timers = mutableListOf<Any?>()
    private val requests = mutableListOf<String>()
    private val machine = HermesMachine(bundle, bytes).apply {
        names["raidsLeft"] = "raidsLeft"
        names["getStorageValue"] = Fn("getStorageValue") { _, a -> check(a[0] == "raidsLeft"); left }
        names["useStorage"] = Fn("useStorage") { _, a ->
            check(a[0] == "raidsLeft")
            JsObject("value" to left, "isHydrated" to true, "setValue" to Fn("setValue") { _, v -> left = v[0] as JsObject; Undefined })
        }
        names["JOIN_RAID_MUTATION"] = "join"
        names["LEAVE_RAID_MUTATION"] = "leave"
        names["useMutation"] = Fn("useMutation") { _, a ->
            JsArray(Fn(a[0].toString()) { _, _ -> requests += a[0].toString(); JsObject("catch" to Fn("catch") { _, _ -> Undefined }) }, Undefined)
        }
        names["useRef"] = Fn("useRef") { _, a -> JsObject("current" to a.getOrElse(0) { Undefined }) }
        names["useEffect"] = Fn("useEffect") { _, a -> effects += a[0]; Undefined }
        names["useAuthOptional"] = Fn("useAuthOptional") { _, _ -> JsObject("isLoggedIn" to true) }
        names["randomInt"] = Fn("randomInt") { _, _ -> 1 }
        global.props["setTimeout"] = Fn("setTimeout") { _, a -> timers += a[0]; timers.size }
        global.props["clearTimeout"] = Fn("clearTimeout") { _, _ -> Undefined }
    }

    fun verify(joinedAtFirst: Boolean) {
        prompt(joinedAtFirst)
        sheet(joinedAtFirst)
    }

    /** The message in chat. Its hook is rendered again after each tap, as React does when the stored map changes. */
    private fun prompt(joinedAtFirst: Boolean) {
        left = JsObject()
        machine.unmount()
        var hook = render()
        check(joined(hook) == joinedAtFirst) { "the prompt offers ${if (joined(hook)) "Leave" else "Join"}" }
        travels(joinedAtFirst, "a viewer who does nothing")
        // The effects after the first render: Twitch joins a few seconds later, unless the viewer has left by then.
        effects.toList().forEach { machine.call(it, Undefined, emptyList()) }
        check(timers.isNotEmpty() == joinedAtFirst) { "an automatic join is ${if (timers.isEmpty()) "not " else ""}planned" }
        val planned = timers.singleOrNull()
        planned?.let { machine.call(it, Undefined, emptyList()) }
        check(requests == listOfNotNull("join".takeIf { joinedAtFirst })) { "requests $requests" }
        requests.clear()

        fun tap(action: String, joins: Boolean) {
            machine.call(hook[action], Undefined, emptyList())
            check(requests == listOf(action)) { "$action sent $requests" }
            requests.clear()
            hook = render()
            check(joined(hook) == joins) { "after $action the prompt offers ${if (joined(hook)) "Leave" else "Join"}" }
            travels(joins, "a viewer who tapped $action")
        }
        if (joinedAtFirst) tap("leave", joins = false)
        tap("join", joins = true)
        // A joined viewer whose prompt comes back is joined again, as in stock Twitch, but not once they have left.
        effects.clear(); timers.clear()
        machine.unmount(); hook = render()
        effects.toList().forEach { machine.call(it, Undefined, emptyList()) }
        check(timers.size == 1) { "a joined viewer's prompt came back and planned ${timers.size} joins" }
        tap("leave", joins = false)
        machine.call(timers.single(), Undefined, emptyList())
        check(requests.isEmpty()) { "a planned join was sent after leaving" }
    }

    private fun render() = machine.invoke(bundle.function("useRaidParticipation"), Env(label = "raids"), JsObject("raidID" to RAID,
        "creatorID" to "1", "sourceChannelID" to "1", "targetChannelID" to "2", "canParticipate" to true)) as JsObject
    private fun joined(hook: JsObject) = machine.truth(hook["joined"])

    /** The sheet a raid's line in chat opens: its button reads the map, asks for the other state and writes that. */
    private fun sheet(joinedAtFirst: Boolean) {
        left = JsObject()
        val sheet = bundle.function("RaidViewerSheet")
        var joins = joinedAtFirst
        repeat(2) {
            machine.unmount()
            requests.clear()
            machine.invoke(sheet, Env(label = "sheet"), JsObject("event" to JsObject("payload" to JsObject("raidID" to RAID)), "onClose" to Opaque("onClose")))
            // The button's action, the one closure of the sheet that sends a request.
            val action = machine.memoCache(sheet)!!.items.filterIsInstance<Fn>().filter { it.id >= 0 }.last()
            machine.call(action, Undefined, emptyList())
            check(requests == listOf(if (joins) "leave" else "join")) { "the sheet's button sent $requests while joined is $joins" }
            joins = !joins
            travels(joins, "a viewer who used the sheet")
        }
    }

    /** Whether the raid takes the viewer along: the end of the announcement hands over to the jump, which asks again. */
    private fun travels(expected: Boolean, who: String) {
        val service = bundle.functionsNamed("RaidHighlightService").single()
        val end = bundle.closures(service).single { readsMap(it) }
        val going = decides(end, taken = false) { r -> r.setAll("isGoing" to true, "raidID" to RAID) }
        check(going == expected) { "$who is ${if (going) "" else "not "}handed over at the end of the announcement" }
        val carry = bundle.functionsWith(READ).map { it.first }.single { f -> "raid_prompt_execute" in strings(f) }
        val jumps = decides(carry, taken = true) { r -> r.setAll("raidID" to RAID) }
        check(jumps == expected) { "$who is ${if (jumps) "" else "not "}taken along" }
    }

    /**
     * Runs [function] from its read of the map to the test of the entry, and says whether that test jumped ([taken])
     * or not. Every register is an object that has the properties [fill] gives it.
     */
    private fun decides(function: HermesFunction, taken: Boolean, fill: (MutableMap<Int, Any?>) -> Unit): Boolean {
        val code = bundle.instructions(function)
        val read = code.indexOfFirst { it.propertyId() == bundle.stringId("raidsLeft") }
        val lookup = (read until code.size).first { code[it].op == GET_BY_VAL }
        // The entry or its negation, whichever a jump tests.
        val negated = code[lookup + 1].u8(1)
        val test = (lookup + 1 until code.size).first {
            code[it].op in HermesOp.JMP_TRUE..HermesOp.JMP_FALSE + 1 && code[it].bytes.last().toInt() in listOf(code[lookup].u8(1), negated)
        }
        val registers = mutableMapOf<Int, Any?>()
        (0 until function.frameSize).forEach { registers[it] = JsObject() }
        fill(registers)
        // getStorageValue(raidsLeft): the callee and `this` are read before the slice starts.
        val call = code[read + 1]
        registers[call.u8(2)] = machine.names["getStorageValue"]
        registers[call.u8(3)] = Undefined
        registers[code[read].u8(2)] = Opaque("storage")
        val target = code[test].target()!!
        val next = code[test + 1].offset
        machine.run(function, code[read].offset, setOf(target, next), registers, Env(label = "raids"))
        return (machine.stopped == target) == taken
    }

    private fun MutableMap<Int, Any?>.setAll(vararg values: Pair<String, Any?>) = keys.toList().forEach { this[it] = JsObject(*values) }
    private fun readsMap(function: HermesFunction) = bundle.instructions(function).any { it.propertyId() == bundle.stringId("raidsLeft") }
    private fun strings(function: HermesFunction) = bundle.instructions(function).mapNotNull { it.stringLoaded() }.map { bundle.strings[it] }
    private val READ = "45 ?? ?? ?? ${bundle.id16("raidsLeft")}"

    private companion object {
        const val RAID = "raid-1"
        const val GET_BY_VAL = 0x5d
    }
}
