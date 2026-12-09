package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.board.BoardColors;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.theme.Accent;
import app.zaxor.extension.chess.theme.Amoled;

/**
 * Post-game FEN copy, standards-compliant SAN PGN reconstruction, High-Res Board Card PNG export,
 * Offline ECO Opening Badge / Masters Explorer, and Open-in-Lichess-Analysis pill.
 * STRICT FAIR-PLAY ALLOWLIST: ONLY activates on finished/archived/standalone-analysis/review screens.
 * NEVER attaches on live games, daily games, puzzles, or in-progress bot/coach games.
 */
public final class PgnExport {
    private static final String START_PLACEMENT = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";

    private static final Set<String> ALLOWED_POST_GAME_SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.features.explorer.GameExplorerActivity",
        "com.chess.features.live.archive.ArchivedLiveGameActivity",
        "com.chess.features.versusbots.archive.ArchivedBotGameActivityV2",
        "com.chess.features.analysis.standalone.StandaloneAnalysisActivity",
        "com.chess.features.analysis.standalonev2.StandaloneAnalysisActivityV2",
        "com.chess.gamereview.v2.GameReviewActivity"
    ));

    private static final class ActivityRecord {
        String startFen;
        String currentFen;
        final List<String> fenHistory = new ArrayList<>();
        final List<String> sanMoves = new ArrayList<>();
        OpeningExplorer.Opening opening;
    }

    private static final Object STATE_LOCK = new Object();
    private static final WeakHashMap<Activity, View> PILLS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, TextView> ECO_CHIPS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, ActivityRecord> RECORDS = new WeakHashMap<>();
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
        if (fen == null || fen.split(" ").length < 4) return;
        String trimmed = fen.trim();
        lastAllowedFen = trimmed;

        Activity top = Utils.topActivity();
        if (top == null || !activityClassName.equals(top.getClass().getName())) return;

        OpeningExplorer.Opening activeOp;
        TextView chip;
        synchronized (STATE_LOCK) {
            ActivityRecord rec = RECORDS.get(top);
            if (rec == null) {
                rec = new ActivityRecord();
                RECORDS.put(top, rec);
            }
            String placement = placementOf(trimmed);
            if (START_PLACEMENT.equals(placement)) {
                rec.startFen = trimmed;
                rec.currentFen = trimmed;
                rec.fenHistory.clear();
                rec.fenHistory.add(trimmed);
                rec.sanMoves.clear();
                rec.opening = null;
            } else {
                // Check if user stepped backwards to an already-recorded position in fenHistory.
                int backIdx = -1;
                for (int i = rec.fenHistory.size() - 1; i >= 0; i--) {
                    if (placement.equals(placementOf(rec.fenHistory.get(i)))) {
                        backIdx = i;
                        break;
                    }
                }
                if (backIdx >= 0) {
                    while (rec.fenHistory.size() > backIdx + 1) {
                        rec.fenHistory.remove(rec.fenHistory.size() - 1);
                    }
                    while (rec.sanMoves.size() > backIdx) {
                        rec.sanMoves.remove(rec.sanMoves.size() - 1);
                    }
                    rec.currentFen = trimmed;
                } else if (rec.currentFen != null && !rec.currentFen.equals(trimmed)) {
                    String prevFen = rec.currentFen;
                    String san = turnsAlternate(prevFen, trimmed)
                        ? inferSanMove(placementOf(prevFen), placement)
                        : null;
                    if (san != null && rec.sanMoves.size() < 400) {
                        if (rec.startFen == null) {
                            rec.startFen = prevFen;
                            rec.fenHistory.clear();
                            rec.fenHistory.add(prevFen);
                        }
                        rec.sanMoves.add(san);
                        rec.fenHistory.add(trimmed);
                        rec.currentFen = trimmed;
                    } else {
                        // Jumped multiple plies or loaded a fresh position: reset cleanly to this FEN.
                        rec.startFen = trimmed;
                        rec.currentFen = trimmed;
                        rec.fenHistory.clear();
                        rec.fenHistory.add(trimmed);
                        rec.sanMoves.clear();
                    }
                } else {
                    rec.startFen = trimmed;
                    rec.currentFen = trimmed;
                    rec.fenHistory.clear();
                    rec.fenHistory.add(trimmed);
                    rec.sanMoves.clear();
                }
            }
            OpeningExplorer.Opening op = OpeningExplorer.identify(trimmed);
            if (op != null) rec.opening = op;
            activeOp = rec.opening;
            chip = ECO_CHIPS.get(top);
        }

        if (chip != null) {
            final String label = activeOp != null ? activeOp.eco : "ECO";
            chip.post(() -> chip.setText(label));
        }
    }

    public static String lichessAnalysisUrl(String fen) {
        if (fen == null || fen.trim().isEmpty()) return "https://lichess.org/analysis";
        return "https://lichess.org/analysis/" + fen.trim().replace(' ', '_');
    }

    public static void clearLastFen() {
        lastAllowedFen = null;
        synchronized (STATE_LOCK) {
            RECORDS.clear();
        }
    }

    public static String lastFen() {
        return lastAllowedFen;
    }

    /** Returns the post-game FEN strictly scoped to this Activity (fail-closed on non-post-game screens). */
    public static String fenFor(Activity activity) {
        if (activity == null || !isAllowedPostGameScreen(activity.getClass().getName())) return null;
        synchronized (STATE_LOCK) {
            ActivityRecord rec = RECORDS.get(activity);
            if (rec != null && rec.currentFen != null && !rec.currentFen.isEmpty()) {
                return rec.currentFen;
            }
        }
        return lastAllowedFen;
    }

    /**
     * Builds a standards-compliant PGN string importable by Lichess, Chess.com, and ChessBase.
     * Emits [SetUp "1"] + [FEN "<startFen>"] ONLY when starting from a non-initial position or when
     * no movetext is recorded — never emits an end-position [FEN] above movetext starting at move 1.
     */
    public static String buildFullPgn(String startFen, String currentFen, List<String> sanMoves, OpeningExplorer.Opening opening) {
        StringBuilder sb = new StringBuilder();
        sb.append("[Event \"Chess X0R Post-Game Export\"]\n");
        sb.append("[Site \"Chess.com\"]\n");
        sb.append("[Date \"").append(new SimpleDateFormat("yyyy.MM.dd", Locale.US).format(new Date())).append("\"]\n");
        if (opening != null) {
            sb.append("[ECO \"").append(opening.eco).append("\"]\n");
            sb.append("[Opening \"").append(opening.name.replace("\"", "'")).append("\"]\n");
        }
        boolean hasMoves = sanMoves != null && !sanMoves.isEmpty();
        String baseFen = hasMoves ? startFen : currentFen;
        boolean needFenHeader = baseFen != null && !baseFen.trim().isEmpty()
            && (!hasMoves || !START_PLACEMENT.equals(placementOf(baseFen)));
        if (needFenHeader) {
            sb.append("[SetUp \"1\"]\n");
            sb.append("[FEN \"").append(baseFen.trim()).append("\"]\n");
        }
        sb.append("[Result \"*\"]\n\n");
        if (hasMoves) {
            boolean blackFirst = baseFen != null && isBlackToMove(baseFen);
            int moveNum = fullMoveNumber(baseFen);
            for (int i = 0; i < sanMoves.size(); i++) {
                boolean isWhiteMove = blackFirst ? (i % 2 == 1) : (i % 2 == 0);
                if (i == 0 && blackFirst) {
                    sb.append(moveNum).append("... ");
                } else if (isWhiteMove) {
                    sb.append(moveNum).append(". ");
                }
                sb.append(sanMoves.get(i)).append(' ');
                if (!isWhiteMove) moveNum++;
            }
        }
        sb.append('*');
        return sb.toString();
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        if (!Features.pgnExportPatched() && !Features.openingExplorerPatched()
            && !Features.fenStudyVaultPatched() && !Features.localPgnNotesVaultPatched()) return;
        boolean showExport = enabled();
        boolean showOpening = OpeningExplorer.enabled();
        boolean showVault = FenStudyVault.enabled();
        boolean showPgnNotesVault = Features.localPgnNotesVaultPatched()
            && Features.isEnabled(Features.CHESS_LOCAL_PGN_NOTES_VAULT);
        if ((!showExport && !showOpening && !showVault && !showPgnNotesVault)
            || !isAllowedPostGameScreen(activity.getClass().getName())) {
            // Clear only the global fallback so navigating to Settings never wipes a backstacked review screen.
            lastAllowedFen = null;
            removePillOnly(activity);
            return;
        }
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;

        int mode = (showExport ? 1 : 0) | (showOpening ? 2 : 0) | (showVault ? 4 : 0) | (showPgnNotesVault ? 8 : 0);
        View existing = PILLS.get(activity);
        if (existing != null && Integer.valueOf(mode).equals(existing.getTag())) {
            return;
        }
        removePillOnly(activity);

        LinearLayout pill = new LinearLayout(activity);
        pill.setTag(mode);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Utils.dp(10);
        int padV = Utils.dp(5);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xDE1A1C1E);
        bg.setCornerRadius(Utils.dp(18));
        bg.setStroke(Utils.dp(1), (Accent.current() & 0x00FFFFFF) | 0x99000000);
        pill.setBackground(bg);
        pill.setElevation(Utils.dp(6));

        boolean needSep = false;
        if (showOpening) {
            OpeningExplorer.Opening curOp;
            synchronized (STATE_LOCK) {
                ActivityRecord rec = RECORDS.get(activity);
                curOp = rec == null ? null : rec.opening;
            }
            TextView ecoBtn = makeChip(activity, curOp != null ? curOp.eco : "ECO",
                v -> OpeningExplorer.showExplorerDialog(activity, fenFor(activity)));
            ecoBtn.setTextColor(Accent.current() | 0xFF000000);
            ecoBtn.setTypeface(Typeface.DEFAULT_BOLD);
            pill.addView(ecoBtn);
            synchronized (STATE_LOCK) {
                ECO_CHIPS.put(activity, ecoBtn);
            }
            needSep = true;
        }
        if (showExport) {
            if (needSep) pill.addView(makeSep(activity));
            pill.addView(makeChip(activity, "FEN", v -> copyCurrentFen(activity)));
            pill.addView(makeSep(activity));
            pill.addView(makeChip(activity, "PGN", v -> copyFullPgn(activity)));
            pill.addView(makeSep(activity));
            pill.addView(makeChip(activity, "Card", v -> exportBoardCard(activity)));
            pill.addView(makeSep(activity));
            pill.addView(makeChip(activity, "Lichess ↗", v -> openInLichess(activity)));
            needSep = true;
        }
        if (showVault) {
            if (needSep) pill.addView(makeSep(activity));
            TextView star = makeChip(activity, "★ Save", v -> FenStudyVault.promptSaveCurrentPosition(activity, fenFor(activity)));
            star.setTextColor(0xFFFFD54F);
            pill.addView(star);
            needSep = true;
        }
        if (showPgnNotesVault) {
            if (needSep) pill.addView(makeSep(activity));
            TextView vaultChip = makeChip(activity, "Notes", v -> ChessWaveVStudio.openPgnStudyVaultDialog(activity));
            vaultChip.setTextColor(0xFF34D399);
            pill.addView(vaultChip);
        }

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

    private static void removePillOnly(Activity activity) {
        if (activity == null) return;
        synchronized (STATE_LOCK) {
            ECO_CHIPS.remove(activity);
        }
        View pill = PILLS.remove(activity);
        if (pill != null && pill.getParent() instanceof ViewGroup) {
            ((ViewGroup) pill.getParent()).removeView(pill);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        removePillOnly(activity);
        synchronized (STATE_LOCK) {
            ActivityRecord removed = RECORDS.remove(activity);
            if (removed != null && removed.currentFen != null && removed.currentFen.equals(lastAllowedFen)) {
                lastAllowedFen = null;
            }
        }
    }

    private static String fenForContext(Context ctx) {
        if (ctx instanceof Activity) {
            return fenFor((Activity) ctx);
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

    public static void copyFullPgn(Context ctx) {
        if (ctx == null) return;
        String currentFen = fenForContext(ctx);
        if (currentFen == null || currentFen.isEmpty()) {
            Utils.toast(ChessI18n.t("Chưa có thế cờ hậu-ván để xuất PGN", "No finished-game position loaded yet"));
            return;
        }
        String startFen = currentFen;
        List<String> movesCopy = null;
        OpeningExplorer.Opening op = null;
        if (ctx instanceof Activity) {
            synchronized (STATE_LOCK) {
                ActivityRecord rec = RECORDS.get((Activity) ctx);
                if (rec != null) {
                    if (rec.startFen != null) startFen = rec.startFen;
                    if (!rec.sanMoves.isEmpty()) movesCopy = new ArrayList<>(rec.sanMoves);
                    op = rec.opening;
                }
            }
        }
        if (op == null) op = OpeningExplorer.identify(currentFen);
        String pgn = buildFullPgn(startFen, currentFen, movesCopy, op);
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess X0R PGN", pgn));
            Utils.toast(ChessI18n.t("Đã sao chép biên bản PGN!", "Full PGN copied to clipboard!"));
        }
    }

    public static void openInLichess(Context ctx) {
        if (ctx == null) return;
        String url = lichessAnalysisUrl(fenForContext(ctx));
        if (!LichessSecurity.isSafeExternalBrowserUrl(url)) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable t) {
            Utils.toast(ChessI18n.t("Không thể mở trình duyệt", "Could not open browser"));
        }
    }

    /** Renders and saves a crisp 1080×1280 dark Chess X0R Board Share Card PNG (strictly post-game only). */
    public static void exportBoardCard(Activity activity) {
        if (activity == null || !isAllowedPostGameScreen(activity.getClass().getName())) return;
        String fen = fenFor(activity);
        if (fen == null || fen.isEmpty()) {
            Utils.toast(ChessI18n.t("Chưa có thế cờ hậu-ván để xuất ảnh", "No finished-game position loaded yet"));
            return;
        }
        OpeningExplorer.Opening op;
        synchronized (STATE_LOCK) {
            ActivityRecord rec = RECORDS.get(activity);
            op = rec == null ? null : rec.opening;
        }
        if (op == null) op = OpeningExplorer.identify(fen);
        final OpeningExplorer.Opening finalOp = op;
        final String finalFen = fen;
        new Thread(() -> {
            Bitmap bmp = null;
            try {
                bmp = renderBoardCardBitmap(finalFen, finalOp);
                String name = "ChessX0R_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
                String savedLocation = savePngToGallery(activity.getApplicationContext(), bmp, name);
                Utils.toast(savedLocation != null
                    ? ChessI18n.t("Đã lưu Thẻ Thế Cờ tại " + savedLocation, "Saved Board Card to " + savedLocation)
                    : ChessI18n.t("Không thể lưu ảnh thế cờ", "Could not save Board Card image"));
            } catch (Throwable t) {
                Utils.logError("Board card export failed", t);
                Utils.toast(ChessI18n.t("Lỗi xuất ảnh thế cờ", "Board card export failed"));
            } finally {
                if (bmp != null) bmp.recycle();
            }
        }, "X0RBoardCard").start();
    }

    private static Bitmap renderBoardCardBitmap(String fen, OpeningExplorer.Opening opening) {
        int w = 1080, h = 1280;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        int bg = (Amoled.enabled() && Features.curatedPalettesPatched() && Features.isEnabled(Features.CURATED_PALETTES))
            ? CuratedPalettes.current().background : 0xFF16181D;
        int accent = Accent.current() | 0xFF000000;
        int lightSq = BoardColors.light() | 0xFF000000;
        int darkSq = BoardColors.dark() | 0xFF000000;
        c.drawColor(bg);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setColor(accent);
        textPaint.setTextSize(42f);
        c.drawText("CHESS X0R", 60f, 84f, textPaint);

        textPaint.setTypeface(Typeface.DEFAULT);
        textPaint.setColor(0xFFD8DEE9);
        textPaint.setTextSize(30f);
        String subtitle = opening != null ? opening.badge() : ChessI18n.t("Thế cờ phân tích hậu-ván", "Post-Game Position Snapshot");
        c.drawText(subtitle, 60f, 132f, textPaint);

        int boardSize = 960;
        int bx = 60, by = 170;
        float sq = boardSize / 8f;
        Paint sqPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint coordPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        coordPaint.setTextSize(22f);
        coordPaint.setTypeface(Typeface.DEFAULT_BOLD);

        for (int r = 0; r < 8; r++) {
            for (int col = 0; col < 8; col++) {
                boolean isLight = ((r + col) & 1) == 0;
                sqPaint.setColor(isLight ? lightSq : darkSq);
                float x = bx + col * sq;
                float y = by + r * sq;
                c.drawRect(x, y, x + sq, y + sq, sqPaint);
                if (col == 0) {
                    coordPaint.setColor(isLight ? darkSq : lightSq);
                    c.drawText(String.valueOf(8 - r), x + 8f, y + 26f, coordPaint);
                }
                if (r == 7) {
                    coordPaint.setColor(isLight ? darkSq : lightSq);
                    c.drawText(String.valueOf((char) ('a' + col)), x + sq - 20f, y + sq - 8f, coordPaint);
                }
            }
        }

        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(4f);
        border.setColor((accent & 0x00FFFFFF) | 0x88000000);
        c.drawRoundRect(new RectF(bx - 2, by - 2, bx + boardSize + 2, by + boardSize + 2), 10f, 10f, border);

        // Draw crisp solid-silhouette piece glyphs with high-contrast outlines.
        char[][] grid = parsePlacement(placementOf(fen));
        Paint piecePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        piecePaint.setTextAlign(Paint.Align.CENTER);
        piecePaint.setTextSize(sq * 0.76f);
        Paint outlinePaint = new Paint(piecePaint);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(5f);

        for (int r = 0; r < 8; r++) {
            for (int col = 0; col < 8; col++) {
                char ch = grid[r][col];
                String glyph = solidUnicodePiece(ch);
                if (glyph == null) continue;
                boolean whitePiece = Character.isUpperCase(ch);
                float cx = bx + col * sq + sq / 2f;
                float cy = by + r * sq + sq * 0.76f;
                outlinePaint.setColor(whitePiece ? 0xEE111111 : 0xDDF2F2F2);
                piecePaint.setColor(whitePiece ? 0xFFFFFFFF : 0xFF141414);
                c.drawText(glyph, cx, cy, outlinePaint);
                c.drawText(glyph, cx, cy, piecePaint);
            }
        }

        textPaint.setColor(0xFF9AA3AE);
        textPaint.setTextSize(22f);
        String fenLine = fen.length() > 68 ? fen.substring(0, 65) + "..." : fen;
        c.drawText("FEN: " + fenLine, 60f, by + boardSize + 64f, textPaint);
        return bmp;
    }

    private static String savePngToGallery(Context ctx, Bitmap bmp, String fileName) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ChessX0R");
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            ContentResolver cr = ctx.getContentResolver();
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            boolean ok = false;
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os != null) {
                    ok = bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
                }
            } catch (Throwable t) {
                cr.delete(uri, null, null);
                throw t;
            }
            if (!ok) {
                cr.delete(uri, null, null);
                return null;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            return "Pictures/ChessX0R";
        }
        File base = ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (base == null) base = ctx.getCacheDir();
        File dir = new File(base, "ChessX0R");
        if (!dir.isDirectory()) dir.mkdirs();
        File out = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)) return null;
        }
        return out.getParentFile() != null ? out.getParentFile().getName() + "/" + fileName : fileName;
    }

    private static String placementOf(String fen) {
        if (fen == null) return "";
        int sp = fen.indexOf(' ');
        return sp > 0 ? fen.substring(0, sp) : fen;
    }

    private static boolean isBlackToMove(String fen) {
        if (fen == null) return false;
        String[] parts = fen.trim().split(" ");
        return parts.length >= 2 && "b".equals(parts[1]);
    }

    private static boolean turnsAlternate(String prevFen, String nextFen) {
        if (prevFen == null || nextFen == null) return false;
        String[] a = prevFen.trim().split(" ");
        String[] b = nextFen.trim().split(" ");
        if (a.length < 2 || b.length < 2) return true;
        return !a[1].equals(b[1]);
    }

    private static int fullMoveNumber(String fen) {
        if (fen == null) return 1;
        String[] parts = fen.trim().split(" ");
        if (parts.length >= 6) {
            try { return Math.max(1, Integer.parseInt(parts[5])); } catch (Throwable ignored) {}
        }
        return 1;
    }

    private static char[][] parsePlacement(String placement) {
        char[][] grid = new char[8][8];
        if (placement == null) return grid;
        String[] ranks = placement.split("/");
        for (int r = 0; r < 8 && r < ranks.length; r++) {
            int col = 0;
            String row = ranks[r];
            for (int i = 0; i < row.length() && col < 8; i++) {
                char ch = row.charAt(i);
                if (ch >= '1' && ch <= '8') {
                    col += (ch - '0');
                } else {
                    grid[r][col++] = ch;
                }
            }
        }
        return grid;
    }

    /**
     * Infers standard SAN move (e.g. e4, Nf3, exd6, O-O, O-O-O, e8=Q) between two sequential FEN placements.
     * Correctly handles castling, en passant (color-matched source square), captures, and promotions,
     * and rejects multi-ply jumps.
     */
    public static String inferSanMove(String prevPlacement, String nextPlacement) {
        if (prevPlacement == null || nextPlacement == null || prevPlacement.equals(nextPlacement)) return null;
        char[][] a = parsePlacement(prevPlacement);
        char[][] b = parsePlacement(nextPlacement);
        List<int[]> emptied = new ArrayList<>(4);
        List<int[]> filled = new ArrayList<>(4);
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (a[r][c] == b[r][c]) continue;
                if (a[r][c] != 0 && b[r][c] == 0) emptied.add(new int[]{r, c});
                else if (b[r][c] != 0) filled.add(new int[]{r, c});
            }
        }
        // Castling: exactly 2 emptied (K + R) and 2 filled (K + R) on same rank
        if (emptied.size() == 2 && filled.size() == 2) {
            int kingFromC = -1, kingToC = -1, kingR = -1;
            boolean rookMoved = false;
            for (int[] f : emptied) {
                char p = Character.toUpperCase(a[f[0]][f[1]]);
                if (p == 'K') { kingR = f[0]; kingFromC = f[1]; }
                else if (p == 'R') rookMoved = true;
            }
            for (int[] t : filled) {
                char p = Character.toUpperCase(b[t[0]][t[1]]);
                if (p == 'K' && t[0] == kingR) kingToC = t[1];
            }
            if (rookMoved && kingFromC == 4 && (kingToC == 6 || kingToC == 2)) {
                return kingToC == 6 ? "O-O" : "O-O-O";
            }
            return null;
        }
        // Regular move / capture / promotion: 1 filled, 1 emptied (or 2 emptied for en passant)
        if (filled.size() != 1 || emptied.isEmpty() || emptied.size() > 2) return null;
        int toR = filled.get(0)[0], toC = filled.get(0)[1];
        char dstPiece = b[toR][toC];
        boolean whiteMoved = Character.isUpperCase(dstPiece);

        int fromR = -1, fromC = -1;
        char srcPiece = 0;
        for (int[] f : emptied) {
            char p = a[f[0]][f[1]];
            if (Character.isUpperCase(p) == whiteMoved) {
                fromR = f[0];
                fromC = f[1];
                srcPiece = p;
                break;
            }
        }
        if (fromR < 0 || srcPiece == 0) return null;

        boolean isEnPassant = emptied.size() == 2;
        if (isEnPassant && Character.toUpperCase(srcPiece) != 'P') return null;
        boolean isCapture = isEnPassant || (a[toR][toC] != 0 && Character.isUpperCase(a[toR][toC]) != whiteMoved);

        char srcType = Character.toUpperCase(srcPiece);
        char dstType = Character.toUpperCase(dstPiece);
        boolean isPromotion = (srcType == 'P' && dstType != 'P' && (toR == 0 || toR == 7));
        if (!isPromotion && srcType != dstType) return null;

        String destSq = "" + (char) ('a' + toC) + (8 - toR);
        if (srcType == 'P') {
            String base = isCapture ? ((char) ('a' + fromC) + "x" + destSq) : destSq;
            return isPromotion ? (base + "=" + dstType) : base;
        }
        return "" + srcType + (isCapture ? "x" : "") + destSq;
    }

    private static String solidUnicodePiece(char ch) {
        switch (Character.toUpperCase(ch)) {
            case 'K': return "\u265A";
            case 'Q': return "\u265B";
            case 'R': return "\u265C";
            case 'B': return "\u265D";
            case 'N': return "\u265E";
            case 'P': return "\u265F";
            default: return null;
        }
    }

    private static TextView makeSep(Context ctx) {
        TextView sep = new TextView(ctx);
        sep.setText(" · ");
        sep.setTextColor(0x88FFFFFF);
        sep.setTextSize(12f);
        return sep;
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
