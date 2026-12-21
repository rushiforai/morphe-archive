// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.servers

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

val serversPatch = phoenixFeaturePatch(
    name = "Servers",
    description = "Adds switches in the Bliola menu to mark every server as read from a server's menu and to " +
            "show a server's creation date, members, roles and boosts in its options.",
    group = "Servers",
    features = listOf(
        SwitchedFeature(
            label = "Mark all servers read",
            description = "Adds Mark All Servers As Read to every server's menu.",
            feature = "servers/Servers;->markAllServersRead",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Server details",
            description = "Shows a server's creation date, members, roles and boosts in its options.",
            feature = "servers/Servers;->serverDetails",
            applies = Applies.AT_ONCE
        )
    )
)
