package app.turboready.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Draws the engine panel that replaces the song picture in Android Auto, the notification and the
 * lock screen while it is switched on.
 *
 *   TURBOREADY
 *   ╭───────╮      a 270° ring in the state colour: warm-up progress to the "ready" temperature,
 *   │  OIL  │      or the turbo countdown draining.
 *   │  85°  │      big number: oil (or coolant) °C, or the seconds left of the countdown
 *   │ PUSH  │      state word in the state colour
 *   ╰─   ─╯
 *   85°   82°   1.4 bar        oil · coolant · boost (peak boost during the cooldown)
 *
 * Everything that must be readable in the small Android Auto card is large: the ring and the
 * number. The details below are for the bigger views. Plain Canvas drawing, no resources.
 */
final class TurboPanel {
    static final int SIZE = 480;

    private static final int BG = 0xFF101114;
    private static final int TRACK = 0xFF24262B;
    private static final int TEXT = 0xFFF4F4F5;
    private static final int MUTED = 0xFF8C9099;
    private static final int FAINT = 0xFF5F636B;

    private TurboPanel() {
    }

    /** A new SIZE × SIZE bitmap for [p], which must be usable. */
    static Bitmap render(TurboText.Payload p) {
        return render(p, SIZE, true);
    }

    /**
     * A new [px] × [px] bitmap (the in-app player cover is bigger than the Android Auto card).
     * [brand] = the "TURBOREADY" line at the top; the in-app player has its switch there instead.
     */
    static Bitmap render(TurboText.Payload p, int px, boolean brandOn) {
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(BG);
        c.scale(px / (float) SIZE, px / (float) SIZE);
        int accent = p.color != 0 ? (p.color | 0xFF000000) : 0xFF2E9D3A;

        float cx = SIZE / 2f, cy = 232f, r = 156f;

        // Brand line.
        boolean brandLine = brandOn;
        Paint brand = text(17f, FAINT, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        brand.setLetterSpacing(0.32f);
        if (brandLine) c.drawText("TURBOREADY", cx, 42f, brand);

        // Ring: track, then progress in the state colour. Opening at the bottom for the stats row.
        RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(26f);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setColor(TRACK);
        c.drawArc(oval, 135f, 270f, false, ring);
        float progress = progress(p);
        if (progress > 0.005f) {
            ring.setColor(accent);
            c.drawArc(oval, 135f, 270f * progress, false, ring);
        }

        boolean cooling = "COOLDOWN".equals(p.state) && p.cooldownSec != null;
        boolean done = "DONE".equals(p.state);

        if (done) {
            // A check mark and the "safe to switch off" words.
            Paint check = new Paint(Paint.ANTI_ALIAS_FLAG);
            check.setStyle(Paint.Style.STROKE);
            check.setStrokeWidth(20f);
            check.setStrokeCap(Paint.Cap.ROUND);
            check.setStrokeJoin(Paint.Join.ROUND);
            check.setColor(accent);
            Path path = new Path();
            path.moveTo(cx - 56f, cy - 6f);
            path.lineTo(cx - 14f, cy + 36f);
            path.lineTo(cx + 62f, cy - 46f);
            c.drawPath(path, check);
            // "SAFE TO SWITCH OFF" does not fit on one line inside the ring: two lines.
            String[] lines = twoLines(p.label, 24f, 0.08f, 220f);
            for (int i = 0; i < lines.length; i++) {
                Paint word = fitted(lines[i], 24f, 0.08f, accent, bold(), 220f);
                c.drawText(lines[i], cx, cy + (lines.length == 1 ? 96f : 84f + i * 32f), word);
            }
        } else {
            String caption = cooling ? "TURBO" : ("COOL".equals(p.source) ? "COOLANT" : "OIL");
            Paint cap = text(19f, MUTED, Typeface.create("sans-serif-medium", Typeface.NORMAL));
            cap.setLetterSpacing(0.24f);
            c.drawText(caption, cx, cy - 62f, cap);

            String big = cooling ? String.valueOf(p.cooldownSec) : (p.temp == null ? "—" : String.valueOf(p.temp));
            String unit = cooling ? "s" : "°";
            Paint num = text(124f, TEXT, Typeface.create("sans-serif-medium", Typeface.NORMAL));
            num.setTextAlign(Paint.Align.LEFT);
            num.setLetterSpacing(-0.02f);
            Paint unitPaint = text(cooling ? 44f : 60f, MUTED, Typeface.create("sans-serif", Typeface.NORMAL));
            unitPaint.setTextAlign(Paint.Align.LEFT);
            float wNum = num.measureText(big), wUnit = unitPaint.measureText(unit) + 4f;
            float x = cx - (wNum + wUnit) / 2f;
            float base = cy + 40f;
            c.drawText(big, x, base, num);
            c.drawText(unit, x + wNum + 4f, cooling ? base : base - 52f, unitPaint);

            String state = cooling ? "COOLING" : p.label;
            Paint word = fitted(state, 28f, 0.14f, accent, bold(), 230f);
            c.drawText(state, cx, cy + 92f, word);
        }

        // Stats row: oil, coolant, boost. During the cooldown the boost column shows the peak.
        boolean peak = cooling || done;
        Integer boost = peak && p.boostPeakCbar != null ? p.boostPeakCbar : p.boostCbar;
        stat(c, 92f, deg(p.oil), "OIL");
        stat(c, cx, deg(p.coolant), "COOLANT");
        stat(c, SIZE - 92f, boost == null ? "—" : bar(boost), peak ? "PEAK BOOST" : "BOOST");
        return bmp;
    }

    /** 0..1: warm-up towards the ready temperature, the countdown left, or full when ready/done. */
    static float progress(TurboText.Payload p) {
        if ("COOLDOWN".equals(p.state) && p.cooldownSec != null) {
            int total = p.cooldownTotal != null && p.cooldownTotal > 0 ? p.cooldownTotal : 90;
            return clamp(p.cooldownSec / (float) total);
        }
        if ("READY".equals(p.state) || "DONE".equals(p.state)) return 1f;
        if (p.temp == null) return 0f;
        int ready = p.readyAt != null && p.readyAt > 30 ? p.readyAt : 80;
        return clamp((p.temp - 20f) / (ready - 20f));
    }

    private static void stat(Canvas c, float x, String value, String label) {
        Paint v = text(30f, TEXT, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        c.drawText(value, x, 432f, v);
        Paint l = text(13f, MUTED, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        l.setLetterSpacing(0.18f);
        c.drawText(label, x, 456f, l);
    }

    private static String deg(Integer t) {
        return t == null ? "—" : t + "°";
    }

    private static String bar(int cbar) {
        int tenths = Math.round(cbar / 10f);
        return (tenths / 10) + "." + (tenths % 10) + " bar";
    }

    private static Paint text(float size, int color, Typeface tf) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setTextSize(size);
        p.setColor(color);
        p.setTypeface(tf);
        p.setTextAlign(Paint.Align.CENTER);
        return p;
    }

    /** Text paint whose size shrinks until [s] fits [maxWidth]. */
    private static Paint fitted(String s, float size, float spacing, int color, Typeface tf, float maxWidth) {
        Paint p = text(size, color, tf);
        p.setLetterSpacing(spacing);
        while (p.getTextSize() > 12f && p.measureText(s) > maxWidth) p.setTextSize(p.getTextSize() - 1f);
        return p;
    }

    /** [s] as one line if it fits [maxWidth], else split at the space nearest the middle. */
    private static String[] twoLines(String s, float size, float spacing, float maxWidth) {
        Paint p = text(size, 0, bold());
        p.setLetterSpacing(spacing);
        if (p.measureText(s) <= maxWidth || s.indexOf(' ') < 0) return new String[]{s};
        int mid = s.length() / 2, best = -1;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == ' ' && (best < 0 || Math.abs(i - mid) < Math.abs(best - mid))) best = i;
        }
        return new String[]{s.substring(0, best), s.substring(best + 1)};
    }

    private static Typeface bold() {
        return Typeface.create("sans-serif", Typeface.BOLD);
    }

    private static float clamp(float f) {
        return Math.max(0f, Math.min(1f, f));
    }
}
