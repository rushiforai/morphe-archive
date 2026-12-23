package app.morphe.extension.syncforreddit.ui.feed;

import android.os.Parcelable;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Puts a feed's header back where it was after the screen is rebuilt, as on a fold or a
 * rotation.
 *
 * <p>Sync's {@code PostsAppBarLayout.f0(Parcelable)} hands the saved state to the app bar's
 * behavior, which it reads out of Material's own field. The feed restores its state before the
 * rebuilt app bar has been laid out, and the behavior is only made at that first layout, so the
 * field is still empty: the call threw a {@code NullPointerException}, Sync caught and printed it,
 * and the header's state was lost every time. Measured on a build carrying nothing but Spoof
 * client as well as on this one, so it is Sync's own.
 *
 * <p>Asked first in {@code f0}: where the behavior is not there yet, the restore is put off until
 * the app bar has been laid out, and then made again.
 *
 * @noinspection unused
 */
public final class HeaderState {
    private HeaderState() {}

    /** Material's field holding the app bar's behavior, which is what Sync reads by name too. */
    private static final String BEHAVIOR_FIELD = "K";

    /** Each app bar's restore still waiting, so only one is ever pending. */
    private static final Map<View, Parcelable> waiting = new WeakHashMap<>();

    /**
     * Called at the top of {@code f0}.
     *
     * @return Whether the restore is put off, in which case {@code f0} does nothing now.
     */
    public static boolean later(View appBar, Parcelable state) {
        if (appBar == null || state == null) return false;
        try {
            if (behaviorOf(appBar) != null) return false;
            boolean already = waiting.containsKey(appBar);
            waiting.put(appBar, state);
            if (already) return true;
            appBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View view, int left, int top, int right, int bottom,
                        int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    view.removeOnLayoutChangeListener(this);
                    // Posted, so the restore is not made in the middle of the layout pass.
                    view.post(() -> restore(view));
                }
            });
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "header: could not put off restoring the header: " + ex);
            return false;
        }
    }

    private static void restore(View appBar) {
        Parcelable state = waiting.remove(appBar);
        if (state == null) return;
        try {
            if (behaviorOf(appBar) == null) {
                Logger.printInfo(() -> "header: the header had no behavior after its layout");
                return;
            }
            Method f0 = appBar.getClass().getMethod("f0", Parcelable.class);
            f0.invoke(appBar, state);
            Logger.printDebug(() -> "header: restored the header once it was laid out");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "header: could not restore the header: " + ex);
        }
    }

    private static Object behaviorOf(View appBar) throws Exception {
        for (Class<?> type = appBar.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("com.google.android.material.appbar.AppBarLayout")) {
                Field field = type.getDeclaredField(BEHAVIOR_FIELD);
                field.setAccessible(true);
                return field.get(appBar);
            }
        }
        return null;
    }
}
