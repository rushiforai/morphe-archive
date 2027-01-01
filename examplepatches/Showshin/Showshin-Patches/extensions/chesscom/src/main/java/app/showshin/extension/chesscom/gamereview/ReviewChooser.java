package app.showshin.extension.chesscom.gamereview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.stockfish.BridgeSettings;
import app.showshin.extension.chesscom.stockfish.FishnetSearch;
import app.showshin.extension.chesscom.theme.Accent;

/**
 * Game Review asks who reviews the game: chess.com's servers, Stockfish on the phone, Stockfish on
 * the user's own computer (over the local network, sf-bridge), Lichess, or Chessigma. The app's
 * navigation call is held back while the chooser is open and replayed once a reviewer is picked.
 */
public final class ReviewChooser {
    /**
     * The reviewers on offer: Local Stockfish only when the app was patched with Stockfish analysis
     * (its engine), Stockfish on the computer only with the Game Review on your computer patch.
     */
    private static GameReview.Mode[] modes() {
        return GameReview.enabledModes();
    }

    public static String modeTitle(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return "Chess.com";
            case STOCKFISH: return Strings.t("Phone");
            case LAPTOP: return Strings.t("PC");
            case CHESSIGMA: return "Chessigma";
            case CHESSBIRD: return "ChessBird";
            default: return "Lichess";
        }
    }

    public static String modeBadge(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return "Server";
            case STOCKFISH: return "Stockfish";
            case LAPTOP: return "Stockfish";
            case CHESSIGMA: return "Web";
            case CHESSBIRD: return "Web";
            default: return "Online";
        }
    }

    public static View modeIcon(Context context, GameReview.Mode mode) {
        return buildModeIcon(context, mode, accentColor(mode));
    }

    private static int accentColor(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return 0xFF81B64C;
            case STOCKFISH: return 0xFF56B4E9;
            case LAPTOP: return 0xFFA78BFA;
            case CHESSIGMA: return 0xFFF59E0B;
            case CHESSBIRD: return 0xFF38BDF8;
            default: return 0xFFFFFFFF;
        }
    }

    private static final String PREF_LAST_REVIEWER = "last_reviewer";
    /** Opening a review can take two navigations (a dialog, then the screen); one choice covers both. */
    private static final long CHOICE_MS = 5_000;

    private static boolean replaying;
    private static long chosenAt;

    private ReviewChooser() {}

    private static String lastReviewer() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? "" : prefs.getString(PREF_LAST_REVIEWER, "");
    }

    private static void rememberReviewer(GameReview.Mode mode) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null && mode != null) prefs.edit().putString(PREF_LAST_REVIEWER, mode.name()).apply();
    }

    /**
     * Called first thing by navigate(activity, directions) and show(router, direction,
     * fragmentManager), with their first three registers. True when the call was held back.
     */
    public static boolean intercept(Object first, Object second, Object third) {
        if (replaying || !GameReview.enabled()) return false;
        if (!isReview(second) && !isReview(third)) return false;
        if (System.currentTimeMillis() - chosenAt < CHOICE_MS) return false;
        Activity activity = Utils.topActivity();
        StackTraceElement caller = new Throwable().getStackTrace()[1];
        Method method = callerMethod(caller, first, second, third);
        if (activity == null || method == null) return false;

        GameReview.Mode[] modes = modes();
        if (modes.length == 0) return false;
        if (GameReview.sourceEnabled(GameReview.Mode.STOCKFISH)) {
            FishnetSearch.prewarmLocal(activity);
            OpeningBook.prewarm();
        }
        if (modes.length == 1) {
            dispatch(activity, modes[0], method, first, second, third);
            return true;
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
            .create();
        dialog.setView(buildSheet(activity, modes, picked -> {
            dialog.dismiss();
            dispatch(activity, picked, method, first, second, third);
        }));
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxWidth = Math.min(Utils.dp(348),
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f));
            window.setLayout(maxWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        return true;
    }

    private static void dispatch(Activity activity, GameReview.Mode picked,
                                 Method method, Object first, Object second, Object third) {
        rememberReviewer(picked);
        if (picked == GameReview.Mode.LICHESS) {
            if (GameReview.lichessMethod() == null) {
                GameReview.askLichessMethod(activity, () -> lichess(activity, method, first, second, third));
            } else {
                lichess(activity, method, first, second, third);
            }
        } else if (picked == GameReview.Mode.CHESSIGMA) {
            chessigma(activity, second, third);
        } else if (picked == GameReview.Mode.CHESSBIRD) {
            chessbird(activity, second, third);
        } else if (picked == GameReview.Mode.LAPTOP && !BridgeSettings.configured()) {
            askComputer(activity);
        } else {
            review(picked, method, first, second, third);
        }
    }

    private interface OnPick {
        void onPick(GameReview.Mode mode);
    }

    private static View buildSheet(Context context, GameReview.Mode[] modes, OnPick onPick) {
        String last = lastReviewer();
        int accent = Accent.current();

        LinearLayout sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(UiKit.rounded(context, UiKit.surface(), 18, UiKit.line()));
        sheet.setClipToOutline(true);
        sheet.setPadding(Utils.dp(14), Utils.dp(16), Utils.dp(14), Utils.dp(14));

        TextView header = new TextView(context);
        header.setText(Strings.t("Game Review"));
        header.setTextColor(UiKit.TEXT);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setGravity(Gravity.CENTER);
        header.setPadding(Utils.dp(4), 0, Utils.dp(4), Utils.dp(13));
        sheet.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 5 modes -> 3 on top, 2 on bottom; 4 modes -> 2 + 2; <=3 -> single row.
        int topCount = modes.length == 4 ? 2 : Math.min(3, modes.length);
        sheet.addView(buildTileRow(context, modes, 0, topCount, last, accent, onPick));
        if (modes.length > topCount) {
            LinearLayout bottom = buildTileRow(context, modes, topCount, modes.length, last, accent, onPick);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.topMargin = Utils.dp(10);
            sheet.addView(bottom, bp);
        }
        return sheet;
    }

    private static LinearLayout buildTileRow(Context context, GameReview.Mode[] modes,
                                             int start, int end, String last, int accent, OnPick onPick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int gap = Utils.dp(10);
        for (int i = start; i < end; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > start) lp.setMarginStart(gap);
            row.addView(buildTile(context, modes[i], modes[i].name().equals(last), accent, onPick), lp);
        }
        return row;
    }

    private static View buildTile(Context context, GameReview.Mode mode, boolean isLast, int accent, OnPick onPick) {
        int color = accentColor(mode);
        FrameLayout card = new FrameLayout(context);
        card.setBackground(UiKit.ripple(context, UiKit.elevated(), 14, 0));

        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(Utils.dp(8), Utils.dp(12), Utils.dp(8), Utils.dp(11));

        View icon = buildModeIcon(context, mode, color);
        tile.addView(icon, new LinearLayout.LayoutParams(Utils.dp(30), Utils.dp(30)));

        TextView name = new TextView(context);
        name.setText(modeTitle(mode));
        name.setTextColor(UiKit.TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        np.topMargin = Utils.dp(8);
        tile.addView(name, np);

        TextView sub = new TextView(context);
        sub.setText(modeBadge(mode));
        sub.setTextColor(UiKit.MUTED);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        sub.setGravity(Gravity.CENTER);
        sub.setSingleLine(true);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = Utils.dp(1);
        tile.addView(sub, sp);

        card.addView(tile, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (isLast) {
            View dot = new View(context);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(accent | 0xFF000000);
            dot.setBackground(shape);
            FrameLayout.LayoutParams dpParams = new FrameLayout.LayoutParams(Utils.dp(5), Utils.dp(5),
                Gravity.TOP | Gravity.END);
            dpParams.setMargins(0, Utils.dp(7), Utils.dp(7), 0);
            card.addView(dot, dpParams);
        }

        card.setOnClickListener(v -> onPick.onPick(mode));
        return card;
    }

    private static String logoResource(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return "morphe_logo_chesscom";
            case LICHESS: return "morphe_logo_lichess";
            case CHESSIGMA: return "morphe_logo_chessigma";
            case CHESSBIRD: return "morphe_logo_chessbird";
            default: return null;
        }
    }

    /** Uses official brand logo PNGs for Chess.com/Lichess/Chessigma, vector icons for Phone/PC. */
    private static View buildModeIcon(Context context, GameReview.Mode mode, int color) {
        String resName = logoResource(mode);
        if (resName != null) {
            int id = Utils.resourceId(resName, "drawable");
            if (id != 0) {
                try {
                    Drawable drawable = context.getDrawable(id);
                    if (drawable != null) {
                        ImageView image = new ImageView(context);
                        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        image.setImageDrawable(drawable);
                        return image;
                    }
                } catch (Throwable ignored) {
                    // Falls back to vector icon (e.g. root mount without patched resources).
                }
            }
        }
        return new ModeIconView(context, mode, color);
    }

    /** Crisp vector-drawn icon badge (used for Phone/PC and as root-mount fallback). */
    private static final class ModeIconView extends View {
        private final GameReview.Mode mode;
        private final int color;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        ModeIconView(Context context, GameReview.Mode mode, int color) {
            super(context);
            this.mode = mode;
            this.color = color;
            fill.setStyle(Paint.Style.FILL);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float s = Math.min(w, h);
            fill.setColor(color);
            stroke.setColor(color);
            stroke.setStrokeWidth(s * 0.08f);
            path.reset();

            switch (mode) {
                case CHESSCOM: {
                    // Classic Chess.com pawn silhouette
                    canvas.drawCircle(w * 0.50f, h * 0.30f, s * 0.125f, fill);
                    rect.set(w * 0.35f, h * 0.43f, w * 0.65f, h * 0.49f);
                    canvas.drawRoundRect(rect, s * 0.03f, s * 0.03f, fill);
                    path.moveTo(w * 0.41f, h * 0.49f);
                    path.lineTo(w * 0.59f, h * 0.49f);
                    path.lineTo(w * 0.66f, h * 0.72f);
                    path.lineTo(w * 0.34f, h * 0.72f);
                    path.close();
                    canvas.drawPath(path, fill);
                    rect.set(w * 0.27f, h * 0.72f, w * 0.73f, h * 0.80f);
                    canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, fill);
                    break;
                }
                case STOCKFISH: {
                    // Smartphone outline
                    rect.set(w * 0.33f, h * 0.20f, w * 0.67f, h * 0.80f);
                    canvas.drawRoundRect(rect, s * 0.07f, s * 0.07f, stroke);
                    canvas.drawLine(w * 0.45f, h * 0.71f, w * 0.55f, h * 0.71f, stroke);
                    break;
                }
                case LAPTOP: {
                    // Computer / monitor outline
                    rect.set(w * 0.21f, h * 0.24f, w * 0.79f, h * 0.63f);
                    canvas.drawRoundRect(rect, s * 0.06f, s * 0.06f, stroke);
                    canvas.drawLine(w * 0.50f, h * 0.63f, w * 0.50f, h * 0.76f, stroke);
                    canvas.drawLine(w * 0.34f, h * 0.76f, w * 0.66f, h * 0.76f, stroke);
                    break;
                }
                case CHESSIGMA: {
                    // Bold Sigma (Σ) mark
                    path.moveTo(w * 0.68f, h * 0.27f);
                    path.lineTo(w * 0.32f, h * 0.27f);
                    path.lineTo(w * 0.54f, h * 0.50f);
                    path.lineTo(w * 0.32f, h * 0.73f);
                    path.lineTo(w * 0.68f, h * 0.73f);
                    stroke.setStrokeWidth(s * 0.085f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case CHESSBIRD: {
                    // Minimal bird silhouette fallback for root-mount without patched resources
                    path.moveTo(w * 0.22f, h * 0.62f);
                    path.quadTo(w * 0.42f, h * 0.22f, w * 0.72f, h * 0.32f);
                    path.lineTo(w * 0.82f, h * 0.36f);
                    path.lineTo(w * 0.70f, h * 0.44f);
                    path.quadTo(w * 0.62f, h * 0.74f, w * 0.22f, h * 0.62f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;
                }
                default: {
                    // Lichess-style minimal knight silhouette
                    path.moveTo(w * 0.31f, h * 0.76f);
                    path.lineTo(w * 0.69f, h * 0.76f);
                    path.lineTo(w * 0.65f, h * 0.54f);
                    path.quadTo(w * 0.67f, h * 0.30f, w * 0.46f, h * 0.22f);
                    path.lineTo(w * 0.42f, h * 0.30f);
                    path.lineTo(w * 0.28f, h * 0.44f);
                    path.lineTo(w * 0.34f, h * 0.51f);
                    path.lineTo(w * 0.47f, h * 0.46f);
                    path.quadTo(w * 0.44f, h * 0.59f, w * 0.31f, h * 0.76f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;
                }
            }
        }
    }

    private static void review(GameReview.Mode mode, Method method, Object first, Object second, Object third) {
        GameReview.setMode(mode);
        chosenAt = System.currentTimeMillis();
        replay(method, first, second, third);
    }

    /**
     * Stockfish on the computer needs the computer: without an address and a token there is nothing to
     * connect to, so the chooser sends the user to where both are set instead of reviewing nothing.
     */
    private static void askComputer(Activity activity) {
        TextView msg = UiKit.text(activity,
            Strings.t("Set your computer's address and token in More → Showshin's Patches → Game Review on your computer, then pick it again."),
            13.5f, UiKit.MUTED);
        UiKit.showDialog(activity, Strings.t("Game Review on your computer"), null, msg,
            Strings.t("OK"), null, null, null, Accent.current());
    }

    /** Lichess's servers review it in chess.com's screen, or it opens on Lichess's analysis board. */
    private static void lichess(Activity activity, Method method, Object first, Object second, Object third) {
        if (GameReview.LICHESS_SERVERS.equals(GameReview.lichessMethod())) {
            review(GameReview.Mode.LICHESS, method, first, second, third);
            return;
        }
        String pgn = pgn(isReview(second) ? second : third);
        if (pgn == null) {
            Utils.toast(Strings.t("Couldn't read this game"));
            return;
        }
        LichessActivity.open(activity, pgn);
    }

    /** Submits the game to Chessigma and opens its review page in an in-app WebView. */
    private static void chessigma(Activity activity, Object second, Object third) {
        String pgn = pgn(isReview(second) ? second : third);
        if (pgn == null) {
            Utils.toast(Strings.t("Couldn't read this game"));
            return;
        }
        ChessigmaActivity.open(activity, pgn);
    }

    /** Opens the game directly in ChessBird's in-app WebView and starts review automatically. */
    private static void chessbird(Activity activity, Object second, Object third) {
        String pgn = pgn(isReview(second) ? second : third);
        if (pgn == null) {
            Utils.toast(Strings.t("Couldn't read this game"));
            return;
        }
        ChessBirdActivity.open(activity, pgn);
    }

    /** The game's PGN from the review direction, with clock times when chess.com has them. */
    private static String pgn(Object direction) {
        Object config = fieldOfType(direction, "com.chess.entities.ComputerAnalysisConfiguration");
        if (config == null) return null;
        Object withClock = field(config, "pgnWithClock");
        if (withClock instanceof String && !((String) withClock).trim().isEmpty()) return (String) withClock;
        Object plain = field(config, "pgn");
        return plain instanceof String && !((String) plain).trim().isEmpty() ? (String) plain : null;
    }

    private static Object fieldOfType(Object owner, String typeName) {
        if (owner == null) return null;
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().getName().equals(typeName)) continue;
                try {
                    field.setAccessible(true);
                    return field.get(owner);
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object field(Object owner, String name) {
        try {
            Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isReview(Object direction) {
        return direction != null && String.valueOf(direction).startsWith("GameReview(");
    }

    /** The hooked method itself: navigate is an instance method, show a static one. */
    private static Method callerMethod(StackTraceElement caller, Object first, Object second, Object third) {
        try {
            Class<?> owner = Class.forName(caller.getClassName(), false, ReviewChooser.class.getClassLoader());
            for (Method method : owner.getDeclaredMethods()) {
                if (!method.getName().equals(caller.getMethodName())) continue;
                boolean isStatic = Modifier.isStatic(method.getModifiers());
                Object[] args = isStatic ? new Object[]{first, second, third} : new Object[]{second, third};
                if (accepts(method.getParameterTypes(), args)) {
                    method.setAccessible(true);
                    return method;
                }
            }
        } catch (Throwable throwable) {
            Utils.logError("Review chooser: navigation not found", throwable);
        }
        return null;
    }

    private static boolean accepts(Class<?>[] types, Object[] args) {
        if (types.length != args.length) return false;
        for (int i = 0; i < types.length; i++) {
            if (types[i].isPrimitive() || (args[i] != null && !types[i].isInstance(args[i]))) return false;
        }
        return true;
    }

    private static void replay(Method method, Object first, Object second, Object third) {
        replaying = true;
        try {
            if (Modifier.isStatic(method.getModifiers())) method.invoke(null, first, second, third);
            else method.invoke(first, second, third);
        } catch (Throwable throwable) {
            Utils.logError("Review chooser: replay failed", throwable);
        } finally {
            replaying = false;
        }
    }
}
