package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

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
    public static final String PREF_HIDE_CLOCKS = "x0r_zen_hide_clocks";
    public static final String PREF_HIDE_IDENTITY = "x0r_zen_hide_identity";

    private static final Set<String> GAME_ACTIVITIES = new HashSet<>(Arrays.asList(
        "com.chess.features.gameplayv6.LiveGameV6Activity",
        "com.chess.realchess.ui.game.RealGameActivity",
        "com.chess.features.daily.DailyGameActivity",
        "com.chess.features.versusbots.game.BotGameActivityV2",
        "com.chess.features.guidedcoachgame.GuidedCoachGameActivity",
        "com.chess.features.connectedboards.ConnectedBoardGameActivity"
    ));

    private static final WeakHashMap<View, Integer> SAVED_VISIBILITY = new WeakHashMap<>();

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

    public static boolean hideClocks() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(PREF_HIDE_CLOCKS, false);
    }

    public static void setHideClocks(boolean v) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIDE_CLOCKS, v).apply();
        if (v) Features.setEnabled(Features.ZEN_MODE, true);
        applyToActivity(Utils.topActivity());
    }

    public static boolean hideIdentity() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(PREF_HIDE_IDENTITY, false);
    }

    public static void setHideIdentity(boolean v) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIDE_IDENTITY, v).apply();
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
        applyZenVisibility(statusView, "ratingView", active && hideRatings(), View.GONE);
        applyZenVisibility(statusView, "extraDetailsTxt", active && hideRatings(), View.GONE);
        applyZenVisibility(statusView, "chatBubble", active && hideChat(), View.GONE);
        applyZenVisibility(statusView, "leagueView", active && hideLeague(), View.GONE);
        applyZenVisibility(statusView, "leagueIcon", active && hideLeague(), View.GONE);
        applyZenVisibility(statusView, "leagueRank", active && hideLeague(), View.GONE);
        // Use View.INVISIBLE for clock & identity anchors so ConstraintLayout chains stay aligned,
        // and NEVER force normally-hidden views (tournamentScore, warningTimer, etc.) to VISIBLE.
        applyZenVisibility(statusView, "timeView", active && hideClocks(), View.INVISIBLE);
        applyZenVisibility(statusView, "warningTimer", active && hideClocks(), View.INVISIBLE);
        applyZenVisibility(statusView, "avatarLayout", active && hideIdentity(), View.INVISIBLE);
        applyZenVisibility(statusView, "userData", active && hideIdentity(), View.INVISIBLE);
        applyZenVisibility(statusView, "userStatsLayout", active && hideIdentity(), View.INVISIBLE);
        applyZenVisibility(statusView, "tournamentScore", active && hideIdentity(), View.INVISIBLE);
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

    private static void applyZenVisibility(View root, String idName, boolean hide, int hiddenVis) {
        int id = Utils.resourceId(idName, "id");
        if (id == 0) return;
        View child = root.findViewById(id);
        if (child == null) return;
        if (hide) {
            int cur = child.getVisibility();
            if (cur == View.VISIBLE) {
                SAVED_VISIBILITY.put(child, View.VISIBLE);
                child.setVisibility(hiddenVis);
            } else if (cur == View.GONE && hiddenVis == View.INVISIBLE) {
                // Do not reveal or alter a view Chess.com intentionally left GONE.
                SAVED_VISIBILITY.remove(child);
            }
        } else {
            Integer saved = SAVED_VISIBILITY.remove(child);
            if (saved != null && child.getVisibility() == hiddenVis) {
                child.setVisibility(saved);
            }
        }
    }
}
