package app.zaxor.extension.maps;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ReplacementSpan;

/**
 * Color-coded horizontal EV arrival battery pill with percentage drawn inside
 * (green >= 50%, amber 20-49%, red < 20%), replacing Maps' side-by-side icon + text.
 * Runtime-toggleable via Customization Hub and respects Master Pause.
 */
public final class MapsEvBatteryIcon {
    private static final String MAPS_UNKNOWN_DIGITS = "2147483648";
    private static final int LOWEST = -99;
    private static final int HIGHEST = 100;

    private MapsEvBatteryIcon() {}

    public static CharSequence arrivalText(Object icon, CharSequence text) {
        try {
            if (text == null || isOurs(text) || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.EV_BATTERY_ICON) {
                return text;
            }
            int level = parsePercentLevel(text);
            if (level == Integer.MIN_VALUE || isMapsUnknown(text)) return text;
            SpannableString span = new SpannableString(text);
            span.setSpan(new BatteryPillSpan(level), 0, span.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ZaxorMapsPrefs.recordHit("ev_battery.pill");
            return span;
        } catch (Throwable ignored) {
            return text;
        }
    }

    public static Object arrivalIcon(Object icon, CharSequence text) {
        try {
            return isOurs(text) ? null : icon;
        } catch (Throwable ignored) {
            return icon;
        }
    }

    private static boolean isOurs(CharSequence text) {
        if (!(text instanceof Spanned)) return false;
        Spanned s = (Spanned) text;
        return s.getSpans(0, s.length(), BatteryPillSpan.class).length > 0;
    }

    /** Pure-Java parser for Maps' percentage text (e.g. "66%", "-5%"), rejecting sentences. */
    static int parsePercentLevel(CharSequence text) {
        if (text == null || text.length() == 0) return Integer.MIN_VALUE;
        int value = 0, digits = 0, runs = 0;
        boolean negative = false, inRun = false, minusBefore = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int d = Character.digit(c, 10);
            if (d >= 0) {
                if (!inRun) {
                    runs++;
                    if (runs > 1) return Integer.MIN_VALUE;
                    negative = minusBefore;
                    inRun = true;
                }
                if (++digits > 3) return Integer.MIN_VALUE;
                value = value * 10 + d;
            } else {
                if (Character.isLetter(c)) return Integer.MIN_VALUE;
                inRun = false;
                if (runs == 0 && (c == '-' || c == '\u2212')) minusBefore = true;
            }
        }
        if (runs != 1) return Integer.MIN_VALUE;
        int level = negative ? -value : value;
        return (level < LOWEST || level > HIGHEST) ? Integer.MIN_VALUE : level;
    }

    static boolean isMapsUnknown(CharSequence text) {
        if (text == null) return false;
        StringBuilder digits = new StringBuilder(MAPS_UNKNOWN_DIGITS.length());
        for (int i = 0; i < text.length(); i++) {
            int d = Character.digit(text.charAt(i), 10);
            if (d < 0) continue;
            if (digits.length() == MAPS_UNKNOWN_DIGITS.length()) return false;
            digits.append((char) ('0' + d));
        }
        return MAPS_UNKNOWN_DIGITS.contentEquals(digits);
    }

    static int colorForLevel(int level) {
        if (level >= 50) return 0xFF1E8E3E; // Material Green 700
        if (level >= 20) return 0xFFE37400; // Material Amber 800
        return 0xFFD93025; // Material Red 600
    }

    private static final class BatteryPillSpan extends ReplacementSpan {
        private final int level;
        private final String label;

        BatteryPillSpan(int level) {
            this.level = level;
            this.label = level + "%";
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            float h = Math.max(12f, paint.getTextSize() * 1.15f);
            float bodyW = Math.max(h * 1.95f, paint.measureText(label) * 0.85f + h * 0.55f);
            float tipW = Math.max(2f, h * 0.14f);
            return Math.round(bodyW + tipW + h * 0.2f);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end,
                         float x, int top, int y, int bottom, Paint paint) {
            Paint.FontMetrics fm = paint.getFontMetrics();
            float h = Math.max(12f, (fm.descent - fm.ascent) * 0.92f);
            float cy = y + (fm.ascent + fm.descent) * 0.5f;
            float rectTop = cy - h * 0.5f;
            float rectBottom = cy + h * 0.5f;
            float stroke = Math.max(1.5f, h * 0.09f);
            float radius = h * 0.22f;

            Paint textPaint = new Paint(paint);
            textPaint.setTypeface(Typeface.create(paint.getTypeface(), Typeface.BOLD));
            textPaint.setTextSize(h * 0.62f);
            float textW = textPaint.measureText(label);
            float bodyW = Math.max(h * 1.95f, textW + h * 0.55f);
            float tipW = Math.max(2f, h * 0.14f);
            float tipH = h * 0.44f;

            int accent = colorForLevel(level);
            RectF body = new RectF(x + stroke * 0.5f, rectTop + stroke * 0.5f,
                    x + bodyW - stroke * 0.5f, rectBottom - stroke * 0.5f);

            // Background fill
            Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0x33000000);
            canvas.drawRoundRect(body, radius, radius, fillPaint);

            // Level fill
            float fraction = Math.max(0f, Math.min(1f, level / 100f));
            if (fraction > 0f) {
                float fillRight = body.left + body.width() * fraction;
                fillPaint.setColor(accent);
                canvas.save();
                canvas.clipRect(body.left, body.top, fillRight, body.bottom);
                canvas.drawRoundRect(body, radius, radius, fillPaint);
                canvas.restore();
            }

            // Outline
            Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(stroke);
            strokePaint.setColor(accent);
            canvas.drawRoundRect(body, radius, radius, strokePaint);

            // Battery terminal nub
            Paint tipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            tipPaint.setStyle(Paint.Style.FILL);
            tipPaint.setColor(accent);
            RectF tip = new RectF(x + bodyW, cy - tipH * 0.5f, x + bodyW + tipW, cy + tipH * 0.5f);
            canvas.drawRoundRect(tip, tipW * 0.5f, tipW * 0.5f, tipPaint);

            // Centered percentage label
            Rect bounds = new Rect();
            textPaint.getTextBounds(label, 0, label.length(), bounds);
            textPaint.setColor(0xFFFFFFFF);
            float tx = x + (bodyW - textW) * 0.5f;
            float ty = cy - bounds.exactCenterY();
            canvas.drawText(label, tx, ty, textPaint);
        }
    }
}
