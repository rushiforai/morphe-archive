// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.chat

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

@Suppress("unused")
val messageHistoryPatch = phoenixFeaturePatch(
    name = "Keep message history",
    description = "Adds switches in the Bliola menu to keep messages that others delete and to show earlier versions " +
            "of edited messages. This saves both in the app's private storage until you log out.",
    group = "Chat",
    features = listOf(
        SwitchedFeature(
            label = "Keep deleted messages",
            description = "Keeps messages that others delete in the chat, marked in red.",
            feature = "chat/MessageHistory;->keepDeletedMessages",
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Local edit history",
            description = "Shows up to three earlier versions under edited messages.",
            feature = "chat/MessageHistory;->localEditHistory",
            applies = Applies.AFTER_RESTART
        )
    ),
    default = false
)
