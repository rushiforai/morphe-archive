package app.template.extension.fotmob;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.StatsText;

/**
 * "Copy match statistics" (switch {@value #FEATURE_ID}, off by default, 2026-12-26): an entry in the match page's
 * overflow menu that copies the Stats tab as a text table. It keeps the rows FotMob last made for that tab, so there is
 * no entry before the tab was loaded and no request of its own. Nothing is copied while Spoiler-free hides the match.
 */
@SuppressWarnings("unused")
public final class CopyStatistics {
    static final String FEATURE_ID = "fotmob.copy_statistics";
    static final String TITLE = "Copy match statistics";

    /** Next to Copy match details' 0x7e5f0002 (order 1001). */
    private static final int ITEM_ID = 0x7e5f0003;
    private static final int ITEM_ORDER = 1002;

    /** Matches whose rows are kept, the last used ones: a match page can open another one. */
    private static final int KEPT_MATCHES = 4;
    private static final String[] KNOWN_ROWS = {"HeaderRow", "PossessionRow", "StatRow", "PairRow"};

    /** FotMob's own strings on the buttons of the periods, by the period's constant. */
    private static final Map<String, String> PERIOD_STRINGS = new HashMap<>();

    static {
        PERIOD_STRINGS.put("ALL", "all");
        PERIOD_STRINGS.put("FIRST", "first_half_short");
        PERIOD_STRINGS.put("SECOND", "second_half_short");
        PERIOD_STRINGS.put("EXTRA_TIME_FIRST", "first_extra_time_half_short");
        PERIOD_STRINGS.put("EXTRA_TIME_SECOND", "second_extra_time_half_short");
    }

    /** The app's string of an id. */
    interface Titles {
        String of(int id);
    }

    /** The table rows of one period, and that period's constant. */
    static final class Shown {
        final List<Object> rows;
        final String period;

        Shown(List<Object> rows, String period) {
            this.rows = rows;
            this.period = period;
        }
    }

