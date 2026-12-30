package app.southstar21.extension.shared.settings;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Supplier;

/**
 * The way into the patches' menu at the top of an app's own settings: a card with the Orbit 21 mark, the
 * patches' name, a quiet line under it and a chevron. A small light goes round the mark's ring, behind the
 * digits, and a glow of it drifts over the card.
 *
 * It needs no resources and can be made in code or from XML by its class name. The whole view is one button:
 * the click listener, whoever sets it, belongs on the view itself. The room around the card is its own padding.
 *
 * What moves is two pictures, a gradient that turns and a glow that shifts, about 30 times a second. It stands
 * still while it's off screen, another window has the focus, battery saver is on or animations are turned off.
 */
@TargetApi(26)
public final class PatchesEntry extends FrameLayout {
    /** One round of the light, and the extra one a press gives it. */
    private static final long ROUND_MS = 7000, SPIN_MS = 1000;
    /** Between two frames of the slow round. A little under 1/30 s: the next frame of the screen is then due. */
    private static final long FRAME_MS = 26;
    /** Where the light stands still: at the front right of the ring, clear of the digits. */
    private static final float POSE = 0.86f;
    private static final float RADIUS_DP = 24f;
    /** The mark's width, and the room around it for its light and shadow. */
    private static final float MARK_DP = 56f, ROOM_DP = 14f;

    private final float density;
    private final LinearLayout card;
    private final Ground ground;
    private final Mark mark;
    private final Chevron chevron;
    private final TextView name, line;
    private boolean dark;
    /** Where the light is, 0 to 1 for a round, and how far into the press's extra round, 1 for none. */
    private float phase = POSE, spin = 1f;
    private long last;
    private boolean running;
    private boolean pressedBefore;

    public PatchesEntry(Context context) {
        this(context, null);
    }

    public PatchesEntry(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setPadding(dp(16), dp(8), dp(16), dp(8));
        // The card's own drawing stays inside the card, so nothing here ever reaches a parent that clips.
        setClipToPadding(false);
        setClickable(true);
        setFocusable(true);
        setDefaultFocusHighlightEnabled(false);
        setBackground(null);

        card = new LinearLayout(context);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(dp(76));
        card.setPaddingRelative(dp(6), dp(8), dp(16), dp(8));
        card.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        ground = new Ground();
        card.setBackground(ground);

        mark = new Mark(context);
        card.addView(mark, new LinearLayout.LayoutParams(Math.round((MARK_DP + 2 * ROOM_DP) * density),
                Math.round((MARK_DP * LogoMark.HEIGHT / LogoMark.WIDTH + 2 * ROOM_DP) * density)));

        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        name = text(context, 16f, Fluid.SEMIBOLD);
        name.setText(Tr.t("southstar21 Patches"));
        line = text(context, 13f, Typeface.DEFAULT);
        line.setPadding(0, dp(2), 0, 0);
        line.setVisibility(GONE);
        words.addView(name);
        words.addView(line);
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        wide.setMarginStart(dp(4));
        wide.setMarginEnd(dp(10));
        card.addView(words, wide);

        chevron = new Chevron(context);
        card.addView(chevron, new LinearLayout.LayoutParams(dp(16), dp(20)));
        addView(card, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        setColors(0, night ? 0xFF000000 : 0xFFFFFFFF, night);
        setLine((CharSequence) null);
    }

    private static TextView text(Context context, float sp, Typeface face) {
        TextView view = new TextView(context);
        view.setTextSize(sp);
        view.setTypeface(face);
        view.setMaxLines(2);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
        return view;
    }

    // region What the app tells it

    /**
     * @param accent the app's own color, which the light takes a little of; 0 for none
     * @param page   what the card stands on, so it stands out from it
     * @param dark   whether the page is dark
     */
    public void setColors(int accent, int page, boolean dark) {
        this.dark = dark;
        int light = accent == 0 ? 0xFF5AA9FF : ColorMath.mix(0xFF5AA9FF, accent | 0xFF000000, 0.16f) | 0xFF000000;
        ground.colors(page | 0xFF000000, light, dark);
        mark.colors(light, dark);
        name.setTextColor(dark ? 0xFFFFFFFF : 0xFF0F1728);
        line.setTextColor(dark ? 0xFFAEBBD2 : 0xFF505E78);
        chevron.color(dark ? 0xFF8494B0 : 0xFF6E7C96);
    }

    /** The quiet line under the name, already translated: what's on now, or what's behind it. Null for none. */
    public void setLine(CharSequence text) {
        line.setText(text);
        line.setVisibility(TextUtils.isEmpty(text) ? GONE : VISIBLE);
        setContentDescription(TextUtils.isEmpty(text) ? name.getText() : name.getText() + ", " + text);
    }

    /** The same, asked for again each time the window is back in front: a line that follows the menu's settings. */
    public void setLine(Supplier<CharSequence> now) {
        ask = now;
        setLine(now.get());
    }

    private Supplier<CharSequence> ask;

    /** The room around the card in dp, for an app whose page has other margins: 16 and 8 to start with. */
    public void setRoom(float sideDp, float topDp, float bottomDp) {
        setPadding(dp(sideDp), dp(topDp), dp(sideDp), dp(bottomDp));
    }

    /** The app's own fonts, where it has some. Null leaves one as it is. */
    public void setFonts(Typeface forName, Typeface forLine) {
        if (forName != null) name.setTypeface(forName);
        if (forLine != null) line.setTypeface(forLine);
    }

    // endregion

    @Override
    public CharSequence getAccessibilityClassName() {
        return "android.widget.Button";
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(getAccessibilityClassName());
    }

    // region Pressing it

    private static final PathInterpolator SOFT = new PathInterpolator(0.2f, 0f, 0f, 1f);

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (card == null) return;
        ground.focused(isFocused() && !isInTouchMode());
        boolean pressed = isPressed();
        if (pressed == pressedBefore) return;
        pressedBefore = pressed;
        float scale = pressed ? 0.97f : 1f;
        card.animate().scaleX(scale).scaleY(scale).setDuration(pressed ? 120 : 320).setInterpolator(SOFT).start();
        if (pressed && spin >= 1f && mayMove()) {
            spin = 0f;
            look();
        }
    }

