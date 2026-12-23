package app.morphe.extension.syncforreddit.ui.images;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.ViewTreeObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Sync's *Use colorful backgrounds*, the same whichever way the viewer is opened.
 *
 * <p>With the setting on, Sync draws the viewer behind a picture in the color it is handed as
 * {@code dom_color}, which is only a real color where the row worked one out of its picture: the
 * same picture opened from a Small cards row was drawn on black. Where no color was handed over,
 * the picture on the screen is sampled instead, once it is there, and that is the answer from
 * then on.
 */
public final class ViewerBackground {
    private static final String HANDED_OVER = "dom_color";

    /** The color worked out for each viewer, where it had to be. */
    private static final Map<Activity, Integer> sampled = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The views the viewer draws a picture in: the zooming one for a still, and the other. */
    private static final String[] PICTURES = {"subsampling_image_view", "image_view"};

    private ViewerBackground() {}

    /** Called as the app starts, to watch for viewers as they open. */
    public static void watch(Application app) {
        try {
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle saved) {
                    if (activity.getClass().getSimpleName().endsWith("ImageActivity")) {
                        watchFor(activity);
                    }
                }

                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityResumed(Activity activity) {}
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle out) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "viewer: could not watch the viewers: " + ex);
        }
    }

    /** Samples the viewer's picture once it is drawn, then stops looking. */
    private static void watchFor(Activity viewer) {
        View decor = viewer.getWindow() == null ? null : viewer.getWindow().getDecorView();
        if (decor == null) return;
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (sampled.containsKey(viewer)) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                for (String name : PICTURES) {
                    int id = viewer.getResources().getIdentifier(name, "id", viewer.getPackageName());
                    View picture = id == 0 ? null : decor.findViewById(id);
                    if (picture != null && picture.isShown()) {
                        sample(viewer, picture);
                    }
                }
                return true;
            }
        });
    }

    /**
     * Whether the viewer was handed a color worth using. Sync always puts one in the intent, so
     * whether it is there says nothing: a row that worked a color out of its picture hands that
     * over, and one that did not, such as a Small cards row, hands over nothing or black.
     */
    private static boolean handed(Activity viewer) {
        if (viewer.getIntent() == null) return true;
        int color = viewer.getIntent().getIntExtra(HANDED_OVER, 0);
        return Color.alpha(color) != 0 && (color & 0xFFFFFF) != 0;
    }

    /** @return Whether Sync's own setting asks for a colorful background. */
    private static boolean colorful() {
        try {
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            return settings != null && settings.imageColorfulBackground;
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * Asked first by Sync's own answer for the viewer's background.
     *
     * @return The color to use, or 0 where Sync's own answer stands: the setting is off, a
     *         color was handed over, or the picture has not been sampled yet.
     */
    public static int color(Activity viewer) {
        try {
            if (viewer == null || !colorful() || handed(viewer)) {
                return 0;
            }
            Integer known = sampled.get(viewer);
            return known == null ? 0 : known;
        } catch (Throwable ex) {
            return 0;
        }
    }

    /**
     * Samples the picture on the screen for a viewer that was handed no color, once, and paints
     * the viewer with it. Called on every frame of a viewer, and gives up quickly where there is
     * nothing to do.
     */
    private static void sample(Activity viewer, View picture) {
        if (sampled.containsKey(viewer) || picture == null || picture.getWidth() <= 0
                || picture.getHeight() <= 0) {
            return;
        }
        try {
            if (!colorful() || handed(viewer)) {
                sampled.put(viewer, 0);
                return;
            }
            int size = 24;
            Bitmap small = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(small);
            canvas.scale(size / (float) picture.getWidth(), size / (float) picture.getHeight());
            picture.draw(canvas);
            long red = 0, green = 0, blue = 0;
            int counted = 0;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int pixel = small.getPixel(x, y);
                    // The bars beside a picture are not the picture.
                    if (Color.alpha(pixel) < 200 || Color.red(pixel) + Color.green(pixel)
                            + Color.blue(pixel) < 24) {
                        continue;
                    }
                    red += Color.red(pixel);
                    green += Color.green(pixel);
                    blue += Color.blue(pixel);
                    counted++;
                }
            }
            small.recycle();
            // Not drawn yet: asked again on the next frame.
            if (counted < size * size / 6) {
                return;
            }
            int average = Color.rgb((int) (red / counted), (int) (green / counted),
                    (int) (blue / counted));
            float[] hsv = new float[3];
            Color.colorToHSV(average, hsv);
            hsv[1] = Math.min(hsv[1], 0.6f);
            hsv[2] = Math.min(hsv[2], 0.4f);
            int color = Color.HSVToColor(hsv);
            sampled.put(viewer, color);
            paint(viewer, color);
        } catch (Throwable ex) {
            sampled.put(viewer, 0);
            Logger.printInfo(() -> "viewer: could not sample the picture: " + ex);
        }
    }

    /** Paints the viewer's own background, which Sync painted black for want of a color. */
    private static void paint(Activity viewer, int color) {
        for (Class<?> type = viewer.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field root = type.getDeclaredField("mRootView");
                root.setAccessible(true);
                Object view = root.get(viewer);
                if (view instanceof View) {
                    ((View) view).setBackgroundColor(color);
                    return;
                }
            } catch (NoSuchFieldException ignored) {
                // On a superclass.
            } catch (Throwable ex) {
                return;
            }
        }
    }
}
