package app.template.extension.fotmob;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Spoiler-free mode" (Patch settings switch {@value #FEATURE_ID}, on by default): the user marks
 * a match on its page or a whole competition on its page, and while a marked match is live FotMob
 * posts no alert for it, and the match rows, the match page header, the share text, the
 * live-update notification and the home-screen live score widget show no score. Each of those
 * surfaces has its own Patch settings switch ({@value #NOTIFICATIONS}, {@value #LISTS},
 * {@value #MATCH_PAGE}, {@value #WIDGET}, all depending on {@value #FEATURE_ID}), so the user
 * chooses what gets hidden.
 *
 * <p>Once the match is over (its status is one of {@link SpoilerRules#FINISHED}) the score shows
 * again at the next bind or refresh, with no un-marking, unless {@value #KEEP_FINAL} is on. Every
 * hook asks again on each bind, so a status flip is picked up without a restart.
 *
 * <p>The marks are two Patch settings lists, {@value #MATCHES} (FotMob match ids, "4506263") and
 * {@value #COMPETITIONS} (league ids, keyed like "Hide competitions": "47" is the Premier League).
 * Both depend on the switch, so {@link HevalSettings#getHidden} answers empty (stock) while it is
 * off, and the user can un-mark entries in Patch settings. A competition counts as marked when the
 * league id or its parent id (a stage or group of the competition) is in the list. Nothing leaves
 * the phone; finished matches stay in the list until the user un-marks them (at most
 * {@link HevalSettings#MAX_HIDDEN} marks per list).
 *
 * <p>League tables (2026-12-15): a live table folds the running result into points and positions, so a
 * competition's whole table is hidden while a marked match of it is live ({@link #hidesLeagueTable}).
 * For "Keep final scores hidden" each marked match also gets a side record (league, kickoff) in
 * FotMob's private storage, see {@link SpoilerMarks}.
 */
@SuppressWarnings("unused")
public final class SpoilerFree {
    static final String FEATURE_ID = "fotmob.spoiler_free";
    static final String MATCHES = "fotmob.spoiler_matches";
    static final String COMPETITIONS = "fotmob.spoiler_competitions";
    /** The per-surface switches; each depends on {@link #FEATURE_ID}, so it is off while that is off. */
    static final String NOTIFICATIONS = "fotmob.spoiler_notifications";
    static final String LISTS = "fotmob.spoiler_lists";
    static final String MATCH_PAGE = "fotmob.spoiler_match_page";
    static final String WIDGET = "fotmob.spoiler_widget";
    /** Off by default: marked matches also stay hidden after full time. Depends on {@link #FEATURE_ID}. */
    static final String KEEP_FINAL = "fotmob.spoiler_keep_final";
    private static final String TAG = "Morphe-FotMob";

    /** Outside FotMob's own 0x7f...... resource ids, so no inflated item clashes with it. */
    private static final int ITEM_ID = 0x7e5f0001;
    /** After the inflated items (their order is 0), inside the overflow menu. */
    private static final int ITEM_ORDER = 1000;

    private static final String LEAGUE_ACTIVITY = "com.fotmob.android.feature.league.ui.LeagueActivity";

    // MatchActivity's intent extras (its onCreate reads them) and LeagueActivity's league id.
    private static final String EXTRA_MATCH_ID = "PARAM_MATCHID";
    private static final String EXTRA_LEAGUE_ID = "PARAM_LEAGUEID";
    private static final String EXTRA_PARENT_LEAGUE_ID = "PARAM_PARENT_LEAGUE_ID";
    private static final String EXTRA_HOME_NAME = "PARAM_HOMENAME";
    private static final String EXTRA_AWAY_NAME = "PARAM_AWAYNAME";
    private static final String EXTRA_COMPETITION_ID = "leagueId";

    private SpoilerFree() {
    }

    // ---------------------------------------------------------------------------------------
    // Checks
    // ---------------------------------------------------------------------------------------

    /** Whether match {@code matchId} (league {@code leagueId}, parent {@code parentId}; 0 when unknown) is marked. */
    public static boolean isMarked(String matchId, int leagueId, int parentId) {
        try {
            if (matchId != null && HevalSettings.isHidden(MATCHES, matchId.trim())) return true;
            return isCompetitionMarked(leagueId) || isCompetitionMarked(parentId);
        } catch (Throwable failure) {
            // Whether the match is marked is unknown: one error must not hide every score.
            SpoilerFailures.report("isMarked", FEATURE_ID, failure);
            return false;
        }
    }

    private static boolean isCompetitionMarked(int leagueId) {
        return leagueId > 0 && HevalSettings.isHidden(COMPETITIONS, Integer.toString(leagueId));
    }

    private static int parseId(String value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException notANumber) {
            return 0;
        }
    }

    /**
     * Whether the user keeps final scores of marked matches hidden too ({@value #KEEP_FINAL}); false
     * on a failure. Used by the push rule, which never drops a push because of an error; the score
     * surfaces read it through {@link #markedHides}, which fails closed.
     */
    private static boolean keepsFinal() {
        try {
            return HevalSettings.isEnabled(KEEP_FINAL);
        } catch (Throwable failure) {
            SpoilerFailures.report("keepsFinal", NOTIFICATIONS, failure);
            return false;
        }
    }

    /** A setting read, so tests can make it fail. */
    interface Flag {
        boolean get();
    }

    private static final Flag KEEP_FINAL_SWITCH = new Flag() {
        @Override
        public boolean get() {
            return HevalSettings.isEnabled(KEEP_FINAL);
        }
    };

    /**
     * Patched into PushMessagingService.onMessageReceived, behind the switch: true drops the push
     * before FotMob handles it. {@code message} is the FCM message bundle; match pushes carry the
     * match id under "m", the league and parent league ids under "lid" and "plid", and the match
     * status (a MatchStatus name, FotMob's MatchNotificationData parses it with valueOf) under
     * "status". A push of a marked match is dropped while the match is live; a push whose status
     * says the match is over (the full-time result) goes through unless final scores stay hidden.
     * A missing or unknown status counts as live.
     */
    public static boolean blocksPush(Bundle message) {
        try {
            if (message == null || !HevalSettings.isEnabled(NOTIFICATIONS)) return false;
            String matchId = message.getString("m");
            int leagueId = parseId(message.getString("lid"));
            int parentId = parseId(message.getString("plid"));
            if ((matchId == null || matchId.trim().isEmpty()) && leagueId <= 0 && parentId <= 0) return false;
            boolean marked = isMarked(matchId, leagueId, parentId);
            return SpoilerRules.hides(marked, message.getString("status"), keepsFinal());
        } catch (Throwable failure) {
            // Never drop a push because of an error.
            SpoilerFailures.report("blocksPush", NOTIFICATIONS, failure);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Score display (match rows, match page, share text, live-update notification, widget)
    // ---------------------------------------------------------------------------------------

    /**
     * Match.id, Match.league, League.id, League.parentId and Match.StatusOfMatch. R8 renames them (243),
     * so the patch resolves each one and writes it into FotMobModels (keys "Match.id" and so on).
     */
    private static volatile Field matchId, matchLeague, leagueId, leagueParentId, matchStatus;

    private static Field field(Class<?> owner, String key) throws Exception {
        return FotMobModels.field(owner, key);
    }

    /** The match rows (live, fixtures, form): the "match lists" switch. */
    public static boolean hidesScoreInLists(Object match) {
        return hides(match, LISTS);
    }

    /** A goal, penalty or red card count a list row reads from {@code match}: 0 while its score is hidden there. */
    public static int countInLists(Object match, int count) {
        return count != 0 && hides(match, LISTS) ? 0 : count;
    }

    /** The score text of a team form line ("2 - 1"): "? - ?" while the match's score is hidden. */
    public static String maskScoreInLists(String text, Object match) {
        return hides(match, LISTS) ? SpoilerRules.maskScore(text) : text;
    }

    /**
     * A score of a match among the search suggestions, which are no Match objects: null while the match is marked
     * (by its id or the league id of the suggestion) and hidden, so the row draws none.
     */
    public static Integer scoreInSearch(Integer score, String matchId, String leagueId, Object status) {
        if (score == null) return null;
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(LISTS)) return score;
        } catch (Throwable failure) {
            SpoilerFailures.report("scoreInSearch", LISTS, failure);
            return score;
        }
        if (!isMarked(matchId, parseId(leagueId), 0)) return score;
        return SpoilerRules.hides(true, status instanceof Enum ? ((Enum<?>) status).name() : null, keepsFinalOrHides()) ? null : score;
    }

    /** The match page header: the "match page" switch. */
    public static boolean hidesScoreOnMatchPage(Object match) {
        return hides(match, MATCH_PAGE);
    }

    /**
     * Patched after MatchActivity.onCreate's read of the intent's "PARAM_HASSCORE" flag ({@code extras}
     * is the Bundle it reads it from): with the flag true onCreate writes the intent's score extras into
     * the header before any Match is loaded. False while the intent's match (its "PARAM_MATCHID", or its
     * competition) is marked and the "match page" switch is on, so the header starts without a score. The
     * intent carries no match status, so this cannot tell a finished match from a live one and masks
     * both (like an unknown status elsewhere); once the Match loads the header observer decides again.
     * A failure keeps the stock flag (whether the match is marked is unknown).
     */
    public static boolean headerHasScore(boolean hasScore, Bundle extras) {
        try {
            if (!hasScore || extras == null) return hasScore;
            if (!HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(MATCH_PAGE)) return true;
            String matchId = extras.getString(EXTRA_MATCH_ID);
            return !isMarked(matchId, extras.getInt(EXTRA_LEAGUE_ID), extras.getInt(EXTRA_PARENT_LEAGUE_ID));
        } catch (Throwable failure) {
            SpoilerFailures.report("headerHasScore", MATCH_PAGE, failure);
            return hasScore;
        }
    }

    /**
     * The match page's tabs that show the course of the match (the "match page" switch): hidden for a
     * marked match that is live (or over with final scores kept hidden), never for one that has not
     * been played ({@link SpoilerRules#hidesTabs}); an unreadable status keeps the tabs.
     */
    public static boolean hidesTabsOnMatchPage(Object match) {
        return hidesScoreOnMatchPage(match) && SpoilerRules.hidesTabs(true, statusName(match), keepsFinal());
    }

    /** The live-update (ongoing) match notification: the "notifications" switch. */
    public static boolean hidesScoreInNotifications(Object match) {
        return hides(match, NOTIFICATIONS);
    }

    /**
     * The live match a league table row overlays on its team's line (the "match lists" switch):
     * patched in after the row's read of that Match field. null, which is what the row gets when no
     * match is live, while the match's score is hidden, so the row shows no score and no result colour.
     */
    public static Object tableOverlayMatch(Object match) {
        return hidesScoreInLists(match) ? null : match;
    }

    /** The home-screen live score widget: the "widget" switch. */
    public static boolean hidesScoreInWidget(Object match) {
        return hides(match, WIDGET);
    }

    /**
     * The team widget's home and away score texts ("2"): "?" while the match's score is hidden (the
     * "widget" switch). Runs in the widget update, with no Activity: the settings read needs none.
     */
    public static String maskScoreInTeamWidget(String text, Object match) {
        return hidesScoreInWidget(match) ? SpoilerRules.maskScore(text) : text;
    }

    /** The large team widget's previous match: null, as for a team without one, while its score is hidden. */
    public static Object matchInTeamWidget(Object match) {
        return hidesScoreInWidget(match) ? null : match;
    }

    /**
     * A card of the match page's Facts tab that tells how the match went (highlight clips, stories,
     * the match report, live odds): null, which the tab builder skips, while the match has started
     * and its score is hidden ({@link #hidesTabsOnMatchPage}, the "match page" switch). Other
     * matches, and a match that has not started, keep it.
     */
    public static Object factsCard(Object card, Object match) {
        return card != null && hidesFacts(match) ? null : card;
    }

    /** Like {@link #factsCard} for a list of cards: an empty list while the match's course is hidden. */
    public static Object factsList(Object list, Object match) {
        return list != null && hidesFacts(match) ? Collections.emptyList() : list;
    }

    /**
     * The one rule of the whole Facts hook (the started check, the cards, the lists): the match has
     * started and its score is hidden on the match page. An unreadable status keeps the Facts tab as it
     * is (fail-open, like the tabs), so it is never half masked.
     */
    public static boolean hidesFacts(Object match) {
        return hidesTabsOnMatchPage(match);
    }

    /** The bracket node's score ("2"): "?" while any match of the tie has its score hidden ("match lists" switch). */
    public static String maskBracketScore(String text, Object matchup) {
        return bracketHidden(matchup) ? SpoilerRules.maskScore(text) : text;
    }

    /**
     * The Compose bracket's score builder (the knockout tree of the league page and the match page's
     * Playoff tab): true while any match of the tie has its score hidden ("match lists" switch), so the
     * node gets the builder's own "no tie" score data and shows no score.
     */
    public static boolean hidesBracketScore(Object matchup) {
        return bracketHidden(matchup);
    }

    private static volatile Field matchupMatches;

    /**
     * A knockout tie (PlayOffMatchups) holds its legs as its one List field. The node shows the sum of
     * the legs under a rebuilt Match with no id, so the legs themselves are asked.
     */
    private static boolean bracketHidden(Object matchup) {
        try {
            if (matchup == null) return false;
            Field legs = matchupMatches;
            if (legs == null) {
                for (Field candidate : matchup.getClass().getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                            || !java.util.List.class.isAssignableFrom(candidate.getType())) continue;
                    if (legs != null) throw new IllegalStateException("more than one List field");
                    legs = candidate;
                }
                if (legs == null) throw new IllegalStateException("no List field");
                legs.setAccessible(true);
                matchupMatches = legs;
            }
            Object list = legs.get(matchup);
            if (!(list instanceof java.util.List)) return false;
            for (Object leg : (java.util.List<?>) list) {
                // A leg that has not been played has no result, so it does not hide the other leg's.
                if (hidesScoreInLists(leg) && SpoilerRules.hidesTable(true, statusName(leg), true)) return true;
            }
            return false;
        } catch (Throwable failure) {
            SpoilerFailures.report("bracketHidden", LISTS, failure);
            return false;
        }
    }

    /**
     * The live-update notification's score texts ("2 - 1", the penalties "(4 - 3)"): every number
     * becomes "?" while the match's score is hidden.
     */
    public static String maskScoreInNotifications(String text, Object match) {
        return hidesScoreInNotifications(match) ? SpoilerRules.maskScore(text) : text;
    }

    /** The live-update notification's header "2 - 1 • 67'": "? - ? • 67'" while the score is hidden. */
    public static String maskLeadingScoreInNotifications(String text, Object match) {
        return hidesScoreInNotifications(match) ? SpoilerRules.maskLeadingScore(text) : text;
    }

    /**
     * A match row's winner inputs: Match's aggregate status and the match status (read for "won on
     * penalties"). They replace the field reads of the row's name styling (R8 inlined the getters,
     * and the read often overwrites the Match register, so the field is read here): null while the
     * score is hidden, so the row bolds no team name.
     */
    public static Object aggregateStatusInLists(Object match) {
        return winnerInput(match, "Match.StatusAggregate");
    }

    public static Object matchStatusInLists(Object match) {
        return winnerInput(match, "Match.StatusOfMatch");
    }

    /**
     * A team-vs-team row's result word ("won", "lost", which bolds a team name): null while the
     * match's score is hidden ("match lists" switch), so the row bolds neither name.
     */
    public static String resultTextInLists(String text, Object match) {
        return text != null && hidesScoreInLists(match) ? null : text;
    }

    private static Object winnerInput(Object match, String key) {
        try {
            if (match == null || hidesScoreInLists(match)) return null;
            return field(match.getClass(), key).get(match);
        } catch (Throwable failure) {
            // Unreadable: no bold name is the safe side.
            SpoilerFailures.report("winnerInput", LISTS, failure);
            return null;
        }
    }

    /**
     * Whether FotMob's Match {@code match} is marked (by its id or its competition) while the master
     * switch and the {@code surface} switch are on, and its score is not final yet (or final scores
     * stay hidden, see {@link SpoilerRules#hides}). Patched after a "has the match started" check:
     * true makes that code draw the kickoff time or the minute instead of the score.
     */
    private static boolean hides(Object match, String surface) {
        try {
            if (match == null || !HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(surface)) return false;
        } catch (Throwable failure) {
            SpoilerFailures.report("hides.switch", surface, failure);
            return false;
        }
        return isMarkedMatch(match, surface) && markedHides(match, KEEP_FINAL_SWITCH);
    }

    /**
     * Whether FotMob's Match {@code match} is marked (by id or competition). A failure answers false
     * (whether it is marked is unknown: one error must not hide every score) and is logged once.
     */
    static boolean isMarkedMatch(Object match, String surface) {
        try {
            if (matchId == null) {
                Class<?> type = match.getClass();
                Field league = field(type, "Match.league");
                leagueId = field(league.getType(), "League.id");
                leagueParentId = field(league.getType(), "League.parentId");
                matchLeague = league;
                matchId = field(type, "Match.id");
            }
            Object id = matchId.get(match);
            Object league = matchLeague.get(match);
            int competition = league == null ? 0 : leagueId.getInt(league);
            int parent = league == null ? 0 : leagueParentId.getInt(league);
            String key = id == null ? null : id.toString().trim();
            // A match marked by id: keep its league and kickoff with the mark (league tables, see below).
            if (key != null && HevalSettings.isHidden(MATCHES, key)) remember(key, competition, parent, kickoff(match));
            return isMarked(key, competition, parent);
        } catch (Throwable failure) {
            SpoilerFailures.report("hides.marks", surface, failure);
            return false;
        }
    }

    /**
     * The decision for a match already known to be marked: hidden while live, or always with
     * {@value #KEEP_FINAL}. A status that cannot be read counts as live, and any failure here hides
     * the score (fails closed: the user asked for no score).
     */
    static boolean markedHides(Object match, Flag keepFinal) {
        try {
            return SpoilerRules.hides(true, statusName(match), keepFinal.get());
        } catch (Throwable failure) {
            SpoilerFailures.report("hides.marked", FEATURE_ID, failure);
            return true;
        }
    }

    /** Match.StatusOfMatch's enum constant name ("SecondHalf", "Finished"), null when unreadable (hides). */
    static String statusName(Object match) {
        try {
            Field status = matchStatus;
            if (status == null) matchStatus = status = field(match.getClass(), "Match.StatusOfMatch");
            Object value = status.get(match);
            return value instanceof Enum ? ((Enum<?>) value).name() : null;
        } catch (Throwable failure) {
            SpoilerFailures.report("statusName", FEATURE_ID, failure);
            return null;
        }
    }

    // ---------------------------------------------------------------------------------------
    // League tables (2026-12-15)
    // ---------------------------------------------------------------------------------------

    private static final String MATCH_CLASS = "com.fotmob.models.Match";
    private static final String TABLE_CLASS = "com.fotmob.models.Table";

    /**
     * Patched in place of every read of LeagueTable's sub-table list outside the model's own
     * equals/hashCode/toString and the code that copies a LeagueTable (the league page, the team page
     * card, rank and season stats, the match page's Table tab, the position graph, the model's own
     * team lookup). An empty list while the table is a spoiler ({@link #hidesLeagueTable}): every
     * reader already handles a competition without a table (it checks the size or iterates), so each
     * shows its own "no table" state. A null LeagueTable throws like the read it replaces.
     */
    public static Object leagueTables(Object leagueTable) throws Exception {
        Object tables = field(leagueTable.getClass(), "LeagueTable.tables").get(leagueTable);
        return tables != null && hidesLeagueTable(leagueTable) ? Collections.emptyList() : tables;
    }

    /** Like {@link #leagueTables} for LeagueTable's two extra Table fields: null (no such table) while hidden. */
    public static Object leagueTable1(Object leagueTable) throws Exception {
        return extraTable(leagueTable, "LeagueTable.table1");
    }

    public static Object leagueTable2(Object leagueTable) throws Exception {
        return extraTable(leagueTable, "LeagueTable.table2");
    }

    private static Object extraTable(Object leagueTable, String key) throws Exception {
        Object table = field(leagueTable.getClass(), key).get(leagueTable);
        return table != null && hidesLeagueTable(leagueTable) ? null : table;
    }

    /**
     * Whether a league table is a spoiler (the "match lists" switch): one of its running matches (each
     * Table's list of live Matches) is marked, by id or competition, has kicked off and is not over
     * ({@link SpoilerRules#hidesTable}); or, with "Keep final scores hidden" on, its competition is
     * marked or a marked match of it has kicked off ({@link SpoilerMarks#keepsTableHidden}). The live
     * table folds the running result into points, goal difference and positions, so the whole table
     * goes. A failure answers false (whether anything is marked is unknown: one error must not hide
     * every table), like {@link #isMarkedMatch}.
     */
    static boolean hidesLeagueTable(Object leagueTable) {
        try {
            if (leagueTable == null || !HevalSettings.isEnabled(FEATURE_ID) || !HevalSettings.isEnabled(LISTS)) return false;
            java.util.Set<String> matches = HevalSettings.getHidden(MATCHES);
            if (matches.isEmpty() && HevalSettings.getHidden(COMPETITIONS).isEmpty()) return false;
            Class<?> type = leagueTable.getClass();
            int league = field(type, "LeagueTable.id").getInt(leagueTable);
            boolean competition = isCompetitionMarked(league);
            boolean keepFinal = keepsFinalOrHides();
            if (keepFinal && competition) return true;
            java.util.List<Object> tables = new java.util.ArrayList<>();
            Object list = field(type, "LeagueTable.tables").get(leagueTable);
            if (list instanceof java.util.List) tables.addAll((java.util.List<?>) list);
            tables.add(field(type, "LeagueTable.table1").get(leagueTable));
            tables.add(field(type, "LeagueTable.table2").get(leagueTable));
            for (Object table : tables) {
                for (Object match : liveMatches(table)) {
                    // isMarkedMatch also keeps the league of a match marked by id; a running match often
                    // has no league of its own here, so the table's id is kept for it.
                    boolean marked = competition || isMarkedMatch(match, LISTS);
                    Object id = matchId == null ? null : matchId.get(match);
                    if (id != null && HevalSettings.isHidden(MATCHES, id.toString().trim())) {
                        remember(id.toString().trim(), league, 0, kickoff(match));
                    }
                    if (marked && SpoilerRules.hidesTable(true, statusName(match), keepFinal)) return true;
                }
            }
            return keepFinal && SpoilerMarks.keepsTableHidden(league, matches, records(), System.currentTimeMillis());
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesLeagueTable", LISTS, failure);
            return false;
        }
    }

    /** "Keep final scores hidden", true when it cannot be read (the score surfaces fail closed too). */
    private static boolean keepsFinalOrHides() {
        try {
            return KEEP_FINAL_SWITCH.get();
        } catch (Throwable failure) {
            SpoilerFailures.report("tables.keepFinal", LISTS, failure);
            return true;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.util.List<Field>> LIST_FIELDS =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * A Table's running matches: the elements of its List fields that are FotMob Matches (the parser
     * puts the table's live matches in one; the lines are TableLines). Found by element type, so no
     * field name is needed. Empty for null or a non-Table.
     */
    static java.util.List<Object> liveMatches(Object table) throws Exception {
        java.util.List<Object> found = new java.util.ArrayList<>();
        if (table == null || !TABLE_CLASS.equals(table.getClass().getName())) return found;
        java.util.List<Field> lists = LIST_FIELDS.get(table.getClass());
        if (lists == null) {
            lists = new java.util.ArrayList<>();
            for (Field candidate : table.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                        || !java.util.List.class.isAssignableFrom(candidate.getType())) continue;
                candidate.setAccessible(true);
                lists.add(candidate);
            }
            LIST_FIELDS.put(table.getClass(), lists);
        }
        for (Field list : lists) {
            Object value = list.get(table);
            if (!(value instanceof java.util.List)) continue;
            for (Object element : (java.util.List<?>) value) {
                if (element != null && MATCH_CLASS.equals(element.getClass().getName())) found.add(element);
            }
        }
        return found;
    }

    /** Match.matchDateEx in epoch ms, 0 when unknown or unreadable. */
    private static long kickoff(Object match) {
        try {
            Object date = field(match.getClass(), "Match.matchDate").get(match);
            return date instanceof java.util.Date ? ((java.util.Date) date).getTime() : 0L;
        } catch (Throwable failure) {
            return 0L;
        }
    }

    // The side records of SpoilerMarks: match id -> "league,parent,kickoff", in FotMob's own private
    // storage (nothing leaves the phone). Cached; a write updates the cache first.
    private static final String MARKS_PREFS = "heval_fotmob_spoiler_marks";
    private static volatile Map<String, String> records;

    private static android.content.SharedPreferences marksPrefs() {
        Context context = app.template.extension.hevalcontrols.AppContext.currentApplication();
        return context == null ? null : context.getSharedPreferences(MARKS_PREFS, Context.MODE_PRIVATE);
    }

    static Map<String, String> records() {
        Map<String, String> current = records;
        if (current != null) return current;
        Map<String, String> loaded = new java.util.HashMap<>();
        android.content.SharedPreferences prefs = marksPrefs();
        if (prefs == null) return loaded;
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (entry.getValue() instanceof String) loaded.put(entry.getKey(), (String) entry.getValue());
        }
        records = loaded = Collections.unmodifiableMap(loaded);
        return loaded;
    }

    /**
     * Keeps (or completes) the record of marked match {@code id}. Runs on binds, so it writes only when
     * the record changes; records of matches no longer marked are dropped with the next write.
     */
    private static void remember(String id, int league, int parent, long kickoff) {
        try {
            Map<String, String> current = records();
            SpoilerMarks.Meta old = SpoilerMarks.decode(current.get(id));
            String next = SpoilerMarks.encode(SpoilerMarks.merge(old, league, parent, kickoff));
            if (next.equals(current.get(id))) return;
            android.content.SharedPreferences prefs = marksPrefs();
            if (prefs == null) return;
            synchronized (SpoilerFree.class) {
                Map<String, String> updated = new java.util.HashMap<>(records());
                updated.put(id, next);
                java.util.Set<String> picked = HevalSettings.pickedHidden(MATCHES);
                android.content.SharedPreferences.Editor editor = prefs.edit().putString(id, next);
                if (!picked.isEmpty()) {
                    for (String stale : new java.util.ArrayList<>(updated.keySet())) {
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
            SpoilerFailures.report("remember", KEEP_FINAL, failure);
        }
    }

    // ---------------------------------------------------------------------------------------
    // Menu items
    // ---------------------------------------------------------------------------------------

    /**
     * Patched into the match page's menu builder (the MenuProvider that inflates
     * menu/activity_match_facts_v2), behind the switch: adds "Spoiler-free: on/off" for this match.
     */
    public static void addMatchItem(Menu menu, Object host) {
        try {
            if (menu == null || !(host instanceof Activity)) return;
            final Activity activity = (Activity) host;
            Bundle extras = extras(activity);
            final String matchId = extras == null ? null : extras.getString(EXTRA_MATCH_ID);
            if (matchId == null || matchId.trim().isEmpty()) return;
            final int leagueId = extras.getInt(EXTRA_LEAGUE_ID);
            final int parentId = extras.getInt(EXTRA_PARENT_LEAGUE_ID);
            final String label = matchLabel(extras.getString(EXTRA_HOME_NAME), extras.getString(EXTRA_AWAY_NAME), matchId);
            addItem(menu, new Toggle() {
                @Override
                public String title() {
                    if (isCompetitionMarked(leagueId) || isCompetitionMarked(parentId)) {
                        return "Spoiler-free: on (competition)";
                    }
                    return HevalSettings.isHidden(MATCHES, matchId.trim()) ? "Spoiler-free: on" : "Spoiler-free: off";
                }

                @Override
                public void toggle() {
                    if (isCompetitionMarked(leagueId) || isCompetitionMarked(parentId)) {
                        toast(activity, "The whole competition is spoiler-free. Turn it off on the competition page.");
                        return;
                    }
                    flip(activity, MATCHES, matchId.trim(), label);
                    if (HevalSettings.isHidden(MATCHES, matchId.trim())) remember(matchId.trim(), leagueId, parentId, 0L);
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "Spoiler-free match item not added: " + failure.getClass().getName());
        }
    }

    /**
     * Patched into the competition page's menu builder (the MenuProvider that inflates
     * menu/league_info; the same builder serves the team and squad member pages, so only
     * LeagueActivity gets the item), behind the switch.
     */
    public static void addCompetitionItem(Menu menu, Object host) {
        try {
            if (menu == null || !(host instanceof Activity)) return;
            if (!LEAGUE_ACTIVITY.equals(host.getClass().getName())) return;
            final Activity activity = (Activity) host;
            Bundle extras = extras(activity);
            int leagueId = extras == null ? 0 : extras.getInt(EXTRA_COMPETITION_ID);
            if (leagueId <= 0) return;
            final String key = Integer.toString(leagueId);
            addItem(menu, new Toggle() {
                @Override
                public String title() {
                    return HevalSettings.isHidden(COMPETITIONS, key) ? "Spoiler-free: on" : "Spoiler-free: off";
                }

                @Override
                public void toggle() {
                    flip(activity, COMPETITIONS, key, competitionLabel(activity, key));
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "Spoiler-free competition item not added: " + failure.getClass().getName());
        }
    }

    private interface Toggle {
        String title();

        void toggle();
    }

    private static void addItem(Menu menu, final Toggle toggle) {
        menu.removeItem(ITEM_ID);
        final MenuItem item = menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, toggle.title());
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem clicked) {
                try {
                    toggle.toggle();
                    clicked.setTitle(toggle.title());
                } catch (Throwable failure) {
                    Log.w(TAG, "Spoiler-free toggle failed: " + failure.getClass().getName());
                }
                return true;
            }
        });
    }

    private static void flip(Activity activity, String listId, String key, String label) {
        boolean mark = !HevalSettings.isHidden(listId, key);
        if (!HevalSettings.setHidden(listId, key, mark)) {
            toast(activity, "Could not save the change");
            return;
        }
        if (mark && label != null) HevalSettings.reportOptionsSeen(listId, key, label);
        toast(activity, mark ? "Spoiler-free on: live scores and alerts are hidden" : "Spoiler-free off");
    }

    private static Bundle extras(Activity activity) {
        Intent intent = activity.getIntent();
        return intent == null ? null : intent.getExtras();
    }

    private static String matchLabel(String home, String away, String matchId) {
        String h = home == null ? "" : home.trim();
        String a = away == null ? "" : away.trim();
        if (h.isEmpty() || a.isEmpty()) return "Match " + matchId;
        return h + " - " + a;
    }

    /** The "Hide competitions" label of the bundled leagues ("England · Premier League"), else the page title. */
    private static String competitionLabel(Context context, String key) {
        try {
            Map<String, String> seeds = CountryData.competitionSeeds(context);
            String label = seeds == null ? null : seeds.get(key);
            if (label != null) return label;
        } catch (Throwable ignored) {
            // Fall back to the title below.
        }
        CharSequence title = context instanceof Activity ? ((Activity) context).getTitle() : null;
        String name = title == null ? "" : title.toString().trim();
        return name.isEmpty() ? "Competition " + key : name;
    }

    private static void toast(Context context, String text) {
        try {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // A toast is only feedback.
        }
    }
}
