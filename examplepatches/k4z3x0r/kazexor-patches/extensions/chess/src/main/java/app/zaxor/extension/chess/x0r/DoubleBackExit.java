package app.zaxor.extension.chess.x0r;

import android.app.Activity;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Requires pressing Back twice within 2 seconds on guarded screens (Home / active game boards)
 * so an accidental edge-swipe never kicks the player out mid-game.
 */
public final class DoubleBackExit {
    private static final long WINDOW_MS = 2000L;
    private static final Object LOCK = new Object();
    private static long lastBackMs = 0L;
    private static String lastActivityName = "";

    private DoubleBackExit() {}

    public static boolean enabled() {
        return Features.doubleBackExitPatched() && Features.isEnabled(Features.DOUBLE_BACK_EXIT);
    }

    private static final java.util.Set<String> IMMEDIATE_GUARDED_SCREENS = new java.util.HashSet<>(java.util.Arrays.asList(
        "com.chess.features.gameplayv6.LiveGameV6Activity",
        "com.chess.realchess.ui.game.RealGameActivity",
        "com.chess.features.daily.DailyGameActivity",
        "com.chess.features.versusbots.game.BotGameActivityV2",
        "com.chess.features.connectedboards.ConnectedBoardGameActivity"
    ));

    private static final java.util.Set<String> FALLBACK_GUARDED_SCREENS = new java.util.HashSet<>(java.util.Arrays.asList(
        "com.chess.home.HomeActivity"
    ));

    public static boolean isImmediateGuardedScreen(String className) {
        return className != null && IMMEDIATE_GUARDED_SCREENS.contains(className);
    }

    public static boolean isFallbackGuardedScreen(String className) {
        return className != null && FALLBACK_GUARDED_SCREENS.contains(className);
    }

    /** Called by unified NavigationEventInput dispatch — intercepts live/daily matches across Android 9–16. */
    public static boolean shouldInterceptImmediate(Activity activity) {
        if (activity == null || !enabled()) return false;
        String cls = activity.getClass().getName();
        if (!isImmediateGuardedScreen(cls)) return false;
        return shouldInterceptAt(cls, android.os.SystemClock.elapsedRealtime(), true);
    }

    /** Called by ComponentActivity's fallback super.onBackPressed() lambda — intercepts Home only at root tab. */
    public static boolean shouldInterceptFallback(Activity activity) {
        if (activity == null || !enabled()) return false;
        String cls = activity.getClass().getName();
        if (!isFallbackGuardedScreen(cls)) return false;
        return shouldInterceptAt(cls, android.os.SystemClock.elapsedRealtime(), true);
    }

    /** Deterministic thread-safe testable state machine. */
    public static boolean shouldInterceptAt(String screenName, long nowMs, boolean showToast) {
        if (screenName == null) return false;
        synchronized (LOCK) {
            long elapsed = nowMs - lastBackMs;
            if (lastBackMs > 0L && screenName.equals(lastActivityName) && elapsed >= 0L && elapsed <= WINDOW_MS) {
                reset();
                return false;
            }
            lastActivityName = screenName;
            lastBackMs = Math.max(1L, nowMs);
        }
        if (showToast) {
            Utils.toast(ChessI18n.t("Nhấn Quay lại lần nữa để thoát", "Press Back again to leave"));
        }
        return true;
    }

    public static void reset() {
        synchronized (LOCK) {
            lastBackMs = 0L;
            lastActivityName = "";
        }
    }
}
