package tw.maps;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * What comes next, at the speedometer: a round badge above it, as large as that and looking like it. A zone has one of
 * its own, which stays where it is; that of a camera goes above that ([ZONE], [CAMERA]). If the camera
 * measures speed, the speedometer grows upwards into one capsule with the limit on top, inside a zone with the average
 * below that, and its own part turns red towards the bottom above the limit. Maps makes this view as part of its own layout for
 * the speed (aiqe), before the speedometer and hence behind it, and by name, hence public; whatever goes wrong in here
 * must not reach Maps, and with nothing to show the speedometer is as Maps has it.
 *
 * A phone held sideways has no height for that. There all of it lies in a row, growing to the left.
 *
 * Phone and car show at the same time, each with its own of these, its own density and its own day and night. On the
 * car's screen ([InCar]) Maps has a card there (rjh) with the limit's sign beside the speed. As long
 * as there is a capsule Maps is told no limit (NativeCameraUi.limit), so that the card is a circle like the phone's.
 * Maps gives the card for the next turn only the height that the speed leaves. So there this view takes no room at all
 * and draws over the map, as much as fits between that card and the speed ([arrange]).
 *
 * The car's screen is read from further away and at a glance. There all of it is larger, and icon and small texts have
 * more of it. Maps' card is always that large, also with nothing of ours to show ([lower]). In the circle alone the speed
 * stands in the middle, and goes up as the capsule grows ([place]).
 */
public class CameraAheadView extends View {
    /** The one on the car's screen. */
    public static final class InCar extends CameraAheadView {
        public InCar(Context context) { super(context, true); }
    }

    /** What the badge says. */
    static final class Badge {
        final CameraPlace.Kind kind;
        final String number, unit, spoken;
        /** Whether these are no number and unit but two lines of words. */
        final boolean words;

        Badge(CameraPlace.Kind kind, String number, String unit, boolean words, String spoken) {
            this.kind = kind; this.number = number; this.unit = unit; this.words = words; this.spoken = spoken;
        }
    }

    /** The average speed inside a zone: a part of the capsule of its own, between the limit and the speed. */
    static final class Average {
        final String number, label;
        final boolean over;

        Average(int number, String label, boolean over) {
            this.number = String.valueOf(number); this.label = label; this.over = over;
        }
    }

    private static final Set<CameraAheadView> attached = Collections.newSetFromMap(new WeakHashMap<>());
    /** What the card at the upper left of the car's screen says, or null. */
    private static volatile CruiseAlert.Text told;
    /** That card, on the car's screen. */
    private CruiseCard card;
    /** Which badge is which, the lower one first. */
    static final int ZONE = 0, CAMERA = 1;
    private static final Badge[] wanted = new Badge[2];
    private static Average driven;
    /** First the phone's, then the car's. */
    private static final int[] sign = new int[2], most = new int[2];
    /** Whether Maps shows its night colours on the phone. */
    static volatile boolean dark;
    /** The typeface of the speedometer on the phone. */
    static volatile Typeface letters = Typeface.DEFAULT_BOLD;

    /** What the speedometer has where it cannot be read; the gap between badge and capsule, and the room for the shadow. */
    private static final int DIAMETER_DP = 55;
    private static final float GAP_DP = 8, EDGE_DP = 8;
    /** Of the diameter: the room around the sign, and between a line and the texts below or above it. */
    private static final float ROOM = 0.13f, TEXT_ROOM = 0.165f;
    /**
     * Of the diameter: where Maps has the top of the digits in its circle, and by how much they and what is below them
     * go up in the capsule, to stand further apart and further from the round bottom.
     */
    private static final float DIGITS = 0.217f, DIGITS_UP = 0.085f, LABEL_UP = 0.02f;
    /**
     * Of the diameter: the sign, in the middle of the round top; where the line above the speed is, below the top of
     * Maps' circle; so by how much the capsule is taller; and the average's part.
     */
    private static final float SIGN = 1 - 2 * ROOM, LINE = DIGITS - DIGITS_UP - TEXT_ROOM, TALLER = 1 - LINE, AVERAGE = 0.925f;
    /** Of the diameter, in the badge: the icon's top and size, and where number and unit end. */
    private static final float ICON_TOP = 0.115f, ICON = 0.26f, NUMBER_FOOT = 0.68f, UNIT_FOOT = 0.89f;
    /** Of the diameter: the size of the texts. */
    private static final float NUMBER = 0.33f, UNIT = 0.16f, SPEED = 0.44f, LABEL = 0.155f;
    /** Of the diameter, in a badge with words: their size, and where the two lines end. */
    private static final float WORDS = 0.2f, UPPER_FOOT = 0.645f, LOWER_FOOT = 0.875f;
    /** Of the diameter: the least between the digits and what is below them, with large letters, and between that and the bottom. */
    private static final float APART = 0.12f, LABEL_ROOM = 0.17f;
    /** The same in the car: the average's part; in the badge the icon's top and size, where number and unit end, and the size of the texts. */
    private static final float CAR_AVERAGE = 0.955f, CAR_ICON_TOP = 0.08f, CAR_ICON = 0.29f, CAR_NUMBER_FOOT = 0.668f, CAR_UNIT_FOOT = 0.905f;
    private static final float CAR_NUMBER = 0.3f, CAR_UNIT = 0.185f, CAR_UNIT_CHINESE = 0.165f, CAR_LABEL = 0.2f;
    /** How large the speed's circle is to be in the car. */
    private static final float CAR_DP = 84;
    /** Half of Maps' arrow, which in a part of the screen is in the middle. */
    private static final float ARROW_DP = 44;
    /** Of the diameter: where Maps has the foot of what is below the digits. Below so many dp of height, all lies in a row. */
    private static final float LABEL_FOOT = 0.805f;
    private static final int LOW_DP = 480;
    /** Maps' own red for this, which it has but does not use (aiqd.j). */
    private static final int RED = 0xFFD93025;
    private static final int GROW_MS = 280, FADE_MS = 220, HELD_MS = 3000, SETTLED_MS = 600;
    /** When the capsule on the car's screen was last there. */
    static long signed;

