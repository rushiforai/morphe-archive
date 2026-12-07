/*
 * Derived from hyzor/hyzor-morphe-patches, ImNoammm/Noams-Morphe-Patches, and PrathxmOp/Prathxm-Patches (GPL-3.0).
 * Hardened Fair-Play edition for KazeXor Chess X0R: strictly post-game / archived / standalone analysis ONLY.
 */
package app.zaxor.extension.chess.stockfish;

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

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.arrows.Arrows;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.gamereview.GameReview;
import app.zaxor.extension.chess.x0r.PgnExport;

/**
 * Offline Stockfish 19 post-game analysis.
 * STRICT FAIR-PLAY GUARANTEE: Only activates on finished archived games, Game Explorer,
 * Standalone Analysis, and Game Review. NEVER runs during live, daily, puzzle, bot, or coach games.
 */
public final class Analysis {
    private static final Set<String> SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.explorer.GameExplorerActivity",
        "com.chess.features.live.archive.ArchivedLiveGameActivity",
        "com.chess.features.versusbots.archive.ArchivedBotGameActivityV2"
    ));
    private static final String REVIEW_SCREEN = "com.chess.gamereview.v2.GameReviewActivity";
    private static final Set<String> ARROW_SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.analysis.standalone.StandaloneAnalysisActivity",
        "com.chess.features.analysis.standalonev2.StandaloneAnalysisActivityV2",
        REVIEW_SCREEN
    ));

    public static final int[] DEPTHS = {14, 18, 22};
    public static final String[] DEPTH_NAMES = {"Quick", "Normal", "Deep"};
    public static final int SF_ELO_MAX = 3200;
    public static final int[] SF_ELO_PRESETS = {1400, 1800, 2200, 2600, SF_ELO_MAX};

    private static final String DEPTH = "stockfish_depth";
    private static final String LINES = "stockfish_lines";
    private static final String ARROWS = "stockfish_arrows";
    private static final String BAR = "stockfish_bar";
    private static final String SF_ELO = "stockfish_elo";
    private static final String HIDE_OPPONENT_ARROWS = "stockfish_hide_opponent_arrows";
    private static final String THREAT_ARROW = "stockfish_threat_arrow";
    private static final String MATE_ANNOUNCEMENT = "stockfish_mate_announcement";
    private static final long IDLE_MS = 120_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ChessX0RStockfish");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static final Engine ENGINE = new Engine();
    private static final ApiEngine CLOUD_ENGINE = new ApiEngine();
    private static final Runnable IDLE = () -> WORKER.execute(ENGINE::quit);

    private static volatile String wanted;
    private static WeakReference<View> wantedScreen = new WeakReference<>(null);
    private static volatile boolean searching;
    private static boolean failed;
    private static Method fenGetter;
    private static Field boardStatePositionField;

    private Analysis() {}

    /** Fair-play check (unit tested). */
    public static boolean isFairPlayAllowedScreen(String activityClassName) {
        return activityClassName != null && (SCREENS.contains(activityClassName) || ARROW_SCREENS.contains(activityClassName));
    }

    /** The position's FEN getter (an obfuscated interface method); set by StockfishPatch. */
    private static String fenMethod() {
        return "";
    }

    public static boolean enabled() {
        return Features.stockfishPatched() && Features.isEnabled(Features.STOCKFISH);
    }

    public static boolean cloudEvalEnabled() {
        return Features.cloudEvalPatched() && Features.isEnabled(Features.CLOUD_EVAL);
    }

    /** Legacy ChessBoardView.setPosition(BoardState) entry point. */
    public static void onBoardState(Object boardState) {
        if (boardState == null) return;
        try {
            if (boardStatePositionField == null) {
                Field f = boardState.getClass().getDeclaredField("a");
                f.setAccessible(true);
                boardStatePositionField = f;
            }
            onPosition(boardStatePositionField.get(boardState));
        } catch (Throwable ignored) {}
    }

    /** V2 ChessBoardView.setPosition(Position) entry point. */
    public static void onPosition(Object position) {
        if (position == null) return;
        String fen = fen(position);
        if (fen == null) return;

        // Notify Speech TTS for played moves regardless of Stockfish toggle
        try {
            Speech.onFen(fen);
        } catch (Throwable ignored) {}

        Activity activity = Utils.topActivity();
        if (activity == null) return;
        String name = activity.getClass().getName();

        // Notify post-game FEN export (enforces its own strict post-game allowlist)
        PgnExport.notePositionFen(name, fen);

        if (!enabled() && !cloudEvalEnabled()) return;
        boolean withBar = SCREENS.contains(name);
        if (!withBar && !ARROW_SCREENS.contains(name)) return;

        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return;

        if (name.equals(REVIEW_SCREEN) && GameReview.lichessReview() && GameReview.lichessArrow(fen)) {
            wanted = null;
            if (searching) ENGINE.stopSearch();
            CLOUD_ENGINE.stopSearch();
            MAIN.post(() -> Arrows.clearEngine(decor));
            return;
        }
        if (fen.equals(wanted) && wantedScreen.get() == decor) return;
        WeakReference<View> screen = new WeakReference<>(decor);
        wanted = fen;
        wantedScreen = screen;
        if (searching) ENGINE.stopSearch();
        CLOUD_ENGINE.stopSearch();
        MAIN.removeCallbacks(IDLE);
        MAIN.post(() -> {
            View view = screen.get();
            if (view != null) Arrows.clearEngine(view);
        });
        WORKER.execute(() -> analyse(fen, screen, withBar));
    }

    public static void toggleEverything(Activity activity) {
        if (!Features.stockfishPatched() && !Features.cloudEvalPatched()) return;
        String key = Features.stockfishPatched() ? Features.STOCKFISH : Features.CLOUD_EVAL;
        boolean next = !Features.isRawEnabled(key);
        Features.setEnabled(key, next);
        if (!next && activity != null && activity.getWindow() != null) {
            wanted = null;
            if (searching) ENGINE.stopSearch();
            CLOUD_ENGINE.stopSearch();
            Arrows.clearEngine(activity.getWindow().getDecorView());
        }
        String labelVi = Features.stockfishPatched() ? "Stockfish phân tích" : "Cloud Eval";
        String labelEn = Features.stockfishPatched() ? "Stockfish Analysis" : "Cloud Eval";
        Utils.toast(next
            ? ChessI18n.t(labelVi + ": BẬT (chỉ sau ván)", labelEn + ": ON (Post-Game Only)")
            : ChessI18n.t(labelVi + ": TẮT", labelEn + ": OFF"));
    }

    private static void analyse(String fen, WeakReference<View> screen, boolean withBar) {
        if (!fen.equals(wanted)) return;
        Context context = Utils.context();
        if (context == null) return;
        boolean whiteTurn = isWhiteToMove(fen);
        boolean cloudEnabled = cloudEvalEnabled();
        if (cloudEnabled) {
            try {
                Engine.Result cloud = CLOUD_ENGINE.analyse(fen, depth(), lines(), partial -> publish(fen, partial, screen, withBar, whiteTurn));
                if (cloud != null && cloud.valid()) {
                    publish(fen, cloud, screen, withBar, whiteTurn);
                    return;
                }
            } catch (Throwable ignored) {}
        }
        if (!enabled()) return;
        if (!ENGINE.ready()) {
            if (failed || !ENGINE.start(context)) {
                if (!failed) MAIN.post(() -> Utils.toast(ChessI18n.t(
                    "Không thể khởi chạy Stockfish trên thiết bị này",
                    "Stockfish could not start on this device"
                )));
                failed = true;
                return;
            }
        }
        searching = true;
        Engine.Result result;
        try {
            ENGINE.setElo(elo());
            result = ENGINE.analyse(fen, depth(), lines(), partial -> publish(fen, partial, screen, withBar, whiteTurn));
        } finally {
            searching = false;
        }
        publish(fen, result, screen, withBar, whiteTurn);
        MAIN.removeCallbacks(IDLE);
        MAIN.postDelayed(IDLE, IDLE_MS);
    }

    private static boolean isWhiteToMove(String fen) {
        String[] parts = fen.split(" ");
        return parts.length < 2 || !"b".equals(parts[1]);
    }

    private static void publish(String fen, Engine.Result result, WeakReference<View> screen, boolean withBar, boolean whiteTurn) {
        if (!fen.equals(wanted) || result == null || !result.valid()) return;
        int[][] moves = arrows() ? squares(result.moves) : new int[0][];
        float score = withBar && bar() ? result.score : Float.NaN;
        MAIN.post(() -> {
            View view = screen.get();
            if (view != null && fen.equals(wanted)) {
                Arrows.showEngine(view, moves, score, result.mate, result.over, whiteTurn);
            }
        });
    }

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
        if (name == null || name.isEmpty()) return null;
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Class<?> implemented : c.getInterfaces()) {
                try {
                    Method method = implemented.getMethod(name);
                    if (method.getReturnType() == String.class) return method;
                } catch (NoSuchMethodException ignored) {}
            }
        }
        return null;
    }

    public static int depthIndex() {
        SharedPreferences p = Features.preferences();
        int idx = p == null ? 1 : p.getInt(DEPTH, 1);
        return Math.max(0, Math.min(DEPTHS.length - 1, idx));
    }

    public static void setDepthIndex(int index) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(DEPTH, Math.max(0, Math.min(DEPTHS.length - 1, index))).apply();
    }

    public static int depth() {
        return DEPTHS[depthIndex()];
    }

    public static int lines() {
        SharedPreferences p = Features.preferences();
        int n = p == null ? 1 : p.getInt(LINES, 1);
        return Math.max(1, Math.min(3, n));
    }

    public static void setLines(int count) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(LINES, Math.max(1, Math.min(3, count))).apply();
    }

    public static int elo() {
        SharedPreferences p = Features.preferences();
        return p == null ? SF_ELO_MAX : p.getInt(SF_ELO, SF_ELO_MAX);
    }

    public static void setElo(int elo) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(SF_ELO, Math.max(1320, Math.min(SF_ELO_MAX, elo))).apply();
    }

    public static boolean arrows() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(ARROWS, true);
    }

    public static void setArrows(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(ARROWS, on).apply();
    }

    public static boolean bar() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(BAR, true);
    }

    public static void setBar(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(BAR, on).apply();
    }

    public static boolean hideOpponentArrows() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(HIDE_OPPONENT_ARROWS, false);
    }

    public static void setHideOpponentArrows(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(HIDE_OPPONENT_ARROWS, on).apply();
    }

    public static boolean threatArrow() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(THREAT_ARROW, true);
    }

    public static void setThreatArrow(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(THREAT_ARROW, on).apply();
    }

    public static boolean mateAnnouncement() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(MATE_ANNOUNCEMENT, true);
    }

    public static void setMateAnnouncement(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(MATE_ANNOUNCEMENT, on).apply();
    }
}
