package io.github.jordanwoodson.extension.shared.rumble;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Tabletop;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Tabletop mode for Rumble ({@link Tabletop}): with a foldable half open, the video stays on the half that stands
 * up and what is under it (the video's details, comments or live chat) starts under the fold.
 *
 * On a wide window in landscape, Rumble's video page puts a panel of chat or related videos beside a smaller
 * video and the video's details under it, across the fold. Its view model picks that layout from the window's
 * width and the orientation, and picks the stacked one (the video across the top) for portrait. In tabletop mode
 * that choice is told "portrait", and it is made again whenever tabletop mode starts or ends.
 */
@SuppressWarnings("unused")
public final class RumbleFold implements Tabletop.App {
    static final String KEY = "tabletop_mode";
    private static final int PORTRAIT = 1;

    private static final RumbleFold APP = new RumbleFold();
    private static WeakReference<Activity> main = new WeakReference<>(null);
    private static WeakReference<Object> page = new WeakReference<>(null);
    private static Class<?> frameType;
    private static int pageWidth;
    private static int pageOrientation;
    private static Method choose;

    private RumbleFold() {
    }

    /**
     * Injection point: the start of the main activity's onCreate, with the class of Media3's video frame (the
     * view inside its player view that keeps the video's shape). The content view exists once onCreate is done,
     * so the rest waits for the next turn of the main thread.
     */
    public static void attach(Activity activity, Class<?> videoFrame) {
        if (activity == null || videoFrame == null) return;
        try {
            frameType = videoFrame;
            main = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isDestroyed()) Tabletop.attach(activity, APP);
            });
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    /**
     * Injection point: the start of the video page's view model choosing its layout for a window this many dp
     * wide in this orientation. Kept so the choice can be made again.
     */
    public static void layout(Object viewModel, int width, int orientation) {
        page = new WeakReference<>(viewModel);
        pageWidth = width;
        pageOrientation = orientation;
    }

    /**
     * Injection point: the orientation the layout is chosen for (Configuration.orientation). Portrait in tabletop
     * mode, which is the stacked layout.
     */
    public static int orientation(int orientation) {
        try {
            return Tabletop.active(main.get()) ? PORTRAIT : orientation;
        } catch (RuntimeException e) {
            return orientation;
        }
    }

    /** Filled in by the patch: the name of the view model's private method that chooses the layout, (int, int). */
    private static String chooser() {
        return null;
    }

    /**
     * Filled in by the patch: the video page's place on screen, from its view model's state. Rumble prints it as
     * "None" (no video), "Expended(animated=...)" (the page is open) or "Collapsed" (the mini player).
     */
    private static Object pageState(Object viewModel) {
        return null;
    }

    /**
     * Whether the video page is open. Home's feed plays previews in the same kind of player view, and the mini
     * player is one too; neither is the player this mode lays out, and a margin for one would only make the
     * screen behind it narrower.
     */
    static boolean pageOpen() {
        Object viewModel = page.get();
        if (viewModel == null) return false;
        try {
            return String.valueOf(pageState(viewModel)).startsWith("Expended");
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
    }

    @Override
    public boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** The largest Media3 player view showing in the activity while the video page is open: its video frame's parent. */
    @Override
    public View player(Activity activity) {
        Class<?> type = frameType;
        View content = activity.findViewById(android.R.id.content);
        if (type == null || content == null || !pageOpen()) return null;
        View[] best = new View[1];
        search(content, type, best);
        return best[0];
    }

    /** Tabletop mode started or ended: the view model chooses the page's layout again, as it does after a turn. */
    @Override
    public void changed(Activity activity) {
        Object viewModel = page.get();
        String name = chooser();
        if (viewModel == null || name == null) return;
        try {
            if (choose == null || choose.getDeclaringClass() != viewModel.getClass()) {
                Method method = viewModel.getClass().getDeclaredMethod(name, int.class, int.class);
                method.setAccessible(true);
                choose = method;
            }
            choose.invoke(viewModel, pageWidth, pageOrientation);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    private static void search(View view, Class<?> frame, View[] best) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (frame.isInstance(view)) {
            if (!(view.getParent() instanceof View)) return;
            View player = (View) view.getParent();
            if (player.getWidth() <= 0 || player.getHeight() <= 0 || !player.isShown()) return;
            if (best[0] == null || (long) player.getWidth() * player.getHeight()
                    > (long) best[0].getWidth() * best[0].getHeight()) {
                best[0] = player;
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) search(group.getChildAt(i), frame, best);
        }
    }
}
