package io.github.sabopura.violatv.danmaku;

import android.animation.LayoutTransition;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.Toast;

import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.playback.ChannelMemory;
import io.github.sabopura.violatv.ui.SettingsActivity;

/**
 * Feature E12. The patch puts this button into Twitch's player controls, left of the settings (gear) button. A tap
 * turns danmaku on or off there and then, a long press opens danmaku's settings. It shows and fades with the gear
 * (Twitch shows and hides the player's buttons one by one), and tells danmaku when the controls show, so the
 * messages fade under them. It is drawn in code: three lines of comments flying to the left, crossed out while
 * danmaku is off. (Not a speech bubble: Twitch's own Hide chat button is one.)
 *
 * Twitch shows and hides the gear in the controls' render, before the row is laid out; the button comes and goes with
 * it there and then, so the row is laid out with the button in place from its first frame (it came a frame late and
 * moved the buttons beside it left, Q3-5). The controls' layout tells the listeners of its LayoutTransition of each
 * child it shows or hides: while the button is on, it listens to Twitch's transition, or, where Twitch gave the controls
 * none, to one it gives them that animates nothing. Every frame is drawn: skipping the frame the button came in left
 * the window a frame behind the video, which draws on by itself, a dark band over the player (Q12-band).
 */
public final class DanmakuButton extends View implements LayoutTransition.TransitionListener, ViewTreeObserver.OnPreDrawListener {
    private static final int FEATURE = Features.DANMAKU_BUTTON;
    static final String GEAR = "settings_button";
    /** The ledger, read once per process. */
    private static volatile Patched patched;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Cuts the gap around the slash. */
    private final Paint gap = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Each line of the icon: where it is down from the middle, and where it starts and ends across, in half sizes. */
    private static final float[][] LINES = {{-0.55f, -0.2f, 0.9f}, {0f, -0.9f, 0.35f}, {0.55f, -0.45f, 0.7f}};
    private View gear;
    /** The controls' transition the button listens to (null: none), and the one it gave them (null: Twitch's own). */
    private LayoutTransition heard;
    private LayoutTransition given;
    /** Whether danmaku was on when the button was last drawn. */
    private boolean drawnOn;

