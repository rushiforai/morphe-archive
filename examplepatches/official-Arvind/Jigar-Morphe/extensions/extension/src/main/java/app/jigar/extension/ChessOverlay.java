/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.linkedin.extension.IconDrawable;
import app.linkedin.extension.SettingsActivity;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

/**
 * Minimal, native-styled Stockfish HUD and inbuilt "Jigar Morphe" Settings row for Chess.com.
 * Uses the repository's Jigar Morphe puzzle glyph (IconDrawable.EXTENSION) and Chess.com's exact palette.
 */
public final class ChessOverlay {
    private static final String TAG_ROOT = "jigar_chess_hud_root";
    private static final String TAG_SETTINGS_ROW = "jigar_chess_settings_row";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int[] PV_CLASSIC = {0xFF81B64C, 0xFF5DA9E9, 0xFFF2B84B, 0xFFA78BFA, 0xFFE07A5F};
    private static final int[] PV_OBSIDIAN = {0xFF2DBCB1, 0xFF38BDF8, 0xFFFBBF24, 0xFFA78BFA, 0xFFFB7185};
    private static final int THREAT_COLOR = 0xFFE85D5D;

    private static final class Palette {
        final int bg, card, chip, stroke, accent, accentText, text, sub, danger;
        final int[] pv;
        Palette(int bg, int card, int chip, int stroke, int accent, int accentText, int text, int sub, int danger, int[] pv) {
            this.bg = bg; this.card = card; this.chip = chip; this.stroke = stroke;
            this.accent = accent; this.accentText = accentText; this.text = text; this.sub = sub;
            this.danger = danger; this.pv = pv;
        }
    }

    private static Palette palette(Context c) {
        String t = ChessPrefs.theme(c);
        if ("amoled".equals(t)) {
            return new Palette(0xFF000000, 0xFF121212, 0xFF1E1E1E, 0xFF2A2A2A, 0xFF81B64C, 0xFF14210A,
                    0xFFF4F2EF, 0xFF9A9895, 0xFFE85D5D, PV_CLASSIC);
        } else if ("obsidian".equals(t)) {
            return new Palette(0xFF11161C, 0xFF1A222B, 0xFF24303C, 0xFF31404F, JigarArt.ACCENT, 0xFF05201E,
                    0xFFF1F5F9, 0xFF94A3B8, 0xFFFF5C72, PV_OBSIDIAN);
        }
        // Default: exact Chess.com dark warm charcoal + signature green
        return new Palette(0xFF262421, 0xFF312E2B, 0xFF3C3834, 0xFF48443F, 0xFF81B64C, 0xFF14210A,
                0xFFF4F2EF, 0xFFABA8A4, 0xFFE85D5D, PV_CLASSIC);
    }

    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static WeakReference<View> currentBoardView = new WeakReference<>(null);
    private static ChessUciEngine engine;
    private static String lastFen = "";
    private static boolean boardFlipped = false;
    private static boolean paused = false;
    private static ChessUciEngine.AnalysisSnapshot lastSnapshot;
    private static String lastStatus = "Ready";
    private static String gameStartFen = "";
    private static final java.util.List<String> gameMoves = new java.util.ArrayList<>();
    private static String lastOpening = "";
    private static Integer prevWhiteCp = null;
    private static String prevBestUci = null;
    private static boolean prevWhiteToMove = true;
    private static String lastPlayedUci = null;
    private static ChessMoveMeta.MoveBadge lastBadge = null;

    private static FrameLayout overlayRoot;
    private static ArrowView arrowView;
    private static EvalBarView evalBarView;
    private static HudCardView hudCard;
    private static ViewTreeObserver.OnGlobalLayoutListener layoutListener;

    private ChessOverlay() {}

    // -------------------------------------------------------------------------
    // Hooks
    // -------------------------------------------------------------------------

    public static void ensureWarm(final Activity activity) {
        if (activity != null) ensureEngine(activity);
    }

    public static void attachActivity(final Activity activity) {
        if (activity == null) return;
        MAIN.post(new Runnable() {
            @Override public void run() {
                try {
                    currentActivity = new WeakReference<>(activity);
                    applyScreenAwake(activity);
                    ensureEngine(activity);
                    installViewsIfNeeded(activity);
                    refreshVisibility();
                    if (!lastFen.isEmpty() && !paused && ChessPrefs.enabled(activity)) engine.analyze(lastFen);
                } catch (Throwable error) {
                    JigarLog.note("chess hud: attach failed: " + error);
                }
            }
        });
    }

    public static void detachActivity(final Activity activity) {
        MAIN.post(new Runnable() {
            @Override public void run() {
                if (currentActivity.get() == activity) {
                    if (engine != null) engine.stop();
                    removeLayoutListener();
                    overlayRoot = null; arrowView = null; evalBarView = null; hudCard = null;
                }
            }
        });
    }

    /**
     * Adds a flat, inbuilt "Jigar Morphe" row inside Chess.com Settings — styled like Google Photos'
     * account-menu row: repo puzzle piece glyph on the left, clean title, subtle chevron, zero card bloat.
     */
    public static void injectSettingsRow(final View fragmentRoot) {
        if (!(fragmentRoot instanceof ViewGroup)) return;
        MAIN.post(new Runnable() {
            @Override public void run() {
                try {
                    if (fragmentRoot.findViewWithTag(TAG_SETTINGS_ROW) != null) return;
                    final Context c = fragmentRoot.getContext();
                    Palette pal = palette(c);

                    LinearLayout row = new LinearLayout(c);
                    row.setTag(TAG_SETTINGS_ROW);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
                    row.setBackgroundColor(pal.bg);

                    TypedValue out = new TypedValue();
                    if (c.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true)) {
                        row.setForeground(c.getDrawable(out.resourceId));
                    }

                    ImageView glyph = new ImageView(c);
                    glyph.setImageDrawable(new IconDrawable(IconDrawable.EXTENSION, JigarArt.ACCENT));
                    LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(c, 22), dp(c, 22));
                    glp.rightMargin = dp(c, 16);
                    row.addView(glyph, glp);

                    TextView title = new TextView(c);
                    title.setText("Jigar Morphe");
                    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    title.setTextColor(pal.text);
                    row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    TextView chev = new TextView(c);
                    chev.setText("›");
                    chev.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                    chev.setTextColor(pal.sub);
                    row.addView(chev);

                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            Activity host = activityOf(c);
                            if (host == null) return;
                            try {
                                host.startActivity(new Intent(host, MenuActivity.class));
                            } catch (android.content.ActivityNotFoundException e) {
                                SettingsActivity.showAsDialog(host);
                            } catch (Throwable err) {
                                JigarLog.note("chess: could not open Jigar menu: " + err);
                            }
                        }
                    });

