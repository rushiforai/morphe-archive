package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;

/**
 * Coloured skip-segment marks on the player's progress bar (Stremio Enhanced idea 4).
 * Intro, recap, credits, and preview each have their own distinct colour. Only segments that would
 * be offered under the current settings are drawn, never on movies. Vimu's player has the same bar
 * and uses this class too (VIMU-1). The bar is the stock leanback
 * SeekBar (TV 1.6.12): the marks live in that view's ViewOverlay, so they follow its bounds, alpha
 * and visibility, i.e. they show exactly while Stremio's controls show. The Compose players have no
 * bar view: {@link ComposeSeekMarks} draws the same marks there. Pure helpers first (unit tested on a PC),
 * Android code below. Main thread only, every Android call fail-soft.
 */
public final class SeekMarks {
    // Muted 2026-11: same hues as the originals, HSV saturation x0.72, value x0.95, fully opaque.
    // intro was 0xE6FFC107, credits were 0xE62196F3, preview was 0xE64CAF50 (see REPORT.md for the table).
    // Passed ranges keep the same muted colour (2026-11-14 follow-up removed the darker passed shade).
    static final int COLOR_INTRO = 0xFFF2C849;
    /** Vivid muted coral-red (hue ~354 deg) so recaps stand out clearly from yellow intros and purple progress. */
    static final int COLOR_RECAP = 0xFFEB5E6B;
    static final int COLOR_CREDITS = 0xFF57A7E7;
    static final int COLOR_PREVIEW = 0xFF63A665;

    private SeekMarks() {
    }

    public static final class Mark {
        final double startFrac;
        final double endFrac;
        final int color;
        final String label;

        Mark(double startFrac, double endFrac, int color, String label) {
            this.startFrac = startFrac;
            this.endFrac = endFrac;
            this.color = color;
            this.label = label;
        }
    }

    /** Pure. Marks for the segments that would be OFFERED under the settings. */
    public static Mark[] build(double[] starts, double[] ends, String[] labels, int n, double durationSec,
                        boolean enabled, boolean movie, boolean recaps, boolean creditsOff, boolean previews) {
        if (!enabled || movie || !(durationSec > 0) || Double.isInfinite(durationSec)
                || starts == null || ends == null || labels == null) {
            return new Mark[0];
        }
        int count = Math.max(0, Math.min(n, Math.min(starts.length, Math.min(ends.length, labels.length))));
        Mark[] temp = new Mark[count];
        int valid = 0;
        for (int i = 0; i < count; i++) {
            double s = starts[i];
            double e = ends[i];
            String l = labels[i];
            if (l == null || Double.isNaN(s) || Double.isNaN(e) || Double.isInfinite(s) || Double.isInfinite(e)) continue;
            if (e <= s || s >= durationSec) continue;
            if ("recap".equals(l) && !recaps) continue;
            if ("credits".equals(l) && creditsOff) continue;
            if ("preview".equals(l) && !previews) continue;
            int color;
            if ("OP".equals(l)) color = COLOR_INTRO;
            else if ("recap".equals(l)) color = COLOR_RECAP;
            else if ("credits".equals(l)) color = COLOR_CREDITS;
            else if ("preview".equals(l)) color = COLOR_PREVIEW;
            else continue;
            double sFrac = Math.max(0.0, Math.min(1.0, s / durationSec));
            double eFrac = Math.max(0.0, Math.min(1.0, e / durationSec));
            if (eFrac <= sFrac) continue;
            temp[valid++] = new Mark(sFrac, eFrac, color, l);
        }
        Mark[] result = new Mark[valid];
        System.arraycopy(temp, 0, result, 0, valid);
        return result;
    }

    /** Pure. Clamp v into [lo, hi]. */
    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    /** Pure. Mark height = 1.5 x the current track height, centred on the track, never taller than the view. */
    static float markHeight(float trackH, float viewH) {
        if (!(trackH > 0) || !(viewH > 0)) return 0f;
        float h = trackH * 1.5f;
        return Math.min(h, viewH);
    }

