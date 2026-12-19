package app.template.extension.sofascore;

import android.app.Activity;
import android.os.Bundle;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hooks of "Default competition tab" and "Default team tab", the competition and team page
 * versions of {@link MatchTab}. Each page's onCreate notes whether it starts fresh (no saved state);
 * where the page reads its own initial tab extra and finds none, it asks for the chosen tab. A page
 * opened with a tab (deep link, notification), a restored page and a page whose chosen tab does not
 * exist all stay stock: the competition page checks the tab list itself, the team page skips a tab
 * it does not have.
 */
@SuppressWarnings("unused")
public final class PageTabs {

    static final String COMPETITION_PREFIX = "sofascore.competition_tab_";
    static final String TEAM_PREFIX = "sofascore.team_tab_";

    /** The competition tabs offered, as the page's tab enum names; the patch lists the same ones. */
    static final String[] COMPETITION_TABS = {"DETAILS", "MATCHES", "STANDINGS", "KNOCKOUT", "STATS"};

    /** The team tabs offered (Details is the stock first tab, so it is not offered). */
    static final String[] TEAM_TABS = {"MATCHES", "STANDINGS", "SQUAD", "TOP_PLAYERS", "STATISTICS", "MEDIA"};

    /** Pages created without saved state whose tab question is still open (identity keys). */
    private static final Map<Activity, Boolean> FRESH = new WeakHashMap<>();

    private PageTabs() { }

    /** Patched into the start of the page's onCreate: notes whether it starts without saved state. */
    public static void onCreate(Activity activity, Bundle savedInstanceState) {
        if (activity == null) return;
        synchronized (FRESH) {
            if (savedInstanceState == null) FRESH.put(activity, Boolean.TRUE);
            else FRESH.remove(activity);
        }
    }

    /** The chosen competition tab as a constant of [type], or null for the stock tab. */
    public static Enum<?> competitionTab(Activity activity, Class<?> type) {
        return pick(activity, type, COMPETITION_PREFIX, COMPETITION_TABS);
    }

    /** The chosen team tab as a constant of [type], or null for the stock tab. */
    public static Enum<?> teamTab(Activity activity, Class<?> type) {
        return pick(activity, type, TEAM_PREFIX, TEAM_TABS);
    }

    /** Takes the page's fresh mark: true once for a page created without saved state. */
    static boolean takeFresh(Activity activity) {
        if (activity == null) return false;
        synchronized (FRESH) {
            return FRESH.remove(activity) != null;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Enum<?> pick(Activity activity, Class<?> type, String prefix, String[] tabs) {
        if (type == null || !type.isEnum() || !takeFresh(activity)) return null;
        try {
            String name = chosen(tabs, tab -> HevalSettings.isEnabled(prefix + tab.toLowerCase(Locale.ROOT)));
            if (name == null) return null;
            return Enum.valueOf((Class) type, name);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(prefix + "pick", failure);
            return null;
        }
    }

    /** The first chosen tab name of [tabs], or null when none is chosen. */
    static String chosen(String[] tabs, MatchTab.Check chosen) {
        for (String tab : tabs) {
            if (chosen.test(tab)) return tab;
        }
        return null;
    }
}
