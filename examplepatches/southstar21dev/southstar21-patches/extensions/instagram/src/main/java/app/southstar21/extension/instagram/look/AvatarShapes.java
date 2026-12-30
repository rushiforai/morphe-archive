package app.southstar21.extension.instagram.look;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.liquidglass.InstagramStyle;

/**
 * Profile pictures as rounded squares. The patch points Instagram's round avatar view (its
 * outline provider, its bitmap drawable's oval and its border) and the story ring's full circle
 * here. The outline is answered once per size, as Android asks; the drawn shapes only swap an
 * oval for a rounded rectangle, which costs no more. The setting is read once per process, on the
 * first call, so a change takes a restart like the rest of Look. With Circle every hook hands the
 * call straight back.
 */
public final class AvatarShapes {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Rounded profile pictures");
    /** The corner as a share of the picture's side. */
    static final float CORNER = 0.28f;

    private AvatarShapes() {
    }

    /** The views that have a RingFollower. Main thread. */
    private static final Map<View, Boolean> FOLLOWED = new WeakHashMap<>();

    /** 0 not read yet, 1 circle, 2 rounded square. Read once, then kept until the process ends. */
    private static volatile int mode;
    private static volatile boolean failed;

    private static boolean rounded() {
        int m = mode;
        if (m == 0) {
            m = 1;
            try {
                if (LookEngine.supported() && LookPatch.SETTINGS.isActive()
                        && LookSettings.AVATARS.get() == LookSettings.AVATARS_ROUNDED) {
                    m = 2;
                }
            } catch (Throwable t) {
                fail(t);
            }
            mode = m;
        }
        return m == 2 && !failed;
    }

    private static void fail(Throwable t) {
        if (failed) return;
        failed = true;
        Health.report(FEATURE, t);
    }

    private static float corner(float w, float h) {
        return CORNER * Math.min(w, h);
    }

    /** The avatar view's setOutlineProvider: a rounded square's outline in place of the circle's. */
    public static void setOutlineProvider(View view, ViewOutlineProvider original) {
        ViewOutlineProvider use = original;
        try {
            if (rounded()) use = SQUARE;
        } catch (Throwable t) {
            fail(t);
        }
        view.setOutlineProvider(use);
        try {
            // Once per view: Instagram may set the provider again when it binds or restyles one.
            if (use == SQUARE && FOLLOWED.put(view, Boolean.TRUE) == null) {
                view.addOnLayoutChangeListener(new RingFollower());
            }
        } catch (Throwable t) {
            fail(t);
        }
    }

    /**
     * A round view's background can be an oval ring (the profile tab's picture, ringed when its tab
     * is selected). It may be set after the view is made, so the first layout with a new background
     * turns its ovals into rectangles once, and a new size sets their corner to match the outline.
     * Other layouts only compare two fields.
     */
    private static final class RingFollower implements View.OnLayoutChangeListener {
        private Drawable background;
        private final List<GradientDrawable> rings = new ArrayList<>(2);
        private int width = -1, height = -1;

        @Override
        public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
            try {
                Drawable bg = v.getBackground();
                int w = r - l, h = b - t;
                if (bg == background && w == width && h == height) return;
                if (bg != background) {
                    background = bg;
                    rings.clear();
                    if (bg != null) collect(bg.mutate(), rings);
                }
                width = w;
                height = h;
                float corner = corner(w, h);
                for (GradientDrawable ring : rings) ring.setCornerRadius(corner);
            } catch (Throwable e) {
                v.removeOnLayoutChangeListener(this);
                fail(e);
            }
        }

