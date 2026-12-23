package io.github.jordanwoodson.extension.shared.settings;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;

/**
 * The Lurk settings screen ({@link SettingsScreen}) as a full-screen dialog over one of the app's own
 * activities, for installs whose manifest has no {@link SettingsActivity}: Android reads the manifest of the
 * APK that was installed, so a patched APK mounted over the original app (a root "mount" install) can't add
 * an activity. A dialog needs no manifest entry. It can't receive a file picker's result, so export and
 * import go through the clipboard here. Android makes the app's activity again for a change the app doesn't handle
 * itself (dark mode, language, font size), which closes its dialogs: {@link Follower} opens the screen again over the
 * new activity, at the same place.
 */
@SuppressWarnings("deprecation")
final class SettingsDialog extends Dialog implements SettingsScreen.Host {
    private static WeakReference<SettingsDialog> showing = new WeakReference<>(null);

    private final SettingsScreen screen;
    private Follower follower;

    /** Shows the screen over {@code activity}, once: a second tap while it is open does nothing. */
    static void show(Activity activity) {
        SettingsDialog current = showing.get();
        if (current != null && current.isShowing()) {
            Activity owner = current.getOwnerActivity();
            if (owner != null && !owner.isFinishing() && !owner.isDestroyed()) return;
            // Its activity is gone and the window with it; the dialog object still says it is showing.
            current.dismissQuietly();
        }
        show(activity, null);
    }

    private static void show(Activity activity, Bundle state) {
        try {
            SettingsDialog dialog = new SettingsDialog(activity, state);
            dialog.show();
            showing = new WeakReference<>(dialog);
            dialog.follower = new Follower(activity, dialog);
            activity.getApplication().registerActivityLifecycleCallbacks(dialog.follower);
        } catch (RuntimeException e) {
            // The activity is on its way out (no window token left).
            Logger.w("settings: couldn't open over " + activity.getClass().getSimpleName() + ": " + e);
        }
    }

    private void dismissQuietly() {
        try {
            dismiss();
        } catch (RuntimeException e) {
            Logger.d("settings: the old dialog's window was already gone");
        }
    }

    /** Watches the activity under one dialog, and opens the screen again over the activity that replaces it. */
    private static final class Follower implements Application.ActivityLifecycleCallbacks {
        private final Class<?> type;
        private Activity owner;
        private SettingsDialog dialog;
        /** Where the screen was, once the activity is being made again. */
        private Bundle state;

        Follower(Activity owner, SettingsDialog dialog) {
            type = owner.getClass();
            this.owner = owner;
            this.dialog = dialog;
        }

        /** The dialog closed: nothing more to follow, unless it closed for its activity being made again. */
        void closed() {
            if (state == null) owner.getApplication().unregisterActivityLifecycleCallbacks(this);
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (activity != owner) return;
            if (activity.isChangingConfigurations()) {
                state = new Bundle();
                dialog.screen.save(state);
            }
            dialog.dismissQuietly();
            owner = null;
            dialog = null;
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (state == null || activity.getClass() != type) return;
            activity.getApplication().unregisterActivityLifecycleCallbacks(this);
            show(activity, state);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }
    }

    private SettingsDialog(Activity activity, Bundle state) {
        super(activity, SettingsScreen.theme(SettingsScreen.dark(activity)));
        setOwnerActivity(activity);
        // The dialog's context carries the theme, so the screen's views don't take the app's.
        screen = new SettingsScreen(getContext(), this, state == null ? null : state.getString(SettingsScreen.STATE_QUERY, ""));
        setContentView(screen.create());
        screen.restore(state);
        Window window = getWindow();
        if (window != null) window.setLayout(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        screen.attached();
    }

    @Override
    protected void onStop() {
        screen.detached();
        if (follower != null) follower.closed();
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        if (!screen.onBack()) super.onBackPressed();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Back from a choice dialog or the browser: the dialog has no onResume of its own.
        if (hasFocus) screen.resumed();
    }

    @Override
    public Window window() {
        return getWindow();
    }

    @Override
    public void close() {
        dismiss();
    }

    @Override
    public boolean pick(Intent intent, int request) {
        return false;
    }

    @Override
    public android.window.OnBackInvokedDispatcher backDispatcher() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? getOnBackInvokedDispatcher() : null;
    }
}
