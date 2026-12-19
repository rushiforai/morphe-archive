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

    /** The first custom action whose id or name has one of [words] and none of [not] (case ignored), or null. */
    static PlaybackState.CustomAction find(PlaybackState s, String[] words, String[] not) {
        if (s == null || s.getCustomActions() == null) return null;
        for (PlaybackState.CustomAction a : s.getCustomActions()) {
            String text = name(a) + " " + (a.getAction() == null ? "" : a.getAction().toLowerCase(Locale.ROOT));
            boolean excluded = false;
            if (not != null) for (String w : not) if (text.contains(w)) excluded = true;
            if (excluded) continue;
            for (String w : words) if (text.contains(w)) return a;
        }
        return null;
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
            return null;
        }
        boolean turn = n.contains("turn") || n.contains("enable") || n.contains("disable") || n.contains("switch");
        if (turn) {
            if (n.contains("disable") || n.contains(" off")) return true;   // it offers to turn it off: on now
            if (n.contains("enable") || n.contains(" on")) return false;
            return null;
        }
        if (n.endsWith(" on") || n.contains(" on ") || n.endsWith(": on")) return true;
        if (n.endsWith(" off") || n.contains(" off ") || n.endsWith(": off")) return false;
        return null;
    }
}
