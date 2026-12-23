package app.tikkamasalla.stremio.introskip;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/**
 * UI-16: the one look of every button and notice the mod draws over the video (Stremio TV and phone, Vimu): a capsule
 * 48 dp high and never light (UI-17): solid purple with white text while OK acts on it, deep indigo and slightly
 * translucent otherwise. The time left is the brighter purple draining off the deeper colour in both.
 * Drawing only. When it shows, what OK does and which keys are taken stays with the two callers; the view never takes
 * focus. The view is {@link #PAD_DP} larger than the capsule on each side, for the shadow.
 */
@SuppressLint("ViewConstructor")
public final class SkipButton extends View {
    /** The played part of Stremio's progress bar. Fixed on purpose: 1.6.12's theme accent is white, phones say teal. */
    static final int ACCENT = 0xFF7B5BF5;
    /** OK does not act (and every notice). */
    static final int IDLE_FILL = 0xE0262330, IDLE_TEXT = 0xFFF6F4FB;
    /** OK acts: the accent itself, opaque, or white text would drop under 4.5 to 1. Deeper where the time is gone. */
    static final int ARMED_FILL = ACCENT, ARMED_GONE = 0xFF5036C0, ARMED_PRESSED = 0xFF6A4BE2, ARMED_TEXT = 0xFFFFFFFF;
    /** Share of the accent laid over the indigo where time is left. */
    static final float TINT = 0.46f;
    /** Opacity of a notice's words, and of its times and its "Undo" while OK would not undo. */
    static final float QUIET = 0.86f, DIM = 0.76f;
    /** Capsule to the screen edges, controls hidden. */
    private static final int RIGHT_DP = 48, BOTTOM_DP = 44;
    private static final int HEIGHT_DP = 48, PAD_DP = 24, ICON_DP = 18, RISE_DP = 12;

    private static final int SKIP = 0, NEXT = 1, TICK = 2;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Path capsule = new Path();
    private Bitmap icon;
    private int iconKind;
    private final RectF box = new RectF();
    private final float dp;
    private String raw = "", label = "", shown = "", range = "";
    private boolean undo, showRange = true, notice, lit;
    private float litness;
    private ValueAnimator litAnim;
    private long endAt, totalMs;
    private int lift;

    private SkipButton(Context context) {
        super(context);
        dp = getResources().getDisplayMetrics().density;
        text.setTypeface(playerFont(context));
        setFocusable(false);
        setFocusableInTouchMode(false);
        setClickable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(GONE);
        setAlpha(0f);
        setElevation(12 * dp); // above the player's own views; the shadow is drawn here, not by the system
        setOutlineProvider(null);
    }

