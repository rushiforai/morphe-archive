package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Custom hardware-accelerated Material 3 Canvas views for the MovingLife Body Composition Companion:
 * - NavIconView (consistent 1.8dp rounded-stroke vector icons for bottom nav, FAB, rows)
 * - HeroScoreRingView (calm concentric Body Score + Lean/Fat ring, Light/Dark aware)
 * - TrendAreaChartView (touch-scrubbable EMA trend with tap-to-unpin crosshair HUD)
 * - SegmentalHeatmapView (8-electrode body silhouette heatmap + L/R callouts)
 * - AgesComparisonView (6 Biological Ages vs. chronological age line)
 * - FourCompartmentBarView (normalized 4-compartment bar + non-overlapping 2-line legend)
 * - MacroSplitBarView (normalized 3-segment macro bar + non-overlapping 2-line legend)
 * - RangeMeterView (Healthy Range indicator for tappable Metric Detail sheets)
 * - GoalProgressView (Start -> Current -> Target horizontal progress bar)
 */
@SuppressWarnings("unused")
public class MovingLifeLabCanvas {

    private static final DateTimeFormatter SCRUB_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.US);

    private static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    private static float sp(Context c, float v) {
        float d = c.getResources().getDisplayMetrics().density;
        float sd = c.getResources().getDisplayMetrics().scaledDensity;
        float capped = Math.min(sd, d * 1.28f);
        return v * capped;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    // ==================== CONSISTENT VECTOR ICONS ====================

    public static final int ICON_TODAY = 0;
    public static final int ICON_TRENDS = 1;
    public static final int ICON_BODY = 2;
    public static final int ICON_GOALS = 3;
    public static final int ICON_PLUS = 4;
    public static final int ICON_CHEVRON = 5;
    public static final int ICON_SCALE = 6;
    public static final int ICON_CLOSE = 7;

    public static final class NavIconView extends View {
        private int iconType;
        private int color;
        private boolean filled;

        public NavIconView(Context ctx, int iconType, int color) {
            super(ctx);
            this.iconType = iconType;
            this.color = color;
        }

        public void setIconStyle(int color, boolean filled) {
            this.color = color;
            this.filled = filled;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float s = Math.min(w, h);
            float cx = w / 2f;
            float cy = h / 2f;
            float stroke = Math.max(dp(getContext(), 1.8f), s * 0.09f);

            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);

            Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillP.setColor(color);
            fillP.setStyle(Paint.Style.FILL);

            if (iconType == ICON_TODAY) {
                float r = s * 0.34f;
                if (filled) {
                    fillP.setColor(withAlpha(color, 36));
                    canvas.drawCircle(cx, cy, r, fillP);
                    fillP.setColor(color);
                }
                canvas.drawCircle(cx, cy, r, p);
                Path pulse = new Path();
                pulse.moveTo(cx - r * 0.58f, cy + r * 0.05f);
                pulse.lineTo(cx - r * 0.22f, cy + r * 0.05f);
                pulse.lineTo(cx - r * 0.05f, cy - r * 0.36f);
                pulse.lineTo(cx + r * 0.16f, cy + r * 0.32f);
                pulse.lineTo(cx + r * 0.32f, cy + r * 0.05f);
                pulse.lineTo(cx + r * 0.58f, cy + r * 0.05f);
                canvas.drawPath(pulse, p);
            } else if (iconType == ICON_TRENDS) {
                float pad = s * 0.18f;
                Path line = new Path();
                line.moveTo(pad, h - pad * 1.15f);
                line.lineTo(cx - s * 0.10f, cy + s * 0.04f);
                line.lineTo(cx + s * 0.08f, cy - s * 0.06f);
                line.lineTo(w - pad, pad * 1.25f);
                canvas.drawPath(line, p);
                canvas.drawCircle(w - pad, pad * 1.25f, stroke * 1.15f, fillP);
                p.setAlpha(130);
                canvas.drawLine(pad, h - pad * 0.75f, w - pad, h - pad * 0.75f, p);
            } else if (iconType == ICON_BODY) {
                float headR = s * 0.115f;
                float headY = cy - s * 0.26f;
                if (filled) canvas.drawCircle(cx, headY, headR, fillP);
                else canvas.drawCircle(cx, headY, headR, p);
                canvas.drawLine(cx - s * 0.25f, cy - s * 0.06f, cx + s * 0.25f, cy - s * 0.06f, p);
                canvas.drawLine(cx, cy - s * 0.06f, cx, cy + s * 0.12f, p);
                canvas.drawLine(cx, cy + s * 0.12f, cx - s * 0.16f, cy + s * 0.36f, p);
                canvas.drawLine(cx, cy + s * 0.12f, cx + s * 0.16f, cy + s * 0.36f, p);
            } else if (iconType == ICON_GOALS) {
                canvas.drawCircle(cx, cy, s * 0.35f, p);
                canvas.drawCircle(cx, cy, s * 0.19f, p);
                canvas.drawCircle(cx, cy, stroke * 1.1f, fillP);
            } else if (iconType == ICON_PLUS) {
                float r = s * 0.28f;
                canvas.drawLine(cx - r, cy, cx + r, cy, p);
                canvas.drawLine(cx, cy - r, cx, cy + r, p);
            } else if (iconType == ICON_CHEVRON) {
                float r = s * 0.20f;
                Path ch = new Path();
                ch.moveTo(cx - r * 0.55f, cy - r);
                ch.lineTo(cx + r * 0.55f, cy);
                ch.lineTo(cx - r * 0.55f, cy + r);
                canvas.drawPath(ch, p);
            } else if (iconType == ICON_SCALE) {
                float r = s * 0.33f;
                canvas.drawRoundRect(new RectF(cx - r, cy - r, cx + r, cy + r), r * 0.35f, r * 0.35f, p);
                canvas.drawArc(new RectF(cx - r * 0.55f, cy - r * 0.65f, cx + r * 0.55f, cy + r * 0.35f),
                        210f, 120f, false, p);
                canvas.drawLine(cx, cy - r * 0.15f, cx + r * 0.22f, cy - r * 0.42f, p);
            } else if (iconType == ICON_CLOSE) {
                float r = s * 0.24f;
                canvas.drawLine(cx - r, cy - r, cx + r, cy + r, p);
                canvas.drawLine(cx + r, cy - r, cx - r, cy + r, p);
            }
        }
    }

    // ==================== HERO BODY SCORE RING ====================

    public static final class HeroScoreRingView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private MovingLifeWidgetBridge.InsightsSnapshot snap;
        private String deltaText = "";
        private boolean imperial = false;

        public HeroScoreRingView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(MovingLifeWidgetBridge.InsightsSnapshot s, String delta) {
            setData(s, delta, MovingLifePrefs.isImperial(getContext()));
        }

        public void setData(MovingLifeWidgetBridge.InsightsSnapshot s, String delta, boolean imperial) {
            this.snap = s;
            this.deltaText = delta != null ? delta : "";
            this.imperial = imperial;
            if (s != null && s.weightKg > 5f) {
                setContentDescription(String.format(Locale.US,
                        "Weight %s, Body Score %d out of 100, Body Age %d",
                        MovingLifePrefs.formatWeight(s.weightKg, imperial), s.bodyScore, s.bodyAge));
            } else {
                setContentDescription("Body composition summary ring");
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float size = Math.min(w, h);
            float cx = w / 2f;
            float cy = h / 2f;
            float outerStroke = size * 0.062f;
            float innerStroke = size * 0.032f;
            float outerR = (size / 2f) - outerStroke * 1.15f;
            float innerR = outerR - outerStroke * 0.96f;

            RectF outerOval = new RectF(cx - outerR, cy - outerR, cx + outerR, cy + outerR);
            RectF innerOval = new RectF(cx - innerR, cy - innerR, cx + innerR, cy + innerR);

            Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
            track.setStyle(Paint.Style.STROKE);
            track.setStrokeCap(Paint.Cap.ROUND);
            track.setColor(p.trackBg);
            track.setStrokeWidth(outerStroke);
            canvas.drawArc(outerOval, 135f, 270f, false, track);

            track.setStrokeWidth(innerStroke);
            track.setColor(withAlpha(p.trackBg, p.isDark ? 20 : 18));
            canvas.drawArc(innerOval, 135f, 270f, false, track);

            int score = snap != null && snap.bodyScore > 0 ? snap.bodyScore : 0;
            float fatPct = snap != null ? snap.fatPct : 0f;
            float leanFrac = fatPct > 1f ? Math.max(0.15f, Math.min(0.95f, (100f - fatPct) / 100f)) : 0f;

            if (score > 0) {
                float sweep = 270f * (Math.min(100, score) / 100f);
                Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
                arc.setStyle(Paint.Style.STROKE);
                arc.setStrokeCap(Paint.Cap.ROUND);
                arc.setStrokeWidth(outerStroke);
                arc.setColor(p.accent);
                canvas.drawArc(outerOval, 135f, sweep, false, arc);
            }

            if (leanFrac > 0f) {
                Paint innerArc = new Paint(Paint.ANTI_ALIAS_FLAG);
                innerArc.setStyle(Paint.Style.STROKE);
                innerArc.setStrokeCap(Paint.Cap.ROUND);
                innerArc.setStrokeWidth(innerStroke);
                innerArc.setColor(p.emerald);
                canvas.drawArc(innerOval, 135f, 270f * leanFrac, false, innerArc);
            }

            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setTextAlign(Paint.Align.CENTER);
            lbl.setColor(p.textMuted);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            lbl.setTextSize(size * 0.056f);
            String topLabel = score > 0 ? ("Body Score " + score) : "Body Composition";
            canvas.drawText(topLabel, cx, cy - size * 0.15f, lbl);

            Paint hero = new Paint(Paint.ANTI_ALIAS_FLAG);
            hero.setTextAlign(Paint.Align.CENTER);
            hero.setColor(p.textPrimary);
            hero.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            hero.setTextSize(size * 0.185f);
            String weightStr = (snap != null && snap.weightKg > 5f)
                    ? String.format(Locale.US, "%.1f", MovingLifePrefs.displayWeight(snap.weightKg, imperial))
                    : "--.-";
            Paint.FontMetrics fm = hero.getFontMetrics();
            float heroBase = cy - ((fm.ascent + fm.descent) / 2f) + size * 0.005f;
            canvas.drawText(weightStr, cx, heroBase, hero);

            Paint unit = new Paint(Paint.ANTI_ALIAS_FLAG);
            unit.setTextAlign(Paint.Align.CENTER);
            unit.setColor(p.accent);
            unit.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            unit.setTextSize(size * 0.064f);
            String unitStr = MovingLifePrefs.weightUnit(imperial);
            String sub = (snap != null && snap.weightKg > 5f)
                    ? (unitStr + (!deltaText.isEmpty() ? ("  \u00B7  " + deltaText) : ""))
                    : "Step on scale to begin";
            canvas.drawText(sub, cx, cy + size * 0.165f, unit);

            if (snap != null && snap.weightKg > 5f && snap.bodyAge > 0) {
                Paint ageP = new Paint(Paint.ANTI_ALIAS_FLAG);
                ageP.setTextAlign(Paint.Align.CENTER);
                ageP.setColor(p.textSecondary);
                ageP.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                ageP.setTextSize(size * 0.058f);
                int diff = snap.bodyAge - snap.chronoAge;
                String diffStr = diff < 0 ? (" · " + (-diff) + "y younger") : (diff > 0 ? (" · +" + diff + "y") : "");
                canvas.drawText("Body Age " + snap.bodyAge + diffStr, cx, cy + size * 0.34f, ageP);
            }
        }
    }

    // ==================== INTERACTIVE TREND CHART ====================

    public static final class TrendAreaChartView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private List<Long> timestampsSec;
        private List<Float> values;
        private String unitSuffix = "kg";
        private float goalValue = 0f;
        private boolean lowerIsBetter = true;

        private int scrubIndex = -1;
        private int pinnedIndex = -1;
        private boolean dragging = false;
        private float downX = 0f;
        private float downY = 0f;

        public TrendAreaChartView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(List<Float> vals, float goalW) {
            boolean imp = MovingLifePrefs.isImperial(getContext());
            java.util.ArrayList<Float> converted = new java.util.ArrayList<>();
            if (vals != null) {
                for (float v : vals) converted.add(MovingLifePrefs.displayWeight(v, imp));
            }
            float g = goalW > 10f ? MovingLifePrefs.displayWeight(goalW, imp) : 0f;
            setRichData(null, converted, MovingLifePrefs.weightUnit(imp), g, true);
        }

        public void setRichData(List<Long> timestampsSec, List<Float> vals, String unitSuffix,
                                float goalValue, boolean lowerIsBetter) {
            this.timestampsSec = timestampsSec;
            this.values = vals;
            this.unitSuffix = unitSuffix != null ? unitSuffix : "";
            this.goalValue = goalValue;
            this.lowerIsBetter = lowerIsBetter;
            this.scrubIndex = -1;
            this.pinnedIndex = -1;
            if (vals != null && vals.size() >= 2) {
                float net = vals.get(vals.size() - 1) - vals.get(0);
                setContentDescription(String.format(Locale.US,
                        "Trend chart with %d points, latest %.1f %s, net change %+.1f %s",
                        vals.size(), vals.get(vals.size() - 1), this.unitSuffix, net, this.unitSuffix));
            } else {
                setContentDescription("Trend chart awaiting two weigh-ins");
            }
            invalidate();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (values == null || values.size() < 2) return super.onTouchEvent(event);
            float padL = dp(getContext(), 42);
            float padR = dp(getContext(), 12);
            float uw = Math.max(20f, getWidth() - padL - padR);
            int action = event.getActionMasked();
            float x = event.getX();
            float y = event.getY();

            if (action == MotionEvent.ACTION_DOWN) {
                downX = x;
                downY = y;
                dragging = false;
                scrubIndex = indexForX(x, padL, uw);
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (Math.abs(x - downX) > dp(getContext(), 5) && Math.abs(x - downX) >= Math.abs(y - downY)) {
                    dragging = true;
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                }
                scrubIndex = indexForX(x, padL, uw);
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                ViewParent parent = getParent();
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                if (dragging || action == MotionEvent.ACTION_CANCEL) {
                    scrubIndex = -1;
                    pinnedIndex = -1;
                } else {
                    int tapped = indexForX(x, padL, uw);
                    pinnedIndex = (tapped == pinnedIndex) ? -1 : tapped;
                    scrubIndex = pinnedIndex;
                }
                dragging = false;
                invalidate();
                return true;
            }
            return super.onTouchEvent(event);
        }

        private int indexForX(float x, float padL, float uw) {
            float frac = Math.max(0f, Math.min(1f, (x - padL) / uw));
            int idx = Math.round(frac * (values.size() - 1));
            return Math.max(0, Math.min(values.size() - 1, idx));
        }

        private String fmt(float v) {
            return "kcal".equals(unitSuffix)
                    ? String.format(Locale.US, "%.0f", v)
                    : String.format(Locale.US, "%.1f", v);
        }

        private String fmtSigned(float v) {
            return "kcal".equals(unitSuffix)
                    ? String.format(Locale.US, "%+.0f", v)
                    : String.format(Locale.US, "%+.1f", v);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float padL = dp(getContext(), 42);
            float padR = dp(getContext(), 12);
            float padT = dp(getContext(), scrubIndex >= 0 ? 30 : 12);
            float padB = dp(getContext(), 22);
            float uw = Math.max(20f, w - padL - padR);
            float uh = Math.max(20f, h - padT - padB);

            Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
            grid.setColor(p.divider);
            grid.setStrokeWidth(dp(getContext(), 1));
            for (int i = 0; i <= 3; i++) {
                float y = padT + (uh * i / 3f);
                canvas.drawLine(padL, y, padL + uw, y, grid);
            }

            if (values == null || values.size() < 2) {
                Paint empty = new Paint(Paint.ANTI_ALIAS_FLAG);
                empty.setColor(p.textMuted);
                empty.setTextAlign(Paint.Align.CENTER);
                empty.setTextSize(sp(getContext(), 12));
                canvas.drawText("Weigh in twice to plot your 7-day average trend", w / 2f, h / 2f, empty);
                return;
            }

            int n = values.size();
            float min = Float.MAX_VALUE;
            float max = -Float.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                float v = values.get(i);
                if (v < min) min = v;
                if (v > max) max = v;
            }
            if (goalValue > 0f && Math.abs(goalValue - min) < Math.max(12f, (max - min) * 1.5f)) {
                min = Math.min(min, goalValue);
                max = Math.max(max, goalValue);
            }
            float padVal = Math.max((max - min) * 0.18f, "kcal".equals(unitSuffix) ? 25f : 0.4f);
            float lo = min - padVal;
            float hi = max + padVal;
            float span = Math.max(hi - lo, 0.5f);

            Paint axisP = new Paint(Paint.ANTI_ALIAS_FLAG);
            axisP.setColor(p.textMuted);
            axisP.setTextSize(sp(getContext(), 10f));
            axisP.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(fmt(hi), padL - dp(getContext(), 6), padT + dp(getContext(), 4), axisP);
            canvas.drawText(fmt((hi + lo) / 2f), padL - dp(getContext(), 6), padT + uh / 2f + dp(getContext(), 3), axisP);
            canvas.drawText(fmt(lo), padL - dp(getContext(), 6), padT + uh + dp(getContext(), 3), axisP);

            if (goalValue >= lo && goalValue <= hi) {
                float gy = padT + uh * (1f - (goalValue - lo) / span);
                Paint gPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                gPaint.setStyle(Paint.Style.STROKE);
                gPaint.setColor(p.emerald);
                gPaint.setStrokeWidth(dp(getContext(), 1.2f));
                gPaint.setPathEffect(new DashPathEffect(new float[]{dp(getContext(), 5), dp(getContext(), 4)}, 0));
                canvas.drawLine(padL, gy, padL + uw, gy, gPaint);
            }

            float[] xs = new float[n];
            float[] yEmas = new float[n];
            float[] emaVals = new float[n];

            Path emaPath = new Path();
            Path fillPath = new Path();
            Paint rawDot = new Paint(Paint.ANTI_ALIAS_FLAG);
            rawDot.setStyle(Paint.Style.FILL);
            rawDot.setColor(withAlpha(p.textPrimary, p.isDark ? 68 : 48));

            double alpha = 2.0 / 8.0;
            double ema = values.get(0);
            float prevX = 0f, prevY = 0f;

            for (int i = 0; i < n; i++) {
                float v = values.get(i);
                ema = i == 0 ? v : (alpha * v + (1.0 - alpha) * ema);
                emaVals[i] = (float) ema;
                float x = padL + uw * ((float) i / (n - 1));
                float yRaw = padT + uh * (1f - (v - lo) / span);
                float yEma = padT + uh * (1f - ((float) ema - lo) / span);
                xs[i] = x;
                yEmas[i] = yEma;

                if (n <= 45 || i % Math.max(1, n / 40) == 0 || i == n - 1) {
                    canvas.drawCircle(x, yRaw, dp(getContext(), 2.1f), rawDot);
                }
                if (i == 0) {
                    emaPath.moveTo(x, yEma);
                    fillPath.moveTo(x, padT + uh);
                    fillPath.lineTo(x, yEma);
                } else {
                    float midX = (prevX + x) / 2f;
                    emaPath.cubicTo(midX, prevY, midX, yEma, x, yEma);
                    fillPath.cubicTo(midX, prevY, midX, yEma, x, yEma);
                }
                prevX = x;
                prevY = yEma;
            }
            fillPath.lineTo(xs[n - 1], padT + uh);
            fillPath.close();

            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setStyle(Paint.Style.FILL);
            fill.setShader(new LinearGradient(0, padT, 0, padT + uh,
                    withAlpha(p.accent, p.isDark ? 64 : 46), withAlpha(p.accent, 0), Shader.TileMode.CLAMP));
            canvas.drawPath(fillPath, fill);

            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setColor(p.accent);
            stroke.setStrokeWidth(dp(getContext(), 2.4f));
            stroke.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(emaPath, stroke);

            Paint endOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
            endOuter.setColor(p.surface);
            canvas.drawCircle(xs[n - 1], yEmas[n - 1], dp(getContext(), 5.0f), endOuter);
            Paint endDot = new Paint(Paint.ANTI_ALIAS_FLAG);
            endDot.setColor(p.accent);
            canvas.drawCircle(xs[n - 1], yEmas[n - 1], dp(getContext(), 3.2f), endDot);

            if (scrubIndex >= 0 && scrubIndex < n) {
                float sx = xs[scrubIndex];
                float sy = yEmas[scrubIndex];
                float rawVal = values.get(scrubIndex);
                float emaVal = emaVals[scrubIndex];
                float vsStart = rawVal - values.get(0);

                Paint cross = new Paint(Paint.ANTI_ALIAS_FLAG);
                cross.setColor(withAlpha(p.accent, 165));
                cross.setStrokeWidth(dp(getContext(), 1.3f));
                canvas.drawLine(sx, padT, sx, padT + uh, cross);

                Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
                ring.setColor(p.surface);
                canvas.drawCircle(sx, sy, dp(getContext(), 6.2f), ring);
                ring.setColor(p.accent);
                canvas.drawCircle(sx, sy, dp(getContext(), 3.8f), ring);

                String datePart = "#" + (scrubIndex + 1);
                if (timestampsSec != null && scrubIndex < timestampsSec.size() && timestampsSec.get(scrubIndex) > 0L) {
                    try {
                        datePart = Instant.ofEpochSecond(timestampsSec.get(scrubIndex))
                                .atZone(ZoneId.systemDefault()).toLocalDate().format(SCRUB_DATE);
                    } catch (Throwable ignored) {
                    }
                }
                String uSp = unitSuffix.isEmpty() || "%".equals(unitSuffix) ? unitSuffix : (" " + unitSuffix);
                String hud = datePart + " · " + fmt(rawVal) + uSp + " · Avg " + fmt(emaVal) + " (" + fmtSigned(vsStart) + ")";

                Paint hudTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
                hudTxt.setColor(p.onPrimaryContainer);
                hudTxt.setTextSize(sp(getContext(), 10.5f));
                hudTxt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                hudTxt.setTextAlign(Paint.Align.CENTER);

                float tw = hudTxt.measureText(hud) + dp(getContext(), 18);
                float pillH = dp(getContext(), 22);
                float pillCx = Math.max(padL + tw / 2f, Math.min(w - padR - tw / 2f, sx));
                RectF pillR = new RectF(pillCx - tw / 2f, dp(getContext(), 2), pillCx + tw / 2f, dp(getContext(), 2) + pillH);
                Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillBg.setColor(p.primaryContainer);
                canvas.drawRoundRect(pillR, pillH / 2f, pillH / 2f, pillBg);

                Paint.FontMetrics fm = hudTxt.getFontMetrics();
                float textBase = pillR.centerY() - (fm.ascent + fm.descent) / 2f;
                canvas.drawText(hud, pillCx, textBase, hudTxt);
            }

            Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
            foot.setColor(p.textMuted);
            foot.setTextSize(sp(getContext(), 10f));
            foot.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(n + " readings · Tap or drag to inspect", padL, h - dp(getContext(), 4), foot);

            float net = values.get(n - 1) - values.get(0);
            boolean positiveOutcome = lowerIsBetter ? (net <= 0.05f) : (net >= -0.05f);
            foot.setTextAlign(Paint.Align.RIGHT);
            foot.setColor(positiveOutcome ? p.emerald : p.amber);
            String uSp = unitSuffix.isEmpty() || "%".equals(unitSuffix) ? unitSuffix : (" " + unitSuffix);
            canvas.drawText("Net " + fmtSigned(net) + uSp, padL + uw, h - dp(getContext(), 4), foot);
        }
    }

    // ==================== 8-ELECTRODE SEGMENTAL HEATMAP ====================

    public static final class SegmentalHeatmapView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private MovingLifeWidgetBridge.SegmentSnapshot seg;
        private MovingLifeWidgetBridge.InsightsSnapshot ins;
        private boolean imperial = false;

        public SegmentalHeatmapView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(MovingLifeWidgetBridge.SegmentSnapshot s, MovingLifeWidgetBridge.InsightsSnapshot i) {
            setData(s, i, MovingLifePrefs.isImperial(getContext()));
        }

        public void setData(MovingLifeWidgetBridge.SegmentSnapshot s, MovingLifeWidgetBridge.InsightsSnapshot i, boolean imperial) {
            this.seg = s;
            this.ins = i;
            this.imperial = imperial;
            if (s != null && s.available) {
                setContentDescription(String.format(Locale.US,
                        "Segmental muscle balance: Left arm %s, Right arm %s, Trunk %s, Left leg %s, Right leg %s",
                        MovingLifePrefs.formatWeight(s.lArmM, imperial),
                        MovingLifePrefs.formatWeight(s.rArmM, imperial),
                        MovingLifePrefs.formatWeight(s.trunkM, imperial),
                        MovingLifePrefs.formatWeight(s.lLegM, imperial),
                        MovingLifePrefs.formatWeight(s.rLegM, imperial)));
            } else {
                setContentDescription("Segmental muscle map");
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float cx = w / 2f;
            float unit = Math.min(h / 10.6f, w / 12.2f);
            float top = dp(getContext(), 10);

            boolean hasSeg = seg != null && seg.available;
            int trunkCol = hasSeg ? segmentColor(seg.trunkM, seg.trunkF, p) : p.accent;
            int lArmCol = hasSeg ? segmentColor(seg.lArmM, seg.lArmF, p) : p.accent;
            int rArmCol = hasSeg ? segmentColor(seg.rArmM, seg.rArmF, p) : p.accent;
            int lLegCol = hasSeg ? segmentColor(seg.lLegM, seg.lLegF, p) : p.emerald;
            int rLegCol = hasSeg ? segmentColor(seg.rLegM, seg.rLegF, p) : p.emerald;

            Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
            body.setStyle(Paint.Style.FILL);

            body.setColor(p.isDark ? 0xFF2B3538 : 0xFFC8D4D2);
            float headR = unit * 0.72f;
            float headCy = top + headR;
            canvas.drawCircle(cx, headCy, headR, body);

            float trunkTop = headCy + headR + unit * 0.25f;
            float trunkW = unit * 2.15f;
            float trunkH = unit * 3.15f;
            body.setColor(trunkCol);
            canvas.drawRoundRect(new RectF(cx - trunkW / 2f, trunkTop, cx + trunkW / 2f, trunkTop + trunkH),
                    unit * 0.45f, unit * 0.45f, body);

            float armW = unit * 0.68f;
            float armH = unit * 2.95f;
            float armGap = unit * 0.24f;
            body.setColor(lArmCol);
            canvas.drawRoundRect(new RectF(cx - trunkW / 2f - armGap - armW, trunkTop + unit * 0.1f,
                    cx - trunkW / 2f - armGap, trunkTop + unit * 0.1f + armH), armW / 2f, armW / 2f, body);
            body.setColor(rArmCol);
            canvas.drawRoundRect(new RectF(cx + trunkW / 2f + armGap, trunkTop + unit * 0.1f,
                    cx + trunkW / 2f + armGap + armW, trunkTop + unit * 0.1f + armH), armW / 2f, armW / 2f, body);

            float legTop = trunkTop + trunkH + unit * 0.24f;
            float legW = unit * 0.85f;
            float legH = unit * 3.55f;
            float legGap = unit * 0.20f;
            body.setColor(lLegCol);
            canvas.drawRoundRect(new RectF(cx - legGap / 2f - legW, legTop, cx - legGap / 2f, legTop + legH),
                    legW / 2f, legW / 2f, body);
            body.setColor(rLegCol);
            canvas.drawRoundRect(new RectF(cx + legGap / 2f, legTop, cx + legGap / 2f + legW, legTop + legH),
                    legW / 2f, legW / 2f, body);

            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setTextSize(sp(getContext(), 10.5f));
            lbl.setColor(p.textMuted);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            Paint val = new Paint(Paint.ANTI_ALIAS_FLAG);
            val.setTextSize(sp(getContext(), 13f));
            val.setColor(p.textPrimary);
            val.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

            float pad = dp(getContext(), 4);
            if (hasSeg) {
                drawCallout(canvas, lbl, val, pad, trunkTop + unit * 0.85f, Paint.Align.LEFT,
                        "Left arm", MovingLifePrefs.formatWeight(seg.lArmM, imperial));
                drawCallout(canvas, lbl, val, w - pad, trunkTop + unit * 0.85f, Paint.Align.RIGHT,
                        "Right arm", MovingLifePrefs.formatWeight(seg.rArmM, imperial));
                drawCallout(canvas, lbl, val, pad, legTop + unit * 1.4f, Paint.Align.LEFT,
                        "Left leg", MovingLifePrefs.formatWeight(seg.lLegM, imperial));
                drawCallout(canvas, lbl, val, w - pad, legTop + unit * 1.4f, Paint.Align.RIGHT,
                        "Right leg", MovingLifePrefs.formatWeight(seg.rLegM, imperial));
                drawCallout(canvas, lbl, val, w - pad, trunkTop + unit * 2.55f, Paint.Align.RIGHT,
                        "Trunk", MovingLifePrefs.formatWeight(seg.trunkM, imperial));
            } else {
                float ffm = ins != null ? ins.ffmKg : 0f;
                drawCallout(canvas, lbl, val, pad, trunkTop + unit * 1.15f, Paint.Align.LEFT,
                        "Lean mass", ffm > 1f ? MovingLifePrefs.formatWeight(ffm, imperial) : "--");
                drawCallout(canvas, lbl, val, w - pad, trunkTop + unit * 1.15f, Paint.Align.RIGHT,
                        "SMI", ins != null && ins.smi > 0f ? String.format(Locale.US, "%.2f", ins.smi) : "--");
                drawCallout(canvas, lbl, val, pad, legTop + unit * 1.4f, Paint.Align.LEFT,
                        "Norm FFMI", ins != null && ins.normFfmi > 0f ? String.format(Locale.US, "%.1f", ins.normFfmi) : "--");
                drawCallout(canvas, lbl, val, w - pad, legTop + unit * 1.4f, Paint.Align.RIGHT,
                        "8-Ele Scan", "Use handle");
            }
        }

        private void drawCallout(Canvas c, Paint lbl, Paint val, float x, float y, Paint.Align align, String title, String value) {
            lbl.setTextAlign(align);
            val.setTextAlign(align);
            c.drawText(title, x, y, lbl);
            c.drawText(value, x, y + dp(getContext(), 15), val);
        }

        private static int segmentColor(float muscleKg, float fatKg, MovingLifeThemeEngine.LabPalette p) {
            if (muscleKg <= 0.1f) return p.isDark ? 0xFF2B3538 : 0xFFC8D4D2;
            float ratio = fatKg > 0.05f ? (muscleKg / fatKg) : 4f;
            if (ratio >= 3.2f) return p.emerald;
            if (ratio >= 1.8f) return p.accent;
            return p.amber;
        }
    }

    // ==================== 6 BIOLOGICAL AGES ====================

    public static final class AgesComparisonView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private MovingLifeWidgetBridge.InsightsSnapshot snap;

        public AgesComparisonView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(MovingLifeWidgetBridge.InsightsSnapshot s) {
            this.snap = s;
            if (s != null && s.chronoAge > 0) {
                setContentDescription(String.format(Locale.US,
                        "Biological ages vs real age %d: Overall %d, Metabolic %d, Muscle %d, Bone %d, Hydration %d, Cardio %d",
                        s.chronoAge, s.bodyAge, s.metabolicAge, s.muscleAge, s.boneAge, s.hydrationAge, s.cardioAge));
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (snap == null || snap.chronoAge <= 0) return;
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            String[] names = {"Overall", "Metabolic", "Muscle", "Bone", "Hydration", "Cardio"};
            int overall = snap.bodyAge > 0 ? snap.bodyAge : snap.metabolicAge;
            int[] ages = {overall, snap.metabolicAge, snap.muscleAge, snap.boneAge, snap.hydrationAge, snap.cardioAge};

            int minAge = Math.max(12, snap.chronoAge - 14);
            int maxAge = Math.min(90, snap.chronoAge + 14);
            for (int a : ages) {
                if (a > 0) {
                    minAge = Math.min(minAge, a - 2);
                    maxAge = Math.max(maxAge, a + 2);
                }
            }
            float span = Math.max(10f, maxAge - minAge);

            float labelW = dp(getContext(), 76);
            float valW = dp(getContext(), 38);
            float barAreaW = Math.max(40f, w - labelW - valW - dp(getContext(), 8));
            float rowH = (h - dp(getContext(), 20)) / (float) names.length;

            float realX = labelW + barAreaW * ((snap.chronoAge - minAge) / span);
            Paint refLine = new Paint(Paint.ANTI_ALIAS_FLAG);
            refLine.setStyle(Paint.Style.STROKE);
            refLine.setColor(withAlpha(p.textMuted, 160));
            refLine.setStrokeWidth(dp(getContext(), 1.2f));
            refLine.setPathEffect(new DashPathEffect(new float[]{dp(getContext(), 4), dp(getContext(), 3)}, 0));
            canvas.drawLine(realX, dp(getContext(), 4), realX, h - dp(getContext(), 18), refLine);

            Paint lblP = new Paint(Paint.ANTI_ALIAS_FLAG);
            lblP.setTextSize(sp(getContext(), 11.5f));
            lblP.setColor(p.textSecondary);
            lblP.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            Paint valP = new Paint(Paint.ANTI_ALIAS_FLAG);
            valP.setTextSize(sp(getContext(), 12f));
            valP.setTextAlign(Paint.Align.RIGHT);
            valP.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

            Paint trackP = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackP.setColor(p.trackBg);
            Paint barP = new Paint(Paint.ANTI_ALIAS_FLAG);

            float barH = Math.min(dp(getContext(), 9), rowH * 0.42f);
            for (int i = 0; i < names.length; i++) {
                float cy = dp(getContext(), 4) + rowH * (i + 0.5f);
                Paint.FontMetrics fm = lblP.getFontMetrics();
                float base = cy - ((fm.ascent + fm.descent) / 2f);
                canvas.drawText(names[i], 0, base, lblP);

                float top = cy - barH / 2f;
                canvas.drawRoundRect(new RectF(labelW, top, labelW + barAreaW, top + barH), barH / 2f, barH / 2f, trackP);

                int a = ages[i] > 0 ? ages[i] : snap.chronoAge;
                float frac = Math.max(0.08f, Math.min(1f, (a - minAge) / span));
                int col = a <= snap.chronoAge ? p.emerald : (a <= snap.chronoAge + 3 ? p.amber : p.coral);
                barP.setColor(col);
                canvas.drawRoundRect(new RectF(labelW, top, labelW + barAreaW * frac, top + barH), barH / 2f, barH / 2f, barP);

                valP.setColor(col);
                canvas.drawText(a + "y", w, base, valP);
            }

            Paint refLbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            refLbl.setColor(p.textMuted);
            refLbl.setTextSize(sp(getContext(), 10f));
            refLbl.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Actual age " + snap.chronoAge + "y", Math.max(labelW + dp(getContext(), 32),
                    Math.min(w - valW - dp(getContext(), 32), realX)), h - dp(getContext(), 3), refLbl);
        }
    }

    // ==================== 4-COMPARTMENT BAR (NON-OVERLAPPING 2-LINE LEGEND) ====================

    public static final class FourCompartmentBarView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private float waterPct, proteinPct, fatPct, bonePct;

        public FourCompartmentBarView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(float water, float protein, float fat, float bone) {
            this.waterPct = Math.max(0f, water);
            this.proteinPct = Math.max(0f, protein);
            this.fatPct = Math.max(0f, fat);
            this.bonePct = Math.max(0f, bone);
            setContentDescription(String.format(Locale.US,
                    "Body composition: Water %.0f%%, Protein %.0f%%, Fat %.0f%%, Bone %.0f%%",
                    waterPct, proteinPct, fatPct, bonePct));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float sum = waterPct + proteinPct + fatPct + bonePct;
            if (sum <= 1f) return;

            float barH = dp(getContext(), 11);
            float top = dp(getContext(), 4);
            float gap = dp(getContext(), 3);
            float usableW = Math.max(40f, w - 3f * gap);

            float[] pcts = {waterPct, proteinPct, fatPct, bonePct};
            int[] cols = {p.accent, p.violet, p.amber, p.isDark ? 0xFFA6B4C4 : 0xFF7A8B8A};
            String[] labels = {"Water", "Protein", "Fat", "Bone"};
            float[] widths = normalizeBarWidths(pcts, usableW, barH * 0.9f);

            Paint segP = new Paint(Paint.ANTI_ALIAS_FLAG);
            float x = 0f;
            for (int i = 0; i < 4; i++) {
                segP.setColor(cols[i]);
                canvas.drawRoundRect(new RectF(x, top, Math.min(w, x + widths[i]), top + barH), barH / 2f, barH / 2f, segP);
                x += widths[i] + gap;
            }

            Paint lblP = new Paint(Paint.ANTI_ALIAS_FLAG);
            lblP.setTextSize(sp(getContext(), 10.5f));
            lblP.setColor(p.textMuted);
            lblP.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            Paint valP = new Paint(Paint.ANTI_ALIAS_FLAG);
            valP.setTextSize(sp(getContext(), 12.5f));
            valP.setColor(p.textPrimary);
            valP.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

            float colW = w / 4f;
            float row1Y = top + barH + dp(getContext(), 18);
            float row2Y = row1Y + dp(getContext(), 15);
            for (int i = 0; i < 4; i++) {
                float lx = colW * i;
                segP.setColor(cols[i]);
                canvas.drawCircle(lx + dp(getContext(), 3.5f), row1Y - dp(getContext(), 3.5f), dp(getContext(), 3.2f), segP);
                canvas.drawText(labels[i], lx + dp(getContext(), 10), row1Y, lblP);
                canvas.drawText(String.format(Locale.US, "%.1f%%", pcts[i]), lx + dp(getContext(), 10), row2Y, valP);
            }
        }
    }

    // ==================== MACRO SPLIT BAR (NON-OVERLAPPING 2-LINE LEGEND) ====================

    public static final class MacroSplitBarView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private int proteinG, carbsG, fatG;

        public MacroSplitBarView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setData(int proteinG, int carbsG, int fatG) {
            this.proteinG = Math.max(0, proteinG);
            this.carbsG = Math.max(0, carbsG);
            this.fatG = Math.max(0, fatG);
            setContentDescription(String.format(Locale.US,
                    "Daily macros: Protein %d grams, Carbs %d grams, Fat %d grams",
                    this.proteinG, this.carbsG, this.fatG));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float[] kcals = {proteinG * 4f, carbsG * 4f, fatG * 9f};
            float sum = kcals[0] + kcals[1] + kcals[2];
            if (sum <= 1f) return;

            float barH = dp(getContext(), 11);
            float top = dp(getContext(), 4);
            float gap = dp(getContext(), 3);
            float usableW = Math.max(40f, w - 2f * gap);
            float[] widths = normalizeBarWidths(kcals, usableW, barH);

            int[] cols = {p.emerald, p.accent, p.amber};
            String[] names = {"Protein", "Carbs", "Fat"};
            int[] grams = {proteinG, carbsG, fatG};

            Paint segP = new Paint(Paint.ANTI_ALIAS_FLAG);
            float x = 0f;
            for (int i = 0; i < 3; i++) {
                segP.setColor(cols[i]);
                canvas.drawRoundRect(new RectF(x, top, Math.min(w, x + widths[i]), top + barH), barH / 2f, barH / 2f, segP);
                x += widths[i] + gap;
            }

            Paint lblP = new Paint(Paint.ANTI_ALIAS_FLAG);
            lblP.setTextSize(sp(getContext(), 11f));
            lblP.setColor(p.textMuted);
            lblP.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            Paint valP = new Paint(Paint.ANTI_ALIAS_FLAG);
            valP.setTextSize(sp(getContext(), 12.5f));
            valP.setColor(p.textPrimary);
            valP.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));

            float colW = w / 3f;
            float row1Y = top + barH + dp(getContext(), 18);
            float row2Y = row1Y + dp(getContext(), 15);
            for (int i = 0; i < 3; i++) {
                float lx = colW * i;
                int pct = Math.round((kcals[i] / sum) * 100f);
                segP.setColor(cols[i]);
                canvas.drawCircle(lx + dp(getContext(), 3.5f), row1Y - dp(getContext(), 3.5f), dp(getContext(), 3.3f), segP);
                canvas.drawText(names[i], lx + dp(getContext(), 10), row1Y, lblP);
                canvas.drawText(String.format(Locale.US, "%dg · %d%%", grams[i], pct), lx + dp(getContext(), 10), row2Y, valP);
            }
        }
    }

    // ==================== HEALTHY RANGE METER (FOR METRIC DETAIL SHEETS) ====================

    public static final class RangeMeterView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private float val, min, optLo, optHi, max;
        private String lowLbl = "Low", optLbl = "Optimal", highLbl = "High";

        public RangeMeterView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setRange(float value, float min, float optLo, float optHi, float max,
                             String lowLbl, String optLbl, String highLbl) {
            this.val = value;
            this.min = min;
            this.optLo = optLo;
            this.optHi = optHi;
            this.max = max;
            this.lowLbl = lowLbl;
            this.optLbl = optLbl;
            this.highLbl = highLbl;
            setContentDescription(String.format(Locale.US, "Value %.1f on range %.1f to %.1f, optimal %.1f to %.1f",
                    value, min, max, optLo, optHi));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0 || max <= min) return;

            float padX = dp(getContext(), 8);
            float usableW = Math.max(40f, w - 2f * padX);
            float barH = dp(getContext(), 9);
            float barTop = dp(getContext(), 14);
            float span = max - min;

            float fLo = Math.max(0.08f, Math.min(0.85f, (optLo - min) / span));
            float fHi = Math.max(fLo + 0.08f, Math.min(0.94f, (optHi - min) / span));
            float gap = dp(getContext(), 3);

            float x0 = padX;
            float x1 = padX + usableW * fLo;
            float x2 = padX + usableW * fHi;
            float x3 = padX + usableW;

            Paint seg = new Paint(Paint.ANTI_ALIAS_FLAG);
            seg.setColor(withAlpha(p.accent, p.isDark ? 115 : 95));
            canvas.drawRoundRect(new RectF(x0, barTop, Math.max(x0 + barH, x1 - gap / 2f), barTop + barH), barH / 2f, barH / 2f, seg);

            seg.setColor(p.emerald);
            canvas.drawRoundRect(new RectF(x1 + gap / 2f, barTop, Math.max(x1 + barH, x2 - gap / 2f), barTop + barH), barH / 2f, barH / 2f, seg);

            seg.setColor(p.amber);
            canvas.drawRoundRect(new RectF(x2 + gap / 2f, barTop, x3, barTop + barH), barH / 2f, barH / 2f, seg);

            // Marker pin
            float vf = Math.max(0f, Math.min(1f, (val - min) / span));
            float mx = padX + usableW * vf;
            float my = barTop + barH / 2f;
            Paint pinOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
            pinOuter.setColor(p.surface);
            canvas.drawCircle(mx, my, dp(getContext(), 8.5f), pinOuter);
            Paint pinInner = new Paint(Paint.ANTI_ALIAS_FLAG);
            pinInner.setColor(p.textPrimary);
            canvas.drawCircle(mx, my, dp(getContext(), 5.5f), pinInner);

            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setColor(p.textMuted);
            lbl.setTextSize(sp(getContext(), 10.5f));
            float ly = barTop + barH + dp(getContext(), 18);
            lbl.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(lowLbl, x0, ly, lbl);
            lbl.setTextAlign(Paint.Align.CENTER);
            lbl.setColor(p.emerald);
            canvas.drawText(optLbl, (x1 + x2) / 2f, ly, lbl);
            lbl.setTextAlign(Paint.Align.RIGHT);
            lbl.setColor(p.textMuted);
            canvas.drawText(highLbl, x3, ly, lbl);
        }
    }

    // ==================== GOAL PROGRESS BAR ====================

    public static final class GoalProgressView extends View {
        private final MovingLifeThemeEngine.LabPalette p;
        private float progress01;
        private String startLbl = "";
        private String endLbl = "";

        public GoalProgressView(Context ctx, MovingLifeThemeEngine.LabPalette palette) {
            super(ctx);
            this.p = palette;
        }

        public void setProgress(float frac01, String startLabel, String targetLabel) {
            this.progress01 = Math.max(0f, Math.min(1f, frac01));
            this.startLbl = startLabel != null ? startLabel : "";
            this.endLbl = targetLabel != null ? targetLabel : "";
            setContentDescription(String.format(Locale.US, "Goal progress %d percent from %s to %s",
                    Math.round(progress01 * 100f), this.startLbl, this.endLbl));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float barH = dp(getContext(), 10);
            float top = dp(getContext(), 4);
            Paint tr = new Paint(Paint.ANTI_ALIAS_FLAG);
            tr.setColor(p.trackBg);
            canvas.drawRoundRect(new RectF(0, top, w, top + barH), barH / 2f, barH / 2f, tr);

            float fillW = Math.max(barH, w * progress01);
            Paint fl = new Paint(Paint.ANTI_ALIAS_FLAG);
            fl.setColor(p.accent);
            canvas.drawRoundRect(new RectF(0, top, fillW, top + barH), barH / 2f, barH / 2f, fl);

            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setColor(p.textMuted);
            lbl.setTextSize(sp(getContext(), 10.8f));
            float ly = top + barH + dp(getContext(), 16);
            lbl.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(startLbl, 0, ly, lbl);
            lbl.setTextAlign(Paint.Align.RIGHT);
            lbl.setColor(p.textPrimary);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            canvas.drawText(endLbl, w, ly, lbl);
        }
    }

    private static float[] normalizeBarWidths(float[] values, float usableW, float minSegW) {
        int n = values.length;
        float[] out = new float[n];
        float sum = 0f;
        for (float v : values) sum += Math.max(0f, v);
        if (sum <= 0f) return out;
        float rawSum = 0f;
        for (int i = 0; i < n; i++) {
            out[i] = Math.max(minSegW, usableW * (Math.max(0f, values[i]) / sum));
            rawSum += out[i];
        }
        if (rawSum > usableW && rawSum > 0f) {
            float scale = usableW / rawSum;
            for (int i = 0; i < n; i++) out[i] *= scale;
        }
        return out;
    }
}
