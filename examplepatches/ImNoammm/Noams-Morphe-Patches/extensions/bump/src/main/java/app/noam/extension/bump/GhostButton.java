package app.noam.extension.bump;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/**
 * Ghost mode as a button on the map, right under Bump's notifications bell. The map's top-right column is a list
 * of items (the profile picture and the bell are two of them, the third slot is empty); the patch makes this class
 * one of those items and puts it in the empty slot. It draws Bump's own bell button with Bump's ghost icon in
 * place of the bell: the bell's lit look while ghost mode is on, its quiet look while it's off. Around it goes the
 * gold edge and glow of the Noam's Patches row in Bump's settings. A tap turns ghost mode on; turning it off takes a
 * hold, so that a stray tap can't.
 *
 * Ours is told apart from the real bell by the color it hands the bell button: Bump's own with its lowest blue bit
 * flipped, which can't be seen.
 */
public final class GhostButton {
    private static final long MARK = 1L << 32;
    private static final Function0<Object> CLICK = () -> {
        clicked();
        return null;
    };

    private static Method bell;
    private static Method contentColor;
    private static Object state;
    private static Object strength;
    private static Object moment;
    // One for good: it remembers whose touch it's in.
    private static Object touches;
    private static Method getValue;
    private static Method setValue;
    private static long drawn;
    private static boolean marked;

    public GhostButton() {
    }

    /**
     * The patch puts "class method" pairs here: Bump's bell button(changed, color, composer, modifier, onClick, lit),
     * its content color(composer) and its mutableStateOf(value), and the class of Compose's step that hands touches to a
     * function as Android's own.
     */
    static String targets() {
        return "";
    }

    /** Called by the method the patch adds for the item interface: draw(modifier, composer, changed). */
    public void draw(Object modifier, Object composer, int changed) {
        try {
            setUp();
            // Read through Bump's state, so a tap redraws the item.
            boolean on = Boolean.TRUE.equals(getValue.invoke(state));
            long color = ((Long) contentColor.invoke(null, composer)) ^ MARK;
            drawn = color;
            marked = true;
            bell.invoke(null, 0, color, composer, modifier, CLICK, on);
        } catch (Throwable ignored) {
        }
    }

    private static void setUp() throws Exception {
        if (bell != null) return;
        String[] names = targets().split(" ");
        ClassLoader loader = GhostButton.class.getClassLoader();
        Method found = method(Class.forName(names[4], true, loader), names[5], 1);
        state = found.invoke(null, Ghost.hidden());
        strength = found.invoke(null, 1f);
        moment = found.invoke(null, 0L);
        getValue = state.getClass().getMethod("getValue");
        setValue = state.getClass().getMethod("setValue", Object.class);
        contentColor = method(Class.forName(names[2], true, loader), names[3], 1);
        touches = Class.forName(names[6], true, loader).getConstructor().newInstance();
        for (Field field : touches.getClass().getFields()) if (field.getType() == Function1.class) field.set(touches, TOUCHED);
        bell = method(Class.forName(names[0], true, loader), names[1], 6);
    }

    private static boolean isOn() {
        try {
            return Boolean.TRUE.equals(getValue.invoke(state));
        } catch (Throwable ignored) {
            return Ghost.hidden();
        }
    }

    private static Method method(Class<?> type, String name, int parameters) throws NoSuchMethodException {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameters) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    /**
     * Bump's click on the button. While ghost mode is on a finger doesn't get here (see touched), except as a second
     * finger beside one on the map; what else clicks is TalkBack and the like, and that turns ghost mode off too.
     */
    private static void clicked() {
        if (Ghost.hidden() && SystemClock.uptimeMillis() - lastTouch < 300) hint();
        else toggle();
    }

    private static void toggle() {
        Ghost.set(!Ghost.hidden());
        // The button fades into its gold, and comes back in its other look.
        if (fade != null) fade.cancel();
        // Bump draws the other look a frame after it's told, so the gold stays for a moment.
        fade = ValueAnimator.ofFloat(1f, 0f, 0f, 1f).setDuration(360);
        fade.addUpdateListener(animation -> {
            try {
                if (animation.getAnimatedFraction() >= 1 / 3f) setValue.invoke(state, Ghost.hidden());
                setValue.invoke(strength, animation.getAnimatedValue());
            } catch (Throwable ignored) {
            }
        });
        fade.start();
    }

    // The hold that turns ghost mode off. While it's on, our touch step takes every touch that starts on the button, so
    // neither Bump's click nor the map gets any of it; while it's off, Bump's own tap works as always.

