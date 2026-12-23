package io.github.jordanwoodson.patches.twitch.chatbars

import io.github.jordanwoodson.patches.twitch.player.HIDE_BUTTON
import io.github.jordanwoodson.patches.twitch.player.SELECTED_MODES
import io.github.jordanwoodson.patches.twitch.player.chatModeButton
import io.github.jordanwoodson.patches.twitch.shared.Element
import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesEdit
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.HermesOp
import io.github.jordanwoodson.patches.twitch.shared.JsArray
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File

/**
 * The React Native theatre's half of Hide chat mode button, Chat mode button: selected modes only, Hide landscape chat
 * header and Hide chat input: runs the edited bytecode of the pinned stock bundle with each setting off (Twitch's
 * bytes) and on.
 *
 * Usage: ChatModeHermesProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    bundle.chatModeButton()
    bundle.hideChatColumnHeader()
    bundle.hideChatInput()
    check(bundle.edits.none { it.defaultEnabled } && bundle.preview().contentEquals(stock)) { "a setting starts on" }
    selectedModes(bundle, stock)
    chatModeButtonHidden(bundle, stock)
    columnHeader(bundle, stock)
    composer(bundle, stock)
}

private fun written(stock: ByteArray, edits: List<HermesEdit>, value: String = "1") = stock.copyOf().also { bytes ->
    edits.forEach { (it.values?.get(value) ?: it.replacement).copyInto(bytes, it.offset) }
}

private const val COLUMN = "column-chat"
private const val OVERLAY = "one-chat"
private const val HIDDEN = "no-chat"

/** useTheatreLayoutMode, rendered again after every tap: the button's next mode and the mode a tap goes to. */
private fun selectedModes(bundle: HermesBundle, stock: ByteArray) {
    val edits = bundle.edits.filter { it.key == SELECTED_MODES }
    check(edits.size == 4) { "${edits.size} selected modes edits" }
    val all = listOf(OVERLAY, COLUMN, HIDDEN)
    val shapes = listOf(all, listOf(OVERLAY, COLUMN), listOf(COLUMN, HIDDEN), listOf(OVERLAY, HIDDEN), listOf(COLUMN), emptyList())
    for (enabled in shapes) {
        val chosen = if (enabled.size < 2) all else enabled
        check(taps(bundle, stock, all, enabled, button = true) == tour(all)) { "Twitch's button with $enabled checked" }
        check(taps(bundle, written(stock, edits), all, enabled, button = true) == tour(chosen)) { "the button with $enabled checked" }
        for (bytes in listOf(stock, written(stock, edits))) {
            check(taps(bundle, bytes, all, enabled, button = false) == tour(chosen, button = false)) { "a double tap with $enabled checked" }
        }
    }
    // The two memo edits belong together: with neither, the button would keep announcing the old mode after a
    // checkbox changed; one alone only makes the hook work it out at every render.
    val (memo, search) = edits.partition { it.original[0] == 0xd6.toByte() || it.original[0] == 0x60.toByte() }
    check(memo.size == 2 && taps(bundle, written(stock, edits), all, all, button = true, then = listOf(OVERLAY, COLUMN)).first().second == OVERLAY)
    for (left in search.map { listOf(it) } + listOf(memo)) {
        val works = runCatching { taps(bundle, written(stock, edits - left), all, all, button = true, then = listOf(OVERLAY, COLUMN)) }
        check(works.getOrNull() != taps(bundle, written(stock, edits), all, all, button = true, then = listOf(OVERLAY, COLUMN))) {
            "leaving out ${left.map { it.offset }} changes nothing"
        }
    }
    println("PASS: Chat mode button: selected modes only off: the button goes through all three modes, a double tap through the checked ones")
    println("PASS: Chat mode button: selected modes only on: the button goes through the checked modes, or all with fewer than two; " +
        "leaving out an edit fails")
}

/** From chat beside the video: per tap, the mode it leads to and, for the button, the one it had announced. */
private fun tour(modes: List<String>, button: Boolean = true): List<Pair<String, String?>> {
    var at = modes.indexOf(COLUMN)
    return List(4) { at = (at + 1) % modes.size; modes[at] to modes[at].takeIf { button } }
}

/** Four taps; the checkboxes change from [enabled] to [then] between the first two renders. */
private fun taps(bundle: HermesBundle, bytes: ByteArray, all: List<String>, enabled: List<String>, button: Boolean,
                 then: List<String> = enabled): List<Pair<String, String?>> {
    val machine = HermesMachine(bundle, bytes)
    val states = mutableListOf<Any?>()
    var hook = 0
    machine.names["useState"] = Fn("useState") { _, a ->
        val index = hook++
        if (index == states.size) states += a[0]
        JsArray(mutableListOf(states[index], Fn("setState") { _, value ->
            states[index] = (value[0] as? Fn)?.call?.invoke(Undefined, listOf(states[index])) ?: value[0]
            Undefined
        }))
    }
    machine.names["default"] = Fn("slicedToArray") { _, a -> a[0] }
    val modes = JsArray(all.toMutableList())
    val module = Env(label = "module").apply { slots[4] = modes }
    val props = JsObject("isPortrait" to false, "initialChatMode" to COLUMN, "persistedChatMode" to Undefined,
        "cycleableModes" to modes, "enabledModes" to JsArray(enabled.toMutableList()), "onChatModePersist" to Undefined, "onCycleSideEffects" to Undefined)
    fun render(): JsObject {
        hook = 0
        return machine.invoke(bundle.function("useTheatreLayoutMode"), module, props) as JsObject
    }
    render()
    if (then != enabled) props.props["enabledModes"] = JsArray(then.toMutableList())
    var layout = render()
    return List(4) {
        val announced = layout["buttonNextMode"] as String
        (layout["cycleChatMode"] as Fn).call(Undefined, listOf(if (button) JsObject("useShortcuts" to false) else JsObject()))
        layout = render()
        // Twitch's memo cache gives the same answer again.
        check(render()["buttonNextMode"] == layout["buttonNextMode"])
        layout["chatMode"] as String to announced.takeIf { button }
    }
}

