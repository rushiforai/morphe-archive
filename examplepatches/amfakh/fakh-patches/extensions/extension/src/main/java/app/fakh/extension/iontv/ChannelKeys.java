/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.iontv;

import android.view.KeyEvent;

/** Turns the remote's CH+ and CH- keys into the D-pad up and down presses the app already uses to change channel. */
public final class ChannelKeys {
    private ChannelKeys() {
    }

    /**
     * Returns the event the app should handle: CH+ becomes up and CH- becomes down (the app's own error screen already
     * treats CH+ as the previous channel), anything else is returned unchanged.
     */
    public static KeyEvent map(KeyEvent event) {
        int code;
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_CHANNEL_UP:
                code = KeyEvent.KEYCODE_DPAD_UP;
                break;
            case KeyEvent.KEYCODE_CHANNEL_DOWN:
                code = KeyEvent.KEYCODE_DPAD_DOWN;
                break;
            default:
                return event;
        }
        return new KeyEvent(event.getDownTime(), event.getEventTime(), event.getAction(), code,
                event.getRepeatCount(), event.getMetaState(), event.getDeviceId(), event.getScanCode(),
                event.getFlags(), event.getSource());
    }
}
