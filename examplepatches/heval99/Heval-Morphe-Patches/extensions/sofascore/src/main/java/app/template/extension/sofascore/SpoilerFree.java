package app.template.extension.sofascore;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Spoiler-free mode" (Patch settings switch {@value #FEATURE_ID}, on by default): the user marks
 * a match on its match page or a whole competition on its page, and Sofascore then hides that
 * match's score where the user chose to (one Patch settings switch per surface, each on by default
 * and each depending on the master switch): {@value #NOTIFICATIONS} drops its pushes (for a marked
 * competition those of the matches the app has shown, see {@link EventCompetitions}),
 * {@value #LISTS} blanks the score and status cells of its match list rows (and hides its search
 * result score and the scores of the match card on team and competition pages, the team calendar and the Never Miss cards), {@value #WIDGET} blanks the scores of its home-screen widget row and shows the
 * kickoff time as its status, {@value #MATCH_PAGE} hides the match page's header score, score
 * tables, score tabs and incidents (and the share card's, and the score in the shared text) until full time, and
 * {@link SpoilerStandings#STANDINGS} drops the standings tables a marked match would move (2026-12-15,
 * see {@link SpoilerStandings}).
 *
 * <p>A marked match is hidden only until full time: once its status is "finished" its score shows
 * again on its own, unless {@value #KEEP_FINAL_HIDDEN} (off by default, depending on the master
 * switch) keeps finished marked matches hidden until the user un-marks them. Every surface asks
 * {@link #hidesScore(Object)} (pushes excepted, see {@link #blocksPush}).
 *
 * <p>The marks are two Patch settings lists, {@value #MATCHES} (Sofascore event ids, "12436870")
 * and {@value #COMPETITIONS} (UniqueTournament ids, keyed like "Hide competitions": "17" is the
 * Premier League). Both depend on the master switch, so {@link HevalSettings#getHidden} answers
 * empty (stock) while it is off, and the user can un-mark entries in Patch settings. Nothing leaves
 * the phone; finished matches stay in the list until the user un-marks them (at most
 * {@link HevalSettings#MAX_HIDDEN} marks per list).
 *
 * <p>Only the display changes: the Event objects, sorting, live updates, the database and every
 * other reader of the score are stock, so un-marking shows the current score at once.
 */
@SuppressWarnings("unused")
public final class SpoilerFree {
    static final String FEATURE_ID = "sofascore.spoiler_free";
    static final String NOTIFICATIONS = "sofascore.spoiler_notifications";
    static final String LISTS = "sofascore.spoiler_lists";
    static final String WIDGET = "sofascore.spoiler_widget";
    static final String KEEP_FINAL_HIDDEN = "sofascore.spoiler_keep_final";
    static final String MATCH_PAGE = "sofascore.spoiler_match_page";
    static final String MATCHES = "sofascore.spoiler_events";
    static final String COMPETITIONS = "sofascore.spoiler_competitions";
    private static final String TAG = "Morphe-Sofascore";

    /** Outside Sofascore's own 0x7f...... resource ids, so no inflated item clashes with it. */
    private static final int ITEM_ID = 0x7e5f0001;
    /** After the inflated items (their order is 0), inside the overflow menu. */
    private static final int ITEM_ORDER = 1000;

    /** Push targets ("open" -> "target") whose "id" is the event id. */
    private static final String[] EVENT_TARGETS = {"details", "highlights", "lineups", "event-player"};

    /** The widget row's score cells (layout widget_row_event); the patch checks the names exist. */
    private static final String[] WIDGET_SCORE_IDS = {
        "first_main", "second_main", "first_secondary", "second_secondary", "first_penalties", "second_penalties",
    };
    private static final String WIDGET_STATUS_ID = "status_text";

    /** The match card's texts with a score or how the match goes (layout featured_match_layout); the patch checks them. */
    private static final String[] FEATURED_SCORE_IDS = {"primary_score_home", "primary_score_away", "additional_text"};
    private static final String FEATURED_STATUS_ID = "bottom_text";

    private SpoilerFree() {
    }

    // ---------------------------------------------------------------------------------------
    // Checks
    // ---------------------------------------------------------------------------------------

    private static boolean isMatchMarked(String eventId) {
        return eventId != null && HevalSettings.isHidden(MATCHES, eventId);
    }

    private static boolean isCompetitionMarked(String competitionId) {
        return competitionId != null && HevalSettings.isHidden(COMPETITIONS, competitionId);
    }

    /** The key of a positive Integer id, else null. */
    private static String key(Object id) {
        return id instanceof Integer && (Integer) id > 0 ? Integer.toString((Integer) id) : null;
    }

    private static String eventKey(Object event) throws Exception {
        return event == null ? null : key(CountryFilter.call(event, "getId"));
    }

    /** The UniqueTournament of {@code event} (its tournament's), or null. */
    private static Object competition(Object event) throws Exception {
        Object tournament = event == null ? null : CountryFilter.call(event, "getTournament");
        return tournament == null ? null : CountryFilter.call(tournament, "getUniqueTournament");
    }

    private static String competitionKey(Object event) throws Exception {
        Object competition = competition(event);
        return competition == null ? null : key(CountryFilter.call(competition, "getId"));
    }

    /** Sofascore's status type of a match that is over; every other type (live, not started) hides. */
    static final String FINISHED = "finished";
    /** The status type of a match that has not started (no score yet). */
    static final String NOT_STARTED = "notstarted";

    /**
     * The shared decision, pure: a match's score is hidden when the match or its competition is
     * marked and the match is not over ({@code statusType} is not {@value #FINISHED}), or when
     * {@code keepFinalHidden} is on. A missing or unknown status hides (the safe side).
     */
    static boolean hidesScore(boolean matchMarked, boolean competitionMarked, String statusType, boolean keepFinalHidden) {
        if (!matchMarked && !competitionMarked) return false;
        return keepFinalHidden || !FINISHED.equals(statusType);
    }

    /** Event.getStatusType() ("inprogress", "finished", ...), or null when it cannot be read. */
    static String statusType(Object event) {
        try {
            Object type = event == null ? null : CountryFilter.call(event, "getStatusType");
            return type instanceof String ? (String) type : null;
        } catch (Throwable failure) {
            // Null hides a marked match (the safe side).
            SpoilerFailures.report("statusType", FEATURE_ID, failure);
            return null;
        }
    }

    /**
     * Whether a surface hides the score of Sofascore's Event {@code event} right now: marked (by id or
     * competition) and not finished, or finished with {@value #KEEP_FINAL_HIDDEN} on. Read at every
     * call, so a match shows its score again at the first redraw after full time. The one decision
     * for every score hook (lists, widget, and the match page hooks still to come).
     *
     * <p>A failure while finding out whether the match is marked shows the score (one error must not
     * hide every score in the app); once the match is known to be marked, a failure hides it (see
     * {@link #markedHides}). Both are logged once.
     */
    public static boolean hidesScore(Object event) {
        if (event == null) return false;
        boolean match;
        boolean competition;
        try {
            String key = eventKey(event);
            match = isMatchMarked(key);
            // A marked match's teams and status for the standings rule (fills in marks made before 2026-12-15).
            if (match) SpoilerStandings.seen(key, event);
            competition = !match && isCompetitionMarked(competitionKey(event));
            // Its alerts only name the match (the match lists are not the only place that shows one).
            if (competition) SpoilerStandings.noteCompetition(event);
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesScore.marks", FEATURE_ID, failure);
            return false;
        }
        if (!match && !competition) return false;
        return markedHides(match, competition, event);
    }

    /** A setting read, so tests can make it fail. */
    interface Flag {
        boolean get();
    }

    private static final Flag KEEP_FINAL_SWITCH = new Flag() {
        @Override
        public boolean get() {
            return HevalSettings.isEnabled(KEEP_FINAL_HIDDEN);
        }
    };

    /** The decision for a match already known to be marked (by id or competition). */
    static boolean markedHides(boolean match, boolean competition, Object event) {
        return markedHides(match, competition, event, KEEP_FINAL_SWITCH);
    }

    /** {@link #markedHides(boolean, boolean, Object)}; fails closed: the user asked for no score. */
    static boolean markedHides(boolean match, boolean competition, Object event, Flag keepFinalHidden) {
        try {
            return hidesScore(match, competition, statusType(event), keepFinalHidden.get());
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesScore.marked", FEATURE_ID, failure);
            return true;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Notifications
    // ---------------------------------------------------------------------------------------

    /** The push "icon" of the full-time result; every other icon (goal, start, half time, cards...) is live. */
    static final String FINISH_ICON = "finish";

    /** Which event ids are marked, by themselves or by their competition; {@link #blocksPush(String, Marks, boolean)} takes it so it stays pure. */
    interface Marks {
        boolean isMatchMarked(String eventId);
    }

    private static final Marks SETTINGS_MARKS = new Marks() {
        @Override
        public boolean isMatchMarked(String eventId) {
            return SpoilerFree.isMatchMarked(eventId) || isInMarkedCompetition(eventId);
        }
    };

    /** A match the app has never shown has no known competition: its alert passes. */
    static boolean isInMarkedCompetition(String eventId) {
        if (HevalSettings.getHidden(COMPETITIONS).isEmpty()) return false;
        return isCompetitionMarked(SpoilerStandings.competitionOf(eventId));
    }

    /**
     * Patched into FCMListenerService.onMessageReceived, behind {@value #NOTIFICATIONS}: true drops
     * the push before Sofascore handles it. {@code message} is the FCM message bundle; see
     * {@link #blocksPush(String, Marks, boolean)} for the rule.
     */
    public static boolean blocksPush(Bundle message) {
        try {
            if (message == null) return false;
            String json = message.getString("notification");
            noteFinished(json);
            return blocksPush(json, SETTINGS_MARKS, HevalSettings.isEnabled(KEEP_FINAL_HIDDEN));
        } catch (Throwable failure) {
            // Never drop a push because of an error.
            SpoilerFailures.report("blocksPush", NOTIFICATIONS, failure);
            return false;
        }
    }

    /** Tells the standings rule that a marked match is over; never keeps the push from being judged. */
    static void noteFinished(String json) {
        try {
            String match = finishedMatch(json);
            if (isMatchMarked(match)) SpoilerStandings.finished(match, System.currentTimeMillis());
        } catch (Throwable failure) {
            SpoilerFailures.report("noteFinished", SpoilerStandings.STANDINGS, failure);
        }
    }

    /** The event id of a full-time push, or null for every other push. */
    static String finishedMatch(String json) {
        if (json == null || !json.contains(FINISH_ICON)) return null;
        try {
            JSONObject push = new JSONObject(json);
            JSONObject open = push.optJSONObject("open");
            if (open == null || !FINISH_ICON.equals(push.opt("icon")) || !isEventTarget(open.optString("target"))) return null;
            return key(open.optInt("id"));
        } catch (JSONException unreadable) {
            return null;
        }
    }

    /**
     * Whether the push's "notification" JSON opens a match: a goal, card, line-ups, kick-off, half-time or
     * full-time alert, or one of a player in a match. News, transfers, tournaments and offers answer false, and so
     * does JSON that cannot be read.
     */
    static boolean opensMatch(String json) {
        if (json == null || json.isEmpty()) return false;
        try {
            JSONObject open = new JSONObject(json).optJSONObject("open");
            return open != null && isEventTarget(open.optString("target"));
        } catch (JSONException unreadable) {
            return false;
        }
    }

    private static boolean isEventTarget(String target) {
        for (String candidate : EVENT_TARGETS) {
            if (candidate.equals(target)) return true;
        }
        return false;
    }

    /**
     * The push rule, pure. {@code json} is the push's "notification" JSON: its "open" object names the
     * target (one of {@link #EVENT_TARGETS}) and the event "id", its "icon" the kind of alert
     * ("finish" is the full-time result; goals, kick-off, half time, cards and the rest are live). A
     * push of a marked match is dropped, except the full-time result while {@code keepFinalHidden} is
     * off (the score shows again at full time, like every other surface). A push of a marked match
     * without a readable icon is dropped (the safe side). Pushes carry no competition id: whether the
     * match's competition is marked is asked by its event id ({@link #isInMarkedCompetition}, 2026-12-26).
     * Unreadable JSON passes (stock).
     */
    static boolean blocksPush(String json, Marks marks, boolean keepFinalHidden) {
        try {
            if (json == null || json.isEmpty()) return false;
            JSONObject push = new JSONObject(json);
            JSONObject open = push.optJSONObject("open");
            if (open == null) return false;
            if (!isEventTarget(open.optString("target")) || !marks.isMatchMarked(key(open.optInt("id")))) return false;
            Object icon = push.opt("icon");
            boolean finalResult = icon instanceof String && FINISH_ICON.equals(icon);
            return keepFinalHidden || !finalResult;
        } catch (Throwable failure) {
            // Never drop a push because of an error (unreadable JSON passes, like stock).
            SpoilerFailures.report("blocksPush.json", NOTIFICATIONS, failure);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Match list rows
    // ---------------------------------------------------------------------------------------

    /** A score cell's state: the text Sofascore last set and whether its row's match is marked. */
    private static final class Cell {
        String text;
        boolean masked;
    }

    /** The score cells seen by the row hook (main thread only; views go with their rows). */
    private static final Map<View, Cell> cells = new WeakHashMap<>();
    private static volatile Method setText;

    /**
     * Patched into EventListScoreTextView.setText(String), behind {@value #LISTS}: remembers the
     * text and answers "" while the cell belongs to a marked match's row. Cells the row hook never
     * saw pass unchanged.
     */
    public static String scoreText(View view, String text) {
        try {
            Cell cell = cells.get(view);
            if (cell == null) return text;
            cell.text = text;
            return cell.masked ? "" : text;
        } catch (Throwable failure) {
            // Only the cell lookup can fail: whether the row is marked is unknown.
            SpoilerFailures.report("scoreText", LISTS, failure);
            return text;
        }
    }

    /**
     * Patched at the start of the match row binder, behind {@value #LISTS}, once per score cell of
     * the row (scores, period scores, aggregate, penalties and the status cell "FT"/"67'"): marks the
     * cell for this bind with {@link #hidesScore(Object)}, so every bind re-reads the mark and the
     * match status. A cell whose state flips (marked, un-marked, or the match reached full time) is
     * redrawn with its last text, so a recycled row never keeps a hidden or a stale score.
     */
    public static void markRow(View view, Object event) {
        try {
            if (view == null) return;
            boolean masked = hidesScore(event);
            Cell cell = cells.get(view);
            if (cell == null) {
                if (!masked) return;
                cell = new Cell();
                cells.put(view, cell);
            }
            if (cell.masked == masked) return;
            cell.masked = masked;
            if (cell.text == null) return;
            Method method = setText;
            if (method == null) {
                method = view.getClass().getMethod("setText", String.class);
                setText = method;
            }
            method.invoke(view, cell.text);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
    }

    // ---------------------------------------------------------------------------------------
    // Compose match rows (main Matches tab, team, league, live, favourites, match page lists).
    // Apart from the main Matches tab these screens are expected from static analysis of who
    // renders the row model, not observed on a device.
    // ---------------------------------------------------------------------------------------

    private static final int MAX_NOTED = 8192;

    /**
     * The row mapper's decision per event id, for {@link #maskRow}: TRUE = the row hides its score
     * ({@link #hidesScore(Object)} at mapping time, the status included), FALSE = the match is marked
     * but its score shows (finished). Only these exceptions are kept; an absent id falls back to the
     * match's own mark. Access-ordered, so a row still being drawn stays; the least recently used id
     * is dropped past {@link #MAX_NOTED}.
     */
    private static final Map<Integer, Boolean> rowDecisions = new LinkedHashMap<Integer, Boolean>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> eldest) {
            return size() > MAX_NOTED;
        }
    };

    /** Line class -> its score fields (home/away line objects share one class), or an empty array. */
    private static final Map<Class<?>, Field[]> scoreFields = new HashMap<>();

    /**
     * Patched into the Compose row mapper just before it builds the row model, with the Event: the
     * row model only carries the event id, so the decision (marks and status) is made here and
     * noted for {@link #maskRow}. Every mapping decides again, so a new status from Sofascore (full
     * time) or a changed mark applies to the row built from it. Behind {@value #LISTS}.
     */
    public static void noteEvent(Object event) {
        try {
            if (event == null) return;
            // Every mapped Event passes here, also with the lists switch off: the standings rule's sighting.
            SpoilerStandings.seenIfMarked(event);
            // The competition of each event id, for alerts and knockout trees, which only name the match.
            SpoilerStandings.noteCompetition(event);
            if (!HevalSettings.isEnabled(LISTS)) return;
            Object id = CountryFilter.call(event, "getId");
            if (!(id instanceof Integer)) return;
            boolean match = isMatchMarked(key(id));
            boolean competition = !match && isCompetitionMarked(competitionKey(event));
            boolean hidden = (match || competition) && markedHides(match, competition, event);
            noteRow((Integer) id, match, hidden);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
    }

    /** Records the mapper's decision for {@code eventId} (only the exceptions, see {@link #rowDecisions}). */
    static void noteRow(int eventId, boolean matchMarked, boolean hidden) {
        synchronized (rowDecisions) {
            if (hidden) {
                rowDecisions.put(eventId, Boolean.TRUE);
            } else if (matchMarked) {
                rowDecisions.put(eventId, Boolean.FALSE);
            } else {
                rowDecisions.remove(eventId);
            }
        }
    }

    /**
     * Whether the row model of {@code eventId} hides its score: the mapper's decision, else the
     * match's own mark (a row the mapper did not decide, such as an old row copied by the live status
     * tick, which only runs for live matches; an unknown status hides).
     */
    static boolean rowHidden(int eventId, boolean matchMarked) {
        synchronized (rowDecisions) {
            Boolean decided = rowDecisions.get(eventId);
            return decided != null ? decided : matchMarked;
        }
    }

    /**
     * Patched into the start of the Compose row model's constructor with its first five arguments
     * (event id, kickoff text, status text, home line, away line): for a row that hides its score
     * ({@link #rowHidden}) the score fields of both team lines are set to null (the row shows no
     * score) and null is returned as the status text (the live minute or "FT"); otherwise
     * {@code timeLower} comes back unchanged. The kickoff time and the team names stay. The live
     * status copy passes the lines of the row it copies, so it keeps that row's decision. Behind
     * {@value #LISTS} and its master switch.
     */
    public static Object maskRow(int eventId, Object timeUpper, Object timeLower, Object home, Object away) {
        try {
            if (!HevalSettings.isEnabled(LISTS)) return timeLower;
            if (!rowHidden(eventId, isMatchMarked(eventId > 0 ? Integer.toString(eventId) : null))) return timeLower;
        } catch (Throwable failure) {
            // Whether the row is hidden is unknown: stock.
            HevalSettings.reportFailure(LISTS, failure);
            return timeLower;
        }
        // The row hides its score: a failure on one line still clears the other and hides the status.
        clearScoresOfLine(home);
        clearScoresOfLine(away);
        return null;
    }

    private static void clearScoresOfLine(Object line) {
        try {
            clearScores(line);
        } catch (Throwable failure) {
            SpoilerFailures.report("maskRow.clear", LISTS, failure);
        }
    }

    private static void clearScores(Object line) throws Exception {
        if (line == null) return;
        Field[] fields = scoreFieldsOf(line.getClass());
        for (Field field : fields) {
            field.set(line, null);
        }
    }

    /**
     * The last three declared fields of the type that the line class declares four times (the name,
     * game score, set score and score cells are all RowText; the patch checked this shape), in
     * field-name order (the patch checks that this is the constructor order): game score, set score, score. Empty
     * when the shape is not as expected.
     */
    static Field[] scoreFieldsOf(Class<?> type) {
        synchronized (scoreFields) {
            Field[] cached = scoreFields.get(type);
            if (cached != null) return cached;
            Field[] found = new Field[0];
            try {
                Map<Class<?>, List<Field>> byType = new LinkedHashMap<>();
                for (Field field : type.getDeclaredFields()) {
                    Class<?> fieldType = field.getType();
                    if (Modifier.isStatic(field.getModifiers()) || fieldType.isPrimitive()) continue;
                    List<Field> same = byType.get(fieldType);
                    if (same == null) {
                        same = new ArrayList<>();
                        byType.put(fieldType, same);
                    }
                    same.add(field);
                }
                List<Field> cells = null;
                for (List<Field> same : byType.values()) {
                    if (same.size() == 4) {
                        if (cells != null) {
                            cells = null;
                            break;
                        }
                        cells = same;
                    }
                }
                if (cells != null) {
                    // The patch pins the constructor order to the name order; sort here so the result
                    // never depends on the order getDeclaredFields() happens to return.
                    Collections.sort(cells, new Comparator<Field>() {
                        @Override
                        public int compare(Field a, Field b) {
                            return a.getName().compareTo(b.getName());
                        }
                    });
                    found = new Field[] {cells.get(1), cells.get(2), cells.get(3)};
                    for (Field field : found) {
                        field.setAccessible(true);
                    }
                } else {
                    HevalSettings.reportFailure(LISTS, new IllegalStateException("EventTeamLine shape changed"));
                }
            } catch (Throwable failure) {
                found = new Field[0];
                HevalSettings.reportFailure(LISTS, failure);
            }
            scoreFields.put(type, found);
            return found;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Home-screen widget
    // ---------------------------------------------------------------------------------------

    /**
     * Patched before the widget row builder returns, behind {@value #WIDGET}: for a match whose
     * score is hidden ({@link #hidesScore(Object)}) the score cells are emptied and the status cell
     * shows the kickoff time. The widget redraws on its own schedule, so a finished match shows its
     * score at the widget's next refresh.
     */
    public static void maskWidgetRow(Context context, RemoteViews row, Object event) {
        try {
            if (context == null || row == null || !hidesScore(event)) return;
            String pkg = context.getPackageName();
            for (String name : WIDGET_SCORE_IDS) {
                int id = context.getResources().getIdentifier(name, "id", pkg);
                if (id != 0) row.setTextViewText(id, "");
            }
            int status = context.getResources().getIdentifier(WIDGET_STATUS_ID, "id", pkg);
            String kickoff = kickoffTime(context, event);
            if (status != 0 && kickoff != null) row.setTextViewText(status, kickoff);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(WIDGET, failure);
        }
    }

    /** The kickoff time as the phone writes it, or null when it cannot be read. */
    private static String kickoffTime(Context context, Object event) throws Exception {
        Object start = CountryFilter.call(event, "getStartTimestamp");
        return start instanceof Long ? DateFormat.getTimeFormat(context).format(new Date((Long) start * 1000L)) : null;
    }

    // ---------------------------------------------------------------------------------------
    // The match card on team and competition pages (2026-12-26)
    // ---------------------------------------------------------------------------------------

    /** Whether the match card shows how a match with this status goes: it leaves the scores out of a match that is not played. */
    static boolean cardShowsResult(String statusType) {
        return !NOT_STARTED.equals(statusType) && !"postponed".equals(statusType) && !"canceled".equals(statusType);
    }

    /**
     * Patched before every return of FeaturedMatchView's bind, with the card and its match ({@value #LISTS}, read
     * here): while {@link #hidesScore(Object)} holds, both scores and the series score are emptied and the
     * status shows the kickoff time, like the widget row. The bind sets every one of these texts itself, so
     * the next bind brings them back.
     */
    public static void maskFeaturedMatch(Object card, Object event) {
        try {
            if (!(card instanceof View) || !HevalSettings.isEnabled(LISTS) || !hidesScore(event) || !cardShowsResult(statusType(event))) return;
            View view = (View) card;
            for (String name : FEATURED_SCORE_IDS) setCardText(view, name, "");
            setCardText(view, FEATURED_STATUS_ID, kickoffTime(view.getContext(), event));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
    }

    /**
     * Patched into the builders of the team calendar's days and of the Never Miss cards' match, right after
     * they read a display score or the winner code of {@code event} ({@value #LISTS}, read here): null, the
     * app's own value for a match without a score, while {@link #hidesScore(Object)} holds. Added 2026-12-26.
     */
    public static Integer listScore(Object event, Integer value) {
        try {
            return value != null && HevalSettings.isEnabled(LISTS) && hidesScore(event) ? null : value;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
            return value;
        }
    }

    private static void setCardText(View card, String name, String text) {
        int id = card.getResources().getIdentifier(name, "id", card.getContext().getPackageName());
        View part = id == 0 ? null : card.findViewById(id);
        if (part instanceof TextView) ((TextView) part).setText(text);
    }

    // ---------------------------------------------------------------------------------------
    // Match page header. Which views each sport's header uses is read from the app's code
    // (static analysis), not observed on a device.
    // ---------------------------------------------------------------------------------------

    /**
     * Header parts besides the result view that show the score, by layout id name (the patch checks
     * the names exist): the football goal scorers under the result, and the tennis and volleyball
     * scores shown in the collapsed toolbar.
     */
    static final String[] HEADER_SCORE_IDS = {
        "additional_info_container", "container_result_collapsed", "collapsed_result_first_team",
        "collapsed_result_second_team", "collapsed_result_view",
    };

    /** Each match page header's last decision (main thread only; headers go with their activity). */
    private static final Map<View, Boolean> headers = new WeakHashMap<>();
    /** The header views this class made INVISIBLE, so only those are made visible again. */
    private static final Map<View, Boolean> hiddenViews = new WeakHashMap<>();

    /**
     * Patched into the start of every match page header's setEvent(Event) (one per sport family; the
     * activity calls it with every update of the match, so a status change is seen at once), behind
     * {@value #MATCH_PAGE}: while {@link #hidesScore(Object)} holds the header's result view (score,
     * live minute, period scores) and {@link #HEADER_SCORE_IDS} are INVISIBLE (the layout keeps its
     * size, the team names and logos stay); otherwise the views this class hid are shown again. A
     * match that has not started has no score yet, so its kickoff date stays. Live ticks of the
     * minute only change text inside the hidden view.
     */
    public static void onHeader(Object header, Object event) {
        try {
            if (!(header instanceof View)) return;
            View view = (View) header;
            boolean hidden = HevalSettings.isEnabled(MATCH_PAGE) && hidesScore(event) && !NOT_STARTED.equals(statusType(event));
            headers.put(view, hidden);
            Object result = CountryFilter.call(header, "getResultView");
            if (result instanceof View) apply((View) result, hidden);
            String pkg = view.getContext().getPackageName();
            for (String name : HEADER_SCORE_IDS) {
                int id = view.getResources().getIdentifier(name, "id", pkg);
                View part = id == 0 ? null : view.findViewById(id);
                if (part != null) apply(part, hidden);
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
        }
    }

    /**
     * Patched into the start of the header's setResultView(ViewGroup): a result view inflated while
     * setEvent runs (the layout changes with the match status) gets the header's current decision.
     */
    public static void onResultView(Object header, Object resultView) {
        try {
            Boolean hidden = headers.get(header);
            if (hidden != null && resultView instanceof View) apply((View) resultView, hidden);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
        }
    }

    /**
     * Patched into the start of the football header's setFootballGoals(List): true skips the goal
     * scorers list while the header hides its score (the list would make its container visible).
     */
    public static boolean hidesHeaderGoals(Object header) {
        try {
            Boolean hidden = headers.get(header);
            return hidden != null && hidden;
        } catch (Throwable failure) {
            // The header's decision could not be read.
            SpoilerFailures.report("hidesHeaderGoals", MATCH_PAGE, failure);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Match page Details tab: the period score tables and the period points graph.
    // ---------------------------------------------------------------------------------------

    /** A Details module's state: whether it is masked and the visibility the app last asked for. */
    private static final class Module {
        boolean masked;
        int requested;
        boolean applying;
    }

    private static final Map<View, Module> modules = new WeakHashMap<>();

    /**
     * Patched into the start of a score module's bind method (the period score tables of the
     * Details tab and the period points graph), behind {@value #MATCH_PAGE}: while the page hides
     * the score (the rule of {@link #onHeader}) the module is GONE; when it no longer does, it gets
     * back the visibility the app last asked for.
     */
    public static void maskModule(Object module, Object event) {
        try {
            if (!(module instanceof View)) return;
            View view = (View) module;
            boolean masked = HevalSettings.isEnabled(MATCH_PAGE) && hidesScore(event) && !NOT_STARTED.equals(statusType(event));
            Module state = modules.get(view);
            if (state == null) {
                if (!masked) return;
                state = new Module();
                state.requested = view.getVisibility();
                modules.put(view, state);
            }
            if (state.masked == masked) return;
            state.masked = masked;
            state.applying = true;
            try {
                view.setVisibility(masked ? View.GONE : state.requested);
            } finally {
                state.applying = false;
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
        }
    }

    /**
     * Patched into the start of the share modal's match header bind (its second argument is not the
     * Event): the header (score, status, teams) is GONE like a Details module, so a shared card of a
     * hidden match carries no score.
     */
    public static void maskShareHeader(Object header, Object unused, Object event) {
        maskModule(header, event);
    }

    /**
     * Patched into the start of the Details modules' shared setVisibility(int) (the base class of the
     * score tables, which set their own visibility while they bind): a masked module stays GONE and
     * the requested value is kept for {@link #maskModule}. Other modules pass unchanged.
     */
    public static int moduleVisibility(Object module, int visibility) {
        try {
            Module state = modules.get(module);
            if (state == null || state.applying) return visibility;
            state.requested = visibility;
            return state.masked ? View.GONE : visibility;
        } catch (Throwable failure) {
            // The module's state could not be read.
            SpoilerFailures.report("moduleVisibility", MATCH_PAGE, failure);
            return visibility;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Phase 3: match page tabs, incidents, the share card's incidents and search results.
    // Which screen each hook reaches is read from the app's code (static analysis), not
    // observed on a device.
    // ---------------------------------------------------------------------------------------

    /**
     * The match page tabs a hidden page drops, by tab enum constant name (the patch checks they
     * exist): every tab that shows the score or how the match goes. Details, the prematch tabs, odds,
     * matches and contribute stay. Standings and the knockout tree go too (2026-12-14): a live match
     * moves its competition's live table and the tree shows aggregate results.
     */
    static final String[] SPOILER_TABS = {
        "COMMENTARY", "AI_INSIGHTS", "OVERS", "SCORECARD", "GAMES", "LINEUPS", "BOX_SCORE", "STATISTICS",
        "MMA_STATISTICS", "HOCKEY_PLAY_BY_PLAY", "GRAPHS", "MEDIA", "STANDINGS", "CUP_TREE",
    };

    /** Whether a hidden page drops the tab named {@code name}. */
    static boolean dropsTab(String name) {
        if (name == null) return false;
        for (String tab : SPOILER_TABS) {
            if (tab.equals(name)) return true;
        }
        return false;
    }

    /** Removes the tabs a hidden page drops from {@code tabs} (enum constants), in place; pure. */
    static void removeSpoilerTabs(List<?> tabs) {
        for (int i = tabs.size() - 1; i >= 0; i--) {
            Object tab = tabs.get(i);
            if (tab instanceof Enum && dropsTab(((Enum<?>) tab).name())) tabs.remove(i);
        }
    }

    /**
     * The match page rule of {@link #onHeader} for an Event: {@value #MATCH_PAGE} is on, the shared
     * decision hides the score and the match has started.
     */
    static boolean matchPageHides(Object event) {
        return event != null && HevalSettings.isEnabled(MATCH_PAGE) && hidesScore(event) && !NOT_STARTED.equals(statusType(event));
    }

    /**
     * Patched into the share button, right after it asked whether the match has not started: true shares
     * "Home - Away" (the app's own text for a match without a score), so the shared text of a hidden match
     * says no more than its shared picture. Added 2026-12-26.
     */
    public static boolean sharesNoScore(boolean notStarted, Object event) {
        try {
            return notStarted || matchPageHides(event);
        } catch (Throwable failure) {
            // Whether the match is marked is unknown (hidesScore handles its own failures).
            SpoilerFailures.report("sharesNoScore", MATCH_PAGE, failure);
            return notStarted;
        }
    }

    /** The Activity behind {@code host} (a Context, unwrapped through ContextWrapper), or null. */
    static Activity activityOf(Object host) {
        Object current = host;
        for (int depth = 0; current != null && depth < 16; depth++) {
            if (current instanceof Activity) return (Activity) current;
            if (!(current instanceof ContextWrapper)) return null;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    /**
     * The page decision for a match page surface that only has a Context (or the activity): the
     * match of the page behind it (noted by {@link #onMatch} or {@link #onHeadData}) with the rule of
     * {@link #matchPageHides}. False (stock) for every other screen and on any failure.
     */
    public static boolean pageHides(Object host) {
        try {
            Activity activity = activityOf(host);
            Page page = activity == null ? null : pages.get(activity);
            // Only a match page's subject counts (a competition page's subject is a UniqueTournament).
            return page != null && isEvent(page.subject) && matchPageHides(page.subject);
        } catch (Throwable failure) {
            // The page's match could not be found (hidesScore handles its own failures).
            SpoilerFailures.report("pageHides", MATCH_PAGE, failure);
            return false;
        }
    }

    /**
     * Whether the Details modules that show how a match goes are dropped for {@code event} (the Details
     * fragment's own match; null when unknown): the master switch and {@value #MATCH_PAGE} are on, the
     * match or its competition is marked and the match is not over (or {@value #KEEP_FINAL_HIDDEN} is on).
     * Before kick-off counts as hidden (a marked match opened before kick-off must not show its momentum
     * graph once it is live, and a restored page needs no head data). When
     * {@code event} is null the match page subject of {@code host} (an Activity or its Context) is used.
     * Read when the page builds its modules: un-marking shows them again only after the page is reopened.
     * False (stock) on any failure, reported under {@value #MATCH_PAGE}.
     */
    public static boolean marksPage(Object event, Object host) {
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(MATCH_PAGE)) return false;
            Object subject = event;
            if (subject == null) {
                Activity activity = activityOf(host);
                Page page = activity == null ? null : pages.get(activity);
                subject = page != null && isEvent(page.subject) ? page.subject : null;
            }
            if (subject == null) return false;
            boolean match = isMatchMarked(eventKey(subject));
            boolean competition = !match && isCompetitionMarked(competitionKey(subject));
            // A finished match shows its modules again unless final scores stay hidden (2026-12-14).
            return (match || competition) && markedHides(match, competition, subject);
        } catch (Throwable failure) {
            SpoilerFailures.report("marksPage", MATCH_PAGE, failure);
            return false;
        }
    }

    /**
     * Patched into the match page's tab builder right after it takes the Event out of the head data
     * (it may run before the observer that calls {@link #onMatch}), behind the master switch read here:
     * notes the Event as the page's match, so the tab filter and the incidents see it.
     */
    public static void onHeadData(Object activity, Object event) {
        try {
            if (HevalSettings.isEnabled(FEATURE_ID)) setSubject(activity, event, true);
        } catch (Throwable failure) {
            Log.w(TAG, "Spoiler-free head data not noted: " + failure.getClass().getName());
        }
    }

    /**
     * Patched into the tab builder just before it hands the tab list to the pager adapter: removes
     * {@link #SPOILER_TABS} from the list (the builder's own ArrayList) while the page hides the score.
     * The tabs come back when the builder runs again after full time.
     */
    public static void filterTabs(Object activity, List<?> tabs) {
        try {
            if (tabs != null && pageHides(activity)) removeSpoilerTabs(tabs);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
        }
    }

    /**
     * Patched into navigateToTab after it casts its receiver to the activity: true makes it answer
     * "not navigated" for a tab {@link #filterTabs} removed, so a Details card cannot add it back.
     */
    public static boolean blocksTab(Enum<?> tab, Object activity) {
        try {
            return tab != null && dropsTab(tab.name()) && pageHides(activity);
        } catch (Throwable failure) {
            SpoilerFailures.report("blocksTab", MATCH_PAGE, failure);
            return false;
        }
    }

    /**
     * Patched into the start of the incidents adapter's fill method with the adapter's Context and the
     * incidents: a new empty list for a hidden page (goals, cards, period rows and the running score
     * all come from it), else {@code incidents} unchanged. The stock list is never changed (it may
     * be the response's own list or an immutable empty one).
     */
    public static List<?> incidents(Context context, List<?> incidents) {
        try {
            return incidentsFor(incidents, incidents != null && pageHides(context));
        } catch (Throwable failure) {
            SpoilerFailures.report("incidents", MATCH_PAGE, failure);
            return incidents;
        }
    }

    /** A new empty list when {@code hidden}, else {@code incidents}; null stays null and the input is never changed. Pure. */
    static List<?> incidentsFor(List<?> incidents, boolean hidden) {
        return incidents != null && hidden ? new ArrayList<Object>() : incidents;
    }

    /** Clears {@code incidents} when {@code hidden}. Pure apart from the list. */
    static void clearWhen(ArrayList<?> incidents, boolean hidden) {
        if (incidents != null && hidden) incidents.clear();
    }

    /** {@link #incidentsFor} for the share modal's ArrayList. Pure. */
    static ArrayList<?> shareIncidentsFor(ArrayList<?> incidents, boolean hidden) {
        return incidents != null && hidden ? new ArrayList<Object>() : incidents;
    }

    /**
     * Patched into the start of the period incidents grouping (basketball and ice hockey adapters)
     * with the ArrayList its caller has just built and the match: cleared while the match page rule
     * hides the score.
     */
    public static void clearIfHidden(ArrayList<?> incidents, Object event) {
        try {
            if (incidents != null) clearWhen(incidents, matchPageHides(event));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
        }
    }

    /**
     * Patched into the Details tab's esports block (2026-12-21) with the match, right after the app's own
     * best-of check: true takes the app's "skip the series block" branch, so the best-of strip (which
     * fills in the series score), the games title and every game row (map score and winner) are not
     * added, while the match page rule of {@link #matchPageHides} (master switch on) hides the score.
     */
    public static boolean hidesEsportsSeries(Object event) {
        try {
            return event != null && HevalSettings.isEnabled(FEATURE_ID) && matchPageHides(event);
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesEsportsSeries", MATCH_PAGE, failure);
            return false;
        }
    }

    /**
     * Patched into the Details tab's point-by-point loader (2026-12-24) with the list the response holds
     * and the match: a new empty list (the loader's own answer when there is none, so the tennis card with
     * the games of each set is not built) while {@link #matchPageHides} (master switch on) hides the score,
     * else {@code points} unchanged. The stock list is never changed.
     */
    public static List<?> pointByPoint(List<?> points, Object event) {
        try {
            return incidentsFor(points, event != null && HevalSettings.isEnabled(FEATURE_ID) && matchPageHides(event));
        } catch (Throwable failure) {
            SpoilerFailures.report("pointByPoint", MATCH_PAGE, failure);
            return points;
        }
    }

    private static final String EVENT_CLASS = "com.sofascore.model.mvvm.model.Event";

    /** Whether {@code subject} is Sofascore's Event (or a subclass such as FootballEvent), by class name. */
    static boolean isEvent(Object subject) {
        for (Class<?> type = subject == null ? null : subject.getClass(); type != null; type = type.getSuperclass()) {
            if (EVENT_CLASS.equals(type.getName())) return true;
        }
        return false;
    }
    private static final Map<Class<?>, Method> eventGetters = new HashMap<>();

    /** The match of the share modal: its only no-argument method returning Event (the patch checks it). */
    static Object modalEvent(Object modal) throws Exception {
        if (modal == null) return null;
        Class<?> type = modal.getClass();
        Method getter;
        synchronized (eventGetters) {
            getter = eventGetters.get(type);
            if (getter == null && !eventGetters.containsKey(type)) {
                for (Method method : type.getDeclaredMethods()) {
                    if (method.getParameterTypes().length == 0 && EVENT_CLASS.equals(method.getReturnType().getName())
                        && !Modifier.isStatic(method.getModifiers())) {
                        method.setAccessible(true);
                        getter = method;
                        break;
                    }
                }
                eventGetters.put(type, getter);
            }
        }
        return getter == null ? null : getter.invoke(modal);
    }

    /**
     * Patched after every read of the share modal's incidents with the modal: a new empty list for a
     * hidden match (the share card then has no goal rows or scorers), else {@code incidents}.
     */
    public static ArrayList<?> shareIncidents(Object modal, ArrayList<?> incidents) {
        try {
            return incidents == null ? null : shareIncidentsFor(incidents, matchPageHides(modalEvent(modal)));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(MATCH_PAGE, failure);
            return incidents;
        }
    }

    /**
     * Patched before the search result row binder returns, behind {@value #LISTS} (read here): the
     * score view is INVISIBLE for a match whose score is hidden. The binder sets that view's
     * visibility on every bind, so a recycled row needs no restore.
     */
    public static void maskSearchScore(Object score, Object event) {
        try {
            if (!(score instanceof View) || !HevalSettings.isEnabled(LISTS) || !hidesScore(event)) return;
            View view = (View) score;
            if (view.getVisibility() == View.VISIBLE) view.setVisibility(View.INVISIBLE);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(LISTS, failure);
        }
    }

    /** Hides a visible view, or shows again a view this class hid; views the app hid itself stay as they are. */
    private static void apply(View view, boolean hidden) {
        if (hidden) {
            if (view.getVisibility() == View.VISIBLE) {
                view.setVisibility(View.INVISIBLE);
                hiddenViews.put(view, Boolean.TRUE);
            }
        } else if (hiddenViews.remove(view) != null && view.getVisibility() == View.INVISIBLE) {
            view.setVisibility(View.VISIBLE);
        }
    }

    // ---------------------------------------------------------------------------------------
    // Menu items
    // ---------------------------------------------------------------------------------------

    /**
     * The item and the subject (Event or UniqueTournament) of each open match or competition page.
     * The item is held weakly: a MenuItem reaches its menu and so its Activity, and a value that
     * strongly reaches its own WeakHashMap key never lets the entry clear (one leaked page per page
     * opened). The menu holds its item for as long as it is shown.
     */
    static final class Page {
        private WeakReference<MenuItem> item;
        Object subject;

        void setItem(MenuItem menuItem) {
            item = menuItem == null ? null : new WeakReference<>(menuItem);
        }

        MenuItem item() {
            return item == null ? null : item.get();
        }
    }

    /** Weakly keyed by the page's Activity (Object so the unit test can key it without android.jar). */
    private static final Map<Object, Page> pages = new WeakHashMap<>();

    private static Page page(Object host) {
        return host instanceof Activity ? pageFor(host) : null;
    }

    /** The page state of {@code key}, created on first use. */
    static Page pageFor(Object key) {
        Page page = pages.get(key);
        if (page == null) {
            page = new Page();
            pages.put(key, page);
        }
        return page;
    }

    /**
     * Patched into EventActivity.onCreateOptionsMenu, behind the master switch: adds "Spoiler-free:
     * on/off" for this match (hidden until the match is known, see {@link #onMatch}).
     */
    public static void addMatchItem(Object activity, Menu menu) {
        addItem(activity, menu, true);
    }

    /** Patched into LeagueActivity.onCreateOptionsMenu, behind the master switch: the competition's item. */
    public static void addCompetitionItem(Object activity, Menu menu) {
        addItem(activity, menu, false);
    }

    /** Patched into EventActivity's only (Event)V method (it refreshes the menu with the match), behind the master switch. */
    public static void onMatch(Object activity, Object event) {
        setSubject(activity, event, true);
    }

    /** Patched into LeagueActivity's only (UniqueTournament)V method, behind the master switch. */
    public static void onCompetition(Object activity, Object uniqueTournament) {
        setSubject(activity, uniqueTournament, false);
    }

    private static void addItem(Object host, Menu menu, final boolean match) {
        try {
            final Page page = page(host);
            if (page == null || menu == null) return;
            // Held weakly by the handler too, so nothing here outlives the page.
            final WeakReference<Activity> pageActivity = new WeakReference<>((Activity) host);
            menu.removeItem(ITEM_ID);
            MenuItem item = menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, "Spoiler-free");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem clicked) {
                    try {
                        Activity activity = pageActivity.get();
                        if (activity == null) return true;
                        toggle(activity, page, match);
                        refresh(page, match);
                    } catch (Throwable failure) {
                        Log.w(TAG, "Spoiler-free toggle failed: " + failure.getClass().getName());
                    }
                    return true;
                }
            });
            page.setItem(item);
            refresh(page, match);
        } catch (Throwable failure) {
            Log.w(TAG, "Spoiler-free item not added: " + failure.getClass().getName());
        }
    }

    private static void setSubject(Object host, Object subject, boolean match) {
        try {
            Page page = page(host);
            if (page == null || subject == null) return;
            page.subject = subject;
            if (match && isEvent(subject)) {
                SpoilerStandings.seenIfMarked(subject);
                SpoilerStandings.noteCompetition(subject);
            }
            refresh(page, match);
        } catch (Throwable failure) {
            Log.w(TAG, "Spoiler-free subject not set: " + failure.getClass().getName());
        }
    }

    /** The item's title for the current subject; hidden while the subject is unknown. */
    private static void refresh(Page page, boolean match) throws Exception {
        MenuItem item = page.item();
        if (item == null) return;
        Object subject = page.subject;
        String key = subjectKey(subject, match);
        item.setVisible(key != null);
        if (key == null) return;
        String title;
        if (match && isCompetitionMarked(competitionKey(subject))) {
            title = "Spoiler-free: on (competition)";
        } else {
            title = HevalSettings.isHidden(match ? MATCHES : COMPETITIONS, key) ? "Spoiler-free: on" : "Spoiler-free: off";
        }
        item.setTitle(title);
    }

    private static String subjectKey(Object subject, boolean match) throws Exception {
        if (subject == null) return null;
        return match ? eventKey(subject) : key(CountryFilter.call(subject, "getId"));
    }

    private static void toggle(Activity activity, Page page, boolean match) throws Exception {
        Object subject = page.subject;
        String key = subjectKey(subject, match);
        if (key == null) return;
        if (match && isCompetitionMarked(competitionKey(subject))) {
            toast(activity, "The whole competition is spoiler-free. Turn it off on the competition page.");
            return;
        }
        String listId = match ? MATCHES : COMPETITIONS;
        boolean mark = !HevalSettings.isHidden(listId, key);
        if (!HevalSettings.setHidden(listId, key, mark)) {
            toast(activity, "Could not save the change");
            return;
        }
        if (mark) HevalSettings.reportOptionsSeen(listId, key, match ? matchLabel(subject, key) : competitionLabel(subject, key));
        // The standings rule's match data (teams, competition, kickoff) next to the mark.
        if (match && mark) SpoilerStandings.seen(key, subject);
        if (match && !mark) SpoilerStandings.forget(key);
        if (!match && mark) SpoilerStandings.keepCompetition(key);
        toast(activity, mark ? "Spoiler-free on: scores and alerts are hidden" : "Spoiler-free off");
    }

    /** "Home - Away", else "Match <id>". */
    private static String matchLabel(Object event, String key) {
        try {
            String home = teamName(CountryFilter.call(event, "getHomeTeam"));
            String away = teamName(CountryFilter.call(event, "getAwayTeam"));
            if (home != null && away != null) return home + " - " + away;
        } catch (Throwable ignored) {
            // Fall back to the id below.
        }
        return "Match " + key;
    }

    private static String teamName(Object team) throws Exception {
        Object name = team == null ? null : CountryFilter.call(team, "getName");
        return name instanceof String && !((String) name).trim().isEmpty() ? ((String) name).trim() : null;
    }

    /** "category · name" like "Hide competitions", else "Competition <id>". */
    private static String competitionLabel(Object uniqueTournament, String key) {
        try {
            Object category = CountryFilter.call(uniqueTournament, "getCategory");
            Object categoryName = category == null ? null : CountryFilter.call(category, "getName");
            Object name = CountryFilter.call(uniqueTournament, "getName");
            String label = CompetitionFilter.label(categoryName instanceof String ? (String) categoryName : null,
                name instanceof String ? (String) name : null);
            if (label != null) return label;
        } catch (Throwable ignored) {
            // Fall back to the id below.
        }
        return "Competition " + key;
    }

    private static void toast(Context context, String text) {
        try {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // A toast is only feedback.
        }
    }
}
