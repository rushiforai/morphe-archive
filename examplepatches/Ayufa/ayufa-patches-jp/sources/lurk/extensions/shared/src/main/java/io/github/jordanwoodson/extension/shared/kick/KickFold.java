package io.github.jordanwoodson.extension.shared.kick;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Tabletop;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Tabletop mode for Kick ({@link Tabletop}): with a foldable half open, the stream stays on the half that stands
 * up and chat starts under the fold.
 *
 * Kick is React Native. Turned on its side, a foldable's inner screen gets Kick's landscape layout: the video on
 * the left, centred top to bottom, which is exactly where the fold is. Kick chooses between that layout and the
 * stacked one (video on top, chat below) by the device's orientation: from its motion sensors where it has them
 * (expo-sensors' device motion event), otherwise from what its expo-screen-orientation module reports, which it
 * asks for whenever React Native's window dimensions change. In tabletop mode both say upright, and React Native
 * is told the window is as wide as the narrowed content.
 */
@SuppressWarnings("unused")
public final class KickFold implements Tabletop.App {
    static final String KEY = "tabletop_mode";

    private static final KickFold APP = new KickFold();
    private static WeakReference<Activity> main = new WeakReference<>(null);
    private static Class<?> playerType;

    private KickFold() {
    }

    /**
     * Injection point: the start of MainActivity.onCreate, with Kick's player view class (VideoView). The content
     * view exists once onCreate is done, so the rest waits for the next turn of the main thread.
     */
    public static void attach(Activity activity, Class<?> playerView) {
        if (activity == null || playerView == null) return;
        try {
            playerType = playerView;
            main = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isDestroyed()) Tabletop.attach(activity, APP);
            });
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    /**
     * Injection point: the start of the orientation module's getScreenOrientation. True makes it answer
     * "portrait": Kick's stacked layout.
     */
    public static boolean stacked(Activity activity) {
        try {
            return Tabletop.active(activity);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Injection point: React Native's device info module, on the copy of the window's metrics it is about to hand
     * to JavaScript. In tabletop mode the window is as wide as the content between its margins.
     */
    public static void windowMetrics(DisplayMetrics metrics) {
        if (metrics == null) return;
        try {
            int margin = Tabletop.margin(main.get());
            if (margin > 0 && metrics.widthPixels > 2 * margin) metrics.widthPixels -= 2 * margin;
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    /**
     * Injection point: the device motion module's event, on its way to JavaScript. Where the device has motion
     * sensors Kick reads its orientation from this event's rotation instead: upright past 30 degrees is the
     * stacked layout, on its side the other one. In tabletop mode the event says upright.
     */
    public static void motion(Bundle event) {
        if (event == null) return;
        try {
            if (!Tabletop.active(main.get())) return;
            Bundle rotation = event.getBundle("rotation");
            if (rotation == null) return;
            rotation.putDouble("beta", Math.PI / 2);
            rotation.putDouble("gamma", 0);
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    @Override
    public boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** The largest player view showing in the activity: the stream's, not a preview card's. */
    @Override
    public View player(Activity activity) {
        Class<?> type = playerType;
        View content = activity.findViewById(android.R.id.content);
        if (type == null || content == null) return null;
        View[] best = new View[1];
        search(content, type, best);
        return best[0];
    }

    @Override
    public void changed(Activity activity) {
        // The content's new width reaches React Native with its next layout; nothing to tell it here.
    }

    private static void search(View view, Class<?> type, View[] best) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (type.isInstance(view)) {
            if (view.getWidth() <= 0 || view.getHeight() <= 0 || !view.isShown()) return;
            if (best[0] == null || (long) view.getWidth() * view.getHeight()
                    > (long) best[0].getWidth() * best[0].getHeight()) {
                best[0] = view;
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) search(group.getChildAt(i), type, best);
        }
    }
}
