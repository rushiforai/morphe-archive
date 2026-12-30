package app.template.extension.samsungkeyboard.controls;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Own swipe gestures": actions the user picks on {@link SwipeGesturesPage} for a swipe with two or three fingers. The
 * keyboard has the whole engine for them, but takes the list only from Samsung's Keys Cafe app; this hands it one. The
 * list of a connected Keys Cafe always wins, and a direction without a choice keeps what the keyboard does.
 *
 * Fingers, directions and actions have the names of the keyboard's own OreoShakeType, OreoShakeDirection and
 * OreoShakeAction. The patch (samsungkeyboard/features/SwipeGesturesPatch.kt) checks that they all exist.
 */
@SuppressWarnings("unused")
public final class SwipeGestures {
    private static final String TAG = "Morphe-SamsungKeyboard";

    static final String FEATURE = "samsungkeyboard.swipe_gestures";
    private static final String PREFERENCES = "heval_swipe_gestures";

    static final String[] FINGERS = {"TWO_FINGER", "THREE_FINGER"};
    static final String[] DIRECTIONS = {"LEFT", "RIGHT", "UP", "DOWN"};

    /** The offered actions and their names on the page. Left out: the ones only some phones have, and hiding the toolbar. */
    static final String[][] ACTIONS = {
            {"UNDO", "Undo"},
            {"REDO", "Redo"},
            {"SELECT_ALL", "Select all"},
            {"COPY", "Copy"},
            {"COPY_ALL", "Copy everything"},
            {"CUT", "Cut"},
            {"PASTE", "Paste"},
            {"MOVE_CURSOR_BEFORE", "Cursor left"},
            {"MOVE_CURSOR_AFTER", "Cursor right"},
            {"MOVE_CURSOR_BEFORE_BY_WORD", "Cursor one word left"},
            {"MOVE_CURSOR_AFTER_BY_WORD", "Cursor one word right"},
            {"MOVE_CURSOR_TO_FRONT", "Cursor to start"},
            {"MOVE_CURSOR_TO_BACK", "Cursor to end"},
            {"CHANGE_LANGUAGE", "Next language"},
            {"EMOJI", "Emojis"},
    };

    /** Whether the list the keyboard holds may be ours, so that it must be made again instead of kept. */
    private static volatile boolean ours;

    /**
     * Patched in where the keyboard makes its list of gestures. [keysCafe] is the list of a connected Keys Cafe, else
     * null; [defaults] says whether the keyboard would then add its own two (two fingers left and right: undo and redo).
     */
    public static List<?> list(List<?> keysCafe, boolean defaults) {
        if (keysCafe != null && !keysCafe.isEmpty()) {
            ours = false;
            return keysCafe;
        }
        try {
            Context context = KeyboardService.get();
            if (context == null || !HevalSettings.isEnabled(FEATURE)) return keysCafe;
            List<Object> gestures = new ArrayList<>();
            for (String[] gesture : plan(read(context), defaults)) gestures.add(info(gesture[0], gesture[1], gesture[2]));
            if (gestures.isEmpty()) return keysCafe;
            ours = true;
            return gestures;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return keysCafe;
        }
    }

    /**
     * Patched in where the keyboard keeps a list it was given ([given]) instead of making its default one: not for ours,
     * or a changed choice would never be read. Stays true for [ours] once set, because the keyboard never resets [given].
     */
    public static boolean keep(boolean given) {
        return given && !ours;
    }

    /** What to hand over as fingers, direction, action; empty while nothing (known) was picked. */
    static List<String[]> plan(Map<String, ?> picked, boolean defaults) {
        List<String[]> gestures = new ArrayList<>();
        boolean own = false;
        for (String fingers : FINGERS) {
            for (String direction : DIRECTIONS) {
                Object action = picked.get(key(fingers, direction));
                if (action instanceof String && label((String) action) != null) {
                    gestures.add(new String[] {fingers, direction, (String) action});
                    own = true;
                } else if (defaults && stock(fingers, direction) != null) {
                    gestures.add(new String[] {fingers, direction, stock(fingers, direction)});
                }
            }
        }
        if (!own) gestures.clear();
        return gestures;
    }

    /** The action the keyboard gives a swipe by itself, or null. A list replaces them, so ours names them again. */
    static String stock(String fingers, String direction) {
        if (!FINGERS[0].equals(fingers)) return null;
        return "LEFT".equals(direction) ? "UNDO" : "RIGHT".equals(direction) ? "REDO" : null;
    }

    static String key(String fingers, String direction) {
        return fingers + "_" + direction;
    }

    /** The name of an action on the page, or null for one that is not offered. */
    static String label(String action) {
        for (String[] known : ACTIONS) if (known[0].equals(action)) return known[1];
        return null;
    }

    /** The saved choices; none when they cannot be read (before the first unlock). */
    static Map<String, ?> read(Context context) {
        try {
            return preferences(context).getAll();
        } catch (RuntimeException failure) {
            Log.w(TAG, "Own swipe gestures: choices not read: " + failure.getClass().getName());
            return java.util.Collections.emptyMap();
        }
    }

    /** Saves the action of one swipe; null gives it back to the keyboard. */
    static void save(Context context, String fingers, String direction, String action) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (action == null) editor.remove(key(fingers, direction));
        else editor.putString(key(fingers, direction), action);
        // Not in the background: the page's restart button ends the process.
        editor.commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Replaced by the patch: a new OreoShakeInfo with these three names. */
    private static Object info(String fingers, String direction, String action) {
        throw new IllegalStateException("not finished by the patch");
    }

    private SwipeGestures() { }
}