    /**
     * Pure. Time-to-x for every mark in one place (unit tested off-device). out must hold at
     * least 2*marks.length floats; out[2i], out[2i+1] is the {x0,x1} span of marks[i] on a track
     * running from trackL to trackR px. Marks are expected in ascending time order, as build()
     * emits them. Each span is clamped to the track (a range reaching the end of the file ends
     * exactly at the track end). markH is the mark height (1.5 x track height): a mark whose
     * natural width is less than markH becomes a dot, a circle of diameter max(markH, minPx)
     * centred on the range midpoint and clamped inside the track. minPx only floors that
     * diameter on very thin bars. Neighbouring spans keep at least gapPx of unpainted track
     * between them: the chapter look, implemented as transparency, never a painted line.
     */
    static void layoutSpans(Mark[] marks, float trackL, float trackR, float markH, float minPx, float gapPx, float[] out) {
        float dotD = markH > minPx ? markH : minPx;
        boolean[] isDot = new boolean[marks.length];
        float trackW = trackR - trackL;
        for (int i = 0; i < marks.length; i++) {
            float x0;
            float x1;
            boolean dot = false;
            if (!(trackW > 0)) {
                x0 = trackL;
                x1 = trackL;
            } else {
                Mark m = marks[i];
                float nx0 = clamp(trackL + (float) (m.startFrac * trackW), trackL, trackR);
                float nx1 = clamp(trackL + (float) (m.endFrac * trackW), trackL, trackR);
                if (nx1 - nx0 < dotD) {
                    float center = (nx0 + nx1) / 2.0f;
                    x0 = center - dotD / 2.0f;
                    x1 = center + dotD / 2.0f;
                    if (x0 < trackL) {
                        x1 += trackL - x0;
                        x0 = trackL;
                    }
                    if (x1 > trackR) {
                        x0 -= x1 - trackR;
                        x1 = trackR;
                    }
                    if (x0 < trackL) x0 = trackL;
                    dot = true;
                } else {
                    x0 = nx0;
                    x1 = nx1;
                }
            }
            isDot[i] = dot;
            out[2 * i] = x0;
            out[2 * i + 1] = x1;
        }
        for (int i = 1; i < marks.length; i++) {
            if (isDot[i - 1] && !isDot[i]) continue;
            float need = out[2 * i - 1] + gapPx;
            if (out[2 * i] < need) {
                if (isDot[i]) {
                    float shift = need - out[2 * i];
                    if (out[2 * i + 1] + shift <= trackR) {
                        out[2 * i] += shift;
                        out[2 * i + 1] += shift;
                    } else if (!isDot[i - 1]) {
                        out[2 * i] = trackR - dotD;
                        out[2 * i + 1] = trackR;
                        float allowed = out[2 * i] - gapPx;
                        if (allowed - out[2 * i - 2] >= dotD) out[2 * i - 1] = allowed;
                        else out[2 * i - 1] = out[2 * i - 2] + dotD;
                    } else {
                        float nl0 = out[2 * i - 2] - shift;
                        if (nl0 >= trackL) {
                            out[2 * i - 2] = nl0;
                            out[2 * i - 1] -= shift;
                        } else {
                            out[2 * i - 1] -= out[2 * i - 2] - trackL;
                            out[2 * i - 2] = trackL;
                        }
                    }
                } else {
                    out[2 * i] = Math.min(need, trackR);
                    if (out[2 * i + 1] - out[2 * i] < minPx) {
                        out[2 * i + 1] = Math.min(out[2 * i] + minPx, trackR);
                    }
                }
            }
        }
        for (int i = marks.length - 1; i >= 1; i--) {
            if (!(isDot[i - 1] && !isDot[i])) continue;
            float need = out[2 * i - 1] + gapPx;
            if (out[2 * i] < need) {
                float deficit = need - out[2 * i];
                float nl0 = out[2 * i - 2] - deficit;
                if (nl0 >= trackL) {
                    out[2 * i - 2] = nl0;
                    out[2 * i - 1] -= deficit;
                } else {
                    float shift = out[2 * i - 2] - trackL;
                    out[2 * i - 2] = trackL;
                    out[2 * i - 1] -= shift;
                    float nr0 = out[2 * i - 1] + gapPx;
                    out[2 * i] = nr0;
                    if (out[2 * i + 1] - nr0 < dotD) {
                        out[2 * i + 1] = Math.min(nr0 + dotD, trackR);
                    }
                }
            }
        }
    }

