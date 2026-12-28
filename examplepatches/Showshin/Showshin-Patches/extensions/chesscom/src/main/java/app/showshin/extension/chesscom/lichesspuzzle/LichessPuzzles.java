package app.showshin.extension.chesscom.lichesspuzzle;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.webkit.CookieManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONObject;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.gamereview.LichessSession;
import app.showshin.extension.chesscom.misc.Network;
import app.showshin.extension.chesscom.settings.MorpheSettingsActivity;
import app.showshin.extension.chesscom.settings.Strings;
import kotlin.jvm.functions.Function0;

/**
 * Lichess puzzles in chess.com's own puzzle screen. Puzzles from Lichess is the Puzzles tab's big
 * button: it opens chess.com's puzzle screen in guest mode, which a signed-in account never uses,
 * and that mode's puzzles come from Lichess's open puzzle database instead of chess.com. Results
 * stay on the phone: a Glicko-2 rating as Lichess keeps one, and nothing reaches chess.com.
 */
public final class LichessPuzzles {
    /** Lichess puzzles get chess.com ids far above chess.com's own. */
    private static final long ID_BASE = 7_000_000_000L;
    private static final int BATCH = 5;
    private static final String RATING = "lichess_puzzle_rating";
    private static final String DEVIATION = "lichess_puzzle_deviation";
    private static final String VOLATILITY = "lichess_puzzle_volatility";
    private static final String TARGET = "lichess_puzzle_target";
    private static final String SOLVED = "lichess_puzzle_solved";
    private static final String FAILED = "lichess_puzzle_failed";
    private static final String HISTORY = "lichess_puzzle_history";
    private static final String SYNC_SOURCE = "lichess_puzzle_sync_source";
    private static final String SYNC_CATEGORY = "lichess_puzzle_sync_category";
    private static final String SYNC_USER_LICHESS = "lichess_puzzle_sync_user_lichess";
    private static final String SYNC_NOTE = "lichess_puzzle_sync_note";
    private static final String CHESS_SESSION_PREFS = "com.chess.app.session_preferences";
    private static final String CHESS_PREF_USERNAME = "pref_username";
    public static final int SOURCE_LICHESS = 0, SOURCE_CHESSCOM = 1;
    public static final int CAT_PUZZLE = 0, CAT_RAPID = 1, CAT_BLITZ = 2;
    private static final int HISTORY_LIMIT = 20;
    /** The settings row type; its enum constants say which row it is. */
    private static final String SETTING_TYPE = "com.chess.features.puzzles.rated.api.PuzzleSettingType";
    /** Lichess shows a rating as provisional (with a ?) while its deviation is above this. */
    private static final double PROVISIONAL = 110;

    private static WeakReference<Object> listener = new WeakReference<>(null);
    private static boolean solving;
    /** Between Puzzles from Lichess and Solve Puzzles, guest puzzles are Lichess's. */
    private static volatile boolean active;
    private static volatile boolean freshQueue = true;
    /** The Next hand-off finishes the screen and reopens it, so the session must outlive that. */
    private static volatile long keepAliveUntil;
    /** The navigation that opened the Lichess flow, reused by Next. */
    private static volatile Object sessionRouter;
    private static volatile Method sessionMethod;
    private static volatile Object sessionActivity;
    private static volatile Object sessionTarget;
    private static final java.util.List<Runnable> countWaiters = new java.util.ArrayList<>();
    /** The Lichess puzzle screen is the activity in front. Read from other threads. */
    private static volatile boolean puzzleVisible;
    /**
     * The puzzle screen instance that put a puzzle in front, once Android has created it. Only the
     * main-thread lifecycle callbacks below touch it. Null between {@link #beginSession()} and the
     * screen's creation; the instance matters so a replaced screen's teardown cannot undo its
     * replacement.
     */
    private static WeakReference<Activity> visiblePuzzle = new WeakReference<>(null);
    /** A hub return waiting for the Next hand-off window to close; main thread only. */
    private static Runnable pendingHubEnd;
    private static boolean watching;
    private static final String PUZZLE_SCREEN = "com.chess.features.puzzles.rated.RatedPuzzlesGameActivity";
    private static final String HOME_SCREEN = "com.chess.home.HomeActivity";

    /** Last hub path/user state, reused while a new one is not available. */
    private static volatile Object lastPath;
    private static volatile Object frozenPath;
    private static volatile Object lastUser;
    private static volatile Object frozenUser;
    private static volatile boolean freezeActive;
    private static volatile long unfreezeAt;

    /** The hub's empty/loading user data; it must not replace the real XP/level. */
    private static final String EMPTY_USER = "com.chess.features.puzzles.home.ui.a2$b";

    private static final Function0<Object> SOLVE = () -> {
        solve();
        return null;
    };

    private LichessPuzzles() {}

    // Names in chess.com's code (obfuscated), set by the patch.
    private static String solveMethod() { return ""; }
    private static String daoField() { return ""; }
    private static String daoInsert() { return ""; }
    private static String converterClass() { return ""; }
    private static String converterMethod() { return ""; }
    private static String resultClass() { return ""; }
    private static String scoreClass() { return ""; }
    private static String problemIdGetter() { return ""; }
    private static String puzzleDbField() { return ""; }
    private static String puzzleDbClear() { return ""; }
    private static String guestRepositoryClass() { return ""; }
    /** The rating summary model the extension constructs (obfuscated), set by the patch. */
    private static String ratingStatsClass() { return ""; }
    /** The rating graph's point model the extension constructs (obfuscated), set by the patch. */
    private static String ratingPointClass() { return ""; }
    /** The navigation interface the Puzzles tab's click calls, set by the patch. */
    private static String routerClass() { return ""; }
    /** The path stats' userRating field, set by the patch. */
    private static String userRatingField() { return ""; }

    /** Gives the empty Classic-layout path stats the Lichess rating; the app reads it from the field. */
    public static Object withRating(Object stats) {
        try {
            Field field = stats.getClass().getDeclaredField(userRatingField());
            field.setAccessible(true);
            field.setInt(stats, rating());
        } catch (Throwable throwable) {
            Utils.logError("Lichess puzzle rating field", throwable);
        }
        return stats;
    }

    public static boolean enabled() {
        return Features.lichessPuzzlesPatched() && Features.isEnabled(Features.LICHESS_PUZZLES);
    }

    /** The Puzzles tab's listener was created. */
    public static void onListener(Object created) {
        listener = new WeakReference<>(created);
    }

