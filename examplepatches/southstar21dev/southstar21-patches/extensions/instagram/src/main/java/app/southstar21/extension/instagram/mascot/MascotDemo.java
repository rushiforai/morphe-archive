package app.southstar21.extension.instagram.mascot;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.function.Consumer;

import app.southstar21.extension.instagram.preview.Demo;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * A "?" sheet's demo for a mascot option: the real mascot on its stage, acting the option out.
 * A finger it watches, a like it catches, a scroll it runs along with, its homes, sizes, bounce
 * and looks in turn. A switch is shown off or on as the sheet picks it.
 */
@SuppressLint("ViewConstructor")
final class MascotDemo extends FrameLayout implements Demo {
    private final Setting setting;
    private final MascotStage stage;
    private final Marks marks;
    private final float u;
    private boolean on = true;
    private long start = SystemClock.uptimeMillis();
    private Consumer<Boolean> onToggled;
    /** The last step acted, so each act runs once per loop. */
    private int acted = -1;

    private MascotDemo(Activity activity, Setting setting) {
        super(activity);
        this.setting = setting;
        u = activity.getResources().getDisplayMetrics().density;
        Fluid.Palette p = Fluid.Palette.of(activity);
        stage = new MascotStage(activity, p);
        boolean reels = setting == MascotPatch.IN_REELS || setting == MascotPatch.REELS_YAWN;
        stage.setBackdrop(reels ? MascotStage.REELS : p.dark ? MascotStage.DARK : MascotStage.FEED);
        stage.setChip(null);
        stage.setCorner(0);
        addView(stage, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        marks = new Marks(activity);
        addView(marks, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        look(MascotPatch.SIZE.get(), MascotPatch.home(), MascotPatch.character(), MascotPatch.HUE.get(),
                MascotPatch.wear(), MascotPatch.BOUNCE.get() / 100f, true);
    }

    /** A demo for {@code setting}, or null for one that's said best in words. */
    static View create(Activity activity, Setting setting) {
        if (setting == MascotPatch.FOLLOWS_FINGER || setting == MascotPatch.REACTS_TO_LIKES
                || setting == MascotPatch.RUNS_WHILE_SCROLLING || setting == MascotPatch.IN_REELS
                || setting == MascotPatch.REELS_YAWN || setting == MascotPatch.HOME
                || setting == MascotPatch.SIZE || setting == MascotPatch.BOUNCE
                || setting == MascotPatch.CHARACTER || setting == MascotPatch.HUE || setting == MascotPatch.WEAR) {
            return new MascotDemo(activity, setting);
        }
        return null;
    }

    private void look(int sizeDp, Mascot.Home home, Mascot.Character character, int hue, Mascot.Wear wear,
                      float bounce, boolean inReels) {
        stage.setLook(character, hue, wear, sizeDp, bounce, MascotPatch.CHATTINESS.get() / 100f, inReels,
                on && setting == MascotPatch.FOLLOWS_FINGER, home, true);
    }

    @Override
    public void force(BooleanSetting s, boolean on) {
        this.on = on;
        start = SystemClock.uptimeMillis();
        acted = -1;
        Body body = stage.mascot.body();
        if (body != null) {
            body.lookAt(Float.NaN, Float.NaN);
            body.run(0f, 1);
        }
        if (setting == MascotPatch.IN_REELS) {
            look(MascotPatch.SIZE.get(), MascotPatch.home(), MascotPatch.character(), MascotPatch.HUE.get(),
                    MascotPatch.wear(), MascotPatch.BOUNCE.get() / 100f, on);
        }
        stage.mascot.wakeFrames();
        marks.invalidate();
    }

    @Override
    public void setOnToggled(Consumer<Boolean> listener) {
        onToggled = listener;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        return setting instanceof BooleanSetting;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!(setting instanceof BooleanSetting)) return false;
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            force((BooleanSetting) setting, !on);
            if (onToggled != null) onToggled.accept(on);
        }
        return true;
    }

    private long clock() {
        return SystemClock.uptimeMillis() - start;
    }

    /** Runs the act: once a frame while it's shown, moving the mascot and drawing the marks over it. */
    private final class Marks extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path heart = new Path();

        Marks(Activity activity) {
            super(activity);
            setWillNotDraw(false);
        }

        @Override
        protected void onDraw(Canvas c) {
            Body body = stage.mascot.body();
            float w = getWidth(), h = getHeight();
            boolean moving = ValueAnimator.areAnimatorsEnabled();
            long t = clock();
            if (body != null && moving) act(c, body, t, w, h);
            if (isShown() && moving) postInvalidateOnAnimation();
        }

