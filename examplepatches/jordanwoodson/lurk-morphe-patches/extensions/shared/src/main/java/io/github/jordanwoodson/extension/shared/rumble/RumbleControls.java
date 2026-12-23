package io.github.jordanwoodson.extension.shared.rumble;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Whether Rumble shows its own controls over a player's video, which is Compose state: the three composables that
 * draw them on the video page say so each time they are drawn. What Lurk puts over the video makes room for them.
 */
@SuppressWarnings("unused")
public final class RumbleControls {
    private static final int NONE = 0;
    /** Over the video on its page: Collapse at the top left, Cast and More at the top right. */
    private static final int EMBEDDED = 1;
    /** In full screen, where nothing lies along the top. */
    private static final int FULL_SCREEN = 2;

    /** The controls over each player's video, as last drawn. Written on the main thread, but kept weakly. */
    private static final Map<Object, Integer> SHOWN = Collections.synchronizedMap(new WeakHashMap<>());
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private RumbleControls() {
    }

    /** Injection point: the start of the controls over the video page's player. */
    public static void onEmbedded(boolean visible, boolean unused, Object player) {
        drawn(player, visible ? EMBEDDED : NONE);
    }

    /** Injection point: the start of the full screen controls, portrait and landscape. */
    public static void onFullScreen(boolean visible, boolean unused, Object player) {
        drawn(player, visible ? FULL_SCREEN : NONE);
    }

    private static void drawn(Object player, int controls) {
        if (player == null) return;
        Integer before = SHOWN.put(player, controls);
        if ((before == null ? NONE : before) == controls) return;
        for (Runnable listener : LISTENERS) listener.run();
    }

    /**
     * Runs {@code listener} whenever controls came or went. That is in the middle of Compose drawing the page, so
     * a listener posts what it does to views.
     */
    static void onChange(Runnable listener) {
        LISTENERS.add(listener);
    }

    /** Whether Rumble's controls lie over this player's video. */
    static boolean over(Object player) {
        Integer controls = SHOWN.get(player);
        return controls != null && controls != NONE;
    }

    /** Whether the controls with the buttons along the top lie over the video that this Media3 player plays. */
    static boolean embeddedOver(Object media) {
        Object[] players;
        synchronized (SHOWN) {
            players = SHOWN.keySet().toArray();
        }
        for (Object player : players) {
            Integer controls = SHOWN.get(player);
            // The mini player and a feed preview draw no such controls: what the page said last no longer counts.
            if (controls != null && controls == EMBEDDED && RumbleRemote.embedded(player, media)) return true;
        }
        return false;
    }
}