                    ViewGroup wrapper = new LinearLayout(c);
                    ((LinearLayout) wrapper).setOrientation(LinearLayout.VERTICAL);
                    wrapper.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    View divider = new View(c);
                    divider.setBackgroundColor(pal.stroke);
                    wrapper.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

                    ViewGroup target = findBestContainer((ViewGroup) fragmentRoot);
                    if (target instanceof LinearLayout) {
                        target.addView(wrapper, 0, new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    } else if (target instanceof FrameLayout) {
                        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        flp.gravity = Gravity.TOP;
                        target.addView(wrapper, flp);
                    } else {
                        ((ViewGroup) fragmentRoot).addView(wrapper);
                    }
                } catch (Throwable error) {
                    JigarLog.note("chess: settings row failed: " + error);
                }
            }
        });
    }

    private static ViewGroup findBestContainer(ViewGroup root) {
        if (root instanceof LinearLayout && ((LinearLayout) root).getOrientation() == LinearLayout.VERTICAL) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof ScrollView && ((ScrollView) child).getChildCount() > 0) {
                View inner = ((ScrollView) child).getChildAt(0);
                if (inner instanceof ViewGroup) return (ViewGroup) inner;
            }
        }
        return root;
    }

    public static void onBoardPositionV2(final View boardView, final Object positionObj) {
        if (boardView == null || positionObj == null) return;
        final String fen = extractFen(positionObj);
        if (fen != null && !fen.isEmpty()) dispatchPosition(boardView, fen);
    }

    public static void onBoardPositionV1(final View boardView, final Object wrapperObj) {
        if (boardView == null || wrapperObj == null) return;
        try {
            Object pos = null;
            try {
                Field f = wrapperObj.getClass().getDeclaredField("a");
                f.setAccessible(true);
                pos = f.get(wrapperObj);
            } catch (Throwable ignored) {}
            final String fen = extractFen(pos != null ? pos : wrapperObj);
            if (fen != null && !fen.isEmpty()) dispatchPosition(boardView, fen);
        } catch (Throwable ignored) {}
    }

    public static void onBoardFlipped(final View boardView, final boolean flipped) {
        MAIN.post(new Runnable() {
            @Override public void run() {
                boolean changed = (boardFlipped != flipped);
                boardFlipped = flipped;
                currentBoardView = new WeakReference<>(boardView);
                syncOverlayBounds();
                if (arrowView != null) arrowView.invalidate();
                if (changed && !lastFen.isEmpty()) {
                    Activity act = currentActivity.get();
                    if (act != null && ChessPrefs.onlyMyTurn(act)) {
                        maybeAnalyzeCurrent(act, lastFen);
                    }
                }
            }
        });
    }

    public static void copyCurrentFen(Context c) {
        if (lastFen == null || lastFen.isEmpty()) {
            Toast.makeText(c, "No active board position yet", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess FEN", lastFen));
            Toast.makeText(c, "FEN copied", Toast.LENGTH_SHORT).show();
        }
    }

    public static void copyCurrentPgn(Context c) {
        if (gameStartFen == null || gameStartFen.isEmpty()) {
            copyCurrentFen(c);
            return;
        }
        String pgn = ChessMoveMeta.buildPgn(gameStartFen, gameMoves, lastOpening);
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess PGN", pgn));
            Toast.makeText(c, "PGN copied (" + gameMoves.size() + " plies)", Toast.LENGTH_SHORT).show();
        }
    }

    private static String extractFen(Object pos) {
        try {
            Method m = pos.getClass().getMethod("p");
            Object res = m.invoke(pos);
            if (res instanceof String && ((String) res).contains("/")) return (String) res;
        } catch (Throwable ignored) {}
        return null;
    }

    private static void dispatchPosition(final View boardView, final String fen) {
        MAIN.post(new Runnable() {
            @Override public void run() {
                try {
                    currentBoardView = new WeakReference<>(boardView);
                    Activity act = activityOf(boardView.getContext());
                    if (act == null) act = currentActivity.get();
                    if (act == null || act.isFinishing()) return;

                    currentActivity = new WeakReference<>(act);
                    applyScreenAwake(act);
                    ensureEngine(act);
                    installViewsIfNeeded(act);
                    syncOverlayBounds();
                    refreshVisibility();

                    if (!fen.equals(lastFen)) {
                        String previousFen = lastFen;
                        if (previousFen == null || previousFen.isEmpty() || fen.startsWith("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR")) {
                            gameStartFen = fen;
                            gameMoves.clear();
                            lastOpening = "";
                            prevWhiteCp = null;
                            prevBestUci = null;
                            lastPlayedUci = null;
                            lastBadge = null;
                        } else {
                            String inferred = ChessMoveMeta.inferMoveUci(previousFen, fen);
                            if (inferred != null) {
                                gameMoves.add(inferred);
                                lastPlayedUci = inferred;
                                if (lastSnapshot != null && !lastSnapshot.lines.isEmpty()) {
                                    ChessBuiltinEngine.Line prevBest = lastSnapshot.lines.get(0);
                                    prevWhiteToMove = ChessBoardModel.isWhiteToMove(previousFen);
                                    prevWhiteCp = prevWhiteToMove ? prevBest.scoreCp : -prevBest.scoreCp;
                                    prevBestUci = prevBest.uciMoves.isEmpty() ? null : prevBest.uciMoves.get(0);
                                }
                            } else {
                                gameStartFen = fen;
                                gameMoves.clear();
                                prevWhiteCp = null;
                                prevBestUci = null;
                                lastPlayedUci = null;
                            }
                            lastBadge = null;
                        }
                        String op = ChessMoveMeta.lookupOpening(fen);
                        if (op != null) lastOpening = op;
                        lastFen = fen;
                        lastSnapshot = null;
                        maybeAnalyzeCurrent(act, fen);
                    }
                } catch (Throwable error) {
                    JigarLog.note("chess hud: dispatch failed: " + error);
                }
            }
        });
    }

    private static void applyScreenAwake(Activity act) {
        if (act == null || act.getWindow() == null) return;
        if (ChessPrefs.keepScreenOn(act)) act.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else act.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private static void ensureEngine(Context c) {
        if (engine != null) return;
        engine = new ChessUciEngine(c.getApplicationContext(), new ChessUciEngine.Listener() {
            @Override public void onAnalysis(final ChessUciEngine.AnalysisSnapshot snapshot) {
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        lastSnapshot = snapshot;
                        if (prevWhiteCp != null && snapshot != null && !snapshot.lines.isEmpty() && snapshot.depth >= 8) {
                            ChessBuiltinEngine.Line bLine = snapshot.lines.get(0);
                            int curWhiteCp = ChessBoardModel.isWhiteToMove(snapshot.fen) ? bLine.scoreCp : -bLine.scoreCp;
                            lastBadge = ChessMoveMeta.classifyMove(prevWhiteCp, curWhiteCp, prevWhiteToMove, lastPlayedUci, prevBestUci);
                        }
                        if (arrowView != null) arrowView.invalidate();
                        if (evalBarView != null) evalBarView.update(snapshot);
                        if (hudCard != null) hudCard.updateFromSnapshot(snapshot, lastStatus);
                    }
                });
            }
            @Override public void onStatus(final String status) {
                MAIN.post(new Runnable() {
                    @Override public void run() {
                        lastStatus = status;
                        if (hudCard != null) hudCard.updateFromSnapshot(lastSnapshot, status);
                    }
                });
            }
        });
    }

    private static boolean effectiveFlipped(Context c) {
        String manualColor = ChessPrefs.playingColor(c);
        if ("white".equals(manualColor)) return false;
        if ("black".equals(manualColor)) return true;
        return ChessPrefs.manualFlip(c) ? !boardFlipped : boardFlipped;
    }

    private static boolean isMyTurn(Context c, String fen) {
        if (fen == null || fen.isEmpty()) return true;
        boolean whiteToMove = ChessBoardModel.isWhiteToMove(fen);
        String manualColor = ChessPrefs.playingColor(c);
        if ("white".equals(manualColor)) return whiteToMove;
        if ("black".equals(manualColor)) return !whiteToMove;
        boolean playingWhite = !effectiveFlipped(c);
        return whiteToMove == playingWhite;
    }

    private static void maybeAnalyzeCurrent(Activity act, String fen) {
        if (act == null || fen == null || fen.isEmpty()) return;
        ensureEngine(act);
        if (paused || !ChessPrefs.enabled(act)) {
            if (engine != null) engine.stop();
            if (arrowView != null) arrowView.invalidate();
            if (hudCard != null) hudCard.updateFromSnapshot(lastSnapshot, paused ? "Paused" : "Off");
            return;
        }
        if (ChessPrefs.onlyMyTurn(act) && !isMyTurn(act, fen)) {
            lastSnapshot = null;
            if (engine != null) engine.stop();
            if (arrowView != null) arrowView.invalidate();
            if (hudCard != null) hudCard.updateFromSnapshot(null, "Opponent's turn");
            return;
        }
        if (arrowView != null) arrowView.invalidate();
        if (hudCard != null) hudCard.updateFromSnapshot(null, "Analyzing…");
        engine.analyze(fen);
    }

    private static void installViewsIfNeeded(final Activity act) {
        View decor = act.getWindow() == null ? null : act.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout decorFrame = (FrameLayout) decor;
        View existing = decorFrame.findViewWithTag(TAG_ROOT);
        if (existing instanceof FrameLayout) { overlayRoot = (FrameLayout) existing; return; }

        FrameLayout root = new FrameLayout(act);
        root.setTag(TAG_ROOT);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        arrowView = new ArrowView(act);
        arrowView.setClickable(false);
        arrowView.setFocusable(false);
        root.addView(arrowView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        evalBarView = new EvalBarView(act);
        evalBarView.setClickable(false);
        root.addView(evalBarView, new FrameLayout.LayoutParams(dp(act, 8), 0));

        hudCard = new HudCardView(act);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int sx = ChessPrefs.hudX(act), sy = ChessPrefs.hudY(act);
        hlp.leftMargin = sx >= 0 ? sx : dp(act, 14);
        hlp.topMargin = sy >= 0 ? sy : dp(act, 96);
        root.addView(hudCard, hlp);

        decorFrame.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayRoot = root;

        removeLayoutListener();
        layoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() { syncOverlayBounds(); }
        };
        decorFrame.getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
        syncOverlayBounds();
    }

    private static void removeLayoutListener() {
        Activity act = currentActivity.get();
        if (act != null && layoutListener != null && act.getWindow() != null) {
            try { act.getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener); }
            catch (Throwable ignored) {}
        }
        layoutListener = null;
    }

    private static void syncOverlayBounds() {
        View board = currentBoardView.get();
        if (board == null || overlayRoot == null) return;
        int[] bloc = new int[2], rloc = new int[2];
        board.getLocationInWindow(bloc);
        overlayRoot.getLocationInWindow(rloc);
        int bx = bloc[0] - rloc[0], by = bloc[1] - rloc[1];
        int bw = board.getWidth(), bh = board.getHeight();
        if (bw > 0 && bh > 0) {
            arrowView.setBoardRect(bx, by, bw, bh);
            FrameLayout.LayoutParams elp = (FrameLayout.LayoutParams) evalBarView.getLayoutParams();
            elp.leftMargin = Math.max(0, bx);
            elp.topMargin = by;
            elp.width = dp(overlayRoot.getContext(), 8);
            elp.height = bh;
            evalBarView.setLayoutParams(elp);
        }
    }

    public static void refreshVisibility() {
        Activity act = currentActivity.get();
        if (act == null || overlayRoot == null) return;
        applyScreenAwake(act);
        boolean on = ChessPrefs.enabled(act);
        overlayRoot.setVisibility(on ? View.VISIBLE : View.GONE);
        if (arrowView != null) arrowView.setVisibility(on && ChessPrefs.showArrows(act) ? View.VISIBLE : View.GONE);
        if (evalBarView != null) evalBarView.setVisibility(View.GONE);
        if (hudCard != null) {
            hudCard.setVisibility(on && ChessPrefs.showHud(act) ? View.VISIBLE : View.GONE);
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) hudCard.getLayoutParams();
            if (ChessPrefs.hudX(act) < 0 && ChessPrefs.hudY(act) < 0) {
                lp.leftMargin = dp(act, 14);
                lp.topMargin = dp(act, 96);
                hudCard.setLayoutParams(lp);
            }
            hudCard.applyTheme();
            hudCard.updateFromSnapshot(lastSnapshot, lastStatus);
        }
    }

    public static void triggerReanalyze() {
        Activity act = currentActivity.get();
        if (act == null) return;
        ensureEngine(act);
        refreshVisibility();
        if (!lastFen.isEmpty()) maybeAnalyzeCurrent(act, lastFen);
    }

    public static void reconnectEngine() {
        if (engine != null) engine.resetConnection();
        triggerReanalyze();
    }

    public static String statusSummary(Context c) {
        if (!ChessPrefs.enabled(c)) return "Disabled";
        String name = engine == null ? "Stockfish 19" : engine.engineName();
        return name + " · " + ChessPrefs.powerTierLabel(c);
    }

    // -------------------------------------------------------------------------
    // Arrow Canvas
    // -------------------------------------------------------------------------

    private static final class ArrowView extends View {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shaftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint headPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint threatPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sqPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float bx, by, bw, bh;

        ArrowView(Context c) {
            super(c);
            glowPaint.setStyle(Paint.Style.STROKE); glowPaint.setStrokeCap(Paint.Cap.ROUND);
            shaftPaint.setStyle(Paint.Style.STROKE); shaftPaint.setStrokeCap(Paint.Cap.ROUND);
            threatPaint.setStyle(Paint.Style.STROKE); threatPaint.setStrokeCap(Paint.Cap.ROUND);
            threatPaint.setPathEffect(new DashPathEffect(new float[]{16f, 11f}, 0f));
            headPaint.setStyle(Paint.Style.FILL);
            sqPaint.setStyle(Paint.Style.FILL);
            badgeBg.setStyle(Paint.Style.FILL);
            badgeText.setTypeface(Typeface.DEFAULT_BOLD);
            badgeText.setTextAlign(Paint.Align.CENTER);
        }

        void setBoardRect(float x, float y, float w, float h) {
            this.bx = x; this.by = y; this.bw = w; this.bh = h;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Context c = getContext();
            if (!ChessPrefs.enabled(c) || !ChessPrefs.showArrows(c)) return;
            if (bw <= 10 || bh <= 10 || lastSnapshot == null || lastSnapshot.lines.isEmpty()) return;

            Palette pal = palette(c);
            boolean flipped = effectiveFlipped(c);
            float sqW = bw / 8f, sqH = bh / 8f;
            int alpha = Math.round((ChessPrefs.arrowOpacity(c) / 100f) * 255f);
            float thickness = ChessPrefs.arrowThickness(c) * (sqW / 120f);
            boolean glow = "glow".equals(ChessPrefs.arrowStyle(c));

            List<ChessBuiltinEngine.Line> lines = lastSnapshot.lines;
            for (int i = lines.size() - 1; i >= 0; i--) {
                ChessBuiltinEngine.Line ln = lines.get(i);
                if (ln.uciMoves.isEmpty()) continue;
                String mv = ln.uciMoves.get(0);
                int fr = ChessBoardModel.parseSq(mv, 0), to = ChessBoardModel.parseSq(mv, 2);
                if (fr < 0 || to < 0) continue;

                int color = pal.pv[Math.min(i, pal.pv.length - 1)];
                int rankAlpha = i == 0 ? alpha : Math.max(65, (int) (alpha * (0.72f - i * 0.10f)));
                float x1 = sqCX(fr, flipped, sqW), y1 = sqCY(fr, flipped, sqH);
                float x2 = sqCX(to, flipped, sqW), y2 = sqCY(to, flipped, sqH);

                if (i == 0) {
                    sqPaint.setColor(withAlpha(color, (int) (rankAlpha * 0.22f)));
                    canvas.drawRect(sqL(fr, flipped, sqW), sqT(fr, flipped, sqH), sqL(fr, flipped, sqW) + sqW, sqT(fr, flipped, sqH) + sqH, sqPaint);
                    canvas.drawRect(sqL(to, flipped, sqW), sqT(to, flipped, sqH), sqL(to, flipped, sqW) + sqW, sqT(to, flipped, sqH) + sqH, sqPaint);
                    if (ChessPrefs.showThreat(c) && ln.uciMoves.size() >= 2) {
                        String opp = ln.uciMoves.get(1);
                        int ofr = ChessBoardModel.parseSq(opp, 0), oto = ChessBoardModel.parseSq(opp, 2);
                        if (ofr >= 0 && oto >= 0) {
                            drawArrow(canvas, sqCX(ofr, flipped, sqW), sqCY(ofr, flipped, sqH),
                                    sqCX(oto, flipped, sqW), sqCY(oto, flipped, sqH),
                                    THREAT_COLOR, Math.max(85, (int) (alpha * 0.72f)), Math.max(4f, thickness * 0.52f), false, true);
                        }
                    }
                }
                drawArrow(canvas, x1, y1, x2, y2, color, rankAlpha, i == 0 ? thickness : Math.max(5f, thickness * 0.66f), glow && i == 0, false);

                if (i == 0 && ChessPrefs.showBadges(c)) {
                    String badge = formatScore(ln, ChessBoardModel.isWhiteToMove(lastSnapshot.fen));
                    badgeText.setTextSize(Math.max(18f, sqW * 0.19f));
                    badgeText.setColor(pal.accentText);
                    float tw = badgeText.measureText(badge) + sqW * 0.20f, th = sqW * 0.28f;
                    float cx = Math.min(bx + bw - tw / 2f - 4f, Math.max(bx + tw / 2f + 4f, x2));
                    float cy = Math.max(by + th / 2f + 4f, y2 - sqH * 0.36f);
                    badgeBg.setColor(withAlpha(color, Math.min(255, alpha + 24)));
                    canvas.drawRoundRect(new RectF(cx - tw / 2f, cy - th / 2f, cx + tw / 2f, cy + th / 2f), th / 2f, th / 2f, badgeBg);
                    canvas.drawText(badge, cx, cy - (badgeText.descent() + badgeText.ascent()) / 2f, badgeText);
                }
            }
        }

        private void drawArrow(Canvas canvas, float x1, float y1, float x2, float y2, int color, int alpha, float w, boolean glow, boolean dashed) {
            float dx = x2 - x1, dy = y2 - y1, len = (float) Math.hypot(dx, dy);
            if (len < 8f) return;
            float ux = dx / len, uy = dy / len, hl = w * 2.3f;
            float ex = x2 - ux * (hl * 0.62f), ey = y2 - uy * (hl * 0.62f);
            if (glow) {
                glowPaint.setColor(withAlpha(color, (int) (alpha * 0.26f)));
                glowPaint.setStrokeWidth(w * 2.0f);
                canvas.drawLine(x1, y1, ex, ey, glowPaint);
            }
            Paint line = dashed ? threatPaint : shaftPaint;
            line.setColor(withAlpha(color, alpha));
            line.setStrokeWidth(w);
            canvas.drawLine(x1, y1, ex, ey, line);
            float px = -uy * (hl * 0.56f), py = ux * (hl * 0.56f);
            Path p = new Path();
            p.moveTo(x2, y2); p.lineTo(ex + px, ey + py); p.lineTo(ex - px, ey - py); p.close();
            headPaint.setColor(withAlpha(color, alpha));
            canvas.drawPath(p, headPaint);
        }

        private float sqL(int sq, boolean f, float sw) { return bx + (f ? (7 - (sq & 7)) : (sq & 7)) * sw; }
        private float sqT(int sq, boolean f, float sh) { return by + (f ? (sq >>> 3) : (7 - (sq >>> 3))) * sh; }
        private float sqCX(int sq, boolean f, float sw) { return sqL(sq, f, sw) + sw / 2f; }
        private float sqCY(int sq, boolean f, float sh) { return sqT(sq, f, sh) + sh / 2f; }
    }

    // -------------------------------------------------------------------------
    // Animated Vertical Eval Bar
    // -------------------------------------------------------------------------

    private static final class EvalBarView extends View {
        private final Paint darkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint whitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint midPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float targetFrac = 0.5f, currentFrac = 0.5f;

        EvalBarView(Context c) {
            super(c);
            darkPaint.setColor(0xEE262421);
            whitePaint.setColor(0xFFF4F2EF);
            midPaint.setStrokeWidth(2f);
        }

        void update(ChessUciEngine.AnalysisSnapshot snap) {
            if (snap == null || snap.lines.isEmpty()) return;
            ChessBuiltinEngine.Line best = snap.lines.get(0);
            int whiteCp = ChessBoardModel.isWhiteToMove(snap.fen) ? best.scoreCp : -best.scoreCp;
            targetFrac = best.isMate ? (whiteCp > 0 ? 0.98f : 0.02f)
                    : Math.max(0.03f, Math.min(0.97f, (float) (1.0 / (1.0 + Math.exp(-whiteCp / 250.0)))));
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            midPaint.setColor(withAlpha(palette(getContext()).accent, 210));
            currentFrac += (targetFrac - currentFrac) * 0.25f;
            float whiteH = h * currentFrac;
            canvas.drawRect(0, 0, w, h, darkPaint);
            if (effectiveFlipped(getContext())) canvas.drawRect(0, 0, w, whiteH, whitePaint);
            else canvas.drawRect(0, h - whiteH, w, h, whitePaint);
            canvas.drawLine(0, h / 2f, w, h / 2f, midPaint);
            if (Math.abs(targetFrac - currentFrac) > 0.005f) postInvalidateOnAnimation();
        }
    }

    // -------------------------------------------------------------------------
    // Minimal, Razor-Sharp Floating HUD Card
    // -------------------------------------------------------------------------

    private static final class HudCardView extends LinearLayout {
        private final ImageView glyphView;
        private final TextView metaView, bestMoveView, evalPill, pvView;
        private final View pauseBtn, flipBtn, gearBtn;
        private float downX, downY;
        private int startL, startT;
        private boolean dragged;

        HudCardView(final Context c) {
            super(c);
            setOrientation(LinearLayout.VERTICAL);
            setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8));
            setElevation(dp(c, 8));

            LinearLayout top = new LinearLayout(c);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            glyphView = new ImageView(c);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(c, 15), dp(c, 15));
            glp.rightMargin = dp(c, 6);
            top.addView(glyphView, glp);

            metaView = new TextView(c);
            metaView.setText("Ready");
            metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            metaView.setSingleLine(true);
            top.addView(metaView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            pauseBtn = textChip(c, "⏸");
            pauseBtn.setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) {
                    paused = !paused;
                    ((TextView) pauseBtn).setText(paused ? "▶" : "⏸");
                    if (paused && engine != null) engine.stop();
                    else triggerReanalyze();
                }
            });
            top.addView(pauseBtn);

            flipBtn = textChip(c, "⇅");
            flipBtn.setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) {
                    ChessPrefs.setManualFlip(c, !ChessPrefs.manualFlip(c));
                    if (arrowView != null) arrowView.invalidate();
                    if (evalBarView != null) evalBarView.invalidate();
                }
            });
            top.addView(flipBtn);

            gearBtn = textChip(c, "⚙");
            gearBtn.setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) {
                    Activity act = currentActivity.get();
                    if (act != null && !act.isFinishing()) showCustomizer(act);
                }
            });
            top.addView(gearBtn);
            addView(top);

            LinearLayout mid = new LinearLayout(c);
            mid.setOrientation(LinearLayout.HORIZONTAL);
            mid.setGravity(Gravity.CENTER_VERTICAL);
            mid.setPadding(0, dp(c, 4), 0, dp(c, 2));

            bestMoveView = new TextView(c);
            bestMoveView.setText("—");
            bestMoveView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            bestMoveView.setTypeface(Typeface.DEFAULT_BOLD);
            mid.addView(bestMoveView);

            evalPill = new TextView(c);
            evalPill.setText("0.00");
            evalPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            evalPill.setTypeface(Typeface.DEFAULT_BOLD);
            evalPill.setPadding(dp(c, 7), dp(c, 2), dp(c, 7), dp(c, 2));
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.leftMargin = dp(c, 8);
            mid.addView(evalPill, elp);
            addView(mid);

            pvView = new TextView(c);
            pvView.setText("Waiting for position…");
            pvView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            pvView.setSingleLine(true);
            pvView.setEllipsize(TextUtils.TruncateAt.END);
            pvView.setMaxWidth(dp(c, 220));
            addView(pvView);

            applyTheme();
        }

        private TextView textChip(Context c, String s) {
            TextView tv = new TextView(c);
            tv.setText(s);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tv.setPadding(dp(c, 6), dp(c, 2), dp(c, 6), dp(c, 2));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(c, 3);
            tv.setLayoutParams(lp);
            return tv;
        }

        void applyTheme() {
            Palette pal = palette(getContext());
            setBackground(roundBg(withAlpha(pal.bg, 236), pal.stroke, dp(getContext(), 12), dp(getContext(), 1)));
            glyphView.setImageDrawable(new IconDrawable(IconDrawable.EXTENSION, pal.accent));
            metaView.setTextColor(pal.sub);
            bestMoveView.setTextColor(pal.text);
            pvView.setTextColor(pal.sub);
            evalPill.setBackground(roundBg(pal.chip, pal.stroke, dp(getContext(), 7), 1));
            for (View v : new View[]{pauseBtn, flipBtn, gearBtn}) {
                v.setBackground(roundBg(pal.chip, 0, dp(getContext(), 6), 0));
                ((TextView) v).setTextColor(pal.text);
            }
            ((TextView) pauseBtn).setText(paused ? "▶" : "⏸");
        }

        void updateFromSnapshot(ChessUciEngine.AnalysisSnapshot snap, String status) {
            Palette pal = palette(getContext());
            if (snap == null || snap.lines.isEmpty()) {
                String st = status == null ? "Ready" : status;
                metaView.setText(ChessPrefs.powerTierLabel(getContext()));
                if ("Opponent's turn".equals(st)) {
                    bestMoveView.setText("Wait");
                    evalPill.setText("OPP");
                    evalPill.setTextColor(pal.sub);
                    pvView.setText("Opponent's turn");
                } else if ("Game over".equals(st)) {
                    bestMoveView.setText("End");
                    evalPill.setText("#");
                    evalPill.setTextColor(pal.sub);
                    pvView.setText("Game over");
                } else {
                    bestMoveView.setText("—");
                    evalPill.setText(paused ? "⏸" : "…");
                    evalPill.setTextColor(pal.sub);
                    pvView.setText(paused ? "Paused" : st);
                }
                return;
            }
            String nps = snap.nps >= 1000 ? (snap.nps / 1000) + "k" : String.valueOf(snap.nps);
            metaView.setText(snap.backendTag + " · d" + snap.depth + " · " + nps + "/s");

            ChessBuiltinEngine.Line best = snap.lines.get(0);
            boolean whiteSide = ChessBoardModel.isWhiteToMove(snap.fen);
            String uci = best.uciMoves.isEmpty() ? "" : best.uciMoves.get(0);
            ChessBoardModel model = ChessBoardModel.fromFen(snap.fen);
            bestMoveView.setText(model != null ? model.formatUciShort(uci) : uci);

            int whiteCp = whiteSide ? best.scoreCp : -best.scoreCp;
            String evalLabel = formatScore(best, whiteSide);
            if (ChessPrefs.showMoveQuality(getContext()) && lastBadge != null) {
                evalLabel = lastBadge.symbol + " " + evalLabel;
                evalPill.setTextColor(lastBadge.color);
            } else {
                evalPill.setTextColor(whiteCp >= 40 ? pal.accent : (whiteCp <= -40 ? pal.danger : pal.text));
            }
            evalPill.setText(evalLabel);

            StringBuilder sb = new StringBuilder();
            if (ChessPrefs.showOpening(getContext()) && lastOpening != null && !lastOpening.isEmpty()) {
                sb.append(lastOpening);
            } else {
                for (int i = 0; i < Math.min(5, best.uciMoves.size()); i++) {
                    if (i > 0) sb.append(' ');
                    sb.append(best.uciMoves.get(i));
                }
            }
            pvView.setText(sb.toString());
        }

        @Override public boolean onTouchEvent(MotionEvent ev) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = ev.getRawX(); downY = ev.getRawY();
                    startL = lp.leftMargin; startT = lp.topMargin;
                    dragged = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    int dx = (int) (ev.getRawX() - downX), dy = (int) (ev.getRawY() - downY);
                    if (Math.abs(dx) > 6 || Math.abs(dy) > 6) dragged = true;
                    if (dragged) {
                        lp.leftMargin = Math.max(0, startL + dx);
                        lp.topMargin = Math.max(0, startT + dy);
                        setLayoutParams(lp);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragged) ChessPrefs.setHudPos(getContext(), lp.leftMargin, lp.topMargin);
                    return true;
            }
            return super.onTouchEvent(ev);
        }
    }

    // -------------------------------------------------------------------------
    // Clean, Focused Stockfish Dialog (Zero Bloat)
    // -------------------------------------------------------------------------

    public static void showCustomizer(final Activity act) {
        ChessPrefs.ensureOptimizedDefaults(act);
        final Palette pal = palette(act);
        final AlertDialog[] holder = new AlertDialog[1];

        LinearLayout outer = new LinearLayout(act);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackground(roundBg(pal.bg, pal.stroke, dp(act, 20), dp(act, 1)));
        outer.setPadding(dp(act, 18), dp(act, 16), dp(act, 18), dp(act, 16));

        // Header
        LinearLayout header = new LinearLayout(act);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(act, 12));

        ImageView glyph = new ImageView(act);
        glyph.setImageDrawable(new IconDrawable(IconDrawable.EXTENSION, pal.accent));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(act, 26), dp(act, 26));
        glp.rightMargin = dp(act, 10);
        header.addView(glyph, glp);

        LinearLayout tcol = new LinearLayout(act);
        tcol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(act);
        title.setText("Stockfish 19");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(pal.text);
        tcol.addView(title);
        final TextView sub = new TextView(act);
        sub.setText(statusSummary(act));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        sub.setTextColor(pal.sub);
        tcol.addView(sub);
        header.addView(tcol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(act);
        close.setText("✕");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        close.setTextColor(pal.sub);
        close.setGravity(Gravity.CENTER);
        close.setBackground(roundBg(pal.chip, 0, dp(act, 15), 0));
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (holder[0] != null) holder[0].dismiss(); }
        });
        header.addView(close, new LinearLayout.LayoutParams(dp(act, 30), dp(act, 30)));
        outer.addView(header);

        ScrollView sv = new ScrollView(act);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(act);
        body.setOrientation(LinearLayout.VERTICAL);
        sv.addView(body);

        // 1. STRENGTH: 3 clean cards ONLY (Good / Best / Beast) with think time underneath
        LinearLayout strCard = addCard(act, body, pal, "STRENGTH");
        LinearLayout tierRow = new LinearLayout(act);
        tierRow.setOrientation(LinearLayout.HORIZONTAL);
        final String[] tierKeys = {"good", "best", "beast"};
        final String[] tierNames = {"Good", "Best", "Beast"};
        final String[] tierTimes = {"~0.4s", "~1.2s", "~2.5s"};
        final String[] tierDepths = {"Fast", "Strong", "Max ELO"};
        final LinearLayout[] tierViews = new LinearLayout[3];
        final TextView[] tierTitles = new TextView[3];
        final TextView[] tierSubs = new TextView[3];
        String curTier = ChessPrefs.powerTier(act);

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(act, 8), dp(act, 10), dp(act, 8), dp(act, 10));

            TextView tvName = new TextView(act);
            tvName.setText(tierNames[i]);
            tvName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tvName.setTypeface(Typeface.DEFAULT_BOLD);
            tvName.setGravity(Gravity.CENTER);
            card.addView(tvName);

            TextView tvTime = new TextView(act);
            tvTime.setText(tierTimes[i] + " · " + tierDepths[i]);
            tvTime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            tvTime.setGravity(Gravity.CENTER);
            tvTime.setPadding(0, dp(act, 3), 0, 0);
            card.addView(tvTime);

            boolean sel = tierKeys[i].equals(curTier);
            card.setBackground(roundBg(sel ? pal.accent : pal.chip, sel ? pal.accent : pal.stroke, dp(act, 12), dp(act, 1)));
            tvName.setTextColor(sel ? pal.accentText : pal.text);
            tvTime.setTextColor(sel ? pal.accentText : pal.sub);

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.leftMargin = dp(act, 8);
            tierViews[i] = card;
            tierTitles[i] = tvName;
            tierSubs[i] = tvTime;

            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    ChessPrefs.applyPowerTier(act, tierKeys[idx]);
                    for (int j = 0; j < 3; j++) {
                        boolean on = (j == idx);
                        tierViews[j].setBackground(roundBg(on ? pal.accent : pal.chip, on ? pal.accent : pal.stroke, dp(act, 12), dp(act, 1)));
                        tierTitles[j].setTextColor(on ? pal.accentText : pal.text);
                        tierSubs[j].setTextColor(on ? pal.accentText : pal.sub);
                    }
                    sub.setText(statusSummary(act));
                    triggerReanalyze();
                }
            });
            tierRow.addView(card, clp);
        }
        strCard.addView(tierRow);

        // 2. GAMEPLAY: Skip opponent's turn + Playing color override
        LinearLayout gameCard = addCard(act, body, pal, "GAMEPLAY");
        addSwitchRow(act, gameCard, pal, "Skip opponent's turn", ChessPrefs.onlyMyTurn(act), new BoolCb() {
            @Override public void onValue(boolean v) {
                ChessPrefs.setOnlyMyTurn(act, v);
                triggerReanalyze();
            }
        });

        TextView colLbl = new TextView(act);
        colLbl.setText("Playing color (only change if auto ever mis-detects)");
        colLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        colLbl.setTextColor(pal.sub);
        colLbl.setPadding(0, dp(act, 8), 0, dp(act, 6));
        gameCard.addView(colLbl);

        addChipRow(act, gameCard, pal, new String[]{"auto", "white", "black"},
                new String[]{"Auto", "White", "Black"}, ChessPrefs.playingColor(act), new ValueCb() {
                    @Override public void onValue(String v) {
                        ChessPrefs.setPlayingColor(act, v);
                        if (arrowView != null) arrowView.invalidate();
                        triggerReanalyze();
                    }
                });

        // 3. APPEARANCE: clean & minimal (no white eval bar!)
        LinearLayout vis = addCard(act, body, pal, "APPEARANCE");
        addChipRow(act, vis, pal, new String[]{"classic", "obsidian", "amoled"},
                new String[]{"Chess", "Obsidian", "AMOLED"}, ChessPrefs.theme(act), new ValueCb() {
                    @Override public void onValue(String v) {
                        ChessPrefs.setTheme(act, v);
                        refreshVisibility();
                        if (holder[0] != null) holder[0].dismiss();
                        showCustomizer(act);
                    }
                });
        addSwitchRow(act, vis, pal, "Move arrows", ChessPrefs.showArrows(act), new BoolCb() {
            @Override public void onValue(boolean v) { ChessPrefs.setShowArrows(act, v); refreshVisibility(); }
        });
        addSwitchRow(act, vis, pal, "Opening & move badges", ChessPrefs.showOpening(act) || ChessPrefs.showMoveQuality(act), new BoolCb() {
            @Override public void onValue(boolean v) {
                ChessPrefs.setShowOpening(act, v);
                ChessPrefs.setShowMoveQuality(act, v);
                refreshVisibility();
            }
        });
        addSwitchRow(act, vis, pal, "Keep screen awake", ChessPrefs.keepScreenOn(act), new BoolCb() {
            @Override public void onValue(boolean v) { ChessPrefs.setKeepScreenOn(act, v); refreshVisibility(); }
        });

        outer.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Footer
        LinearLayout footer = new LinearLayout(act);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(0, dp(act, 12), 0, 0);

        TextView fenBtn = footerBtn(act, "Copy FEN", pal.chip, pal.text);
        fenBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyCurrentFen(act); }
        });
        footer.addView(fenBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView pgnBtn = footerBtn(act, "Copy PGN", pal.chip, pal.text);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp.leftMargin = dp(act, 8);
        pgnBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyCurrentPgn(act); }
        });
        footer.addView(pgnBtn, plp);

        TextView doneBtn = footerBtn(act, "Done", pal.accent, pal.accentText);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dlp.leftMargin = dp(act, 8);
        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (holder[0] != null) holder[0].dismiss(); }
        });
        footer.addView(doneBtn, dlp);
        outer.addView(footer);

        AlertDialog dialog = new AlertDialog.Builder(act).setView(outer).create();
        holder[0] = dialog;
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }

    private interface IntCb { void onValue(int v); }
    private interface BoolCb { void onValue(boolean v); }
    private interface ValueCb { void onValue(String v); }

    private static LinearLayout addCard(Context c, LinearLayout parent, Palette pal, String heading) {
        TextView tv = new TextView(c);
        tv.setText(heading);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLetterSpacing(0.08f);
        tv.setTextColor(pal.sub);
        tv.setPadding(dp(c, 4), dp(c, 10), 0, dp(c, 4));
        parent.addView(tv);

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 10));
        card.setBackground(roundBg(pal.card, pal.stroke, dp(c, 12), 1));
        parent.addView(card);
        return card;
    }

    private static void addChipRow(Context c, LinearLayout card, final Palette pal,
                                   final String[] values, String[] labels, String current, final ValueCb cb) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        final TextView[] chips = new TextView[values.length];
        for (int i = 0; i < values.length; i++) {
            final int idx = i;
            boolean active = values[i].equals(current);
            TextView ch = new TextView(c);
            ch.setText(labels[i]);
            ch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            ch.setTypeface(Typeface.DEFAULT_BOLD);
            ch.setGravity(Gravity.CENTER);
            ch.setPadding(dp(c, 6), dp(c, 7), dp(c, 6), dp(c, 7));
            ch.setBackground(roundBg(active ? pal.accent : pal.chip, 0, dp(c, 9), 0));
            ch.setTextColor(active ? pal.accentText : pal.sub);
            ch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    for (int j = 0; j < chips.length; j++) {
                        boolean sel = j == idx;
                        chips[j].setBackground(roundBg(sel ? pal.accent : pal.chip, 0, dp(c, 9), 0));
                        chips[j].setTextColor(sel ? pal.accentText : pal.sub);
                    }
                    cb.onValue(values[idx]);
                }
            });
            chips[i] = ch;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(c, 5);
            row.addView(ch, lp);
        }
        card.addView(row);
    }

    private static void addSwitchRow(Context c, LinearLayout card, Palette pal, String title, boolean initial, final BoolCb cb) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(c, 6), 0, dp(c, 6));
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        t.setTextColor(pal.text);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(c);
        sw.setChecked(initial);
        if (sw.getThumbDrawable() != null) sw.getThumbDrawable().setColorFilter(pal.accent, PorterDuff.Mode.SRC_IN);
        if (sw.getTrackDrawable() != null) sw.getTrackDrawable().setColorFilter(withAlpha(pal.accent, 110), PorterDuff.Mode.SRC_IN);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) { cb.onValue(checked); }
        });
        row.addView(sw);
        card.addView(row);
    }

    private static void addSlider(Context c, LinearLayout card, Palette pal, String label, final int min, int max,
                                  int current, final String unit, final IntCb cb) {
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, dp(c, 8), 0, dp(c, 2));
        TextView lbl = new TextView(c);
        lbl.setText(label);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        lbl.setTextColor(pal.text);
        top.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView val = new TextView(c);
        val.setText(current + unit);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        val.setTextColor(pal.accent);
        top.addView(val);
        card.addView(top);

        SeekBar sb = new SeekBar(c);
        sb.setMax(max - min);
        sb.setProgress(Math.max(0, current - min));
        if (sb.getProgressDrawable() != null) sb.getProgressDrawable().setColorFilter(pal.accent, PorterDuff.Mode.SRC_IN);
        if (sb.getThumb() != null) sb.getThumb().setColorFilter(pal.accent, PorterDuff.Mode.SRC_IN);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                int v = min + progress;
                val.setText(v + unit);
                if (fromUser) cb.onValue(v);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        card.addView(sb);
    }

    private static TextView footerBtn(Context c, String label, int bg, int fg) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(fg);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(c, 8), dp(c, 10), dp(c, 8), dp(c, 10));
        tv.setBackground(roundBg(bg, 0, dp(c, 10), 0));
        return tv;
    }

    private static GradientDrawable roundBg(int color, int strokeColor, int radiusPx, int strokePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        if (strokePx > 0 && strokeColor != 0) gd.setStroke(strokePx, strokeColor);
        return gd;
    }

    private static String formatScore(ChessBuiltinEngine.Line line, boolean whiteToMove) {
        if (line.isMate) {
            int m = whiteToMove ? line.mateIn : -line.mateIn;
            return (m >= 0 ? "M" : "-M") + Math.abs(m);
        }
        return String.format(Locale.US, "%+.2f", (whiteToMove ? line.scoreCp : -line.scoreCp) / 100f);
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    private static Activity activityOf(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
