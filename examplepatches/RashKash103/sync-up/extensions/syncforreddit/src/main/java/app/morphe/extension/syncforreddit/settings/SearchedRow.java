package app.morphe.extension.syncforreddit.settings;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import app.morphe.extension.shared.Logger;

/**
 * Scrolls a settings screen to the row it was opened for, counting only the rows on the screen.
 *
 * <p>Sync's settings search and its {@code sync-settings://} links open a screen with a row's
 * key, and {@code pa.d.b4} works out how far down that row is by counting every row and
 * category in front of it, <b>hidden ones included</b>. The list on the screen leaves hidden
 * rows out, so the screen scrolled past the row by however many were hidden above it. General
 * in tablet mode hides two whole categories, which landed a search for *Autohide FAB* among the
 * gestures; rows this bundle hides where they stand (Sync's own, taken over) put others off by
 * a few. {@code b4} also never looks more than one category deep.
 *
 * <p>This counts what the preference library draws: each visible row, and the rows inside a
 * visible category, in order, to any depth, but never into a nested screen, which is a row that
 * opens a page of its own. It is asked a frame later, once any row the screen hides as it is
 * built has been taken off the list.
 */
@SuppressWarnings("unused")
public final class SearchedRow {
    private SearchedRow() {
    }

    /**
     * Stands in for Sync's {@code scrollToPosition(b4's count)}.
     *
     * @param list   The screen's list.
     * @param screen The screen's rows, as the preference library holds them.
     * @param key    The row it was opened for.
     */
    public static void scrollTo(RecyclerView list, PreferenceGroup screen, String key) {
        if (list == null || screen == null || key == null || key.isEmpty()) return;
        list.post(() -> {
            try {
                int[] place = {0};
                if (!find(screen, key, place)) {
                    Logger.printInfo(() -> "settings: no row " + key + " is shown here");
                    return;
                }
                int at = place[0];
                RecyclerView.h adapter = list.e0();
                if (adapter != null && at >= adapter.n()) return;
                Logger.printInfo(() -> "settings: " + key + " is row " + at);
                RecyclerView.p layout = list.r0();
                if (layout instanceof LinearLayoutManager) {
                    // A quarter of the way down, where Sync's own landing on a phone puts it,
                    // rather than hard against whichever edge it came in from.
                    ((LinearLayoutManager) layout).G2(at, list.getHeight() / 4);
                } else {
                    layout.D1(at);
                }
            } catch (Exception e) {
                Logger.printInfo(() -> "settings: could not scroll to " + key, e);
            }
        });
    }

    /** Walks the group in drawing order, counting into {@code place} until the key is met. */
    private static boolean find(PreferenceGroup group, String key, int[] place) {
        int count = group.U0();
        for (int i = 0; i < count; i++) {
            Preference row = group.T0(i);
            if (row == null || !row.L()) continue;
            if (key.equalsIgnoreCase(row.r())) return true;
            place[0]++;
            if (row instanceof PreferenceGroup && !isScreen(row)
                    && find((PreferenceGroup) row, key, place)) return true;
        }
        return false;
    }

    /** A nested screen is drawn as one row that opens a page, never as the rows inside it. */
    private static boolean isScreen(Preference row) {
        return row.getClass().getName().equals("androidx.preference.PreferenceScreen");
    }
}