    /**
     * Pure. The bar of the Compose players (Seekbar.kt): a 4 dp track over the full {@code width} and a 20 dp knob box
     * centred on it, {@code half} = 10 dp in px. Returns {left, top, right, bottom} per mark, seen from the knob box
     * before it is moved: that box lies at the start of the bar, which is its right end in a right-to-left layout.
     */
    static float[] knobRects(Mark[] marks, float width, float half, boolean rtl) {
        if (marks == null || !(width > 0) || !(half > 0)) return new float[0];
        float dp = half / 10f;
        float markH = markHeight(4f * dp, 2f * half);
        float[] spans = new float[2 * marks.length];
        layoutSpans(marks, 0f, width, markH, 3f * dp, 1.5f * dp, spans);
        float[] out = new float[4 * marks.length];
        for (int i = 0; i < marks.length; i++) {
            out[4 * i] = rtl ? 2f * half - spans[2 * i + 1] : spans[2 * i];
            out[4 * i + 1] = half - markH / 2f;
            out[4 * i + 2] = rtl ? 2f * half - spans[2 * i] : spans[2 * i + 1];
            out[4 * i + 3] = half + markH / 2f;
        }
        return out;
    }

    /** Pure. Cheap content hash of the inputs of build(): the caller rebuilds only when it changes. */
    static long signature(double[] starts, double[] ends, String[] labels, int n, double durationSec,
                          boolean enabled, boolean movie, boolean recaps, boolean creditsOff, boolean previews) {
        long h = 17L;
        h = h * 31L + (enabled ? 1 : 0);
        h = h * 31L + (movie ? 1 : 0);
        h = h * 31L + (recaps ? 1 : 0);
        h = h * 31L + (creditsOff ? 1 : 0);
        h = h * 31L + (previews ? 1 : 0);
        h = h * 31L + Math.round(durationSec);
        h = h * 31L + n;
        if (starts != null && ends != null && labels != null) {
            int count = Math.max(0, Math.min(n, Math.min(starts.length, Math.min(ends.length, labels.length))));
            for (int i = 0; i < count; i++) {
                h = h * 31L + Math.round(starts[i] * 10.0);
                h = h * 31L + Math.round(ends[i] * 10.0);
                h = h * 31L + (labels[i] != null ? labels[i].hashCode() : 0);
            }
        }
        return h;
    }

    /** Pure. The "Show skip marks" switch: off means no marks at all. */
    static Mark[] gate(Mark[] marks, boolean switchOn) {
        return switchOn ? marks : null;
    }

