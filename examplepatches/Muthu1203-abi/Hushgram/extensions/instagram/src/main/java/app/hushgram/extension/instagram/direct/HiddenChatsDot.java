/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.direct;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;
import app.hushgram.extension.shared.settings.HushgramPause;

/**
 * A red dot on Messages' buttons while a hidden chat has a message you haven't seen (Muthu build).
 *
 * <p>Hidden chats are left out of Instagram's unread badge and their pushes aren't posted, so nothing
 * else tells you one got a message. A push dropped for a hidden chat ({@link ChatLocks#track}) marks
 * it, and so does a hidden chat moving ahead in Instagram's list of chats, which is newest first, of
 * a chat that was ahead of it ({@link #order}), while the hidden chats aren't shown. The mark is kept
 * on the phone ({@link Settings#HIDDEN_CHATS_NEW}), so a restart keeps the dot, and showing the hidden
 * chats clears it ({@link HiddenChats#reveal}). The dot sits on Messages' tab bar button and the one
 * at the top of Home, the buttons the double tap uses.
 */
public final class HiddenChatsDot {
    static final String MARKED = "hidden chat with a new message";
    static final String PAINT = "hidden chats dot";

    /** How far from the button's middle the dot sits, up and to the right, and its radius, in dp. */
    static final int OFFSET_DP = 11;
    static final int RADIUS_DP = 4;

    /** How often the buttons are looked for while nothing changed, since the look walks the window. */
    static final long LOOK_MS = 400;

    /** The chats that were ahead of each hidden chat in the last list Instagram handed over. */
    private static final Map<String, Set<String>> ahead = new HashMap<>();
    /** The most chats ahead of a hidden chat that are kept. */
    static final int AHEAD_KEPT = 40;

    private static final WeakHashMap<View, Drawable> dots = new WeakHashMap<>();
    private static long lookedAt;
    private static boolean lookedShowing;

    private HiddenChatsDot() {
    }

    /** The switch, under Double-tap Messages for hidden chats. */
    static boolean switchedOn() {
        return Utils.settingsReady() && !HushgramPause.isPaused() && Settings.DOUBLE_TAP_HIDDEN_CHATS.get()
                && Settings.HIDDEN_CHATS_DOT.get();
    }

    /** Whether the dot shows now. */
    static boolean showing() {
        return switchedOn() && Settings.HIDDEN_CHATS_NEW.get() && !HiddenChats.revealed();
    }

    /** A hidden chat got a message you haven't seen. Nothing while they're shown, since you see it there. */
    static void mark() {
        try {
            if (!switchedOn() || HiddenChats.revealed() || Settings.HIDDEN_CHATS_NEW.get()) return;
            Settings.HIDDEN_CHATS_NEW.save(true);
            HookStatus.counted(FamilyNames.MESSAGES_LOCK, MARKED);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.MESSAGES_LOCK, PAINT, t);
        }
    }

    /** The hidden chats were shown, so what was new in them has been seen. */
    static void clear() {
        try {
            if (Utils.settingsReady() && Settings.HIDDEN_CHATS_NEW.get()) Settings.HIDDEN_CHATS_NEW.save(false);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.MESSAGES_LOCK, PAINT, t);
        }
    }

    /**
     * Instagram's list of chats, newest first, with [hidden] the hidden ones. A hidden chat now behind
     * none of a chat that was ahead of it last time, and is still in the list, had something newer
     * happen in it, so it's {@link #mark}ed. While the hidden chats show, the order is only learned,
     * so a message you send from one doesn't mark it.
     */
    static void order(List<Object> summaries, Set<String> hidden) {
        if (summaries == null) return;
        synchronized (ahead) {
            if (hidden.isEmpty()) {
                ahead.clear();
                return;
            }
            Set<String> present = new HashSet<>();
            for (Object summary : summaries) {
                String id = HiddenChats.idOf(summary);
                if (id != null) present.add(id);
            }
            Set<String> before = new HashSet<>();
            List<String> order = new ArrayList<>();
            boolean moved = false;
            for (Object summary : summaries) {
                String id = HiddenChats.idOf(summary);
                if (id == null) continue;
                if (!hidden.contains(id)) {
                    if (before.add(id)) order.add(id);
                    continue;
                }
                Set<String> was = ahead.get(id);
                if (was != null) {
                    for (String chat : was) {
                        if (present.contains(chat) && !before.contains(chat)) {
                            moved = true;
                            break;
                        }
                    }
                }
                // The nearest ones ahead are the ones it passes first.
                ahead.put(id, new HashSet<>(order.subList(Math.max(0, order.size() - AHEAD_KEPT), order.size())));
            }
            if (moved && !HiddenChats.revealed()) mark();
        }
    }

    /**
     * Puts the dot on Messages' buttons in [activity] or takes it off, asked before each frame. The
     * buttons are looked for when the dot comes or goes, and otherwise every {@link #LOOK_MS}, so a
     * button Instagram drew again gets it too.
     */
    static void paint(Activity activity) {
        try {
            boolean show = showing();
            if (!show && dots.isEmpty()) {
                lookedShowing = false;
                return;
            }
            long now = SystemClock.uptimeMillis();
            if (show == lookedShowing && now - lookedAt < LOOK_MS) return;
            lookedShowing = show;
            lookedAt = now;
            paint(activity, HiddenChatsTap.DIRECT_TAB, show);
            paint(activity, HiddenChatsTap.HEADER_INBOX, show);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.MESSAGES_LOCK, PAINT, t);
        }
    }

    private static void paint(Activity activity, String name, boolean show) {
        int id = activity.getResources().getIdentifier(name, "id", Utils.resourcePackage(activity));
        if (id == 0) return;
        View button = activity.findViewById(id);
        if (button == null) return;
        Drawable dot = dots.get(button);
        if (!show) {
            if (dot != null) {
                button.getOverlay().remove(dot);
                dots.remove(button);
            }
            return;
        }
        if (dot == null) {
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.rgb(255, 48, 64));
            dot = circle;
            button.getOverlay().add(dot);
            dots.put(button, dot);
        }
        float density = button.getResources().getDisplayMetrics().density;
        int radius = Math.round(RADIUS_DP * density);
        int x = button.getWidth() / 2 + Math.round(OFFSET_DP * density);
        int y = button.getHeight() / 2 - Math.round(OFFSET_DP * density);
        dot.setBounds(x - radius, y - radius, x + radius, y + radius);
    }

    /** Whether [button] has the dot now. */
    static boolean dotted(View button) {
        return dots.containsKey(button);
    }

    static void resetForTests() {
        synchronized (ahead) {
            ahead.clear();
        }
        dots.clear();
        lookedAt = 0;
        lookedShowing = false;
    }
}
