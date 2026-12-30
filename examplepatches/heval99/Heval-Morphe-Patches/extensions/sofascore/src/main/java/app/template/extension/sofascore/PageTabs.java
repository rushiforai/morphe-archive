package app.template.extension.sofascore;

import android.app.Activity;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hooks of "Default competition tab", "Default team tab", "Default player tab" and "Default
 * Favorites tab", the page versions of {@link MatchTab}. Each page's onCreate notes whether it starts fresh (no saved state);
 * where the page reads its own initial tab extra and finds none, it asks for the chosen tab. A page
 * opened with a tab (deep link, notification), a restored page and a page whose chosen tab does not
 * exist all stay stock: the competition page checks the tab list itself, the team and player pages
 * skip a tab they do not have. Favorites is a fragment, not an activity: it asks when its view is
 * built, and a tab the app requests itself (Ticket Tracker) is selected after it, so that one wins.
 *
 * <p>"Hide competition, team and player tabs" filters the tab list the pages' shared adapter gets.
 */
@SuppressWarnings("unused")
public final class PageTabs {

    static final String COMPETITION_PREFIX = "sofascore.competition_tab_";
    static final String TEAM_PREFIX = "sofascore.team_tab_";
    static final String PLAYER_PREFIX = "sofascore.player_tab_";
    static final String FAVORITES_PREFIX = "sofascore.favorites_tab_";

    /** The competition tabs offered, as the page's tab enum names; the patch lists the same ones. */
    static final String[] COMPETITION_TABS = {"DETAILS", "MATCHES", "STANDINGS", "KNOCKOUT", "STATS"};

    /** The team tabs offered (Details is the stock first tab, so it is not offered). */
    static final String[] TEAM_TABS = {"MATCHES", "STANDINGS", "SQUAD", "TOP_PLAYERS", "STATISTICS", "MEDIA"};

    /** The player tabs offered (Details is the stock first tab, so it is not offered). */
    static final String[] PLAYER_TABS = {"STATISTICS", "MATCHES", "CAREER_STATISTICS", "MEDIA", "FANTASY"};

    /** The Favorites tabs offered (Events is the stock first tab; Ticket Tracker is a pro page). */
    static final String[] FAVORITES_TABS = {"TEAMS", "COMPETITIONS", "ATHLETES"};

    /** The tabs that can be hidden, per page; Details always stays. The patch lists the same ones. */
    static final String[] HIDEABLE_COMPETITION_TABS = {"MATCHES", "STANDINGS", "KNOCKOUT", "STATS", "PLAYER_STATS",
            "POWER_RANKINGS", "TRANSACTIONS", "DRAFT", "AWARDS"};
    static final String[] HIDEABLE_TEAM_TABS = {"MATCHES", "STANDINGS", "SQUAD", "TOP_PLAYERS", "PLAYER_STATS", "STATISTICS", "MEDIA"};
    static final String[] HIDEABLE_PLAYER_TABS = {"STATISTICS", "MATCHES", "CAREER_STATISTICS", "MEDIA", "FANTASY"};

    /** Pages created without saved state whose tab question is still open (identity keys). */
    private static final Map<Object, Boolean> FRESH = new WeakHashMap<>();

    private PageTabs() { }

    /** Patched into the start of the page's onCreate: notes whether it starts without saved state. */
    public static void onCreate(Activity activity, Bundle savedInstanceState) {
        noteFresh(activity, savedInstanceState);
    }

    /** Patched into the start of the Favorites fragment's view setup: notes whether it has no saved state. */
    public static void onFavoritesView(Object fragment, Bundle savedInstanceState) {
        noteFresh(fragment, savedInstanceState);
    }

    private static void noteFresh(Object page, Bundle savedInstanceState) {
        if (page == null) return;
        synchronized (FRESH) {
            if (savedInstanceState == null) FRESH.put(page, Boolean.TRUE);
            else FRESH.remove(page);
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

    /** The chosen player tab as a constant of [type], or null for the stock tab. */
    public static Enum<?> playerTab(Activity activity, Class<?> type) {
        return pick(activity, type, PLAYER_PREFIX, PLAYER_TABS);
    }

    /** The chosen Favorites tab as a constant of [type], or null for the stock tab. */
    public static Enum<?> favoritesTab(Object fragment, Class<?> type) {
        return pick(fragment, type, FAVORITES_PREFIX, FAVORITES_TABS);
    }

    /** Rewritten by the patch: the class of the competition page's tabs. */
    private static Class<?> competitionTabs() {
        return null;
    }

    /** Rewritten by the patch: the class of the team page's tabs. */
    private static Class<?> teamTabs() {
        return null;
    }

    /** Rewritten by the patch: the class of the player page's tabs. */
    private static Class<?> playerTabs() {
        return null;
    }

    /** Patched into the start of the page adapter's "set the tabs": the list without the hidden tabs. */
    public static List<?> visibleTabs(List<?> tabs) {
        try {
            if (tabs == null || tabs.isEmpty() || !(tabs.get(0) instanceof Enum)) return tabs;
            Class<?> type = ((Enum<?>) tabs.get(0)).getDeclaringClass();
            if (type == competitionTabs()) return without(tabs, "sofascore.hide_competition_tab_", HIDEABLE_COMPETITION_TABS);
            if (type == teamTabs()) return without(tabs, "sofascore.hide_team_tab_", HIDEABLE_TEAM_TABS);
            if (type == playerTabs()) return without(tabs, "sofascore.hide_player_tab_", HIDEABLE_PLAYER_TABS);
        } catch (Throwable failure) {
            HevalSettings.reportFailure("sofascore.hide_page_tabs", failure);
        }
        return tabs;
    }

    private static List<?> without(List<?> tabs, String prefix, String[] hideable) {
        return without(tabs, hideable, tab -> HevalSettings.isEnabled(prefix + tab.toLowerCase(Locale.ROOT)));
    }

    /** [tabs] without the hidden ones of [hideable]; the same list when nothing is hidden or nothing would be left. */
    static List<?> without(List<?> tabs, String[] hideable, MatchTab.Check hidden) {
        List<Object> kept = new ArrayList<>(tabs);
        for (String tab : hideable) {
            if (!hidden.test(tab)) continue;
            for (int i = kept.size() - 1; i >= 0; i--) {
                if (tab.equals(((Enum<?>) kept.get(i)).name())) kept.remove(i);
            }
        }
        return kept.isEmpty() || kept.size() == tabs.size() ? tabs : kept;
    }

    /** Takes the page's fresh mark: true once for a page created without saved state. */
    static boolean takeFresh(Object page) {
        if (page == null) return false;
        synchronized (FRESH) {
            return FRESH.remove(page) != null;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Enum<?> pick(Object page, Class<?> type, String prefix, String[] tabs) {
        if (type == null || !type.isEnum() || !takeFresh(page)) return null;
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
