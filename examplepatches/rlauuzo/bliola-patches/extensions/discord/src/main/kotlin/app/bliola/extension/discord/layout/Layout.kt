// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Layout")

package app.bliola.extension.discord.layout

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
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.backgroundGradientAxis
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view

private val NITRO_ICON = icon("ic_mana_nitro_wheel")
private val SHOP_ICON = icon("ic_mana_shop")
private val QUESTS_ICON = icon("ic_mana_quests")
private val PHOENIX_ICON = icon("ic_mana_fire")
private val PICKER_OFFERS = setOf("emoji-offer-get", "sticker-offer-get")
private val GIFT_ART = Regex("^res://rn_gift(_premium|ing_standard_|ing_seasonal_)")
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
        // Links to some sites, such as X, get a rich embed. Only bots and webhooks can add a rich embed of their own.
        val author = message.json.optJSONObject("author")
        val fromPerson = author != null && !author.optBoolean("bot") && message.webhookId == null
        val cards = if (fromPerson) LINK_CARDS + EmbedType.RICH else LINK_CARDS
        message.embeds.removeAll { it.type in cards && !EMOJI_OR_STICKER.containsMatchIn(it.url.orEmpty()) }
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
        message.json.remove("activity_instance")
    }
}

// A gift card has an id only while its gift loads. After that its art tells it from the cards of other Discord links.
fun hideGiftCards(switch: Switch) = switch.gated {
    val art = view { has({ GIFT_ART.containsMatchIn(it.uri.orEmpty()) }, true) }
    Views.hide(view { accessibilityId("gift-embed-resolving") })
    // The art sits in a row of the card's body.
    Views.hide(cardAround(around(around(art))))
}

fun hideGiftButton(switch: Switch) = switch.gated {
    Views.hide(view { accessibilityId("composer.gift") })
}

fun hideContactSyncPrompt(switch: Switch) = switch.gated {
    Views.hide(view { accessibilityId("add-friends-find") })
    Views.hide(around(around(view { accessibilityId("add-friends-contact-sync-find") })))
}

fun hideGroupChatPromotion(switch: Switch) = switch.gated {
    // The first is in the screens that start a group, the second in the group's chat, inside a view that pads it.
    Views.hide(cardAround(around(view { accessibilityId("gdm-banner-cta") })))
    Views.hide(paddingAround(cardAround(around(view { accessibilityId("gdm-nitro-banner-button") }))))
}

fun hidePickerPromotions(switch: Switch) = switch.gated {
    val expressions = view { kind("list"); contains(view { accessibilityIdStartingWith("expression.") }) }
    // The promotion is an item of the list. Testing that first passes over the list itself and every view outside one.
    Views.hide(view { has({ it.parent?.kind }, "list"); child(view { on("press"); contains(NITRO_ICON) }); within(expressions) })
    // The bars that float over the emoji and the stickers.
    Views.hide(around(around(view { has({ it.accessibilityId in PICKER_OFFERS }, true) })))
}

// The picker shows a server's top emoji only when Discord returns some.
fun hideTopServerEmoji(switch: Switch) = switch.gated {
    Rest.answer(ListGuildTopEmojis) { it.respond { items = mutableListOf() } }
}

fun hideQuests(switch: Switch) {
    switch.gated {
        Rest.onResponse(ListCurrentUserQuests) { it.body.quests.clear() }
        Rest.onResponse(GetQuestPlacement) { it.body.quest = null }
    }
    hideEntry(QUESTS_ICON, switch)
}

fun hideNitroButtons(switch: Switch) {
    hideEntry(NITRO_ICON, switch)
    ProfileUpsell.hide("profile-upsell-premium", switch)
    switch.gated { Views.hide(cardAround(view { accessibilityId("you-expiring-trial-claim") })) }
}

fun hideShopButtons(switch: Switch) {
    hideEntry(SHOP_ICON, switch)
    ProfileUpsell.hide("profile-upsell-shop", switch)
    switch.gated { Views.hide(paddingAround(view { accessibilityId("wishlist-suggestions-shop-all") })) }
}

/** Hides the setting that chooses between Phoenix and React Native. */
fun hidePhoenixSwitches() {
    hideRow { it.accessibilityId == "Phoenix" && it.isInSettings() }
}

/** The view right around [part], for views that Discord gives no id. */
private fun around(part: ViewMatch) = view { child(part) }

/** The view around [part] if it holds nothing else, so never the screen that [part] is in. */
private fun paddingAround(part: ViewMatch) = view { childCount(1); child(part) }

/** The card around [part]. Discord draws a card that can hold layers as a stack, with one more view for its content. */
private fun cardAround(part: ViewMatch) = view { kind("stack"); child(around(part)) }

/** Hides the row in settings and the tab on your profile that show [icon] while [switch] is on. */
private fun hideEntry(icon: ViewMatch, switch: Switch) {
    // The Phoenix setting shows the Nitro icon in its badge.
    hideRow(switch) { it.isSettingsRow(icon) && it.find(PHOENIX_ICON) == null }
    switch.gated { Views.hide(view { has(View::role, "button"); within(view { accessibilityId("you-nav") }); contains(icon) }) }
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
