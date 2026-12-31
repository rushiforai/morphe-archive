package app.mapsvoice.extension.livecard.nowplaying;

import android.media.session.PlaybackState;

import java.util.Locale;

/**
 * Like, shuffle and repeat among a music app's custom actions: found by their names (each app names them its own way),
 * and whether each is on, read from the name when it says. Moved out of {@link NowPlayingCard} (cleanup, 2026-12-19).
 */
final class CustomActions {
    private CustomActions() {
    }

    /**
     * The first custom action whose id or name has one of [words] and none of [not] as whole words (case ignored), or
     * null. Whole words, not parts of words: Spotify's START_RADIO has "star" in it, and was taken for like, so a tap on
     * like started a radio from the song (it began again). A word also matches with an -s, -d, -ed or -red ending
     * ("thumbs", "liked", "starred"); a word with a space ("thumbs down") matches those words in a row.
     */
    static PlaybackState.CustomAction find(PlaybackState s, String[] words, String[] not) {
        if (s == null || s.getCustomActions() == null) return null;
        for (PlaybackState.CustomAction a : s.getCustomActions()) {
            CharSequence n = a.getName();
            String text = words(n == null ? "" : n.toString()) + words(a.getAction());
            boolean excluded = false;
            if (not != null) for (String w : not) if (has(text, w)) excluded = true;
            if (excluded) continue;
            for (String w : words) if (has(text, w)) return a;
        }
        return null;
    }

    /**
     * [s] as lower-case words, each with a space before and after: split at anything not a letter or digit and between
     * camel-case words ("ACTION_TOGGLE_LIKE", "toggleLike" and "com.app.LIKE" all give " ... like ").
     */
    static String words(String s) {
        if (s == null || s.isEmpty()) return " ";
        String split = s.replaceAll("([a-z0-9])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT);
        StringBuilder b = new StringBuilder(" ");
        for (String w : split.split("[^a-z0-9]+")) if (!w.isEmpty()) b.append(w).append(' ');
        return b.toString();
    }

    private static boolean has(String text, String word) {
        if (text.contains(" " + word + " ")) return true;
        if (word.indexOf(' ') >= 0) return false;
        for (String end : new String[]{"s", "d", "ed", "red"}) if (text.contains(" " + word + end + " ")) return true;
        return false;
    }

    static String name(PlaybackState.CustomAction a) {
        CharSequence n = a == null ? null : a.getName();
        return n == null ? "" : n.toString().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether the action's name says it is on now, or null if it doesn't say. "Shuffle on" / "Turn shuffle off" /
     * "Disable repeat": on; "Shuffle off" / "Turn on shuffle" / "Enable": off. For like ([like]), a name that offers to
     * take it back ("Remove from Liked Songs", "Unlike", "Liked") means it is liked; "Add to ..." means not.
     */
    static Boolean stateIn(PlaybackState.CustomAction a, boolean like) {
        if (a == null) return null;
        String n = name(a);
        if (like) {
            if (n.contains("remove") || n.contains("unlike") || n.contains("undo") || n.contains("unsave")) return true;
            if (n.contains("add") || n.startsWith("like") || n.startsWith("save")) return false;
            if (n.contains("liked") || n.contains("saved")) return true;
            // A player that speaks another language: its id may still say it ("REMOVE_FROM_COLLECTION").
            String id = words(a.getAction());
            return id.contains(" remove ") || id.contains(" unlike ") ? Boolean.TRUE : id.contains(" add ") ? Boolean.FALSE : null;
        }
        boolean turn = n.contains("turn") || n.contains("enable") || n.contains("disable") || n.contains("switch");
        if (turn) {
            if (n.contains("disable") || n.contains(" off")) return true;   // it offers to turn it off: on now
            if (n.contains("enable") || n.contains(" on")) return false;
            return null;
        }
        if (n.endsWith(" on") || n.contains(" on ") || n.endsWith(": on")) return true;
        if (n.endsWith(" off") || n.contains(" off ") || n.endsWith(": off")) return false;
        String id = words(a.getAction());   // "TURN_SHUFFLE_ON": what it offers
        if (id.contains(" turn ")) return id.contains(" off ") ? Boolean.TRUE : id.contains(" on ") ? Boolean.FALSE : null;
        return null;
    }
}
