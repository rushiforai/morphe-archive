/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.Stack;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A tap on the bar with the pinned message jumps the chat to it, and Telegram remembers no way
 * back. With the switch on the jump is told which message was in the middle of the screen, the way a
 * tap on a reply's quote tells it, so Telegram's own down button goes back there, and so does the
 * next press of Back, once. After that Back leaves the chat as before.
 *
 * <p>Another tap while the pinned message is still on screen goes on to the next pinned message, so
 * the place to come back to stays the first one. When Telegram drops the place itself, as it does
 * once the chat reaches its newest message, Back is Telegram's own again, unless the pinned message
 * is what's down there and is still on screen. Everything here runs on the main thread.
 */
public final class PinnedReturn {
    private PinnedReturn() {}

    /** How soon after a jump another tap counts as going on through the pinned messages, before the first is on screen. */
    static final long STEPPING_MS = 1500L;

    /** Where a chat was before the pinned bar moved it, and which pinned message it went to. */
    private static final class Place {
        final int message;
        int pinned;
        long at;

        Place(int message) {
            this.message = message;
        }
    }

    /** One place a chat, forgotten with the chat. */
    private static final Map<Object, Place> PLACES = new WeakHashMap<>();

    /**
     * Asked as a tap on the pinned bar is about to scroll the chat, for the message the reader comes
     * from.
     *
     * @param chat the open chat's screen
     * @param pinned the message it's about to go to
     * @return that message's ID, or 0, Telegram's own answer, to keep no place
     */
    public static int from(Object chat, int pinned) {
        if (chat == null || !on()) return 0;
        try {
            Place place = PLACES.get(chat);
            boolean kept = place != null && place(chat) == place.message && (SystemClock.uptimeMillis() - place.at < STEPPING_MS
                    || row(chat, place.pinned) != null);
            if (!kept) {
                PLACES.remove(chat);
                int middle = row(chat, pinned) != null ? 0 : middle(chat);
                if (middle == 0) return 0;
                place = new Place(middle);
                PLACES.put(chat, place);
            }
            place.pinned = pinned;
            place.at = SystemClock.uptimeMillis();
            // Plus Messenger is about to add it to its own list of places again.
            forget(chat, place.message);
            HookStatus.counted(FamilyNames.DISABLE_CHANNEL_PULL, "place kept before a pinned message");
            return place.message;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_CHANNEL_PULL, "pinned bar", failure);
            return 0;
        }
    }

    /**
     * Asked where the chat has nothing left of its own for Back to close.
     *
     * @param chat the open chat's screen
     * @param pressed 0 when Android only asks what Back would do, anything else when it was pressed
     * @return true when Back goes to the place kept instead of leaving the chat
     */
    public static boolean back(Object chat, int pressed) {
        if (chat == null || !on()) return false;
        try {
            Place place = PLACES.get(chat);
            if (place == null) return false;
            int now = place(chat);
            if (now != place.message && (now != 0 || row(chat, place.pinned) == null)) {
                if (pressed != 0) PLACES.remove(chat);
                return false;
            }
            if (pressed == 0) return true;
            PLACES.remove(chat);
            forget(chat, place.message);
            scroll(chat, place.message);
            HookStatus.counted(FamilyNames.DISABLE_CHANNEL_PULL, "Back went to the place before a pinned message");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_CHANNEL_PULL, "Back in a chat", failure);
            return false;
        }
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.DISABLE_CHANNEL_PULL);
        try {
            return Utils.settingsReady() && Settings.PINNED_RETURN.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_CHANNEL_PULL, "pinned message switch", failure);
            return false;
        }
    }

    /** Takes [message] off the top of Plus Messenger's list of places, where its down button looks. */
    private static void forget(Object chat, int message) {
        Object places = places(chat);
        if (!(places instanceof Stack)) return;
        Stack<?> stack = (Stack<?>) places;
        while (!stack.isEmpty() && Integer.valueOf(message).equals(stack.peek())) stack.pop();
    }

    // ---- What's on screen --------------------------------------------------------------------

    /** The chat's message nearest the middle of its list, or 0 when none of its own is on screen. */
    static int middle(Object chat) {
        View root = fragmentView(chat);
        if (!(root instanceof ViewGroup)) return 0;
        Nearest nearest = new Nearest(group(chat));
        nearest.look((ViewGroup) root);
        return nearest.message;
    }

    /** The row on screen that shows message [id], or null. */
    static View row(Object chat, int id) {
        View root = fragmentView(chat);
        return root instanceof ViewGroup ? row((ViewGroup) root, id, group(chat)) : null;
    }

    private static View row(ViewGroup inside, int id, long group) {
        for (int i = 0; i < inside.getChildCount(); i++) {
            View child = inside.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            Object message = rowMessage(child);
            if (message == null) {
                View found = child instanceof ViewGroup ? row((ViewGroup) child, id, group) : null;
                if (found != null) return found;
            } else if (messageId(message) == id && ours(message, group) && child.getBottom() > 0 && child.getTop() < inside.getHeight()) {
                return child;
            }
        }
        return null;
    }

    /** A group keeps its messages from before it became a supergroup under another ID, and their numbers start over. */
    private static boolean ours(Object message, long group) {
        return group == 0L || dialog(message) == group;
    }

    /** Walks the chat's view for the message row nearest the middle of the list it's in. */
    private static final class Nearest {
        private final long group;
        private int away = Integer.MAX_VALUE;
        int message;

        Nearest(long group) {
            this.group = group;
        }

        void look(ViewGroup inside) {
            Rect list = new Rect(0, 0, inside.getWidth(), inside.getHeight());
            for (int i = 0; i < inside.getChildCount(); i++) {
                View child = inside.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                Object shown = rowMessage(child);
                if (shown == null) {
                    if (child instanceof ViewGroup) look((ViewGroup) child);
                    continue;
                }
                // Positive once Telegram's server has it: not one still sending, nor an ad.
                int id = messageId(shown);
                if (id <= 0 || !ours(shown, group) || !Rect.intersects(list, new Rect(child.getLeft(), child.getTop(), child.getRight(), child.getBottom()))) continue;
                int middle = list.centerY();
                int off = middle < child.getTop() ? child.getTop() - middle : Math.max(0, middle - child.getBottom());
                if (off < away) {
                    away = off;
                    message = id;
                }
            }
        }
    }

    static void resetForTests() {
        PLACES.clear();
    }

    // ---- Filled in when patching ------------------------------------------------------------

    /** The chat screen's view. Replaced when patching. */
    public static View fragmentView(Object chat) { return null; }

    /** The message a row in the chat shows, or null for anything else. Replaced when patching. */
    public static Object rowMessage(Object view) { return null; }

    /** The message's ID. Replaced when patching. */
    public static int messageId(Object message) { return 0; }

    /** The chat the message is in. Replaced when patching. */
    public static long dialog(Object message) { return 0L; }

    /** The open group's or channel's chat ID, or 0 in a private chat. Replaced when patching. */
    public static long group(Object chat) { return 0L; }

    /** The message Telegram's down button goes back to, or 0. Replaced when patching. */
    public static int place(Object chat) { return 0; }

    /** Plus Messenger's list of such messages, or null. Replaced when patching a build that has one. */
    public static Object places(Object chat) { return null; }

    /** Scrolls the chat to a message and marks it, the way the pinned bar does. Replaced when patching. */
    public static void scroll(Object chat, int message) {}
}
