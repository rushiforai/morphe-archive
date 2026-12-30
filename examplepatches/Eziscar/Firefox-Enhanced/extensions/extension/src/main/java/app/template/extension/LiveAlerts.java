package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;

/** Turns Firefox's ongoing notifications into Android Live Updates. */
public final class LiveAlerts {
    /** The notification channel of Firefox's downloads. */
    private static final String DOWNLOADS = "mozac.feature.downloads.generic";
    private static final String OPEN = "app.template.OPEN_DOWNLOADS";
    private static final int ACCENT = 0xFFFF6A00;

    /** Called instead of Notification.Builder.build(). */
    public static Notification build(Notification.Builder builder) {
        Notification made = builder.build();
        if (Build.VERSION.SDK_INT < 36) return made;
        try {
            Bundle extras = made.extras;
            boolean ongoing = (made.flags & Notification.FLAG_ONGOING_EVENT) != 0;
            boolean summary = (made.flags & Notification.FLAG_GROUP_SUMMARY) != 0;
            // Android already shows music and video in its own player, and won't promote it.
            boolean media = String.valueOf(extras.getString(Notification.EXTRA_TEMPLATE)).contains("Media");
            if (!ongoing || summary || media) return made;

            CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
            if (title == null || title.length() == 0) {
                title = extras.getCharSequence(Notification.EXTRA_TEXT);
                if (title == null) return made;
                builder.setContentTitle(title);
            }

            boolean download = DOWNLOADS.equals(made.getChannelId());
            CharSequence size = extras.getCharSequence(Notification.EXTRA_TEXT);
            if (download) {
                // A plain arrow, with no colored circle or large picture.
                builder.setSmallIcon(Icon.createWithBitmap(arrow()));
                builder.setLargeIcon((Icon) null);
                if (Notification.CATEGORY_PROGRESS.equals(made.category)) openOnTap(builder);
            }

            String chip = null;
            int max = extras.getInt(Notification.EXTRA_PROGRESS_MAX);
            boolean unknown = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE);
            if (max > 0 || unknown) {
                // A download: show the progress bar and the percentage.
                Class<?> kind = Class.forName("android.app.Notification$ProgressStyle");
                Object style = kind.getConstructor().newInstance();
                if (unknown) {
                    kind.getMethod("setProgressIndeterminate", boolean.class).invoke(style, true);
                } else {
                    int percent = (int) (extras.getInt(Notification.EXTRA_PROGRESS) * 100L / max);
                    percent = Math.max(0, Math.min(100, percent));
                    kind.getMethod("setProgress", int.class).invoke(style, percent);
                    chip = percent + "%";
                }
                if (download) {
                    decorate(kind, style);
                    String left = "";
                    if (!unknown) {
                        int percent = (int) (extras.getInt(Notification.EXTRA_PROGRESS) * 100L / max);
                        left = remaining(title.toString(), Math.max(0, Math.min(100, percent)));
                    }
                    if (Notification.CATEGORY_PROGRESS.equals(made.category)) {
                        // The dots move on each progress update.
                        int dots = (int) (SystemClock.uptimeMillis() / 400 % 3) + 1;
                        builder.setContentTitle(bold("Downloading" + "...".substring(0, dots)));
                        builder.setContentText(title);
                        String shown = chip == null ? "" : chip + " · ";
                        shown += size == null ? left.replace(" · ", "") : size + left;
                        builder.setSubText(shown);
                    }
                }
                builder.setStyle((Notification.Style) style);
            } else if (made.visibility == Notification.VISIBILITY_SECRET) {
                chip = "Private";
            } else if (Notification.CATEGORY_CALL.equals(made.category)) {
                chip = "Live";
            }

            Bundle ask = new Bundle();
            ask.putBoolean("android.requestPromotedOngoing", true);
            builder.addExtras(ask);
            builder.setColorized(false);
            if (chip != null) {
                try {
                    Notification.Builder.class.getMethod("setShortCriticalText", String.class)
                            .invoke(builder, chip);
                } catch (NoSuchMethodException ignored) {
                    // The chip then shows only the icon.
                }
            }
            return builder.build();
        } catch (Exception e) {
            Log.w("FirefoxMods", "Could not make a live alert", e);
            return made;
        }
    }

    private static CharSequence bold(String text) {
        SpannableString made = new SpannableString(text);
        made.setSpan(new StyleSpan(Typeface.BOLD), 0, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return made;
    }

    /** A compact download arrow. */
    private static Bitmap arrow() {
        Bitmap made = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(made);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(11);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path path = new Path();
        path.moveTo(48, 16);
        path.lineTo(48, 78);
        path.moveTo(22, 52);
        path.lineTo(48, 78);
        path.lineTo(74, 52);
        canvas.drawPath(path, paint);
        return made;
    }

    /** Per file: {when we first saw it, percent then, last update}. */
    private static final HashMap<String, long[]> SEEN = new HashMap<>();

    /** Time left, judged from how fast the percentage has been rising. */
    private static synchronized String remaining(String file, int percent) {
        long now = SystemClock.uptimeMillis();
        long[] start = SEEN.get(file);
        // Start over after a pause or a restart.
        if (start == null || percent < start[1] || now - start[2] > 5000) {
            SEEN.put(file, new long[] {now, percent, now});
            return "";
        }
        start[2] = now;
        if (percent <= start[1] || percent >= 100) return "";
        long seconds = (now - start[0]) * (100 - percent) / (percent - start[1]) / 1000 + 1;
        String left = seconds < 60 ? seconds + " sec" : (seconds + 59) / 60 + " min";
        return " · " + left + " left";
    }

    /**
     * The glowing handle of the progress bar. Live Alerts draws it a little high, so the dot
     * sits slightly below the middle of the picture.
     */
    private static Bitmap dot() {
        Bitmap made = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(made);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new RadialGradient(48, 58, 34,
                new int[] {0xFFFFFFFF, 0xB0FFFFFF, 0x00FFFFFF},
                new float[] {0f, 0.65f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(48, 58, 34, paint);
        paint.setShader(null);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(48, 58, 23, paint);
        return made;
    }

    /** A solid orange bar with a dot at the current position. */
    private static void decorate(Class<?> kind, Object style) {
        try {
            Class<?> part = Class.forName("android.app.Notification$ProgressStyle$Segment");
            Object whole = part.getConstructor(int.class).newInstance(100);
            part.getMethod("setColor", int.class).invoke(whole, ACCENT);
            kind.getMethod("addProgressSegment", part).invoke(style, whole);
            kind.getMethod("setProgressTrackerIcon", Icon.class).invoke(style,
                    Icon.createWithBitmap(dot()));
        } catch (Exception e) {
            Log.w("FirefoxMods", "Could not color the progress bar", e);
        }
    }

    private static void openOnTap(Notification.Builder builder) {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            Intent open = new Intent(OPEN)
                    .setClassName(app.getPackageName(), "org.mozilla.fenix.HomeActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            builder.setContentIntent(PendingIntent.getActivity(app, 0xD0, open,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        } catch (Exception e) {
            Log.w("FirefoxMods", "Could not make the download tappable", e);
        }
    }

    /** Called from HomeActivity.onCreate. */
    public static void created(Activity activity) {
        opened(activity, activity.getIntent());
    }

    /** Called from HomeActivity.onNewIntent. */
    public static void opened(Activity activity, Intent intent) {
        if (intent == null || !OPEN.equals(intent.getAction())) return;
        intent.setAction(null); // Only once, not again after a rotation.
        new Handler(Looper.getMainLooper()).post(() -> showDownloads(activity));
    }

    private static int id(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private static Object tagged(View view, int key) {
        if (view == null) return null;
        Object tag = view.getTag(key);
        if (tag instanceof WeakReference) tag = ((WeakReference<?>) tag).get();
        if (tag != null || !(view instanceof ViewGroup)) return tag;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount() && tag == null; i++) {
            tag = tagged(group.getChildAt(i), key);
        }
        return tag;
    }

    /**
     * Does what Firefox's own Downloads menu item does. Its method names are scrambled, so
     * navigate(NavDirections) is found by the shape of its parameter.
     */
    private static void showDownloads(Activity activity) {
        try {
            int action = id(activity, "action_global_downloadsFragment");
            Object controller = tagged(activity.findViewById(id(activity, "container")),
                    id(activity, "nav_controller_view_tag"));
            if (controller == null || action == 0) return;
            for (Method navigate : controller.getClass().getMethods()) {
                Class<?>[] wanted = navigate.getParameterTypes();
                if (wanted.length != 1 || !isDirections(wanted[0])) continue;
                Object directions = Proxy.newProxyInstance(wanted[0].getClassLoader(),
                        new Class<?>[] {wanted[0]}, (self, method, args) -> {
                            if (method.getDeclaringClass() == Object.class) {
                                if (method.getName().equals("equals")) return self == args[0];
                                if (method.getName().equals("hashCode")) return action;
                                return "Downloads";
                            }
                            return method.getReturnType() == int.class ? action : new Bundle();
                        });
                navigate.invoke(controller, directions);
                return;
            }
            Log.w("FirefoxMods", "Navigation method not found");
        } catch (Exception e) {
            Log.w("FirefoxMods", "Could not open downloads", e);
        }
    }

    private static boolean isDirections(Class<?> type) {
        if (!type.isInterface()) return false;
        int numbers = 0, bundles = 0;
        Method[] methods = type.getDeclaredMethods();
        for (Method method : methods) {
            if (method.getParameterTypes().length != 0) return false;
            if (method.getReturnType() == int.class) numbers++;
            if (method.getReturnType() == Bundle.class) bundles++;
        }
        return methods.length == 2 && numbers == 1 && bundles == 1;
    }
}
