package app.showshin.extension.chesscom.stockfish;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.arrows.Arrows;
import app.showshin.extension.chesscom.gamereview.GameReview;

/**
 * Stockfish on the phone, offline: best-move arrows, and an eval bar where chess.com has none, on
 * the boards of the screens below. Live and daily games, puzzles and anything else played against
 * a person never get it.
 */
public final class Analysis {
    /**
     * Screens with no engine of chess.com's own that explicitly inspect positions (opening explorer).
     * Archived games are intentionally excluded so raw game replay stays clean until the user opens
     * Analysis or Game Review.
     */
    private static final Set<String> SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.explorer.GameExplorerActivity"
    ));
    private static final String REVIEW_SCREEN = "com.chess.gamereview.v2.GameReviewActivity";
    private static final String BOT_GAME_SCREEN = "com.chess.features.versusbots.game.BotGameActivityV2";
    /**
     * The analysis boards and Game Review draw chess.com's own eval bar, so they only get the arrows;
     * in a review by Lichess's servers, only on the moves Lichess did not mark.
     */
    private static final Set<String> ARROW_SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.analysis.standalone.StandaloneAnalysisActivity",
        "com.chess.features.analysis.standalonev2.StandaloneAnalysisActivityV2",
        REVIEW_SCREEN
    ));

    public static final int[] DEPTHS = {14, 18, 22};
    public static final String[] DEPTH_NAMES = {"Quick", "Normal", "Deep"};
    private static final String DEPTH = "stockfish_depth";
    private static final String LINES = "stockfish_lines";
    private static final String ARROWS = "stockfish_arrows";
    private static final String BAR = "stockfish_bar";
    private static final String BOTS = "stockfish_bots";
    private static final String ARROW_COLOR_PREFIX = "stockfish_arrow_color_";
    private static final String ARROW_OPACITY_PREFIX = "stockfish_arrow_opacity_";
    /** Chess.com default: official green (#9FCF3F) fading across lines (80% / 50% / 30%). */
    public static final int[] DEFAULT_ARROW_COLORS = {0xFF9FCF3F, 0xFF9FCF3F, 0xFF9FCF3F};
    public static final int[] DEFAULT_ARROW_OPACITIES = {80, 50, 30};
    public static final int MIN_ARROW_OPACITY = 10;
    public static final int MAX_ARROW_OPACITY = 100;
    /** The engine holds its network in memory, so it stops when nothing has asked for a while. */
    private static final long IDLE_MS = 120_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "MorpheStockfish");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static final Engine ENGINE = new Engine();
    private static final Runnable IDLE = () -> WORKER.execute(ENGINE::quit);

    /** The position the board shows now; older searches stop and their results are dropped. */
    private static volatile String wanted;
    private static WeakReference<View> wantedScreen = new WeakReference<>(null);
    private static final long FAILED_COOLDOWN_MS = 45_000L;
    private static volatile boolean searching;
    private static volatile long failedUntil;
    private static boolean startErrorToasted;
    private static Method fenGetter;
    private static Method botVmGetter;
    private static boolean botVmLookedUp;

    private Analysis() {}

    /** The position's FEN getter (an obfuscated interface method); set by the patch. */
    private static String fenMethod() {
        return "";
    }

    public static boolean enabled() {
        return Features.stockfishPatched() && Features.isEnabled(Features.STOCKFISH);
    }

    /** Frees the live-analysis Full engine before Game Review or under memory pressure. */
    public static void releaseForReview() {
        wanted = null;
        MAIN.removeCallbacks(IDLE);
        if (searching) ENGINE.stopSearch();
        WORKER.execute(ENGINE::quit);
    }

    /** The 4.10.23 board state keeps the position in its first field. */
    public static void onBoardState(Object state) {
        if (state == null) return;
        try {
            onPosition(state.getClass().getField("a").get(state));
        } catch (Throwable throwable) {
            Utils.logError("board state position", throwable);
        }
    }

    /** The board's view state got a new position. */
    public static void onPosition(Object position) {
        if (position == null || !enabled()) return;
        // The first position is set while the screen is still being created.
        Activity activity = Utils.topActivity();
        if (activity == null) return;
        String name = activity.getClass().getName();
        boolean withBar = SCREENS.contains(name);
        boolean botArrows = BOT_GAME_SCREEN.equals(name) && bots();
        if (!withBar && !ARROW_SCREENS.contains(name) && !botArrows) return;
        String fen = fen(position);
        if (fen == null) return;
        View decor = activity.getWindow().getDecorView();
        if (name.equals(REVIEW_SCREEN)) {
            // A review already carries its moves, their best replies and its own eval bar, so a live
            // search on every browsed move only competes with the screen's animations.
            if (!GameReview.lichessReview()) return;
            // In a review by Lichess's servers chess.com shows Lichess's better move on each move
            // Lichess marked; Stockfish looks at the other positions live.
            if (GameReview.lichessArrow(fen)) {
                wanted = null;
                if (searching) ENGINE.stopSearch();
                MAIN.post(() -> Arrows.clearEngine(decor));
                return;
            }
        }
        if (botArrows && !isBotPlayerTurn(activity, decor, fen)) {
            wanted = null;
            if (searching) ENGINE.stopSearch();
            MAIN.post(() -> Arrows.clearEngine(decor));
            return;
        }
        if (fen.equals(wanted) && wantedScreen.get() == decor) return;
        WeakReference<View> screen = new WeakReference<>(decor);
        wanted = fen;
        wantedScreen = screen;
        if (searching) ENGINE.stopSearch();
        MAIN.removeCallbacks(IDLE);
        MAIN.post(() -> {
            View view = screen.get();
            if (view != null) Arrows.clearEngine(view);
        });
        WORKER.execute(() -> analyse(fen, screen, withBar));
    }

    private static void analyse(String fen, WeakReference<View> screen, boolean withBar) {
        if (!fen.equals(wanted)) return;
        Context context = Utils.context();
        if (context == null) return;
        if (!ENGINE.ready()) {
            long now = System.currentTimeMillis();
            if (now < failedUntil) return;
            if (!ENGINE.start(context)) {
                failedUntil = System.currentTimeMillis() + FAILED_COOLDOWN_MS;
                if (!startErrorToasted) {
                    startErrorToasted = true;
                    MAIN.post(() -> Utils.toast("Stockfish could not start on this phone"));
                }
                return;
            }
            failedUntil = 0;
        }
        searching = true;
        Engine.Result result;
        try {
            result = ENGINE.analyse(fen, depth(), lines(), partial -> publish(fen, partial, screen, withBar));
        } finally {
            searching = false;
        }
        publish(fen, result, screen, withBar);
        MAIN.removeCallbacks(IDLE);
        MAIN.postDelayed(IDLE, IDLE_MS);
    }

    private static void publish(String fen, Engine.Result result, WeakReference<View> screen, boolean withBar) {
        if (!fen.equals(wanted) || !result.valid()) return;
        int[][] moves = arrows() ? squares(result.moves) : new int[0][];
        float score = withBar && bar() ? result.score : Float.NaN;
        MAIN.post(() -> {
            View view = screen.get();
            if (view != null && fen.equals(wanted)) Arrows.showEngine(view, moves, score, result.mate, result.over);
        });
    }

    /** UCI moves ("e2e4", "e7e8q") as from and to squares (a1 = 0). */
    private static int[][] squares(List<String> moves) {
        int[][] squares = new int[moves.size()][];
        for (int i = 0; i < squares.length; i++) {
            String move = moves.get(i);
            squares[i] = new int[]{
                move.charAt(0) - 'a' + 8 * (move.charAt(1) - '1'),
                move.charAt(2) - 'a' + 8 * (move.charAt(3) - '1'),
            };
        }
        return squares;
    }

    /** True when the FEN's side to move matches the human player's colour in a bot game. */
    private static boolean isBotPlayerTurn(Activity activity, View decor, String fen) {
        int space = fen.indexOf(' ');
        if (space < 0 || space + 1 >= fen.length()) return true;
        char side = fen.charAt(space + 1);
        if (side != 'w' && side != 'b') return true;
        Boolean playerWhite = botPlayerWhite(activity);
        if (playerWhite == null) {
            Boolean flipped = Arrows.boardFlipped(decor);
            if (flipped != null) playerWhite = !flipped;
        }
        if (playerWhite == null) return true;
        return playerWhite == (side == 'w');
    }

    /** Reads the human player's colour from BotGameViewModel's StateFlow state, or null. */
    private static Boolean botPlayerWhite(Activity activity) {
        try {
            if (!botVmLookedUp) {
                botVmLookedUp = true;
                for (Method m : activity.getClass().getMethods()) {
                    if (m.getParameterTypes().length == 0
                        && "com.chess.features.versusbots.game.BotGameViewModel".equals(m.getReturnType().getName())) {
                        botVmGetter = m;
                        break;
                    }
                }
            }
            if (botVmGetter == null) return null;
            Object vm = botVmGetter.invoke(activity);
            if (vm == null) return null;
            for (Class<?> c = vm.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!f.getType().getName().contains("StateFlow")) continue;
                    f.setAccessible(true);
                    Object flow = f.get(vm);
                    if (flow == null) continue;
                    Object state;
                    try {
                        state = flow.getClass().getMethod("getValue").invoke(flow);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (state == null) continue;
                    String stateName = state.getClass().getName();
                    if (!stateName.startsWith("com.chess.features.versusbots.game.")) continue;
                    for (Field sf : state.getClass().getDeclaredFields()) {
                        if (!"com.chess.entities.Color".equals(sf.getType().getName())) continue;
                        sf.setAccessible(true);
                        Object color = sf.get(state);
                        if (color == null) continue;
                        String name = String.valueOf(color);
                        if ("WHITE".equals(name)) return Boolean.TRUE;
                        if ("BLACK".equals(name)) return Boolean.FALSE;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall back to board orientation.
        }
        return null;
    }

    /** The position as a FEN with all six fields, or null. */
    private static String fen(Object position) {
        try {
            if (fenGetter == null) fenGetter = findFenGetter(position.getClass());
            if (fenGetter == null) return null;
            Object value = fenGetter.invoke(position);
            if (!(value instanceof String)) return null;
            String[] fields = ((String) value).trim().split(" +");
            if (fields.length != 6 || fields[0].split("/", -1).length != 8) return null;
            StringBuilder fen = new StringBuilder(fields[0]);
            for (int i = 1; i < fields.length; i++) fen.append(' ').append(fields[i]);
            return fen.toString();
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static Method findFenGetter(Class<?> type) {
        String name = fenMethod();
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Class<?> implemented : c.getInterfaces()) {
                try {
                    Method method = implemented.getMethod(name);
                    if (method.getReturnType() == String.class) return method;
                } catch (NoSuchMethodException ignored) {
                    // Not this interface.
                }
            }
        }
        return null;
    }

    public static int depthIndex() {
        SharedPreferences preferences = Features.preferences();
        int index = preferences == null ? 1 : preferences.getInt(DEPTH, 1);
        return Math.max(0, Math.min(DEPTHS.length - 1, index));
    }

    public static void setDepthIndex(int index) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putInt(DEPTH, index).apply();
        wanted = null;
    }

    private static int depth() {
        return DEPTHS[depthIndex()];
    }

    public static int lines() {
        SharedPreferences preferences = Features.preferences();
        int lines = preferences == null ? 2 : preferences.getInt(LINES, 2);
        return Math.max(1, Math.min(3, lines));
    }

    public static void setLines(int lines) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putInt(LINES, lines).apply();
        wanted = null;
    }

    public static boolean arrows() {
        SharedPreferences preferences = Features.preferences();
        return preferences == null || preferences.getBoolean(ARROWS, true);
    }

    public static void setArrows(boolean on) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putBoolean(ARROWS, on).apply();
        wanted = null;
    }

    public static boolean bar() {
        SharedPreferences preferences = Features.preferences();
        return preferences == null || preferences.getBoolean(BAR, true);
    }

    public static void setBar(boolean on) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putBoolean(BAR, on).apply();
        wanted = null;
    }

    /** Whether Stockfish shows best-move arrows when playing against bots (off by default). */
    public static boolean bots() {
        SharedPreferences preferences = Features.preferences();
        return preferences != null && preferences.getBoolean(BOTS, false);
    }

    public static void setBots(boolean on) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putBoolean(BOTS, on).apply();
        wanted = null;
    }

    public static int arrowColor(int index) {
        int i = Math.max(0, Math.min(2, index));
        SharedPreferences preferences = Features.preferences();
        return preferences == null
            ? DEFAULT_ARROW_COLORS[i]
            : (preferences.getInt(ARROW_COLOR_PREFIX + i, DEFAULT_ARROW_COLORS[i]) | 0xFF000000);
    }

    public static void setArrowColor(int index, int color) {
        int i = Math.max(0, Math.min(2, index));
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) {
            preferences.edit().putInt(ARROW_COLOR_PREFIX + i, color | 0xFF000000).apply();
        }
        Arrows.invalidateAll();
    }

    public static int arrowOpacity(int index) {
        int i = Math.max(0, Math.min(2, index));
        SharedPreferences preferences = Features.preferences();
        int value = preferences == null
            ? DEFAULT_ARROW_OPACITIES[i]
            : preferences.getInt(ARROW_OPACITY_PREFIX + i, DEFAULT_ARROW_OPACITIES[i]);
        return Math.max(MIN_ARROW_OPACITY, Math.min(MAX_ARROW_OPACITY, value));
    }

    public static void setArrowOpacity(int index, int opacity) {
        int i = Math.max(0, Math.min(2, index));
        int clamped = Math.max(MIN_ARROW_OPACITY, Math.min(MAX_ARROW_OPACITY, opacity));
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) {
            preferences.edit().putInt(ARROW_OPACITY_PREFIX + i, clamped).apply();
        }
        Arrows.invalidateAll();
    }

    /** ARGB colour for Stockfish engine line {@code index} (0 = best move). */
    public static int arrowArgb(int index) {
        int rgb = arrowColor(index) & 0x00FFFFFF;
        int alpha = Math.round(255f * arrowOpacity(index) / 100f);
        return (alpha << 24) | rgb;
    }

    /** Resets all Stockfish arrow colors and opacities back to the Chess.com green defaults. */
    public static void resetArrows() {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) {
            SharedPreferences.Editor editor = preferences.edit();
            for (int i = 0; i < 3; i++) {
                editor.putInt(ARROW_COLOR_PREFIX + i, DEFAULT_ARROW_COLORS[i]);
                editor.putInt(ARROW_OPACITY_PREFIX + i, DEFAULT_ARROW_OPACITIES[i]);
            }
            editor.apply();
        }
        Arrows.invalidateAll();
    }

    /** True when all 3 arrow lines still use the Chess.com default colors and opacities. */
    public static boolean isDefaultArrows() {
        for (int i = 0; i < 3; i++) {
            if (arrowColor(i) != DEFAULT_ARROW_COLORS[i] || arrowOpacity(i) != DEFAULT_ARROW_OPACITIES[i]) {
                return false;
            }
        }
        return true;
    }
}
