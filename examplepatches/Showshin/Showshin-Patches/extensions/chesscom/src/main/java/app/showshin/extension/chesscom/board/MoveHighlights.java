package app.showshin.extension.chesscom.board;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.arcade.Arcade;

/**
 * Custom board move highlights (Last move, Selected square with Fill/Border/Glow style, and
 * Checked king) for both v1 and v2 boards. Automatically yields whenever Arcade animations is on
 * without touching saved highlight preferences.
 */
public final class MoveHighlights {
    public static final int DEFAULT_LAST_COLOR = 0xFFF6C945;
    public static final int DEFAULT_SELECTED_COLOR = 0xFF38DCFF;
    public static final int DEFAULT_CHECK_COLOR = 0xFFEF4444;
    public static final int DEFAULT_OPACITY = 55;

    public static final int MIN_OPACITY = 15;
    public static final int MAX_OPACITY = 100;

    public static final int STYLE_FILL = 0;
    public static final int STYLE_BORDER = 1;
    public static final int STYLE_GLOW = 2;
    public static final int DEFAULT_STYLE = STYLE_FILL;

    private static final String ENABLED = "move_hl_enabled";
    private static final String LAST_COLOR = "move_hl_last_color";
    private static final String SELECTED_COLOR = "move_hl_selected_color";
    private static final String CHECK_COLOR = "move_hl_check_color";
    private static final String OPACITY = "move_hl_opacity";
    private static final String SELECTED_STYLE = "move_hl_selected_style";

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint GLOW = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RECT = new RectF();

    static {
        FILL.setStyle(Paint.Style.FILL);
        STROKE.setStyle(Paint.Style.STROKE);
        GLOW.setStyle(Paint.Style.FILL);
    }

    // Cached radial gradient for static selected-square Glow (centred at 0,0; translated per square).
    private static RadialGradient cachedGlow;
    private static int cachedGlowRgb, cachedGlowAlpha;
    private static float cachedGlowSize;

    // Cached radial gradient for Check square tint.
    private static RadialGradient cachedCheck;
    private static int cachedCheckRgb, cachedCheckAlpha;
    private static float cachedCheckSize;

    // UI-thread slot populated by v1 MovesInput.z3() during LastMovePainter's squares.get().
    private static int v1SelectedSquare = Board.NONE;

    // Immutable board/position -> checked king square cache (zero work on steady frames).
    private static WeakReference<Object> lastBoardRef;
    private static int lastBoardCheck = Board.NONE;
    private static WeakReference<Object> lastV2PosRef;
    private static int lastV2PosCheck = Board.NONE;

    // Cached v2 SquareHighlight fields & theme colors.
    private static Field v2SquareField;
    private static Field v2TypeField;
    private static WeakReference<Object> lastThemeRef;
    private static int lastPremoveColor = 0x80F42A32;
    private static int lastHintColor = 0x8052B0DC;

    private static final Pattern PREMOVE_COLOR = Pattern.compile("premoveHighlightColor=(-?\\d+)");
    private static final Pattern HINT_COLOR = Pattern.compile("hintHighlightColor=(-?\\d+)");
    private static final Pattern CUSTOM_HL = Pattern.compile("Custom\\(color=(-?\\d+), opacity=([0-9.E-]+)\\)");
    private static final Pattern FEN_PATTERN = Pattern.compile("fen=\"([^\"]+)\"");

    private MoveHighlights() {}

    // Filled in by HighlightsCorePatch at patch time (R8-proof across builds).
    private static String v2FlipMethod() { return ""; }
    private static String v2LastMoveClass() { return ""; }
    private static String v2SelectedClass() { return ""; }
    private static String v2PremoveClass() { return ""; }
    private static String v2HintClass() { return ""; }
    private static String v2CustomClass() { return ""; }

    public static boolean enabled() {
        SharedPreferences prefs = Features.preferences();
        return Features.boardColorsPatched() && prefs != null && prefs.getBoolean(ENABLED, false);
    }

