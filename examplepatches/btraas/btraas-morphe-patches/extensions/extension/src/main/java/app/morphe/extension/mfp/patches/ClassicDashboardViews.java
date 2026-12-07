package app.morphe.extension.mfp.patches;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Drawing views for the classic dashboard: progress rings, the logging progress arc,
 * linear bars, the weight line chart, the steps bar chart and a snapping card pager.
 */
@SuppressWarnings("unused")
final class ClassicDashboardViews {
    private ClassicDashboardViews() {
    }

    static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    /** Circular progress ring with an optional second segment (exercise) after the first. */
    static final class Ring extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progress = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint extra = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private float fraction;
        private float extraFraction;

        Ring(Context context, float strokeDp, int trackColor, int progressColor, int extraColor) {
            super(context);
            float stroke = strokeDp * density(context);
            for (Paint paint : new Paint[]{track, progress, extra}) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setStrokeCap(Paint.Cap.ROUND);
            }
            track.setStrokeCap(Paint.Cap.BUTT);
            track.setColor(trackColor);
            progress.setColor(progressColor);
            extra.setColor(extraColor);
        }

        void set(float fraction, float extraFraction) {
            this.fraction = Math.max(0, Math.min(1, fraction));
            this.extraFraction = Math.max(0, Math.min(1 - this.fraction, extraFraction));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float half = track.getStrokeWidth() / 2;
            oval.set(half, half, getWidth() - half, getHeight() - half);
            canvas.drawOval(oval, track);
            if (fraction > 0) canvas.drawArc(oval, -90, 360 * fraction, false, progress);
            if (extraFraction > 0) {
                canvas.drawArc(oval, -90 + 360 * fraction, 360 * extraFraction, false, extra);
            }
        }
    }

    /** The logging progress arc: a shallow upward curve with a gradient fill. */
    static final class Arc extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progress = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final android.graphics.PathMeasure measure = new android.graphics.PathMeasure();
        private final Path segment = new Path();
        private float fraction;
        private final int startColor;
        private final int endColor;

        Arc(Context context, int trackColor, int startColor, int endColor) {
            super(context);
            float stroke = 22 * density(context);
            for (Paint paint : new Paint[]{track, progress}) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setStrokeCap(Paint.Cap.ROUND);
            }
            track.setColor(trackColor);
            this.startColor = startColor;
            this.endColor = endColor;
        }

        void set(float fraction) {
            this.fraction = Math.max(0.04f, Math.min(1, fraction));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float stroke = track.getStrokeWidth();
            float w = getWidth();
            float h = getHeight();
            path.reset();
            path.moveTo(stroke, stroke);
            path.quadTo(w / 2, h * 2 - stroke * 3, w - stroke, stroke);
            canvas.drawPath(path, track);
            measure.setPath(path, false);
            segment.reset();
            measure.getSegment(0, measure.getLength() * fraction, segment, true);
            progress.setShader(new LinearGradient(0, 0, w, 0, startColor, endColor, Shader.TileMode.CLAMP));
            canvas.drawPath(segment, progress);
        }
    }

    /** Rounded horizontal progress bar. */
    static final class Bar extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progress = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private float fraction;

        Bar(Context context, int trackColor, int progressColor) {
            super(context);
            track.setColor(trackColor);
            progress.setColor(progressColor);
        }

        void set(float fraction) {
            this.fraction = Math.max(0, Math.min(1, fraction));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float r = getHeight() / 2f;
            rect.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(rect, r, r, track);
            if (fraction > 0) {
                rect.set(0, 0, Math.max(getHeight(), getWidth() * fraction), getHeight());
                canvas.drawRoundRect(rect, r, r, progress);
            }
        }
    }

    /** Weight line chart: 4 horizontal grid lines with labels, a line with dots, and x labels. */
    /**
     * Weight chart drawn like the Progress tab's: from the first entry to today, a scale of
     * round steps around the values, a smooth line and hollow dots on the entries.
     */
    static final class LineChart extends View {
        private static final float[] NICE = {0.5f, 1, 2, 2.5f, 5, 10, 20, 25, 50, 100};
        private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** Day index (0 = first day shown) and value. */
        private final List<float[]> points = new ArrayList<>();
        private int days = 1;
        private String[] xLabels = new String[0];

        LineChart(Context context, int gridColor, int lineColor, int labelColor, int cardColor) {
            super(context);
            float d = density(context);
            grid.setColor(gridColor);
            grid.setStrokeWidth(1 * d);
            line.setColor(lineColor);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(2.5f * d);
            line.setStrokeCap(Paint.Cap.ROUND);
            dotFill.setColor(cardColor);
            dotRing.setColor(lineColor);
            dotRing.setStyle(Paint.Style.STROKE);
            dotRing.setStrokeWidth(2.5f * d);
            label.setColor(labelColor);
            label.setTextSize(12 * context.getResources().getDisplayMetrics().scaledDensity);
        }

        /** Points by day index from 0 to days (today), and labels spread evenly over the days. */
        void set(List<float[]> points, int days, String[] xLabels) {
            this.points.clear();
            this.points.addAll(points);
            this.days = Math.max(1, days);
            this.xLabels = xLabels;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (points.isEmpty()) return;
            float d = density(getContext());
            float min = Float.MAX_VALUE;
            float max = -Float.MAX_VALUE;
            for (float[] p : points) {
                min = Math.min(min, p[1]);
                max = Math.max(max, p[1]);
            }
            // Four grid lines at round steps, with a little room above and below the values.
            float pad = Math.max((max - min) * 0.1f, 0.5f);
            float low = min - pad;
            float high = max + pad;
            float step = 0;
            float bottom = 0;
            for (float nice : NICE) {
                float base = (float) Math.floor(low / nice) * nice;
                if (base + 3 * nice >= high) {
                    step = nice;
                    bottom = base;
                    break;
                }
            }
            if (step == 0) {
                step = (float) Math.ceil((high - low) / 3 / 100) * 100;
                bottom = (float) Math.floor(low / step) * step;
            }
            float top = bottom + 3 * step;
            boolean decimals = step < 1;

            float labelWidth = label.measureText(decimals ? "000.0" : "000") + 8 * d;
            float dotRadius = 4 * d;
            float chartLeft = labelWidth + dotRadius;
            float chartRight = getWidth() - dotRadius - 2 * d;
            float labelHeight = label.getTextSize() + 10 * d;
            float chartTop = label.getTextSize() / 2 + 2 * d;
            float chartBottom = getHeight() - labelHeight;

            for (int i = 0; i < 4; i++) {
                float value = top - step * i;
                float y = chartTop + (chartBottom - chartTop) * i / 3f;
                canvas.drawLine(labelWidth, y, getWidth(), y, grid);
                String text = decimals ? String.format(java.util.Locale.getDefault(), "%.1f", value)
                        : String.valueOf(Math.round(value));
                canvas.drawText(text, 0, y + label.getTextSize() / 3, label);
            }

            // A smooth line: each segment is a curve that leaves and arrives level.
            float[][] xy = new float[points.size()][2];
            for (int i = 0; i < points.size(); i++) {
                float[] p = points.get(i);
                xy[i][0] = chartLeft + (chartRight - chartLeft) * p[0] / days;
                xy[i][1] = chartBottom - (p[1] - bottom) / (top - bottom) * (chartBottom - chartTop);
            }
            Path path = new Path();
            path.moveTo(xy[0][0], xy[0][1]);
            for (int i = 1; i < xy.length; i++) {
                float mid = (xy[i - 1][0] + xy[i][0]) / 2;
                path.cubicTo(mid, xy[i - 1][1], mid, xy[i][1], xy[i][0], xy[i][1]);
            }
            if (xy.length > 1) canvas.drawPath(path, line);
            for (float[] p : xy) {
                canvas.drawCircle(p[0], p[1], dotRadius, dotFill);
                canvas.drawCircle(p[0], p[1], dotRadius, dotRing);
            }

            for (int i = 0; i < xLabels.length; i++) {
                float x = xLabels.length == 1 ? chartRight
                        : chartLeft + (chartRight - chartLeft) * i / (xLabels.length - 1);
                float w = label.measureText(xLabels[i]);
                float left = Math.max(labelWidth, Math.min(getWidth() - w, x - w / 2));
                canvas.drawText(xLabels[i], left, getHeight() - 2 * d, label);
            }
        }
    }

    /** Steps bar chart with a dashed goal line. */
    static final class BarChart extends View {
        private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int[] values = new int[0];
        private int goal;
        private String[] xLabels = new String[0];

        BarChart(Context context, int barColor, int gridColor, int labelColor) {
            super(context);
            float d = density(context);
            bar.setColor(barColor);
            bar.setStrokeCap(Paint.Cap.ROUND);
            grid.setColor(gridColor);
            grid.setStrokeWidth(1 * d);
            label.setColor(labelColor);
            label.setTextSize(12 * context.getResources().getDisplayMetrics().scaledDensity);
        }

        void set(int[] values, int goal, String[] xLabels) {
            this.values = values;
            this.goal = goal;
            this.xLabels = xLabels;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = density(getContext());
            int max = Math.max(goal, 1);
            for (int v : values) max = Math.max(max, v);
            float labelHeight = xLabels.length == 0 ? 0 : label.getTextSize() + 8 * d;
            float bottom = getHeight() - labelHeight;
            float top = 4 * d;
            canvas.drawLine(0, bottom, getWidth(), bottom, grid);
            if (goal > 0) {
                float y = bottom - (bottom - top) * goal / max;
                canvas.drawLine(0, y, getWidth(), y, grid);
            }
            if (values.length == 0) return;
            float slot = getWidth() / (float) values.length;
            bar.setStrokeWidth(Math.max(2 * d, Math.min(10 * d, slot * 0.55f)));
            float cap = bar.getStrokeWidth() / 2;
            for (int i = 0; i < values.length; i++) {
                if (values[i] <= 0) continue;
                float x = slot * (i + 0.5f);
                float y = bottom - (bottom - top) * values[i] / max;
                canvas.drawLine(x, bottom - cap, x, Math.min(bottom - cap, y + cap), bar);
            }
            for (int i = 0; i < xLabels.length; i++) {
                if (xLabels[i] == null) continue;
                float x = slot * (i + 0.5f) - label.measureText(xLabels[i]) / 2;
                canvas.drawText(xLabels[i], Math.max(0, x), getHeight() - 2 * d, label);
            }
        }
    }

    /**
     * Horizontal card pager. Pages are as wide as the pager minus the peek of the next
     * card, and snap into place when a swipe ends. Calls the listener with the page.
     */
    static final class Pager extends HorizontalScrollView {
        interface Listener {
            void onPage(int page);
        }

        private final LinearLayout row;
        private final int startPadding;
        private final int endPadding;
        private final int spacing;
        private int page;
        private Listener listener;
        private float downX;
        private long downTime;

        Pager(Context context, int startPaddingDp, int endPaddingDp, int spacingDp) {
            super(context);
            float d = density(context);
            startPadding = Math.round(startPaddingDp * d);
            endPadding = Math.round(endPaddingDp * d);
            spacing = Math.round(spacingDp * d);
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setClipToPadding(false);
            row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(startPadding, 0, endPadding, 0);
            row.setClipToPadding(false);
            addView(row);
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        int pageWidth() {
            int width = getWidth() > 0 ? getWidth() : getResources().getDisplayMetrics().widthPixels;
            return width - startPadding - endPadding;
        }

        void addPage(View page) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    pageWidth(), ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row.getChildCount() > 0) params.leftMargin = spacing;
            row.addView(page, params);
        }

        int pageCount() {
            return row.getChildCount();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            for (int i = 0; i < row.getChildCount(); i++) {
                ViewGroup.LayoutParams params = row.getChildAt(i).getLayoutParams();
                params.width = pageWidth();
                row.getChildAt(i).setLayoutParams(params);
            }
            post(() -> scrollTo(page * (pageWidth() + spacing), 0));
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            // A swipe that starts on a card goes to the card first.
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downTime = event.getEventTime();
            }
            return super.onInterceptTouchEvent(event);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downTime = event.getEventTime();
            }
            boolean handled = super.onTouchEvent(event);
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                float dx = event.getX() - downX;
                long dt = Math.max(1, event.getEventTime() - downTime);
                int target = Math.round(getScrollX() / (float) (pageWidth() + spacing));
                // A quick swipe moves one page even if it did not travel half a page.
                if (Math.abs(dx) / dt > 0.3f && Math.abs(dx) > 20 * density(getContext())) {
                    target = page + (dx < 0 ? 1 : -1);
                }
                snapTo(target);
            }
            return handled;
        }

        @Override
        public void fling(int velocityX) {
            // Snapping replaces flinging.
        }

        void snapTo(int target) {
            target = Math.max(0, Math.min(pageCount() - 1, target));
            page = target;
            smoothScrollTo(target * (pageWidth() + spacing), 0);
            if (listener != null) listener.onPage(target);
        }
    }

    /** Page indicator dots. */
    static final class Dots extends View {
        private final Paint active = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint inactive = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int count;
        private int selected;

        Dots(Context context, int activeColor, int inactiveColor) {
            super(context);
            active.setColor(activeColor);
            inactive.setColor(inactiveColor);
        }

        void set(int count, int selected) {
            this.count = count;
            this.selected = selected;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (count <= 1) return;
            float d = density(getContext());
            float r = 4 * d;
            float gap = 8 * d;
            float total = count * r * 2 + (count - 1) * gap;
            float x = (getWidth() - total) / 2 + r;
            for (int i = 0; i < count; i++) {
                canvas.drawCircle(x, getHeight() / 2f, r, i == selected ? active : inactive);
                x += r * 2 + gap;
            }
        }
    }
}
