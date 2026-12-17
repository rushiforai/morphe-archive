package app.template.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Renders crisp, anti-aliased Clue-native Cycle Ring and Phase Timeline Bar bitmaps for
 * RemoteViews home-screen widgets at exact target aspect ratios.
 */
@SuppressWarnings("unused")
public class ClueWidgetGraphs {

    private static final class GraphColors {
        final int track;
        final int period;
        final int fertile;
        final int ovulation;
        final int pms;
        final int textPrimary;
        final int textMuted;
        final int markerHalo;

        GraphColors(String theme) {
            if ("amoled".equals(theme)) {
                track = 0x29FFFFFF;
                period = 0xFFFF6B6E;
                fertile = 0xFF5CC8E8;
                ovulation = 0xFFA4EAFF;
                pms = 0xFFC09BFF;
                textPrimary = 0xFFFFFFFF;
                textMuted = 0xA8FFFFFF;
                markerHalo = 0xFF000000;
            } else if ("dark".equals(theme) || "transparent".equals(theme)) {
                track = 0x2EFFFFFF;
                period = 0xFFFF6B6E;
                fertile = 0xFF5CC8E8;
                ovulation = 0xFFA4EAFF;
                pms = 0xFFC09BFF;
                textPrimary = 0xFFFCFCF8;
                textMuted = 0xA8FCFCF8;
                markerHalo = "transparent".equals(theme) ? 0xCC16161B : 0xFF1B1B20;
            } else if ("material_you".equals(theme)) {
                track = 0x2EFFFFFF;
                period = 0xFFFF6B6E;
                fertile = 0xFF5CC8E8;
                ovulation = 0xFFA4EAFF;
                pms = 0xFFC09BFF;
                textPrimary = 0xFFF5F5F5;
                textMuted = 0xB3E0E0E0;
                markerHalo = 0xFF202024;
            } else {
                // Clue Native (warm cream surface, charcoal ink, Clue red/teal/purple accents)
                track = 0xFFE6E4DE;
                period = 0xFFE03034;
                fertile = 0xFF1C7898;
                ovulation = 0xFF29A8C8;
                pms = 0xFF7E57C2;
                textPrimary = 0xFF2B2B28;
                textMuted = 0xFF78746E;
                markerHalo = 0xFFFCFCF8;
            }
        }
    }

    public static int phaseAccentColor(String theme, String phaseKey) {
        GraphColors c = new GraphColors(theme);
        if ("period".equals(phaseKey)) return c.period;
        if ("fertile".equals(phaseKey)) return c.fertile;
        if ("pms".equals(phaseKey)) return c.pms;
        return c.textMuted;
    }

    public static String phaseBadgeDrawableName(String phaseKey) {
        if ("period".equals(phaseKey)) return "clue_badge_period_bg";
        if ("fertile".equals(phaseKey)) return "clue_badge_fertile_bg";
        if ("pms".equals(phaseKey)) return "clue_badge_pms_bg";
        return "clue_better_widget_badge_bg";
    }

    public static String phaseDotDrawableName(String phaseKey) {
        if ("period".equals(phaseKey)) return "clue_dot_period";
        if ("fertile".equals(phaseKey)) return "clue_dot_fertile";
        if ("pms".equals(phaseKey)) return "clue_dot_pms";
        return "clue_dot_neutral";
    }

