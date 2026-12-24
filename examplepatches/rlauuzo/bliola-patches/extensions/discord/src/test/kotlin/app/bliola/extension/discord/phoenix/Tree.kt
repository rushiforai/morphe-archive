// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.wire

/** A view Discord creates, with its props by name. */
internal class Node(val kind: String, val props: Map<String, WireValue>, val children: List<Node>)

internal fun node(kind: String, vararg props: Pair<String, WireValue>, children: List<Node> = emptyList()) =
    Node(kind, props.toMap(), children)

/** A chat as Discord draws it: a list with a row for each of [messages], by id, and [content] over it. */
internal fun chatBody(messages: List<String>, content: Node): Node {
    val rows = messages.map { message ->
        val shown = listOf("timestamp", "content").map { node("view", "accessibilityId" to wire("message.$it:$message")) }
        node("view", "accessibilityId" to wire("message-row"), children = shown)
    }
    return node("stack", "accessibilityId" to wire("chat-body"), children = listOf(node("list", children = rows), content))
}

/**
 * Renders [root] as Discord's first batch after Phoenix forgot its views, numbering its views from 1 in depth-first
 * order. Read Discord's views through [Views.all], and the batch Discord gets back, with every edit, in the result.
 */
internal fun render(root: Node): ByteArray {
    val batch = ViewBatch()
    var last = 0
    fun add(node: Node): Int {
        val id = ++last
        batch.create(id, node.kind, node.props)
        val children = node.children.map(::add)
        if (children.isNotEmpty()) batch.children(id, children)
        return id
    }
    add(root)
    val bytes = batch.bytes()
    Views.reset()
    return Views.render(bytes, bytes.size)
}
