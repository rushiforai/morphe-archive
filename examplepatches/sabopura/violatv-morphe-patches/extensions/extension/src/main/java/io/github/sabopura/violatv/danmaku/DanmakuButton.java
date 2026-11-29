package io.github.sabopura.violatv.danmaku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.Toast;

import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.ui.SettingsActivity;

/**
 * Feature E12. The patch puts this button into Twitch's player controls, left of the settings (gear) button. A tap
 * turns danmaku on or off there and then, a long press opens danmaku's settings. It shows and fades with the gear
 * (Twitch shows and hides the player's buttons one by one), and is drawn in code: three lines of comments flying
 * to the left, crossed out while danmaku is off. (Not a speech bubble: Twitch's own Hide chat button is one.)
 */
public final class DanmakuButton extends View {
    private static final int FEATURE = Features.DANMAKU_BUTTON;
    static final String GEAR = "settings_button";
    /** The ledger, read once per process. */
    private static volatile Patched patched;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Cuts the gap around the slash. */
    private final Paint gap = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Each line of the icon: where it is down from the middle, and where it starts and ends across, in half sizes. */
    private static final float[][] LINES = {{-0.55f, -0.2f, 0.9f}, {0f, -0.9f, 0.35f}, {0.55f, -0.45f, 0.7f}};
    private final ViewTreeObserver.OnPreDrawListener follow = () -> {
        follow();
        return true;
    };
    private View gear;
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

    static boolean danmakuOn() {
        return Danmaku.on();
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
            getViewTreeObserver().addOnPreDrawListener(follow);
            follow();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        try {
            getViewTreeObserver().removeOnPreDrawListener(follow);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        gear = null;
        super.onDetachedFromWindow();
    }

    /** Before each frame: shows and fades as the gear does, and draws danmaku's state when it changed elsewhere. */
    void follow() {
        try {
            boolean wanted = gear != null && gear.getVisibility() == VISIBLE && shown();
            int visibility = wanted ? VISIBLE : GONE;
            if (getVisibility() != visibility) setVisibility(visibility);
            if (wanted && getAlpha() != gear.getAlpha()) setAlpha(gear.getAlpha());
            boolean on = danmakuOn();
            if (on != drawnOn) {
                drawnOn = on;
                describe();
                invalidate();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            setVisibility(GONE);
        }
    }

    /** A tap: danmaku the other way, said in a short note. */
    void tap() {
        try {
            boolean on = !danmakuOn();
            Danmaku.turn(getContext(), on);
            follow();
            Toast.makeText(getContext().getApplicationContext(), on ? text("Danmaku on", "弾幕：オン") : text("Danmaku off", "弾幕：オフ"),
                    Toast.LENGTH_SHORT).show();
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
