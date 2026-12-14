package app.template.extension.flashscore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "Default match tab": a match opened from a list (no tab from a notification or deep
 * link) asks which tab to start on. The answer replaces the app's own Summary fallback, so the match
 * page's logic applies it: a missing Statistics, Commentary or Match history tab becomes its newer
 * variant when the match has that, anything else missing becomes Summary.
 */
@SuppressWarnings("unused")
public final class MatchTab {

    static final String PREFIX = "flashscore.match_tab_";

    /** The tabs offered, as DetailTabs constant names; the patch lists the same ones. */
    static final String[] TABS = {"STATISTICS", "LINEUPS", "LIVE_COMMENTS", "H2H", "STANDINGS", "MATCH_HISTORY"};

    /** A yes/no question about a tab name. */
    interface Check {
        boolean test(String name);
    }

    private MatchTab() { }

    /** The chosen tab as a constant of [type] (DetailTabs), or null for the stock Summary tab. */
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
