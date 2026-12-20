package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

/**
 * Speed button + ruler panel for the player, styled like the speed ruler of the local player app.
 * The player's speed methods have obfuscated names, so they are found by their shape
 * (a getter returning an object built from two floats, and a setter taking it).
 */
@SuppressWarnings("unused")
public final class SpeedPanel {
    private static final float[] SPEEDS = {0.5f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f};
    private static final int ACCENT = 0xFF9D7BFF;
    private static final int MAX_ATTEMPTS = 30;
    private static final String CONTROLLER_CLASS = "CinemanaPlayerControllerView";

    private static FrameLayout openScrim;
    private static ImageView openButton;
    private static float lastSpeed = 1f;

    private SpeedPanel() {
    }

    /** Called when the player screen resumes. Finds the speed button and wires it. */
    public static void attach(final Activity activity) {
        tryAttach(activity, 0);
    }

    private static void tryAttach(final Activity activity, final int attempt) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
        try {
            int id = activity.getResources().getIdentifier("player_speed", "id", activity.getPackageName());
            View found = id == 0 ? null : activity.findViewById(id);
            if (found instanceof ImageView) {
                final ImageView button = (ImageView) found;
                NativeAccent89.player(activity);
                button.setImageDrawable(new SpeedIcon(Color.WHITE));
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggle(activity, button);
                    }
                });
                Appearance85.optional(button,Preferences84.Option.SHOW_SPEED);
                return;
            }
        } catch (Exception ignored) {
        }
        if (attempt < MAX_ATTEMPTS) {
            final java.lang.ref.WeakReference<Activity> pending = new java.lang.ref.WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).postDelayed(() -> tryAttach(pending.get(), attempt + 1), 250L);
        }
    }

    private static boolean isOpen() {
        return openScrim != null && openScrim.isAttachedToWindow() && openScrim.getParent() != null;
    }

    private static void toggle(Activity activity, ImageView button) {
        try {
            if (isOpen() && openButton == button) {
                close();
            } else {
                close();
                open(activity, button);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void open(final Activity activity, final ImageView button) {
        final Object player = PlayerSpeed.playerOf(button);
        if (player == null || !PlayerSpeed.resolve(player)) {
            boolean arabic = "ar".equals(activity.getResources().getConfiguration().getLocales().get(0).getLanguage());
            Toast.makeText(activity, arabic
                    ? "\u0627\u0644\u062A\u062D\u0643\u0645 \u0628\u0627\u0644\u0633\u0631\u0639\u0629 \u063A\u064A\u0631 \u0645\u062A\u0648\u0641\u0631"
                    : "Speed control is not available", Toast.LENGTH_SHORT).show();
            return;
        }
        float current = PlayerSpeed.get(player);
        lastSpeed = current;

        final FrameLayout scrim = new FrameLayout(activity);
        scrim.setClickable(true);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close();
            }
        });

        Panel panel = new Panel(activity, current, new Panel.Listener() {
            @Override
            public void onSpeed(float speed) {
                lastSpeed = speed;
                PlayerSpeed.set(player, speed);
                tint(button, speed, true);
            }

            @Override
            public void onClose() {
                close();
            }
        });

        int width = dp(activity, 236f);
        int margin = dp(activity, 8f);
        View content = activity.findViewById(android.R.id.content);
        int[] b = new int[2];
        int[] c = new int[2];
        button.getLocationOnScreen(b);
        content.getLocationOnScreen(c);
        int centerX = b[0] - c[0] + button.getWidth() / 2;
        int left = Math.max(margin, Math.min(centerX - width / 2, content.getWidth() - width - margin));
        int bottom = content.getHeight() - (b[1] - c[1]) + margin;

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.LEFT);
        params.leftMargin = left;
        params.bottomMargin = Math.max(margin, bottom);
        scrim.addView(panel, params);

        scrim.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                if(openScrim == v) {
                    ImageView previous = openButton;
                    openScrim = null;
                    openButton = null;
                    if(previous != null && previous.isAttachedToWindow()) tint(previous, lastSpeed, false);
                }
            }
        });
        activity.addContentView(scrim, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        openScrim = scrim;
        openButton = button;
        tint(button, current, true);
    }

    private static void close() {
        FrameLayout scrim = openScrim;
        ImageView button = openButton;
        openScrim = null;
        openButton = null;
        if (scrim != null && scrim.getParent() instanceof ViewGroup) {
            ((ViewGroup) scrim.getParent()).removeView(scrim);
        }
        if (button != null) tint(button, lastSpeed, false);
    }

    private static void tint(ImageView button, float speed, boolean open) {
        boolean modified = Math.abs(speed - 1f) > 0.01f;
        button.setImageDrawable(new SpeedIcon(open || modified ? Appearance85.playerAccent(ACCENT) : Color.WHITE));
    }

    private static String formatSpeed(float speed) {
        if (speed == (int) speed) return String.valueOf((int) speed);
        String text = String.format(Locale.US, "%.2f", speed);
        while (text.endsWith("0")) text = text.substring(0, text.length() - 1);
        if (text.endsWith(".")) text = text.substring(0, text.length() - 1);
        return text;
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    // ---------------------------------------------------------------- finding the player speed methods

    private static final class PlayerSpeed {
        private static boolean resolved = false;
        private static boolean supported = false;
        private static Method getter;
        private static Method setter;
        private static Constructor<?> constructor;
        private static Field speedField;
        private static Field pitchField;

        static Object playerOf(View from) {
            View view = from;
            while (view != null) {
                if (CONTROLLER_CLASS.equals(view.getClass().getSimpleName())) {
                    try {
                        return callNoArg(view, "getPlayer");
                    } catch (Throwable t) {
                        return null;
                    }
                }
                ViewParent parent = view.getParent();
                view = parent instanceof View ? (View) parent : null;
            }
            return null;
        }

        static boolean resolve(Object player) {
            if (resolved) return supported;
            resolved = true;
            try {
                Method foundGetter = null;
                Class<?> type = null;
                for (Class<?> c = player.getClass(); c != null && c != Object.class && foundGetter == null; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if (m.getParameterTypes().length == 0 && isParamsType(m.getReturnType())) {
                            foundGetter = m;
                            type = m.getReturnType();
                            break;
                        }
                    }
                }
                if (foundGetter == null) return false;

                Method foundSetter = null;
                for (Class<?> c = player.getClass(); c != null && c != Object.class && foundSetter == null; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 1 && p[0] == type && m.getReturnType() == void.class) {
                            foundSetter = m;
                            break;
                        }
                    }
                }
                if (foundSetter == null) return false;

                Constructor<?> ctor = type.getDeclaredConstructor(float.class, float.class);
                ctor.setAccessible(true);
                Object probe = ctor.newInstance(2.5f, 1.5f);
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

                foundGetter.setAccessible(true);
                foundSetter.setAccessible(true);
                getter = foundGetter;
                setter = foundSetter;
                constructor = ctor;
                speedField = speed;
                pitchField = pitch;
                supported = true;
            } catch (Throwable t) {
                supported = false;
            }
            return supported;
        }

        static float get(Object player) {
            try {
                return speedField.getFloat(getter.invoke(player));
            } catch (Throwable t) {
                return 1f;
            }
        }

        static void set(Object player, float speed) {
            try {
                Object params = getter.invoke(player);
                float pitch = pitchField != null ? pitchField.getFloat(params) : 1f;
                setter.invoke(player, constructor.newInstance(speed, pitch));
            } catch (Throwable ignored) {
            }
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
    }

    // ---------------------------------------------------------------- the panel

    private static final class Panel extends LinearLayout {
        interface Listener {
            void onSpeed(float speed);

            void onClose();
        }

        private final TextView speedText;
        private final Ruler ruler;

        Panel(Context context, float initialSpeed, final Listener listener) {
            super(context);
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            setOrientation(VERTICAL);
            setClickable(true);
            float density = context.getResources().getDisplayMetrics().density;
            setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 6f));

            GradientDrawable background = new GradientDrawable();
            background.setColor(0xE613131C);
            background.setCornerRadius(dp(context, Appearance85.radius(12f)));
            background.setStroke(Math.max(1, Math.round(0.75f * density)), 0x24FFFFFF);
            setBackground(background);
            setElevation(dp(context, 8f));

            LinearLayout header = new LinearLayout(context);
            header.setOrientation(HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            ImageView icon = new ImageView(context);
            icon.setImageDrawable(new SpeedIcon(Appearance85.playerAccent(ACCENT)));
            header.addView(icon, new LinearLayout.LayoutParams(dp(context, 14f), dp(context, 14f)));

            speedText = new TextView(context);
            speedText.setTextColor(Appearance85.playerAccent(ACCENT));
            speedText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            speedText.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textParams.leftMargin = dp(context, 5f);
            header.addView(speedText, textParams);

            ImageView close = new ImageView(context);
            close.setPadding(dp(context, 7f), dp(context, 7f), dp(context, 7f), dp(context, 7f));
            close.setImageDrawable(new CloseIcon());
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onClose();
                }
            });
            header.addView(close, new LinearLayout.LayoutParams(dp(context, 28f), dp(context, 28f)));

            addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            ruler = new Ruler(context, initialSpeed, new Ruler.Listener() {
                @Override
                public void onSpeed(float speed) {
                    setSpeed(speed);
                    listener.onSpeed(speed);
                }
            });
            LinearLayout.LayoutParams rulerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 38f));
            rulerParams.topMargin = dp(context, 2f);
            addView(ruler, rulerParams);

            setSpeed(initialSpeed);
        }

        void setSpeed(float speed) {
            speedText.setText(formatSpeed(speed) + "\u00D7");
            ruler.setSpeed(speed);
        }
    }

    private static final class Ruler extends View {
        interface Listener {
            void onSpeed(float speed);
        }

        private final Listener listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private float currentSpeed;
        private boolean dragging = false;
        private float dragFraction = 0f;

        Ruler(Context context, float initialSpeed, Listener listener) {
            super(context);
            this.listener = listener;
            this.currentSpeed = initialSpeed;
            this.density = context.getResources().getDisplayMetrics().density;
            paint.setStrokeCap(Paint.Cap.ROUND);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 10f, context.getResources().getDisplayMetrics()));
        }

        void setSpeed(float speed) {
            currentSpeed = speed;
            invalidate();
        }

        private int activeIndex() {
            int best = 0;
            for (int i = 1; i < SPEEDS.length; i++) {
                if (Math.abs(SPEEDS[i] - currentSpeed) < Math.abs(SPEEDS[best] - currentSpeed)) best = i;
            }
            return best;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = density;
            float padX = 10f * d;
            float usable = Math.max(1f, getWidth() - padX * 2f);
            int segments = SPEEDS.length - 1;
            int active = activeIndex();
            float fraction = dragging ? dragFraction : active / (float) segments;
            float activeX = padX + usable * fraction;
            float baseY = 24f * d - 4f * d;
            float trackH = 2.5f * d;
            final int accent=Appearance85.playerAccent(ACCENT);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x24FFFFFF);
            canvas.drawRoundRect(padX, baseY - trackH / 2f, padX + usable, baseY + trackH / 2f, trackH / 2f, trackH / 2f, paint);
            paint.setColor(Theme87.withAlpha(accent,0xC7000000));
            canvas.drawRoundRect(padX, baseY - trackH / 2f, Math.max(padX, activeX), baseY + trackH / 2f, trackH / 2f, trackH / 2f, paint);

            int minorPerSegment = 3;
            int totalSteps = segments * minorPerSegment;
            paint.setStyle(Paint.Style.STROKE);
            for (int s = 0; s <= totalSteps; s++) {
                float x = padX + usable * (s / (float) totalSteps);
                boolean major = s % minorPerSegment == 0;
                float tickH = (major ? 10f : 5f) * d;
                boolean passed = x <= activeX + 1f;
                int color;
                if (major && passed) color = 0xEBFFFFFF;
                else if (major) color = 0x7AFFFFFF;
                else if (passed) color = Theme87.withAlpha(accent,0xA6000000);
                else color = 0x38FFFFFF;
                paint.setColor(color);
                paint.setStrokeWidth((major ? 1.5f : 0.9f) * d);
                canvas.drawLine(x, baseY - tickH, x, baseY, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Theme87.withAlpha(accent,0x47000000));
            canvas.drawCircle(activeX, baseY - 7f * d, 7f * d, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(accent);
            paint.setStrokeWidth(2.4f * d);
            canvas.drawLine(activeX, baseY - 15f * d, activeX, baseY + 1.5f * d, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(activeX, baseY - 15f * d, 2.6f * d, paint);

            float labelY = 24f * d + 10f * d;
            for (int i = 0; i < SPEEDS.length; i++) {
                float x = padX + usable * (i / (float) segments);
                boolean selected = i == active;
                text.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                text.setColor(selected ? accent : 0x94FFFFFF);
                canvas.drawText(formatSpeed(SPEEDS[i]), x, labelY, text);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    dragging = true;
                    applyFromX(event.getX());
                    return true;
                case MotionEvent.ACTION_MOVE:
                    applyFromX(event.getX());
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    invalidate();
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }

        private void applyFromX(float x) {
            float padX = 10f * density;
            float usable = Math.max(1f, getWidth() - padX * 2f);
            float fraction = Math.max(0f, Math.min(1f, (x - padX) / usable));
            dragFraction = fraction;
            int index = Math.max(0, Math.min(SPEEDS.length - 1, Math.round(fraction * (SPEEDS.length - 1))));
            float chosen = SPEEDS[index];
            if (Math.abs(chosen - currentSpeed) > 0.005f) {
                currentSpeed = chosen;
                listener.onSpeed(chosen);
            }
            invalidate();
        }
    }

    // ---------------------------------------------------------------- icons drawn in code

    private static final class SpeedIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SpeedIcon(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - 12f * s, getBounds().exactCenterY() - 12f * s);
            canvas.scale(s, s);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.2f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawArc(new RectF(3f, 4f, 21f, 22f), 150f, 240f, false, paint);
            double angle = Math.toRadians(-52.0);
            canvas.drawLine(12f, 13f, 12f + (float) Math.cos(angle) * 6.5f, 13f + (float) Math.sin(angle) * 6.5f, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(12f, 13f, 1.8f, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final class CloseIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CloseIcon() {
            paint.setColor(0xB8FFFFFF);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - 12f * s, getBounds().exactCenterY() - 12f * s);
            canvas.scale(s, s);
            paint.setStrokeWidth(2.4f);
            canvas.drawLine(5f, 5f, 19f, 19f, paint);
            canvas.drawLine(19f, 5f, 5f, 19f, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
