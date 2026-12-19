package app.larptok.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import app.larptok.extension.custom.Backgrounds;
import app.larptok.extension.custom.Effects;
import app.larptok.extension.custom.ProfileFx;

/**
 * Larptok's start: called from the beginning of MainActivity.onCreate. From then on every screen
 * TikTok opens gets the customizations that sit on top of a whole window (effects, background).
 */
@SuppressWarnings("unused")
public final class Larptok {
    private static boolean started;

    private Larptok() {
    }

    public static void onMainActivity(Activity activity) {
        if (started || activity == null) return;
        started = true;
        try {
            LarptokApp.context();
            Application app = activity.getApplication();
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity resumed) {
                    attach(resumed);
                }

                @Override
                public void onActivityCreated(Activity created, Bundle state) {
                }

                @Override
                public void onActivityStarted(Activity started) {
                }

                @Override
                public void onActivityPaused(Activity paused) {
                }

                @Override
                public void onActivityStopped(Activity stopped) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity saved, Bundle state) {
                }

                @Override
                public void onActivityDestroyed(Activity destroyed) {
                }
            });
            LarptokLog.i("Larptok started");
        } catch (Throwable t) {
            LarptokLog.e("Could not start Larptok", t);
        }
    }

    private static void attach(Activity activity) {
        try {
            app.larptok.extension.custom.IconSwitcher.reconcile(activity);
            Effects.attach(activity);
        } catch (Throwable t) {
            LarptokLog.e("Could not attach effects", t);
        }
        try {
            Backgrounds.attach(activity);
        } catch (Throwable t) {
            LarptokLog.e("Could not attach the background", t);
        }
        try {
            ProfileFx.attach(activity);
        } catch (Throwable t) {
            LarptokLog.e("Could not attach profile animations", t);
        }
    }
}
