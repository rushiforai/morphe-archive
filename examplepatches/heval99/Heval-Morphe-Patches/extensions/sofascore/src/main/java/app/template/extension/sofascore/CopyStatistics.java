package app.template.extension.sofascore;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.StatsText;

/**
 * "Copy match statistics" (Patch settings switch {@value #FEATURE_ID}, off by default, 2026-12-26): an item in the match
 * page's menu that copies the statistics tab as a text table. It only knows the period that the tab was last filled
 * with, so there is no item before the statistics were opened and no request of its own. Nothing is copied while
 * Spoiler-free mode hides this match's score.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class CopyStatistics {
    static final String FEATURE_ID = "sofascore.copy_statistics";
    /** Next to Copy match details' 0x7e5f0004 (order 1002). */
    private static final int ITEM_ID = 0x7e5f0005;
    private static final int ITEM_ORDER = 1003;
    /** Away and home are only swapped for the app's REVERSIBLE; the text names the home team first. */
    private static final String FIXED_SIDES = "ORIGINAL";

    private CopyStatistics() {
    }

    /** What a match page shows. The page and its menu are held weakly: they reach the page this state is keyed by. */
    static final class Page implements MenuItem.OnMenuItemClickListener {
        WeakReference<Activity> activity;
        WeakReference<Menu> menu;
        Object event, period;

        /**
         * The item is only in the menu while there is something to copy. A hidden item does not stay hidden: the page
         * makes every item of its menu visible again whenever it prepares the menu.
         */
        void show() {
            Menu shown = menu == null ? null : menu.get();
            if (shown == null) return;
            boolean wanted = event != null && period != null;
            if (wanted == (shown.findItem(ITEM_ID) != null)) return;
            if (!wanted) {
                shown.removeItem(ITEM_ID);
                return;
            }
            MenuItem item = shown.add(Menu.NONE, ITEM_ID, ITEM_ORDER, "Copy match statistics");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            item.setOnMenuItemClickListener(this);
        }

        @Override
        public boolean onMenuItemClick(MenuItem clicked) {
            Activity open = activity == null ? null : activity.get();
            if (open != null) copy(open, this);
            return true;
        }
    }

    /** Weakly keyed by the match page's Activity. Only used on the main thread. */
    private static final Map<Object, Page> pages = new WeakHashMap<>();

    private static Page pageFor(Object key) {
        Page page = pages.get(key);
        if (page == null) {
            page = new Page();
            pages.put(key, page);
        }
        return page;
    }

    /** Patched into EventActivity.onCreateOptionsMenu, behind the switch: the menu that gets the item once statistics were shown. */
    public static void addItem(Object host, Menu menu) {
        try {
            if (!(host instanceof Activity) || menu == null) return;
            Page page = pageFor(host);
            page.activity = new WeakReference<>((Activity) host);
            page.menu = new WeakReference<>(menu);
            page.show();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /** Patched into EventActivity's only (Event)V method, behind the switch: the page's match, with every update of it. */
    public static void onMatch(Object host, Object event) {
        try {
            if (!(host instanceof Activity) || event == null) return;
            Page page = pageFor(host);
            // Statistics of another match never stand under this one's teams.
            if (page.event != null && !CountryFilter.call(event, "getId").equals(CountryFilter.call(page.event, "getId"))) page.period = null;
            page.event = event;
            page.show();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /**
     * Patched into the statistics tab where it fills its list, behind the switch: {@code period} is the
     * EventStatisticsPeriod it is about to show, after loading, with every live update and for a newly picked period.
     */
    public static void onShown(Context context, Object period) {
        try {
            Activity activity = activity(context);
            if (activity == null || period == null) return;
            List groups = (List) CountryFilter.call(period, "getGroups");
            Page page = pageFor(activity);
            page.period = groups == null || groups.isEmpty() ? null : period;
            page.show();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /** The tab's context wraps the page's Activity. */
    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static void copy(Activity activity, Page page) {
        String problem = null;
        try {
            Object event = page.event, period = page.period;
            if (event == null || period == null) {
                problem = "Open the statistics first";
            } else if (SpoilerFree.hidesScore(event)) {
                problem = "Spoiler-free mode hides this match";
            } else if (!table(activity, event, period, isEnglish(activity)).copy(activity)) {
                problem = "Could not copy the statistics";
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
            problem = "Could not copy the statistics";
        }
        if (problem != null) Toast.makeText(activity, problem, Toast.LENGTH_SHORT).show();
    }

    /**
     * The table of the shown {@code period}. The app translates the names of statistics and periods with two methods that
     * are called here too. It writes the headings of the groups straight into its views, so only their English names
     * are known: with {@code headings} false the groups are just set apart.
     */
    static StatsText table(Context context, Object event, Object period, boolean headings) throws Exception {
        String sport = sport(event), part = text(period, "getPeriod");
        if (part != null && sport != null) part = periodName(context, part, sport);
        StatsText table = new StatsText(CopyMatch.teamName(event, "getHomeTeam"), CopyMatch.teamName(event, "getAwayTeam"),
                CopyMatch.score(event, false), part);
        for (Object group : (List) CountryFilter.call(period, "getGroups")) {
            table.group(headings ? text(group, "getGroupName") : null);
            for (Object row : (List) CountryFilter.call(group, "getStatisticsItems")) {
                String name = text(row, "getName");
                if (name != null && sport != null) name = statisticName(context, name, sport);
                table.row(name, value(row, "getHome"), value(row, "getAway"));
            }
        }
        return table;
    }

    private static String text(Object owner, String getter) throws Exception {
        Object text = CountryFilter.call(owner, getter);
        return text instanceof String ? (String) text : null;
    }

    /** The slug of the match's sport ("football"), which decides some names. */
    private static String sport(Object event) throws Exception {
        Object subject = event;
        for (String getter : new String[] {"getTournament", "getCategory", "getSport"}) {
            subject = CountryFilter.call(subject, getter);
            if (subject == null) return null;
        }
        return text(subject, "getSlug");
    }

    /**
     * One side's value in Sofascore's own text ("14", "64%", "412/480 (86%)"), or null. The tab writes the same, except
     * for the average shot distance, which it converts to metres or yards.
     */
    private static String value(Object row, String getter) throws Exception {
        for (Method method : row.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (!method.getName().equals(getter) || parameters.length != 1 || !parameters[0].isEnum()) continue;
            for (Object side : parameters[0].getEnumConstants()) {
                if (((Enum) side).name().equals(FIXED_SIDES)) return (String) method.invoke(row, side);
            }
        }
        throw new NoSuchMethodException(getter);
    }

    private static boolean isEnglish(Context context) {
        return Locale.ENGLISH.getLanguage().equals(context.getResources().getConfiguration().locale.getLanguage());
    }

    /** Replaced by the patch with a call of the app's own translation of a statistic's name. */
    static String statisticName(Context context, String name, String sport) {
        return name;
    }

    /** Replaced by the patch with a call of the app's own translation of a period ("ALL", "1ST"). */
    static String periodName(Context context, String period, String sport) {
        return period;
    }
}
