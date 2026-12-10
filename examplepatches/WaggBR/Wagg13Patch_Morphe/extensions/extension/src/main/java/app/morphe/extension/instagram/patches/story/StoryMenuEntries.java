/*
 * Ordering of the entries this bundle adds to the story "..." menu. Each patch hooks the menu on its
 * own, so the order they end up in cannot depend on which patch is applied first; every entry is
 * inserted by rank instead: Story likes (0), then Watch history (1).
 */

package app.morphe.extension.wagg13.stories;

import java.util.Locale;

public final class StoryMenuEntries {
    public static final int RANK_LIKES = 0;
    public static final int RANK_WATCH = 1;

    private StoryMenuEntries() {
    }

    static boolean pt() {
        return "pt".equals(Locale.getDefault().getLanguage());
    }

    public static String likesLabel() {
        return pt() ? "Curtidas em Stories" : "Story likes";
    }

    public static String watchLabel() {
        return pt() ? "Histórico de visualização" : "Watch history";
    }

    private static int rankOf(CharSequence item) {
        if (item == null) return -1;
        if (likesLabel().contentEquals(item)) return RANK_LIKES;
        if (watchLabel().contentEquals(item)) return RANK_WATCH;
        return -1;
    }

    /** Returns {@code items} plus {@code label}, placed before any of our entries ranked after it. */
    public static CharSequence[] insert(CharSequence[] items, CharSequence label, int rank) {
        if (items == null) return null;
        int at = items.length;
        for (int i = 0; i < items.length; i++) {
            if (label.toString().contentEquals(items[i] == null ? "" : items[i])) return items; // already there
            int r = rankOf(items[i]);
            if (r > rank && at == items.length) at = i;
        }
        CharSequence[] out = new CharSequence[items.length + 1];
        System.arraycopy(items, 0, out, 0, at);
        out[at] = label;
        System.arraycopy(items, at, out, at + 1, items.length - at);
        return out;
    }
}