    private final boolean car;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect bounds = new Rect();
    private final RectF oval = new RectF();
    private final Path pill = new Path();
    /** The speedometer (R.id.speedometer), the view with its round background, and the size of that in pixels. */
    private View speedometer, round;
    private int diameter;
    /** Its number, and what is below that. */
    private TextView number, label;
    /** Its background while the capsule takes the place of that. */
    private Drawable ground;
    private final Lower lower = new Lower();
    /** In the car, where Maps has the speedometer's own typeface and ground, and whether there is one to go with. */
    private Typeface own;
    private int plate, signId;
    private volatile boolean stands;
    /** Whether the capsule has room there, whether the badge has only beside the speed, and whether Maps hangs the card from the top. */
    private volatile boolean fits, both = true;
    private boolean aside, hanging;
    /** By how much all is larger in the car, and at most. */
    private float larger = 1, largest = 1;
    private final int[] spot = new int[2];

    /** The last ones shown, which are still there while they go. */
    private final Badge[] badges = new Badge[2];
    private int limit;
    private Average average;
    private boolean night;
    /** Whether all lies in a row. */
    private boolean flat;

    /** From 0 to 1: each badge there, the capsule grown for the limit and for the average, the speed red. */
    private final Slide[] there = {new Slide(), new Slide()};
    private final Slide grown = new Slide(), opened = new Slide(), hot = new Slide();

    private final class Slide {
        float now, to;
        private ValueAnimator running;

        void go(float to, int ms) {
            if (this.to == to) return;
            this.to = to;
            if (running != null) running.cancel();
            if (!isAttachedToWindow() || !ValueAnimator.areAnimatorsEnabled()) {
                now = to;
                step();
                return;
            }
            running = ValueAnimator.ofFloat(now, to).setDuration(ms);
            running.setInterpolator(new DecelerateInterpolator());
            running.addUpdateListener(a -> {
                now = (float) a.getAnimatedValue();
                step();
            });
            running.start();
        }

        void set(float to) {
            if (running != null) running.cancel();
            now = this.to = to;
        }
    }

