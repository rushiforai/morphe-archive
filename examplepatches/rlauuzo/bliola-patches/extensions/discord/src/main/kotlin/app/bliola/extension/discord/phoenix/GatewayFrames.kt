// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.event.Ws

/** Runs the handlers features add to [Gateway]. Gateway frames reach Phoenix as [Ws] events. */
internal fun handleGatewayFrames() {
    // Takers run before event handlers and can drop an event, but only a handler's edit is kept.
    // Each guest's frames come on its own thread.
    val edited = ThreadLocal<ByteArray?>()
    Host.take(Ws) { ws ->
        // Discord gives the length before inflation only for frames it inflated itself.
        edited.set(Gateway.inbound(ws.event, ws.payload, inflated = ws.rawLength != null))
        edited.get() == null
    }
    Host.onEvent(Ws) { ws -> ws.payload = edited.get()!! }
}
