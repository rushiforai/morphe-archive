package app.template.extension.flashscore;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Spoiler-free mode" (Patch settings switch {@value #FEATURE_ID}, on by default): the user
 * long-presses a match row in a match list and marks it, and Flashscore then hides that match's
 * result where the user chose to (one switch per surface, each on by default and each depending on
 * the master switch): {@value #LISTS} masks its match list rows, {@value #NOTIFICATIONS} drops its
 * pushes.
 *
 * <p>The marks are the Patch settings list {@value #MATCHES} (Flashscore event ids, "Q1xbZ0M2").
 * It depends on the master switch, so {@link HevalSettings#isHidden} answers false (stock) while it
 * is off, and the user can un-mark entries or clear the list in Patch settings. Nothing leaves the
 * phone; finished matches stay in the list until the user un-marks them.
 *
 * <p>Only the display changes: the event model, sorting, live updates and every other reader of
 * the score are stock. The row binder calls {@link #unmaskRow} first (it puts back what the last
 * mask changed, so the stock binder starts from stock views) and {@link #maskRow} last.
 *
 * <p>The methods marked "patched" are stubs: the patch rewrites their bodies with the app's R8
 * names (the row's event model and its id field, the highlight view, the neutral name style).
 */
@SuppressWarnings("unused")
public final class SpoilerFree {
    static final String FEATURE_ID = "flashscore.spoiler_free";
    static final String NOTIFICATIONS = "flashscore.spoiler_notifications";
    static final String LISTS = "flashscore.spoiler_lists";
    static final String MATCHES = "flashscore.spoiler_events";
    static final String MATCH_PAGE = "flashscore.spoiler_match_page";
    static final String STANDINGS = "flashscore.spoiler_standings";
    static final String KEEP_FINAL = "flashscore.spoiler_keep_final";
    private static final String TAG = "Morphe-Flashscore";

    /** Shown in the two main score cells of a masked row. */
    private static final String PLACEHOLDER = "–";

    /** The main score cells: they show {@link #PLACEHOLDER}. */
    private static final String[] RESULT_IDS = {"event_list_result_home", "event_list_result_away"};
    /** Further score and status cells: emptied. */
    private static final String[] BLANK_IDS = {
        "event_list_result_home_penalties", "event_list_result_away_penalties",
        "event_list_result_home_sets", "event_list_result_away_sets",
        "event_list_result_home_part", "event_list_result_away_part",
        "event_list_part_stage",
    };
    /** Winner marks: hidden (INVISIBLE, so the row keeps its layout). */
    private static final String[] WINNER_IDS = {
        "event_list_draw_winner_indicator_home", "event_list_draw_winner_indicator_away",
        "event_list_advancing_participant_home", "event_list_advancing_participant_away",
        "event_list_win_lose_icon",
    };
    /** The row background without the goal highlight. */
    private static final String PLAIN_BACKGROUND = "bg_event_list";

    private SpoilerFree() {
    }

    // ---------------------------------------------------------------------------------------
    // Patched accessors (stubs; the patch writes their bodies)
    // ---------------------------------------------------------------------------------------

    /** Patched: the event id of the match row {@code row} (its event model's id field). */
    public static String eventId(Object row) {
        return null;
    }

    /** Patched: the event model of the match row {@code row} (used by "Hide competitions"). */
    public static Object eventModel(Object row) {
        return null;
    }

    /** Patched: the view whose background the goal highlight sets ({@code holder}'s highlighter). */
    public static View highlightView(Object holder) {
        return null;
    }

    /** Patched: the text appearance the binder gives both names when neither side won. */
    public static int neutralNameStyle() {
        return 0;
    }

    /** Patched: the stage type id of event model {@code model} (Scheduled 1, Live 2, Finished 3). */
    public static int stageType(Object model) {
        return SpoilerMarks.UNKNOWN;
    }

    /** Patched: the league model of event model {@code model} (through its league holder). */
    public static Object eventLeague(Object model) {
        return null;
    }

    /** Patched: the league's stage id (feed HEADER_ID; the standings screens' tournamentStageId). */
    public static String leagueStage(Object league) {
        return null;
    }

    /** Patched: the league's season id (feed TOURNAMENT_ID; the standings screens' tournamentId). */
    public static String leagueTournament(Object league) {
        return null;
    }

    /** Patched: the league's template id (feed TEMPLATE_ID). */
    public static String leagueTemplate(Object league) {
        return null;
    }

    /** Patched: {@code fragment}'s arguments (androidx Fragment.getArguments()). */
    public static Bundle fragmentArguments(Object fragment) {
        return null;
    }

    /** Patched: whether {@code holder} is the match page header's view holder (not a list row). */
    public static boolean isDetailHeader(Object holder) {
        return false;
    }

    /** Patched: header view {@code which} of {@code holder} (the order of {@link #HEADER_VIEWS}). */
    public static View headerView(Object holder, int which) {
        return null;
    }

    // ---------------------------------------------------------------------------------------
    // Checks
    // ---------------------------------------------------------------------------------------

    static boolean isMarked(String eventId) {
        return eventId != null && !eventId.isEmpty() && HevalSettings.isHidden(MATCHES, eventId);
    }

    /** Whether the user keeps the scores of finished marked matches hidden too ({@value #KEEP_FINAL}). */
    static boolean keepFinal() {
        return HevalSettings.isEnabled(KEEP_FINAL);
    }

    /** The last stage type a list row showed for marked match {@code eventId} (0 = not seen). */
    static int knownStageType(String eventId) {
        SpoilerMarks.Meta meta = SpoilerMarks.decode(records().get(eventId));
        return meta == null ? SpoilerMarks.UNKNOWN : meta.stageType;
    }

    /**
     * Whether match {@code eventId}'s result is hidden on its match page: marked, and not seen
     * finished or final scores stay hidden. The page has no stage of its own here, so it uses the
     * record's (a match never seen finished stays hidden).
     */
    static boolean hidesMatch(String eventId) {
        return isMarked(eventId) && SpoilerMarks.hides(true, knownStageType(eventId), keepFinal());
    }

    /**
     * Patched at the start of HandlerEventDuel/HandlerEventNoDuel/HandlerEventReport.isValid,
     * behind {@value #NOTIFICATIONS}: true makes isValid answer false, so the push is dropped.
     * {@code eventId} is the notification config's event id.
     */
    public static boolean blocksPush(String eventId) {
        try {
            return isMarked(eventId);
        } catch (Throwable failure) {
            // Never drop a push because of an error.
            SpoilerFailures.report("blocksPush", NOTIFICATIONS, failure);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Match list rows
    // ---------------------------------------------------------------------------------------

    /** What the last mask changed on one view, to put it back. */
    private static final class Undo {
        final WeakReference<View> view;
        final int kind;
        final Object original;
        final Object masked;

        Undo(View view, int kind, Object original, Object masked) {
            this.view = new WeakReference<>(view);
            this.kind = kind;
            this.original = original;
            this.masked = masked;
        }
    }

    private static final int TEXT = 0;
    private static final int VISIBILITY = 1;
    private static final int COLOR = 2;
    private static final int TYPEFACE = 3;
    private static final int BACKGROUND = 4;
    private static final int TEXT_SIZE = 5;

    /** A bound row: its current event and the holder (weak, the map keys must stay collectable). */
    static final class Row {
        String eventId;
        /** The row model of the last bind (data only, it never references the row's views). */
        Object model;
        WeakReference<Object> holder;
        List<Undo> undo;
        boolean listening;
        /** Whether {@link #ITEM_CLICK} was added because the root had no click listener of its own. */
        boolean addedClick;
        boolean wasClickable;
        boolean wasLongClickable;
    }

    /**
     * Installs the long press. A long-clickable view consumes the touch stream, so on rows whose root
     * has no click listener of its own (the bare binder path; the wrapper path sets one) the list
     * would never see the tap and the match page would not open. Those rows also get
     * {@link #ITEM_CLICK}, which hands the tap back to the list. An existing listener is never
     * replaced. A root stays on one binder path (rows are recycled within their own list).
     */
    private static void installListeners(View root, Row row) {
        row.wasClickable = root.isClickable();
        row.wasLongClickable = root.isLongClickable();
        if (!root.hasOnClickListeners()) {
            root.setOnClickListener(ITEM_CLICK);
            row.addedClick = true;
        }
        root.setOnLongClickListener(LONG_PRESS);
        row.listening = true;
    }

    /** Takes back what {@link #installListeners} added (on the row's next bind after the switch went off). */
    private static void removeListeners(View root, Row row) {
        if (!row.listening) return;
        root.setOnLongClickListener(null);
        root.setLongClickable(row.wasLongClickable);
        if (row.addedClick) {
            root.setOnClickListener(null);
            root.setClickable(row.wasClickable);
        }
        row.listening = false;
        row.addedClick = false;
    }

    /**
     * A tap on a row we made long-clickable: the list's own item click (what a tap does in stock),
     * else the parent's click.
     */
    private static final View.OnClickListener ITEM_CLICK = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            try {
                View child = view;
                ViewParent parent = view.getParent();
                while (parent instanceof View && !(parent instanceof AbsListView)) {
                    child = (View) parent;
                    parent = parent.getParent();
                }
                if (parent instanceof AbsListView) {
                    AbsListView list = (AbsListView) parent;
                    int position = list.getPositionForView(view);
                    if (position != AdapterView.INVALID_POSITION) {
                        list.performItemClick(child, position, list.getItemIdAtPosition(position));
                        return;
                    }
                }
                ViewParent direct = view.getParent();
                if (direct instanceof View) ((View) direct).performClick();
            } catch (Throwable failure) {
                Log.w(TAG, "Spoiler-free row tap failed: " + failure.getClass().getName());
            }
        }
    };

    /** Keyed by the row's root view (main thread only); values never reference the root strongly. */
    private static final Map<View, Row> rows = new WeakHashMap<>();
    private static final Map<String, Integer> ids = new HashMap<>();
    private static volatile Method getRoot;
    private static volatile Method getEventViewHolder;
    private static volatile Field homeName;
    private static volatile Field awayName;

    /** Patched at the start of the match row binder: puts back what the last mask changed. */
    public static void unmaskRow(Object holder) {
        try {
            View root = root(holder);
            if (root == null) return;
            Row row = rows.get(root);
            if (row != null) undo(row);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(rowFeature(), failure);
        }
    }

    /** Whether a long press on a row offers anything: one of the switches behind {@link #actions} is on. */
    private static boolean longPressWanted() {
        return HevalSettings.isEnabled(FEATURE_ID) || HevalSettings.isEnabled(CompetitionFilter.FEATURE_ID) || MatchActions.wanted();
    }

    /**
     * Patched at the start of the app's "new updater" gate (sport id -> Compose match lists): true makes
     * the gate answer false, so the match lists are the legacy View lists whose rows carry the row hook.
     * Wanted while a long-press entry or a rule of {@link ListRules} is on or a country is picked: the Compose lists reach neither
     * the row binder nor the event filter. A failure answers false (stock).
     */
    public static boolean legacyListsWanted() {
        try {
            return longPressWanted() || ListRules.first() != null || !CountryFilter.picks().none();
        } catch (Throwable failure) {
            Log.w(TAG, "legacyListsWanted failed: " + failure.getClass().getName());
            return false;
        }
    }

    /**
     * The feature a row hook failure is reported under: spoiler-free mode's list surface when its
     * master switch is on, else the first other switch that needs the long press.
     */
    private static String rowFeature() {
        if (HevalSettings.isEnabled(FEATURE_ID)) return LISTS;
        if (HevalSettings.isEnabled(MatchActions.COPY_ID)) return MatchActions.COPY_ID;
        return HevalSettings.isEnabled(MatchActions.CALENDAR_ID) ? MatchActions.CALENDAR_ID : CompetitionFilter.FEATURE_ID;
    }

    /**
     * Patched before the match row binder returns: masks the row when its match is marked and
     * {@value #LISTS} is on, and (while a switch behind {@link #actions} is on) installs the
     * long press.
     */
    public static void maskRow(Object rowModel, Object holder) {
        try {
            View root = root(holder);
            if (root == null) return;
            boolean master = longPressWanted();
            Row row = rows.get(root);
            if (!master) {
                if (row != null) {
                    undo(row);
                    removeListeners(root, row);
                    rows.remove(root);
                }
                return;
            }
            if (row == null) {
                row = new Row();
                rows.put(root, row);
            }
            row.eventId = eventId(rowModel);
            row.model = rowModel;
            row.holder = new WeakReference<>(holder);
            if (!row.listening) installListeners(root, row);
            if (HevalSettings.isEnabled(FEATURE_ID) && isMarked(row.eventId)) {
                // The bound row is the freshest stage this match has: keep its record current.
                int stage = remember(row.eventId, rowModel);
                if (HevalSettings.isEnabled(LISTS) && SpoilerMarks.hides(true, stage, keepFinal())) {
                    mask(root, row, holder);
                }
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(rowFeature(), failure);
        }
    }

    private static View root(Object holder) throws Exception {
        if (holder == null) return null;
        Method method = getRoot;
        if (method == null) {
            method = holder.getClass().getMethod("getRoot");
            getRoot = method;
        }
        Object root = method.invoke(holder);
        return root instanceof View ? (View) root : null;
    }

    /** The holder's home and away name views (EventViewHolder keeps the field names). */
    private static TextView[] names(Object holder) throws Exception {
        if (holder == null) return new TextView[0];
        Method method = getEventViewHolder;
        if (method == null) {
            method = holder.getClass().getMethod("getEventViewHolder");
            getEventViewHolder = method;
        }
        Object eventView = method.invoke(holder);
        if (eventView == null) return new TextView[0];
        Field home = homeName;
        Field away = awayName;
        if (home == null || away == null) {
            home = eventView.getClass().getField("homeName");
            away = eventView.getClass().getField("awayName");
            homeName = home;
            awayName = away;
        }
        Object h = home.get(eventView);
        Object a = away.get(eventView);
        List<TextView> found = new ArrayList<>(2);
        if (h instanceof TextView) found.add((TextView) h);
        if (a instanceof TextView) found.add((TextView) a);
        return found.toArray(new TextView[0]);
    }

    static View find(View root, String name) {
        Integer cached = ids.get(name);
        int id;
        if (cached == null) {
            Context context = root.getContext();
            id = context.getResources().getIdentifier(name, "id", context.getPackageName());
            ids.put(name, id);
        } else {
            id = cached;
        }
        return id == 0 ? null : root.findViewById(id);
    }

    /**
     * Masks a marked row. The score cells go first and every later step has its own try/catch, so a
     * failure further on never leaves the score visible.
     */
    private static void mask(View root, Row row, Object holder) throws Exception {
        if (row.undo != null) undo(row);
        List<Undo> undo = new ArrayList<>();
        row.undo = undo;

        // 1. The score, part, penalties, sets and stage cells, and the winner marks.
        List<TextView> results = new ArrayList<>(2);
        for (String name : RESULT_IDS) {
            View view = find(root, name);
            if (!(view instanceof TextView)) continue;
            results.add((TextView) view);
            setText(undo, (TextView) view, PLACEHOLDER);
        }
        for (String name : BLANK_IDS) {
            View view = find(root, name);
            if (view instanceof TextView) setText(undo, (TextView) view, "");
        }
        for (String name : WINNER_IDS) {
            hide(undo, find(root, name), View.INVISIBLE);
        }

        // 2. The extra row (aggregate or "Penalties 5-4") and the red-card counts.
        try {
            Object extra = call(holder, "getEventExtraRowHolder");
            hide(undo, (View) call(extra, "getExtraRowLayout"), View.GONE);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
        try {
            Object indicators = call(holder, "getEventListIndicatorsHolder");
            hide(undo, (View) call(indicators, "getRedCardsHome"), View.INVISIBLE);
            hide(undo, (View) call(indicators, "getRedCardsAway"), View.INVISIBLE);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }

        // 3. The names: the binder styles the winner; both get the no-winner appearance.
        ColorStateList plainText = null;
        try {
            TextView[] names = names(holder);
            int neutral = neutralNameStyle();
            for (TextView name : names) {
                undo.add(new Undo(name, COLOR, name.getTextColors(), null));
                undo.add(new Undo(name, TYPEFACE, name.getTypeface(), null));
                undo.add(new Undo(name, TEXT_SIZE, name.getTextSize(), null));
                if (neutral != 0) {
                    name.setTextAppearance(neutral);
                } else {
                    name.setTypeface(Typeface.create(name.getTypeface(), Typeface.NORMAL));
                }
            }
            if (names.length > 0) plainText = names[names.length - 1].getTextColors();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }

        // 4. The goal highlight: the plain row background, and the placeholder in the name colour.
        try {
            View highlight = highlightView(holder);
            if (highlight != null) {
                Context context = highlight.getContext();
                int plain = context.getResources().getIdentifier(PLAIN_BACKGROUND, "drawable", context.getPackageName());
                if (plain != 0) {
                    undo.add(new Undo(highlight, BACKGROUND, highlight.getBackground(), null));
                    highlight.setBackgroundResource(plain);
                }
            }
            if (plainText != null) {
                for (TextView text : results) {
                    undo.add(new Undo(text, COLOR, text.getTextColors(), plainText));
                    text.setTextColor(plainText);
                }
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
    }

    /** Hides {@code view} (if shown) with {@code visibility}, remembering it for the undo. */
    private static void hide(List<Undo> undo, View view, int visibility) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        undo.add(new Undo(view, VISIBILITY, View.VISIBLE, visibility));
        view.setVisibility(visibility);
    }

    private static final Map<String, Method> getters = new HashMap<>();

    /** Calls the public no-argument getter {@code name} (kept names; the patch checks they are public). */
    private static Object call(Object target, String name) throws Exception {
        if (target == null) return null;
        String key = target.getClass().getName() + "." + name;
        Method method = getters.get(key);
        if (method == null) {
            method = target.getClass().getMethod(name);
            getters.put(key, method);
        }
        return method.invoke(target);
    }

    private static void setText(List<Undo> undo, TextView view, String masked) {
        CharSequence original = view.getText();
        if (TextUtils.equals(original, masked)) return;
        undo.add(new Undo(view, TEXT, original, masked));
        view.setText(masked);
    }

    /** Puts back what the last mask changed, newest first; a view someone else changed since stays. */
    private static void undo(Row row) {
        List<Undo> undo = row.undo;
        row.undo = null;
        if (undo == null) return;
        for (int i = undo.size() - 1; i >= 0; i--) {
            Undo entry = undo.get(i);
            View view = entry.view.get();
            if (view == null) continue;
            try {
                switch (entry.kind) {
                    case TEXT: {
                        TextView text = (TextView) view;
                        if (TextUtils.equals(text.getText(), (CharSequence) entry.masked)) {
                            text.setText((CharSequence) entry.original);
                        }
                        break;
                    }
                    case VISIBILITY:
                        if (view.getVisibility() == (Integer) entry.masked) view.setVisibility((Integer) entry.original);
                        break;
                    case COLOR:
                        if (entry.original != null) ((TextView) view).setTextColor((ColorStateList) entry.original);
                        break;
                    case TYPEFACE:
                        ((TextView) view).setTypeface((Typeface) entry.original);
                        break;
                    case TEXT_SIZE:
                        ((TextView) view).setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, (Float) entry.original);
                        break;
                    case BACKGROUND:
                        view.setBackground((Drawable) entry.original);
                        break;
                    default:
                        break;
                }
            } catch (Throwable failure) {
                Log.w(TAG, "Spoiler-free undo failed: " + failure.getClass().getName());
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Side records (SpoilerMarks): event id -> "stage,tournament,template,stageType"
    // ---------------------------------------------------------------------------------------

    /** In Flashscore's own private storage (nothing leaves the phone). Cached; a write updates the cache first. */
    private static final String MARKS_PREFS = "heval_flashscore_spoiler_marks";
    private static volatile Map<String, String> records;

    private static SharedPreferences marksPrefs() {
        Context context = AppContext.currentApplication();
        return context == null ? null : context.getSharedPreferences(MARKS_PREFS, Context.MODE_PRIVATE);
    }

    static Map<String, String> records() {
        Map<String, String> current = records;
        if (current != null) return current;
        Map<String, String> loaded = new HashMap<>();
        SharedPreferences prefs = marksPrefs();
        if (prefs == null) return loaded;
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (entry.getValue() instanceof String) loaded.put(entry.getKey(), (String) entry.getValue());
        }
        records = loaded = Collections.unmodifiableMap(loaded);
        return loaded;
    }

    /**
     * Keeps (or completes) the record of marked match {@code eventId} from its row model and answers
     * the stage type the row shows (0 when unreadable). Runs on binds, so it writes only when the record
     * changes; records of matches no longer marked are dropped with the next write.
     */
    static int remember(String eventId, Object rowModel) {
        int stage = SpoilerMarks.UNKNOWN;
        try {
            Object model = rowModel == null ? null : eventModel(rowModel);
            if (model == null) return stage;
            stage = stageType(model);
            String stageId = "";
            String tournament = "";
            String template = "";
            try {
                Object league = eventLeague(model);
                if (league != null) {
                    stageId = SpoilerMarks.stageId(leagueStage(league));
                    tournament = leagueTournament(league);
                    template = leagueTemplate(league);
                }
            } catch (Throwable failure) {
                SpoilerFailures.report("remember league", STANDINGS, failure);
            }
            Map<String, String> current = records();
            String next = SpoilerMarks.encode(SpoilerMarks.merge(SpoilerMarks.decode(current.get(eventId)), stageId, tournament, template, stage));
            if (next.equals(current.get(eventId))) return stage;
            SharedPreferences prefs = marksPrefs();
            if (prefs == null) return stage;
            synchronized (SpoilerFree.class) {
                Map<String, String> updated = new HashMap<>(records());
                updated.put(eventId, next);
                SharedPreferences.Editor editor = prefs.edit().putString(eventId, next);
                Set<String> picked = HevalSettings.pickedHidden(MATCHES);
                if (!picked.isEmpty()) {
                    for (String stale : new ArrayList<>(updated.keySet())) {
                        if (!picked.contains(stale)) {
                            updated.remove(stale);
                            editor.remove(stale);
                        }
                    }
                }
                records = Collections.unmodifiableMap(updated);
                editor.apply();
            }
        } catch (Throwable failure) {
            SpoilerFailures.report("remember", LISTS, failure);
        }
        return stage;
    }

    // ---------------------------------------------------------------------------------------
    // Match page tabs and standings screens (fragment views)
    // ---------------------------------------------------------------------------------------

    /**
     * The fragments whose onCreateView is running (main thread). The hooked methods reuse p0's register
     * before they return, so {@link #enterView} pushes the fragment at entry and the return hooks
     * ({@link #tabView}, {@link #standingsView}, {@link #detailView}) pop it. A nested onCreateView pairs
     * with its own entry; an onCreateView that throws leaves its entry below later pairs (bounded).
     */
    private static final ArrayList<Object> creating = new ArrayList<>();
    private static final int MAX_CREATING = 32;

    /** Patched at the start of the hooked onCreateView methods: {@code fragment} is p0 (this). */
    public static void enterView(Object fragment) {
        try {
            if (creating.size() >= MAX_CREATING) creating.remove(0);
            creating.add(fragment);
        } catch (Throwable failure) {
            Log.w(TAG, "enterView failed: " + failure.getClass().getName());
        }
    }

    /** The fragment of the onCreateView now returning (the last entered), or null. */
    private static Object leaveView() {
        try {
            int last = creating.size() - 1;
            return last < 0 ? null : creating.remove(last);
        } catch (Throwable failure) {
            return null;
        }
    }

    /**
     * Patched before every return of the match page tabs' onCreateView (Summary, Statistics, Lineups,
     * Commentary and the other event widgets, H2H, Odds, News): for a match whose result is hidden
     * ({@link #hidesMatch}, behind {@value #MATCH_PAGE}) the tab shows a placeholder instead. The stock
     * view stays inside the placeholder (gone), so the fragment keeps working. A failure answers the stock view.
     */
    public static View tabView(View view) {
        Object fragment = leaveView();
        try {
            if (view == null || !HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(MATCH_PAGE)) return view;
            Bundle args = fragment == null ? null : fragmentArguments(fragment);
            String eventId = args == null ? null : args.getString(ARG_EVENT_ID);
            return hidesMatch(eventId) ? placeholder(view, "This tab is hidden because the match is marked.") : view;
        } catch (Throwable failure) {
            SpoilerFailures.report("tabView", MATCH_PAGE, failure);
            return view;
        }
    }

    /**
     * Patched before every return of the standings screens' onCreateView (the match page's Standings
     * tab, a competition's and a team's standings): placeholder while a marked match of that stage or
     * season is not over, or after full time with {@value #KEEP_FINAL} (behind {@value #STANDINGS}).
     * The match page's tab also hides with its own match ({@value #MATCH_PAGE}).
     */
    public static View standingsView(View view) {
        Object fragment = leaveView();
        try {
            if (view == null || !HevalSettings.isEnabled(FEATURE_ID)) return view;
            Bundle args = fragment == null ? null : fragmentArguments(fragment);
            if (args == null) return view;
            boolean hide = HevalSettings.isEnabled(MATCH_PAGE) && hidesMatch(args.getString(ARG_EVENT_ID));
            if (!hide && HevalSettings.isEnabled(STANDINGS)) {
                Set<String> marked = HevalSettings.getHidden(MATCHES);
                hide = SpoilerMarks.hidesTable(args.getString(ARG_STAGE_ID), args.getString(ARG_TOURNAMENT_ID), marked, records(), keepFinal());
            }
            return hide ? placeholder(view, "These standings are hidden while a marked match of this competition is on.") : view;
        } catch (Throwable failure) {
            SpoilerFailures.report("standingsView", STANDINGS, failure);
            return view;
        }
    }

    static final String ARG_EVENT_ID = "eventId";
    static final String ARG_STAGE_ID = "tournamentStageId";
    static final String ARG_TOURNAMENT_ID = "tournamentId";

    /**
     * A frame with {@code stock} (gone) and a centred note. A long press on the note shows the stock
     * view for this screen only (the mark stays).
     */
    private static View placeholder(final View stock, String text) {
        Context context = stock.getContext();
        final FrameLayout frame = new FrameLayout(context);
        frame.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stock.setVisibility(View.GONE);
        frame.addView(stock, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        final TextView note = new TextView(context);
        note.setText(text + "\n\nLong-press here to show it anyway.");
        note.setGravity(Gravity.CENTER);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, context.getResources().getDisplayMetrics());
        note.setPadding(pad, pad, pad, pad);
        try {
            android.content.res.TypedArray colors = context.obtainStyledAttributes(new int[] {android.R.attr.textColorSecondary});
            ColorStateList color = colors.getColorStateList(0);
            colors.recycle();
            if (color != null) note.setTextColor(color);
        } catch (Throwable ignored) {
            // The default text colour.
        }
        note.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                frame.removeView(note);
                stock.setVisibility(View.VISIBLE);
                return true;
            }
        });
        frame.addView(note, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }

    // ---------------------------------------------------------------------------------------
    // Match page header (the legacy duel header the page hosts in Compose)
    // ---------------------------------------------------------------------------------------

    /** The header views {@link #headerView} reads, in its order (kept field names of the holder). */
    static final String[] HEADER_VIEWS = {
        "homeResult", "awayResult",
        "homeResultPenalties", "awayResultPenalties", "totalResultPenalties", "resultBox",
        "homeDrawWinnerIndicator", "awayDrawWinnerIndicator",
    };
    /** {@link #HEADER_VIEWS} indexes: the two score cells show {@link #PLACEHOLDER}, the rest are hidden. */
    private static final int HEADER_RESULTS = 2;

    /** The match page fragments' views -> their event id (weak keys; main thread only). */
    private static final Map<View, String> detailViews = new WeakHashMap<>();
    /** The event id of the match page created last (the fallback while a header is not attached). */
    private static volatile String lastDetailEvent;
    /** What the last header mask changed, per header holder (weak keys). */
    private static final Map<Object, List<Undo>> headerUndo = new WeakHashMap<>();

    /** Patched before every return of the match page fragments' onCreateView: remembers the page's event. */
    public static View detailView(View view) {
        Object fragment = leaveView();
        try {
            Bundle args = fragment == null ? null : fragmentArguments(fragment);
            String eventId = args == null ? null : args.getString(ARG_EVENT_ID);
            if (eventId != null && !eventId.isEmpty()) {
                lastDetailEvent = eventId;
                if (view != null) detailViews.put(view, eventId);
            }
        } catch (Throwable failure) {
            SpoilerFailures.report("detailView", MATCH_PAGE, failure);
        }
        return view;
    }

    /** The event of the match page {@code view} is in: the nearest registered ancestor, else the last page. */
    private static String headerEvent(View view) {
        ViewParent parent = view == null ? null : view.getParent();
        while (parent instanceof View) {
            String eventId = detailViews.get(parent);
            if (eventId != null) return eventId;
            parent = parent.getParent();
        }
        return lastDetailEvent;
    }

    /**
     * Patched before every return of the header fillers (the four methods that write the holder's
     * homeResult): on the match page header of a hidden match (behind {@value #MATCH_PAGE}) the score
     * cells show a dash and the penalties, aggregate, result box and winner marks are hidden. List rows
     * share the fillers and are left to {@link #maskRow}. The last mask is undone first, so a header
     * that is no longer hidden (un-marked, or full time without {@value #KEEP_FINAL}) is stock again.
     */
    public static void onHeader() {
        Object holder = null;
        try {
            int last = filling.size() - 1;
            if (last >= 0) holder = filling.remove(last);
        } catch (Throwable ignored) {
            return;
        }
        maskHeader(holder);
    }

    /**
     * The holders whose filler is running (main thread): the fillers reuse p2's register, so
     * {@link #enterHeader} pushes the holder at entry and {@link #onHeader} pops it at each return.
     * Fillers call each other, so this is a stack; a filler that throws leaves its entry below later pairs.
     */
    private static final ArrayList<Object> filling = new ArrayList<>();

    /** Patched at the start of the header fillers: {@code holder} is p2. */
    public static void enterHeader(Object holder) {
        try {
            if (filling.size() >= MAX_CREATING) filling.remove(0);
            filling.add(holder);
        } catch (Throwable failure) {
            Log.w(TAG, "enterHeader failed: " + failure.getClass().getName());
        }
    }

    private static void maskHeader(Object holder) {
        try {
            if (holder == null || !isDetailHeader(holder)) return;
            List<Undo> previous = headerUndo.remove(holder);
            if (previous != null) {
                Row scratch = new Row();
                scratch.undo = previous;
                undo(scratch);
            }
            if (!HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(MATCH_PAGE)) return;
            View anchor = headerView(holder, 0);
            if (!hidesMatch(headerEvent(anchor))) return;
            List<Undo> undo = new ArrayList<>();
            headerUndo.put(holder, undo);
            for (int i = 0; i < HEADER_VIEWS.length; i++) {
                View view = headerView(holder, i);
                if (i < HEADER_RESULTS) {
                    if (view instanceof TextView) setText(undo, (TextView) view, PLACEHOLDER);
                } else {
                    hide(undo, view, View.INVISIBLE);
                }
            }
        } catch (Throwable failure) {
            SpoilerFailures.report("onHeader", MATCH_PAGE, failure);
        }
    }

    // ---------------------------------------------------------------------------------------
    // Marking (long press on a row)
    // ---------------------------------------------------------------------------------------

    /** One entry of the long-press dialog (spoiler-free mode's, "Hide competitions"' and {@link MatchActions}'). */
    interface Action {
        String title(Row row, String eventId);

        void run(Context context, View root, Row row, String eventId);
    }

    /** Whether a mark hides everything the menu names, at the stage the row shows ({@link SpoilerMarks#menuTitle}). */
    private static boolean hidesEverything(Row row, String eventId) {
        try {
            if (!HevalSettings.isEnabled(LISTS) || !HevalSettings.isEnabled(MATCH_PAGE) || !HevalSettings.isEnabled(NOTIFICATIONS)) return false;
            Object model = row.model == null || !eventId.equals(row.eventId) ? null : eventModel(row.model);
            return SpoilerMarks.hides(true, model == null ? knownStageType(eventId) : stageType(model), keepFinal());
        } catch (Throwable unknown) {
            return false;
        }
    }

    private static final Action TOGGLE_MATCH = new Action() {
        @Override
        public String title(Row row, String eventId) {
            return SpoilerMarks.menuTitle(isMarked(eventId), hidesEverything(row, eventId));
        }

        @Override
        public void run(Context context, View root, Row row, String eventId) {
            boolean mark = !isMarked(eventId);
            boolean everything = hidesEverything(row, eventId);
            if (mark && HevalSettings.pickedHidden(MATCHES).size() >= HevalSettings.MAX_HIDDEN) {
                toast(context, "The marked matches list is full (" + HevalSettings.MAX_HIDDEN
                    + "). Remove some or clear it in Patch settings, Scores and spoilers, Marked matches.");
                return;
            }
            if (!HevalSettings.setHidden(MATCHES, eventId, mark)) {
                toast(context, "Could not save the change");
                return;
            }
            int stage = SpoilerMarks.UNKNOWN;
            if (mark) {
                HevalSettings.reportOptionsSeen(MATCHES, eventId, matchLabel(row, eventId));
                if (eventId.equals(row.eventId)) stage = remember(eventId, row.model);
            }
            // The row may have been rebound to another match while the dialog was open.
            if (eventId.equals(row.eventId)) {
                try {
                    if (mark && HevalSettings.isEnabled(LISTS) && SpoilerMarks.hides(true, stage, keepFinal())) {
                        Object holder = row.holder == null ? null : row.holder.get();
                        if (holder != null) mask(root, row, holder);
                    } else if (!mark) {
                        undo(row);
                    }
                } catch (Throwable failure) {
                    HevalSettings.reportFailure(LISTS, failure);
                }
            }
            toast(context, SpoilerMarks.menuResult(mark, everything));
        }
    };

    /** The dialog's entries for this row, in order: only those whose switch is on (and that fit the match). */
    private static List<Action> actions(Row row) {
        List<Action> actions = new ArrayList<>(4);
        if (HevalSettings.isEnabled(FEATURE_ID)) actions.add(TOGGLE_MATCH);
        if (HevalSettings.isEnabled(CompetitionFilter.FEATURE_ID)) actions.add(CompetitionFilter.TOGGLE);
        if (HevalSettings.isEnabled(MatchActions.COPY_ID)) actions.add(MatchActions.COPY);
        if (HevalSettings.isEnabled(MatchActions.CALENDAR_ID) && MatchActions.offersCalendar(row)) actions.add(MatchActions.CALENDAR);
        return actions;
    }

    private static final View.OnLongClickListener LONG_PRESS = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View root) {
            try {
                if (!longPressWanted()) return false;
                final Row row = rows.get(root);
                final String eventId = row == null ? null : row.eventId;
                if (eventId == null || eventId.isEmpty()) return false;
                return showDialog(root, row, eventId);
            } catch (Throwable failure) {
                Log.w(TAG, "Spoiler-free long press failed: " + failure.getClass().getName());
                return false;
            }
        }
    };

    /** False (nothing shown) when no entry fits this match. */
    private static boolean showDialog(final View root, final Row row, final String eventId) {
        final Context context = root.getContext();
        final List<Action> actions = actions(row);
        if (actions.isEmpty()) return false;
        String[] titles = new String[actions.size()];
        for (int i = 0; i < titles.length; i++) {
            titles[i] = actions.get(i).title(row, eventId);
        }
        new AlertDialog.Builder(context)
            .setTitle(matchLabel(row, eventId))
            .setItems(titles, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        actions.get(which).run(context, root, row, eventId);
                    } catch (Throwable failure) {
                        Log.w(TAG, "Spoiler-free action failed: " + failure.getClass().getName());
                    }
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
        return true;
    }

    /** "Home - Away" from the row's name views, else "Match <id>". */
    private static String matchLabel(Row row, String eventId) {
        String[] names = shownNames(row);
        return names == null ? "Match " + eventId : names[0] + " - " + names[1];
    }

    /** The two names the row shows, or null. */
    static String[] shownNames(Row row) {
        try {
            Object holder = row.holder == null ? null : row.holder.get();
            TextView[] names = names(holder);
            if (names.length == 2) {
                String home = names[0].getText().toString().trim();
                String away = names[1].getText().toString().trim();
                if (!home.isEmpty() && !away.isEmpty()) return new String[] {home, away};
            }
        } catch (Throwable ignored) {
            // The caller has a fallback.
        }
        return null;
    }

    static void toast(Context context, String text) {
        try {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // A toast is only feedback.
        }
    }
}