        private void act(Canvas c, Body body, long t, float w, float h) {
            if (setting == MascotPatch.FOLLOWS_FINGER) {
                // A finger wanders over the stage; the eyes follow it while the option is on.
                double a = t / 900.0;
                float fx = w * (0.5f + 0.34f * (float) Math.cos(a)), fy = h * (0.42f + 0.2f * (float) Math.sin(a * 1.7));
                finger(c, fx, fy);
                if (on) {
                    float cx = stage.mascot.getX() + stage.mascot.getPivotX();
                    float cy = stage.mascot.getY() + stage.mascot.getPivotY() - 20 * u;
                    body.lookAt(clamp((fx - cx) / (w * 0.5f)), clamp((fy - cy) / (h * 0.5f)));
                    stage.mascot.wakeFrames();
                }
            } else if (setting == MascotPatch.REACTS_TO_LIKES) {
                // A double tap on the post, its heart, and the mascot catching one.
                long l = t % 3200;
                float cx = w * 0.5f, cy = h * 0.34f;
                if (l > 500 && l < 1300) {
                    float f = (l - 500) / 800f;
                    drawHeart(c, cx, cy, 34 * u * (0.6f + 0.6f * Math.min(1f, f * 3f)), 1f - Math.max(0f, f - 0.6f) / 0.4f);
                }
                if (l > 380 && l < 520) finger(c, cx, cy);
                int step = (int) (t / 3200);
                if (on && l > 700 && acted != step) {
                    acted = step;
                    body.love(true);
                    stage.mascot.wakeFrames();
                }
            } else if (setting == MascotPatch.RUNS_WHILE_SCROLLING) {
                // The feed scrolls (lines run up the stage); it jogs along while that's on.
                long l = t % 3600;
                boolean scrolling = l > 500 && l < 2600;
                if (scrolling) {
                    paint.setColor(0x33FFFFFF);
                    paint.setStrokeWidth(3 * u);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    for (int i = 0; i < 4; i++) {
                        float y = h - ((l - 500) * 0.25f * u + i * h / 4f) % h;
                        c.drawLine(w * 0.12f, y, w * 0.12f, y - 26 * u, paint);
                        c.drawLine(w * 0.88f, y - 40 * u, w * 0.88f, y - 66 * u, paint);
                    }
                    finger(c, w * 0.5f, h * 0.7f - (l - 500) % 700 * 0.12f * u);
                }
                body.run(on && scrolling ? 0.8f : 0f, 1);
                stage.mascot.wakeFrames();
            } else if (setting == MascotPatch.REELS_YAWN) {
                long l = t % 4200;
                int step = (int) (t / 4200);
                if (on && l > 900 && acted != step) {
                    acted = step;
                    body.yawn();
                    stage.mascot.wakeFrames();
                }
            } else if (setting == MascotPatch.HOME) {
                int i = (int) (t / 2600) % Mascot.Home.values().length;
                if (acted != i) {
                    acted = i;
                    Mascot.Home home = Mascot.Home.values()[i];
                    look(MascotPatch.SIZE.get(), home, MascotPatch.character(), MascotPatch.HUE.get(),
                            MascotPatch.wear(), MascotPatch.BOUNCE.get() / 100f, true);
                    stage.setChip(home.title);
                }
            } else if (setting == MascotPatch.SIZE) {
                // Small to big and back.
                float f = (float) (0.5 - 0.5 * Math.cos(t / 1400.0));
                int size = Math.round(MascotPatch.SIZE.min + (MascotPatch.SIZE.max - MascotPatch.SIZE.min) * f);
                if (size != acted) {
                    acted = size;
                    look(size, MascotPatch.home(), MascotPatch.character(), MascotPatch.HUE.get(),
                            MascotPatch.wear(), MascotPatch.BOUNCE.get() / 100f, true);
                    stage.setChip(size + " dp");
                }
            } else if (setting == MascotPatch.BOUNCE) {
                // A hop a second, each springier than the last.
                int step = (int) (t / 1100);
                if (step != acted) {
                    acted = step;
                    int bounce = (step % 5) * 25;
                    look(MascotPatch.SIZE.get(), MascotPatch.home(), MascotPatch.character(), MascotPatch.HUE.get(),
                            MascotPatch.wear(), bounce / 100f, true);
                    body.hop(0.35f);
                    stage.mascot.wakeFrames();
                    stage.setChip("Bounce " + bounce + "%");
                }
            } else if (setting == MascotPatch.CHARACTER || setting == MascotPatch.HUE || setting == MascotPatch.WEAR) {
                // Each choice in turn.
                int step = (int) (t / 1600);
                if (step != acted) {
                    acted = step;
                    Mascot.Character character = MascotPatch.character();
                    int hue = MascotPatch.HUE.get();
                    Mascot.Wear wear = MascotPatch.wear();
                    String name;
                    if (setting == MascotPatch.CHARACTER) {
                        character = Mascot.Character.values()[step % Mascot.Character.values().length];
                        name = character.title;
                    } else if (setting == MascotPatch.HUE) {
                        hue = step % Mascot.HUES.length;
                        name = Mascot.HUES[hue];
                    } else {
                        wear = Mascot.Wear.values()[step % Mascot.Wear.values().length];
                        name = wear.title;
                    }
                    look(MascotPatch.SIZE.get(), MascotPatch.home(), character, hue, wear,
                            MascotPatch.BOUNCE.get() / 100f, true);
                    body.hop(0.2f);
                    stage.mascot.wakeFrames();
                    stage.setChip(name);
                }
            }
        }

        private void finger(Canvas c, float x, float y) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x99FFFFFF);
            c.drawCircle(x, y, 17 * u, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f * u);
            paint.setColor(0x1F000000);
            c.drawCircle(x, y, 17 * u, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawHeart(Canvas c, float cx, float cy, float size, float alpha) {
            if (alpha <= 0f) return;
            heart.reset();
            float s = size / 2f;
            heart.moveTo(cx, cy + s * 0.9f);
            heart.cubicTo(cx - s * 1.6f, cy - s * 0.2f, cx - s * 0.6f, cy - s * 1.3f, cx, cy - s * 0.45f);
            heart.cubicTo(cx + s * 0.6f, cy - s * 1.3f, cx + s * 1.6f, cy - s * 0.2f, cx, cy + s * 0.9f);
            heart.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFFFFFFF);
            paint.setAlpha(Math.round(255 * Math.max(0f, Math.min(1f, alpha))));
            c.drawPath(heart, paint);
            paint.setAlpha(255);
        }
    }

    private static float clamp(float v) {
        return Math.max(-1f, Math.min(1f, v));
    }
}
