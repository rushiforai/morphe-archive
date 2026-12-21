// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.chat

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

@Suppress("unused")
val translatePatch = phoenixFeaturePatch(
    name = "Translate messages",
    description = "Adds a switch in the Bliola menu for rows in the message menu that translate a message or a whole " +
            "chat. This sends the text of messages you translate, and of every message in a chat you turn it on for, " +
            "to Google.",
    group = "Chat",
    features = listOf(
        SwitchedFeature(
            label = "Translate messages",
            description = "Adds rows to the message menu that translate a message or a whole chat into your phone's " +
                    "language. Google gets the text of each message this translates.",
            feature = "chat/Translate;->translateMessages",
            applies = Applies.AFTER_RESTART
        )
    ),
    default = false
)