    /** Reads the "Show skip marks" switch (default on); on when the context is unavailable. */
    private static boolean switchOn(View root) {
        try {
            return root == null || IntroSkipPrefs.isSeekMarksEnabled(root.getContext());
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Owns the overlay on ONE found bar view. Main thread only. */
    public static final class Controller {
        private View bar;
        private MarkDrawable drawable;
        private long lastSearchMs;
        private int missStreak;
        private Mark[] shown;

        /**
         * Finds the bar under root (cached, re-searched at most every 2 s, 20 s after repeated
         * misses), installs/updates the overlay, or removes it when marks is null/empty or the "Show skip
         * marks" switch is off (read on every call, so toggling it takes effect live). Returns a
         * short note only when its state changed in a way worth one log line, else null.
         */
        public String update(View root, Mark[] allMarks, long nowMs) {
            try {
                Mark[] marks = gate(allMarks, switchOn(root));
                if (marks == null || marks.length == 0) {
                    boolean had = drawable != null;
                    clear();
                    return had ? "marks cleared" : null;
                }
                if (bar != null && Build.VERSION.SDK_INT >= 19 && !bar.isAttachedToWindow()) clear();
                if (bar == null) {
                    long backoff = missStreak > 3 ? 20000L : 2000L;
                    if (lastSearchMs != 0 && nowMs - lastSearchMs < backoff) return null;
                    lastSearchMs = nowMs;
                    View found = findBar(root, new int[1]);
                    if (found == null) {
                        missStreak++;
                        return missStreak == 1 ? "no seek bar in view tree (Compose?)" : null;
                    }
                    missStreak = 0;
                    bar = found;
                    drawable = new MarkDrawable(found);
                    found.getOverlay().add(drawable);
                    found.addOnLayoutChangeListener(drawable);
                    drawable.updateBounds();
                    drawable.setMarks(marks);
                    shown = marks;
                    return "bar found: " + found.getClass().getName();
                }
                if (shown != marks && !sameMarks(shown, marks)) {
                    drawable.setMarks(marks);
                    shown = marks;
                }
            } catch (Throwable ignored) {
                clear();
            }
            return null;
        }

        public void clear() {
            try {
                if (bar != null && drawable != null) {
                    bar.getOverlay().remove(drawable);
                    bar.removeOnLayoutChangeListener(drawable);
                    bar.invalidate();
                }
            } catch (Throwable ignored) {
            }
            bar = null;
            drawable = null;
            shown = null;
            missStreak = 0;
        }

        private static View findBar(View v, int[] visited) {
            if (v == null || visited[0] > 2500) return null;
            visited[0]++;
            try {
                if (v.getId() != View.NO_ID && "playback_progress".equals(v.getResources().getResourceEntryName(v.getId()))) {
                    return v;
                }
            } catch (Throwable ignored) {
            }
            for (Class<?> c = v.getClass(); c != null; c = c.getSuperclass()) {
                if ("SeekBar".equals(c.getSimpleName()) && c.getName().startsWith("androidx.leanback")) return v;
            }
            if (v instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) v;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View result = findBar(group.getChildAt(i), visited);
                    if (result != null) return result;
                }
            }
            return null;
        }

        private static boolean sameMarks(Mark[] a, Mark[] b) {
            if (a == b) return true;
            if (a == null || b == null || a.length != b.length) return false;
            for (int i = 0; i < a.length; i++) {
                if (a[i].startFrac != b[i].startFrac || a[i].endFrac != b[i].endFrac || a[i].color != b[i].color) return false;
            }
            return true;
        }
    }

    /** Drawn in the bar's own overlay, on top of its progress; track maths mirror leanback SeekBar.calculate(). */
    private static final class MarkDrawable extends Drawable implements View.OnLayoutChangeListener {
        private final View bar;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path knobHole = new Path();
        private float[] spans = new float[8];
        private Mark[] marks;
        private float barH;
        private float activeBarH;
        private float activeR;
        private float density;
        private Method getProgress;
        private Method getMax;

        MarkDrawable(View bar) {
            this.bar = bar;
            paint.setStyle(Paint.Style.FILL);
            Context ctx = bar.getContext();
            Resources res = ctx.getResources();
            density = res.getDisplayMetrics().density;
            barH = dimen(res, ctx, "lb_playback_transport_progressbar_bar_height", 4f * density);
            activeBarH = dimen(res, ctx, "lb_playback_transport_progressbar_active_bar_height", barH);
            activeR = dimen(res, ctx, "lb_playback_transport_progressbar_active_radius", 6f * density);
        }

