package app.template.extension.fotmob;

import android.util.Log;

import java.util.List;
import java.util.Locale;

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
            boolean user = hideable(key) && HevalSettings.isEnabled(switchId(key));
            hide = hides(key, user, !user && spoilerHidden(key) && SpoilerFree.hidesTabsOnMatchPage(match));
        } catch (Throwable failure) {
            Log.w(TAG, "Match tab " + key + " kept: " + failure.getClass().getName());
        }
        if (!hide) tabs.add(tab);
    }
}
