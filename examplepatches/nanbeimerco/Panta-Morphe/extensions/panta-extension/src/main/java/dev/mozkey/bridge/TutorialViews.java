package dev.mozkey.bridge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;

/** The tutorial's Material 3 Expressive pieces, drawn in code. */
final class TutorialViews {
    private TutorialViews() {}

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    /** {lobes, depth} of the M3 shapes used: cookies, a clover, a sunny, a flower. */
    static final float[][] SHAPES = {{9, 0.055f}, {4, 0.13f}, {8, 0.075f}, {6, 0.085f}, {12, 0.045f}};

    private static float radius(float[] shape, double angle) {
        return 1 - shape[1] + shape[1] * (float) Math.cos(shape[0] * angle);
    }

    /** [from] turning into [to] (t 0..1), radius [r] around (cx, cy), turned by [turn]. */
    static void shape(Path out, float[] from, float[] to, float t, float cx, float cy, float r, double turn) {
        out.reset();
        final int n = 180;
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            float q = (radius(from, a) * (1 - t) + radius(to, a) * t) * r;
            float x = cx + q * (float) Math.cos(a + turn), y = cy + q * (float) Math.sin(a + turn);
            if (i == 0) out.moveTo(x, y); else out.lineTo(x, y);
        }
        out.close();
    }

    // ------------------------------------------------------------------ the badge

    /** A slowly turning shape with a number in it, that spins into another with a check. */
    static final class Badge extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float[] from = SHAPES[0], to = SHAPES[0];
        private float t = 1f, spin, mark = 1f;
        private String label = "";
        private int icon = -1, fill, ink;
        private boolean turning = true;
        private ValueAnimator anim;

        Badge(Context c) {
            super(c);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        /** [icon] of LucideIcon, or -1 for [label]. */
        void set(int shape, String label, int icon, int fill, int ink, boolean animate) {
            float[] next = SHAPES[shape % SHAPES.length];
            this.label = label;
            this.icon = icon;
            this.fill = fill;
            this.ink = ink;
            if (anim != null) anim.cancel();
            from = to;
            to = next;
            if (!animate || !Tutorial.moving()) {
                t = mark = 1f;
                spin = 0;
                invalidate();
                return;
            }
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.5f, 180f);
            anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(s.durationMs());
            anim.setInterpolator(s);
            anim.addUpdateListener(a -> {
                float f = (float) a.getAnimatedValue();
                t = Math.max(0f, Math.min(1f, f));
                mark = f;
                spin = f * (float) Math.PI;
                invalidate();
            });
            anim.start();
        }

        Badge still() {
            turning = false;
            return this;
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy);
            boolean run = turning && Tutorial.moving();
            double turn = spin + (run ? SystemClock.uptimeMillis() % 24000 / 24000.0 * 2 * Math.PI : 0);
            shape(path, from, to, t, cx, cy, r, turn);
            paint.setColor(fill);
            c.drawPath(path, paint);
            c.save();
            c.scale(mark, mark, cx, cy);
            if (icon >= 0) {
                LucideIcon d = new LucideIcon(icon, ink);
                int h = Math.round(r * 0.5f);
                d.setBounds(Math.round(cx) - h, Math.round(cy) - h, Math.round(cx) + h, Math.round(cy) + h);
                d.draw(c);
            } else if (!label.isEmpty()) {
                text.setColor(ink);
                text.setTextSize(r * 0.85f);
                Paint.FontMetrics m = text.getFontMetrics();
                c.drawText(label, cx, cy - (m.ascent + m.descent) / 2, text);
            }
            c.restore();
            if (run && isShown()) postInvalidateOnAnimation();
        }
    }

    // ------------------------------------------------------------------ the welcome picture

    /** Shapes with 漢字, あ and A in them, over each other. */
    static final class Hero extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int[] colors;
        private float shown = 1f;

        /** Three pairs: fill, ink. */
        Hero(Context c, int[] colors) {
            super(c);
            this.colors = colors;
            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void enter() {
            if (!Tutorial.moving()) return;
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.55f, 160f);
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(s.durationMs());
            a.setInterpolator(s);
            a.addUpdateListener(x -> {
                shown = (float) x.getAnimatedValue();
                invalidate();
            });
            a.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float h = getHeight(), cx = getWidth() / 2f;
            boolean run = Tutorial.moving();
            double turn = run ? SystemClock.uptimeMillis() % 30000 / 30000.0 * 2 * Math.PI : 0.3;
            one(c, cx - h * 0.52f, h * 0.66f, h * 0.30f, 1, -turn, 1, "あ");
            one(c, cx + h * 0.56f, h * 0.60f, h * 0.27f, 2, turn, 2, "A");
            one(c, cx, h * 0.46f, h * 0.44f, 0, turn, 0, "漢");
            if (run && isShown()) postInvalidateOnAnimation();
        }

        private void one(Canvas c, float x, float y, float r, int shape, double turn, int color, String s) {
            r *= Math.max(0f, shown);
            shape(path, SHAPES[shape], SHAPES[shape], 1f, x, y, r, turn);
            paint.setColor(colors[color * 2]);
            c.drawPath(path, paint);
            text.setColor(colors[color * 2 + 1]);
            text.setTextSize(r * 0.95f);
            Paint.FontMetrics m = text.getFontMetrics();
            c.drawText(s, x, y - (m.ascent + m.descent) / 2, text);
        }
    }

    // ------------------------------------------------------------------ progress

    /** M3 Expressive's wavy progress: the part done is a moving wave, the rest a straight track. */
    static final class Wave extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float value;
        private ValueAnimator anim;

        private final int on, off;

        Wave(Context c, int on, int off) {
            super(c);
            this.on = on;
            this.off = off;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void set(float v, boolean animate) {
            setContentDescription("進み具合 " + Math.round(v * 100) + "%");
            if (anim != null) anim.cancel();
            if (!animate || !Tutorial.moving()) {
                value = v;
                invalidate();
                return;
            }
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.8f, 200f);
            anim = ValueAnimator.ofFloat(value, v);
            anim.setDuration(s.durationMs());
            anim.setInterpolator(s);
            anim.addUpdateListener(a -> {
                value = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float u = getResources().getDisplayMetrics().density, w = 4 * u, cy = getHeight() / 2f;
            float left = w / 2, right = getWidth() - w / 2;
            float end = left + (right - left) * Math.max(0f, Math.min(1f, value));
            paint.setStrokeWidth(w);
            float gap = value <= 0f ? 0 : 8 * u;
            if (end + gap < right) {
                paint.setColor(off);
                c.drawLine(end + gap, cy, right, cy, paint);
            }
            paint.setColor(on);
            c.drawPoint(right, cy, paint);
            if (value <= 0f) return;
            boolean run = Tutorial.moving();
            float length = 32 * u;
            float phase = run ? SystemClock.uptimeMillis() % 1600 / 1600f : 0;
            // Straight at the very beginning and once full, as M3's.
            float amp = 3 * u * Math.min(1f, Math.min(value / 0.08f, Math.max(0f, (1f - value) / 0.05f)));
            path.reset();
            for (float x = left; ; x += 2 * u) {
                boolean last = x >= end;
                if (last) x = end;
                float y = cy + amp * (float) Math.sin(2 * Math.PI * (x / length - phase));
                if (x == left) path.moveTo(x, y); else path.lineTo(x, y);
                if (last) break;
            }
            c.drawPath(path, paint);
            if (run && amp > 0 && isShown()) postInvalidateOnAnimation();
        }
    }

    // ------------------------------------------------------------------ the burst

    /** Little shapes flying out of a point, over everything; touches pass through. */
    static final class Burst extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float[][] bits = new float[16][];
        private final int[] colors;
        private float x, y, t = 1f;

        Burst(Context c, int[] colors) {
            super(c);
            this.colors = colors;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void from(View v) {
            if (!Tutorial.moving()) return;
            int[] a = new int[2], b = new int[2];
            v.getLocationInWindow(a);
            getLocationInWindow(b);
            x = a[0] - b[0] + v.getWidth() / 2f;
            y = a[1] - b[1] + v.getHeight() / 2f;
            Random r = new Random();
            for (int i = 0; i < bits.length; i++) {
                double angle = 2 * Math.PI * (i + r.nextFloat() * 0.6) / bits.length;
                bits[i] = new float[] {(float) angle, 70 + r.nextFloat() * 90, 5 + r.nextFloat() * 6, r.nextInt(SHAPES.length)};
            }
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(800);
            va.setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
            va.addUpdateListener(z -> {
                t = (float) z.getAnimatedValue();
                invalidate();
            });
            va.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            if (t >= 1f || bits[0] == null) return;
            float u = getResources().getDisplayMetrics().density;
            for (int i = 0; i < bits.length; i++) {
                float[] b = bits[i];
                float d = b[1] * u * t, r = b[2] * u * (1 - t * 0.6f);
                float[] s = SHAPES[(int) b[3]];
                shape(path, s, s, 1f, x + d * (float) Math.cos(b[0]), y + d * (float) Math.sin(b[0]), r, t * 3);
                int col = colors[i % colors.length];
                paint.setColor((col & 0x00FFFFFF) | (Math.round(255 * Math.min(1f, (1 - t) * 2)) << 24));
                c.drawPath(path, paint);
            }
        }
    }

    // ------------------------------------------------------------------ buttons

    /** A full pill whose corners tighten while it is pressed. */
    static TextView button(Context c, String label, int fill, int ink, Runnable onTap) {
        TextView b = new TextView(c) {
            @Override
            public CharSequence getAccessibilityClassName() {
                return android.widget.Button.class.getName();
            }
        };
        b.setText(label);
        b.setTextColor(ink);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setPadding(dp(c, 20), 0, dp(c, 20), 0);
        b.setMinimumHeight(dp(c, 56));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        float rest = dp(c, 28), tight = dp(c, 14);
        g.setCornerRadius(rest);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(rest);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf((ink & 0x00FFFFFF) | 0x24000000), g, mask));
        b.setOnClickListener(v -> onTap.run());
        final float[] now = {0f};
        final ValueAnimator[] anim = {null};
        b.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_UP && a != MotionEvent.ACTION_CANCEL) return false;
            boolean down = a == MotionEvent.ACTION_DOWN;
            if (anim[0] != null) anim[0].cancel();
            SegmentStrip.Spring s = new SegmentStrip.Spring(down ? 0.8f : 0.5f, 800f);
            ValueAnimator va = ValueAnimator.ofFloat(now[0], down ? 1f : 0f);
            va.setDuration(s.durationMs());
            va.setInterpolator(s);
            va.addUpdateListener(x -> {
                now[0] = (float) x.getAnimatedValue();
                float r = Math.max(0f, rest + (tight - rest) * now[0]);
                g.setCornerRadius(r);
                mask.setCornerRadius(r);
                // In a group the pressed one grows and its neighbour gives way.
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                Object w = v.getTag();
                if (w instanceof Float && lp instanceof LinearLayout.LayoutParams) {
                    ((LinearLayout.LayoutParams) lp).weight = (Float) w * (1 + 0.15f * now[0]);
                    v.requestLayout();
                }
            });
            anim[0] = va;
            va.start();
            return false;
        });
        return b;
    }

    /** Buttons side by side, each as wide as its weight says. */
    static LinearLayout group(Context c, float[] weights, TextView... buttons) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setTag(weights[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(c, 56), weights[i]);
            if (i > 0) lp.setMarginStart(dp(c, 8));
            row.addView(buttons[i], lp);
        }
        return row;
    }
}
