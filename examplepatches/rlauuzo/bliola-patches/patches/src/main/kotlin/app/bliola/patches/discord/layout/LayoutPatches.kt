// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.layout

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

val hidePromotionsPatch = phoenixFeaturePatch(
    name = "Hide promotions",
    description = "Hides Nitro, Shop and gift buttons, quests, the contact sync prompt, and Nitro promotions " +
            "in group chats and the emoji and sticker pickers. Each has a switch in the Bliola menu.",
    group = "Promotions",
    features = listOf(
        SwitchedFeature(
            label = "Hide contact sync prompt",
            description = "Hides the contact sync prompt on the friends screen.",
            feature = "layout/Layout;->hideContactSyncPrompt",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide gift button",
            description = "Hides the gift button next to the message box.",
            feature = "layout/Layout;->hideGiftButton",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide group chat promotion",
            description = "Hides the Nitro promotion in group chats.",
            feature = "layout/Layout;->hideGroupChatPromotion",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide Nitro buttons",
            description = "Hides the Nitro buttons in settings and on your profile.",
            feature = "layout/Layout;->hideNitroButtons",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide picker promotions",
            description = "Hides the Nitro promotions in the emoji, sticker and reaction pickers.",
            feature = "layout/Layout;->hidePickerPromotions",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide quests",
            description = "Hides quests and their buttons in settings and on your profile.",
            feature = "layout/Layout;->hideQuests",
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Hide Shop buttons",
            description = "Hides the Shop buttons in settings and on your profile.",
            feature = "layout/Layout;->hideShopButtons",
            applies = Applies.AT_ONCE
        )
    )
)

val hideChatComponentsPatch = phoenixFeaturePatch(
    name = "Hide chat components",
    description = "Adds switches in the Bliola menu to hide activity invites, gift cards, link cards, reactions " +
            "and reply previews in chat, and a server's top emoji in the emoji picker.",
    group = "Chat",
    features = listOf(
        SwitchedFeature(
            label = "Hide activity invites",
            description = "Hides invites to activities and games on messages.",
            feature = "layout/Layout;->hideActivityInvites",
            default = false,
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Hide gift cards",
            description = "Hides the cards of Nitro gift links in chat.",
            feature = "layout/Layout;->hideGiftCards",
            default = false,
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide link cards",
            description = "Hides the previews of links in chat. Emoji and sticker links keep theirs.",
            feature = "layout/Layout;->hideLinkCards",
            default = false,
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Hide reactions",
            description = "Hides the reactions on messages.",
            feature = "layout/Layout;->hideReactions",
            default = false,
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Hide reply previews",
            description = "Shows replies as plain messages, without the message they reply to.",
            feature = "layout/Layout;->hideReplyPreviews",
            default = false,
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Hide top server emoji",
            description = "Hides a server's top emoji in the emoji picker, so Frequently Used comes first.",
            feature = "layout/Layout;->hideTopServerEmoji",
            default = false,
            applies = Applies.AFTER_RESTART
        )
    )
)

val hidePhoenixSwitchesPatch = phoenixFeaturePatch(
    name = "Hide Phoenix switches",
    description = "Hides the setting that switches back to the old app, as it does nothing with Always use Phoenix.",
    feature = "layout/Layout;->hidePhoenixSwitches"
)
