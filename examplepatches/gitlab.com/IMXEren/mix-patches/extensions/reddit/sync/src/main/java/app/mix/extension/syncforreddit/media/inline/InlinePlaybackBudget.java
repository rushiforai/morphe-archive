/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.inline;

import android.os.Handler;
import android.os.Looper;

import app.mix.extension.reddit.Diagnostics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;

/** Bounds prepared/retained video players across GIF and native Reddit-video rows. */
public final class InlinePlaybackBudget {
    private static final String TAG = "MixSyncMediaBudget";
    private static final int MAX_PLAYERS = 6;
    private static final Map<Object, Slot> SLOTS = new IdentityHashMap<>();
    private static final ArrayDeque<Runnable> WAITING = new ArrayDeque<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Idle { boolean get(); }

    private InlinePlaybackBudget() { }

    public static boolean claim(Object owner, Idle idle, Runnable evict) {
        if (SLOTS.containsKey(owner)) return true;
        while (SLOTS.size() >= MAX_PLAYERS) {
            Slot victim = null;
            for (Slot slot : new ArrayList<>(SLOTS.values())) {
                if (slot.idle.get()) {
                    victim = slot;
                    break;
                }
            }
            if (victim == null) {
                if (Diagnostics.tracing()) Diagnostics.trace(TAG, "denied type="
                        + owner.getClass().getSimpleName() + " slots=" + SLOTS.size());
                return false;
            }
            SLOTS.remove(victim.owner);
            victim.evict.run();
        }
        SLOTS.put(owner, new Slot(owner, idle, evict));
        if (Diagnostics.tracing()) Diagnostics.trace(TAG, "claimed type="
                + owner.getClass().getSimpleName() + " slots=" + SLOTS.size());
        return true;
    }

    public static void transfer(Object from, Object to, Idle idle, Runnable evict) {
        if (SLOTS.remove(from) != null) SLOTS.put(to, new Slot(to, idle, evict));
    }

    public static void whenAvailable(Runnable retry) {
        WAITING.addLast(retry);
        wakeNext();
    }

    private static void wakeNext() {
        if (SLOTS.size() >= MAX_PLAYERS || WAITING.isEmpty()) return;
        Runnable next = WAITING.removeFirst();
        MAIN.post(() -> {
            try { next.run(); }
            finally { wakeNext(); }
        });
    }

    public static void release(Object owner) {
        if (SLOTS.remove(owner) != null) {
            if (Diagnostics.tracing()) Diagnostics.trace(TAG, "released type="
                    + owner.getClass().getSimpleName() + " slots=" + SLOTS.size());
            wakeNext();
        }
    }

    private static final class Slot {
        final Object owner;
        final Idle idle;
        final Runnable evict;

        Slot(Object owner, Idle idle, Runnable evict) {
            this.owner = owner;
            this.idle = idle;
            this.evict = evict;
        }
    }
}
