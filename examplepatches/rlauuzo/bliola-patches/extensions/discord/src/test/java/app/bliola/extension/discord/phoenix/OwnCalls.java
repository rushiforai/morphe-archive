// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix;

import app.reseam.discord.phoenix.HostFrame;
import app.reseam.discord.phoenix.Phoenix;
import app.reseam.discord.phoenix.host.MediaPicker;
import app.reseam.discord.phoenix.host.Networking;
import app.reseam.discord.phoenix.host.WebSocket;

/** Reads calls as Discord's host gets them. */
public final class OwnCalls {
    private OwnCalls() {
    }

    /** The request in a frame that Phoenix hands to Discord's host through its call callback. */
    public static Networking.Request request(byte[] frame) {
        // HostFrame is internal to the runtime in Kotlin, so Kotlin tests read frames through here.
        HostFrame call = HostFrame.Companion.parse(frame);
        return new Networking.Request(call.record(), call.getBody());
    }

    /** The text a frame that reaches Discord's host sends on a WebSocket, or null for another call. */
    public static WebSocket.SendText sendText(byte[] frame) {
        HostFrame call = HostFrame.Companion.parse(frame);
        String method = Phoenix.INSTANCE.getBridge$app_reseam_runtime().name(call.getMethod());
        return WebSocket.SendText.Companion.getName().equals(method) ? new WebSocket.SendText(call.record(), call.getBody()) : null;
    }

    /** The pick in a frame that reaches Discord's host. */
    public static MediaPicker.Pick pick(byte[] frame) {
        HostFrame call = HostFrame.Companion.parse(frame);
        return new MediaPicker.Pick(call.record(), call.getBody());
    }
}