    /** Made by Twitch's layout inflater, while it builds the player controls. */
    public DanmakuButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(Color.WHITE);
            gap.setStyle(Paint.Style.STROKE);
            gap.setStrokeCap(Paint.Cap.ROUND);
            gap.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            setClickable(true);
            setFocusable(true);
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
                setBackgroundResource(ripple.resourceId);
            }
            setOnClickListener(v -> tap());
            setOnLongClickListener(v -> hold());
            drawnOn = danmakuOn();
            describe();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Whether the button belongs on screen: both features are in, its switch is on, and neither has failed. */
    static boolean shown() {
        Patched known = patched;
        if (known == null) patched = known = Patched.read();
        return known.applied(FEATURE) && known.applied(Features.DANMAKU_CHAT) && Settings.enabled(FEATURE)
                && !Guard.failed(FEATURE) && !Guard.failed(Features.DANMAKU_CHAT);
    }

    /** Whether danmaku flies now (its own switch, read by Clear Stage's tools too). */
    public static boolean danmakuOn() {
        return Danmaku.on();
    }

    /** Danmaku the other way, said in a short note: this button's tap, and Clear Stage's danmaku tool. */
    public static void toggle(Context context) {
        boolean previous = Settings.switched(Features.DANMAKU_CHAT);
        boolean on = !previous;
        Danmaku.turn(context, on);
        ChannelMemory.onDanmakuToggled(context, previous, on);
        Toast.makeText(context.getApplicationContext(), on ? text("Danmaku on", "弾幕：オン") : text("Danmaku off", "弾幕：オフ"),
                Toast.LENGTH_SHORT).show();
    }

    /** Applies a per-channel danmaku state from [ChannelMemory] silently when switching streams or restoring defaults. */
    public static void applyChannelState(Context context, boolean on) {
        if (Settings.switched(Features.DANMAKU_CHAT) != on) Danmaku.turn(context, on);
    }

    static String text(String english, String japanese) {
        return "ja".equals(Locale.getDefault().getLanguage()) ? japanese : english;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            ViewParent parent = getParent();
            int id = getResources().getIdentifier(GEAR, "id", getContext().getPackageName());
            gear = parent instanceof View && id != 0 ? ((View) parent).findViewById(id) : null;
            Trace.note(FEATURE, (gear != null ? "gear found" : id == 0 ? "no gear: this app has no " + GEAR : "no gear")
                    + " in " + (parent == null ? "no parent" : parent.getClass().getName()));
            getViewTreeObserver().addOnPreDrawListener(this);
            follow();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        Danmaku.controls(this, false);
        try {
            getViewTreeObserver().removeOnPreDrawListener(this);
            hear(false);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        gear = null;
        super.onDetachedFromWindow();
    }

    /** Before each frame (always drawn): follows the gear's fade, danmaku's state, and the switch. */
    @Override
    public boolean onPreDraw() {
        follow();
        return true;
    }

    /** The controls show or hide a child: the gear's change is followed at once, before the row is laid out. */
    @Override
    public void startTransition(LayoutTransition transition, ViewGroup container, View view, int type) {
        if (view != null && view == gear) follow();
    }

    @Override
    public void endTransition(LayoutTransition transition, ViewGroup container, View view, int type) {
    }

    /**
     * Tells danmaku whether the player's controls are on screen (the gear is, with this button's switch on or off),
     * shows and fades as the gear does, draws danmaku's state when it changed elsewhere, and listens to the controls'
     * shows and hides while the button is on.
     */
    void follow() {
        try {
            Danmaku.controls(this, gear != null && onScreen(gear));
            boolean on = shown();
            hear(on && gear != null);
            boolean wanted = gear != null && gear.getVisibility() == VISIBLE && on;
            int visibility = wanted ? VISIBLE : GONE;
            if (getVisibility() != visibility) setVisibility(visibility);
            if (wanted && getAlpha() != gear.getAlpha()) setAlpha(gear.getAlpha());
            boolean flying = danmakuOn();
            if (flying != drawnOn) {
                drawnOn = flying;
                describe();
                invalidate();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            setVisibility(GONE);
            Danmaku.controls(this, false);
            try {
                hear(false);
            } catch (Throwable again) {
                Guard.failed(FEATURE, again);
            }
        }
    }

    /**
     * Starts or stops listening to the controls' shows and hides. Where Twitch gave the controls no transition, the one
     * given here animates nothing (no animator, and no change animations), and goes when the button stops listening.
     */
    void hear(boolean on) {
        if (on == (heard != null)) return;
        ViewParent parent = getParent();
        if (!(parent instanceof ViewGroup)) return;
        ViewGroup controls = (ViewGroup) parent;
        if (on) {
            LayoutTransition transition = controls.getLayoutTransition();
            if (transition == null) {
                transition = new LayoutTransition();
                transition.setAnimator(LayoutTransition.APPEARING, null);
                transition.setAnimator(LayoutTransition.DISAPPEARING, null);
                transition.disableTransitionType(LayoutTransition.CHANGE_APPEARING);
                transition.disableTransitionType(LayoutTransition.CHANGE_DISAPPEARING);
                transition.disableTransitionType(LayoutTransition.CHANGING);
                controls.setLayoutTransition(transition);
                given = transition;
            }
            transition.addTransitionListener(this);
            heard = transition;
        } else {
            heard.removeTransitionListener(this);
            if (given != null && controls.getLayoutTransition() == given) controls.setLayoutTransition(null);
            heard = null;
            given = null;
        }
    }

    /**
     * Whether [view] is on screen: it and what holds it are visible, and none of them has faded out (a video's
     * player hides its controls by fading them, leaving them visible).
     */
    static boolean onScreen(View view) {
        if (!view.isShown()) return false;
        float alpha = view.getAlpha();
        for (ViewParent parent = view.getParent(); parent instanceof View && alpha > 0; parent = parent.getParent()) {
            alpha *= ((View) parent).getAlpha();
        }
        return alpha > 0;
    }

    /** A tap: danmaku the other way, said in a short note. */
    void tap() {
        try {
            toggle(getContext());
            follow();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A long press: danmaku's page of ViolaTV's settings. */
    boolean hold() {
        try {
            SettingsActivity.openGroup(getContext(), Features.GROUP[Features.DANMAKU_CHAT]);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return true;
    }

    private void describe() {
        setContentDescription(drawnOn
                ? text("Danmaku on. Tap to turn it off; long-press for its settings", "弾幕：オン。押すとオフ、長押しで設定")
                : text("Danmaku off. Tap to turn it on; long-press for its settings", "弾幕：オフ。押すとオン、長押しで設定"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        try {
            draw(canvas, getWidth(), getHeight(), getResources().getDisplayMetrics().density, drawnOn);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * The icon in a [width] x [height] button, about as large as Twitch's own (22dp): three lines of comments at
     * different places, each with a dot ahead of it, flying to the left. While off, a slash crosses them with a gap
     * cut around it (as Android's own "off" icons have), so the lines stay readable over a bright video.
     */
    void draw(Canvas canvas, int width, int height, float density, boolean on) {
        float cx = width / 2f, cy = height / 2f;
        float half = Math.min(11f * density, Math.min(width, height) * 0.36f);
        stroke.setStrokeWidth(2f * density);
        int layer = on ? -1 : canvas.saveLayer(null, null);
        for (float[] line : LINES) {
            float y = cy + half * line[0], left = cx + half * line[1];
            canvas.drawLine(left, y, cx + half * line[2], y, stroke);
            canvas.drawPoint(left - half * 0.32f, y, stroke);
        }
        if (on) return;
        float x1 = cx - half, y1 = cy + half * 0.95f, x2 = cx + half, y2 = cy - half * 0.95f;
        gap.setStrokeWidth(5f * density);
        canvas.drawLine(x1, y1, x2, y2, gap);
        canvas.drawLine(x1, y1, x2, y2, stroke);
        canvas.restoreToCount(layer);
    }
}