    /** What the big button does: chess.com's own puzzles, Lichess's in chess.com's screen, or nothing more. */
    public static final int SOLVE_PUZZLES = 0, LICHESS_PUZZLES = 1, HANDLED = 2;

    /** Opens Lichess puzzles, or the settings page when no pack is downloaded. */
    public static int onBigButton() {
        if (solving || !enabled()) return SOLVE_PUZZLES;
        Context app = Utils.context();
        if (app == null || !PuzzleStore.get(app).any()) {
            Context context = Utils.topActivity();
            if (context == null) context = app;
            if (context == null) return HANDLED;
            if (MorpheSettingsActivity.show(context, Features.PAGE_PUZZLES)) {
                Utils.toast("Download Lichess puzzles to play them offline");
            }
            return HANDLED;
        }
        frozenPath = lastPath;
        frozenUser = lastUser;
        freezeActive = frozenPath != null || frozenUser != null;
        unfreezeAt = Long.MAX_VALUE;
        return LICHESS_PUZZLES;
    }

    /** Enters the session only once the puzzle screen is actually opening. */
    private static void beginSession() {
        // A pending hub return belongs to the session this one replaces.
        cancelHubEnd();
        active = true;
        freshQueue = true;
        preparePuzzle();
        unfreezeAt = Long.MAX_VALUE;
        watchScreen();
    }

    /**
     * The tab listener's big-button click: 0 plays chess.com's puzzles, 1 opens the Lichess
     * puzzles in chess.com's screen, 2 is already handled.
     */
    public static boolean interceptBigButton(Object listener, String directionsType, String guestField) {
        int action = onBigButton();
        if (action == SOLVE_PUZZLES) return false;
        if (action == LICHESS_PUZZLES) {
            try {
                navigateGuest(listener, directionsType, guestField);
                beginSession();
            } catch (Throwable throwable) {
                Utils.logError("open Lichess puzzles", throwable);
                // No session without the screen: drop the freeze so the app is not left in it.
                freezeActive = false;
                frozenPath = null;
                frozenUser = null;
                Utils.toast("Couldn't open Lichess puzzles");
            }
        }
        return true;
    }

    /**
     * The puzzle screen's Next: chess.com would fetch a rated puzzle from its server and hit the
     * free daily limit, so reopen the Lichess flow, which takes the next seeded guest puzzle.
     */
    public static boolean onNext() {
        if (!active || sessionRouter == null || sessionMethod == null) {
            Utils.log("Lichess next: not in a session, chess.com handles it");
            return false;
        }
        try {
            keepAliveUntil = SystemClock.uptimeMillis() + 3000;
            Activity top = Utils.topActivity();
            if (top != null && isPuzzle(top)) top.finish();
            sessionMethod.invoke(sessionRouter, sessionActivity, sessionTarget);
            Utils.log("Lichess session: opened the next puzzle");
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Lichess next puzzle", throwable);
            return false;
        }
    }

