package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Compact, calm preview of the Library list card and native Mini Player.
 * No blur, gradients, glow, or interactive playback controls are used here.
 */
public final class LibraryThemePreviewView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private String theme = "dynamic_matte";
    private int artworkAccent = Color.rgb(111, 128, 151);

    public LibraryThemePreviewView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setTheme(String preset, int accent) {
        theme = preset == null ? "dynamic_matte" : preset;
        artworkAccent = accent;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0.0f || h <= 0.0f) return;

        int cardColor = surfaceColor();
        int thumbColor = Color.rgb(31, 39, 51);
        int dividerColor = Color.rgb(34, 42, 53);
        int miniColor = mix(cardColor, Color.rgb(36, 45, 57), 0.40f);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(10, 14, 20));
        canvas.drawRect(0, 0, w, h, paint);

        float side = dp(8);
        rect.set(side, dp(7), w - side, h - dp(38));
        float cardRadius = dp(13);
        paint.setColor(cardColor);
        canvas.drawRoundRect(rect, cardRadius, cardRadius, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(dp(11));
        paint.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.BOLD
        ));
        canvas.drawText("Tracks", rect.left + dp(11), rect.top + dp(17), paint);

        paint.setColor(Color.argb(190, 211, 218, 228));
        paint.setTextSize(dp(8));
        paint.setTypeface(android.graphics.Typeface.create(
            "sans-serif", android.graphics.Typeface.NORMAL
        ));
        canvas.drawText("Name", rect.left + dp(11), rect.top + dp(29), paint);

        String[] titles = {"Night Changes", "Till I Collapse", "Midnight Drive"};
        String[] artists = {"Unknown", "Eminem, Nate Dogg", "George Wassouf"};
        float rowTop = rect.top + dp(34);
        float rowHeight = dp(22);
        for (int i = 0; i < titles.length; i++) {
            float top = rowTop + i * rowHeight;
            float artSize = dp(16);
            rect.set(cardRadius * 0.0f + side + dp(8), top + dp(1),
                side + dp(8) + artSize, top + dp(1) + artSize);
            paint.setColor(thumbColor);
            canvas.drawRoundRect(rect, dp(3), dp(3), paint);
            drawNote(canvas, rect.centerX(), rect.centerY(), dp(5));

            float textX = side + dp(31);
            paint.setColor(Color.WHITE);
            paint.setTextSize(dp(8.6f));
            paint.setTypeface(android.graphics.Typeface.create(
                "sans-serif-medium", android.graphics.Typeface.NORMAL
            ));
            canvas.drawText(titles[i], textX, top + dp(8), paint);

            paint.setColor(Color.rgb(150, 159, 172));
            paint.setTextSize(dp(7.5f));
            paint.setTypeface(android.graphics.Typeface.create(
                "sans-serif", android.graphics.Typeface.NORMAL
            ));
            canvas.drawText(artists[i], textX, top + dp(17), paint);

            if (i < titles.length - 1) {
                paint.setColor(dividerColor);
                canvas.drawRect(textX, top + rowHeight - dp(1),
                    w - side - dp(9), top + rowHeight, paint);
            }
        }

        rect.set(side, h - dp(33), w - side, h - dp(4));
        paint.setColor(miniColor);
        canvas.drawRoundRect(rect, dp(14), dp(14), paint);

        float coverLeft = rect.left + dp(7);
        float coverTop = rect.centerY() - dp(8);
        rect.set(coverLeft, coverTop, coverLeft + dp(16), coverTop + dp(16));
        paint.setColor(mix(thumbColor, artworkAccent, 0.18f));
        canvas.drawRoundRect(rect, dp(3), dp(3), paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(dp(8));
        paint.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.BOLD
        ));
        canvas.drawText("Wassouf · Khesert Koul", coverLeft + dp(21),
            h - dp(18), paint);
        paint.setColor(Color.rgb(158, 168, 181));
        paint.setTextSize(dp(7));
        canvas.drawText("George Wassouf", coverLeft + dp(21),
            h - dp(9), paint);

        float controlX = w - dp(29);
        float controlY = h - dp(18);
        paint.setColor(thumbColor);
        canvas.drawCircle(controlX, controlY, dp(8), paint);
        paint.setColor(Color.WHITE);
        PathDraw.drawPlay(canvas, paint, controlX, controlY, dp(3.2f));
    }

    private int surfaceColor() {
        if ("charcoal_matte".equals(theme)) return Color.rgb(20, 26, 34);
        if ("midnight".equals(theme)) return Color.rgb(16, 22, 34);
        if ("warm_dark".equals(theme)) return Color.rgb(26, 22, 20);
        if ("deep_forest".equals(theme)) return Color.rgb(17, 27, 22);
        if ("amoled_black".equals(theme)) return Color.BLACK;
        return mix(Color.rgb(17, 22, 30), artworkAccent, 0.10f);
    }

    private static int mix(int base, int accent, float amount) {
        float a = Math.max(0.0f, Math.min(1.0f, amount));
        float b = 1.0f - a;
        return Color.rgb(
            Math.round(Color.red(base) * b + Color.red(accent) * a),
            Math.round(Color.green(base) * b + Color.green(accent) * a),
            Math.round(Color.blue(base) * b + Color.blue(accent) * a)
        );
    }

    private void drawNote(Canvas canvas, float x, float y, float size) {
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(dp(1.5f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(x + size * 0.35f, y - size, x + size * 0.35f,
            y + size * 0.45f, paint);
        canvas.drawLine(x + size * 0.35f, y - size, x + size,
            y - size * 1.25f, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(x - size * 0.05f, y + size * 0.55f, size * 0.42f, paint);
        paint.setStrokeWidth(1.0f);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static final class PathDraw {
        static void drawPlay(Canvas canvas, Paint paint, float x, float y, float size) {
            paint.setStyle(Paint.Style.FILL);
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(x - size * 0.65f, y - size);
            path.lineTo(x + size, y);
            path.lineTo(x - size * 0.65f, y + size);
            path.close();
            canvas.drawPath(path, paint);
        }
    }
}
