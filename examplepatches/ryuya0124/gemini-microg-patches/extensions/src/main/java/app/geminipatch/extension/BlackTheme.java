package app.geminipatch.extension;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.UserManager;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Both surfaces run in the Google host. Keep Google's light palette and all media untouched. */
public final class BlackTheme implements Application.ActivityLifecycleCallbacks {
    private static BlackTheme instance;
    private ResourcesLoader palette;
    private WeakReference<Activity> foreground = new WeakReference<>(null);
    private final WeakHashMap<Activity, Boolean> applied = new WeakHashMap<>();

    private final WeakHashMap<Activity, WeakReference<ChatBackground>> backgrounds = new WeakHashMap<>();

    static void install(Application app) {
        if (instance != null) return;
        instance = new BlackTheme();
        app.registerActivityLifecycleCallbacks(instance);
    }

    static void changed() {
        Activity a = instance == null ? null : instance.foreground.get();
        if (a != null) instance.refresh(a);
    }

    private static boolean enabled(Activity a) {
        // The launcher and chat use the same host package. Route by surface, not package.
        boolean gemini = a.getClass().getName().startsWith("com.google.android.apps.search.assistant.surfaces.voice.robin.");
        return (a.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES
                && a.getSystemService(UserManager.class).isUserUnlocked()
                && GeminiHaptics.blackEnabled(a, gemini);
    }

    @Override public void onActivityPreCreated(Activity a, Bundle state) {
        apply(a, enabled(a));
    }

    private void apply(Activity a, boolean black) {
        applied.put(a, black);
        try {
            if (black && palette == null) palette = BlackPalette.create(a);
            if (palette != null) {
                configure(a.getApplication().getResources(), black);
                configure(a.getResources(), black);
            }
        } catch (IOException | RuntimeException e) {
            Log.w("GeminiPatch", "Unable to load AMOLED colors", e);
        }
    }

    private void configure(Resources resources, boolean black) {
        if (black) resources.addLoaders(palette);
        else resources.removeLoaders(palette);
    }

    private void refresh(final Activity a) {
        Boolean previous = applied.get(a);
        boolean black = enabled(a);
        if (previous == null || previous == black) return;
        if (isChatActivity(a)) {
            // Recreating the chat discards its current animated backdrop. Keep the view alive.
            apply(a, black);
            updateBackground(a, black);
            return;
        }
        a.getWindow().getDecorView().post(new Runnable() {
            @Override public void run() {
                if (foreground.get() == a && !a.isFinishing() && !a.isDestroyed()
                        && previous != enabled(a)) a.recreate();
            }
        });
    }

    @Override public void onActivityCreated(Activity a, Bundle state) {
        if (isChatActivity(a) && Boolean.TRUE.equals(applied.get(a))) updateBackground(a, true);
    }

    private static boolean isChatActivity(Activity a) {
        return "com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity"
                .equals(a.getClass().getName());
    }

    private void updateBackground(Activity a, boolean black) {
        WeakReference<ChatBackground> ref = backgrounds.remove(a);
        ChatBackground previous = ref == null ? null : ref.get();
        if (previous != null) previous.stop();
        if (black) {
            ChatBackground background = new ChatBackground(a.getWindow().getDecorView());
            backgrounds.put(a, new WeakReference<>(background));
        }
    }

    /** Only cover the decorative backdrop. The input pill, media and chat rows remain native. */
    private static final class ChatBackground implements ViewTreeObserver.OnGlobalLayoutListener {
        private final View decor;
        private final int backdropId;
        private final Drawable mask = new ColorDrawable(Color.BLACK);
        private View current;

        ChatBackground(View decor) {
            this.decor = decor;
            Resources res = decor.getResources();
            backdropId = res.getIdentifier("assistant_robin_zero_state_unified_bg", "id", BlackPalette.PACKAGE);
            if (backdropId != 0) {
                decor.getViewTreeObserver().addOnGlobalLayoutListener(this);
                onGlobalLayout();
            }
        }

        @Override public void onGlobalLayout() {
            if (current != null && current.isAttachedToWindow()) return;
            clear();
            View view = decor.findViewById(backdropId);
            if (view != null && view.getClass() == View.class && view.getForeground() == null) {
                current = view;
                current.setForeground(mask);
            }
        }

        private void clear() {
            if (current != null && current.getForeground() == mask) current.setForeground(null);
            current = null;
        }

        void stop() {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            clear();
        }
    }

    @Override public void onActivityResumed(Activity a) {
        foreground = new WeakReference<>(a);
        refresh(a);
    }
    @Override public void onActivityPaused(Activity a) {
        if (foreground.get() == a) foreground.clear();
    }
    @Override public void onActivityDestroyed(Activity a) {
        applied.remove(a);
        if (isChatActivity(a)) updateBackground(a, false);
    }
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
}