    public static Bitmap renderCycleRing(
            ClueWidgetBridge.Snapshot snap,
            String theme,
            int sizePx,
            boolean showSubLabel
    ) {
        int safeSize = Math.max(sizePx, 64);
        Bitmap bmp = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        GraphColors c = new GraphColors(theme);

        float stroke = Math.max(safeSize * 0.115f, 7f);
        float pad = stroke * 0.78f;
        RectF oval = new RectF(pad, pad, safeSize - pad, safeSize - pad);
        float radius = (safeSize - 2f * pad) / 2f;

        Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        // 1. Base track
        arcPaint.setColor(c.track);
        canvas.drawArc(oval, 0f, 360f, false, arcPaint);

        int len = Math.max(snap.cycleLength, 14);
        if (snap.synced) {
            // 2. Period arc (Day 1..periodLength)
            int pLen = Math.max(1, Math.min(snap.periodLength, len));
            drawDayArc(canvas, oval, radius, stroke, arcPaint, c.period, 1, pLen, len);

            // 3. Fertile arc
            if (snap.fertileStartDay > 0 && snap.fertileEndDay >= snap.fertileStartDay) {
                drawDayArc(canvas, oval, radius, stroke, arcPaint, c.fertile, snap.fertileStartDay, snap.fertileEndDay, len);
            }

            // 4. PMS arc
            if (snap.pmsStartDay > 0 && snap.pmsEndDay >= snap.pmsStartDay) {
                drawDayArc(canvas, oval, radius, stroke, arcPaint, c.pms, snap.pmsStartDay, snap.pmsEndDay, len);
            }

            float cx = safeSize / 2f;
            float cy = safeSize / 2f;
            Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setStyle(Paint.Style.FILL);

            // 5. Ovulation highlight dot on the ring
            if (snap.ovulationDay > 0) {
                double ovAngle = dayAngleRad(snap.ovulationDay, len);
                float ox = cx + (float) (radius * Math.cos(ovAngle));
                float oy = cy + (float) (radius * Math.sin(ovAngle));
                dotPaint.setColor(c.ovulation);
                canvas.drawCircle(ox, oy, stroke * 0.38f, dotPaint);
            }

            // 6. Current day marker (contrasting halo + active dot)
            int clampedDay = Math.max(1, Math.min(snap.cycleDay, len));
            double dayAngle = dayAngleRad(clampedDay, len);
            float dx = cx + (float) (radius * Math.cos(dayAngle));
            float dy = cy + (float) (radius * Math.sin(dayAngle));

            dotPaint.setColor(c.markerHalo);
            canvas.drawCircle(dx, dy, stroke * 0.68f, dotPaint);
            dotPaint.setColor(c.textPrimary);
            canvas.drawCircle(dx, dy, stroke * 0.40f, dotPaint);
        }

        // 7. Center day number (+ optional "of X" sub-label), centered via FontMetrics
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(c.textPrimary);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

        String mainText = snap.synced ? String.valueOf(snap.cycleDay) : "--";
        if (showSubLabel && snap.synced) {
            textPaint.setTextSize(safeSize * 0.28f);
            Paint.FontMetrics mainFm = textPaint.getFontMetrics();
            float mainH = mainFm.descent - mainFm.ascent;

            Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            subPaint.setTextAlign(Paint.Align.CENTER);
            subPaint.setColor(c.textMuted);
            subPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            subPaint.setTextSize(safeSize * 0.12f);
            Paint.FontMetrics subFm = subPaint.getFontMetrics();
            float subH = subFm.descent - subFm.ascent;

            float gap = safeSize * 0.01f;
            float totalH = mainH + gap + subH;
            float topY = (safeSize - totalH) / 2f;
            float mainBaseline = topY - mainFm.ascent;
            float subBaseline = topY + mainH + gap - subFm.ascent;

            canvas.drawText(mainText, safeSize / 2f, mainBaseline, textPaint);
            canvas.drawText("of " + len, safeSize / 2f, subBaseline, subPaint);
        } else {
            textPaint.setTextSize(safeSize * 0.34f);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = (safeSize / 2f) - ((fm.ascent + fm.descent) / 2f);
            canvas.drawText(mainText, safeSize / 2f, baseline, textPaint);
        }

        return bmp;
    }

    /**
     * Renders a sleek full-width timeline bar (used by Compact widget) at exact target aspect ratio.
     */
    public static Bitmap renderTimelineBar(
            ClueWidgetBridge.Snapshot snap,
            String theme,
            int widthPx,
            int heightPx
    ) {
        int safeW = Math.max(widthPx, 120);
        int safeH = Math.max(heightPx, 16);
        Bitmap bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        GraphColors c = new GraphColors(theme);

        float barH = safeH * 0.44f;
        float top = (safeH - barH) / 2f;
        float bottom = top + barH;
        float hPad = safeH * 0.48f;
        float usableW = Math.max(safeW - (2f * hPad), 20f);

        drawTimelineTrack(canvas, snap, c, hPad, usableW, top, bottom, safeH * 0.38f, safeH * 0.22f);
        return bmp;
    }

    /**
     * Renders a richer Dashboard timeline chart with phase bar, circular today marker,
     * and crisp D1 / Today / D{len} labels below the track.
     */
    public static Bitmap renderLabeledTimelineBar(
            ClueWidgetBridge.Snapshot snap,
            String theme,
            int widthPx,
            int heightPx
    ) {
        int safeW = Math.max(widthPx, 200);
        int safeH = Math.max(heightPx, 48);
        Bitmap bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        GraphColors c = new GraphColors(theme);

        float barAreaH = safeH * 0.50f;
        float barH = Math.max(barAreaH * 0.46f, 8f);
        float top = (barAreaH - barH) / 2f;
        float bottom = top + barH;
        float haloR = barAreaH * 0.38f;
        float coreR = barAreaH * 0.22f;
        float hPad = haloR + 2f;
        float usableW = Math.max(safeW - (2f * hPad), 40f);

        int len = Math.max(snap.cycleLength, 14);
        drawTimelineTrack(canvas, snap, c, hPad, usableW, top, bottom, haloR, coreR);

        // Labels row below track
        float labelSize = Math.max(safeH * 0.26f, 16f);
        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        labelPaint.setTextSize(labelSize);
        Paint.FontMetrics fm = labelPaint.getFontMetrics();
        float labelBaseline = barAreaH + ((safeH - barAreaH) / 2f) - ((fm.ascent + fm.descent) / 2f);

        String leftText = "Day 1";
        String rightText = "Day " + len;
        labelPaint.setColor(c.textMuted);
        labelPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(leftText, hPad, labelBaseline, labelPaint);
        labelPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(rightText, hPad + usableW, labelBaseline, labelPaint);

        if (snap.synced) {
            int clampedDay = Math.max(1, Math.min(snap.cycleDay, len));
            String todayText = "Today \u00B7 D" + clampedDay;
            Paint todayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            todayPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            todayPaint.setTextSize(labelSize);
            todayPaint.setColor(c.textPrimary);
            todayPaint.setTextAlign(Paint.Align.CENTER);

            float leftW = labelPaint.measureText(leftText);
            float rightW = labelPaint.measureText(rightText);
            float todayHalf = todayPaint.measureText(todayText) / 2f;
            float minX = hPad + leftW + todayHalf + 12f;
            float maxX = hPad + usableW - rightW - todayHalf - 12f;
            if (maxX >= minX) {
                float mx = hPad + usableW * ((clampedDay - 0.5f) / len);
                float clampedX = Math.max(minX, Math.min(maxX, mx));
                canvas.drawText(todayText, clampedX, labelBaseline, todayPaint);
            }
        }

        return bmp;
    }