        private static float dimen(Resources res, Context ctx, String name, float fallback) {
            try {
                int id = res.getIdentifier(name, "dimen", ctx.getPackageName());
                return id != 0 ? res.getDimension(id) : fallback;
            } catch (Throwable ignored) {
                return fallback;
            }
        }

        void setMarks(Mark[] marks) {
            this.marks = marks;
            bar.invalidate();
        }

        void updateBounds() {
            setBounds(0, 0, bar.getWidth(), bar.getHeight());
        }

        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            updateBounds();
        }

        @Override
        public void draw(Canvas canvas) {
            try {
                Mark[] list = marks;
                if (list == null || list.length == 0) return;
                int w = bar.getWidth();
                int h = bar.getHeight();
                boolean focused = bar.isFocused();
                // Stock calculate(): the background rect is always inset by barH/2 on the sides;
                // its height is barH idle, activeBarH focused. The mark copies that rect exactly.
                float trackH = focused ? activeBarH : barH;
                if (!(trackH > 0)) return;
                float top = (h - trackH) / 2f;
                float bottom = top + trackH;
                // Pill/dot: 1.5 x the current track height, centred on the track
                // (idle and focused each use their own trackH), full pill radius, never
                // taller than the view. A span narrower than markH is a dot (circle of
                // diameter markH, clamped inside the track). Horizontal spans stay clamped
                // to the track, so a taller end pill/dot still never passes the track edge.
                float markH = markHeight(trackH, (float) h);
                if (!(markH > 0)) return;
                float cyMark = (top + bottom) / 2f;
                float markTop = cyMark - markH / 2f;
                float markBottom = cyMark + markH / 2f;
                float radius = markH / 2f;
                float trackL = barH / 2f;
                float trackR = w - barH / 2f;
                if (!(trackR > trackL)) return;
                if (spans.length < 2 * list.length) spans = new float[2 * list.length];
                layoutSpans(list, trackL, trackR, markH, 3f * density, 1.5f * density, spans);
                double playhead = playheadFrac();
                // The overlay paints after the bar's own onDraw, so without a cutout the marks
                // would cover the thumb. Clip the knob circle out using the stock knob maths:
                // centre inset + progress * (width - 2 * inset), radius inset.
                float inset = focused ? activeR : barH / 2f;
                float knobX = inset + (float) (playhead * (w - 2f * inset));
                float cy = h / 2f;
                int saved = canvas.save();
                knobHole.rewind();
                knobHole.addCircle(knobX, cy, inset, Path.Direction.CW);
                if (Build.VERSION.SDK_INT >= 26) canvas.clipOutPath(knobHole);
                else canvas.clipPath(knobHole, Region.Op.DIFFERENCE);
                for (int i = 0; i < list.length; i++) {
                    float x0 = spans[2 * i];
                    float x1 = spans[2 * i + 1];
                    if (!(x1 > x0)) continue;
                    rect.set(x0, markTop, x1, markBottom);
                    paint.setColor(list[i].color);
                    paint.setAlpha(255);
                    canvas.drawRoundRect(rect, radius, radius, paint);
                }
                canvas.restoreToCount(saved);
            } catch (Throwable ignored) {
            }
        }

        /** 0..1 playhead from the bar's own progress/max; 0 when unreadable. Never throws. */
        private double playheadFrac() {
            try {
                if (getProgress == null || getMax == null) {
                    getProgress = bar.getClass().getMethod("getProgress");
                    getMax = bar.getClass().getMethod("getMax");
                }
                int p = ((Integer) getProgress.invoke(bar)).intValue();
                int m = ((Integer) getMax.invoke(bar)).intValue();
                if (m <= 0) return 0.0;
                return Math.max(0.0, Math.min(1.0, p / (double) m));
            } catch (Throwable ignored) {
                return 0.0;
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