/** PlayerControlsOverlay: its read of onChatModeCycle, then the check in front of the chat mode button. */
private fun chatModeButtonHidden(bundle: HermesBundle, stock: ByteArray) {
    val edits = bundle.edits.filter { it.key == HIDE_BUTTON }
    val controls = bundle.function("PlayerControlsOverlay")
    val code = bundle.instructions(controls)
    val read = code.single(bundle.reads("onChatModeCycle"))
    val label = code.single { it.stringLoaded()?.let(bundle::string) == "player-controls-chat-mode" ||
        (it.op == HermesOp.NEW_OBJECT_WITH_BUFFER || it.op == HermesOp.NEW_OBJECT_WITH_BUFFER_LONG) &&
            bundle.objectKeys(it).contains("testID") && literals(bundle, it).contains("player-controls-chat-mode") }
    val check = code.last { it.offset < label.offset && (it.op == HermesOp.JMP_FALSE || it.op == HermesOp.JMP_FALSE + 1) &&
        it.bytes.last() == read.bytes[1] }
    val after = check.offset + check.bytes.size
    check(check.target()!! > label.offset) { "the check doesn't jump past the button" }
    for (on in listOf(false, true)) for (cycles in listOf(false, true)) {
        val machine = HermesMachine(bundle, if (on) written(stock, edits) else stock)
        val r = machine.opaqueRegisters(controls)
        r[read.u8(2)] = JsObject("onChatModeCycle" to if (cycles) Fn("cycle") { _, _ -> Undefined } else Undefined)
        machine.run(controls, read.offset, read.offset + read.bytes.size, r, null)
        machine.run(controls, check.offset, setOf(after, check.target()!!), r, null)
        check((machine.stopped == after) == (cycles && !on)) { "button drawn: ${machine.stopped == after} (switch $on, landscape $cycles)" }
    }
    println("PASS: Hide chat mode button: the landscape controls draw it only with the switch off")
}

private fun literals(bundle: HermesBundle, literal: io.github.jordanwoodson.patches.twitch.shared.HermesInstruction): List<Any?> =
    if (literal.op == HermesOp.NEW_OBJECT_WITH_BUFFER) bundle.literalValues(literal.u16(4), bundle.objectKeys(literal).size)
    else bundle.literalValues(literal.u32(6), bundle.objectKeys(literal).size)

/** TheatreContent's checks in front of the bar over chat: into its code, or past it with null in its register. */
private fun columnHeader(bundle: HermesBundle, stock: ByteArray) {
    val edits = bundle.edits.filter { it.key == HIDE_HEADER }
    check(edits.size == 1)
    val content = bundle.function("TheatreContent")
    val guard = bundle.chatHeaderGuard(content)
    val bar = guard.at + 16
    val past = bundle.instructions(content).single { it.offset == guard.at + 2 }.target()!!
    for (on in listOf(false, true)) {
        val machine = HermesMachine(bundle, if (on) written(stock, edits) else stock)
        for (first in listOf(true, false)) for (second in listOf(true, false)) for (column in listOf(true, false)) {
            val r = machine.opaqueRegisters(content)
            r[guard.match["first"]] = first
            r[guard.match["second"]] = second
            r[guard.column] = column
            machine.run(content, guard.at, setOf(bar, past), r, null)
            val drawn = machine.stopped == bar
            check(drawn == (first && second && !(on && column))) { "bar drawn: $drawn (switch $on, checks $first $second, beside the video $column)" }
            check(r[guard.match["header"]] == null) { "the bar's register holds ${r[guard.match["header"]]}" }
        }
    }
    println("PASS: Hide landscape chat header: no bar over chat beside the video with the switch on, Twitch's in every other mode")
}

/** ChatArea's composer callback in every layout mode, for each choice. */
private fun composer(bundle: HermesBundle, stock: ByteArray) {
    val edit = bundle.edits.single { it.key == HIDE_INPUT }
    val callback = bundle.functions[edit.functionId]
    val text = bundle.match(callback, "3b mode env slot ${bundle.loadsString("text", "landscape-column-chat")} 17 column mode text")
    for (choice in listOf("0", "1", "2")) for (mode in listOf("portrait", "landscape-column-chat", "landscape-one-chat", "landscape-no-chat")) {
        val bytes = if (choice == "0") stock else written(stock, listOf(edit), choice)
        val machine = HermesMachine(bundle, bytes)
        val chat = Env(Env(label = "module"), "chat").apply { slots[text["slot"]] = mode }
        val result = machine.invoke(callback, chat, false)
        val column = mode == "landscape-column-chat"
        if (choice == "2" || choice == "1" && column) check(result == null) { "$mode with $choice: $result" }
        else {
            val props = (result as Element).props as JsObject
            check(result.type.toString().endsWith("ChatComposerBar") && machine.truth(props["isLandscapeColumn"]) == column) { "$mode with $choice: $props" }
        }
    }
    println("PASS: Hide chat input: Off draws the message box in every mode, In landscape all but beside the video, Always in none")
}