    private static void drawTimelineTrack(
            Canvas canvas,
            ClueWidgetBridge.Snapshot snap,
            GraphColors c,
            float hPad,
            float usableW,
            float top,
            float bottom,
            float haloR,
            float coreR
    ) {
        float radius = (bottom - top) / 2f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);

        // 1. Base track
        p.setColor(c.track);
        canvas.drawRoundRect(new RectF(hPad, top, hPad + usableW, bottom), radius, radius, p);

        int len = Math.max(snap.cycleLength, 14);
        if (snap.synced) {
            // 2. Period segment
            int pLen = Math.max(1, Math.min(snap.periodLength, len));
            drawDayBarSegment(canvas, p, c.period, hPad, usableW, top, bottom, radius, 1, pLen, len);

            // 3. Fertile segment
            if (snap.fertileStartDay > 0 && snap.fertileEndDay >= snap.fertileStartDay) {
                drawDayBarSegment(canvas, p, c.fertile, hPad, usableW, top, bottom, radius,
                        snap.fertileStartDay, snap.fertileEndDay, len);
            }

            // 4. Ovulation highlight dot
            float cy = (top + bottom) / 2f;
            if (snap.ovulationDay > 0) {
                float ox = hPad + usableW * ((snap.ovulationDay - 0.5f) / len);
                p.setColor(c.ovulation);
                canvas.drawCircle(ox, cy, radius * 0.82f, p);
            }

            // 5. PMS segment
            if (snap.pmsStartDay > 0 && snap.pmsEndDay >= snap.pmsStartDay) {
                drawDayBarSegment(canvas, p, c.pms, hPad, usableW, top, bottom, radius,
                        snap.pmsStartDay, snap.pmsEndDay, len);
            }

            // 6. Today marker
            int clampedDay = Math.max(1, Math.min(snap.cycleDay, len));
            float mx = hPad + usableW * ((clampedDay - 0.5f) / len);
            p.setColor(c.markerHalo);
            canvas.drawCircle(mx, cy, haloR, p);
            p.setColor(c.textPrimary);
            canvas.drawCircle(mx, cy, coreR, p);
        }
    }

    private static double dayAngleRad(int day, int totalDays) {
        double deg = -90.0 + ((day - 0.5) / totalDays) * 360.0;
        return Math.toRadians(deg);
    }

    private static void drawDayArc(
            Canvas canvas,
            RectF oval,
            float radius,
            float stroke,
            Paint paint,
            int color,
            int startDay,
            int endDay,
            int totalDays
    ) {
        float rawStart = -90f + ((startDay - 1f) / totalDays) * 360f;
        float rawSweep = ((endDay - startDay + 1f) / totalDays) * 360f;
        // Compensate for ROUND stroke caps extending half a stroke width at both ends.
        float capDeg = radius > 0f ? (float) Math.toDegrees((stroke * 0.5f) / radius) : 0f;
        float startAngle;
        float sweepAngle;
        if (rawSweep > capDeg * 2.2f) {
            startAngle = rawStart + capDeg;
            sweepAngle = rawSweep - (capDeg * 2f);
        } else {
            startAngle = rawStart + (rawSweep * 0.5f) - 1f;
            sweepAngle = 2f;
        }
        paint.setColor(color);
        canvas.drawArc(oval, startAngle, sweepAngle, false, paint);
    }

    private static void drawDayBarSegment(
            Canvas canvas,
            Paint paint,
            int color,
            float hPad,
            float usableW,
            float top,
            float bottom,
            float radius,
            int startDay,
            int endDay,
            int totalDays
    ) {
        float left = hPad + usableW * ((startDay - 1f) / totalDays);
        float right = hPad + usableW * ((float) endDay / totalDays);
        if (right - left < radius * 2f) {
            right = Math.min(hPad + usableW, left + radius * 2f);
        }
        paint.setColor(color);
        canvas.drawRoundRect(new RectF(left, top, right, bottom), radius, radius, paint);
    }
}
