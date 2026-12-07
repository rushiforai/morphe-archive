package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.theme.Accent;

/**
 * Post-game FEN copy & Open-in-Lichess-Analysis pill.
 * STRICT FAIR-PLAY ALLOWLIST: ONLY activates on finished/archived/standalone-analysis/review screens.
 * NEVER attaches on live games, daily games, puzzles, or in-progress bot/coach games.
 */
public final class PgnExport {
    private static final Set<String> ALLOWED_POST_GAME_SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.explorer.GameExplorerActivity",
        "com.chess.features.live.archive.ArchivedLiveGameActivity",
        "com.chess.features.versusbots.archive.ArchivedBotGameActivityV2",
        "com.chess.features.analysis.standalone.StandaloneAnalysisActivity",
        "com.chess.features.analysis.standalonev2.StandaloneAnalysisActivityV2",
        "com.chess.gamereview.v2.GameReviewActivity"
    ));

    private static final WeakHashMap<Activity, View> PILLS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, String> ACTIVITY_FENS = new WeakHashMap<>();
    private static volatile String lastAllowedFen = null;

    private PgnExport() {}

    public static boolean enabled() {
        return Features.pgnExportPatched() && Features.isEnabled(Features.PGN_EXPORT);
    }

    public static boolean isAllowedPostGameScreen(String activityClassName) {
        return activityClassName != null && ALLOWED_POST_GAME_SCREENS.contains(activityClassName);
    }

    public static void notePositionFen(String activityClassName, String fen) {
        if (!isAllowedPostGameScreen(activityClassName)) return;
        if (fen != null && fen.split(" ").length >= 4) {
            String trimmed = fen.trim();
            lastAllowedFen = trimmed;
            Activity top = Utils.topActivity();
            if (top != null && activityClassName.equals(top.getClass().getName())) {
                ACTIVITY_FENS.put(top, trimmed);
            }
        }
    }

    public static String lichessAnalysisUrl(String fen) {
        if (fen == null || fen.trim().isEmpty()) return "https://lichess.org/analysis";
        return "https://lichess.org/analysis/" + fen.trim().replace(' ', '_');
    }

    public static void clearLastFen() {
        lastAllowedFen = null;
        ACTIVITY_FENS.clear();
    }

    public static String lastFen() {
        return lastAllowedFen;
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !Features.pgnExportPatched()) return;
        if (!enabled() || !isAllowedPostGameScreen(activity.getClass().getName())) {
            clearLastFen();
            detach(activity);
            return;
        }
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        if (PILLS.containsKey(activity)) return;

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Utils.dp(10);
        int padV = Utils.dp(5);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD91A1C1E);
        bg.setCornerRadius(Utils.dp(18));
        bg.setStroke(Utils.dp(1), (Accent.current() & 0x00FFFFFF) | 0x88000000);
        pill.setBackground(bg);
        pill.setElevation(Utils.dp(6));

        TextView copyBtn = makeChip(activity, "FEN", v -> copyCurrentFen(activity));
        TextView sep = new TextView(activity);
        sep.setText(" · ");
        sep.setTextColor(0x88FFFFFF);
        sep.setTextSize(12f);
        TextView lichessBtn = makeChip(activity, "Lichess ↗", v -> openInLichess(activity));

        pill.addView(copyBtn);
        pill.addView(sep);
        pill.addView(lichessBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END
        );
        lp.topMargin = Utils.dp(46);
        lp.rightMargin = Utils.dp(12);
        ((ViewGroup) decor).addView(pill, lp);
        PILLS.put(activity, pill);
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        String removedFen = ACTIVITY_FENS.remove(activity);
        if (removedFen != null && removedFen.equals(lastAllowedFen)) {
            lastAllowedFen = null;
        }
        View pill = PILLS.remove(activity);
        if (pill != null) {
            if (pill.getParent() instanceof ViewGroup) {
                ((ViewGroup) pill.getParent()).removeView(pill);
            }
        }
    }

    private static String fenForContext(Context ctx) {
        if (ctx instanceof Activity) {
            Activity act = (Activity) ctx;
            if (!isAllowedPostGameScreen(act.getClass().getName())) return null;
            String scoped = ACTIVITY_FENS.get(act);
            if (scoped != null && !scoped.isEmpty()) return scoped;
        }
        return lastAllowedFen;
    }

    public static void copyCurrentFen(Context ctx) {
        if (ctx == null) return;
        String fen = fenForContext(ctx);
        if (fen == null || fen.isEmpty()) {
            Utils.toast(ChessI18n.t("Chưa có thế cờ để sao chép FEN", "No finished-game position loaded yet"));
            return;
        }
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess FEN", fen));
            Utils.toast(ChessI18n.t("Đã sao chép FEN!", "FEN copied to clipboard!"));
        }
    }

    public static void openInLichess(Context ctx) {
        if (ctx == null) return;
        String url = lichessAnalysisUrl(fenForContext(ctx));
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable t) {
            Utils.toast(ChessI18n.t("Không thể mở trình duyệt", "Could not open browser"));
        }
    }

    private static TextView makeChip(Context ctx, String label, View.OnClickListener listener) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(12f);
        tv.setPadding(Utils.dp(4), Utils.dp(2), Utils.dp(4), Utils.dp(2));
        tv.setOnClickListener(listener);
        return tv;
    }
}