    /** Adds the hidden button to {@code host}, lower right. */
    public static SkipButton addTo(Activity activity, FrameLayout host) {
        SkipButton b = new SkipButton(activity);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.RIGHT); // the player's bar is not mirrored either
        p.setMargins(0, 0, b.px(RIGHT_DP - PAD_DP), b.px(BOTTOM_DP - PAD_DP));
        host.addView(b, p);
        return b;
    }

    /** Stremio's own typeface from the app itself, else the system's medium. */
    private static Typeface playerFont(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            for (String pkg : new String[] {c.getPackageName(), "com.stremio.one"}) {
                try {
                    Resources r = c.getResources();
                    int id = r.getIdentifier("plusjakartasans_medium", "font", pkg);
                    if (id != 0) return r.getFont(id);
                } catch (Throwable ignored) {
                    // Not in this app: the system font below.
                }
            }
        }
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    // ------------------------------------------------------------ what it says

    public String getText() {
        return raw;
    }

    /** "Skip Intro", "Next Episode", or a notice: "Intro skipped (0:00 to 1:35) - Undo" shows as three parts. */
    public void setText(String value) {
        raw = value == null ? "" : value;
        String[] parts = split(raw);
        label = parts[0];
        range = parts[1];
        undo = parts[2] != null;
        endAt = 0L;
        setContentDescription(raw);
        requestLayout();
        invalidate();
    }

    /** {what, "0:00 to 1:35" or "", "Undo" or null}. Pure. */
    static String[] split(String raw) {
        boolean undo = raw.endsWith(PreSkip.UNDO_SUFFIX);
        String s = undo ? raw.substring(0, raw.length() - PreSkip.UNDO_SUFFIX.length()) : raw;
        int open = s.lastIndexOf(" (");
        boolean ranged = open > 0 && s.endsWith(")");
        return new String[] {ranged ? s.substring(0, open) : s, ranged ? s.substring(open + 2, s.length() - 1) : "",
                undo ? "Undo" : null};
    }

    // ------------------------------------------------------------ how it looks

    /** {@code acts}: OK (or a tap) acts on it now. A notice stays dark and only brightens its "Undo". */
    public void setLook(boolean acts, boolean isNotice) {
        boolean changed = acts != lit;
        if (!changed && isNotice == notice) return;
        notice = isNotice;
        lit = acts;
        if (!acts) setPressed(false); // another key while OK was held
        if (litAnim != null) litAnim.cancel();
        if (!changed || getVisibility() != VISIBLE || getAlpha() == 0f) {
            litness = acts ? 1f : 0f;
        } else {
            litAnim = ValueAnimator.ofFloat(litness, acts ? 1f : 0f).setDuration(140L);
            litAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    litness = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            litAnim.start();
        }
        invalidate();
    }

    /** The time left until {@code end} (uptime ms) out of {@code total}, as a tint draining to the left; end 0 = none. */
    public void setCountdown(long end, long total) {
        if (end == 0L && endAt == 0L) return;
        endAt = end;
        totalMs = total;
        invalidate();
    }

    /** Share of the time left, 0 to 1. Pure. */
    static float left(long now, long end, long total) {
        if (end <= 0L || total <= 0L) return 0f;
        return Math.max(0f, Math.min(1f, (end - now) / (float) total));
    }

    // ------------------------------------------------------------ where it sits and how it moves

    /** Dp above the resting place: clear of the bar while the controls show, and of whatever else sits there. Pure. */
    public static int liftFor(boolean controls, boolean taken, int liftDp) {
        return controls || taken ? liftDp : 0;
    }

    /** Fades in while rising a little, already at the height it belongs. */
    public void appear(int liftDp) {
        lift = liftDp;
        animate().cancel();
        setVisibility(VISIBLE);
        setAlpha(0f);
        setTranslationY(px(RISE_DP - liftDp));
        glide(200L).alpha(1f).start();
    }

    /** Glides to another height; the same height again leaves a running movement alone. */
    public void moveTo(int liftDp) {
        if (lift == liftDp) return;
        lift = liftDp;
        glide(220L).start();
    }

    private android.view.ViewPropertyAnimator glide(long ms) {
        return animate().translationY(-px(lift)).setDuration(ms).setInterpolator(new DecelerateInterpolator(1.6f));
    }

    public void leave(boolean fade) {
        animate().cancel();
        if (litAnim != null) litAnim.cancel();
        litness = lit ? 1f : 0f;
        setPressed(false);
        if (!fade) {
            setAlpha(0f);
            setVisibility(GONE);
            return;
        }
        // cancel() above (a new appear) also drops this end action.
        animate().alpha(0f).setDuration(160L).withEndAction(new Runnable() {
            @Override
            public void run() {
                setVisibility(GONE);
            }
        }).start();
    }

    /** The capsule's left edge in its parent, for the subtitle check. */
    float capsuleLeft() {
        return getLeft() + px(PAD_DP);
    }

    // ------------------------------------------------------------ drawing

    private int px(float value) {
        return Math.round(value * dp);
    }

    private float width(String s, float sp) {
        text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics()));
        return text.measureText(s);
    }

    private float contentWidth(boolean withRange) {
        float w = (20 + ICON_DP + 10 + 22) * dp + width(label, 16);
        if (withRange && !range.isEmpty()) w += 10 * dp + width(range, 14);
        if (undo) w += 28 * dp + width("Undo", 16);
        return w;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int max = MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED ? Integer.MAX_VALUE : MeasureSpec.getSize(widthSpec);
        int pad = 2 * px(PAD_DP);
        showRange = contentWidth(true) + pad <= max; // a portrait phone has no room for the times
        float over = contentWidth(false) + pad - max; // a narrow window or very large type: shorten the words, never spill
        shown = label;
        if (over > 0f) {
            float room = width(label, 16) - over;
            shown = TextUtils.ellipsize(label, text, Math.max(0f, room), TextUtils.TruncateAt.END).toString();
        }
        setMeasuredDimension(Math.min(max, (int) Math.ceil(contentWidth(showRange)) + pad), px(HEIGHT_DP) + pad);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    /** The shadow's margin is not part of the button. */
    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int p = px(PAD_DP);
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN && (e.getX() < p || e.getY() < p
                || e.getX() > getWidth() - p || e.getY() > getHeight() - p)) return false;
        return super.onTouchEvent(e);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float armed = notice ? 0f : litness;
        box.set(px(PAD_DP), px(PAD_DP), getWidth() - px(PAD_DP), getHeight() - px(PAD_DP));
        float grow = (1f + 0.04f * armed) * (isPressed() ? 0.97f : 1f);
        canvas.save();
        canvas.scale(grow, grow, box.right, box.centerY()); // from the right: stays in line with the progress bar
        float r = box.height() / 2f;
        paint.setStyle(Paint.Style.FILL);
        boolean timed = endAt > 0L && totalMs > 0L;
        paint.setColor(blend(IDLE_FILL, isPressed() ? ARMED_PRESSED : timed ? ARMED_GONE : ARMED_FILL, armed));
        paint.setShadowLayer(14 * dp, 0f, 4 * dp, 0x73000000);
        canvas.drawRoundRect(box, r, r, paint);
        paint.clearShadowLayer();

        long now = SystemClock.uptimeMillis();
        float left = left(now, endAt, totalMs);
        if (left > 0f) {
            canvas.save();
            capsule.rewind();
            capsule.addRoundRect(box, r, r, Path.Direction.CW);
            canvas.clipPath(capsule);
            paint.setColor(blend(alpha(ACCENT, TINT), ARMED_FILL, armed));
            canvas.drawRect(box.left, box.top, box.left + box.width() * left, box.bottom, paint);
            canvas.restore();
            long step = Math.max(16L, (long) (totalMs / Math.max(1f, box.width()))); // one redraw per pixel at most
            postInvalidateDelayed(ValueAnimator.areAnimatorsEnabled() ? step : Math.max(step, 500L));
        }

        int color = blend(IDLE_TEXT, ARMED_TEXT, armed);
        int quiet = notice && undo ? alpha(color, QUIET) : color;
        float x = box.left + 20 * dp;
        drawIcon(canvas, notice ? TICK : label.startsWith("Next") ? NEXT : SKIP, x, box.centerY(), quiet);
        x += (ICON_DP + 10) * dp;
        x = drawText(canvas, shown, 16, x, quiet);
        if (showRange && !range.isEmpty()) x = drawText(canvas, range, 14, x + 10 * dp, alpha(color, DIM));
        if (undo) {
            paint.setColor(alpha(color, 0.30f));
            canvas.drawRect(x + 14 * dp - 0.5f * dp, box.centerY() - 9 * dp, x + 14 * dp + 0.5f * dp, box.centerY() + 9 * dp, paint);
            drawText(canvas, "Undo", 16, x + 28 * dp, alpha(color, DIM + (1f - DIM) * litness));
        }
        canvas.restore();
    }

    /** Draws and returns the x after the text. */
    private float drawText(Canvas canvas, String s, float sp, float x, int color) {
        float w = width(s, sp);
        text.setColor(color);
        // One baseline for both sizes: capitals of the 16 sp text sit in the middle of the capsule.
        canvas.drawText(s, x, box.centerY() + 0.36f * TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 16, getResources().getDisplayMetrics()), text);
        return x + w;
    }

    private void drawIcon(Canvas canvas, int kind, float x, float cy, int color) {
        if (icon == null || iconKind != kind) {
            icon = bake(kind, dp * 2f);
            iconKind = kind;
        }
        float half = ICON_DP * dp / 2f;
        paint.setColor(color);
        canvas.drawBitmap(icon, null, new RectF(x, cy - half, x + 2f * half, cy + half), paint);
    }

    /**
     * The glyph on an 18 dp square, corners softly rounded, as an alpha mask at double size. Drawn once on a software
     * canvas because some GPUs leave the edges of small paths jagged (seen on the emulator).
     */
    private static Bitmap bake(int kind, float u) {
        Bitmap out = Bitmap.createBitmap(Math.round(ICON_DP * u), Math.round(ICON_DP * u), Bitmap.Config.ALPHA_8);
        Canvas c = new Canvas(out);
        c.scale(u, u);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeCap(Paint.Cap.ROUND);
        Path path = new Path();
        if (kind == TICK) {
            path.moveTo(3.2f, 9.6f);
            path.lineTo(7f, 13.4f);
            path.lineTo(14.8f, 4.8f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2f);
        } else if (kind == NEXT) {
            triangle(path, 3.6f, 7.8f, 4.9f);
            p.setStrokeWidth(2.4f);
            c.drawLine(15.2f, 4.1f, 15.2f, 13.9f, p);
        } else {
            triangle(path, 2.2f, 5.2f, 3.9f);
            triangle(path, 10f, 5.2f, 3.9f);
        }
        if (kind != TICK) {
            p.setStyle(Paint.Style.FILL_AND_STROKE);
            p.setStrokeWidth(2.6f);
        }
        c.drawPath(path, p);
        return out;
    }

    private static void triangle(Path path, float x, float w, float half) {
        path.moveTo(x, 9f - half);
        path.lineTo(x + w, 9f);
        path.lineTo(x, 9f + half);
        path.close();
    }

    static int alpha(int color, float share) {
        return color & 0x00FFFFFF | Math.round((color >>> 24) * share) << 24;
    }

    /** Mixes two colours channel by channel, alpha included. Pure. */
    static int blend(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = a >>> s & 0xFF, cb = b >>> s & 0xFF;
            out |= Math.round(ca + (cb - ca) * t) << s;
        }
        return out;
    }
}
