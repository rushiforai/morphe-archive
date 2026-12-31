package app.showshin.extension.chesscom.board;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import java.util.Collections;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.arcade.Arcade;

/**
 * Custom legal-move dots and capture rings for both v1 and v2 boards, plus the shared legal-move
 * hint dispatcher (Arcade takes priority when enabled).
 */
public final class MoveDots {
    public static final int DEFAULT_COLOR = 0xFF3D9BE9;
    public static final int DEFAULT_OPACITY = 70;
    public static final int DEFAULT_SIZE = 100;
    public static final int DEFAULT_GLOW = 0;

    public static final int MIN_OPACITY = 10;
    public static final int MAX_OPACITY = 100;
    public static final int MIN_SIZE = 50;
    public static final int MAX_SIZE = 150;
    public static final int MIN_GLOW = 0;
    public static final int MAX_GLOW = 100;

    public static final String[][] PRESETS = {
        {"Ocean", "#3D9BE9"},
        {"Green", "#81B64C"},
        {"Cyan", "#38DCFF"},
        {"Gold", "#E5B53B"},
        {"Ruby", "#E25858"},
        {"Purple", "#9B6BDF"},
        {"White", "#FFFFFF"},
        {"Black", "#000000"},
    };

    private static final String ENABLED = "move_dots_enabled";
    private static final String COLOR = "move_dots_color";
    private static final String OPACITY = "move_dots_opacity";
    private static final String SIZE = "move_dots_size";
    private static final String GLOW = "move_dots_glow";

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint RING = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint HALO = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        FILL.setStyle(Paint.Style.FILL);
        RING.setStyle(Paint.Style.STROKE);
        HALO.setStyle(Paint.Style.FILL);
    }

    private static Object hintsPainter;
    private static Canvas hintsCanvas;
    private static boolean hintsFlip;
    private static float hintsSize;

    // Cached radial gradient for dot glow (centred at 0,0; translated per square).
    private static RadialGradient cachedGlow;
    private static int cachedGlowColor, cachedGlowAlpha;
    private static float cachedGlowInner, cachedGlowOuter;

    private MoveDots() {}

    public static boolean enabled() {
        SharedPreferences prefs = Features.preferences();
        return Features.boardColorsPatched() && prefs != null && prefs.getBoolean(ENABLED, false);
    }

    public static void setEnabled(boolean on) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putBoolean(ENABLED, on).apply();
    }

    public static int color() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? DEFAULT_COLOR : (prefs.getInt(COLOR, DEFAULT_COLOR) | 0xFF000000);
    }

    public static void setColor(int color) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(COLOR, color | 0xFF000000).apply();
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

    public static int size() {
        SharedPreferences prefs = Features.preferences();
        int value = prefs == null ? DEFAULT_SIZE : prefs.getInt(SIZE, DEFAULT_SIZE);
        return clamp(value, MIN_SIZE, MAX_SIZE);
    }

    public static void setSize(int size) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(SIZE, clamp(size, MIN_SIZE, MAX_SIZE)).apply();
    }

    public static int glow() {
        SharedPreferences prefs = Features.preferences();
        int value = prefs == null ? DEFAULT_GLOW : prefs.getInt(GLOW, DEFAULT_GLOW);
        return clamp(value, MIN_GLOW, MAX_GLOW);
    }

    public static void setGlow(int glow) {
        SharedPreferences prefs = Features.preferences();
        if (prefs != null) prefs.edit().putInt(GLOW, clamp(glow, MIN_GLOW, MAX_GLOW)).apply();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /** True when either Arcade or Custom move dots wants to draw legal-move hints. */
    public static boolean hasCustomHints() {
        return Arcade.enabled() || enabled();
    }

    /** v1 non-inlined painter hook. */
    public static boolean drawHints(Object show, Object hints, Canvas canvas, boolean flip, float size, Object painter) {
        if (Arcade.enabled()) return Arcade.drawHints(show, hints, canvas, flip, size, painter);
        if (!enabled()) return false;
        return drawCustomHints(show, hints, canvas, flip, size);
    }

    /** v1 R8-inlined painter frame capture (4.10.23+). */
    public static void hintsFrame(Object painter, Canvas canvas, boolean flip, float unused, float size) {
        if (!hasCustomHints()) return;
        hintsPainter = painter;
        hintsCanvas = canvas;
        hintsFlip = flip;
        hintsSize = size;
    }

    /** v1 R8-inlined painter iterable hook: return empty list once custom hints are drawn. */
    public static Object hints(Object hints) {
        Canvas canvas = hintsCanvas;
        Object painter = hintsPainter;
        hintsCanvas = null;
        hintsPainter = null;
        if (canvas == null || !hasCustomHints()) return hints;
        try {
            if (Arcade.enabled()) {
                if (Arcade.drawHints(Boolean.TRUE, hints, canvas, hintsFlip, hintsSize, painter)) {
                    return Collections.emptyList();
                }
                return hints;
            }
            if (enabled() && drawCustomHints(Boolean.TRUE, hints, canvas, hintsFlip, hintsSize)) {
                return Collections.emptyList();
            }
        } catch (Throwable throwable) {
            Utils.logError("Move dots hints failed", throwable);
        }
        return hints;
    }

    /** v2 board legal-move view hook (e.g. Rated Puzzles, Bot v2). */
    public static boolean drawV2Hints(View view, Canvas canvas, boolean flip, float size, Object hints) {
        if (canvas == null || size <= 0f || !hasCustomHints()) return false;
        if (Arcade.enabled()) return Arcade.drawV2Hints(view, canvas, flip, size, hints);
        if (!enabled()) return false;
        return drawCustomHints(Boolean.TRUE, hints, canvas, flip, size);
    }

    private static boolean drawCustomHints(Object show, Object hints, Canvas canvas, boolean flip, float size) {
        if (canvas == null || size <= 0f) return false;
        if (!Boolean.TRUE.equals(show) || !(hints instanceof Iterable)) return true;
        int color = color();
        int opacity = opacity();
        int sizePct = size();
        int glowPct = glow();
        try {
            for (Object item : (Iterable<?>) hints) {
                int hint = Board.hint(item);
                if (hint == Board.NONE) continue;
                boolean capture = hint < 0;
                int square = capture ? -1 - hint : hint;
                float left = Board.left(square, flip, size);
                float top = Board.top(square, flip, size);
                drawSquareHint(canvas, left, top, size, capture, color, opacity, sizePct, glowPct);
            }
            return true;
        } catch (Throwable throwable) {
            Utils.logError("Custom move dots draw failed", throwable);
            return false;
        }
    }

    /** Draws one dot or capture ring on a square; shared by live boards and the Settings preview. */
    public static void drawSquareHint(Canvas canvas, float left, float top, float squareSize, boolean capture,
                                      int rgbColor, int opacityPct, int sizePct, int glowPct) {
        float cx = left + squareSize / 2f;
        float cy = top + squareSize / 2f;
        int rgb = rgbColor & 0x00FFFFFF;
        int alpha = Math.round(255f * clamp(opacityPct, MIN_OPACITY, MAX_OPACITY) / 100f);
        float scale = clamp(sizePct, MIN_SIZE, MAX_SIZE) / 100f;
        float glowF = clamp(glowPct, MIN_GLOW, MAX_GLOW) / 100f;

        if (!capture) {
            float radius = Math.min(squareSize * 0.42f, squareSize * 0.165f * scale);
            if (glowF > 0f) {
                float outer = Math.min(squareSize * 0.50f, radius + squareSize * (0.08f + 0.18f * glowF));
                int glowAlpha = Math.max(1, Math.round(alpha * 0.65f * glowF));
                HALO.setShader(glowShader(rgb, glowAlpha, radius, outer));
                canvas.save();
                canvas.translate(cx, cy);
                canvas.drawCircle(0f, 0f, outer, HALO);
                canvas.restore();
            }
            FILL.setColor((alpha << 24) | rgb);
            canvas.drawCircle(cx, cy, radius, FILL);
        } else {
            float stroke = Math.min(squareSize * 0.16f, squareSize * 0.085f * scale);
            float ringR = squareSize * 0.46f - stroke / 2f;
            if (glowF > 0f) {
                int outerAlpha = Math.round(alpha * 0.22f * glowF);
                int innerAlpha = Math.round(alpha * 0.40f * glowF);
                RING.setStrokeWidth(stroke * (1.85f + 0.85f * glowF));
                RING.setColor((outerAlpha << 24) | rgb);
                canvas.drawCircle(cx, cy, ringR, RING);
                RING.setStrokeWidth(stroke * (1.35f + 0.40f * glowF));
                RING.setColor((innerAlpha << 24) | rgb);
                canvas.drawCircle(cx, cy, ringR, RING);
            }
            RING.setStrokeWidth(stroke);
            RING.setColor((alpha << 24) | rgb);
            canvas.drawCircle(cx, cy, ringR, RING);
        }
    }

    private static RadialGradient glowShader(int rgb, int glowAlpha, float inner, float outer) {
        if (cachedGlow != null && cachedGlowColor == rgb && cachedGlowAlpha == glowAlpha
            && Math.abs(cachedGlowInner - inner) < 0.5f && Math.abs(cachedGlowOuter - outer) < 0.5f) {
            return cachedGlow;
        }
        float stop = outer > 0f ? Math.min(0.85f, Math.max(0.1f, inner / outer)) : 0.4f;
        cachedGlow = new RadialGradient(
            0f, 0f, Math.max(1f, outer),
            new int[]{(glowAlpha << 24) | rgb, (glowAlpha << 24) | rgb, rgb},
            new float[]{0f, stop, 1f},
            Shader.TileMode.CLAMP);
        cachedGlowColor = rgb;
        cachedGlowAlpha = glowAlpha;
        cachedGlowInner = inner;
        cachedGlowOuter = outer;
        return cachedGlow;
    }

    /** Formats a colour as #RRGGBB. */
    public static String hex(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    public static int parseColor(String hex) {
        return Color.parseColor(hex) | 0xFF000000;
    }
}
