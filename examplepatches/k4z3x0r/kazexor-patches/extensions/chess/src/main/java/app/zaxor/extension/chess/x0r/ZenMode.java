package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Zen / Focus Mode: hides distracting opponent ratings, trophies/leagues, and chat bubbles
 * during live and daily games so players focus solely on the chess position.
 */
public final class ZenMode {
    public static final String PREF_HIDE_RATINGS = "x0r_zen_hide_ratings";
    public static final String PREF_HIDE_CHAT = "x0r_zen_hide_chat";
    public static final String PREF_HIDE_LEAGUE = "x0r_zen_hide_league";

    private static final Set<String> GAME_ACTIVITIES = new HashSet<>(Arrays.asList(
        "com.chess.features.gameplayv6.LiveGameV6Activity",
        "com.chess.realchess.ui.game.RealGameActivity",
        "com.chess.features.daily.DailyGameActivity",
        "com.chess.features.versusbots.game.BotGameActivityV2",
        "com.chess.features.guidedcoachgame.GuidedCoachGameActivity",
        "com.chess.features.connectedboards.ConnectedBoardGameActivity"
    ));

    private ZenMode() {}

    public static boolean enabled() {
        return Features.zenModePatched() && Features.isEnabled(Features.ZEN_MODE);
    }

    public static boolean hideRatings() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(PREF_HIDE_RATINGS, true);
    }

    public static void setHideRatings(boolean v) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIDE_RATINGS, v).apply();
        if (v) Features.setEnabled(Features.ZEN_MODE, true);
        applyToActivity(Utils.topActivity());
    }

    public static boolean hideChat() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(PREF_HIDE_CHAT, true);
    }

    public static void setHideChat(boolean v) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIDE_CHAT, v).apply();
        if (v) Features.setEnabled(Features.ZEN_MODE, true);
        applyToActivity(Utils.topActivity());
    }

    public static boolean hideLeague() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(PREF_HIDE_LEAGUE, true);
    }

    public static void setHideLeague(boolean v) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIDE_LEAGUE, v).apply();
        if (v) Features.setEnabled(Features.ZEN_MODE, true);
        applyToActivity(Utils.topActivity());
    }

    public static boolean isGameScreen(String className) {
        return className != null && GAME_ACTIVITIES.contains(className);
    }

    /** Called by PlayerStatusView bytecode hook and Activity lifecycle to apply/restore Zen visibility. */
    public static void applyToPlayerStatus(View statusView) {
        if (statusView == null || !Features.zenModePatched()) return;
        Activity top = Utils.topActivity();
        boolean active = enabled() && (top == null || isGameScreen(top.getClass().getName()));
        toggleChildById(statusView, "ratingView", active && hideRatings());
        toggleChildById(statusView, "extraDetailsTxt", active && hideRatings());
        toggleChildById(statusView, "chatBubble", active && hideChat());
        toggleChildById(statusView, "leagueView", active && hideLeague());
        toggleChildById(statusView, "leagueIcon", active && hideLeague());
        toggleChildById(statusView, "leagueRank", active && hideLeague());
    }

    /** Filters rating range strings on waiting/matchmaking screen when Zen Mode hides ratings. */
    public static String filterRatingRange(String ratingRange) {
        if (enabled() && hideRatings()) return "";
        return ratingRange;
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || !Features.zenModePatched()) return;
        if (!isGameScreen(activity.getClass().getName())) return;
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return;
        decor.post(() -> walkAndApply(decor));
    }

    private static void walkAndApply(View view) {
        if (view == null) return;
        if ("com.chess.features.playerstatus.views.PlayerStatusView".equals(view.getClass().getName())) {
            applyToPlayerStatus(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                walkAndApply(vg.getChildAt(i));
            }
        }
    }

    private static void toggleChildById(View root, String idName, boolean hide) {
        int id = Utils.resourceId(idName, "id");
        if (id == 0) return;
        View child = root.findViewById(id);
        if (child != null) {
            child.setVisibility(hide ? View.GONE : View.VISIBLE);
        }
    }
}
