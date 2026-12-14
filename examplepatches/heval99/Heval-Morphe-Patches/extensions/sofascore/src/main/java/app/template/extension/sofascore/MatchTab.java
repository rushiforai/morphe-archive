package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "Default match tab": a match page opened without an explicit tab (no deep link,
 * notification or restored state) asks which tab to start on. The answer goes where the page keeps
 * its "initialTab" extra, so the page's own logic applies it: a tab the match does not have (or one
 * hidden by "Hide match tabs") falls back to the stock first tab, and "Lineups" becomes the box score
 * or pre-match lineups where the sport has those instead.
 */
@SuppressWarnings("unused")
public final class MatchTab {

    static final String PREFIX = "sofascore.match_tab_";

    /** The tabs offered, as the page's tab enum names; the patch lists the same ones. */
    static final String[] TABS = {"LINEUPS", "STATISTICS", "COMMENTARY", "STANDINGS", "MATCHES", "MEDIA"};

    /** A yes/no question about a tab name. */
    interface Check {
        boolean test(String name);
    }

    private MatchTab() { }

    /** The chosen tab as a constant of [type] (the page's tab enum), or null for the stock tab. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum<?> pick(Class<?> type) {
        if (type == null || !type.isEnum()) return null;
        try {
            String name = chosen(tab -> HevalSettings.isEnabled(PREFIX + tab.toLowerCase(java.util.Locale.ROOT)));
            if (name == null) return null;
            return Enum.valueOf((Class) type, name);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(PREFIX + "pick", failure);
            return null;
        }
    }

    /** The first chosen tab name, or null when none is chosen. */
    static String chosen(Check chosen) {
        for (String tab : TABS) {
            if (chosen.test(tab)) return tab;
        }
        return null;
    }
}