    private final OnLayoutChangeListener moved = (v, l, t, r, b, ol, ot, or, ob) -> {
        if (inCar() ? r - l != or - ol || b - t != ob - ot : b - t != diameter) post(this::update);
    };
    /** Red with the number that is too high, and not a moment later. */
    private final TextWatcher counted = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        @Override public void afterTextChanged(Editable s) { warn(); }
    };
    /** Maps may give the speedometer another background meanwhile, for the night: that is then the one to give back. */
    private final ViewTreeObserver.OnPreDrawListener bare = () -> {
        if (round != null && round.getBackground() != null) {
            ground = round.getBackground();
            round.setBackground(null);
        }
        return true;
    };

    /** In the car, where Maps moves the card without another size, and before one sees it. */
    private final ViewTreeObserver.OnGlobalLayoutListener placed = () -> {
        update();
        // Maps may still be moving what is around it.
        removeCallbacks(this.settled);
        postDelayed(this.settled, SETTLED_MS);
    };
    private final Runnable settled = this::update;

    public CameraAheadView(Context context) { this(context, false); }

    private CameraAheadView(Context context, boolean car) {
        super(context);
        this.car = car;
        setVisibility(GONE);
    }

    private boolean inCar() { return car; }

    private float dp(float dp) { return dp * getResources().getDisplayMetrics().density; }

    // ---- drawing ---------------------------------------------------------------------------

    /** Where the speedometer's circle begins, seen from the top of this view, or in a row from its left. */
    private int base() { return circle(flat); }

    private int circle(boolean across) {
        if (round == null || !(getParent() instanceof ViewGroup)) return (across ? getWidth() : flat ? 0 : getHeight()) + (across == flat ? Math.round(dp(GAP_DP)) : 0);
        bounds.set(0, 0, 0, 0);
        ((ViewGroup) getParent()).offsetDescendantRectToMyCoords(round, bounds);
        return across ? bounds.left - getLeft() : bounds.top - getTop();
    }

    /** Where the circle is in a view as wide as that; in the car it may be a card, and then its middle counts. */
    private float beside() {
        if (!car || round == null) return 0;
        return circle(true) + (round.getWidth() - diameter) / 2f;
    }

    @Override protected void onMeasure(int width, int height) {
        float all = (badges[ZONE] != null && badges[CAMERA] != null ? 2 : 1) * (diameter + dp(GAP_DP)) + diameter * ((limit > 0 ? TALLER : 0) + (average != null ? divided() : 0));
        if (car) {
            setMeasuredDimension(overWidth(), overHeight());
            return;
        }
        View around = round == null ? null : (View) round.getParent();
        if (flat) setMeasuredDimension(Math.round(all) - (around == null ? 0 : around.getPaddingLeft() + round.getLeft()), diameter);
        else setMeasuredDimension(diameter, Math.round(dp(EDGE_DP) + all) - (around == null ? 0 : around.getPaddingTop() + round.getTop()));
    }

    /** The most it ever needs in the car, beside and above the card. */
    private int overWidth() { return Math.round(3 * diameter + dp(GAP_DP)); }

    private int overHeight() { return Math.round(diameter * (2 + TALLER + divided()) + dp(2 * GAP_DP + EDGE_DP)); }

    /** The average's part. */
    private float divided() { return car ? CAR_AVERAGE : AVERAGE; }

    /** By how much of the diameter the capsule is taller than the circle at the moment, or wider. */
    private float taller() { return grown.now * TALLER + opened.now * divided(); }

    @Override protected void onDraw(Canvas canvas) {
        try {
            // In a row what is above is to the left; from top to bottom it is all in the circle's line.
            float base = base(), top = base - taller() * diameter, across = flat ? circle(false) : beside();
            if (taller() > 0) capsule(canvas, base, top, across);
            for (int which = 0; which < 2; which++) {
                float shown = there[which].now, middle = diameter / 2f, edge = dp(EDGE_DP);
                if (shown <= 0 || badges[which] == null) continue;
                // Down to the capsule as the zone's goes.
                float up = which == CAMERA ? there[ZONE].now * (diameter + dp(GAP_DP)) : 0;
                float start = top - dp(GAP_DP) - diameter - up, x = flat ? start : across, y = flat ? across : start;
                if (aside) {
                    x = Math.min(across, round == null ? across : circle(true)) - dp(GAP_DP) - diameter;
                    // As far up as the capsule goes: further down is where the car is on the map.
                    y = base - up - Math.max(0, base - top - Math.min(there[ZONE].now, there[CAMERA].now) * (diameter + dp(GAP_DP)));
                }
                canvas.saveLayerAlpha(x - edge, y - edge, x + diameter + edge, y + diameter + edge, Math.round(255 * shown));
                canvas.translate(x, y);
                float scale = 0.8f + 0.2f * shown;
                canvas.scale(scale, scale, middle, middle);
                badge(canvas, middle, badges[which]);
                canvas.restore();
            }
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "next camera not drawn", t);
        }
    }

    /** The ground of capsule and badge, with the soft edge Maps gives the speedometer (ore.f). */
    private void ground(Canvas canvas, float left, float top, float right, float bottom, int colour) {
        float round = diameter / 2f;
        if (car) {
            // Maps' cards there have a shadow and no edge.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colour);
            paint.setShadowLayer(dp(3), 0, dp(1), 0x59000000);
            canvas.drawRoundRect(left, top, right, bottom, round, round, paint);
            paint.clearShadowLayer();
            return;
        }
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        paint.setStrokeWidth(dp(1.6f));
        paint.setColor(night ? 0x3DFFFFFF : 0xFFABABAB);
        paint.setShadowLayer(dp(night ? 4 : 2.5f), 0, 0, paint.getColor());
        canvas.drawRoundRect(left, top, right, bottom, round, round, paint);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(colour);
        canvas.drawRoundRect(left, top, right, bottom, round, round, paint);
    }

    private int groundColour() { return plate != 0 ? plate : night ? 0xFF000000 : 0xFFFFFFFF; }

    private int textColour() { return night ? 0xFFE8EAED : 0xFF202124; }

    /** Not before there is room for it. */
    private static int alpha(Slide part) { return Math.round(255 * Math.max(0, (part.now - 0.55f) / 0.45f)); }

    private void capsule(Canvas canvas, float base, float top, float across) {
        if (flat) ground(canvas, top, across, base + diameter, across + diameter, groundColour());
        else ground(canvas, across, top, across + diameter, base + diameter, groundColour());
        if (car && hot.now > 0) {
            // The speedometer is smaller than its card there, and has nothing of its own behind it.
            canvas.save();
            canvas.translate(flat ? base : across, flat ? across : base);
            lower.setBounds(0, 0, diameter, diameter);
            lower.draw(canvas);
            canvas.restore();
        }
        float line = base + diameter * LINE, middle = diameter / 2f;
        if (limit > 0) sign(canvas, flat ? top + middle : across + middle, flat ? across + middle : top + middle, alpha(grown));
        if (average != null) {
            if (flat) average(canvas, line - diameter * divided() / 2, across + diameter * DIGITS, across + diameter * LABEL_FOOT, alpha(opened));
            else average(canvas, across + middle, line - diameter * (divided() - TEXT_ROOM), line - diameter * TEXT_ROOM, alpha(opened));
        }
        line(canvas, line, across, Math.max(limit > 0 ? alpha(grown) : 0, average != null ? alpha(opened) : 0));
        if (limit > 0 && average != null) line(canvas, line - diameter * divided(), across, Math.min(alpha(grown), alpha(opened)));
    }

    /** As large by day as by night, when its white rim is what one sees first. */
    private void sign(Canvas canvas, float middle, float y, int alpha) {
        if (alpha == 0) return;
        float radius = diameter * SIGN / 2, red = radius * 0.2f;
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(alpha);
        canvas.drawCircle(middle, y, radius, paint);
        paint.setColor(RED);
        paint.setAlpha(alpha);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(red);
        canvas.drawCircle(middle, y, radius - red / 2 - (night ? dp(1) : 0), paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setAlpha(alpha);
        paint.setTypeface(face());
        paint.setTextAlign(Paint.Align.CENTER);
        String text = String.valueOf(limit);
        fit(text, limit < 100 ? 0.40f : 0.31f, radius * 1.5f);
        paint.getTextBounds(text, 0, text.length(), bounds);
        canvas.drawText(text, middle, y - bounds.exactCenterY(), paint);
    }

    private void line(Canvas canvas, float at, float across, int alpha) {
        if (alpha == 0) return;
        paint.setColor(night ? 0x40FFFFFF : 0x33000000);
        paint.setAlpha(Math.round(paint.getAlpha() * alpha / 255f));
        float from = across + diameter * ROOM, to = across + diameter * (1 - ROOM), half = dp(0.5f);
        if (flat) canvas.drawRect(at - half, from, at + half, to, paint);
        else canvas.drawRect(from, at - half, to, at + half, paint);
    }

    /** The average and what it is, from [top] to [foot]; how it looks above the limit is decided here alone. */
    private void average(Canvas canvas, float middle, float top, float foot, int alpha) {
        if (alpha == 0) return;
        paint.setColor(!average.over ? textColour() : night ? 0xFFFF6B61 : 0xFFC5221F);
        paint.setAlpha(alpha);
        paint.setTypeface(face());
        paint.setTextAlign(Paint.Align.CENTER);
        // As large as the speed.
        fit(average.number, number == null ? SPEED : number.getTextSize() / diameter, diameter * SIGN);
        paint.getTextBounds("0", 0, 1, bounds);
        canvas.drawText(average.number, middle, top + bounds.height() - bounds.bottom, paint);
        write(canvas, average.label, car ? CAR_LABEL : LABEL, middle, foot, diameter * SIGN);
    }

    private void badge(Canvas canvas, float middle, Badge badge) {
        ground(canvas, 0, 0, diameter, diameter, groundColour());
        paint.setColor(0xFF000000);
        float size = car ? CAR_ICON : ICON;
        // As sharp as it is large in the end.
        Bitmap icon = NativeCameraIcons.icon(badge.kind, Math.round(diameter * size / dp(1)), dp(1) * largest, false, night);
        float top = diameter * (car ? CAR_ICON_TOP : ICON_TOP), half = diameter * size / 2;
        oval.set(middle - half, top, middle + half, top + 2 * half);
        canvas.drawBitmap(icon, null, oval, paint);
        paint.setColor(textColour());
        paint.setTypeface(face());
        paint.setTextAlign(Paint.Align.CENTER);
        if (badge.words) {
            write(canvas, badge.number, WORDS, middle, diameter * UPPER_FOOT, diameter * 0.8f);
            write(canvas, badge.unit, WORDS, middle, diameter * LOWER_FOOT, diameter * 0.6f);
            return;
        }
        if (car) {
            write(canvas, badge.number, CAR_NUMBER, middle, diameter * CAR_NUMBER_FOOT, diameter * 0.8f);
            // Chinese letters are as high as they are large.
            write(canvas, badge.unit, badge.unit.charAt(0) > 0x2E80 ? CAR_UNIT_CHINESE : CAR_UNIT, middle, diameter * CAR_UNIT_FOOT, diameter * 0.56f);
            return;
        }
        write(canvas, badge.number, NUMBER, middle, diameter * NUMBER_FOOT, diameter * 0.8f);
        write(canvas, badge.unit, UNIT, middle, diameter * UNIT_FOOT, diameter * 0.56f);
    }

    /** That of the speedometer. */
    private Typeface face() {
        return own != null ? own : letters;
    }

    private void fit(String text, float size, float room) {
        paint.setTextSize(diameter * size);
        float width = paint.measureText(text);
        if (width > room) paint.setTextSize(paint.getTextSize() * room / width);
    }

    /** [foot] is where one sees it end, which for digits and Chinese is not the same line. */
    private void write(Canvas canvas, String text, float size, float x, float foot, float room) {
        fit(text, size, room);
        paint.getTextBounds(text, 0, text.length(), bounds);
        canvas.drawText(text, x, foot - bounds.bottom, paint);
    }

    /**
     * The red of the speed, on the ground that is there: nothing at the capsule's line, or the top of the circle, and
     * full only at the bottom, or in a row at the right end. So Maps' own colours of the texts stay readable all the way, by night as by day.
     */
    private final class Lower extends Drawable {
        private final Paint red = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private int shaded;
        private boolean across;

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            float round = b.height() / 2f;
            pill.reset();
            float left = b.exactCenterX() - round, more = taller() * b.height();
            pill.addRoundRect(flat ? left - more : left, flat ? b.top : b.top - more, b.exactCenterX() + round, b.bottom, round, round, Path.Direction.CW);
            if (shaded != b.height() || across != flat) {
                shaded = b.height();
                across = flat;
                red.setShader(new LinearGradient(flat ? left + shaded * LINE : 0, flat ? 0 : b.top + shaded * LINE, flat ? left + shaded : 0, flat ? 0 : b.bottom, new int[] {RED & 0xFFFFFF, RED & 0xFFFFFF | 0x73000000, RED}, new float[] {0, 0.5f, 1}, Shader.TileMode.CLAMP));
            }
            red.setAlpha(Math.round(255 * hot.now));
            canvas.drawPath(pill, red);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ---- what to show ----------------------------------------------------------------------

    /** Maps has its own say in it, for navigation. */
    private static boolean night(Context context) {
        try {
            return (boolean) Class.forName("fzx").getMethod("A", Context.class).invoke(null, context);
        } catch (Throwable t) {
            return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        }
    }

    /** The car's screen has its own; what Maps writes there tells. */
    private boolean night() {
        TextView text = label != null ? label : number;
        return !car || text == null ? night(getContext()) : Color.luminance(text.getCurrentTextColor()) > 0.4f;
    }

    /**
     * Whether a [limit] of ours is or is about to be on the car's screen in the capsule, so that Maps' own sign is not
     * to be there. Maps asks before [show] has it: its sign would be there for a moment first.
     */
    static boolean signsInCar(int limit) {
        synchronized (attached) {
            if (limit <= 0) return false;
            long now = SystemClock.elapsedRealtime();
            for (CameraAheadView view : attached) if (view.stands && view.fits) signed = now;
            // Maps takes the card away for a moment when buttons come and go; its sign is not to flash up meanwhile.
            return signed != 0 && now - signed < HELD_MS;
        }
    }

    /** Whether there is a badge on the car's screen with what is next, the start of a [zone] or not. */
    static boolean badgeInCar(boolean zone) {
        synchronized (attached) {
            if (wanted[zone ? ZONE : CAMERA] == null) return false;
            for (CameraAheadView view : attached) if (view.stands && (zone || view.both || wanted[ZONE] == null)) return true;
            return false;
        }
    }

    /**
     * What the speed takes of the window with all that is above it, on the [car]'s screen or the phone's, as it is once
     * nothing moves; with the window's width as a fifth number. Null for none.
     */
    static float[] taken(boolean car) {
        synchronized (attached) {
            for (CameraAheadView view : attached) if (view.car == car && view.round != null && view.isShown()) return view.taken();
            return null;
        }
    }

    private float[] taken() {
        int[] at = new int[2];
        round.getLocationInWindow(at);
        float scale = car ? larger : 1, all = diameter * scale, step = all + dp(GAP_DP) * scale, badges = (there[ZONE].to + there[CAMERA].to) * step;
        float left = at[0], top = at[1], right = left + round.getWidth() * scale, bottom = top + round.getHeight() * scale;
        float more = (grown.to * TALLER + opened.to * divided()) * all;
        if (flat) {
            left -= more + badges;
        } else if (aside) {
            top = Math.min(top - more, bottom - badges);
            if (badges > 0) left -= step;
        } else {
            top -= more + badges;
        }
        return new float[] {left, top, right, bottom, getRootView().getWidth()};
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        synchronized (attached) { attached.add(this); }
        if (car) getViewTreeObserver().addOnGlobalLayoutListener(placed);
        update();
    }

    @Override protected void onDetachedFromWindow() {
        if (car) getViewTreeObserver().removeOnGlobalLayoutListener(placed);
        removeCallbacks(settled);
        super.onDetachedFromWindow();
        stands = false;
        if (card != null) card.gone();
        synchronized (attached) { attached.remove(this); }
        try {
            follow(null);
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "speedometer not left", t);
        }
    }

    /** At once: Maps places this by its height on the first layout after a turn, and not again. */
    @Override protected void onConfigurationChanged(Configuration now) {
        super.onConfigurationChanged(now);
        try {
            lay(now);
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "speedometer not laid out anew", t);
        }
    }

    /**
     * The badges of a [zone] and of the next [camera], null for none; [average] null outside a zone; for phone and car each, [sign] the limit to show, or 0, and
     * [most] the speed above which the speedometer is red, or 0.
     */
    static void show(Badge zone, Badge camera, Average average, int[] sign, int[] most) {
        List<CameraAheadView> views;
        synchronized (attached) {
            wanted[ZONE] = zone;
            wanted[CAMERA] = camera;
            driven = average;
            System.arraycopy(sign, 0, CameraAheadView.sign, 0, 2);
            System.arraycopy(most, 0, CameraAheadView.most, 0, 2);
            views = new ArrayList<>(attached);
        }
        for (CameraAheadView view : views) view.post(view::update);
    }

    /** The [text] for a card on the car's screen, or null for none. */
    static void tell(CruiseAlert.Text text) {
        if (text == null ? told == null : text.same(told)) return;
        told = text;
        List<CameraAheadView> views;
        synchronized (attached) { views = new ArrayList<>(attached); }
        for (CameraAheadView view : views) if (view.car) view.post(view::update);
    }

    /** Only where there is the speed: then the map is what one sees. */
    private void card() {
        CruiseAlert.Text text = stands ? told : null;
        try {
            if (text == null) {
                if (card != null) card.leave();
                return;
            }
            if (card == null) card = new CruiseCard(getContext());
            card.show(text, round, night, plate, face());
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "no card", t);
        }
    }

    private void follow(View now) {
        if (now == speedometer) return;
        if (speedometer != null) {
            speedometer.removeOnLayoutChangeListener(moved);
            if (round != null) round.removeOnLayoutChangeListener(moved);
            if (number != null) number.removeTextChangedListener(counted);
            for (Slide badge : there) badge.set(0);
            grown.set(0);
            opened.set(0);
            hot.set(0);
            cool();
            dress();
            giveBack();
        }
        speedometer = now;
        round = null;
        number = label = null;
        stands = false;
        if (now == null) return;
        now.addOnLayoutChangeListener(moved);
        for (View v = now; v != null && v != getParent(); v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v.getBackground() == null) continue;
            round = v;
            break;
        }
        if (car && round != null) round.addOnLayoutChangeListener(moved);
        read();
    }

    /** Its number, which Maps puts in only after it. */
    private void read() {
        if (number != null || speedometer == null) return;
        List<TextView> texts = new ArrayList<>();
        collect(speedometer, texts);
        if (texts.isEmpty()) return;
        number = texts.get(0);
        label = texts.size() > 1 ? texts.get(1) : null;
        number.addTextChangedListener(counted);
        if (car) own = number.getTypeface();
        else if (number.getTypeface() != null) letters = number.getTypeface();
    }

    private static void collect(View in, List<TextView> texts) {
        if (in instanceof TextView) texts.add((TextView) in);
        if (!(in instanceof ViewGroup)) return;
        for (int i = 0; i < ((ViewGroup) in).getChildCount(); i++) collect(((ViewGroup) in).getChildAt(i), texts);
    }

    /** Whether there is a speedometer to go with. */
    private boolean measured() {
        if (speedometer == null || !speedometer.isAttachedToWindow() || round == null) {
            // Installed under another name, its resources have that name too.
            int id = getResources().getIdentifier("speedometer", "id", getContext().getPackageName());
            if (id == 0) id = getResources().getIdentifier("speedometer", "id", "com.google.android.apps.maps");
            follow(null);
            follow(id == 0 || !(getParent() instanceof View) ? null : ((View) getParent()).findViewById(id));
        }
        if (speedometer == null) {
            diameter = Math.round(dp(DIAMETER_DP));
            return true;
        }
        if (!speedometer.isShown() || speedometer.getHeight() == 0) return false;
        if (car && (round == null || round.getHeight() == 0)) return false;
        // With Maps' own sign the card is longer one way or the other.
        diameter = car ? Math.min(round.getWidth(), round.getHeight()) : speedometer.getHeight();
        return true;
    }

    /** Whether Maps has its own sign in the card, beside the speed. */
    private boolean signed() {
        if (signId == 0) signId = getResources().getIdentifier("speed_limit", "id", getContext().getPackageName());
        if (signId == 0) signId = getResources().getIdentifier("speed_limit", "id", "com.google.android.apps.maps");
        View sign = signId == 0 || round == null ? null : round.findViewById(signId);
        return sign != null && sign.getVisibility() == VISIBLE;
    }

    /** The colour of Maps' card, which goes with day and night there. */
    private int plate() {
        Drawable card = ground != null ? ground : round == null ? null : round.getBackground();
        ColorStateList colour = card instanceof GradientDrawable ? ((GradientDrawable) card).getColor() : null;
        return colour == null ? 0 : colour.getDefaultColor() | 0xFF000000;
    }

    private void update() {
        try {
            Badge[] next;
            Average part;
            int sign;
            synchronized (attached) {
                next = wanted.clone();
                part = driven;
                sign = CameraAheadView.sign[car ? 1 : 0];
            }
            int before = diameter;
            boolean signed = limit > 0, divided = average != null, stacked = badges[ZONE] != null && badges[CAMERA] != null;
            boolean there = measured(), night = night();
            if (!car) dark = night;
            stands = car && there && round != null;
            if (!there) {
                for (Slide badge : this.there) badge.set(0);
                grown.set(0);
                opened.set(0);
                next = new Badge[2];
                part = null;
                sign = 0;
            }
            this.night = night;
            if (car) {
                plate = plate();
                card();
            }
            lay(getResources().getConfiguration());
            if (stands) {
                if (arrange(sign > 0, part != null, next[ZONE] != null) < 2) part = null;
                if (next[ZONE] != null && !both) next[CAMERA] = null;
            }
            // In the car the capsule waits until the card is a circle.
            if (round == null || car && (!fits || signed())) {
                sign = 0;
                part = null;
            }
            String spoken = "";
            for (int which = 0; which < 2; which++) {
                if (next[which] == null) continue;
                badges[which] = next[which];
                spoken += (spoken.isEmpty() ? "" : ", ") + next[which].spoken;
            }
            if (!spoken.isEmpty() && !spoken.contentEquals(getContentDescription() == null ? "" : getContentDescription())) setContentDescription(spoken);
            if (sign > 0) limit = sign;
            if (part != null) average = part;
            if (before != diameter || signed != (limit > 0) || divided != (average != null) || stacked != (badges[ZONE] != null && badges[CAMERA] != null)) requestLayout();
            if (next[ZONE] != null || next[CAMERA] != null || sign > 0 || part != null) setVisibility(VISIBLE);
            for (int which = 0; which < 2; which++) this.there[which].go(next[which] == null ? 0 : 1, FADE_MS);
            grown.go(sign > 0 ? 1 : 0, GROW_MS);
            opened.go(part != null ? 1 : 0, GROW_MS);
            warn();
            step();
        } catch (Throwable t) {
            setVisibility(GONE);
            plain();
            Log.w(NativeCameraEvents.TAG, "next camera not shown", t);
        }
    }

    /**
     * What there is room for in the car above the speed, and where that leaves the badge: 0 for no capsule, 1 for one
     * without the average, or 2. With a [zone] all is where it leaves room for the badge of a camera as well.
     */
    private int arrange(boolean sign, boolean part, boolean zone) {
        View box = (View) getParent(), in = (View) box.getParent();
        // Where all is before it is made larger or moved.
        bounds.set(0, 0, 0, 0);
        ((ViewGroup) box).offsetDescendantRectToMyCoords(round, bounds);
        in.getLocationInWindow(spot);
        float top = spot[1] + box.getTop() - in.getScrollY() + bounds.top, right = spot[0] + box.getLeft() - in.getScrollX() + bounds.left + round.getWidth();
        int height = getRootView().getHeight();
        // Nothing of ours takes room, so the card is at the top only if that is where Maps wants it.
        hanging = top < height / 3f;
        // Android Auto draws buttons of its own over Maps' window. Maps keeps all it shows clear of them, and so does this.
        int first = 0, last = height;
        float middle = 0;
        for (ViewParent v = box.getParent(); v instanceof View; v = v.getParent()) {
            ((View) v).getLocationInWindow(spot);
            if (spot[1] <= 0) break;
            first = spot[1];
            last = spot[1] + ((View) v).getHeight();
            middle = spot[0] + ((View) v).getWidth() / 2f;
        }
        largest = Math.max(1, dp(CAR_DP) / diameter);
        float high = hanging ? last - top
                : top + round.getHeight() - Math.max(first, lowest(getRootView(), right - largest * round.getWidth(), right, top, 0) + dp(EDGE_DP));
        MarginLayoutParams at = (MarginLayoutParams) getLayoutParams();
        if (at.topMargin != -overHeight() || at.leftMargin != diameter - overWidth()) {
            at.topMargin = -overHeight();
            at.leftMargin = diameter - overWidth();
            setLayoutParams(at);
        }
        Fit fit = Fit.of(high / diameter, (right - middle - dp(ARROW_DP)) / diameter, dp(GAP_DP) / diameter, largest,
                (float) round.getWidth() / diameter, (float) round.getHeight() / diameter, sign, part, zone);
        // With nothing to show, whether there will be room for a limit.
        fits = (sign || part ? fit : Fit.of(high / diameter, (right - middle - dp(ARROW_DP)) / diameter, dp(GAP_DP) / diameter, largest,
                (float) round.getWidth() / diameter, (float) round.getHeight() / diameter, true, false, zone)).parts > 0;
        aside = fit.aside;
        both = fit.both;
        larger = fit.larger;
        return fit.parts;
    }

    /** What there is room for in the car. All in diameters of the circle as Maps has it. */
    static final class Fit {
        /** 0 for no capsule, 1 for one without the average, 2 for all that is wanted. */
        final int parts;
        /** Whether the badges are beside the speed and not on top; whether there is room for a second one. */
        final boolean aside, both;
        final float larger;

        private Fit(int parts, boolean aside, boolean both, float larger) { this.parts = parts; this.aside = aside; this.both = both; this.larger = larger; }

        /**
         * [high] and [wide] from the card's far corner, the card itself [across] and [tall]. It is as large with nothing
         * near as with everything there: the badges go beside the speed before that is smaller, it is smaller before the
         * average goes, and never smaller than Maps has it. Then what there is to show goes where it fits, in a [zone]
         * with a second badge.
         */
        static Fit of(float high, float wide, float gap, float largest, float across, float tall, boolean sign, boolean part, boolean zone) {
            float larger = larger(high, wide, gap, largest), badges = (zone ? 2 : 1) * (gap + 1), room = high + 0.01f;
            // Beside a card with Maps' own sign there is no room for a badge.
            boolean broad = across > 1.2f;
            if (broad) larger = Math.max(1, Math.min(larger, high / (tall + gap + 1)));
            for (int parts = 2; parts >= 0; parts--) {
                if (parts == 1 && !(sign && part)) continue;
                float all = parts == 0 ? tall : tall + (sign ? TALLER : 0) + (part && parts == 2 ? CAR_AVERAGE : 0);
                if (parts > 0 && all * larger > room) continue;
                boolean above = (all + badges) * larger <= room;
                return new Fit(parts, !broad && !above, broad ? above : above || (2 + gap) * larger <= room, larger);
            }
            throw new AssertionError();
        }

        private static float larger(float high, float wide, float gap, float largest) {
            for (float all : new float[] {1 + TALLER + CAR_AVERAGE, 1 + TALLER}) {
                float beside = Math.min(largest, high / Math.max(all, 2 + gap));
                if (beside < 1) continue;
                // With both badges on top, or beside.
                return Math.max(1, Math.max(Math.min(beside, high / (all + 2 * (gap + 1))), Math.min(beside, wide / (2 + gap))));
            }
            return Math.max(1, Math.min(largest, Math.min(high, wide / (2 + gap))));
        }
    }

    /** Where what Maps shows over the map ends, above [bottom] and between [left] and [right]. */
    private int lowest(View in, float left, float right, float bottom, int least) {
        if (in == getParent() || in.getVisibility() != VISIBLE || in.getAlpha() < 0.1f) return least;
        if (in.getBackground() != null || in instanceof TextView || in instanceof ImageView) {
            in.getLocationInWindow(spot);
            int end = spot[1] + in.getHeight();
            if (in.getHeight() > 0 && spot[0] < right && spot[0] + in.getWidth() > left && end <= bottom) least = Math.max(least, end);
        }
        if (in instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) in).getChildCount(); i++) least = lowest(((ViewGroup) in).getChildAt(i), left, right, bottom, least);
        }
        return least;
    }

    /** In a row or one above the other, which is for the layout around this and the speedometer, also ours. */
    private void lay(Configuration now) {
        boolean low = now.orientation == Configuration.ORIENTATION_LANDSCAPE && now.screenHeightDp < LOW_DP;
        if (!(getParent() instanceof LinearLayout)) return;
        LinearLayout around = (LinearLayout) getParent();
        if (car) {
            around.setGravity(Gravity.END | Gravity.BOTTOM);
            return;
        }
        if (flat == low && (around.getOrientation() == LinearLayout.HORIZONTAL) == low) return;
        flat = low;
        around.setBaselineAligned(false);
        around.setOrientation(low ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        requestLayout();
    }

    /** After every step of what moves. */
    private void step() {
        try {
            if (taller() > 0) undress(); else dress();
            if (hot.now > 0) heat(); else cool();
            raise(Math.max(grown.now, opened.now));
            lower();
            invalidate();
            if (opened.now == 0 && opened.to == 0 && average != null) {
                average = null;
                requestLayout();
            }
            boolean badge = false;
            for (int which = 0; which < 2; which++) {
                if (there[which].now > 0 || there[which].to > 0) {
                    badge = true;
                } else if (badges[which] != null) {
                    badges[which] = null;
                    requestLayout();
                }
            }
            if (taller() > 0 || badge || grown.to > 0 || opened.to > 0) return;
            limit = 0;
            setVisibility(GONE);
        } catch (Throwable t) {
            plain();
            Log.w(NativeCameraEvents.TAG, "speedometer left as it is", t);
        }
    }

    // ---- the speedometer, which is Maps' ---------------------------------------------------

    /** As Maps has it, whatever happened. */
    private void plain() {
        try {
            for (Slide badge : there) badge.set(0);
            grown.set(0);
            opened.set(0);
            hot.set(0);
            cool();
            dress();
            giveBack();
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "speedometer not given back", t);
        }
    }

    /** The speed as large and where Maps has it. */
    private void giveBack() {
        larger = 1;
        lower();
        if (!car) {
            raise(0);
            return;
        }
        if (number != null) number.setTranslationY(0);
        if (label == null) return;
        label.setTranslationY(0);
        label.setScaleX(1);
        label.setScaleY(1);
    }

    private void undress() {
        if (round == null || ground != null) return;
        ground = round.getBackground();
        if (ground == null) return;
        round.setBackground(null);
        getViewTreeObserver().addOnPreDrawListener(bare);
    }

    private void dress() {
        if (ground == null) return;
        getViewTreeObserver().removeOnPreDrawListener(bare);
        if (round != null && round.getBackground() == null) round.setBackground(ground);
        ground = null;
    }

    /**
     * In the car all of it is larger, away from the corner where Maps has it. Where the card hangs from the top, it
     * also goes down by what is above the speed.
     */
    private void lower() {
        if (!car || !(getParent() instanceof ViewGroup)) return;
        ViewGroup box = (ViewGroup) getParent();
        float scale = round == null ? 1 : larger;
        if (round != null) {
            bounds.set(0, 0, 0, 0);
            box.offsetDescendantRectToMyCoords(round, bounds);
            box.setPivotX(bounds.left + round.getWidth());
            box.setPivotY(bounds.top + (hanging ? 0 : round.getHeight()));
        }
        box.setScaleX(scale);
        box.setScaleY(scale);
        float badge = aside ? 0 : (there[ZONE].now + there[CAMERA].now) * (diameter + dp(GAP_DP));
        box.setTranslationY(hanging ? scale * (taller() * diameter + badge) : 0);
    }

    /** Its texts where they stand in the capsule, or [up] being 0, where Maps has them. */
    private void raise(float up) {
        if (car) {
            place(!signed(), up);
            return;
        }
        float digits = flat ? 0 : diameter * DIGITS_UP, below = flat ? 0 : diameter * LABEL_UP;
        if (number != null) number.setTranslationY(-up * digits);
        if (label != null) label.setTranslationY(up * (lower(digits, below) - below));
    }

    /**
     * The same for the car's texts, which begin elsewhere: with [up] 1 they are where the phone's end up in the capsule,
     * with 0 in the middle of the circle. Not [ours], beside Maps' own sign, they stay where Maps has them.
     */
    private void place(boolean ours, float up) {
        if (number == null || round == null || number.getLayout() == null) return;
        float legible = legible();
        if (!ours || flat) {
            number.setTranslationY(0);
            if (label != null) label.setTranslationY(0);
            return;
        }
        float digits = foot(round, number, "0");
        number.getPaint().getTextBounds("0", 0, 1, bounds);
        float high = bounds.height(), top = diameter * (DIGITS - DIGITS_UP), from = digits - high;
        if (label == null || label.getLayout() == null) {
            number.setTranslationY(top - from);
            return;
        }
        float foot = foot(round, label, "k");
        label.getPaint().getTextBounds("k", 0, 1, bounds);
        float both = high + diameter * APART + bounds.height() * legible, middle = Math.max(top, (diameter - both) / 2);
        float below = Math.min(diameter * (1 - LABEL_ROOM), Math.max(diameter * (LABEL_FOOT - LABEL_UP), top + both));
        number.setTranslationY(middle + up * (top - middle) - from);
        label.setTranslationY(middle + both + up * (below - middle - both) - foot);
    }

    /** What is below the digits has more of the circle than Maps gives it, on the same line; by how much more. */
    private float legible() {
        if (label == null || label.getLayout() == null) return 1;
        float wide = Math.max(1, label.getLayout().getLineWidth(0));
        float scale = signed() ? 1 : Math.max(1, Math.min(diameter * CAR_LABEL / label.getTextSize(), diameter * 0.6f / wide));
        label.setPivotX(label.getWidth() / 2f);
        label.setPivotY(label.getBaseline());
        label.setScaleX(scale);
        label.setScaleY(scale);
        return scale;
    }

    /** By how much what is below the digits has to go down from there, when the letters are set large. */
    private float lower(float digitsUp, float labelUp) {
        if (number == null || label.getLayout() == null || number.getLayout() == null) return 0;
        float digits = foot(speedometer, number, "0") - digitsUp, foot = foot(speedometer, label, "k");
        label.getPaint().getTextBounds("k", 0, 1, bounds);
        float apart = foot - bounds.height() - labelUp - digits;
        return Math.max(0, Math.min(diameter * APART - apart, diameter * (1 - LABEL_ROOM) + labelUp - foot));
    }

    /** Where in the speedometer or its card the letters of a text end. */
    private float foot(View in, TextView text, String like) {
        bounds.set(0, 0, 0, 0);
        ((ViewGroup) in).offsetDescendantRectToMyCoords(text, bounds);
        float line = bounds.top + text.getBaseline();
        text.getPaint().getTextBounds(like, 0, like.length(), bounds);
        return line + bounds.bottom;
    }

    /** Red while the number it shows is above the limit. */
    private void warn() {
        try {
            int most;
            synchronized (attached) { most = CameraAheadView.most[car ? 1 : 0]; }
            read();
            hot.go(speedometer != null && number != null && tooFast(number.getText().toString(), most) ? 1 : 0, FADE_MS);
        } catch (Throwable t) {
            Log.w(NativeCameraEvents.TAG, "speedometer left as it is", t);
        }
    }

    static boolean tooFast(String speed, int most) {
        if (most <= 0 || speed.isEmpty() || speed.length() > 3) return false;
        for (int i = 0; i < speed.length(); i++) if (speed.charAt(i) < '0' || speed.charAt(i) > '9') return false;
        return Integer.parseInt(speed) > most;
    }

    private void heat() {
        if (speedometer == null || car) return;
        if (speedometer.getBackground() != lower) {
            // Maps gives this view no background; its circle is that of the one around it.
            if (speedometer.getBackground() != null) return;
            speedometer.setBackground(lower);
        }
        lower.invalidateSelf();
    }

    private void cool() {
        if (speedometer != null && speedometer.getBackground() == lower) speedometer.setBackground(null);
    }
}
