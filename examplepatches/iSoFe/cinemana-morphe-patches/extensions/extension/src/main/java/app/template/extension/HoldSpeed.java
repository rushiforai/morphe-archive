package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

/**
 * Press and hold on the player to play faster, and let go to return to the previous speed.
 *
 * The player's speed methods have obfuscated names, so they are found by their shape:
 * a getter that returns an object built from two floats (speed, pitch) and a setter that takes it.
 */
@SuppressWarnings("unused")
public final class HoldSpeed {
    private static final int ACCENT = 0xFF9D7BFF;

    private static boolean holding = false;
    private static float savedSpeed = 1f;
    private static float savedPitch = 1f;
    private static Object heldPlayer;

    private static boolean resolved = false;
    private static boolean supported = false;
    private static Method getParams;
    private static Method setParams;
    private static Constructor<?> paramsConstructor;
    private static Field speedField;
    private static Field pitchField;

    private static WeakReference<Pill> pillRef = new WeakReference<Pill>(null);

    private HoldSpeed() {
    }

    /** Replaces CinemanaPlayerView.onLongPress. */
    public static void onLongPress(View view, MotionEvent event) {
        try {
            if (holding || !Preferences84.enabled(view.getContext(),Preferences84.Option.HOLD_ENABLED)) return;
            Object player = callNoArg(view, "getPlayer");
            if (player == null || !resolve(player)) return;

            Object params = getParams.invoke(player);
            savedSpeed = speedField.getFloat(params);
            savedPitch = pitchField != null ? pitchField.getFloat(params) : 1f;

            float holdSpeed=Preferences84.get(view.getContext(),Preferences84.Option.HOLD)/100f;
            setParams.invoke(player, paramsConstructor.newInstance(holdSpeed, savedPitch));
            heldPlayer = player;
            holding = true;

            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            showPill(view, holdSpeed);
        } catch (Throwable ignored) {
        }
    }

    /** Observes every touch of CinemanaPlayerView.onTouchEvent. */
    public static void onTouch(View view, MotionEvent event) {
        try {
            if (!holding) return;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP
                    || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_DOWN) {
                restore();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restore() {
        Object player = heldPlayer;
        holding = false;
        heldPlayer = null;
        try {
            if (player != null) {
                setParams.invoke(player, paramsConstructor.newInstance(savedSpeed, savedPitch));
            }
        } catch (Throwable ignored) {
        }
        hidePill();
    }

    // ---------------------------------------------------------------- finding the speed methods

    private static boolean resolve(Object player) {
        if (resolved) return supported;
        resolved = true;
        try {
            Method getter = null;
            Class<?> type = null;
            for (Class<?> c = player.getClass(); c != null && c != Object.class && getter == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getParameterTypes().length == 0 && isParamsType(m.getReturnType())) {
                        getter = m;
                        type = m.getReturnType();
                        break;
                    }
                }
            }
            if (getter == null) return false;

            Method setter = null;
            for (Class<?> c = player.getClass(); c != null && c != Object.class && setter == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 1 && p[0] == type && m.getReturnType() == void.class) {
                        setter = m;
                        break;
                    }
                }
            }
            if (setter == null) return false;

            Constructor<?> constructor = type.getDeclaredConstructor(float.class, float.class);
            constructor.setAccessible(true);

            // Tell the speed field from the pitch field by building an object with two known values.
            Object probe = constructor.newInstance(2.5f, 1.5f);
            Field speed = null;
            Field pitch = null;
            for (Field f : type.getDeclaredFields()) {
                if (f.getType() != float.class || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                float value = f.getFloat(probe);
                if (value == 2.5f) speed = f;
                else if (value == 1.5f) pitch = f;
            }
            if (speed == null) return false;

            getter.setAccessible(true);
            setter.setAccessible(true);
            getParams = getter;
            setParams = setter;
            paramsConstructor = constructor;
            speedField = speed;
            pitchField = pitch;
            supported = true;
        } catch (Throwable t) {
            supported = false;
        }
        return supported;
    }

    private static boolean isParamsType(Class<?> type) {
        if (type.isPrimitive()) return false;
        String name = type.getName();
        if (name.startsWith("android.") || name.startsWith("java.") || name.startsWith("kotlin.")) return false;
        try {
            type.getDeclaredConstructor(float.class, float.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object callNoArg(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Method method = c.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }

    // ---------------------------------------------------------------- HUD

    private static void showPill(View view, float speed) {
        if (!(view instanceof ViewGroup)) return;
        hidePill();
        ViewGroup parent = (ViewGroup) view;
        Pill pill = new Pill(view.getContext(), formatSpeed(speed) + "\u00D7");
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        params.topMargin = dp(view.getContext(), 28f);
        parent.addView(pill, params);
        pillRef = new WeakReference<Pill>(pill);
    }

    private static void hidePill() {
        Pill pill = pillRef.get();
        if (pill != null && pill.getParent() instanceof ViewGroup) {
            ((ViewGroup) pill.getParent()).removeView(pill);
        }
        pillRef = new WeakReference<Pill>(null);
    }

    private static String formatSpeed(float speed) {
        if (speed == (int) speed) return String.valueOf((int) speed);
        String text = String.format(Locale.US, "%.2f", speed);
        while (text.endsWith("0")) text = text.substring(0, text.length() - 1);
        if (text.endsWith(".")) text = text.substring(0, text.length() - 1);
        return text;
    }

    /** Glass pill with a fast forward icon and the speed, like the hold speed pill of the local player app. */
    private static final class Pill extends LinearLayout {
        Pill(Context context, String text) {
            super(context);
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            float density = context.getResources().getDisplayMetrics().density;
            setPadding(dp(context, 14f), dp(context, 7f), dp(context, 14f), dp(context, 7f));

            GradientDrawable background = new GradientDrawable();
            background.setColor(0xC715151C);
            background.setCornerRadius(dp(context, 18f));
            background.setStroke(Math.max(1, Math.round(0.75f * density)), 0x24FFFFFF);
            setBackground(background);
            setElevation(dp(context, 6f));

            addView(new ForwardIcon(context), new LinearLayout.LayoutParams(dp(context, 16f), dp(context, 16f)));

            TextView label = new TextView(context);
            label.setText(text);
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            labelParams.leftMargin = dp(context, 6f);
            addView(label, labelParams);
        }
    }

    private static final class ForwardIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ForwardIcon(Context context) {
            super(context);
            paint.setColor(Appearance85.playerAccent(ACCENT));
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float scale = Math.min(getWidth(), getHeight()) / 24f;
            canvas.save();
            canvas.scale(scale, scale);
            Path first = new Path();
            first.moveTo(3f, 6f);
            first.lineTo(12f, 12f);
            first.lineTo(3f, 18f);
            first.close();
            Path second = new Path();
            second.moveTo(12f, 6f);
            second.lineTo(21f, 12f);
            second.lineTo(12f, 18f);
            second.close();
            canvas.drawPath(first, paint);
            canvas.drawPath(second, paint);
            canvas.restore();
        }
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