    private static final float HOLD_SECONDS = 1;
    private static final Choreographer.FrameCallback FRAME = GhostButton::frame;
    private static int finger;
    private static boolean held;
    private static boolean hinting;
    private static long lastTouch;
    private static long lastHint;
    private static long lastFrame;
    /** How far the button is pressed in, 0 to 1. */
    private static float pressed;
    /** How much of the ring fills in a hold: what was still empty when the finger came down, so a hold is never shorter. */
    private static float share = 1;
    /** How full the ring is, 0 to 1. From there to 2 it closes again, after ghost mode went off. */
    private static float filled;

    /** A touch in the button's own coordinates. Taking the first event takes the rest of the touch. */
    private static final Function1<Object, Object> TOUCHED = event -> touched((MotionEvent) event);

    private static boolean touched(MotionEvent event) {
        // TalkBack's exploring finger and a mouse only hover here.
        if (event.getActionMasked() >= MotionEvent.ACTION_HOVER_MOVE) return false;
        lastTouch = SystemClock.uptimeMillis();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!Ghost.hidden()) return false;
                finger = event.getPointerId(0);
                held = true;
                share = filled > 1 ? 1 : 1 - filled;
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                animate();
                break;
            case MotionEvent.ACTION_MOVE:
                int index = event.findPointerIndex(finger);
                float middle = drawnSize / 2;
                // As far as the ring goes, for a finger that rolls while it holds.
                if (index < 0 || Math.hypot(event.getX(index) - middle, event.getY(index) - middle) > drawnSize * 0.75f) held = false;
                break;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex()) == finger) letGo();
                break;
            case MotionEvent.ACTION_UP:
                letGo();
                break;
            case MotionEvent.ACTION_CANCEL:
                held = false;
                break;
        }
        return true;
    }

    private static void letGo() {
        if (held && filled < 1 / 3f) hint();
        held = false;
    }

    /** Shows how to turn it off: the ring starts and falls back. */
    private static void hint() {
        hinting = true;
        animate();
        long now = SystemClock.uptimeMillis();
        if (now - lastHint < 2500) return;
        lastHint = now;
        Utils.toast("Hold to turn Ghost mode off");
    }

    private static void animate() {
        lastFrame = System.nanoTime();
        Choreographer.getInstance().removeFrameCallback(FRAME);
        Choreographer.getInstance().postFrameCallback(FRAME);
    }

    /** Runs by the clock and not as an Android animation, which would be over at once with animations turned off. */
    private static void frame(long now) {
        // A stall counts for a quarter second at most: a finger may have lifted meanwhile without us knowing yet.
        float seconds = Math.min(0.25f, Math.max(0, now - lastFrame) / 1e9f);
        lastFrame = now;
        if (Utils.resumedActivity() == null) held = false;
        pressed = held ? Math.min(1, pressed + seconds * 10) : Math.max(0, pressed - seconds * 6);
        if (filled > 1) {
            filled += seconds * 3;
            if (filled >= 2) filled = 0;
        } else if (held || hinting) {
            filled += seconds * share / HOLD_SECONDS;
            if (filled >= 0.2f) hinting = false;
            if (filled >= 1) {
                filled = Math.nextUp(1f);
                held = false;
                haptic(HapticFeedbackConstants.CONFIRM);
                toggle();
            }
        } else {
            filled = Math.max(0, filled - seconds * (0.8f + 2 * filled));
        }
        try {
            setValue.invoke(moment, now);
        } catch (Throwable ignored) {
        }
        if (held || hinting || filled > 0 || pressed > 0) Choreographer.getInstance().postFrameCallback(FRAME);
    }

    private static void haptic(int kind) {
        Activity activity = Utils.resumedActivity();
        if (activity != null) activity.getWindow().getDecorView().performHapticFeedback(kind);
    }

    // What the patch puts on our button only, inside the part that shrinks under a finger: what TalkBack reads, the
    // touch step and the gold, a "draw with content" step. Bump keeps what it drew, so that only runs again when the
    // button changes.

    public static Object dress(Object modifier) {
        return dress(modifier, SPOKEN, touches, GOLD);
    }

    /** Filled in by the patch: modifier.semantics(spoken).then(touches).drawWithContent(gold). */
    static Object dress(Object modifier, Object spoken, Object touches, Object gold) {
        return modifier;
    }

    /** Filled in by the patch, the key too: sets the text that TalkBack reads. */
    static void describe(Object receiver, Object key, Object texts) {
    }

    private static final Function1<Object, Object> SPOKEN = receiver -> {
        describe(receiver, null, Collections.singletonList(isOn() ? "Ghost mode is on. Turn it off" : "Ghost mode is off. Turn it on"));
        return null;
    };

    private static final Function1<Object, Object> GOLD = scope -> {
        drawGold(scope);
        return null;
    };
    private static final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static ValueAnimator fade;
    private static float drawnSize;

    /** The patch fills these three in too: the canvas and the size of Bump's draw scope, and drawing the button itself. */
    static Canvas canvas(Object scope) {
        return null;
    }

    static long size(Object scope) {
        return 0;
    }

    static void drawContent(Object scope) {
    }

    private static void drawGold(Object scope) {
        Canvas canvas = canvas(scope);
        float size = Float.intBitsToFloat((int) (size(scope) >> 32));
        float middle = size / 2;
        // Bump's round buttons are 48 dp.
        float dp = size / 48;
        float reach = middle + 9 * dp;
        if (size != drawnSize) {
            drawnSize = size;
            int gold = SettingsItem.GOLD & 0xFFFFFF;
            // Solid under the button, ending below the edge. Clear a little before the gradient ends: right at the end
            // some pixels came out solid gold.
            float end = reach + dp;
            glow.setShader(new RadialGradient(middle, middle, end, new int[] {SettingsItem.GOLD, 0xC0000000 | gold, 0x48000000 | gold, gold, gold},
                    new float[] {(middle - dp) / end, (middle - dp) / end, (middle + 4 * dp) / end, reach / end, 1}, Shader.TileMode.CLAMP));
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(1.5f * dp);
            edge.setShader(new LinearGradient(0, 0, size, size, new int[] {SettingsItem.GOLD_LIGHT, SettingsItem.GOLD, SettingsItem.GOLD_DARK,
                    SettingsItem.GOLD_LIGHT}, null, Shader.TileMode.CLAMP));
            track.setStyle(Paint.Style.STROKE);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(5 * dp);
            ring.setStrokeCap(Paint.Cap.ROUND);
            ring.setShader(new LinearGradient(0, 0, size, size, SettingsItem.GOLD, SettingsItem.GOLD_DARK, Shader.TileMode.CLAMP));
        }
        int alpha = 255;
        try {
            // Read through Bump's state, so a fade or a hold redraws the button.
            alpha = Math.round(255 * (Float) getValue.invoke(strength));
            getValue.invoke(moment);
        } catch (Throwable ignored) {
        }
        canvas.save();
        canvas.scale(1 - 0.1f * pressed, 1 - 0.1f * pressed, middle, middle);
        canvas.drawCircle(middle, middle, reach, glow);
        int saved = alpha == 255 ? canvas.save() : canvas.saveLayerAlpha(0, 0, size, size, alpha);
        drawContent(scope);
        canvas.restoreToCount(saved);
        canvas.drawCircle(middle, middle, middle - edge.getStrokeWidth() / 2, edge);
        canvas.restore();
        if (filled == 0) return;
        // The ring leaves the edge for where a fingertip doesn't cover it, just short of the bell.
        float open = filled > 1 ? 2 - filled : Math.min(1, filled * 8);
        float radius = middle + 8 * dp * open;
        // A white track with a thin shade around it, for light maps. (A blurred shadow stalled the first hold.)
        track.setStrokeWidth(6.5f * dp);
        track.setColor(Math.round(0x2A * open) << 24);
        canvas.drawCircle(middle, middle, radius, track);
        track.setStrokeWidth(5 * dp);
        track.setColor(Math.round(255 * open) << 24 | 0xFFFFFF);
        canvas.drawCircle(middle, middle, radius, track);
        ring.setAlpha(Math.round(255 * open));
        canvas.drawArc(middle - radius, middle - radius, middle + radius, middle + radius, -90, 360 * Math.min(1, filled), false, ring);
    }

    /** Whether the bell button with this color is ours: it gets no red badge. */
    public static boolean mine(long color) {
        return marked && color == drawn;
    }

    // The bell button's icon lambda: (lit, animated color, icon tint).

    private static Field colorField;
    private static Method colorValue;
    private static Field colorBits;

    private static boolean ours(Object lambda) {
        if (!marked || lambda == null) return false;
        try {
            if (colorField == null) {
                for (Field field : lambda.getClass().getDeclaredFields()) {
                    if (!field.getType().isPrimitive() && !Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        colorField = field;
                    }
                }
                colorValue = colorField.getType().getMethod("getValue");
            }
            Object color = colorValue.invoke(colorField.get(lambda));
            if (colorBits == null) {
                for (Field field : color.getClass().getDeclaredFields()) {
                    if (field.getType() == long.class && !Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        colorBits = field;
                    }
                }
            }
            return colorBits.getLong(color) == drawn;
        } catch (Throwable ignored) {
            marked = false;
            return false;
        }
    }

    /** The icon the bell button draws: Bump's ghost on our button, the bell on Bump's. */
    public static int icon(Object lambda, int bell) {
        if (!ours(lambda)) return bell;
        Context context = Utils.context();
        if (context == null) return bell;
        int id = context.getResources().getIdentifier(isOn() ? "ic_ghost_on" : "ic_ghost_off", "drawable", context.getPackageName());
        return id == 0 ? bell : id;
    }
}
