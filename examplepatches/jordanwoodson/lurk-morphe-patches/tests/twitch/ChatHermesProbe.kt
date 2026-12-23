package io.github.jordanwoodson.patches.twitch.chat

import io.github.jordanwoodson.patches.twitch.shared.Element
import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.JsArray
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File

/**
 * Runs the edited bytecode of the pinned stock bundle for two chat switches: CohostButtonComponent for Hide shared chat
 * label, and useChatHistoryLines for Reload chat history, each with the switch off (Twitch's bytes) and on.
 *
 * Usage: ChatHermesProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    bundle.hideSharedChatLabel()
    bundle.reloadChatHistory()
    check(bundle.edits.map { it.key to it.defaultEnabled }.toSet() == setOf(HIDE_SHARED_CHAT_LABEL to false, RELOAD_CHAT_HISTORY to true))
    check(bundle.edits.size == 2) { "expected two edits, found ${bundle.edits.size}" }
    sharedChatLabel(bundle, stock)
    chatHistory(bundle, stock)
}

private fun patched(bundle: HermesBundle, stock: ByteArray, key: String) = stock.copyOf().also { bytes ->
    bundle.edits.filter { it.key == key }.forEach { it.replacement.copyInto(bytes, it.offset) }
}

private fun user(id: String) = JsObject("user" to JsObject("id" to id))

/** The label under the player, from who is live with the channel and which channels share its chat. */
private fun sharedChatLabel(bundle: HermesBundle, stock: ByteArray) {
    val own = user("1")
    val guest = user("2")
    val sharing = user("3")
    // collaborators, sharedChatParticipantIDs, Twitch's label, whether the switch hides it
    val cases = listOf(
        Case(listOf(own, guest), emptyList(), "Live With", false),
        Case(listOf(own, sharing, guest), listOf("1", "3"), "Sharing Chat With", true),
        Case(listOf(own, sharing), listOf("1", "3"), "Live and Sharing Chat With", true),
    )
    for (on in listOf(false, true)) {
        val machine = HermesMachine(bundle, if (on) patched(bundle, stock, HIDE_SHARED_CHAT_LABEL) else stock)
        machine.names["useIntl"] = Fn("useIntl") { _, _ -> JsObject("formatMessage" to Fn("formatMessage") { _, a -> (a[0] as JsObject)["defaultMessage"] }) }
        fun arrays(items: List<Any?>) = JsArray(items.toMutableList())
        val component = bundle.function("CohostButtonComponent")
        val module = Env(label = "module")
        // The same component through every state, so its memo cache is Twitch's; then once more in the first state.
        for (case in cases + cases.first()) {
            val result = machine.invoke(component, module, JsObject("channelID" to "1", "channelDisplayName" to "Channel",
                "collaborators" to arrays(case.collaborators), "sharedChatParticipantIDs" to arrays(case.sharing),
                "buttonSize" to "small", "onCollaborationPress" to Undefined))
            if (on && case.shared) check(result == null) { "${case.label}: still rendered $result" }
            else check(texts(result) == listOf(case.label)) { "${case.label}: rendered ${texts(result)}" }
        }
        println("PASS: Hide shared chat label ${if (on) "on: only \"Live With\" is rendered" else "off: Twitch's three labels are rendered"}")
    }
}

private class Case(val collaborators: List<JsObject>, val sharing: List<String>, val label: String, val shared: Boolean)

/** The strings among an element's children, in order. */
private fun texts(node: Any?): List<String> = when (node) {
    is Element -> (node.props as? JsObject)?.get("children")?.let(::texts).orEmpty()
    is JsArray -> node.items.flatMap(::texts)
    is String -> listOf(node)
    else -> emptyList()
}

/** The options useChatHistoryLines gives Apollo's useQuery. */
private fun chatHistory(bundle: HermesBundle, stock: ByteArray) {
    for (on in listOf(false, true)) {
        val machine = HermesMachine(bundle, if (on) patched(bundle, stock, RELOAD_CHAT_HISTORY) else stock)
        val asked = mutableListOf<JsObject>()
        machine.names["useQuery"] = Fn("useQuery") { _, a -> asked += a[1] as JsObject; JsObject("data" to Undefined, "loading" to true) }
        machine.names["usePlatformOrNull"] = Fn("usePlatformOrNull") { _, _ -> null }
        val hook = bundle.function("useChatHistoryLines")
        for (loggedIn in listOf(true, false)) {
            val result = machine.invoke(hook, Env(label = "module"), JsObject("channelLogin" to "channel", "channelID" to "1",
                "hasChannel" to true, "isLoggedIn" to loggedIn, "prependHistory" to Undefined)) as JsObject
            check(result["settled"] == false && result["received"] == false) { "loading result $result" }
            val options = asked.last()
            val variables = options["variables"] as JsObject
            check(variables["channelLogin"] == "channel" && variables["channelID"] == "1" && options["skip"] == !loggedIn) { "options $options" }
            val expected = if (on) listOf("variables", "skip", "fetchPolicy") else listOf("variables", "skip")
            check(options.props.keys.toList() == expected) { "options $options" }
            if (on) check(options["fetchPolicy"] == "network-only") { "options $options" }
        }
        println("PASS: Reload chat history ${if (on) "on: the query always asks the server" else "off: Twitch's query, answered from the cache"}")
    }
}
