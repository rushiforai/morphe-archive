package app.template.extension.runna;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import java.util.List;
import java.util.Map;

/**
 * Miniature of the share gradient overlay, repainted in a candidate overlay
 * palette.
 *
 * <p>It mirrors the composition of the real
 * {@code assets_skiasvgs_shareyourrun_gradient}: a dark page, two soft accent
 * blobs (the teal and the coral ellipse) and a light text band. The colours are
 * taken from the candidate table, so a palette can be judged by what it does to
 * the artwork instead of by a list of hex values.</p>
 */
public final class RunnaOverlayPreviewView extends View {
    private final String table;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private boolean selected;

    private int dark = RunnaColourMath.parseHex("#161616");
    private int card = RunnaColourMath.parseHex("#313131");
    private int light = RunnaColourMath.parseHex("#EDEEEF");
    private int white = 0xFFFFFFFF;
    private int accentA = RunnaColourMath.parseHex("#35CCB6");
    private int accentB = RunnaColourMath.parseHex("#F07561");

    public RunnaOverlayPreviewView(Context context, String table) {
        super(context);
        this.table = table;
        apply();
    }

    /** Repaints the miniature from a candidate table. */
    private void apply() {
        RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
        if (parsed == null) return;
        RunnaOverlayColours.Table defaults = RunnaOverlayColours.parse(
                RunnaOverlayRuntime.presetTable("Match app theme"));
        Map<String, String> mapping = parsed.mappingFor(null);
        Map<String, String> fallback = defaults == null
                ? java.util.Collections.emptyMap() : defaults.global;
        dark = mapped(mapping, fallback, "#161616");
        card = mapped(mapping, fallback, "#313131");
        light = mapped(mapping, fallback, "#EDEEEF");
        white = mapped(mapping, fallback, "#FFFFFF");
        accentA = mapped(mapping, fallback, "#35CCB6");
        accentB = mapped(mapping, fallback, "#F07561");
        invalidate();
    }

    private static int mapped(Map<String, String> mapping, Map<String, String> fallback, String key) {
        String value = mapping.get(key);
        if (value == null) value = fallback.get(key);
        if (value == null) return stockColour(key);
        int colour = RunnaColourMath.parseHex(value);
        return colour == RunnaColourMath.INVALID ? stockColour(key) : colour;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    /** The five colours the miniature paints with, for the swatch strip. */
    public int[] swatches() {
        return new int[] {dark, card, light, accentA, accentB};
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0) return;
        float radius = dp(12);
        float unit = width / 100f;

        paint.setShader(null);
        paint.setColor(dark);
        rect.set(0, 0, width, height);
        canvas.drawRoundRect(rect, radius, radius, paint);

        // The two soft accent blobs, as translucent circles.
        paint.setColor(withAlpha(accentA, 0x66));
        canvas.drawCircle(unit * 70, unit * 92, unit * 34, paint);
        paint.setColor(withAlpha(accentB, 0x55));
        canvas.drawCircle(unit * 16, unit * 60, unit * 30, paint);

        // The card the artwork sits on.
        paint.setColor(card);
        canvas.drawRoundRect(rect(unit * 10, unit * 34, unit * 90, unit * 74),
                dp(6), dp(6), paint);

        // Text band over the gradient.
        paint.setShader(new LinearGradient(0, unit * 38, width, unit * 60,
                withAlpha(light, 0xE6), withAlpha(white, 0x33), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect(unit * 16, unit * 38, unit * 84, unit * 42),
                dp(2), dp(2), paint);
        paint.setShader(null);
        paint.setColor(withAlpha(white, 0x88));
        canvas.drawRoundRect(rect(unit * 16, unit * 46, unit * 60, unit * 47.5f), dp(1), dp(1), paint);
        canvas.drawRoundRect(rect(unit * 16, unit * 51, unit * 72, unit * 52.5f), dp(1), dp(1), paint);

        if (selected) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(accentA);
            canvas.drawRoundRect(rect(dp(1), dp(1), width - dp(1), height - dp(1)),
                    radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private RectF rect(float left, float top, float right, float bottom) {
        rect.set(left, top, right, bottom);
        return rect;
    }

    private static int withAlpha(int colour, int alpha) {
        return (alpha << 24) | (colour & 0x00FFFFFF);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static int stockColour(String key) {
        int colour = RunnaColourMath.parseHex(key);
        return colour == RunnaColourMath.INVALID ? 0xFF808080 : colour;
    }

    /** Exposed for the tests: the colours a candidate table produces. */
    static List<String> debugColours(String table) {
        int[] colours = new RunnaOverlayPreviewView(null, table).swatches();
        return java.util.Arrays.asList(
                RunnaColourMath.toHex(colours[0]), RunnaColourMath.toHex(colours[1]),
                RunnaColourMath.toHex(colours[2]), RunnaColourMath.toHex(colours[3]),
                RunnaColourMath.toHex(colours[4]));
    }
}