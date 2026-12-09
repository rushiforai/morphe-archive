package io.github.sabopura.violatv.chat;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.keep_keyboard. When a chat message is sent, Twitch resets the chat's input (it empties the box and
 * leaves a reply or a reward behind) with one method, which also tells the input to hide the keyboard. Twitch
 * hides the keyboard from that method on its other ways too (a message it refuses, leaving the chat). While the
 * switch is on, a reset made by sending leaves the keyboard open: the hiding is skipped only inside it. All of it
 * runs on the main thread, one send at a time.
 */
public final class KeepKeyboard {
    private static final int FEATURE = Features.CHAT_KEEP_KEYBOARD;
    /** Whether the input is being reset because a message was sent. */
    private static boolean sending;

    private KeepKeyboard() {
    }

    /**
     * Hook (ReplaceCalls of the input's reset where a message is sent): resets, once, noting it was a send. An error
     * of the reset goes on to Twitch as it would without ViolaTV.
     */
    public static void sent(Object chat, boolean clear) {
        try {
            sending = true;
            reset(chat, clear);
            sending = false;
        } catch (Throwable error) {
            sending = false;
            throw error;
        }
    }

    /** Hook (ReplaceCalls of the keyboard's hiding in the input's reset): hides it, unless a message was just sent. */
    public static void hide(Object input) {
        boolean keep = false;
        try {
            keep = sending && Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!keep) hideKeyboard(input);
    }

    /** A bridge: the patch fills this with the chat input's reset. */
    static void reset(Object chat, boolean clear) {
    }

    /** A bridge: the patch fills this with the chat input's hiding of the keyboard. */
    static void hideKeyboard(Object input) {
    }
}
