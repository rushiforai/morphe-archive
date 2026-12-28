package app.morphe.extension.shared.settings;

import java.util.ArrayList;
import java.util.List;

/**
 * Layout state of the Morphe Settings hub: which categories the user opened or closed, and which
 * settings are pinned to Favorites. Pure Java, so the offline suite can run it.
 *
 * <p>Nothing here changes a setting. Both values only decide how the hub is drawn.
 */
public final class SettingsHubModel {

    /** Category titles whose open/closed state differs from the default, one per line. */
    public static final String PREF_KEY_TOGGLED_SECTIONS = "morphe_hub_toggled_sections";
    /** Titles of the pinned settings in pin order, one per line. */
    public static final String PREF_KEY_FAVORITES = "morphe_hub_favorites";

    public static final int MAX_FAVORITES = 8;
    static final int MAX_ENTRIES = 32, MAX_TITLE_CHARS = 80, MAX_SUMMARY_NAMES = 3;

    private SettingsHubModel() {}

    /** Reads a stored list. Blank, over-long and repeated lines are dropped, and the list is capped. */
    public static List<String> decode(String stored) {
        List<String> out = new ArrayList<>();
        if (stored == null || stored.isEmpty()) return out;
        for (String line : stored.split("\n")) {
            String title = line.trim();
            if (title.isEmpty() || title.length() > MAX_TITLE_CHARS || out.contains(title)) continue;
            out.add(title);
            if (out.size() >= MAX_ENTRIES) break;
        }
        return out;
    }

    public static String encode(List<String> titles) {
        StringBuilder sb = new StringBuilder();
        if (titles != null) for (String title : decode(joinRaw(titles))) sb.append(sb.length() > 0 ? "\n" : "").append(title);
        return sb.toString();
    }

    private static String joinRaw(List<String> titles) {
        StringBuilder sb = new StringBuilder();
        for (String title : titles) if (title != null) sb.append(title.replace('\n', ' ')).append('\n');
        return sb.toString();
    }

    /** A category is open when its default says so, unless the user flipped it. */
    public static boolean isExpanded(boolean defaultOpen, List<String> toggled, String title) {
        return defaultOpen != (toggled != null && toggled.contains(title));
    }

    /** Returns a new list with {@code title} added when absent and removed when present. */
    public static List<String> toggle(List<String> list, String title) {
        List<String> out = new ArrayList<>(list != null ? list : new ArrayList<String>());
        if (title == null || title.trim().isEmpty()) return out;
        if (!out.remove(title)) out.add(title);
        return out;
    }

    /** False when {@code title} is not pinned yet and Favorites already holds {@link #MAX_FAVORITES}. */
    public static boolean canToggleFavorite(List<String> favorites, String title) {
        return favorites != null && (favorites.contains(title) || favorites.size() < MAX_FAVORITES);
    }

    /**
     * One line under a category title. Lists what is switched on; otherwise says everything is off,
     * or, for a category without switches, how many options it holds.
     */
    public static String summary(List<String> on, boolean hasSwitches, int rows) {
        if (on != null && !on.isEmpty()) {
            StringBuilder sb = new StringBuilder("On: ");
            int shown = Math.min(on.size(), MAX_SUMMARY_NAMES);
            for (int i = 0; i < shown; i++) sb.append(i > 0 ? ", " : "").append(on.get(i));
            if (on.size() > shown) sb.append(" +").append(on.size() - shown);
            return sb.toString();
        }
        if (hasSwitches) return "All off";
        return rows + (rows == 1 ? " option" : " options");
    }

    public static String favoritesSummary(int pinned) {
        if (pinned <= 0) return "Press and hold any setting to pin it here";
        return pinned + " pinned · press and hold to unpin";
    }
}
