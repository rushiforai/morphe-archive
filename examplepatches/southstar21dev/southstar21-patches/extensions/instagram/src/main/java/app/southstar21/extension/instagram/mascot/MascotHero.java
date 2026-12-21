package app.southstar21.extension.instagram.mascot;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.southstar21.extension.instagram.preview.Changes;
import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Mascot's header: the real mascot, large, on a soft pink glow, as it looks now. It acts out each
 * change: a hop for a new look, a heart when likes are switched on, a jog for running, a nap, a
 * yawn. Its eyes follow a finger on the header while that's on, and a tap pets it.
 */
@SuppressLint("ViewConstructor")
final class MascotHero extends FrameLayout implements Changes {
    private static final int PINK = 0xFFFF8FB1;
    /** How big it stands in the header: three times its size on screen, so changes show. */
    private static final float SCALE = 3f;
    /** Where the middle of its body sits, in dp from the header's top: the glow's middle. */
    private static final float MIDDLE = 156f;

    /** The ground under its feet, in dp, for its body size in dp: its middle on the glow's. */
    static float ground(float sizeDp) {
        return MIDDLE + sizeDp * 0.5f;
    }

    private final Glow glow;
    private final MascotView mascot;
    private final float density;

    /** The glow, the ground under its feet and the capsule saying what changed. */
    private static final class Glow extends Hero {
        Glow(Activity activity) {
            super(activity, MascotPatch.SETTINGS);
        }

        @Override
        protected void update(Setting setting) {
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, size = MascotPatch.SIZE.get() * SCALE, ground = ground(size);
            glow(c, cx, MIDDLE, 150f, PINK, 1f);
            // A soft shadow on the ground under it, as wide as it is.
            float r = size * 0.75f;
            paint.setShader(new RadialGradient(cx, ground, r, dark ? 0x66000000 : 0x2E000000, 0x00000000, Shader.TileMode.CLAMP));
            paint.setColor(0xFF000000);
            c.save();
            c.scale(1f, 0.2f, cx, ground);
            c.drawCircle(cx, ground, r, paint);
            c.restore();
            paint.setShader(null);
        }
    }

    private MascotHero(Activity activity) {
        super(activity);
        density = activity.getResources().getDisplayMetrics().density;
        glow = new Glow(activity);
        addView(glow, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mascot = new MascotView(activity);
        float size = MascotPatch.SIZE.get() * SCALE * density;
        mascot.setBodySize(size);
        look();
        // Its feet on the glow's ground line.
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        lp.topMargin = topFor(size);
        addView(mascot, lp);
        if (!MascotPatch.SETTINGS.enabled.get()) {
            Body body = mascot.body();
            if (body != null) body.sleep();
        }
    }

    static View create(Activity activity) {
        return new MascotHero(activity);
    }

    /** The view's top for a body {@code sizePx} big: its feet (at the view's foot) on the ground line. */
    private int topFor(float sizePx) {
        // It may start above the header: the room over its head is for hats and hearts.
        return Math.round(ground(sizePx / density) * density - 2.2f * sizePx);
    }

    private void look() {
        Body body = mascot.body();
        if (body == null) return;
        body.setLook(MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(), MascotPatch.secretToday());
        body.setBounce(MascotPatch.BOUNCE.get() / 100f);
        body.setChattiness(MascotPatch.CHATTINESS.get() / 100f);
    }

    @Override
    public void changed(Setting s) {
        glow.changed(s);
        Body body = mascot.body();
        if (body == null) return;
        if (s == MascotPatch.SETTINGS.enabled) {
            if (MascotPatch.SETTINGS.enabled.get()) {
                body.wake();
                body.hop(0.35f);
            } else {
                body.sleep();
            }
        } else if (s == MascotPatch.SIZE) {
            float size = MascotPatch.SIZE.get() * SCALE * density;
            mascot.setBodySize(size);
            LayoutParams lp = (LayoutParams) mascot.getLayoutParams();
            lp.topMargin = topFor(size);
            mascot.setLayoutParams(lp);
            glow.invalidate();
            body.hop(0.3f);
        } else if (s == MascotPatch.CHARACTER || s == MascotPatch.HUE || s == MascotPatch.WEAR
                || s == MascotPatch.BOUNCE || s == MascotPatch.CHATTINESS) {
            look();
            body.express(Mascot.Expression.HAPPY, 1200);
            body.hop(0.32f);
        } else if (s == MascotPatch.REACTS_TO_LIKES) {
            if (MascotPatch.REACTS_TO_LIKES.get()) body.love(true);
        } else if (s == MascotPatch.RUNS_WHILE_SCROLLING) {
            if (MascotPatch.RUNS_WHILE_SCROLLING.get()) {
                body.run(0.85f, 1);
                postDelayed(() -> {
                    Body b = mascot.body();
                    if (b != null) b.run(0f, 1);
                    mascot.wakeFrames();
                }, 1400);
            }
        } else if (s == MascotPatch.NAP_AFTER) {
            body.sleep();
            postDelayed(() -> {
                Body b = mascot.body();
                if (b != null) b.wake();
                mascot.wakeFrames();
            }, 1600);
        } else if (s == MascotPatch.REELS_YAWN || s == MascotPatch.REELS_MINUTES || s == MascotPatch.IN_REELS) {
            body.yawn();
        } else if (s == MascotPatch.FOLLOWS_FINGER) {
            body.express(Mascot.Expression.HAPPY, 900);
            if (MascotPatch.FOLLOWS_FINGER.get()) body.lookAt(0.8f, -0.4f);
            postDelayed(() -> {
                Body b = mascot.body();
                if (b != null) b.lookAt(Float.NaN, Float.NaN);
                mascot.wakeFrames();
            }, 1200);
        } else {
            body.express(Mascot.Expression.HAPPY, 1000);
            body.hop(0.25f);
        }
        mascot.wakeFrames();
    }

    // Its eyes follow a finger on the header, while that's on.
    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        Body body = mascot.body();
        if (body == null || !MascotPatch.FOLLOWS_FINGER.get()) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE: {
                float cx = mascot.getX() + mascot.getWidth() / 2f;
                float cy = mascot.getY() + mascot.getHeight() * 0.55f;
                body.lookAt(clamp((e.getX() - cx) / (getWidth() * 0.5f)), clamp((e.getY() - cy) / (getHeight() * 0.5f)));
                mascot.wakeFrames();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                body.lookAt(Float.NaN, Float.NaN);
                mascot.wakeFrames();
                return true;
            default:
                return true;
        }
    }

    private static float clamp(float v) {
        return Math.max(-1f, Math.min(1f, v));
    }
}
