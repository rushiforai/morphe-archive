package app.template.extension.scores365;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import app.template.extension.hevalcontrols.HevalSettings;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * "Spoiler-free mode" for 365Scores: the user marks a match on its match page or a whole
 * competition on its page, and the app then posts no notification for that match and shows its
 * kickoff time instead of the score while it is played.
 *
 * <p>A marked match hides from kickoff to full time ({@link #hidesScore}): its result shows again on
 * its own, also after extra time or penalties, unless {@value #KEEP_FINAL} keeps it hidden until the
 * user un-marks it. {@link SpoilerTabs} has the match page's tabs and cards, {@link SpoilerScores} the
 * scores on the other screens and {@link SpoilerTables} the standings.
 *
 * <p>The marks are two Patch settings lists, {@value #MATCHES} (game ids) and {@value #COMPETITIONS}
 * (competition ids), so the user can remove entries there. Marks saved before 2026-12-25 are moved over
 * from the extension's own file {@value #PREFS} once ({@link #moveOldMarks}).
 * Each surface is a Patch settings switch ({@link #SURFACE_FEATURES}, all on by default, all off
 * while the master switch {@value #FEATURE_MASTER} is off): each hook checks its own surface through
 * {@link #isSurfaceOn(int)}.
 *
 * <p>An error while finding out whether a match is marked (or in a notification) gives
 * stock behaviour; an error once a match is known to be marked keeps its score hidden. Each such
 * error is logged once per call site ({@link SpoilerFailures}).
 */
@SuppressWarnings("unused")
public final class SpoilerFree {
    private static final String TAG = "Morphe-365Spoiler";

    static final String PREFS = "morphe_spoiler_free";
    /** The marks as they were saved before 2026-12-25 (string sets in {@value #PREFS}). */
    private static final String OLD_MATCHES = "matches";
    private static final String OLD_COMPETITIONS = "competitions";

    /** The Patch settings lists with the marks. */
    static final String MATCHES = "scores365.spoiler_events";
    static final String COMPETITIONS = "scores365.spoiler_competitions";

    /** The Patch settings switch that keeps marked matches hidden after full time. */
    static final String KEEP_FINAL = "scores365.spoiler_keep_final";

    /** Every notification and in-app alert about a marked match. */
    public static final int SURFACE_NOTIFICATIONS = 0;
    /** The score text of the match list rows. */
    public static final int SURFACE_LISTS = 1;
    /** The match page: the score in its header, its tabs and its cards. */
    public static final int SURFACE_MATCH_HEADER = 2;
    /** The status text ("FT", the minute, the clock) of the list rows and the match page header. */
    public static final int SURFACE_STATUS = 3;
    /** The winner hints: the row's result description and qualify icons, the header's winner marks. */
    public static final int SURFACE_WINNER = 4;
    /** The scores on every other screen ({@link SpoilerScores}). */
    public static final int SURFACE_OTHER = 5;
    /** Standings tables ({@link SpoilerTables}). */
    public static final int SURFACE_STANDINGS = 6;

    /** The Patch settings master switch; the surface switches depend on it. */
    public static final String FEATURE_MASTER = "scores365.spoiler_free";

    /** The Patch settings switch of each surface, indexed by the SURFACE_* constants. */
    static final String[] SURFACE_FEATURES = {
            "scores365.spoiler_notifications",
            "scores365.spoiler_lists",
            "scores365.spoiler_match_header",
            "scores365.spoiler_status",
            "scores365.spoiler_winner",
            "scores365.spoiler_other",
            "scores365.spoiler_standings",
    };

    private static final String GAME_OBJ = "com.scores365.entitys.GameObj";
    private static final String DASHBOARD_ACTIVITY = "com.scores365.dashboard.singleEntity.SingleEntityDashboardActivity";
    private static final String GAME_CENTER_ACTIVITY = "com.scores365.gameCenter.GameCenterBaseActivity";
    private static final String TOGGLE_TAG = "morphe_spoiler_free_toggle";
    /** A no-break space (U+00A0), like the app's own blank status line. */
    private static final String NBSP = String.valueOf((char) 0xA0);

    private SpoilerFree() {
    }

    // ---------------------------------------------------------------------------------------
    // Store
    // ---------------------------------------------------------------------------------------

    /** Tests only: marks that stand in for the Patch settings lists. */
    private static final class Snapshot {
        final Set<String> matches;
        final Set<String> competitions;

        Snapshot(Set<String> matches, Set<String> competitions) {
            this.matches = Collections.unmodifiableSet(matches);
            this.competitions = Collections.unmodifiableSet(competitions);
        }
    }

    private static volatile Snapshot testMarks;
    private static volatile Boolean testKeepFinal;
    private static volatile SharedPreferences testPrefs;
    /** Set once both lists have been handled, so nobody reads a list that is still being filled. */
    private static volatile boolean oldMarksMoved;
    private static volatile Context appContext;

    private static Context context() {
        Context context = appContext;
        if (context != null) return context;
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                context = ((Context) app).getApplicationContext();
                appContext = context;
            }
        } catch (Throwable ignored) {
            // No application yet: the caller treats the store as empty.
        }
        return context;
    }

    static SharedPreferences prefs() {
        SharedPreferences test = testPrefs;
        if (test != null) return test;
        Context context = context();
        return context == null ? null : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /**
     * Moves the marks of the old file into the Patch settings lists, once per app start. Another thread that asks for
     * the marks meanwhile waits here, else it would find a list that is still empty and show a score. Marks that
     * cannot be saved stay in the old file for the next app start. Patch settings never calls back into this class,
     * so the two locks are always taken in this order.
     */
    private static void moveOldMarks() {
        if (oldMarksMoved || !HevalSettings.isReady()) return;
        synchronized (SpoilerFree.class) {
            if (oldMarksMoved) return;
            SharedPreferences prefs = prefs();
            // No application yet: the next call retries.
            if (prefs == null) return;
            try {
                moveOldMarks(prefs, OLD_MATCHES, MATCHES);
                moveOldMarks(prefs, OLD_COMPETITIONS, COMPETITIONS);
            } catch (Throwable failure) {
                SpoilerFailures.report("moveOldMarks", FEATURE_MASTER, failure);
            } finally {
                oldMarksMoved = true;
            }
        }
    }

    private static void moveOldMarks(SharedPreferences prefs, String key, String list) {
        Set<String> old = prefs.getStringSet(key, null);
        if (old == null) return;
        Set<String> marks = new HashSet<>(HevalSettings.pickedHidden(list));
        if (marks.addAll(old) && !HevalSettings.setHidden(list, marks)) return;
        prefs.edit().remove(key).apply();
    }

    /** The marked game ids; empty while the master switch is off. */
    static Set<String> markedMatches() {
        Snapshot test = testMarks;
        if (test != null) return test.matches;
        moveOldMarks();
        return HevalSettings.getHidden(MATCHES);
    }

    /** The marked competition ids; empty while the master switch is off. */
    private static Set<String> markedCompetitions() {
        Snapshot test = testMarks;
        if (test != null) return test.competitions;
        moveOldMarks();
        return HevalSettings.getHidden(COMPETITIONS);
    }

    static boolean anyMarks() {
        return !markedMatches().isEmpty() || !markedCompetitions().isEmpty();
    }

    /** Whether marked matches stay hidden after full time. */
    static boolean keepsFinal() {
        Boolean test = testKeepFinal;
        return test != null ? test : HevalSettings.isEnabled(KEEP_FINAL);
    }

    /**
     * Whether surface {@code surface} (a SURFACE_* constant) hides marked matches: its Patch settings
     * switch, which is off while the master switch is off. Fails open (false, stock) on any error.
     */
    public static boolean isSurfaceOn(int surface) {
        try {
            return surface >= 0 && surface < SURFACE_FEATURES.length && HevalSettings.isEnabled(SURFACE_FEATURES[surface]);
        } catch (Throwable failure) {
            SpoilerFailures.report("isSurfaceOn", FEATURE_MASTER, failure);
            return false;
        }
    }

    /** Whether the master switch is on (the marking toggles are shown only then). */
    static boolean isMasterOn() {
        try {
            return HevalSettings.isEnabled(FEATURE_MASTER);
        } catch (Throwable failure) {
            SpoilerFailures.report("isMasterOn", FEATURE_MASTER, failure);
            return false;
        }
    }

    /** Tests only: marks and the keep-final switch instead of Patch settings; null goes back to Patch settings. */
    static void useMarks(Set<String> matches, Set<String> competitions, Boolean keepFinal) {
        testMarks = matches == null ? null : new Snapshot(new HashSet<>(matches), new HashSet<>(competitions));
        testKeepFinal = keepFinal;
    }

    /** Tests only: {@code prefs} is the old marks' file of an app that has just started; null goes back to the phone's. */
    static void useOldMarks(SharedPreferences prefs) {
        testPrefs = prefs;
        oldMarksMoved = false;
    }

    /** Whether game {@code gameId} of competition {@code competitionId} (0 when unknown) is marked. */
    public static boolean isSpoilerGame(int gameId, int competitionId) {
        return gameId > 0 && markedMatches().contains(Integer.toString(gameId)) || isSpoilerComp(competitionId);
    }

    /** Whether competition {@code competitionId} is marked. */
    public static boolean isSpoilerComp(int competitionId) {
        return competitionId > 0 && markedCompetitions().contains(Integer.toString(competitionId));
    }

    /**
     * Marks or un-marks {@code id} in {@code list}, named {@code label} in Patch settings (null keeps the id);
     * returns the new state, or null when it could not be saved.
     */
    private static Boolean toggle(String list, int id, String label) {
        if (id <= 0) return null;
        String key = Integer.toString(id);
        boolean marked = !HevalSettings.pickedHidden(list).contains(key);
        if (marked && label != null) HevalSettings.reportOptionsSeen(list, key, label);
        return HevalSettings.setHidden(list, key, marked) ? marked : null;
    }

    /** Marks or un-marks {@code game}; returns the new state, or null when it could not be saved. */
    private static Boolean toggleGame(Object game, int id) {
        String label = null;
        try {
            label = MatchCopy.team(game, 0) + " - " + MatchCopy.team(game, 1);
        } catch (Throwable failure) {
            SpoilerFailures.report("matchLabel", FEATURE_MASTER, failure);
        }
        Boolean marked = toggle(MATCHES, id, label);
        String key = Integer.toString(id);
        if (Boolean.TRUE.equals(marked)) SpoilerTables.seen(key, game, state(game));
        else if (marked != null) SpoilerTables.forget(key);
        return marked;
    }

    // ---------------------------------------------------------------------------------------
    // Model access (Gson model names the patch checks: they are kept by R8)
    // ---------------------------------------------------------------------------------------

    private static volatile Method gameId, gameCompetition, gameStartTime, gameStatus,
            statusNotStarted, statusActive, statusAbnormal, statusAlias, statusFinished;

    private static void resolveGame(Object game) throws Exception {
        if (statusFinished != null) return;
        Class<?> type = Class.forName(GAME_OBJ, false, game.getClass().getClassLoader());
        gameId = type.getMethod("getID");
        gameCompetition = type.getMethod("getCompetitionID");
        gameStartTime = type.getMethod("getSTime");
        gameStatus = type.getMethod("getStatusObj");
        Class<?> status = gameStatus.getReturnType();
        statusNotStarted = status.getMethod("getIsNotStarted");
        statusActive = status.getMethod("getIsActive");
        statusAbnormal = status.getMethod("getIsAbnormal");
        statusAlias = status.getMethod("getAliasName");
        // Last: resolveGame() takes it as "all of them are there".
        statusFinished = status.getMethod("getIsFinished");
    }

    /** What a match is doing: before kickoff, playing (breaks and stoppages too), over, or not readable. */
    static final int NOT_STARTED = 0, LIVE = 1, FINISHED = 2, UNKNOWN = 3;

    /** The rule, pure: a marked match hides from kickoff to its end, or for good with {@code keepFinal}. */
    static boolean hidesScore(boolean marked, int state, boolean keepFinal) {
        return marked && state != NOT_STARTED && (keepFinal || state != FINISHED);
    }

    /** The server's name of a match that is broken off and goes on another day; the app asks for it first too. */
    private static final String TO_FINISH = "ToFinish";

    /**
     * What an abnormal status means here, by the names the app itself knows (AbnormalGameStatusTexts): a match that is
     * not played shows its text ("Postponed"), one that is over shows its result, one that goes on stays hidden.
     */
    static int abnormalState(String alias) {
        if (alias == null) return UNKNOWN;
        switch (alias) {
            case "Postponed":
            case "Cancelled":
            case "Delayed":
                return NOT_STARTED;
            case "Abandoned":
            case "Awarded":
            case "WalkOver":
            case "Player1Ret":
            case "Player2Ret":
                return FINISHED;
            case "Suspended":
            case "Interrupted":
            case TO_FINISH:
                return LIVE;
            default:
                return UNKNOWN;
        }
    }

    /**
     * The state of {@code game}, asked in the app's own order (StatusExtKt); the app calls a match finished once extra
     * time and penalties are over too. An abnormal status with a name nobody knows is UNKNOWN, unless the app says
     * the match has not started.
     */
    static int state(Object game) {
        try {
            resolveGame(game);
            Object status = gameStatus.invoke(game);
            if (status == null) return UNKNOWN;
            String alias = (String) statusAlias.invoke(status);
            if (TO_FINISH.equals(alias)) return LIVE;
            if ((Boolean) statusFinished.invoke(status)) return FINISHED;
            if ((Boolean) statusActive.invoke(status)) return LIVE;
            boolean abnormal = (Boolean) statusAbnormal.invoke(status);
            int known = abnormal ? abnormalState(alias) : UNKNOWN;
            if (known != UNKNOWN) return known;
            if ((Boolean) statusNotStarted.invoke(status)) return NOT_STARTED;
            return abnormal ? UNKNOWN : LIVE;
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesGame.marked", FEATURE_MASTER, failure);
            return UNKNOWN;
        }
    }

    /**
     * Whether the score of {@code game} (a GameObj) is hidden right now. A failure while finding out
     * whether it is marked shows the score (one error must not hide every score); once it is known
     * to be marked, an unreadable status hides it. Both are logged once.
     */
    static boolean hidesGame(Object game) {
        if (game == null) return false;
        try {
            if (!anyMarks()) return false;
            resolveGame(game);
            int id = (Integer) gameId.invoke(game);
            String key = Integer.toString(id);
            boolean match = markedMatches().contains(key);
            if (!match && !isSpoilerComp((Integer) gameCompetition.invoke(game))) return false;
            int state = state(game);
            if (match) SpoilerTables.seen(key, game, state);
            return hidesScore(true, state, keepsFinal());
        } catch (Throwable failure) {
            SpoilerFailures.report("hidesGame.marks", FEATURE_MASTER, failure);
            return false;
        }
    }

    /** The id of one of the app's objects (a team), or 0 for none. */
    static int idOf(Object owner) throws Exception {
        return owner == null ? 0 : (Integer) owner.getClass().getMethod("getID").invoke(owner);
    }

    /**
     * The kickoff time of {@code game} in the phone's time format. Only asked for a game whose score
     * is hidden, so an unknown time and a failure answer a blank (a no-break space), never ""
     * (the row formatter would then show the stock score).
     */
    static String kickoff(Object game) {
        try {
            Date start = (Date) gameStartTime.invoke(game);
            if (start == null) return NBSP;
            Context context = context();
            java.text.DateFormat format = context != null
                    ? android.text.format.DateFormat.getTimeFormat(context)
                    : java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT);
            return format.format(start);
        } catch (Throwable failure) {
            SpoilerFailures.report("kickoff", FEATURE_MASTER, failure);
            return NBSP;
        }
    }

    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getField(name);
        return field.get(owner);
    }

    private static Object declaredField(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    // ---------------------------------------------------------------------------------------
    // Hooks
    // ---------------------------------------------------------------------------------------

    /**
     * Patched at the entry of the notification manager's per-notification handler: true drops the
     * notification. {@code notification} is a GCMNotificationObj; a match notification carries its
     * game in the Game field (NotificationGameObj: GameID, CompetitionID) and the competition in
     * competitionId. Notifications without a game (news, transfers) always pass. Nothing in the
     * object says whether it is the full-time result, so that one is dropped too.
     */
    public static boolean blocksNotification(Object notification) {
        if (!isSurfaceOn(SURFACE_NOTIFICATIONS)) return false;
        return notificationMarked(notification);
    }

    /** Whether notification {@code notification} is about a marked game; false (and logged once) on a failure. */
    static boolean notificationMarked(Object notification) {
        try {
            if (notification == null || !anyMarks()) return false;
            Object game = declaredField(notification, "Game");
            if (game == null) return false;
            Field gameIdField = game.getClass().getDeclaredField("GameID");
            Field competitionField = game.getClass().getDeclaredField("CompetitionID");
            gameIdField.setAccessible(true);
            competitionField.setAccessible(true);
            int id = gameIdField.getInt(game);
            int competition = competitionField.getInt(game);
            Field topCompetition = notification.getClass().getDeclaredField("competitionId");
            topCompetition.setAccessible(true);
            return isSpoilerGame(id, competition) || isSpoilerComp(topCompetition.getInt(notification));
        } catch (Throwable failure) {
            // Never drop a notification because of an error.
            SpoilerFailures.report("blocksNotification", SURFACE_FEATURES[SURFACE_NOTIFICATIONS], failure);
            return false;
        }
    }

    /**
     * Patched at the entry of the method that shows the app's own alert banner over any screen (a goal, a card):
     * true shows nothing. The same rule as {@link #blocksNotification}: every alert of a marked match.
     */
    public static boolean blocksInAppAlert(int game, int competition) {
        try {
            return isSurfaceOn(SURFACE_NOTIFICATIONS) && isSpoilerGame(game, competition);
        } catch (Throwable failure) {
            // Never drop an alert because of an error.
            SpoilerFailures.report("blocksInAppAlert", SURFACE_FEATURES[SURFACE_NOTIFICATIONS], failure);
            return false;
        }
    }

    /**
     * Patched at the entry of the list rows' score formatter (GameObj, boolean, abnormal texts):
     * the kickoff time for a match that is hidden right now, else null (the stock text).
     */
    public static String rowScoreText(Object game) {
        if (!isSurfaceOn(SURFACE_LISTS)) return null;
        if (!hidesGame(game)) return null;
        String time = kickoff(game);
        return time.isEmpty() ? null : time;
    }

    /**
     * Patched before the list row binder returns ({@code binding} is ScoresGameItemLayoutBinding):
     * for a marked match the status line is blank, and the result description and the qualify
     * icons are hidden. The binder sets each of these views again on every bind, so a recycled row
     * of another match is stock again.
     */
    public static void afterRowBound(Object binding, Object item, Object game) {
        try {
            boolean status = isSurfaceOn(SURFACE_STATUS);
            boolean winner = isSurfaceOn(SURFACE_WINNER);
            if (binding == null || (!status && !winner) || !hidesGame(game)) return;
            if (status) {
                ((TextView) field(binding, "tvGameEnd")).setText(NBSP);
            }
            if (winner) {
                ((View) field(binding, "tvWinDescription")).setVisibility(View.GONE);
                ((View) field(binding, "scorePenaltyHome")).setVisibility(View.GONE);
                ((View) field(binding, "scorePenaltyAway")).setVisibility(View.GONE);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "row not hidden: " + failure.getClass().getName());
        }
    }

    /**
     * Patched at the entry of the app's own status texts (GameExtensionsKt), which rows, cards and the match page
     * header show: a blank for a match that is hidden right now, else null (the stock text). The app uses the same
     * blank for a match without a status, so its line keeps its height.
     */
    public static CharSequence statusText(Object game) {
        return isSurfaceOn(SURFACE_STATUS) && hidesGame(game) ? NBSP : null;
    }

    /**
     * Patched at the entry of the two methods that write the running clock themselves (match page header: every
     * second; match rows): true leaves {@code clock} blank.
     */
    public static boolean blanksClock(Object game, TextView clock) {
        if (statusText(game) == null) return false;
        // The header asks every second: only a changed text costs a new layout.
        if (clock != null && !NBSP.contentEquals(clock.getText())) clock.setText(NBSP);
        return true;
    }

    /** The score box being bound (main thread only; ScoreBoxView.a does not re-enter itself). */
    private static Object scoreBoxView, scoreBoxGame;

    /**
     * Patched at the entry of ScoreBoxView.a(GameObj): remembers the view and its game for
     * {@link #afterScoreBox()}, because the binder reuses its parameter registers before it returns.
     */
    public static void beforeScoreBox(Object view, Object game) {
        scoreBoxView = view;
        scoreBoxGame = game;
    }

    /**
     * Patched before every return of ScoreBoxView.a(GameObj) (the score box of cards and pop-ups): for a marked
     * match the score line (gameStateTitle) shows the kickoff time, the status label is blank and
     * the winner marks (bold name, winner icons) are cleared.
     */
    public static void afterScoreBox() {
        Object view = scoreBoxView;
        Object game = scoreBoxGame;
        scoreBoxView = null;
        scoreBoxGame = null;
        try {
            boolean header = isSurfaceOn(SURFACE_MATCH_HEADER);
            boolean status = isSurfaceOn(SURFACE_STATUS);
            boolean winner = isSurfaceOn(SURFACE_WINNER);
            if (view == null || (!header && !status && !winner) || !hidesGame(game)) return;
            Method getBinding = view.getClass().getDeclaredMethod("getBinding");
            getBinding.setAccessible(true);
            Object binding = getBinding.invoke(view);
            if (binding == null) return;
            if (header) {
                ((TextView) field(binding, "gameStateTitle")).setText(kickoff(game));
            }
            if (status) {
                ((TextView) field(binding, "gameStateLabel")).setText(NBSP);
            }
            if (winner) {
                for (String name : new String[]{"home", "away"}) {
                    TextView team = (TextView) field(binding, name);
                    team.getPaint().setFakeBoldText(false);
                    team.invalidate();
                }
                ((View) field(binding, "winningTeamIconHome")).setVisibility(View.GONE);
                ((View) field(binding, "winningTeamIconAway")).setVisibility(View.GONE);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "header not hidden: " + failure.getClass().getName());
        }
    }

    // ---------------------------------------------------------------------------------------
    // Toggles
    // ---------------------------------------------------------------------------------------

    /**
     * Patched right after the match page adds its follow bell to the toolbar group: adds the
     * spoiler-free toggle for the GameCenterBaseActivity's GameObj (its one GameObj field, found by
     * type). The activity is the group's context.
     */
    public static void addMatchToggle(ViewGroup group) {
        try {
            if (group == null || !isMasterOn()) return;
            final Activity host = activityOf(group.getContext());
            if (host == null || !isGameCenter(host.getClass())) return;
            final Object game = gameOf(host);
            if (game == null) return;
            resolveGame(game);
            final int id = (Integer) gameId.invoke(game);
            final int competition = (Integer) gameCompetition.invoke(game);
            if (id <= 0) return;
            addToggle(group, new Toggle() {
                @Override
                public boolean isOn() {
                    return isSpoilerGame(id, competition);
                }

                @Override
                public void flip() {
                    if (isSpoilerComp(competition)) {
                        toast(host, "The whole competition is spoiler-free. Turn it off on the competition page.");
                        return;
                    }
                    report(host, toggleGame(game, id));
                    refresh(host);
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "match toggle not added: " + failure.getClass().getName());
        }
    }

    /**
     * Patched where the entity page header adds its follow bell to its toolbar group (after the
     * bell). Acts only on SingleEntityDashboardActivity showing a competition: the entity id and
     * type come from its intent ("entityIdTag"/"entityTypeTag"). The activity writes both there for a
     * deep link too, before it builds the page. The type is the app's own enum of pages, not
     * eDashboardEntityType: {@link #competitionType()}. {@code page} is the app's page fragment, for the name.
     */
    public static void addCompetitionToggle(ViewGroup group, final Object page) {
        try {
            if (group == null || !isMasterOn()) return;
            final Activity host = activityOf(group.getContext());
            if (host == null || !DASHBOARD_ACTIVITY.equals(host.getClass().getName())) return;
            Intent intent = host.getIntent();
            if (intent == null) return;
            final int competition = intent.getIntExtra("entityIdTag", -1);
            if (!isCompetitionPage(competition, intent.getIntExtra("entityTypeTag", -1), competitionType())) return;
            if (isSpoilerComp(competition)) nameMark(competition, page);
            addToggle(group, new Toggle() {
                @Override
                public boolean isOn() {
                    return isSpoilerComp(competition);
                }

                @Override
                public void flip() {
                    report(host, toggle(COMPETITIONS, competition, competitionName(competition, pageEntity(page))));
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "competition toggle not added: " + failure.getClass().getName());
        }
    }

    /** Names a competition that was marked without a name, so its row in Patch settings is no bare number. */
    private static void nameMark(int competition, Object page) {
        String name = competitionName(competition, pageEntity(page));
        if (name != null) HevalSettings.reportOptionsSeen(COMPETITIONS, Integer.toString(competition), name);
    }

    /**
     * The name of {@code competition}: the one "Hide competitions" has seen (with its country), else that of
     * {@code entity}, the competition its page shows; null when neither knows it.
     */
    static String competitionName(int competition, Object entity) {
        String key = Integer.toString(competition);
        String seen = HevalSettings.options(ListFilters.COMPETITIONS).get(key);
        // A picked competition without a name is listed by its number.
        if (seen != null && !seen.equals(key)) return seen;
        try {
            if (entity == null || idOf(entity) != competition) return null;
            String name = (String) entity.getClass().getMethod("getName").invoke(entity);
            return name == null || name.trim().isEmpty() ? null : name.trim();
        } catch (Throwable failure) {
            SpoilerFailures.report("competitionName", FEATURE_MASTER, failure);
            return null;
        }
    }

    /** The team or competition a page fragment shows. Empty here; the patch writes the app's own getter call. */
    static Object pageEntity(Object page) {
        return null;
    }

    /** Runs the open match page's own update, so its score, tabs and cards follow the mark at once. */
    private static void refresh(final Activity page) {
        page.getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object game = gameOf(page);
                    if (game != null) SpoilerTabs.refreshPage(page, game);
                } catch (Throwable failure) {
                    SpoilerFailures.report("refreshPage", SURFACE_FEATURES[SURFACE_MATCH_HEADER], failure);
                }
            }
        });
    }

    /** Whether an entity page with these intent values shows a competition ({@code league}: its type value). */
    static boolean isCompetitionPage(int id, int type, int league) {
        return id > 0 && league > 0 && type == league;
    }

    /** "entityTypeTag" of a competition page. No value here; the patch writes the read of the app's enum. */
    static int competitionType() {
        return -1;
    }

    private static boolean isGameCenter(Class<?> type) {
        for (; type != null && type != Activity.class; type = type.getSuperclass()) {
            if (GAME_CENTER_ACTIVITY.equals(type.getName())) return true;
        }
        return false;
    }

    static Object gameOf(Object activity) throws Exception {
        for (Class<?> type = activity.getClass(); type != null && type != Activity.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (GAME_OBJ.equals(field.getType().getName()) && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    return field.get(activity);
                }
            }
        }
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private interface Toggle {
        boolean isOn();

        void flip();
    }

    /** Adds (or replaces) the toggle: an eye icon, crossed out while the mark is on. */
    private static void addToggle(ViewGroup group, final Toggle toggle) {
        View old = group.findViewWithTag(TOGGLE_TAG);
        if (old != null && old.getParent() instanceof ViewGroup) ((ViewGroup) old.getParent()).removeView(old);
        Context context = group.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(40 * density);
        int padding = Math.round(9 * density);
        final ImageView icon = new ImageView(context);
        icon.setTag(TOGGLE_TAG);
        icon.setPadding(padding, padding, padding, padding);
        final EyeDrawable eye = new EyeDrawable(density);
        eye.crossed = toggle.isOn();
        icon.setImageDrawable(eye);
        icon.setContentDescription("Spoiler-free mode");
        icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                try {
                    toggle.flip();
                    eye.crossed = toggle.isOn();
                    eye.invalidateSelf();
                } catch (Throwable failure) {
                    Log.w(TAG, "toggle failed: " + failure.getClass().getName());
                }
            }
        });
        group.addView(icon, new ViewGroup.LayoutParams(size, size));
    }

    private static void report(Context context, Boolean marked) {
        if (marked == null) {
            toast(context, "Could not save the change");
        } else {
            toast(context, marked ? "Spoiler-free on: scores and alerts are hidden" : "Spoiler-free off");
        }
    }

    private static void toast(Context context, String text) {
        try {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // A toast is only feedback.
        }
    }

    /** A plain eye outline drawn in code (no resources), with a slash while the mark is on. */
    private static final class EyeDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        boolean crossed;

        EyeDrawable(float density) {
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            oval.set(b.left + w * 0.05f, b.top + h * 0.25f, b.right - w * 0.05f, b.bottom - h * 0.25f);
            canvas.drawOval(oval, paint);
            canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), Math.min(w, h) * 0.14f, paint);
            if (crossed) canvas.drawLine(b.left + w * 0.1f, b.bottom - h * 0.1f, b.right - w * 0.1f, b.top + h * 0.1f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
