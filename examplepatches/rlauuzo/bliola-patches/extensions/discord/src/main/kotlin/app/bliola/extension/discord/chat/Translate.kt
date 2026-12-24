// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Translate")

package app.bliola.extension.discord.chat

import android.content.Context
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.application
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.rest.Logout1
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.color
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.paragraphs
import app.reseam.discord.phoenix.ui.spans
import app.reseam.discord.phoenix.ui.view
import java.util.Locale

private const val MAX_MESSAGES = 1000
private const val CHATS = "chats"
private const val TRANSLATE_MESSAGE = "bliola.translate-message"
private const val TRANSLATE_CHAT = "bliola.translate-chat"
private const val ICON = "ic_mana_globe_earth"

// A masked link keeps its label, the one group here.
private val MARKUP = Regex(
    listOf(
        """```[\s\S]*?```""", """`[^`\n]+`""", """\|\|[\s\S]*?\|\|""",
        """\[([^\]\n]+)\]\(<?https?://[^)\s]+\)""", """<?https?://[^\s>]+>?""",
        """<(?:a?:\w+:|@[!&]?|#|/[^:>\n]+:)\d+>""", """<t:-?\d+(?::\w)?>""", """<id:\w+>"""
    ).joinToString("|")
)
private val SPACES = Regex("""[ \t]+""")

private data class Content(val channel: String, val text: String)

fun translateMessages(switch: Switch) {
    val preferences = application.getSharedPreferences("bliola-translate", Context.MODE_PRIVATE)
    translateMessages(
        switch,
        Translator(),
        saved = preferences.getStringSet(CHATS, null).orEmpty().toSet(),
        save = { preferences.edit().putStringSet(CHATS, it).apply() }
    )
}

/**
 * Shows a translation under the messages you translate and under every message of the chats you translate, which
 * [save] keeps between launches. It applies after a restart because it reads every message Discord's gateway sends,
 * and one that Phoenix already had when the switch turned on would stay unknown.
 */
internal fun translateMessages(switch: Switch, translator: Translator, saved: Set<String>, save: (Set<String>) -> Unit) {
    // Each chat with the account that translates it, so another account does not.
    var chats = saved
    // A message's own choice wins over its chat's.
    val chosen = HashMap<String, Boolean>()
    // Outside the switch, so a logout forgets the chats while it is off too.
    Rest.edit(Logout1) {
        chats = emptySet()
        chosen.clear()
        save(chats)
    }
    switch.gated {
        val mutedColor = followTimestampColor()
        val messages = Recent<String, Content>(MAX_MESSAGES)
        var account: String? = null

        // Null until Discord tells whose chat it is, which may be after its first messages.
        fun chat(message: Content) = account?.let { "$it/${message.channel}" }
        fun isTranslated(id: String, message: Content) = chosen[id] ?: (chat(message) in chats)

        Gateway.on(Ready) { ready ->
            account = ready.json.optJSONObject("user")?.opt("id") as? String
            Views.refresh()
            true
        }
        Messages.edit { message ->
            val json = message.json
            // Draft preview shows a draft, which you have yet to send to anyone, as an ephemeral message.
            if (json.isEphemeral()) return@edit
            val channel = json.opt("channel_id") as? String ?: return@edit
            val text = json.opt("content") as? String ?: return@edit
            if (messages.update(message.id) { Content(channel, text) }) Views.refresh()
        }
        // Turning the switch off stops sending messages at once, not after the restart.
        Phoenix.gated({ switch.saved }) {
            Views.append(MessageContent) { content, id ->
                val message = messages[id]?.takeIf { isTranslated(id, it) } ?: return@append null
                translatable(message.text)?.let { translation(content, translator[it], chosen[id] == true, mutedColor) }
            }
            addToMessageMenu(
                listOf(
                    MenuRow(
                        TRANSLATE_MESSAGE,
                        ICON,
                        label = { id ->
                            messages[id]?.takeIf { translatable(it.text) != null }
                                ?.let { if (isTranslated(id, it)) "Hide translation" else "Translate message" }
                        },
                        press = { id -> messages[id]?.let { chosen[id] = !isTranslated(id, it) } }
                    ),
                    MenuRow(
                        TRANSLATE_CHAT,
                        ICON,
                        label = { id -> messages[id]?.let(::chat)?.let { if (it in chats) "Stop translating chat" else "Translate chat" } },
                        press = { id ->
                            messages[id]?.let(::chat)?.let { chats = if (it in chats) chats - it else chats + it }
                            save(chats)
                        }
                    )
                )
            )
        }
    }
}

/**
 * What to translate of a message's [content], or null when nothing is left. Code, links, mentions, custom emoji and
 * timestamps stay in the original above its translation, and so do spoilers, which a translation would give away.
 */
internal fun translatable(content: String): String? =
    content.replace(MARKUP) { it.groupValues[1] + " " }.replace(SPACES, " ").trim().takeIf { it.any(Char::isLetter) }

// A translated chat shows only translations and failures, and a message you [asked] for shows what became of it too.
private fun translation(content: View, translation: Translation, asked: Boolean, mutedColor: (View) -> Long?): Copy? {
    val label = when (translation) {
        is Translation.Done -> "Translated from ${Locale.forLanguageTag(translation.from).getDisplayLanguage(Locale.ENGLISH)}"
        Translation.Failed -> "Couldn't translate, trying again soon"
        Translation.Pending -> "Translating…".takeIf { asked }
        Translation.Unneeded -> "Nothing to translate".takeIf { asked }
    } ?: return null
    val translated = (translation as? Translation.Done)?.text
    val text = content.find(TEXT) ?: return null
    return copy(text) {
        edit(text) {
            accessibilityLabel = listOfNotNull(label, translated).joinToString("\n")
            spans = listOfNotNull(textSpan(label, mutedColor(text)), translated?.let { textSpan("\n$it", text.color) })
            paragraphs = emptyList()
        }
    }
}
