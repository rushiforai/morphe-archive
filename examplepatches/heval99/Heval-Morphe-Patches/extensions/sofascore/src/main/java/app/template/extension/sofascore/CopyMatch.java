package app.template.extension.sofascore;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.MatchText;

/**
 * "Copy match details" (Patch settings switch {@code sofascore.copy_match}, off by default, 2026-12-24): an item in
 * the match page's menu that copies the teams, score, competition, start, stadium and link as plain text. The score is
 * left out before kick-off and while Spoiler-free mode hides this match's score.
 */
@SuppressWarnings("unused")
public final class CopyMatch {
    private static final String TAG = "Morphe-Sofascore";
    /** Next to Spoiler-free's 0x7e5f0001 and QuickHide's items, outside Sofascore's own ids. */
    private static final int ITEM_ID = 0x7e5f0004;
    /** After Spoiler-free's item (order 1000). */
    private static final int ITEM_ORDER = 1002;
    private static final String SITE = "https://www.sofascore.com";

    private CopyMatch() {
    }

    /** A match page's item and match. The item is held weakly: it reaches the page this state is keyed by. */
    static final class Page {
        WeakReference<MenuItem> item;
        Object event;
    }

    /** Weakly keyed by the match page's Activity. */
    private static final Map<Object, Page> pages = new WeakHashMap<>();

    static Page pageFor(Object key) {
        Page page = pages.get(key);
        if (page == null) {
            page = new Page();
            pages.put(key, page);
        }
        return page;
    }

    /** Patched into EventActivity.onCreateOptionsMenu, behind the switch: adds the item, hidden until the match is known. */
    public static void addItem(Object host, Menu menu) {
        try {
            if (!(host instanceof Activity) || menu == null) return;
            final Page page = pageFor(host);
            final WeakReference<Activity> pageActivity = new WeakReference<>((Activity) host);
            menu.removeItem(ITEM_ID);
            MenuItem item = menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, "Copy match details");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem clicked) {
                    Activity activity = pageActivity.get();
                    if (activity != null && !copy(activity, page.event)) {
                        Toast.makeText(activity, "Could not copy this match", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
            });
            item.setVisible(page.event != null);
            page.item = new WeakReference<>(item);
        } catch (Throwable failure) {
            Log.w(TAG, "Copy item not added: " + failure.getClass().getName());
        }
    }

    /** Patched into EventActivity's only (Event)V method, behind the switch: the page's match, with every update of it. */
    public static void onMatch(Object host, Object event) {
        try {
            if (!(host instanceof Activity) || event == null) return;
            Page page = pageFor(host);
            page.event = event;
            MenuItem item = page.item == null ? null : page.item.get();
            if (item != null) item.setVisible(true);
        } catch (Throwable failure) {
            Log.w(TAG, "Copy item has no match: " + failure.getClass().getName());
        }
    }

    private static boolean copy(Activity activity, Object event) {
        try {
            Object start = event == null ? null : CountryFilter.call(event, "getStartTimestamp");
            return event != null && MatchText.copy(activity, teamName(event, "getHomeTeam"), teamName(event, "getAwayTeam"),
                    score(event, SpoilerFree.hidesScore(event)), competition(event),
                    start instanceof Long ? (Long) start * 1000L : 0, stadium(event), link(CountryFilter.call(event, "getWebUrl")));
        } catch (Throwable failure) {
            Log.w(TAG, "Match not copied: " + failure.getClass().getName());
            return false;
        }
    }

    /** "2-1", or null when it is hidden, the match has not started or a side has no plain score. */
    static String score(Object event, boolean hidden) throws Exception {
        String status = SpoilerFree.statusType(event);
        if (hidden || status == null || SpoilerFree.NOT_STARTED.equals(status)) return null;
        Object home = CountryFilter.call(event, "getHomeScore"), away = CountryFilter.call(event, "getAwayScore");
        Object left = home == null ? null : CountryFilter.call(home, "getDisplay");
        Object right = away == null ? null : CountryFilter.call(away, "getDisplay");
        return left == null || right == null ? null : left + "-" + right;
    }

    static String teamName(Object event, String side) throws Exception {
        return name(CountryFilter.call(event, side));
    }

    /** The competition ("Premier League"), else the tournament the match is filed under. */
    static String competition(Object event) throws Exception {
        Object tournament = CountryFilter.call(event, "getTournament");
        String competition = tournament == null ? null : name(CountryFilter.call(tournament, "getUniqueTournament"));
        return competition != null ? competition : name(tournament);
    }

    /** The stadium's name, else the venue's; null when the match has none. */
    static String stadium(Object event) throws Exception {
        Object venue = CountryFilter.call(event, "getVenue");
        String stadium = venue == null ? null : name(CountryFilter.call(venue, "getStadium"));
        return stadium != null ? stadium : name(venue);
    }

    /** The match on Sofascore's site. */
    static String link(Object path) {
        if (!(path instanceof String) || ((String) path).isEmpty()) return null;
        return SITE + (((String) path).startsWith("/") ? "" : "/") + path;
    }

    private static String name(Object subject) throws Exception {
        Object name = subject == null ? null : CountryFilter.call(subject, "getName");
        return name instanceof String && !((String) name).trim().isEmpty() ? (String) name : null;
    }

    /** Patched into the "Add to calendar" button, right before the event is handed to the calendar: its place. */
    public static void addPlace(Object event, Intent calendar) {
        try {
            String stadium = event == null ? null : stadium(event);
            if (stadium != null) calendar.putExtra("eventLocation", stadium);
        } catch (Throwable failure) {
            Log.w(TAG, "No stadium for the calendar: " + failure.getClass().getName());
        }
    }
}
