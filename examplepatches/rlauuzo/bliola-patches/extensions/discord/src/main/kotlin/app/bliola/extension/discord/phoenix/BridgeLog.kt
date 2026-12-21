// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("BridgeLog")

package app.bliola.extension.discord.phoenix

import android.util.Log
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Ws
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.view
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "BliolaPhoenix"
private const val MAX_VALUE_LENGTH = 400

/**
 * Logs Phoenix's requests, gateway events, and each view when it appears or its props change, to find what a
 * feature can match.
 */
fun logBridge() {
    Host.on(Networking.Request) { request ->
        Log.d(TAG, "request ${request.method} ${request.url}")
        true
    }
    Host.onEvent(Ws) { ws ->
        Log.d(TAG, "ws ${ws.event} ${describe(ws)}")
    }
    // Phoenix edits every changed view and all its ancestors on each render, so unchanged views are skipped.
    val logged = ConcurrentHashMap<Int, Int>()
    Views.edit(view { }) {
        val line = "view $id $kind parent=${parent?.id} ${props.mapValues { it.value.toString().take(MAX_VALUE_LENGTH) }}"
        if (logged.put(id, line.hashCode()) != line.hashCode()) Log.d(TAG, line)
    }
}

private fun describe(ws: Ws): String {
    // Discord gives the length before inflation only for frames it inflated itself, so others are still compressed.
    if (ws.event == "binary" && ws.rawLength == null) return "(${ws.payload.size} bytes)"
    // A character takes at most 4 bytes, so this prefix holds the characters kept without decoding a large frame.
    return ws.payload.decodeToString(endIndex = minOf(ws.payload.size, MAX_VALUE_LENGTH * 4)).take(MAX_VALUE_LENGTH)
}
