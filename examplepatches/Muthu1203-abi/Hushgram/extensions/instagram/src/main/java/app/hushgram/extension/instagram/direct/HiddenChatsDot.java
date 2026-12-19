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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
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
 * a chat that was ahead of it ({@link #order}), or a time in its summary moving on, which catches the
 * one at the top of the list too, while the hidden chats aren't shown. Instagram hands that list to its
 * unread badge too, so this works on any screen, not only with Messages open. The mark is kept
 * on the phone ({@link Settings#HIDDEN_CHATS_NEW}), so a restart keeps the dot, and showing the hidden
 * chats clears it ({@link HiddenChats#reveal}). The dot sits on Messages' tab bar button and the one
 * at the top of Home, the buttons the double tap uses.
 */
public final class HiddenChatsDot {
    static final String MARKED = "hidden chat with a new message";
    static final String NO_TIME = "hidden chat without a time to watch";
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

    /** The times read from each hidden chat's summary last time, one for each of its time fields. */
    private static final Map<String, long[]> times = new HashMap<>();
    /** Each summary class's long fields, in a fixed order. */
    private static final Map<Class<?>, Field[]> longFields = new HashMap<>();

    /** Times before this (2015) or after a minute from now aren't times a chat has. */
    static final long EARLIEST_MS = 1_420_070_400_000L;
    static final long AHEAD_MS = 60_000L;

    /** The phone's clock, in milliseconds. Tests put a fixed one in. */
    interface Clock {
        long now();
    }

    static volatile Clock clock = System::currentTimeMillis;

    /**
     * How long after the hidden chats stop showing, or one is left, changes to them are only learned:
     * a message you sent from one can reach the list a moment after you left it.
     */
    static final long QUIET_MS = 15_000L;
    private static volatile String leftId;
    private static volatile long leftAt = -1;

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
     * Instagram's list of chats, newest first, with [hidden] the hidden ones: the inbox's list and the
     * one its unread badge reads, which comes on every screen. A hidden chat is {@link #mark}ed when it's
     * now behind none of a chat that was ahead of it last time, and is still in the list, or when one
     * of the times in its summary moved on, which also catches a hidden chat already at the top. While
     * the hidden chats show, while one is open, and for {@link #QUIET_MS} after either, the order and
     * the times are only learned, so a message you send from one doesn't mark it.
     */
    static void order(List<Object> summaries, Set<String> hidden) {
        if (summaries == null) return;
        synchronized (ahead) {
            if (hidden.isEmpty()) {
                ahead.clear();
                times.clear();
                return;
            }
            times.keySet().retainAll(hidden);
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
                boolean newer = false;
                Set<String> was = ahead.get(id);
                if (was != null) {
                    for (String chat : was) {
                        if (present.contains(chat) && !before.contains(chat)) {
                            newer = true;
                            break;
                        }
                    }
                }
                if (timesMoved(id, summary)) newer = true;
                if (newer && !quiet(id)) moved = true;
                // The nearest ones ahead are the ones it passes first.
                ahead.put(id, new HashSet<>(order.subList(Math.max(0, order.size() - AHEAD_KEPT), order.size())));
            }
            if (moved && !HiddenChats.revealed()) mark();
        }
    }

    /** Whether changes to the hidden chat [id] are only learned now. */
    private static boolean quiet(String id) {
        if (HiddenChats.revealed() || id.equals(ChatLocks.current())) return true;
        long now = SystemClock.uptimeMillis();
        long concealed = HiddenChats.concealedAt();
        if (concealed >= 0 && now - concealed < QUIET_MS) return true;
        return leftAt >= 0 && id.equals(leftId) && now - leftAt < QUIET_MS;
    }

    /** The chat [id] left the screen. */
    static void left(String id) {
        if (id == null) return;
        leftId = id;
        leftAt = SystemClock.uptimeMillis();
    }

    /** Reads [summary]'s times and keeps them, answering whether any is later than last time. */
    private static boolean timesMoved(String id, Object summary) {
        long[] now = times(summary);
        if (now == null) {
            HookStatus.counted(FamilyNames.MESSAGES_LOCK, NO_TIME);
            times.remove(id);
            return false;
        }
        long[] was = times.put(id, now);
        if (was == null || was.length != now.length) return false;
        for (int i = 0; i < now.length; i++) {
            if (now[i] > 0 && was[i] > 0 && now[i] > was[i]) return true;
        }
        return false;
    }

    /**
     * The times in [summary]'s own long fields, in milliseconds, or 0 for a field that holds no time
     * (seconds, milliseconds and microseconds are all read), or null when it has no field holding one.
     */
    static long[] times(Object summary) {
        if (summary == null) return null;
        Field[] fields = longFields(summary.getClass());
        long[] read = new long[fields.length];
        boolean any = false;
        long latest = clock.now() + AHEAD_MS;
        for (int i = 0; i < fields.length; i++) {
            try {
                Object value = fields[i].get(summary);
                if (!(value instanceof Long)) continue;
                read[i] = asTime((Long) value, latest);
                if (read[i] > 0) any = true;
            } catch (Throwable ignored) {
                // A field that can't be read holds no time.
            }
        }
        return any ? read : null;
    }

    /** [value] as a time in milliseconds when it's one between {@link #EARLIEST_MS} and [latest], else 0. */
    static long asTime(long value, long latest) {
        if (value >= EARLIEST_MS * 1000 && value <= latest * 1000) return value / 1000;
        if (value >= EARLIEST_MS && value <= latest) return value;
        if (value >= EARLIEST_MS / 1000 && value <= latest / 1000) return value * 1000;
        return 0;
    }

    private static Field[] longFields(Class<?> type) {
        synchronized (longFields) {
            Field[] known = longFields.get(type);
            if (known != null) return known;
            List<Field> found = new ArrayList<>();
            for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
                for (Field field : at.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    if (field.getType() != long.class && field.getType() != Long.class) continue;
                    try {
                        field.setAccessible(true);
                        found.add(field);
                    } catch (Throwable ignored) {
                        // Left out.
                    }
                }
            }
            Field[] fields = found.toArray(new Field[0]);
            longFields.put(type, fields);
            return fields;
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
            times.clear();
        }
        leftId = null;
        leftAt = -1;
        clock = System::currentTimeMillis;
        dots.clear();
        lookedAt = 0;
        lookedShowing = false;
    }
}
