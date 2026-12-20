package app.template.extension;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

/**
 * Quality and subtitles buttons for the bottom row of the player.
 * They run the same action as the matching item of the player settings sheet,
 * found by its title (the app's class names are obfuscated).
 */
@SuppressWarnings("unused")
public final class PlayerSheets {
    private static final String CONTROLLER_CLASS = "CinemanaPlayerControllerView";
    private static final int MAX_ATTEMPTS = 30;
    private static final int QUALITY = 0;
    private static final int SUBTITLES = 1;

    private PlayerSheets() {
    }

    public static void attach(final Activity activity) {
        tryAttach(activity, 0);
        PlayerSettingsMenu.attach(activity);
    }

    private static void tryAttach(final Activity activity, final int attempt) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
        boolean quality = false;
        boolean subtitles = false;
        try {
            quality = wire(activity, "player_quality", QUALITY);
            subtitles = wire(activity, "player_subtitles", SUBTITLES);
        } catch (Throwable ignored) {
        }
        if (quality && subtitles) return;
        if (attempt < MAX_ATTEMPTS) {
            final java.lang.ref.WeakReference<Activity> pending = new java.lang.ref.WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).postDelayed(() -> tryAttach(pending.get(), attempt + 1), 250L);
        }
    }

    private static boolean wire(final Activity activity, String idName, final int kind) {
        int id = activity.getResources().getIdentifier(idName, "id", activity.getPackageName());
        View found = id == 0 ? null : activity.findViewById(id);
        if (!(found instanceof ImageView)) return false;
        ImageView button = (ImageView) found;
        button.setImageDrawable(kind == QUALITY ? new QualityIcon(Color.WHITE) : new SubtitlesIcon(Color.WHITE));
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(activity, v, kind);
            }
        });
        Appearance85.optional(button,kind==QUALITY?Preferences84.Option.SHOW_QUALITY:Preferences84.Option.SHOW_SUBTITLES);
        return true;
    }

    private static void open(Activity activity, View button, int kind) {
        try {
            View controller = findController(button);
            if (kind == QUALITY && controller != null && Appearance85.get(Preferences84.Option.MODERN_QUALITY)==1 && QualityMenu.show(activity, button, controller)) return;
            if (kind == SUBTITLES && controller != null && PlayerSettingsMenu.showSubtitles(activity, controller, button)) return;
            Object action = null;
            if (controller != null) {
                String title = titleOf(activity, kind);
                if (title != null) {
                    Object builder = callNoArg(controller, "getSettingsBottomSheetList");
                    action = findAction(builder, title);
                }
            }
            if (action == null) {
                toast(activity, kind);
                return;
            }
            try {
                callNoArg(controller, "D");
            } catch (Throwable ignored) {
            }
            Method invoke = action.getClass().getMethod("invoke");
            invoke.setAccessible(true);
            invoke.invoke(action);
        } catch (Throwable t) {
            toast(activity, kind);
        }
    }

    private static String titleOf(Activity activity, int kind) {
        String name = kind == QUALITY ? "video_quality" : "subtitles_txt";
        int id = activity.getResources().getIdentifier(name, "string", activity.getPackageName());
        return id == 0 ? null : activity.getString(id);
    }

    /** Finds the settings item with this title and returns its click action (an object with invoke()). */
    private static Object findAction(Object builder, String title) throws Exception {
        if (builder == null) return null;
        List<?> items = null;
        for (Class<?> c = builder.getClass(); c != null && c != Object.class && items == null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof List) {
                    items = (List<?>) value;
                    break;
                }
            }
        }
        if (items == null) return null;
        for (Object item : items) {
            if (item == null) continue;
            boolean match = false;
            Object callback = null;
            for (Class<?> c = item.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object v = f.get(item);
                    if (v == null) continue;
                    if (v instanceof String) {
                        if (title.equals(v)) match = true;
                    } else if (!(v instanceof Drawable) && !(v instanceof Boolean) && hasInvoke(v)) {
                        callback = v;
                    }
                }
            }
            if (match && callback != null) return callback;
        }
        return null;
    }

    private static boolean hasInvoke(Object o) {
        try {
            o.getClass().getMethod("invoke");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object callNoArg(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static View findController(View start) {
        View view = start;
        while (view != null) {
            if (CONTROLLER_CLASS.equals(view.getClass().getSimpleName())) return view;
            ViewParent parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static void toast(Activity activity, int kind) {
        try {
            boolean arabic = "ar".equals(activity.getResources().getConfiguration().getLocales().get(0).getLanguage());
            String text;
            if (kind == SUBTITLES) {
                text = arabic
                        ? "\u0644\u0627 \u062A\u0648\u062C\u062F \u062A\u0631\u062C\u0645\u0629 \u0644\u0647\u0630\u0627 \u0627\u0644\u0641\u064A\u062F\u064A\u0648"
                        : "No subtitles for this video";
            } else {
                text = arabic ? "\u063A\u064A\u0631 \u0645\u062A\u0648\u0641\u0631" : "Not available";
            }
            Toast.makeText(activity, text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private abstract static class Icon extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Icon(int color) {
            paint.setColor(color);
        }

        abstract void drawIcon(Canvas canvas);

        @Override
        public void draw(Canvas canvas) {
            float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - 12f * s, getBounds().exactCenterY() - 12f * s);
            canvas.scale(s, s);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.0f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            drawIcon(canvas);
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

    /** Captions icon: a rounded screen with two lines of text. */
    private static final class SubtitlesIcon extends Icon {
        SubtitlesIcon(int color) {
            super(color);
        }

        @Override
        void drawIcon(Canvas canvas) {
            canvas.drawRoundRect(new RectF(3f, 5f, 21f, 19f), 3f, 3f, paint);
            canvas.drawLine(6.5f, 11f, 10.5f, 11f, paint);
            canvas.drawLine(13f, 11f, 17.5f, 11f, paint);
            canvas.drawLine(6.5f, 15f, 12f, 15f, paint);
            canvas.drawLine(14.5f, 15f, 17.5f, 15f, paint);
        }
    }

    /** Quality icon: a rounded screen with the letters HD. */
    private static final class QualityIcon extends Icon {
        QualityIcon(int color) {
            super(color);
        }

        @Override
        void drawIcon(Canvas canvas) {
            canvas.drawRoundRect(new RectF(3f, 5f, 21f, 19f), 3f, 3f, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(8.5f);
            canvas.drawText("HD", 12f, 15.1f, paint);
        }
    }
}
