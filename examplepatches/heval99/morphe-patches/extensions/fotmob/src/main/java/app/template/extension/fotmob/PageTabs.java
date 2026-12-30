package app.template.extension.fotmob;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The tabs of FotMob's league, team and player pages. Each page builds a list of tab descriptors (the
 * match page's class, see {@link MatchTabs}), every one with a stable string key.
 *
 * <ul>
 *   <li>"Hide league, team and player tabs" ({@code fotmob.hide_<page>_tab_<key>}): the finished list passes
 *       through a {@code hide} method, which drops the tabs whose switch is on. The page's own first tab
 *       (Table, Overview, Profile) has no switch, and a list never ends up empty.</li>
 *   <li>"Default league, team and player tabs" ({@code fotmob.<page>_tab_<key>}, one choice per page): the
 *       league page looks for the tab it was asked for, so {@link #leagueStart} answers for a page that was
 *       opened without one; the team and player pages have no such thing, so {@link #openTeam} and
 *       {@link #openPlayer} move the pager when their tabs first arrive.</li>
 * </ul>
 *
 * Any failure leaves the page as FotMob builds it.
 */
@SuppressWarnings("unused")
public final class PageTabs {
    static final String LEAGUE = "league";
    static final String TEAM = "team";
    static final String PLAYER = "player";

    /** The league page's tab that has no hide switch; it is still a start tab (cups open on Knockout). */
    static final String TABLE = "TABLE";

    static final String[] LEAGUE_TABS = {
        "KNOCKOUT", "FIXTURES", "NEWS", "PLAYER_STATS", "TEAM_STATS", "TRANSFERS", "SEASONS", "TOTW4",
    };
    static final String[] TEAM_TABS = {"News", "Matches", "Table", "Stats", "Squad", "Trophies", "Transfers"};
    static final String[] PLAYER_TABS = {"Matches", "Stats", "History"};

    /** Pages whose start tab is settled, to whether they were rebuilt (weak: closed pages go away). */
    private static final Map<Activity, Boolean> SETTLED = Collections.synchronizedMap(new WeakHashMap<Activity, Boolean>());

    /** Set on a page's intent once its start tab is settled: a page rebuilt by a rotation gets the same intent. */
    static final String SETTLED_EXTRA = "app.template.extension.fotmob.START_TAB_SETTLED";

    private PageTabs() {
    }

    /** Reads a descriptor's key. */
    interface Keys {
        String of(Object tab);
    }

    static String hideId(String page, String key) {
        return "fotmob.hide_" + page + "_tab_" + key.toLowerCase(Locale.ROOT);
    }

    static String startId(String page, String key) {
        return "fotmob." + page + "_tab_" + key.toLowerCase(Locale.ROOT);
    }

    static boolean hides(String page, String[] hideable, String key, MatchTabs.Check check) {
        for (String candidate : hideable) {
            if (candidate.equals(key)) return check.on(hideId(page, key));
        }
        return false;
    }

    /** Drops the hidden tabs from {@code tabs} in place; does nothing when that would leave none. */
    static void hide(String page, String[] hideable, List<?> tabs, Keys keys, MatchTabs.Check check) {
        int hidden = 0;
        for (Object tab : tabs) {
            if (hides(page, hideable, keys.of(tab), check)) hidden++;
        }
        if (hidden == 0 || hidden == tabs.size()) return;
        for (Iterator<?> all = tabs.iterator(); all.hasNext(); ) {
            if (hides(page, hideable, keys.of(all.next()), check)) all.remove();
        }
    }

    /** The chosen start tab of a page, or null for the stock one. */
    static String chosen(String page, String[] tabs, MatchTabs.Check check) {
        for (String key : tabs) {
            if (check.on(startId(page, key))) return key;
        }
        return null;
    }

    static int indexOf(List<?> tabs, String key, Keys keys) {
        for (int i = 0; i < tabs.size(); i++) {
            if (key.equals(keys.of(tabs.get(i)))) return i;
        }
        return -1;
    }

    private static final MatchTabs.Check SETTINGS = new MatchTabs.Check() {
        @Override
        public boolean on(String id) {
            return HevalSettings.isEnabled(id);
        }
    };

    private static final Keys DESCRIPTORS = new Keys() {
        @Override
        public String of(Object tab) {
            return keyOf(tab);
        }
    };

    private static void hide(String page, String[] hideable, List<?> tabs) {
        try {
            hide(page, hideable, tabs, DESCRIPTORS, SETTINGS);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(hideId(page, hideable[0]), failure);
        }
    }

    /** Patched into the league page's tab list builder, before it looks up the tab to open. */
    public static void hideLeague(List<?> tabs) {
        hide(LEAGUE, LEAGUE_TABS, tabs);
    }

    /** Patched into the team page's tab list builder, before it hands the list on. */
    public static void hideTeam(List<?> tabs) {
        hide(TEAM, TEAM_TABS, tabs);
    }

    /** Patched into the player page's tab list builder, before its return. */
    public static void hidePlayer(List<?> tabs) {
        hide(PLAYER, PLAYER_TABS, tabs);
    }

    /**
     * Patched into the league page's lookup of the tab to open. {@code asked} is the tab the page was opened
     * for, which wins; without one the chosen tab is looked up instead. A league that lacks the tab opens as
     * FotMob opens it, and FotMob stops looking once the user picks a tab.
     */
    public static String leagueStart(String asked) {
        try {
            if (asked != null && !asked.isEmpty()) return asked;
            if (HevalSettings.isEnabled(startId(LEAGUE, TABLE))) return TABLE;
            String chosen = chosen(LEAGUE, LEAGUE_TABS, SETTINGS);
            return chosen == null ? asked : chosen;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(startId(LEAGUE, TABLE), failure);
            return asked;
        }
    }

    /**
     * Patched into the league page where it reads the index of the tab to open (0 or less: none). The page
     * gets the same index again when a rotation rebuilds it, which would undo a tab the user picked since.
     */
    public static int leagueIndex(Activity activity, int index) {
        try {
            if (index <= 0 || activity == null) return index;
            if (!HevalSettings.isEnabled(startId(LEAGUE, TABLE)) && chosen(LEAGUE, LEAGUE_TABS, SETTINGS) == null) return index;
            Boolean rebuilt = SETTLED.get(activity);
            if (rebuilt == null) rebuilt = settle(activity);
            return rebuilt ? 0 : index;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(startId(LEAGUE, TABLE), failure);
            return index;
        }
    }

    /** Settles a page's start tab; true when it was settled before the page was rebuilt. */
    private static boolean settle(Activity activity) {
        boolean rebuilt = alreadySettled(activity.getIntent());
        SETTLED.put(activity, rebuilt);
        return rebuilt;
    }

    static boolean alreadySettled(Intent intent) {
        if (intent == null) return false;
        if (intent.getBooleanExtra(SETTLED_EXTRA, false)) return true;
        intent.putExtra(SETTLED_EXTRA, true);
        return false;
    }

    /** Patched in after the team page's adapter got its tabs. */
    public static void openTeam(Activity activity, View pager, List<?> tabs) {
        open(TEAM, TEAM_TABS, activity, pager, tabs);
    }

    /** Patched in after the player page's adapter got its tabs. */
    public static void openPlayer(Activity activity, View pager, List<?> tabs) {
        open(PLAYER, PLAYER_TABS, activity, pager, tabs);
    }

    /**
     * Moves the pager to the chosen tab once per page, when the real tabs arrive (while the page loads the
     * list holds the first tab only). A web link, a news link or a notification keeps FotMob's own choice, and
     * a page rebuilt by a rotation keeps the tab the user was on.
     */
    private static void open(final String page, final String[] all, Activity activity, final View pager, List<?> tabs) {
        try {
            if (activity == null || pager == null || tabs == null || tabs.size() < 2) return;
            if (SETTLED.containsKey(activity) || settle(activity)) return;
            String chosen = chosen(page, all, SETTINGS);
            if (chosen == null || asksForATab(activity.getIntent())) return;
            final int index = indexOf(tabs, chosen, DESCRIPTORS);
            if (index <= 0) return;
            pager.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        showPage(pager, index, false);
                    } catch (Throwable failure) {
                        HevalSettings.reportFailure(startId(page, all[0]), failure);
                    }
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(startId(page, all[0]), failure);
        }
    }

    private static boolean asksForATab(Intent intent) {
        return intent != null && (intent.getData() != null || intent.getBooleanExtra("from_news", false)
                || intent.getBooleanExtra("from_alert", false) || intent.getBooleanExtra("showTransfers", false));
    }

    /** The key of a tab descriptor. Empty here; the patch writes the field read (R8 renames both). */
    static String keyOf(Object tab) {
        return null;
    }

    /** {@code ((ViewPager2) pager).setCurrentItem(index, smooth)}. Empty here; the patch writes the call. */
    static void showPage(Object pager, int index, boolean smooth) {
    }
}
