package app.template.extension.fotmob;

import android.util.Log;
import android.view.View;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The tabs of FotMob's match page. The builder of the tab list (a coroutine in the match view model)
 * adds one descriptor per tab, each with a stable string key ("Facts", "Ltc" the commentary, "Lineup",
 * "Table", "Stats", "Playoff", "H2H", "Odds"); the patch replaces every hideable tab's
 * {@code ArrayList.add(descriptor)} with {@link #add}, which leaves the tab out in two cases:
 *
 * <ul>
 *   <li>the user turned on its switch ({@code fotmob.hide_match_tab_<key>}, all off by default; a
 *       switch that is not registered reads as off);</li>
 *   <li>Spoiler-free mode hides the scores on the match page for this match (a marked match that is live, never
 *       one that has not been played, see {@link SpoilerFree#hidesTabsOnMatchPage}) and the tab can show them: {@link #SPOILER_HIDDEN}.</li>
 * </ul>
 *
 * Facts is never hidden, and neither is Odds (the "Hide betting content" patch owns it). The list is
 * rebuilt on every update of the match, so a tab Spoiler-free left out comes back when the match is over.
 * Any error adds the tab as FotMob does.
 *
 * <p>"Default match tab" ({@code fotmob.match_tab_<key>}, one choice, all off is stock Facts): {@link #add}
 * remembers each hideable descriptor's key, and when the Facts page attaches, the match activity's
 * attach listener calls {@link #openTab} instead of its {@code setCurrentItem(factsIndex)} (only when no
 * notification asked for a tab). It moves the pager to the chosen tab when the tab list has it.
 */
@SuppressWarnings("unused")
public final class MatchTabs {
    static final String PREFIX = "fotmob.hide_match_tab_";

    /** The tab keys with a hide switch; the switch id is {@link #PREFIX} plus the key in lower case. */
    static final String[] HIDEABLE = {"Ltc", "Lineup", "Table", "Stats", "Playoff", "H2H"};

    /**
     * The tabs that show a score or the course of the match (commentary, line-ups with their goal and
     * card marks, the table with its live overlay, stats, the playoff bracket), so a marked live match
     * leaves them out. H2H lists earlier matches only.
     */
    static final String[] SPOILER_HIDDEN = {"Ltc", "Lineup", "Table", "Stats", "Playoff"};

    private static final String TAG = "Morphe-FotMob";

    private MatchTabs() {
    }

    private static boolean contains(String[] keys, String key) {
        if (key == null) return false;
        for (String candidate : keys) {
            if (candidate.equals(key)) return true;
        }
        return false;
    }

    static boolean hideable(String key) {
        return contains(HIDEABLE, key);
    }

    static boolean spoilerHidden(String key) {
        return contains(SPOILER_HIDDEN, key);
    }

    static String switchId(String key) {
        return PREFIX + key.toLowerCase(Locale.ROOT);
    }

    /** Whether the tab {@code key} is left out, given its switch and whether Spoiler-free hides this match. */
    static boolean hides(String key, boolean userSwitchOn, boolean spoilerHidesMatch) {
        if (hideable(key) && userSwitchOn) return true;
        return spoilerHidden(key) && spoilerHidesMatch;
    }

    /**
     * Replaces {@code tabs.add(tab)} in the tab list builder. {@code match} is the match page's Match
     * (never read for a key that Spoiler-free does not hide), {@code key} the tab's key string.
     */
    public static void add(List<Object> tabs, Object tab, Object match, String key) {
        boolean hide = false;
        try {
            if (tab != null && key != null) KEYS.put(tab, key);
            boolean user = hideable(key) && HevalSettings.isEnabled(switchId(key));
            hide = hides(key, user, !user && spoilerHidden(key) && SpoilerFree.hidesTabsOnMatchPage(match));
        } catch (Throwable failure) {
            Log.w(TAG, "Match tab " + key + " kept: " + failure.getClass().getName());
        }
        if (!hide) tabs.add(tab);
    }

    // ---------------------------------------------------------------------------------------------
    // Default match tab
    // ---------------------------------------------------------------------------------------------

    /** Prefix of the "Default match tab" options; an option id is the prefix plus the key in lower case. */
    static final String START_PREFIX = "fotmob.match_tab_";

    /** The descriptors {@link #add} saw, with their keys (weak: old match pages' lists go away). */
    private static final Map<Object, String> KEYS = Collections.synchronizedMap(new WeakHashMap<Object, String>());

    /** A yes/no question about an option id. */
    interface Check {
        boolean on(String id);
    }

    static String startOptionId(String key) {
        return START_PREFIX + key.toLowerCase(Locale.ROOT);
    }

    /** The chosen start tab: the first option that is on, in {@link #HIDEABLE} order, or null for Facts (stock). */
    static String chosenStartTab(Check check) {
        for (String key : HIDEABLE) {
            if (check.on(startOptionId(key))) return key;
        }
        return null;
    }

    /** The position of the tab with {@code key} in {@code tabs}, or -1 when the list does not have it. */
    static int indexOf(List<?> tabs, String key, Map<Object, String> keys) {
        if (tabs == null || key == null) return -1;
        for (int i = 0; i < tabs.size(); i++) {
            if (key.equals(keys.get(tabs.get(i)))) return i;
        }
        return -1;
    }

    /**
     * Replaces the {@code pager.setCurrentItem(stockIndex)} that the match activity's attach listener runs
     * when the Facts page attaches (on a first open; the patch keeps the stock call when a notification
     * asked for a tab). {@code tabs} is the pager adapter's tab list. Returns true when it scheduled the
     * move to the chosen tab; false (no choice, the tab is not in the list, any error) makes the caller run
     * the stock call. The move is posted because the page attaches while the pager lays out, and it does
     * not animate.
     */
    public static boolean openTab(final View pager, int stockIndex, List<?> tabs) {
        try {
            String chosen = chosenStartTab(new Check() {
                @Override
                public boolean on(String id) {
                    return HevalSettings.isEnabled(id);
                }
            });
            if (pager == null || chosen == null) return false;
            final int index = indexOf(tabs, chosen, KEYS);
            if (index < 0 || index == stockIndex) return false;
            pager.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        showPage(pager, index, false);
                    } catch (Throwable failure) {
                        HevalSettings.reportFailure(START_PREFIX + "show", failure);
                    }
                }
            });
            return true;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(START_PREFIX + "open", failure);
            return false;
        }
    }

    /**
     * {@code ((ViewPager2) pager).setCurrentItem(index, smooth)}. Empty here; the patch writes the call
     * (R8 renames that ViewPager2 method, so its name comes from ViewPager2.setCurrentItem(int)).
     */
    static void showPage(Object pager, int index, boolean smooth) {
    }
}