    /** Finds the listener's router and activity, builds the puzzle directions and navigates. */
    private static void navigateGuest(Object listener, String directionsType, String guestField) throws Exception {
        Class<?> directions = Class.forName("com.chess.navigationinterface.NavigationDirections");
        java.util.List<Object> values = held(listener);
        Object activity = null;
        for (Object value : values) {
            if (value instanceof Activity) {
                activity = value;
                break;
            }
        }
        Object router = routerIn(values, directions, activity);
        if (router == null || activity == null) throw new IllegalStateException("The puzzle router was not found");
        Class<?> mode = Class.forName("com.chess.navigationinterface.PathPuzzlesMode");
        Object guest = mode.getField(guestField).get(null);
        String name = directionsType.substring(1, directionsType.length() - 1).replace('/', '.');
        Class<?> directionsClass = Class.forName(name);
        Object target;
        try {
            target = directionsClass.getConstructor(mode).newInstance(guest);
        } catch (NoSuchMethodException e) {
            // 4.10.40 keeps only the (PathPuzzlesMode, int) default-mask constructor.
            target = directionsClass.getConstructor(mode, int.class).newInstance(guest, 0);
        }
        for (java.lang.reflect.Method method : router.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 2 && parameters[1] == directions &&
                parameters[0].isAssignableFrom(activity.getClass()) && method.getReturnType() == void.class) {
                // Remembered so Next can reopen the screen without going through chess.com.
                sessionRouter = router;
                sessionMethod = method;
                sessionActivity = activity;
                sessionTarget = target;
                method.invoke(router, activity, target);
                return;
            }
        }
        throw new IllegalStateException("The puzzle navigation method was not found");
    }

    /**
     * What the listener holds, and one level down. 4.10.18 keeps the router and the activity in the
     * listener's own fields, and those are not public, so reading declared fields is what finds
     * them; 4.10.23 keeps both in a holder the listener holds, which the second level covers.
     */
    private static java.util.List<Object> held(Object listener) {
        java.util.List<Object> direct = new java.util.ArrayList<>();
        fieldsOf(listener, direct);
        java.util.List<Object> all = new java.util.ArrayList<>(direct);
        for (Object value : direct) {
            // The activity has no router inside it, and the platform classes' fields are none of
            // this code's business.
            if (value instanceof Activity) continue;
            String type = value.getClass().getName();
            if (type.startsWith("android.") || type.startsWith("java.") || type.startsWith("kotlin.")) continue;
            fieldsOf(value, all);
        }
        return all;
    }

    /** Every non-static field of the object's class and its superclasses, whatever their access. */
    private static void fieldsOf(Object owner, java.util.List<Object> values) {
        for (Class<?> type = owner.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(owner);
                    if (value != null) values.add(value);
                } catch (Throwable unreadable) {
                    // A field this build keeps shut holds nothing this needs.
                }
            }
        }
    }

    /** The router among the held objects: the one implementing the interface the click calls. */
    private static Object routerIn(java.util.List<Object> values, Class<?> directions, Object activity) {
        String type = routerClass();
        if (!type.isEmpty()) {
            for (Object value : values) {
                if (implementsType(value.getClass(), type)) return value;
            }
        }
        // Without the name (an older patch hook), a router is whatever takes the activity with
        // NavigationDirections.
        for (Object value : values) {
            for (Method method : value.getClass().getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 2 && parameters[1] == directions &&
                    (activity == null || parameters[0].isAssignableFrom(activity.getClass())) &&
                    method.getReturnType() == void.class) {
                    return value;
                }
            }
        }
        return null;
    }

    private static boolean implementsType(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            if (current.getName().equals(name)) return true;
            for (Class<?> implemented : current.getInterfaces()) {
                if (implemented.getName().equals(name)) return true;
            }
        }
        return false;
    }

    /** True while the Lichess puzzle screen is in front. */
    public static boolean onPuzzleScreen() {
        return active && puzzleVisible;
    }

    /** The hub's path, or the frozen pre-session path during a return. */
    public static Object pathForHub(Object path) {
        if (freezeActive) {
            if (SystemClock.uptimeMillis() < unfreezeAt) return frozenPath;
            freezeActive = false;
        }
        if (path != null) lastPath = path;
        return path != null ? path : lastPath;
    }

    /** The hub's user data (XP, level, rating), frozen like the path. */
    public static Object userForHub(Object user) {
        if (freezeActive) {
            if (SystemClock.uptimeMillis() < unfreezeAt) return frozenUser;
            freezeActive = false;
        }
        if (user != null && !user.getClass().getName().equals(EMPTY_USER)) lastUser = user;
        return user != null ? user : lastUser;
    }

    /** Ends the session before the hub resumes, not after the Lichess screen is destroyed. */
    private static void endSessionIfFinishing(Activity activity) {
        if (isPuzzle(activity) && activity.isFinishing() && isVisiblePuzzle(activity)
            && SystemClock.uptimeMillis() > keepAliveUntil) {
            active = false;
        }
    }

    private static boolean isPuzzle(Activity activity) {
        return activity.getClass().getName().equals(PUZZLE_SCREEN);
    }

    private static boolean isHub(Activity activity) {
        return activity.getClass().getName().equals(HOME_SCREEN);
    }

    private static boolean isVisiblePuzzle(Activity activity) {
        return visiblePuzzle.get() == activity;
    }

    /**
     * The session is active before its screen exists: mark a puzzle as on its way without an
     * instance (the screen shows itself from {@code onActivityCreated}). Keeping the reference
     * null until then means a stale instance can never be mistaken for the front one.
     */
    private static void preparePuzzle() {
        visiblePuzzle = new WeakReference<>(null);
        puzzleVisible = true;
    }

    private static void showPuzzle(Activity activity) {
        visiblePuzzle = new WeakReference<>(activity);
        puzzleVisible = true;
    }

    /** Hides the puzzle screen, unless its replacement is already the one in front. */
    private static void hidePuzzle(Activity activity) {
        if (!isVisiblePuzzle(activity)) return;
        visiblePuzzle = new WeakReference<>(null);
        puzzleVisible = false;
    }

    /** Ends a session that came back to the hub; used once the Next hand-off window has closed. */
    private static void endSessionAtHub() {
        pendingHubEnd = null;
        Activity resumed = Utils.resumedActivity();
        if (active && !puzzleVisible && resumed != null && isHub(resumed)
            && SystemClock.uptimeMillis() >= keepAliveUntil) {
            active = false;
            Utils.log("Lichess session: ended at the hub");
        }
    }

    /**
     * The hub can resume inside the Next window while the replacement is still opening, so wait for
     * the window to close before deciding. Without this, backing out just after Next would leave
     * the session active for good, and later chess.com puzzle screens would be treated as Lichess.
     */
    private static void endSessionAtHubLater() {
        cancelHubEnd();
        pendingHubEnd = LichessPuzzles::endSessionAtHub;
        MAIN.postDelayed(pendingHubEnd, Math.max(0, keepAliveUntil - SystemClock.uptimeMillis()));
    }

    private static void cancelHubEnd() {
        if (pendingHubEnd == null) return;
        MAIN.removeCallbacks(pendingHubEnd);
        pendingHubEnd = null;
    }

    private static void onPuzzlePaused(Activity activity) {
        if (!isPuzzle(activity)) return;
        // Before the puzzle is hidden: whether it was the visible one decides if this ends the
        // session. Next has already raised the keep-alive window, so its hand-off is exempt.
        endSessionIfFinishing(activity);
        if (!activity.isChangingConfigurations()) hidePuzzle(activity);
    }

    /** Watches the Lichess screen's lifecycle. */
    private static void watchScreen() {
        if (watching || !(Utils.context() instanceof Application)) return;
        watching = true;
        ((Application) Utils.context()).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPaused(Activity activity) {
                onPuzzlePaused(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                onPuzzlePaused(activity);
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (!isPuzzle(activity) || activity.isChangingConfigurations()) return;
                // Next starts the replacement before the old screen is destroyed: it has already
                // shown itself, and this instance's teardown must not hide it (or end the session).
                if (isVisiblePuzzle(activity)) {
                    // A normal finish is already handled at pause; this covers a screen that was
                    // created and torn down without being paused (an abandoned launch).
                    hidePuzzle(activity);
                    if (SystemClock.uptimeMillis() > keepAliveUntil) active = false;
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                if (isPuzzle(activity)) showPuzzle(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (isPuzzle(activity)) showPuzzle(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                if (isPuzzle(activity)) {
                    showPuzzle(activity);
                } else {
                    // Another screen is in front, so no puzzle screen is.
                    visiblePuzzle = new WeakReference<>(null);
                    puzzleVisible = false;
                }
                if (isHub(activity)) {
                    // Back at the hub means the session is over, so a chess.com puzzle started from
                    // here never sees it. Inside the Next window the hub may resume before the
                    // replacement exists, so wait for the window instead of ending the hand-off.
                    if (active) {
                        if (SystemClock.uptimeMillis() > keepAliveUntil) {
                            active = false;
                            Utils.log("Lichess session: ended at the hub");
                        } else {
                            endSessionAtHubLater();
                        }
                    }
                    // The hub is back: hold the frozen state for its first refresh.
                    if (freezeActive && unfreezeAt == Long.MAX_VALUE) {
                        unfreezeAt = SystemClock.uptimeMillis() + 1000;
                    }
                }
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        });
    }

    private static void solve() {
        Object target = listener.get();
        if (target == null) return;
        active = false;
        solving = true;
        try {
            target.getClass().getMethod(solveMethod()).invoke(target);
        } catch (Throwable throwable) {
            Utils.logError("Solve Puzzles failed", throwable);
        } finally {
            solving = false;
        }
    }

    // The Puzzles tab's menu.

    /** The big button's text: ours instead of Solve Puzzles. */
    public static int bigButtonText(int solvePuzzles) {
        if (!enabled()) return solvePuzzles;
        int text = Utils.resourceId("morphe_lichess_puzzles", "string");
        return text == 0 ? solvePuzzles : text;
    }

    /** The spot above the big button: Solve Puzzles, unless Next Lesson has it. */
    public static Object secondary(int solvePuzzles, Object secondary, List<Object> buttons) {
        if (secondary != null || !enabled()) return secondary;
        return button(buttons.isEmpty() ? null : buttons.get(0), solvePuzzles);
    }

    /** The menu's list: Solve Puzzles goes first when Next Lesson has the spot above the big button. */
    public static List<Object> buttons(int solvePuzzles, Object secondary, List<Object> buttons) {
        if (secondary == null || !enabled()) return buttons;
        Object button = button(secondary, solvePuzzles);
        if (button == null) return buttons;
        List<Object> list = new ArrayList<>(buttons.size() + 1);
        list.add(button);
        list.addAll(buttons);
        return list;
    }

    /** A menu button (image, text, onClick) of the same class as one of chess.com's own. */
    private static Object button(Object like, int text) {
        if (like == null || text == 0) return null;
        try {
            for (Constructor<?> constructor : like.getClass().getDeclaredConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 3 && types[1] == int.class && types[2] == Function0.class) {
                    constructor.setAccessible(true);
                    return constructor.newInstance(null, text, SOLVE);
                }
                // 4.10.28 added a trailing boolean, true on every button the app builds itself.
                if (types.length == 4 && types[1] == int.class && types[2] == Function0.class &&
                        types[3] == boolean.class) {
                    constructor.setAccessible(true);
                    return constructor.newInstance(null, text, SOLVE, true);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // The puzzle repository.

    /** Stores Lichess puzzles for the guest puzzle flow. */
    public static void onGuestPuzzles(Object repository) {
        if (!active) return;
        boolean fresh = freshQueue;
        new Thread(() -> {
            Context context = Utils.context();
            if (context == null) return;
            PuzzleStore store = PuzzleStore.get(context);
            boolean cleared = !fresh || clearGuestQueue(repository, store);
            boolean given = give(repository, store, BATCH);
            // Only a session whose first insert worked has emptied the queue; otherwise retry.
            if (fresh && cleared && given) freshQueue = false;
        }, "MorpheLichessPuzzles").start();
    }

    /**
     * Empties the guest queue once a session starts, so chess.com's own signed-out guest puzzles
     * (older and served first) cannot be played in a Lichess session. 4.10.18 has a DAO delete the
     * patch can name; 4.10.23 runs it in a coroutine, so there the same table is cleared through
     * Room's writable database instead. Runs on the seeding thread, before the Lichess rows are
     * inserted, and only once per session (the caller tracks that).
     */
    private static boolean clearGuestQueue(Object repository, PuzzleStore store) {
        if (puzzleDbField().isEmpty() || puzzleDbClear().isEmpty()) {
            return clearGuestQueueBySql(repository, store);
        }
        try {
            Class<?> sourceClass = Class.forName("com.chess.features.puzzles.db.model.ProblemSource");
            Field field = repository.getClass().getDeclaredField(puzzleDbField());
            field.setAccessible(true);
            Object puzzleDb = field.get(repository);
            puzzleDb.getClass().getMethod(puzzleDbClear(), sourceClass)
                .invoke(puzzleDb, enumValue(sourceClass, "RATED_GUEST"));
            store.ungive();
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Guest puzzles not cleared", throwable);
            return false;
        }
    }

    /**
     * 4.10.23's delete lives behind a suspend DAO call; clearing the same table through Room's
     * writable database is what the DAO would do. The Room members are found by shape: the build
     * renames the open-helper method, execSQL and the source value. Room's invalidation tracker
     * does not see this statement, but the seed insert that follows goes through the DAO and does
     * refresh the puzzle queries.
     */
    private static boolean clearGuestQueueBySql(Object repository, PuzzleStore store) {
        try {
            Field daoField = repository.getClass().getDeclaredField(daoField());
            daoField.setAccessible(true);
            Object dao = daoField.get(repository);
            Object helper = openHelperOf(roomDatabaseOf(dao));
            Object writable = helper.getClass().getMethod("getWritableDatabase").invoke(helper);
            Class<?> sourceClass = Class.forName("com.chess.features.puzzles.db.model.ProblemSource");
            int source = sourceValue(sourceClass, enumValue(sourceClass, "RATED_GUEST"));
            execSql(writable, "DELETE FROM tactics_problem WHERE source = " + source);
            store.ungive();
            Utils.log("Lichess puzzles: cleared chess.com guest puzzles (source=" + source + ")");
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Lichess guest queue not cleared", throwable);
            return false;
        }
    }

    /** The RoomDatabase a generated DAO holds: the field whose type hands out the open helper. */
    private static Object roomDatabaseOf(Object dao) throws Exception {
        for (Class<?> type = dao.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || openHelperIn(field.getType()) == null) continue;
                field.setAccessible(true);
                Object database = field.get(dao);
                if (database != null) return database;
            }
        }
        throw new IllegalStateException("Room database not found");
    }

    /** The no-argument method on a RoomDatabase that returns its open helper, whatever its name. */
    private static Method openHelperIn(Class<?> database) {
        for (Method method : database.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 0) continue;
            if (hasWritableDatabase(method.getReturnType())) return method;
        }
        return null;
    }

    private static boolean hasWritableDatabase(Class<?> type) {
        try {
            type.getMethod("getWritableDatabase");
            return true;
        } catch (NoSuchMethodException missing) {
            return false;
        }
    }

    private static Object openHelperOf(Object database) throws Exception {
        Method openHelper = openHelperIn(database.getClass());
        if (openHelper == null) throw new IllegalStateException("Room open helper not found");
        return openHelper.invoke(database);
    }

    /** The int a ProblemSource is stored as: the enum's own value, not its ordinal. */
    private static int sourceValue(Class<?> sourceClass, Object source) throws Exception {
        for (Method method : sourceClass.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 0
                || method.getReturnType() != int.class) continue;
            method.setAccessible(true);
            return ((Number) method.invoke(source)).intValue();
        }
        throw new IllegalStateException("The puzzle source value was not found");
    }

    /** Runs one statement: the build renames execSQL, so the one String statement is used. */
    private static void execSql(Object writable, String sql) throws Exception {
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        for (Method method : writable.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class && method.getReturnType() == void.class) {
                names.add(method.getName());
            }
        }
        if (names.size() != 1) throw new IllegalStateException("SQLite execSQL ambiguous: " + names);
        writable.getClass().getMethod(names.iterator().next(), String.class).invoke(writable, sql);
    }

    /** Seeds the guest store from the puzzle view model, which holds the repository. */
    public static void onGuestPuzzlesFrom(Object holder) {
        if (!active || holder == null) return;
        String name = guestRepositoryClass();
        if (name == null || name.length() == 0) return;
        try {
            for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (!field.getType().getName().equals(name)) continue;
                    field.setAccessible(true);
                    Object repository = field.get(holder);
                    if (repository != null) onGuestPuzzles(repository);
                    return;
                }
            }
        } catch (Throwable throwable) {
            Utils.logError("Lichess puzzles from the view model failed", throwable);
        }
    }

    /** Scores Lichess puzzles locally, once per puzzle; null lets chess.com score others. */
    public static Object solved(Object repository, Object solution) {
        if (!active || solution == null) return null;
        try {
            Object idValue;
            try {
                idValue = solution.getClass().getMethod(problemIdGetter()).invoke(solution);
            } catch (NoSuchMethodException noGetter) {
                idValue = solution.getClass().getField(problemIdGetter()).get(solution);
            }
            long id = ((Number) idValue).longValue();
            if (id < ID_BASE) return null;
            Context context = Utils.context();
            if (context == null) return null;
            PuzzleStore store = PuzzleStore.get(context);
            long number = id - ID_BASE;
            int puzzleRating = store.rating(number);
            boolean correct = "CORRECT".equals(String.valueOf(fieldOfType(solution, "Outcome")));

            // Lichess rates a puzzle's first attempt only. Retry scores the same puzzle again,
            // and the rating must not move for that; the replay still gets a result to show.
            Glicko before = glicko();
            Glicko after = before;
            if (store.claim(number)) {
                after = before.after(puzzleRating > 0 ? puzzleRating : before.rating, correct ? 1 : 0);
                record(before.rating);
                record(after.rating);
                save(after);
                count(correct ? SOLVED : FAILED);
                give(repository, store, 1);
            }

            int newRating = (int) Math.round(after.rating);
            int oldRating = (int) Math.round(before.rating);
            Object empty = emptyBytes();
            Class<?> ratingClass = Class.forName("chesscom.puzzles.v1.Rating");
            Class<?> algorithm = Class.forName("chesscom.puzzles.v1.RatingAlgorithm");
            Object rating = ratingClass.getConstructor(int.class, int.class, float.class, algorithm, boolean.class,
                    String.class, int.class, float.class, Class.forName("okio.ByteString"))
                .newInstance(newRating, newRating - oldRating, (float) after.deviation,
                    enumValue(algorithm, "RATING_ALGORITHM_STANDARD_RATING"), true, "", oldRating,
                    (float) before.deviation, empty);
            Class<?> pathResultClass = Class.forName("chesscom.puzzles.v1.PuzzlePathResult");
            // The solved screen reads XP, stats and bonuses; empty messages beat nulls there.
            Object stats = emptyMessage("chesscom.puzzles.v1.PuzzlePathUserStats");
            Object bonuses = emptyMessage("chesscom.puzzles.v1.PuzzlePathEarnedBonuses");
            Object pathResult = null;
            for (Constructor<?> constructor : pathResultClass.getConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 4 && types[0] == int.class) {
                    pathResult = constructor.newInstance(0, stats, bonuses, empty);
                    break;
                }
            }
            // 4.10.18 takes a Throwable here, 4.10.23 an ApiException; a null fits either, and
            // the parameter type is matched by assignability so a rename does not break scoring.
            Object score = null;
            for (Constructor<?> constructor : Class.forName(scoreClass()).getConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length != 3 || !types[1].isAssignableFrom(ratingClass)) continue;
                Object first = scorePathResult(types[0], pathResult, pathResultClass);
                if (first == null) continue;
                score = constructor.newInstance(first, rating, null);
                break;
            }
            if (score == null) throw new IllegalStateException("The puzzle score constructor was not found");
            Class<?> result = Class.forName(resultClass());
            for (Constructor<?> constructor : result.getConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 2 && types[0].isAssignableFrom(solution.getClass())
                        && types[1].isAssignableFrom(score.getClass())) {
                    return constructor.newInstance(solution, score);
                }
            }
        } catch (Throwable throwable) {
            Utils.logError("Lichess puzzle not scored", throwable);
        }
        return null;
    }

    /** A default instance of one of the app's empty Wire messages, or null if it is gone. */
    private static Object emptyMessage(String name) {
        try {
            return Class.forName(name).getConstructor().newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * The score model takes the path result directly up to 4.10.28. 4.10.29 wraps it in a nested
     * class of a sealed interface, so build that wrapper when the constructor asks for it.
     */
    private static Object scorePathResult(Class<?> type, Object pathResult, Class<?> pathResultClass) {
        if (type.isAssignableFrom(pathResultClass)) return pathResult;
        if (type.isPrimitive() || type.isArray()) return null;
        for (Class<?> nested : type.getDeclaredClasses()) {
            for (Constructor<?> constructor : nested.getDeclaredConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length != 1 || !types[0].isAssignableFrom(pathResultClass)) continue;
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(pathResult);
                } catch (Throwable ignored) {
                    // Try the next wrapper.
                }
            }
        }
        return null;
    }

    /** Hands Lichess puzzles near the rating to chess.com's puzzle database as guest puzzles. */
    private static boolean give(Object repository, PuzzleStore store, int count) {
        try {
            List<PuzzleStore.Puzzle> puzzles = store.take(puzzleRating(), count);
            if (puzzles.isEmpty()) {
                Utils.toast("You've played all your downloaded Lichess puzzles. Download more in settings.");
                return false;
            }
            Class<?> sourceClass = Class.forName("com.chess.features.puzzles.db.model.ProblemSource");
            Object guest = enumValue(sourceClass, "RATED_GUEST");
            Class<?> colorClass = Class.forName("com.chess.entities.Color");
            Class<?> problemClass = Class.forName("com.chess.net.model.TacticsProblem");
            Constructor<?> problemConstructor = problemClass.getConstructor(long.class, String.class, String.class,
                int.class, int.class, int.class, int.class, boolean.class, colorClass, int.class, boolean.class, List.class);
            Method convert = Class.forName(converterClass())
                .getMethod(converterMethod(), problemClass, sourceClass, long.class);
            List<Object> rows = new ArrayList<>(puzzles.size());
            for (PuzzleStore.Puzzle puzzle : puzzles) {
                String movetext = San.movetext(puzzle.fen, puzzle.moves);
                if (movetext == null) continue;
                // The FEN is before the opponent's first move, as in chess.com's puzzles.
                boolean whiteMovesFirst = puzzle.fen.contains(" w ");
                Object player = enumValue(colorClass, whiteMovesFirst ? "BLACK" : "WHITE");
                int moves = puzzle.moves.trim().split(" +").length;
                Object problem = problemConstructor.newInstance(ID_BASE + puzzle.number, puzzle.fen, movetext, 0, 0,
                    puzzle.rating, 0, false, player, moves / 2, false, Collections.emptyList());
                rows.add(convert.invoke(null, problem, guest, -1L));
            }
            Utils.log("Lichess puzzles: storing " + rows.size() + " near " + puzzleRating());
            Field dao = repository.getClass().getDeclaredField(daoField());
            dao.setAccessible(true);
            Object target = dao.get(repository);
            target.getClass().getMethod(daoInsert(), List.class).invoke(target, rows);
            counts = null;
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Lichess puzzles not stored", throwable);
            return false;
        }
    }

    /** The Lichess rating as the app's current rating while a session runs. */
    public static int currentRating(int original) {
        return session() ? rating() : original;
    }

    /**
     * The puzzle screen's rating summary. Guest mode's stats flow emits null, which leaves the
     * Classic layout without a rating box even when the path stats were filled; a session supplies
     * an empty summary, and its constructor patch gives it the Lichess rating.
     */
    public static Object ratingStats(Object original) {
        if (original != null || !session()) return original;
        try {
            return Class.forName(ratingStatsClass()).getConstructor().newInstance();
        } catch (Throwable throwable) {
            Utils.logError("Lichess rating summary", throwable);
            return original;
        }
    }

    /** The live Lichess rating for the Classic rating box. */
    public static int displayRating(int original) {
        return session() ? rating() : original;
    }

    /**
     * The graph's first point. The model draws its primary point first and the list after it, so
     * the primary must be the oldest rating to keep the line chronological.
     */
    public static Object liveRatingPoint(Object point) {
        if (!session() || point == null) return point;
        try {
            int[] values = ratingHistoryValues();
            int rating = values.length > 0 ? values[0]
                : displayRating(((Number) fieldValue(point, "a")).intValue());
            Object selected = fieldValue(point, "b");
            return point.getClass().getConstructor(int.class, Boolean.class).newInstance(rating, selected);
        } catch (Throwable throwable) {
            Utils.logError("Lichess rating point", throwable);
            return point;
        }
    }

    /** The graph's points after the oldest one, ending with the current Lichess rating. */
    public static java.util.List<?> ratingHistory(java.util.List<?> original) {
        if (!session()) return original;
        int[] values = ratingHistoryValues();
        java.util.List<Object> points = new java.util.ArrayList<>();
        try {
            Constructor<?> constructor = Class.forName(ratingPointClass())
                .getConstructor(int.class, Boolean.class);
            for (int i = 1; i < values.length; i++) {
                points.add(constructor.newInstance(values[i], null));
            }
        } catch (Throwable throwable) {
            Utils.logError("Lichess rating history", throwable);
            return original;
        }
        return points;
    }

    /**
     * The puzzle screen's settings list without what does nothing in a Lichess session: rating
     * visibility, points, goals and chat hints belong to chess.com's Path/coach data, and
     * difficulty is bypassed by the extension's own puzzle-rating target. Mistake feedback, voice
     * and the timer are local and keep working.
     */
    public static java.util.List<?> withoutUnusedSettings(java.util.List<?> items) {
        if (items == null || !onPuzzleScreen()) return items;
        java.util.List<Object> kept = new java.util.ArrayList<>(items.size());
        for (Object item : items) {
            if (!isUnusedSetting(item)) kept.add(item);
        }
        return kept;
    }

    /** True for a settings row that does nothing in a Lichess session. */
    private static boolean isUnusedSetting(Object item) {
        if (item == null) return false;
        for (Class<?> type = item.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                Object setting;
                try {
                    field.setAccessible(true);
                    setting = field.get(item);
                } catch (Throwable unreadable) {
                    continue;
                }
                if (!(setting instanceof Enum)) continue;
                // The row's setting type is a PuzzleSettingType; its constant names the row.
                if (!setting.getClass().getName().startsWith(SETTING_TYPE)) continue;
                String name = ((Enum<?>) setting).name();
                return "DIFFICULTY_MODE".equals(name) || "ALWAYS_SHOW_RATING".equals(name)
                    || "PUZZLE_GOALS".equals(name) || "COLLECT_POINTS".equals(name)
                    || "CHAT_HINTS".equals(name);
            }
        }
        return false;
    }

    public static int rating() {
        return (int) Math.round(glicko().rating);
    }

    /** The rating as Lichess shows it: a ? while it is provisional. */
    public static String ratingText() {
        Glicko glicko = glicko();
        return Math.round(glicko.rating) + (glicko.deviation > PROVISIONAL ? "?" : "");
    }

    /** The rating boxed the way the review state keeps it. */
    public static Integer ratingBox() {
        return rating();
    }

    public static int solvedCount() {
        return counter(SOLVED);
    }

    public static int failedCount() {
        return counter(FAILED);
    }

    /** Starts the rating over, as a new Lichess account would, so it is worked out again. */
    public static void resetRating() {
        syncError = null;
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return;
        preferences.edit().remove(RATING).remove(DEVIATION).remove(VOLATILITY).remove(SOLVED).remove(FAILED)
            .remove(HISTORY).remove(SYNC_NOTE).apply();
    }

    /** The rating puzzles are chosen near: a chosen one, or 0 for the player's own. */
    public static int targetRating() {
        SharedPreferences preferences = Features.preferences();
        return preferences == null ? 0 : preferences.getInt(TARGET, 0);
    }

    public static void setTargetRating(int rating) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putInt(TARGET, rating).apply();
    }

    private static int puzzleRating() {
        int target = targetRating();
        return target > 0 ? target : rating();
    }

    private static int counter(String key) {
        SharedPreferences preferences = Features.preferences();
        return preferences == null ? 0 : preferences.getInt(key, 0);
    }

    private static void count(String key) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putInt(key, preferences.getInt(key, 0) + 1).apply();
    }

    // Offline puzzle packs, for the settings page. A pack holds up to millions of puzzles, so the
    // database is never used on the main thread here: downloads, counts and deletes run one at a time.

    private static final ExecutorService STORE_WORK = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** A download in progress: 0..100, -1 while its size is unknown, or null when none is. */
    private static volatile Integer downloading;
    private static volatile boolean deleting;
    private static volatile boolean syncingElo;
    private static volatile String syncError;
    /** The puzzles on the phone and how many of them are solved, or null until counted again. */
    private static volatile int[] counts;
    private static volatile boolean counting;

    public static String[] packNames() {
        return PuzzleStore.PACK_NAMES;
    }

    public static String[] packSizes() {
        return PuzzleStore.PACK_SIZES;
    }

    public static Integer downloadProgress() {
        return downloading;
    }

    public static boolean deleting() {
        return deleting;
    }

    public static boolean syncingElo() {
        return syncingElo;
    }

    public static int syncSource() {
        SharedPreferences p = Features.preferences();
        return p == null ? SOURCE_LICHESS : p.getInt(SYNC_SOURCE, SOURCE_LICHESS);
    }

    public static void setSyncSource(int source) {
        syncError = null;
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(SYNC_SOURCE, source == SOURCE_CHESSCOM ? SOURCE_CHESSCOM : SOURCE_LICHESS).apply();
    }

    public static int syncCategory() {
        SharedPreferences p = Features.preferences();
        return p == null ? CAT_PUZZLE : p.getInt(SYNC_CATEGORY, CAT_PUZZLE);
    }

    public static void setSyncCategory(int cat) {
        syncError = null;
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(SYNC_CATEGORY, Math.max(CAT_PUZZLE, Math.min(CAT_BLITZ, cat))).apply();
    }

    public static String syncUsername(int source) {
        if (source == SOURCE_CHESSCOM) return chessComAccount();
        SharedPreferences p = Features.preferences();
        String saved = p == null ? "" : p.getString(SYNC_USER_LICHESS, "");
        return saved.isEmpty() ? LichessSession.loggedInUser() : saved;
    }

    /** Reads the signed-in Chess.com username directly from Chess.com's session preferences. */
    public static String chessComAccount() {
        Context ctx = Utils.context();
        if (ctx == null) return "";
        try {
            String u = ctx.getSharedPreferences(CHESS_SESSION_PREFS, Context.MODE_PRIVATE)
                .getString(CHESS_PREF_USERNAME, "");
            return u == null ? "" : u.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String lichessAccount() {
        return LichessSession.loggedInUser();
    }

    public static void loginLichess(Activity activity, Runnable onDone) {
        LichessSession.openLogin(activity, () -> {
            String u = LichessSession.loggedInUser();
            if (!u.isEmpty()) {
                setSyncUsername(SOURCE_LICHESS, u);
                syncElo(SOURCE_LICHESS, syncCategory(), u, onDone);
            } else if (onDone != null) {
                onDone.run();
            }
        });
    }

    public static void logoutLichess(Runnable onDone) {
        syncError = null;
        LichessSession.logOut();
        setSyncUsername(SOURCE_LICHESS, "");
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().remove(SYNC_NOTE).apply();
        if (onDone != null) MAIN.post(onDone);
    }

    public static void setSyncUsername(int source, String username) {
        if (source == SOURCE_CHESSCOM) return;
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putString(SYNC_USER_LICHESS, username == null ? "" : username.trim()).apply();
    }

    public static String syncStatusText() {
        if (syncingElo) return Strings.t("Syncing Elo…");
        if (syncError != null && !syncError.isEmpty()) return syncError;
        SharedPreferences p = Features.preferences();
        return p == null ? "" : p.getString(SYNC_NOTE, "");
    }

    /** Pulls Puzzle/Rapid/Blitz Elo from Lichess or Chess.com public API into local puzzle rating. */
    public static void syncElo(int source, int category, String rawUser, Runnable onDone) {
        if (syncingElo) return;
        String user = source == SOURCE_CHESSCOM ? chessComAccount() : (rawUser == null ? "" : rawUser.trim());
        setSyncSource(source);
        setSyncCategory(category);
        if (source == SOURCE_LICHESS) setSyncUsername(source, user);
        if (user.isEmpty()) {
            syncError = Strings.t(source == SOURCE_CHESSCOM ? "Log in to Chess.com first" : "Enter a username");
            if (onDone != null) MAIN.post(onDone);
            return;
        }
        if (!user.matches("[A-Za-z0-9_-]{2,40}")) {
            syncError = Strings.t("Invalid username");
            if (onDone != null) MAIN.post(onDone);
            return;
        }
        syncingElo = true;
        syncError = null;
        if (onDone != null) MAIN.post(onDone);

        Thread worker = new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String url = source == SOURCE_CHESSCOM
                    ? "https://api.chess.com/pub/player/" + user.toLowerCase(Locale.ROOT) + "/stats"
                    : "https://lichess.org/api/user/" + user;
                conn = Network.openConnection(url);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "ShowshinPatches/1.22");
                if (source == SOURCE_LICHESS) {
                    String cookies = CookieManager.getInstance().getCookie(LichessSession.ORIGIN);
                    if (cookies != null && !cookies.isEmpty()) conn.setRequestProperty("Cookie", cookies);
                }
                int code = conn.getResponseCode();
                if (code == 404) {
                    syncError = Strings.t("User not found");
                } else if (code == 429) {
                    syncError = Strings.t("Rate limited — try again shortly");
                } else if (code != 200) {
                    syncError = Strings.t("Sync failed") + " (HTTP " + code + ")";
                } else {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    int[] parsed = parseSyncedRating(source, category, sb.toString());
                    if (parsed == null) {
                        syncError = Strings.t("No rating found for this mode");
                    } else {
                        int elo = parsed[0];
                        double rd = parsed[1];
                        save(new Glicko(elo, rd, 0.06));
                        record(elo);
                        setTargetRating(0);
                        String srcName = source == SOURCE_CHESSCOM ? "Chess.com" : "Lichess";
                        String catName = category == CAT_PUZZLE ? Strings.t("Puzzle")
                            : (category == CAT_RAPID ? Strings.t("Rapid") : Strings.t("Blitz"));
                        String note = Strings.t("Synced") + ": " + elo + " (" + srcName + " · " + catName + ")";
                        SharedPreferences p = Features.preferences();
                        if (p != null) p.edit().putString(SYNC_NOTE, note).apply();
                        syncError = null;
                    }
                }
            } catch (Throwable t) {
                Utils.logError("Lichess puzzle Elo sync", t);
                syncError = Strings.t("Sync failed");
            } finally {
                if (conn != null) conn.disconnect();
                syncingElo = false;
                if (onDone != null) MAIN.post(onDone);
            }
        }, "LichessEloSync");
        worker.setDaemon(true);
        worker.start();
    }

    /** Parses {rating, rd} from Lichess /api/user or Chess.com /pub/player/.../stats JSON. */
    static int[] parseSyncedRating(int source, int category, String body) throws Exception {
        JSONObject root = new JSONObject(body);
        int rating = 0;
        int rd = 80;
        if (source == SOURCE_CHESSCOM) {
            if (category == CAT_PUZZLE) {
                // shortcut: Chess.com's public /stats API only exposes tactics.highest/lowest (no current tactics.last), switch if Chess.com adds tactics.last.
                JSONObject tac = root.optJSONObject("tactics");
                if (tac != null) {
                    JSONObject best = tac.optJSONObject("highest");
                    if (best != null) rating = best.optInt("rating", 0);
                    if (rating <= 0) {
                        JSONObject low = tac.optJSONObject("lowest");
                        if (low != null) rating = low.optInt("rating", 0);
                    }
                }
            } else {
                JSONObject perf = root.optJSONObject(category == CAT_RAPID ? "chess_rapid" : "chess_blitz");
                JSONObject last = perf == null ? null : perf.optJSONObject("last");
                if (last != null) {
                    rating = last.optInt("rating", 0);
                    rd = last.optInt("rd", 80);
                }
            }
        } else {
            JSONObject perfs = root.optJSONObject("perfs");
            String key = category == CAT_PUZZLE ? "puzzle" : (category == CAT_RAPID ? "rapid" : "blitz");
            JSONObject perf = perfs == null ? null : perfs.optJSONObject(key);
            if (perf != null) {
                rating = perf.optInt("rating", 0);
                rd = perf.optInt("rd", 80);
            }
        }
        if (rating < 300 || rating > 3500) return null;
        return new int[]{rating, Math.max(45, Math.min(350, rd))};
    }

    /** The puzzles on the phone and how many are solved; null while they are counted, then done runs. */
    public static int[] counts(Runnable done) {
        int[] known = counts;
        Context context = Utils.context();
        if (known != null || context == null) return known;
        if (done != null) {
            synchronized (countWaiters) {
                countWaiters.add(done);
            }
        }
        if (counting) return null;
        counting = true;
        STORE_WORK.execute(() -> {
            try {
                PuzzleStore store = PuzzleStore.get(context);
                counts = new int[]{store.count(), store.solvedCount()};
            } catch (Throwable throwable) {
                // Unreadable puzzles are as good as none, and asking again would fail again.
                Utils.logError("Lichess puzzles not counted", throwable);
                counts = new int[]{0, 0};
            } finally {
                counting = false;
            }
            java.util.List<Runnable> waiters;
            synchronized (countWaiters) {
                waiters = new java.util.ArrayList<>(countWaiters);
                countWaiters.clear();
            }
            for (Runnable waiter : waiters) MAIN.post(waiter);
        });
        return null;
    }

    /** Downloads a pack in the background; a toast says how it went. */
    public static void download(int pack) {
        Context context = Utils.context();
        if (context == null || downloading != null || deleting) return;
        downloading = -1;
        STORE_WORK.execute(() -> {
            String error = PuzzleStore.get(context).download(pack, percent -> downloading = percent);
            counts = null;
            downloading = null;
            Utils.toast(error == null ? "Lichess puzzles downloaded" : error);
        });
    }

    /** Deletes every puzzle in the background, then runs done on the main thread. */
    public static void deletePuzzles(Runnable done) {
        Context context = Utils.context();
        if (context == null || downloading != null || deleting) return;
        deleting = true;
        STORE_WORK.execute(() -> {
            try {
                PuzzleStore.get(context).clear();
            } catch (Throwable throwable) {
                Utils.logError("Lichess puzzles not deleted", throwable);
            } finally {
                counts = null;
                deleting = false;
            }
            MAIN.post(done);
        });
    }

    /** A Lichess session is open: chess.com's puzzle screen treats it as rated, online play. */
    public static boolean session() {
        return active;
    }

    /**
     * The guest flow's "is_guest_mode_started". 4.10.23 throws "Signup to see content!" when the
     * flag is set and no guest puzzle is ready yet, which is exactly the state while our Lichess
     * puzzles are still being inserted; report it unset in a session so the flow waits instead.
     */
    public static boolean guestStarted(boolean started) {
        return !session() && started;
    }

    private static Glicko glicko() {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null || !preferences.contains(RATING)) return Glicko.start();
        return new Glicko(preferences.getFloat(RATING, 1500), preferences.getFloat(DEVIATION, 500),
            preferences.getFloat(VOLATILITY, 0.09f));
    }

    private static void save(Glicko glicko) {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return;
        preferences.edit().putFloat(RATING, (float) glicko.rating).putFloat(DEVIATION, (float) glicko.deviation)
            .putFloat(VOLATILITY, (float) glicko.volatility).apply();
    }

    /** Appends a rating to the small history the in-game graph draws. */
    private static void record(double rating) {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return;
        int value = (int) Math.round(rating);
        int[] existing = ratingHistoryValues();
        if (existing.length > 0 && existing[existing.length - 1] == value) return;
        StringBuilder joined = new StringBuilder();
        int start = Math.max(0, existing.length - (HISTORY_LIMIT - 1));
        for (int i = start; i < existing.length; i++) {
            if (joined.length() > 0) joined.append(',');
            joined.append(existing[i]);
        }
        if (joined.length() > 0) joined.append(',');
        joined.append(value);
        preferences.edit().putString(HISTORY, joined.toString()).apply();
    }

    private static int[] ratingHistoryValues() {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return new int[0];
        String raw = preferences.getString(HISTORY, "");
        if (raw == null || raw.isEmpty()) return new int[0];
        String[] parts = raw.split(",");
        int[] values = new int[parts.length];
        int count = 0;
        for (String part : parts) {
            try {
                values[count++] = Integer.parseInt(part.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return java.util.Arrays.copyOf(values, count);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String name) {
        return Enum.valueOf((Class) type, name);
    }

    private static Object emptyBytes() throws Exception {
        Class<?> bytes = Class.forName("okio.ByteString");
        for (Field field : bytes.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == bytes) return field.get(null);
        }
        throw new IllegalStateException("No empty ByteString");
    }

    private static Object fieldOfType(Object owner, String simpleName) {
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (!field.getType().getSimpleName().equals(simpleName)) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(owner);
                return value instanceof Enum ? ((Enum<?>) value).name() : value;
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /** A field of one of the app's objects, however its build declares it. */
    private static Object fieldValue(Object owner, String name) throws Exception {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException missing) {
                // Declared further up.
            }
        }
        throw new NoSuchFieldException(name);
    }
}
