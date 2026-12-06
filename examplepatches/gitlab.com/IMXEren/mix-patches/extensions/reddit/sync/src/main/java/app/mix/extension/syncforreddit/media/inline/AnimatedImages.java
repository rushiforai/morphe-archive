/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.inline;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.mix.extension.reddit.Diagnostics;

/**
 * Stops inline animated images (GIFs Glide decodes itself) while their screen is hidden, and
 * restarts them when it returns. Nothing else stops them, so they kept decoding in the background.
 * A covered but visible screen (notification shade, dialog) keeps animating.
 */
final class AnimatedImages {
    /** Main thread only. */
    private static final Map<Drawable, WeakReference<Activity>> TRACKED = new WeakHashMap<>();
    private static final Set<Drawable> STOPPED = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final String TRACE = "MixSyncMediaTrace";
    private static boolean registered;

    private AnimatedImages() {}

    static void track(View view, Drawable image) {
        if (!(image instanceof Animatable) || view == null) return;
        Activity activity = activity(view.getContext());
        if (activity == null) return;
        view.post(() -> {
            register(activity);
            TRACKED.put(image, new WeakReference<>(activity));
        });
    }

    private static void register(Activity activity) {
        if (registered) return;
        registered = true;
        activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            // Hidden the way a View hides its own drawables: Glide keeps its started state and
            // resumes on becoming visible again.
            @Override public void onActivityStopped(Activity stopped) {
                int tracked = 0, hidden = 0;
                for (Drawable image : imagesOf(stopped)) {
                    tracked++;
                    if (!((Animatable) image).isRunning()) continue;
                    image.setVisible(false, false);
                    STOPPED.add(image);
                    hidden++;
                }
                if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "anim_hide tracked=" + tracked + " hidden=" + hidden);
            }
            @Override public void onActivityStarted(Activity started) {
                int shown = 0, running = 0, callback = 0;
                for (Drawable image : imagesOf(started)) {
                    if (!STOPPED.remove(image)) continue;
                    image.setVisible(true, false);
                    shown++;
                    if (((Animatable) image).isRunning()) running++;
                    if (image.getCallback() != null) callback++;
                }
                if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "anim_show shown=" + shown + " running=" + running + " callback=" + callback);
            }
            @Override public void onActivityCreated(Activity a, Bundle state) {}
            // Trace: whether this screen's animated images are running when it comes back.
            @Override public void onActivityResumed(Activity resumed) {
                if (!Diagnostics.tracing()) return;
                int tracked = 0, running = 0, visible = 0, callback = 0;
                for (Drawable image : imagesOf(resumed)) {
                    tracked++;
                    if (((Animatable) image).isRunning()) running++;
                    if (image.isVisible()) visible++;
                    if (image.getCallback() != null) callback++;
                }
                if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "anim_resumed " + resumed.getClass().getSimpleName() + " tracked=" + tracked
                        + " running=" + running + " visible=" + visible + " callback=" + callback);
            }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    private static ArrayList<Drawable> imagesOf(Activity activity) {
        ArrayList<Drawable> images = new ArrayList<>();
        for (Map.Entry<Drawable, WeakReference<Activity>> entry : TRACKED.entrySet()) {
            if (entry.getValue().get() == activity) images.add(entry.getKey());
        }
        return images;
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
