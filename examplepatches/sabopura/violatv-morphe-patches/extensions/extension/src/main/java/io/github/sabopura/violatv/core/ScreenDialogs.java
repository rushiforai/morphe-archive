package io.github.sabopura.violatv.core;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import io.github.sabopura.violatv.appearance.DialogStyle;

/**
 * ViolaTV's sheets and dialogs over Twitch's screens, closed as their screen goes. Twitch's player screen is made anew
 * when the phone turns to night or day, or changes its language, text size or display size; a dialog left on the old
 * one is found left behind by Android, which logs WindowLeaked and drops it, and anything that later closed it again
 * would hit a window no longer there (QA 1.1.0, R1b-1). Twitch's own sheets are fragments and come back on the new
 * screen; ViolaTV's are closed, as a back press would. Everything here runs on the main thread.
 */
public final class ScreenDialogs {
    /** A dialog shown, its screen, and the feature that showed it (a failure to close it stops that feature). */
    static final class Shown {
        final WeakReference<Dialog> dialog;
        final WeakReference<Activity> screen;
        final int feature;

        Shown(Dialog dialog, Activity screen, int feature) {
            this.dialog = new WeakReference<>(dialog);
            this.screen = new WeakReference<>(screen);
            this.feature = feature;
        }
    }

    static final List<Shown> SHOWN = new ArrayList<>();
    static boolean watching;

    private ScreenDialogs() {
    }

    /**
     * Keeps [dialog], just shown by [feature], to close it when its screen goes; returns it. A dialog not over a screen
     * of the app (its context no activity) is left alone.
     */
    public static <D extends Dialog> D keep(D dialog, int feature) {
        Activity screen = dialog == null ? null : screenOf(dialog.getContext());
        if (screen == null) return dialog;
        if (!watching) {
            screen.getApplication().registerActivityLifecycleCallbacks(new Screens());
            watching = true;
        }
        forget(null);
        SHOWN.add(new Shown(dialog, screen, feature));
        DialogStyle.apply(dialog);
        return dialog;
    }

    /** The activity under [context] (a themed wrapper's base, and so on), or null. */
    static Activity screenOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * Closes the dialogs still showing over [going], the newest first, and forgets them and every dialog or screen
     * gone. They are off the list before any is closed: a dialog that shows another as it closes is kept here anew.
     */
    static void forget(Activity going) {
        List<Shown> closing = new ArrayList<>();
        for (Iterator<Shown> each = SHOWN.iterator(); each.hasNext(); ) {
            Shown shown = each.next();
            boolean gone = shown.dialog.get() == null || shown.screen.get() == null;
            if (!gone && shown.screen.get() != going) continue;
            each.remove();
            if (!gone) closing.add(shown);
        }
        for (int i = closing.size() - 1; i >= 0; i--) {
            Shown shown = closing.get(i);
            try {
                Dialog dialog = shown.dialog.get();
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            } catch (Throwable error) {
                Guard.failed(shown.feature, error);
            }
        }
    }

    /** Closes a going screen's dialogs before Android finds them left behind (its check runs after onDestroy). */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityDestroyed(Activity activity) {
            forget(activity);
        }

        @Override public void onActivityCreated(Activity activity, Bundle saved) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityResumed(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle out) { }
    }
}
