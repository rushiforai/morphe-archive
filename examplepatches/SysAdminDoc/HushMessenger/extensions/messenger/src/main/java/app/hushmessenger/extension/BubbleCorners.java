package app.hushmessenger.extension;

import android.content.res.Resources;
import android.util.Log;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Discussion 299: Round chat bubbles and Square chat bubbles. Messenger's bubbles take their corners from two radii one
 * holder reads once a run, the big outer corner (18 dp on 591) and the small one where a bubble meets the next from the
 * same person (4 dp). The patch hands both to {@link #corner} as the holder is built, each with the other beside it.
 * Round gives every corner the big radius, so messages in a row keep full round corners. Square gives every corner the
 * size picked under its switch, like LINE or KakaoTalk, never rounder than the big one. Square wins when both are on.
 * The answer is held for the run, size and all, since the holder keeps what it read. Public, since the call comes from
 * Messenger's own class in another package.
 */
public final class BubbleCorners {
    static final String ROUND = "round_bubbles";
    static final String SQUARE = "square_bubbles";
    static final Set<String> KEYS = Set.of(ROUND, SQUARE);
    /** Square's corner size, one of [SIZES]. Nothing saved means [STANDARD]. */
    static final String SIZE = "square_bubbles_size";
    /** The sizes, in dp, the squarest first. All of them stay under Messenger's 18 dp outer corner. */
    static final String[] SIZES = {"2", "4", "8", "12"};
    /** Until another is picked: what Square drew before there was a choice, as round as Messenger's small corner. */
    static final String STANDARD = "4";
    static final int MESSENGER = 0, ROUNDED = 1, SQUARED = 2;
    /** The first answer this run for each switch, for the restart notice. */
    static final ConcurrentHashMap<String, Boolean> held = new ConcurrentHashMap<>();
    private static final String TAG = "HushMessenger";
    private static volatile int shape = -1;
    /** Square's corner this run, in dp, read with the shape. */
    private static volatile int squareDp;

    private BubbleCorners() {}

    /** The radius for a corner that reads [own], beside the holder's [other] one. Never throws. */
    public static int corner(int own, int other) {
        try {
            int now = shape();
            if (now == ROUNDED) return Math.max(own, other);
            // Every corner the same size, the small ones included: capping only at min(own, other) would keep 8 and 12
            // at Messenger's 4 dp small corner.
            if (now == SQUARED) return Math.min(Math.max(own, other), squarePx());
            return own;
        } catch (RuntimeException error) {
            Settings.hookFailed(SQUARE, "Can't change the bubble corners", error);
            return own;
        }
    }

    /** The shape this run, decided the first time Messenger asks. */
    static int shape() {
        int now = shape;
        if (now < 0) {
            synchronized (BubbleCorners.class) {
                if (shape < 0) {
                    boolean round = Settings.wouldUse(ROUND), square = Settings.wouldUse(SQUARE);
                    held.putIfAbsent(ROUND, round);
                    held.putIfAbsent(SQUARE, square);
                    squareDp = Integer.parseInt(picked());
                    shape = square ? SQUARED : round ? ROUNDED : MESSENGER;
                    if (shape != MESSENGER) {
                        String key = shape == SQUARED ? SQUARE : ROUND;
                        Settings.activeAt.put(key, System.currentTimeMillis());
                        Log.i(TAG, key + ": bubbles drawn " + (shape == SQUARED ? "square, corners " + squareDp + " dp" : "round"));
                    }
                }
                now = shape;
            }
        }
        return now;
    }

    /** Square's corner this run in px, rounded the way Messenger's own getDimensionPixelSize rounds. */
    static int squarePx() {
        shape();
        return Math.round(squareDp * Resources.getSystem().getDisplayMetrics().density);
    }

    /** The saved size, or [STANDARD] when nothing or something this build doesn't offer is saved. */
    static String picked() {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(SIZE, null);
        for (String size : SIZES) if (size.equals(saved)) return size;
        return STANDARD;
    }

    /** Forgets the run's shape, for the tests. */
    static void resetForTests() {
        shape = -1;
        held.clear();
    }
}
