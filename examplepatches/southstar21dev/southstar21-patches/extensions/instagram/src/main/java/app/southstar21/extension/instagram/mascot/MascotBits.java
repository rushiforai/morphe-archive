package app.southstar21.extension.instagram.mascot;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The small pieces drawn around the overlay's mascot: the heart it catches, its speech
 * bubble, the glass handle left when it's tucked away, the close target for the bubble and
 * the bubble itself. Each is drawn with a few shapes and allocates nothing while drawing.
 */
final class MascotBits {
    private MascotBits() {
    }

    static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Nothing behind these views needs their shadow or their touches, and looking under a
     * point for Instagram's views skips them.
     */
    static void quiet(View view, float elevation) {
        view.setTag(MascotSignals.OURS);
        view.setOutlineProvider(null);
        view.setElevation(elevation);
        view.setClickable(false);
        view.setFocusable(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** A small heart that floats from a liked post to the mascot. */
    @SuppressLint("ViewConstructor")
    static final class Heart extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Heart(Context context) {
            super(context);
            fill.setColor(0xFFFF3B5C);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            // The heart from the post's like button, in a 24 unit box.
            float s = Math.min(w, h) / 24f;
            path.reset();
            path.moveTo(12 * s, 21 * s);
            path.cubicTo(12 * s, 21 * s, 2.5f * s, 15f * s, 2.5f * s, 8.6f * s);
            path.cubicTo(2.5f * s, 5.4f * s, 5 * s, 3.2f * s, 7.8f * s, 3.2f * s);
            path.cubicTo(9.6f * s, 3.2f * s, 11.1f * s, 4.2f * s, 12 * s, 5.6f * s);
            path.cubicTo(12.9f * s, 4.2f * s, 14.4f * s, 3.2f * s, 16.2f * s, 3.2f * s);
            path.cubicTo(19 * s, 3.2f * s, 21.5f * s, 5.4f * s, 21.5f * s, 8.6f * s);
            path.cubicTo(21.5f * s, 15f * s, 12 * s, 21 * s, 12 * s, 21 * s);
            path.close();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawPath(path, fill);
        }

        @Override
        public boolean hasOverlappingRendering() {
            return false;
        }
    }

    /** One gentle line in a dark glass bubble, with a tail pointing down at the mascot. */
    @SuppressLint("ViewConstructor")
    static final class Speech extends TextView {
        private final SpeechBackground background;

        Speech(Context context, float density) {
            super(context);
            background = new SpeechBackground(density);
            setBackground(background);
            setTextColor(0xFFFFFFFF);
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            setLineSpacing(0, 1.1f);
            setGravity(Gravity.START);
            int h = Dims.dp(density, 14), v = Dims.dp(density, 10);
            setPadding(h, v, h, v + Math.round(SpeechBackground.TAIL * density));
        }

        /** Where the tail points, in this view's x. */
        void setTail(float x) {
            background.setTail(x);
        }
    }

    private static final class SpeechBackground extends Drawable {
        static final float TAIL = 6;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF box = new RectF();
        private final float density;
        private float tail = -1;

        SpeechBackground(float density) {
            this.density = density;
            fill.setColor(0xD11C1C1E);
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(density);
            edge.setColor(0x33FFFFFF);
        }

        void setTail(float x) {
            if (x == tail) return;
            tail = x;
            build(getBounds());
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            build(bounds);
        }

        private void build(Rect b) {
            float t = TAIL * density, r = 18 * density;
            box.set(b.left, b.top, b.right, b.bottom - t);
            float x = tail < 0 ? b.exactCenterX() : Math.max(b.left + r, Math.min(b.right - r, b.left + tail));
            path.reset();
            path.addRoundRect(box, r, r, Path.Direction.CW);
            path.moveTo(x - t, box.bottom - 0.5f);
            path.lineTo(x, box.bottom + t);
            path.lineTo(x + t, box.bottom - 0.5f);
            path.close();
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(path, fill);
            canvas.drawRoundRect(box, 18 * density, 18 * density, edge);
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

    /**
     * The little glass tab at the screen edge while the mascot is tucked away. Drawn at the
     * outer edge of a wider view, so it is easy to grab.
     */
    @SuppressLint("ViewConstructor")
    static final class Handle extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pill = new RectF();
        private final float density;
        private int side = 1;

        Handle(Context context, float density) {
            super(context);
            this.density = density;
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(density);
            setColors(dark(context));
            setContentDescription(Tr.t("Bring the mascot back"));
        }

        private void setColors(boolean dark) {
            fill.setColor(dark ? 0x8C3A3A3C : 0xD9FFFFFF);
            edge.setColor(dark ? 0x40FFFFFF : 0x1F000000);
        }

        /** Dark mode switched while it shows, without a new activity: the new glass. */
        @Override
        protected void onConfigurationChanged(Configuration newConfig) {
            super.onConfigurationChanged(newConfig);
            setColors((newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
            invalidate();
        }

        /** -1 on the left edge, 1 on the right. */
        void setSide(int side) {
            if (this.side == side) return;
            this.side = side;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = 14 * density, h = 44 * density, cy = getHeight() / 2f;
            // A few px tucked past the screen edge, like it's peeking out.
            float out = 4 * density;
            if (side > 0) pill.set(getWidth() - w + out, cy - h / 2, getWidth() + out, cy + h / 2);
            else pill.set(-out, cy - h / 2, w - out, cy + h / 2);
            float r = w / 2;
            canvas.drawRoundRect(pill, r, r, fill);
            canvas.drawRoundRect(pill, r, r, edge);
        }
    }

    /** The round "x" at the bottom to drop the bubble on, to hide it for an hour. */
    @SuppressLint("ViewConstructor")
    static final class Close extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cross = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        Close(Context context, float density) {
            super(context);
            this.density = density;
            fill.setColor(0x99000000);
            cross.setColor(0xFFFFFFFF);
            cross.setStyle(Paint.Style.STROKE);
            cross.setStrokeWidth(2.25f * density);
            cross.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            canvas.drawCircle(cx, cy, Math.min(cx, cy), fill);
            float a = 7 * density;
            canvas.drawLine(cx - a, cy - a, cx + a, cy + a, cross);
            canvas.drawLine(cx - a, cy + a, cx + a, cy - a, cross);
        }
    }

    /**
     * The bubble home: a soft translucent circle behind the mascot, set as the mascot view's
     * background so it moves and fades with it. No blur, just a fill, a rim and a faint shadow.
     */
    static final class Bubble extends Drawable {
        private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        float cx, cy, radius;

        Bubble(Context context, float density) {
            this.density = density;
            boolean dark = dark(context);
            shadow.setColor(0x14000000);
            fill.setColor(dark ? 0x59484850 : 0x8CFFFFFF);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(density);
            rim.setColor(dark ? 0x40FFFFFF : 0xF2FFFFFF);
        }

        /** Where the bubble is in the view, set by the overlay when the view lays out. */
        void place(float cx, float cy, float radius) {
            this.cx = cx;
            this.cy = cy;
            this.radius = radius;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            if (radius <= 0) return;
            canvas.drawCircle(cx, cy + 4 * density, radius + 3 * density, shadow);
            canvas.drawCircle(cx, cy + 2 * density, radius + density, shadow);
            canvas.drawCircle(cx, cy, radius, fill);
            canvas.drawCircle(cx, cy, radius - density / 2, rim);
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