    // endregion

    // region The light's round

    private final Rect seen = new Rect();
    private final Runnable frame = this::step;
    private final ViewTreeObserver.OnScrollChangedListener scrolled = this::look;

    /** Whether the phone wants anything to move by itself. */
    private boolean mayMove() {
        if (!ValueAnimator.areAnimatorsEnabled()) return false;
        PowerManager power = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
        return power == null || !power.isPowerSaveMode();
    }

    /** Whether anyone could see it move now. A press's round is run to its end as the menu opens over it. */
    private boolean watched() {
        return isAttachedToWindow() && isShown() && getWindowVisibility() == VISIBLE && (hasWindowFocus() || spin < 1f)
                && getGlobalVisibleRect(seen);
    }

    /** Something changed that decides whether it moves. */
    private void look() {
        if (running || !watched() || !mayMove()) return;
        running = true;
        last = SystemClock.uptimeMillis();
        postOnAnimation(frame);
    }

    private void step() {
        if (!running) return;
        if (!watched() || !mayMove()) {
            running = false;
            // Seen, but not to move any more: it comes to rest where it looks good.
            if (isShown() && !mayMove()) show(POSE);
            return;
        }
        long now = SystemClock.uptimeMillis();
        // After a stall it goes on from where it was, at its own pace.
        float passed = Math.min(100, now - last);
        last = now;
        float to = phase + passed / ROUND_MS;
        if (spin < 1f) {
            float before = eased(spin);
            spin = Math.min(1f, spin + passed / SPIN_MS);
            to += eased(spin) - before;
        }
        show(to - (float) Math.floor(to));
        if (spin < 1f) postOnAnimation(frame);
        else postOnAnimationDelayed(frame, FRAME_MS);
    }

    /** Slow, quick, slow: the extra round starts and ends at the pace of the round it's on. */
    static float eased(float t) {
        return t * t * (3f - 2f * t);
    }

