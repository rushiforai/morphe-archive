// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Calls")

package app.bliola.extension.discord.calls

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.gateway.CallCreate
import app.reseam.discord.phoenix.gateway.CallDelete
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Timing
import java.util.concurrent.ConcurrentHashMap

private const val CALL_IDLE_MS = 180_000L

// Phoenix leaves a DM call nobody joins on a three minute timer it sets during the call, so during a call that
// timer is never set. Calls are tracked with the switch off too, so turning it on mid-call works.
fun disableCallIdle(switch: Switch) {
    val calls = ConcurrentHashMap.newKeySet<String>()
    // A new session announces its ongoing calls again, so a call whose end the last session missed goes.
    Gateway.edit(Ready) { calls.clear() }
    Gateway.edit(CallCreate) { calls += it.channelId }
    Gateway.edit(CallDelete) { calls -= it.channelId }
    switch.gated { Host.on(Timing.Set) { timer -> calls.isEmpty() || timer.delay != CALL_IDLE_MS } }
}
