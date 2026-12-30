package app.southstar21.extension.instagram;

import app.southstar21.extension.shared.Background;
import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.community.HealthMessages;
import app.southstar21.extension.instagram.compat.Compatibility;
import app.southstar21.extension.instagram.consciousgate.ConsciousGatePatch;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.look.LookEngine;
import app.southstar21.extension.instagram.look.LookPatch;
import app.southstar21.extension.instagram.look.TabIcons;
import app.southstar21.extension.instagram.mascot.MascotPatch;
import app.southstar21.extension.instagram.menu.CrashNote;
import app.southstar21.extension.instagram.menu.ProfileSettingsButton;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.WhatsNew;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.ui.Restart;
import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.shared.settings.RestartSplash;

/**
 * Shared entry point, called from InstagramMainActivity.onWindowFocusChanged by the
 * shared extension patch. Sets up settings and the menu button, then starts each patch.
 */
public final class InstagramHooks {
    public static final String TAG = "southstar21";
    private static final long WATCH_INTERVAL_MS = 500;
    /** The profile button check stops for good after this many failures in a row. */
    private static final int MAX_WATCH_FAILURES = 5;

    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

    private InstagramHooks() {
    }

    /**
     * Called at the end of InstagramMainActivity's constructor, before the activity is created.
     * Waits for it to start (its layout is set by then, and nothing has been drawn yet) so
     * patches can change views before the first frame. onMainActivityWindowFocusChanged only
     * runs once that frame is already on screen.
     */
    @SuppressWarnings("unused")
    public static void onMainActivityConstructed(Activity activity) {
        try {
            if (!(Settings.applicationOrNull() instanceof Application)) return;
            Application app = (Application) Settings.applicationOrNull();
            // Crashes from here on are written down for a report (see Crashes).
            Crashes.install(app);
            // What stopped working last session, for a bug report sent now; off the main thread.
            Background.run(() -> Health.load(app));
            app.registerActivityLifecycleCallbacks(new BeforeFirstFrame(app, activity));
            // Before Instagram inflates anything, so every screen reads the look's colors.
            if (LookEngine.supported() && LookPatch.SETTINGS.isActive()) LookEngine.install(app);
        } catch (Throwable t) {
            Log.e(TAG, "Main activity constructor hook failed", t);
        }
    }

    /** Runs the early setup once, when the one activity it was made for starts. */
    private static final class BeforeFirstFrame implements Application.ActivityLifecycleCallbacks {
        private final Application app;
        private final WeakReference<Activity> target;

        BeforeFirstFrame(Application app, Activity activity) {
            this.app = app;
            this.target = new WeakReference<>(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
            if (activity != target.get()) return;
            app.unregisterActivityLifecycleCallbacks(this);
            try {
                Settings.init(activity);
                // My status messages on the patches, when Community may talk to its server.
                HealthMessages.onStart();
                // Restarted from the splash: it carries on over the first frames, then fades.
                RestartSplash.continueAfterRestart(activity, Restart.SPLASH);
                if (LiquidGlassNavBarPatch.barActive()) {
                    LiquidGlassNavBarPatch.installBeforeFirstDraw(activity);
                }
            } catch (Throwable t) {
                Log.e(TAG, "Early main activity setup failed", t);
            }
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            // Destroyed without ever starting (or the activity is gone): stop listening.
            Activity wanted = target.get();
            if (wanted == null || activity == wanted) app.unregisterActivityLifecycleCallbacks(this);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }
    }

    @SuppressWarnings("unused")
    public static void onMainActivityWindowFocusChanged(Activity activity) {
        try {
            Settings.init(activity);
            watch(activity);

            // Start patches here. Each checks it was included and is switched on.
            // The navigation bar and the other glass are two entries of one patch.
            if (LiquidGlassNavBarPatch.SETTINGS.isActive() || LiquidGlassNavBarPatch.EFFECTS.isActive()) {
                LiquidGlassNavBarPatch.onMainActivityReady(activity);
            }
            if (ConsciousGatePatch.SETTINGS.isActive()) {
                ConsciousGatePatch.onMainActivityFocusChanged(activity);
            }
            if (MascotPatch.SETTINGS.isIncluded()) {
                MascotPatch.onMainActivityFocusChanged(activity);
            }
            TabIcons.watch(activity);
            Compatibility.checkOnLaunch(activity);
            Compatibility.onFocus(activity);
            // Once: thanks on the first launch, or what's new after an update.
            WhatsNew.onLaunch(activity);
            // Once: if Instagram crashed since the last launch, a banner offers to report it.
            CrashNote.onLaunch(activity);
            // Back where it was, if the screen was rebuilt with the menu open.
            SettingsMenu.resume(activity);
            ThemeLinks.follow(activity, SettingsMenu::openTheme);
        } catch (Throwable t) {
            // Never take the app down over a patch.
            Log.e(TAG, "Main activity hook failed", t);
        }
    }

    /** Keeps the menu button on the profile page, which Instagram builds and rebuilds lazily. */
    private static void watch(Activity activity) {
        if (watched.containsKey(activity)) return;
        watched.put(activity, Boolean.TRUE);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private long last;
            private boolean pending;
            private int failures;
            private final Runnable check = this::check;

            @Override
            public boolean onPreDraw() {
                long wait = WATCH_INTERVAL_MS - (SystemClock.uptimeMillis() - last);
                if (wait <= 0) {
                    check();
                } else if (!pending) {
                    // The screen may go still before the next frame; look again once it has.
                    pending = true;
                    decor.postDelayed(check, wait);
                }
                return true;
            }

            private void check() {
                pending = false;
                last = SystemClock.uptimeMillis();
                try {
                    ProfileSettingsButton.ensureInstalled(activity);
                    failures = 0;
                } catch (Throwable t) {
                    // One slip while Instagram rebuilds the page shouldn't lose the button for good.
                    Log.e(TAG, "Profile button failed", t);
                    if (++failures >= MAX_WATCH_FAILURES) decor.getViewTreeObserver().removeOnPreDrawListener(this);
                }
            }
        });
    }
}