    private void show(float at) {
        phase = at;
        mark.at(at);
        ground.at(at);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(scrolled);
        look();
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(scrolled);
        removeCallbacks(frame);
        running = false;
        spin = 1f;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (!running) post(this::look);
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused && ask != null) setLine(ask.get());
        look();
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) look();
    }

    // endregion

    private int dp(float value) {
        return Math.round(value * density);
    }

    /** The card: night blue or a cool tint of white, its hairline, and the glow that drifts over it. */
    private final class Ground extends Drawable {
        private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        /** The card's shape, which the glow stays in. */
        private final Path shape = new Path();
        private float x, y;
        private int top, bottom, hairline, focusLine;
        private boolean focused;

        Ground() {
            edge.setStyle(Paint.Style.STROKE);
        }

        void colors(int page, int light, boolean dark) {
            top = dark ? 0xFF18233D : 0xFFF7FAFF;
            bottom = dark ? 0xFF0B1122 : 0xFFE9F0FC;
            // On a page of nearly its own color the card is lifted (dark) or tinted more (light).
            float apart = Math.abs(ColorMath.luminance(page) - ColorMath.luminance(ColorMath.mix(top, bottom, 0.5f)));
            if (dark && page != 0xFF000000 && apart < 0.06f) {
                top = ColorMath.mix(top, 0xFF8FB2FF, 0.13f) | 0xFF000000;
                bottom = ColorMath.mix(bottom, 0xFF8FB2FF, 0.08f) | 0xFF000000;
            }
            hairline = dark ? 0x30A9C6FF : 0x1F2A4A85;
            focusLine = light;
            int soft = light & 0x00FFFFFF;
            glow.setShader(new RadialGradient(0f, 0f, 1f, dark ? new int[]{soft | 0x4C000000, soft | 0x26000000, soft | 0x0B000000, soft}
                    : new int[]{soft | 0x3D000000, soft | 0x1F000000, soft | 0x09000000, soft},
                    new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP));
            shade();
            at(phase);
        }

        void focused(boolean focused) {
            if (this.focused == focused) return;
            this.focused = focused;
            invalidateSelf();
        }

        private void shade() {
            Rect b = getBounds();
            base.setShader(new LinearGradient(b.left, b.top, b.left + b.width() * 0.35f, b.bottom, top, bottom, Shader.TileMode.CLAMP));
            float r = RADIUS_DP * density;
            shape.rewind();
            shape.addRoundRect(b.left, b.top, b.right, b.bottom, r, r, Path.Direction.CW);
        }

        /** Once round a flat ellipse in the time the light takes for its ring, so it ends where it began. */
        void at(float phase) {
            Rect b = getBounds();
            double a = 2 * Math.PI * phase;
            x = b.exactCenterX() + (float) Math.cos(a) * b.width() * 0.36f;
            y = b.exactCenterY() - (float) Math.sin(a) * b.height() * 0.42f;
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            shade();
            at(phase);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float r = RADIUS_DP * density, wide = focused ? 2f * density : Dims.hairline(density), in = wide / 2f;
            c.drawRoundRect(b.left, b.top, b.right, b.bottom, r, r, base);
            // The canvas moves, not the gradient: that one would be made anew each time.
            c.save();
            c.clipPath(shape);
            c.translate(x, y);
            c.scale(150f * density, 74f * density);
            c.drawCircle(0f, 0f, 1f, glow);
            c.restore();
            edge.setStrokeWidth(wide);
            edge.setColor(focused ? focusLine : hairline);
            // Inside the card's edge: half of a line on it would be cut off.
            c.drawRoundRect(b.left + in, b.top + in, b.right - in, b.bottom - in, r - in, r - in, edge);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The mark: its ring, the light on it, and the digits in front of both. Never mirrored. */
    private final class Mark extends View {
        /** Pixels to one of the mark's units. */
        private final float px = MARK_DP / LogoMark.WIDTH * density;
        private final Paint picture = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG), halo = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap ring, digits;
        private float x, y, degrees;

        Mark(Context context) {
            super(context);
        }

        void colors(int light, boolean dark) {
            int soft = light & 0x00FFFFFF, core = ColorMath.mix(light, 0xFFFFFFFF, 0.85f) & 0x00FFFFFF;
            // From the head, where the turn begins, back along the tail; the last bit is the head's own front.
            trail.setShader(new SweepGradient(0f, 0f, new int[]{core | 0xFF000000, soft | 0xF0000000, soft | 0x90000000, soft | 0x30000000, soft,
                    soft, core | 0xFF000000}, new float[]{0f, 0.05f, 0.14f, 0.25f, 0.36f, 0.975f, 1f}));
            halo.setShader(new RadialGradient(0f, 0f, 1f, new int[]{core | (dark ? 0xC0000000 : 0xB0000000), soft | 0x70000000, soft | 0x20000000, soft},
                    new float[]{0f, 0.25f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            ring = digits = null;
            at(phase);
        }

        void at(float phase) {
            // Along the front from left to right, then back behind the digits.
            degrees = -360f * phase;
            double a = Math.toRadians(degrees), tilt = Math.toRadians(LogoMark.RING_TILT);
            float along = (float) Math.cos(a) * LogoMark.RING_A, across = (float) Math.sin(a) * LogoMark.RING_B;
            x = LogoMark.RING_X + along * (float) Math.cos(tilt) - across * (float) Math.sin(tilt);
            y = LogoMark.RING_Y + along * (float) Math.sin(tilt) + across * (float) Math.cos(tilt);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            if (ring == null) {
                ring = LogoMark.picture(LogoMark.ring, dark, px);
                digits = LogoMark.picture(LogoMark.digits, dark, px);
            }
            float left = ROOM_DP * density, top = ROOM_DP * density, room = LogoMark.PAD * px;
            // The light has to show on the milky ring as it does on the smoked one.
            picture.setAlpha(dark ? 150 : 255);
            c.drawBitmap(ring, left - room, top - room, picture);
            c.save();
            c.translate(left, top);
            c.scale(px, px);
            c.save();
            c.clipPath(LogoMark.ring);
            // A circle seen as the ring's ellipse, turned to where the light is.
            c.translate(LogoMark.RING_X, LogoMark.RING_Y);
            c.rotate(LogoMark.RING_TILT);
            c.scale(LogoMark.RING_A, LogoMark.RING_B);
            c.rotate(degrees);
            c.drawCircle(0f, 0f, 1.6f, trail);
            c.restore();
            c.translate(x, y);
            float r = (ROOM_DP - 2f) * density / px;
            c.scale(r, r);
            c.drawCircle(0f, 0f, 1f, halo);
            c.restore();
            picture.setAlpha(255);
            c.drawBitmap(digits, left - room, top - room, picture);
        }
    }

    private static final class Chevron extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(Context context) {
            super(context);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void color(int color) {
            paint.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density, way = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? -1f : 1f;
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            paint.setStrokeWidth(2f * d);
            path.rewind();
            path.moveTo(cx - 2.5f * d * way, cy - 5f * d);
            path.lineTo(cx + 2.5f * d * way, cy);
            path.lineTo(cx - 2.5f * d * way, cy + 5f * d);
            c.drawPath(path, paint);
        }
    }
}