    /** By match id. Written on FotMob's background thread, read on the main thread. */
    private static final Map<String, Shown> shown = Collections.synchronizedMap(new LinkedHashMap<String, Shown>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Shown> eldest) {
            return size() > KEPT_MATCHES;
        }
    });

    /** The entry of each open match page. The entry reaches its page, so it is held weakly too. Main thread only. */
    private static final Map<Activity, WeakReference<MenuItem>> entries = new WeakHashMap<>();

    private CopyStatistics() {
    }

    /** First thing in the match page's menu builder; {@code builder} holds the page in a field. */
    public static void addPageItem(Object builder, Menu menu) {
        if (builder == null || menu == null) return;
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID)) return;
            Activity page = (Activity) CopyMatch.only(builder.getClass(), CopyMatch.MATCH_PAGE).get(builder);
            if (page == null) return;
            final WeakReference<Activity> held = new WeakReference<>(page);
            menu.removeItem(ITEM_ID);
            MenuItem item = menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, TITLE);
            item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem clicked) {
                    Activity activity = held.get();
                    if (activity != null) copy(activity);
                    return true;
                }
            });
            entries.put(page, new WeakReference<>(item));
            item.setVisible(shownOn(page) != null);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /**
     * Where FotMob finished the {@code rows} of the Stats tab for the match of {@code fact} (its MatchFact) and the
     * picked {@code period}, on a background thread: keeps the ones a table can show.
     */
    public static void onRows(Object rows, Object fact, Object period) {
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID) || !(rows instanceof List) || fact == null) return;
            Object match = CopyMatch.only(fact.getClass(), CopyMatch.MATCH).get(fact);
            String id = match == null ? null : (String) CopyMatch.get(match, "Match.id");
            if (id == null) return;
            keep(id, (List<?>) rows, period instanceof Enum ? ((Enum<?>) period).name() : null);
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    showEntries();
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    static void keep(String id, List<?> rows, String period) {
        List<Object> known = new ArrayList<>();
        boolean any = false;
        for (Object row : rows) {
            String kind = kind(row);
            if (kind == null) continue;
            known.add(row);
            any |= !kind.equals("HeaderRow");
        }
        if (any) shown.put(id, new Shown(known, period));
        else shown.remove(id);
    }

    static Shown shownOf(String id) {
        return id == null ? null : shown.get(id);
    }

    private static Object match(Activity page) throws Exception {
        return CopyMatch.only(page.getClass(), CopyMatch.MATCH).get(page);
    }

    private static Shown shownOn(Activity page) throws Exception {
        Object match = match(page);
        return match == null ? null : shownOf((String) CopyMatch.get(match, "Match.id"));
    }

    private static void showEntries() {
        try {
            for (Map.Entry<Activity, WeakReference<MenuItem>> entry : new ArrayList<>(entries.entrySet())) {
                MenuItem item = entry.getValue().get();
                if (item != null && entry.getKey() != null) item.setVisible(shownOn(entry.getKey()) != null);
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    private static void copy(final Activity page) {
        String problem = null;
        try {
            Object match = match(page);
            Shown statistics = shownOn(page);
            if (match == null || statistics == null) {
                problem = "Open the statistics first";
            } else if (SpoilerFree.hidesScoreOnMatchPage(match)) {
                problem = "Spoiler-free mode hides this match";
            } else {
                StatsText table = new StatsText(CopyMatch.team(CopyMatch.get(match, "Match.HomeTeam")), CopyMatch.team(CopyMatch.get(match, "Match.AwayTeam")),
                        CopyMatch.score(CopyMatch.status(match), CopyMatch.get(match, "Match.homeScore"), CopyMatch.get(match, "Match.awayScore"), false),
                        periodName(page, statistics.period));
                fill(table, statistics.rows, new Titles() {
                    @Override
                    public String of(int id) {
                        return page.getString(id);
                    }
                });
                if (!table.copy(page)) problem = "Could not copy the statistics";
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
            problem = "Could not copy the statistics";
        }
        if (problem != null) Toast.makeText(page, problem, Toast.LENGTH_SHORT).show();
    }

    /** The text on the button of {@code period}, or null when FotMob has none: the line is then left out. */
    private static String periodName(Context context, String period) {
        String name = PERIOD_STRINGS.get(period);
        Resources resources = context.getResources();
        int id = name == null ? 0 : resources.getIdentifier(name, "string", context.getPackageName());
        return id == 0 ? null : resources.getString(id);
    }

    /** Writes each row with the text FotMob's own row view shows. The number formats are FotMob's: main thread only. */
    static void fill(StatsText table, List<Object> rows, Titles titles) throws Exception {
        for (Object row : rows) {
            String kind = kind(row);
            if (kind == null) continue;
            switch (kind) {
                case "HeaderRow": {
                    Object id = get(row, "HeaderRow.id");
                    table.group(id instanceof Integer ? titles.of((Integer) id) : (String) get(row, "HeaderRow.text"));
                    break;
                }
                case "PossessionRow": {
                    NumberFormat format = (NumberFormat) get(row, "PossessionRow.format");
                    table.row(titles.of((Integer) get(row, "PossessionRow.title")),
                            format.format(get(row, "PossessionRow.home")) + "%", format.format(get(row, "PossessionRow.away")) + "%");
                    break;
                }
                case "StatRow": {
                    Object format = get(row, "StatRow.format"), words = get(row, "StatRow.words");
                    table.row(titles.of((Integer) get(row, "StatRow.title")),
                            value(get(row, "StatRow.home"), format, words), value(get(row, "StatRow.away"), format, words));
                    break;
                }
                default:
                    table.row(titles.of((Integer) get(row, "PairRow.title")),
                            pair(row, get(row, "PairRow.home")), pair(row, get(row, "PairRow.away")));
            }
        }
    }

    /** The order of FotMob's row: its own words for the number, else its number format (never below zero), else the number. */
    private static String value(Object number, Object format, Object words) throws Exception {
        if (!(number instanceof Number)) return null;
        if (words != null) {
            Object text = Class.forName("kotlin.jvm.functions.Function1", false, words.getClass().getClassLoader())
                    .getMethod("invoke", Object.class).invoke(words, ((Number) number).intValue());
            if (text instanceof CharSequence) return text.toString();
        }
        if (!(format instanceof NumberFormat)) return number.toString();
        return ((NumberFormat) format).format(((Number) number).floatValue() >= 0 ? number : (Object) 0f);
    }

    /** "412 (86%)", from the row's own method. */
    private static String pair(Object row, Object values) throws Exception {
        return values == null ? null : (String) FotMobModels.method(row.getClass(), "PairRow.text", List.class).invoke(row, values);
    }

    private static Object get(Object row, String key) throws Exception {
        for (Class<?> type = row.getClass(); type != null; type = type.getSuperclass()) {
            if (kind(type) != null) return FotMobModels.field(type, key).get(row);
        }
        throw new NoSuchFieldException(key);
    }

    /**
     * Which of the four known kinds {@code row} is, or null (shot map, players, momentum, ...). The sub-heading above the
     * expected goals is a subclass of the heading.
     */
    private static String kind(Object row) {
        for (Class<?> type = row == null ? null : row.getClass(); type != null; type = type.getSuperclass()) {
            String kind = kind(type);
            if (kind != null) return kind;
        }
        return null;
    }

    private static String kind(Class<?> type) {
        for (String kind : KNOWN_ROWS) if (type.getName().equals(FotMobModels.name(kind + ".class"))) return kind;
        return null;
    }
}
