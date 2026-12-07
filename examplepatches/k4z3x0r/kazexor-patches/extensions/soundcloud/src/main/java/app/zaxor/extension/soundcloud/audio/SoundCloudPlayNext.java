// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudPlayNext.java
// Java / Android API 26+ / Fixes FIFO ordering for consecutive 'Play next' actions
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudPlayNext {

    public enum Kind {
        AD,
        PUT_NEXT,
        QUEUE
    }

    private SoundCloudPlayNext() {
    }

    public static int computeInsertPosition(int playingIndex, List<Kind> after) {
        int place = Math.max(0, playingIndex + 1);
        for (Kind kind : after) {
            if (kind == Kind.QUEUE) break;
            place++;
        }
        return place;
    }

    /** Injection point replacing PlayQueueManager.n(int, TrackUrn[], String) inside PlayQueueManager.p. */
    public static Object insert(Object manager, int stockPlace, Object urns, String page) throws Exception {
        int place = stockPlace;
        if (SoundCloudSettings.isActive("fix_play_next_order")) {
            try {
                place = computePlaceInQueue(manager);
            } catch (Throwable t) {
                SoundCloudLogger.warn("PlayNext: fallback to stock position", t);
            }
        }
        try {
            return manager.getClass()
                    .getMethod("n", int.class, urns.getClass(), String.class)
                    .invoke(manager, place, urns, page);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw ex;
        }
    }

    private static int computePlaceInQueue(Object manager) throws Exception {
        int playing = (int) manager.getClass().getMethod("i").invoke(manager);
        Object queue = manager.getClass().getMethod("k").invoke(manager);
        List<?> items = (List<?>) queue.getClass().getMethod("items").invoke(queue);
        List<Kind> after = new ArrayList<>();
        for (int idx = playing + 1; idx < items.size(); idx++) {
            Kind k = classify(items.get(idx));
            after.add(k);
            if (k == Kind.QUEUE) break;
        }
        return Math.min(computeInsertPosition(playing, after), items.size());
    }

    private static Kind classify(Object item) {
        if (item == null) return Kind.QUEUE;
        if ("Ad".equals(item.getClass().getSimpleName())) return Kind.AD;
        try {
            Object ctx = item.getClass().getMethod("getPlaybackContext").invoke(item);
            if (ctx != null && "Explicit".equals(ctx.getClass().getSimpleName())) {
                return Kind.PUT_NEXT;
            }
        } catch (Throwable ignored) {
        }
        return Kind.QUEUE;
    }
}
