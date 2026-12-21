// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Layout")

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.chat.MESSAGE_ROW
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.discord.EmbedType
import app.reseam.discord.phoenix.discord.MessageType
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.MessageReactionAdd
import app.reseam.discord.phoenix.gateway.MessageReactionAddMany
import app.reseam.discord.phoenix.rest.GetQuestPlacement
import app.reseam.discord.phoenix.rest.ListCurrentUserQuests
import app.reseam.discord.phoenix.rest.ListGuildTopEmojis
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewMatch
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.backgroundGradientAxis
import app.reseam.discord.phoenix.ui.view

private val SETTINGS = view { accessibilityId("settings-phone") }
private val NITRO_ICON = icon("ic_mana_nitro_wheel")
private val SHOP_ICON = icon("ic_mana_shop")
private val QUESTS_ICON = icon("ic_mana_quests")
private val GIFT_ART = listOf("rn_media_poop_light", "rn_media_poop_dark").map(::icon)
private val MESSAGE_CONTENT = view { accessibilityIdStartingWith("message.content:") }
private val EMOJI_OR_STICKER = Regex("^https://(cdn|media)\\.discordapp\\.(com|net)/(emojis|stickers)/")

// The embed types Discord generates from a URL in a message.
private val LINK_CARDS = setOf(EmbedType.LINK, EmbedType.ARTICLE, EmbedType.IMAGE, EmbedType.VIDEO, EmbedType.GIFV)

fun hideReactions(switch: Switch) = switch.gated {
    Messages.edit { it.reactions = null }
    Gateway.drop(MessageReactionAdd)
    Gateway.drop(MessageReactionAddMany)
}

fun hideLinkCards(switch: Switch) = switch.gated {
    Messages.edit { message ->
        message.embeds.removeAll { it.type in LINK_CARDS && !EMOJI_OR_STICKER.containsMatchIn(it.url.orEmpty()) }
    }
}

// Phoenix rebuilds a reply's preview from its reference, so replies become plain messages.
fun hideReplyPreviews(switch: Switch) = switch.gated {
    Messages.edit { message ->
        if (message.type != MessageType.REPLY) return@edit
        message.referencedMessage = null
        message.messageReference = null
        message.type = MessageType.DEFAULT
    }
}

fun hideActivityInvites(switch: Switch) = switch.gated {
    Messages.edit { message ->
        message.activity = null
        message.application = null
    }
}

// A gift card holds Discord's gift ids or gift art, whatever state its code is in. A stack that also holds the
// message's text is the message, not the card.
fun hideGiftCards(switch: Switch) = switch.gated {
    (GIFT_ART + view { accessibilityIdStartingWith("gift-embed") }).forEach { part ->
        Views.hide(view { matching(part); within(MESSAGE_ROW) })
        Views.hide(view { kind("stack"); within(MESSAGE_ROW); contains(part); lacks(MESSAGE_CONTENT) })
    }
}

fun hideGiftButton(switch: Switch) = switch.gated {
    Views.hide(view { accessibilityId("composer.gift") })
}

fun hideContactSyncPrompt(switch: Switch) = switch.gated {
    Views.hide(view { accessibilityId("add-friends-find") })
}

fun hideGroupChatPromotion(switch: Switch) = switch.gated {
    Views.hide(view { accessibilityId("gdm-banner") })
}

fun hidePickerPromotions(switch: Switch) = switch.gated {
    val expressions = view { kind("list"); contains(view { accessibilityIdStartingWith("expression.") }) }
    Views.hide(view { child(view { on("press"); contains(NITRO_ICON) }); within(expressions) })
}

// The picker shows a server's top emoji only when Discord returns some.
fun hideTopServerEmoji(switch: Switch) = switch.gated {
    Rest.answer(ListGuildTopEmojis) { it.respond { items = mutableListOf() } }
}

fun hideQuests(switch: Switch) = switch.gated {
    Rest.onResponse(ListCurrentUserQuests) { it.body.quests.clear() }
    Rest.onResponse(GetQuestPlacement) { it.body.quest = null }
    hideEntry(QUESTS_ICON, switch)
}

fun hideNitroButtons(switch: Switch) {
    hideEntry(NITRO_ICON, switch)
    ProfileUpsell.hide("profile-upsell-premium", switch)
}

fun hideShopButtons(switch: Switch) {
    hideEntry(SHOP_ICON, switch)
    ProfileUpsell.hide("profile-upsell-shop", switch)
}

/** Hides the setting that chooses between Phoenix and React Native. */
fun hidePhoenixSwitches() {
    hideRow(view { matching(ROW); accessibilityId("Phoenix"); within(SETTINGS) })
}

/** Hides the row in settings and the tab on your profile that show [icon] while [switch] is on. */
private fun hideEntry(icon: ViewMatch, switch: Switch) = switch.gated {
    hideRow(view { matching(ROW); within(SETTINGS); contains(icon) }, switch)
    Views.hide(view { on("press"); within(view { accessibilityId("you-nav") }); contains(icon) })
}

/** The card on your profile that offers Nitro and the Shop. It goes while neither button is shown. */
private object ProfileUpsell {
    private val hidden = mutableListOf<Pair<ViewMatch, Switch>>()

    fun hide(id: String, switch: Switch) {
        val button = view { accessibilityId(id) }
        switch.gated { Views.hide(view { child(button) }) }
        hidden += button to switch
        if (hidden.size == 2) {
            Phoenix.gated({ hidden.all { it.second.enabled } }) {
                Views.hide(view { has(View::backgroundGradientAxis, "vertical"); hidden.forEach { contains(it.first) } })
            }
        }
    }
}