    public static void setEnabled(boolean on) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putBoolean(ENABLED, on).apply();
    }

    public static int lastMoveColor() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? DEFAULT_LAST_COLOR : (prefs.getInt(LAST_COLOR, DEFAULT_LAST_COLOR) | 0xFF000000);
    }

    public static void setLastMoveColor(int color) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(LAST_COLOR, color | 0xFF000000).apply();
    }

    public static int selectedColor() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? DEFAULT_SELECTED_COLOR : (prefs.getInt(SELECTED_COLOR, DEFAULT_SELECTED_COLOR) | 0xFF000000);
    }

    public static void setSelectedColor(int color) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(SELECTED_COLOR, color | 0xFF000000).apply();
    }

    public static int checkColor() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? DEFAULT_CHECK_COLOR : (prefs.getInt(CHECK_COLOR, DEFAULT_CHECK_COLOR) | 0xFF000000);
    }

    public static void setCheckColor(int color) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(CHECK_COLOR, color | 0xFF000000).apply();
    }

    public static int opacity() {
        SharedPreferences prefs = Features.preferences();
        int value = prefs == null ? DEFAULT_OPACITY : prefs.getInt(OPACITY, DEFAULT_OPACITY);
        return clamp(value, MIN_OPACITY, MAX_OPACITY);
    }

    public static void setOpacity(int opacity) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(OPACITY, clamp(opacity, MIN_OPACITY, MAX_OPACITY)).apply();
    }

    public static int selectedStyle() {
        SharedPreferences prefs = Features.preferences();
        int value = prefs == null ? DEFAULT_STYLE : prefs.getInt(SELECTED_STYLE, DEFAULT_STYLE);
        return clamp(value, STYLE_FILL, STYLE_GLOW);
    }

    public static void setSelectedStyle(int style) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(SELECTED_STYLE, clamp(style, STYLE_FILL, STYLE_GLOW)).apply();
    }

    public static boolean isDefault() {
        return lastMoveColor() == DEFAULT_LAST_COLOR
            && selectedColor() == DEFAULT_SELECTED_COLOR
            && checkColor() == DEFAULT_CHECK_COLOR
            && opacity() == DEFAULT_OPACITY
            && selectedStyle() == DEFAULT_STYLE;
    }

    public static void reset() {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) {
            prefs.edit()
                .putInt(LAST_COLOR, DEFAULT_LAST_COLOR)
                .putInt(SELECTED_COLOR, DEFAULT_SELECTED_COLOR)
                .putInt(CHECK_COLOR, DEFAULT_CHECK_COLOR)
                .putInt(OPACITY, DEFAULT_OPACITY)
                .putInt(SELECTED_STYLE, DEFAULT_STYLE)
                .apply();
        }
    }

    /** True when either Arcade or Custom highlights handles v1 LastMovePainter. */
    public static boolean hasCustomV1() {
        return Arcade.enabled() || enabled();
    }

    /** True when Custom highlights handles v2 SquareHighlightsView (Arcade yields to stock v2). */
    public static boolean hasCustomV2() {
        return !Arcade.enabled() && enabled();
    }

    /** Called immediately before v1 LastMovePainter invokes its squares provider. */
    public static void beginV1Squares() {
        v1SelectedSquare = Board.NONE;
    }

    /** Called from v1 MovesInput.z3() with the currently selected square (or null). */
    public static void onV1Selected(Object square) {
        v1SelectedSquare = Board.square(square);
    }

    /** Shared v1 LastMovePainter hook: Arcade always takes priority when enabled. */
    public static boolean drawV1(Object show, Object squares, Canvas canvas, boolean flip, float size,
                                 Object board, Object painter) {
        int selected = v1SelectedSquare;
        v1SelectedSquare = Board.NONE;
        if (Arcade.enabled()) {
            Arcade.drawLastMove(show, squares, canvas, flip, size, board, painter);
            return true;
        }
        if (!enabled() || canvas == null || size <= 0f) return false;
        try {
            int opacity = opacity();
            int lastColor = lastMoveColor();
            int selColor = selectedColor();
            int checkColor = checkColor();
            int style = selectedStyle();

            if (Boolean.TRUE.equals(show) && squares instanceof Iterable) {
                for (Object item : (Iterable<?>) squares) {
                    int sq = Board.square(item);
                    if (sq == Board.NONE || sq == selected) continue;
                    drawFillSquare(canvas, Board.left(sq, flip, size), Board.top(sq, flip, size),
                        size, lastColor, opacity);
                }
            }

            int checkSq = checkedKingFromBoard(board);
            if (checkSq != Board.NONE) {
                drawCheckSquare(canvas, Board.left(checkSq, flip, size), Board.top(checkSq, flip, size),
                    size, checkColor, opacity);
            }

            if (selected != Board.NONE) {
                drawSelectedSquare(canvas, Board.left(selected, flip, size), Board.top(selected, flip, size),
                    size, selColor, opacity, style);
            }
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Custom v1 move highlights failed", throwable);
            return false;
        }
    }

    /** v2 SquareHighlightsView.onDraw hook (Rated/Lichess Puzzles, Bot v2, Daily, Analysis v2). */
    public static boolean drawV2(View view, Canvas canvas) {
        if (!hasCustomV2() || view == null || canvas == null) return false;
        try {
            Object ctx = BoardViews.call(view, "getChessBoardViewContext");
            if (ctx == null) return false;
            Object sizeObj = BoardViews.call(ctx, "getSquareSize");
            float size = sizeObj instanceof Float ? (Float) sizeObj : 0f;
            if (size <= 0f) return false;

            String flipName = v2FlipMethod();
            boolean flip = !flipName.isEmpty() && Boolean.TRUE.equals(BoardViews.call(ctx, flipName));
            Object highlightsObj = BoardViews.call(view, "getSquareHighlights");
            Object suppressedObj = BoardViews.call(view, "getSuppressedHighlights");
            boolean showLast = Boolean.TRUE.equals(BoardViews.call(view, "getHighlightLastMove"));
            Object clipObj = BoardViews.call(ctx, "getChessboardClipPath");
            Object theme = BoardViews.call(ctx, "getTheme");
            Object position = BoardViews.call(ctx, "getPosition");

            Set<?> suppressed = suppressedObj instanceof Set ? (Set<?>) suppressedObj : null;
            Collection<?> highlights = highlightsObj instanceof Collection ? (Collection<?>) highlightsObj : null;

            int saved = canvas.save();
            if (clipObj instanceof Path) canvas.clipPath((Path) clipObj);
            try {
                int opacity = opacity();
                int lastColor = lastMoveColor();
                int selColor = selectedColor();
                int checkColor = checkColor();
                int style = selectedStyle();

                String lastCls = v2LastMoveClass();
                String selCls = v2SelectedClass();
                String premoveCls = v2PremoveClass();
                String hintCls = v2HintClass();
                String customCls = v2CustomClass();

                int selectedSq = Board.NONE;
                if (highlights != null && !highlights.isEmpty()) {
                    // Pass 1: find selected square so Last move doesn't double-tint under Selected.
                    for (Object item : highlights) {
                        if (item == null) continue;
                        Object sqObj = v2Square(item);
                        if (suppressed != null && sqObj != null && suppressed.contains(sqObj)) continue;
                        Object typeObj = v2Type(item);
                        if (typeObj != null && selCls.equals(typeObj.getClass().getName())) {
                            selectedSq = Board.square(sqObj);
                        }
                    }

                    // Pass 2: draw stock Premove/Hint/Custom + custom Last move.
                    for (Object item : highlights) {
                        if (item == null) continue;
                        Object sqObj = v2Square(item);
                        if (suppressed != null && sqObj != null && suppressed.contains(sqObj)) continue;
                        int sq = Board.square(sqObj);
                        if (sq == Board.NONE) continue;
                        Object typeObj = v2Type(item);
                        if (typeObj == null) continue;
                        String typeName = typeObj.getClass().getName();
                        float left = Board.left(sq, flip, size);
                        float top = Board.top(sq, flip, size);

                        if (lastCls.equals(typeName)) {
                            if (showLast && sq != selectedSq) {
                                drawFillSquare(canvas, left, top, size, lastColor, opacity);
                            }
                        } else if (selCls.equals(typeName)) {
                            // Drawn on top in Pass 4.
                        } else if (premoveCls.equals(typeName)) {
                            drawRawRect(canvas, left, top, size, premoveColor(theme));
                        } else if (hintCls.equals(typeName)) {
                            drawRawRect(canvas, left, top, size, hintColor(theme));
                        } else if (customCls.equals(typeName)) {
                            int argb = parseCustomHighlight(typeObj);
                            if (argb != 0) drawRawRect(canvas, left, top, size, argb);
                        }
                    }
                }

                // Pass 3: Check highlight (drawn under Selected if player taps their checked king).
                int checkSq = checkedKingFromV2Position(position);
                if (checkSq != Board.NONE) {
                    drawCheckSquare(canvas, Board.left(checkSq, flip, size), Board.top(checkSq, flip, size),
                        size, checkColor, opacity);
                }

                // Pass 4: Selected square (Fill / Border / Glow).
                if (selectedSq != Board.NONE) {
                    drawSelectedSquare(canvas, Board.left(selectedSq, flip, size), Board.top(selectedSq, flip, size),
                        size, selColor, opacity, style);
                }
            } finally {
                canvas.restoreToCount(saved);
            }
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Custom v2 move highlights failed", throwable);
            return false;
        }
    }

    /** Draws a translucent fill square (Last move). Shared by live boards and Settings preview. */
    public static void drawFillSquare(Canvas canvas, float left, float top, float size, int color, int opacityPct) {
        int alpha = toAlpha(opacityPct);
        FILL.setColor((alpha << 24) | (color & 0x00FFFFFF));
        canvas.drawRect(left, top, left + size, top + size, FILL);
    }

    /** Draws the Selected square in Fill, Border, or static Glow style. Shared by live boards and preview. */
    public static void drawSelectedSquare(Canvas canvas, float left, float top, float size, int color,
                                          int opacityPct, int style) {
        int rgb = color & 0x00FFFFFF;
        int alpha = toAlpha(opacityPct);
        if (style == STYLE_BORDER) {
            int wash = Math.max(12, Math.round(alpha * 0.22f));
            FILL.setColor((wash << 24) | rgb);
            canvas.drawRect(left, top, left + size, top + size, FILL);

            float stroke = Math.max(2f, size * 0.085f);
            float half = stroke / 2f;
            int edgeAlpha = Math.max(195, Math.min(255, alpha + 90));
            STROKE.setStrokeWidth(stroke);
            STROKE.setColor((edgeAlpha << 24) | rgb);
            canvas.drawRect(left + half, top + half, left + size - half, top + size - half, STROKE);
        } else if (style == STYLE_GLOW) {
            int glowAlpha = Math.max(45, Math.min(230, Math.round(alpha * 1.15f)));
            GLOW.setShader(selectedGlowShader(rgb, glowAlpha, size));
            canvas.save();
            canvas.translate(left + size / 2f, top + size / 2f);
            canvas.drawRect(-size / 2f, -size / 2f, size / 2f, size / 2f, GLOW);
            canvas.restore();

            // Soft inner halo + crisp bright core edge, staying cleanly inside the square.
            float outerStroke = Math.max(3f, size * 0.13f);
            float outerHalf = outerStroke / 2f;
            STROKE.setStrokeWidth(outerStroke);
            STROKE.setColor((Math.round(glowAlpha * 0.36f) << 24) | rgb);
            canvas.drawRect(left + outerHalf, top + outerHalf, left + size - outerHalf, top + size - outerHalf, STROKE);

            float coreStroke = Math.max(2f, size * 0.055f);
            float coreHalf = coreStroke / 2f;
            int coreAlpha = Math.max(220, Math.min(255, alpha + 115));
            STROKE.setStrokeWidth(coreStroke);
            STROKE.setColor((coreAlpha << 24) | rgb);
            canvas.drawRect(left + coreHalf, top + coreHalf, left + size - coreHalf, top + size - coreHalf, STROKE);
        } else {
            drawFillSquare(canvas, left, top, size, color, opacityPct);
        }
    }

    /** Draws the Checked king square with a rich center-weighted radial tint. Shared by live boards and preview. */
    public static void drawCheckSquare(Canvas canvas, float left, float top, float size, int color, int opacityPct) {
        int rgb = color & 0x00FFFFFF;
        int centerAlpha = Math.min(255, Math.round(toAlpha(opacityPct) * 1.35f));
        GLOW.setShader(checkGlowShader(rgb, centerAlpha, size));
        canvas.save();
        canvas.translate(left + size / 2f, top + size / 2f);
        canvas.drawRect(-size / 2f, -size / 2f, size / 2f, size / 2f, GLOW);
        canvas.restore();
    }

    private static void drawRawRect(Canvas canvas, float left, float top, float size, int argb) {
        FILL.setColor(argb);
        canvas.drawRect(left, top, left + size, top + size, FILL);
    }

    private static RadialGradient selectedGlowShader(int rgb, int glowAlpha, float size) {
        if (cachedGlow != null && cachedGlowRgb == rgb && cachedGlowAlpha == glowAlpha
            && Math.abs(cachedGlowSize - size) < 0.5f) {
            return cachedGlow;
        }
        float radius = Math.max(1f, size * 0.72f);
        int centerA = Math.round(glowAlpha * 0.16f);
        int midA = Math.round(glowAlpha * 0.42f);
        int edgeA = Math.round(glowAlpha * 0.78f);
        cachedGlow = new RadialGradient(
            0f, 0f, radius,
            new int[]{(centerA << 24) | rgb, (midA << 24) | rgb, (edgeA << 24) | rgb},
            new float[]{0f, 0.55f, 1f},
            Shader.TileMode.CLAMP);
        cachedGlowRgb = rgb;
        cachedGlowAlpha = glowAlpha;
        cachedGlowSize = size;
        return cachedGlow;
    }

    private static RadialGradient checkGlowShader(int rgb, int centerAlpha, float size) {
        if (cachedCheck != null && cachedCheckRgb == rgb && cachedCheckAlpha == centerAlpha
            && Math.abs(cachedCheckSize - size) < 0.5f) {
            return cachedCheck;
        }
        float radius = Math.max(1f, size * 0.68f);
        int edgeA = Math.round(centerAlpha * 0.32f);
        cachedCheck = new RadialGradient(
            0f, 0f, radius,
            new int[]{(centerAlpha << 24) | rgb, (Math.round(centerAlpha * 0.72f) << 24) | rgb, (edgeA << 24) | rgb},
            new float[]{0f, 0.58f, 1f},
            Shader.TileMode.CLAMP);
        cachedCheckRgb = rgb;
        cachedCheckAlpha = centerAlpha;
        cachedCheckSize = size;
        return cachedCheck;
    }

    private static int checkedKingFromBoard(Object board) {
        if (board == null) return Board.NONE;
        if (lastBoardRef != null && lastBoardRef.get() == board) return lastBoardCheck;
        int check = checkedKing(Board.position(board));
        lastBoardRef = new WeakReference<>(board);
        lastBoardCheck = check;
        return check;
    }

    private static int checkedKingFromV2Position(Object position) {
        if (position == null) return Board.NONE;
        if (lastV2PosRef != null && lastV2PosRef.get() == position) return lastV2PosCheck;
        int check = Board.NONE;
        Object innerBoard = BoardViews.call(position, "getBoard");
        if (innerBoard != null) {
            check = checkedKing(Board.position(innerBoard));
        } else {
            char[] parsed = parseFenBoard(String.valueOf(position));
            if (parsed != null) check = checkedKing(parsed);
        }
        lastV2PosRef = new WeakReference<>(position);
        lastV2PosCheck = check;
        return check;
    }

    /** Finds whichever king (White or Black) is currently in check, or Board.NONE. */
    static int checkedKing(char[] position) {
        if (position == null) return Board.NONE;
        int blackKing = Board.checkedKing(position, true);
        if (blackKing != Board.NONE) return blackKing;
        return Board.checkedKing(position, false);
    }

    /** Parses the piece-placement section of a FEN embedded in StandardPosition.toString(). */
    static char[] parseFenBoard(String text) {
        if (text == null) return null;
        Matcher m = FEN_PATTERN.matcher(text);
        if (!m.find()) return null;
        String fen = m.group(1);
        int space = fen.indexOf(' ');
        String placement = space > 0 ? fen.substring(0, space) : fen;
        char[] board = new char[64];
        int rank = 7, file = 0;
        for (int i = 0; i < placement.length(); i++) {
            char ch = placement.charAt(i);
            if (ch == '/') {
                rank--;
                file = 0;
                if (rank < 0) break;
            } else if (ch >= '1' && ch <= '8') {
                file += ch - '0';
            } else if (file < 8) {
                board[file + 8 * rank] = ch;
                file++;
            }
        }
        return board;
    }

    private static void ensureV2Fields(Object item) {
        if (v2SquareField != null && v2TypeField != null) return;
        Field[] fields = item.getClass().getDeclaredFields();
        Field sqF = null, typeF = null;
        for (Field f : fields) {
            f.setAccessible(true);
            try {
                Object val = f.get(item);
                if (val == null) continue;
                String cls = val.getClass().getName();
                if (cls.equals(v2LastMoveClass()) || cls.equals(v2SelectedClass())
                    || cls.equals(v2PremoveClass()) || cls.equals(v2HintClass())
                    || cls.equals(v2CustomClass())) {
                    typeF = f;
                } else if (Board.square(val) != Board.NONE) {
                    sqF = f;
                }
            } catch (Throwable ignored) {}
        }
        if (sqF != null && typeF != null) {
            v2SquareField = sqF;
            v2TypeField = typeF;
        }
    }

    private static Object v2Square(Object item) {
        ensureV2Fields(item);
        if (v2SquareField == null) return null;
        try {
            return v2SquareField.get(item);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object v2Type(Object item) {
        ensureV2Fields(item);
        if (v2TypeField == null) return null;
        try {
            return v2TypeField.get(item);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void syncThemeColors(Object theme) {
        if (theme == null) return;
        if (lastThemeRef != null && lastThemeRef.get() == theme) return;
        String text = String.valueOf(theme);
        Matcher pm = PREMOVE_COLOR.matcher(text);
        if (pm.find()) lastPremoveColor = Integer.parseInt(pm.group(1));
        Matcher hm = HINT_COLOR.matcher(text);
        if (hm.find()) lastHintColor = Integer.parseInt(hm.group(1));
        lastThemeRef = new WeakReference<>(theme);
    }

    private static int premoveColor(Object theme) {
        syncThemeColors(theme);
        return lastPremoveColor;
    }

    private static int hintColor(Object theme) {
        syncThemeColors(theme);
        return lastHintColor;
    }

    private static int parseCustomHighlight(Object custom) {
        Matcher m = CUSTOM_HL.matcher(String.valueOf(custom));
        if (!m.find()) return 0;
        int color = Integer.parseInt(m.group(1));
        float op = Float.parseFloat(m.group(2));
        int alpha = clamp(Math.round(Math.max(0f, Math.min(1f, op)) * 255f), 0, 255);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static int toAlpha(int opacityPct) {
        return Math.round(255f * clamp(opacityPct, MIN_OPACITY, MAX_OPACITY) / 100f);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