        private static void collect(Drawable d, List<GradientDrawable> out) {
            if (d instanceof GradientDrawable) {
                GradientDrawable g = (GradientDrawable) d;
                if (g.getShape() == GradientDrawable.OVAL) {
                    g.setShape(GradientDrawable.RECTANGLE);
                    out.add(g);
                }
            } else if (d instanceof StateListDrawable) {
                StateListDrawable list = (StateListDrawable) d;
                for (int i = 0; i < list.getStateCount(); i++) collect(list.getStateDrawable(i), out);
            }
        }
    }

    private static final ViewOutlineProvider SQUARE = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            outline.setRoundRect(0, 0, w, h, corner(w, h));
        }
    };

    /** Canvas.drawOval in the avatar's bitmap drawable and border. */
    public static void drawOval(Canvas canvas, RectF rect, Paint paint) {
        try {
            if (rounded()) {
                float r = corner(rect.width(), rect.height());
                canvas.drawRoundRect(rect, r, r, paint);
                return;
            }
        } catch (Throwable t) {
            fail(t);
        }
        canvas.drawOval(rect, paint);
    }

    /**
     * Canvas.drawCircle in Instagram's facepile picture drawable (collab post headers, mutual
     * friends): the picture, its border and the gap ring around it become rounded squares.
     */
    public static void drawCircle(Canvas canvas, float cx, float cy, float radius, Paint paint) {
        try {
            if (rounded()) {
                float r = corner(2f * radius, 2f * radius);
                canvas.drawRoundRect(cx - radius, cy - radius, cx + radius, cy + radius, r, r, paint);
                return;
            }
        } catch (Throwable t) {
            fail(t);
        }
        canvas.drawCircle(cx, cy, radius, paint);
    }

    /** The shape Compose pictures get in place of the circle; built once. */
    private static Object composeShape;
    private static volatile boolean composeFailed;

    /** Compose clips smaller than this (dp) are dots and badges, not pictures: they stay round. */
    private static final float PICTURE_MIN_DP = 24f;

    /**
     * Compose's circle shape where Instagram clips or borders something with it in a function that
     * loads a picture (the DM inbox, the chat's profile card and other Compose screens). The same
     * functions also draw online and unread dots with the circle, so the shape handed back decides
     * by size when Compose asks it for an outline (when a size changes, not per frame): a picture or its
     * story ring gets a copy of the circle with its four 50% corners swapped for {@link #CORNER} of
     * the side, anything under {@link #PICTURE_MIN_DP} keeps the circle. Built once.
     */
    public static Object composeShape(Object circle) {
        if (composeFailed || circle == null) return circle;
        try {
            if (!rounded()) return circle;
            Object shape = composeShape;
            if (shape == null) {
                shape = buildSizedShape(circle);
                composeShape = shape;
            }
            return shape;
        } catch (Throwable t) {
            composeFailed = true;
            Health.report(FEATURE, t);
            return circle;
        }
    }

    /**
     * A {@link PictureShape} between the circle and its rounded copy. The patch makes it a Compose
     * shape; if that part didn't apply, it is not one and the circle stays.
     */
    private static Object buildSizedShape(Object circle) throws Exception {
        boolean shape = false;
        for (Class<?> i : PictureShape.class.getInterfaces()) {
            if (i.isInstance(circle)) shape = true;
        }
        if (!shape) throw new IllegalStateException("no shape interface");
        float minPx = PICTURE_MIN_DP * Resources.getSystem().getDisplayMetrics().density;
        return new PictureShape(circle, buildComposeShape(circle), minPx);
    }

    /** The circle seen last, and the last shape found not to be one, so a shape is checked once. */
    private static Object knownCircle, lastOther;

    /**
     * A Compose profile picture's shape that comes from its style (Instagram's design system
     * picture, as in the chat's profile card): the rounded square when it is the circle, else as it
     * is. A new shape object is checked once by its fields.
     */
    public static Object pictureShape(Object shape) {
        if (composeFailed || shape == null) return shape;
        try {
            if (!rounded()) return shape;
            if (shape != knownCircle) {
                if (shape == lastOther) return shape;
                if (!isCircle(shape)) {
                    lastOther = shape;
                    return shape;
                }
                knownCircle = shape;
            }
            return composeShape(shape);
        } catch (Throwable t) {
            composeFailed = true;
            Health.report(FEATURE, t);
            return shape;
        }
    }

    /** Four corner sizes of one class, each holding 50 (percent) in a float field. */
    private static boolean isCircle(Object shape) throws Exception {
        int corners = 0;
        for (Class<?> c = shape.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || !f.getType().isInterface()) continue;
                f.setAccessible(true);
                Object size = f.get(shape);
                if (size == null || !hasHalf(size)) return false;
                corners++;
            }
        }
        return corners == 4;
    }

    private static boolean hasHalf(Object size) throws Exception {
        for (java.lang.reflect.Field f : size.getClass().getDeclaredFields()) {
            if (f.getType() != float.class || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            if (f.getFloat(size) == 50f) return true;
        }
        return false;
    }

    private static Object buildComposeShape(Object circle) throws Exception {
        // The four corner sizes live in fields of the shape's base class, all of one type.
        java.lang.reflect.Field corner = null;
        for (Class<?> c = circle.getClass(); c != null && corner == null; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType().isInterface()) {
                    corner = f;
                    break;
                }
            }
        }
        if (corner == null) throw new IllegalStateException("no corner field");
        corner.setAccessible(true);
        Object size = corner.get(circle);
        Class<?> sizeType = corner.getType();
        java.lang.reflect.Constructor<?> percent = size.getClass().getDeclaredConstructor(float.class);
        percent.setAccessible(true);
        Object rounded = percent.newInstance(CORNER * 100f);
        for (Class<?> c = circle.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) || p.length != 4) continue;
                if (p[0] != sizeType || p[1] != sizeType || p[2] != sizeType || p[3] != sizeType) continue;
                if (!m.getReturnType().isAssignableFrom(circle.getClass())) continue;
                m.setAccessible(true);
                Object copy = m.invoke(circle, rounded, rounded, rounded, rounded);
                if (copy != null && copy.getClass() == circle.getClass()) return copy;
            }
        }
        throw new IllegalStateException("no copy method");
    }

    /**
     * The corner of the feed header's round mask (a picture without a story ring), taken once when
     * the header is built. Instagram passes half the picture's side, which makes a circle.
     */
    public static float maskRadius(float radius) {
        try {
            if (rounded() && radius > 0f) return corner(2f * radius, 2f * radius);
        } catch (Throwable t) {
            fail(t);
        }
        return radius;
    }

    /*
     * The story ring's spinner also draws part of a turn (the upload progress) over its full
     * track: that part runs along the same rounded square, from the top center like the arc.
     * The outline is built once per size and only cut each draw. The ring draws on the main
     * thread only.
     */
    private static final Path OUTLINE = new Path();
    private static final Path PART = new Path();
    private static final PathMeasure MEASURE = new PathMeasure();
    private static final RectF CORNER_BOX = new RectF();
    private static float outlineW = -1f, outlineH = -1f, outlineLength;

    /** The rounded square of a w by h ring, clockwise from its top center, at the origin. */
    private static void buildOutline(float w, float h) {
        float r = Math.min(corner(w, h), Math.min(w, h) / 2f);
        Path p = OUTLINE;
        p.reset();
        p.moveTo(w / 2f, 0f);
        p.lineTo(w - r, 0f);
        CORNER_BOX.set(w - 2 * r, 0f, w, 2 * r);
        p.arcTo(CORNER_BOX, -90f, 90f);
        p.lineTo(w, h - r);
        CORNER_BOX.set(w - 2 * r, h - 2 * r, w, h);
        p.arcTo(CORNER_BOX, 0f, 90f);
        p.lineTo(r, h);
        CORNER_BOX.set(0f, h - 2 * r, 2 * r, h);
        p.arcTo(CORNER_BOX, 90f, 90f);
        p.lineTo(0f, r);
        CORNER_BOX.set(0f, 0f, 2 * r, 2 * r);
        p.arcTo(CORNER_BOX, 180f, 90f);
        p.lineTo(w / 2f, 0f);
        MEASURE.setPath(p, false);
        outlineLength = MEASURE.getLength();
        outlineW = w;
        outlineH = h;
    }

    /** Part of the rounded square, from {@code start} degrees (-90 is the top) over {@code sweep}. */
    private static void drawPart(Canvas canvas, RectF rect, float start, float sweep, Paint paint) {
        float w = rect.width(), h = rect.height();
        if (w != outlineW || h != outlineH) buildOutline(w, h);
        if (sweep < 0f) {
            start += sweep;
            sweep = -sweep;
        }
        float from = (((start + 90f) % 360f) + 360f) % 360f / 360f * outlineLength;
        float to = from + sweep / 360f * outlineLength;
        PART.reset();
        MEASURE.getSegment(from, Math.min(to, outlineLength), PART, true);
        // Past the top: the rest from the start of the outline.
        if (to > outlineLength) MEASURE.getSegment(0f, to - outlineLength, PART, true);
        int save = canvas.save();
        canvas.translate(rect.left, rect.top);
        canvas.drawPath(PART, paint);
        canvas.restoreToCount(save);
    }

    private static boolean wavy;
    private static long wavyReadAt;

    /** Whether story rings are Material 3 Expressive's wave: with that style, and the header in it. */
    private static boolean wavy() {
        // The style can change while Instagram runs, and a tray draws many rings at once.
        long now = android.os.SystemClock.uptimeMillis();
        if (wavyReadAt == 0 || now - wavyReadAt > 1000) {
            wavyReadAt = now;
            wavy = InstagramStyle.expressive(InstagramStyle.HEADER);
        }
        return wavy;
    }

    private static final Path WAVE = new Path();
    /** What {@link #WAVE} was made for. */
    private static float waveW, waveH, waveStart, waveSweep;

    /**
     * The arc as a wave around the picture. Its crests are on the circle Instagram would draw, so
     * it takes no more room, and it dips only a little towards the picture.
     */
    private static void drawWave(Canvas canvas, RectF rect, float start, float sweep, Paint paint) {
        float w = rect.width(), h = rect.height();
        if (w != waveW || h != waveH || start != waveStart || sweep != waveSweep) {
            waveW = w;
            waveH = h;
            waveStart = start;
            waveSweep = sweep;
            float dp = Resources.getSystem().getDisplayMetrics().density, r = Math.min(w, h) / 2f;
            int waves = waves(r / dp);
            float dip = Math.min(2.4f * dp, r * 0.07f) / 2f;
            boolean whole = Math.abs(sweep) >= 359.9f;
            int steps = Math.max(2, Math.round(Math.abs(sweep) / 360f * waves * 12));
            WAVE.rewind();
            for (int i = 0; i <= steps; i++) {
                double a = Math.toRadians(start + sweep * i / steps);
                double in = dip * (1 - Math.cos(waves * a));
                float x = w / 2f + (float) ((w / 2f - in) * Math.cos(a)), y = h / 2f + (float) ((h / 2f - in) * Math.sin(a));
                if (i == 0) WAVE.moveTo(x, y);
                else if (i < steps || !whole) WAVE.lineTo(x, y);
            }
            if (whole) WAVE.close();
        }
        int save = canvas.save();
        canvas.translate(rect.left, rect.top);
        canvas.drawPath(WAVE, paint);
        canvas.restoreToCount(save);
    }

    /** How many waves go around a ring of this radius in dp: each about 15 dp long, as Material's are. */
    static int waves(float radiusDp) {
        return Math.max(8, Math.round((float) (2 * Math.PI * radiusDp / 15)));
    }

    /**
     * Canvas.drawArc in the story ring: a full turn becomes the rounded square, and part of a
     * turn (the upload progress) the same part of it.
     */
    public static void drawArc(Canvas canvas, RectF rect, float start, float sweep, boolean center, Paint paint) {
        try {
            if (!rounded() && wavy() && !center && sweep != 0f && rect.width() > 0f) {
                drawWave(canvas, rect, start, sweep, paint);
                return;
            }
            if (rounded()) {
                if (Math.abs(sweep) >= 359.9f) {
                    float r = corner(rect.width(), rect.height());
                    canvas.drawRoundRect(rect, r, r, paint);
                    return;
                }
                if (!center && sweep != 0f && rect.width() > 0f && rect.height() > 0f) {
                    drawPart(canvas, rect, start, sweep, paint);
                    return;
                }
            }
        } catch (Throwable t) {
            fail(t);
        }
        canvas.drawArc(rect, start, sweep, center, paint);
    }
}
