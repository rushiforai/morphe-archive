package app.hushmessenger.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

/**
 * #449: patching adds an app drawer entry for these settings, and on many launchers it looks just like Messenger's own
 * icon, so people found two Messenger icons and couldn't tell what the second one was. The first time Messenger's chat
 * list holds the screen after a patch, a note says the second icon opens these settings and that Hide app drawer icon
 * takes it away, with a button to that switch. It shows once. It never shows with the icon already hidden, while
 * paused, in safe mode, or on an install that has no drawer entry or no switch for it.
 *
 * <p>No hook of its own: it rides the activity callbacks HostScreens.applicationCreated registers on every build.
 */
final class SecondIconNote implements Application.ActivityLifecycleCallbacks {
    /**
     * Set once the note has shown, or once it can't be needed. Not a choice, so it stays out of ChoiceCodec like the
     * risk notice's flag: a backup restored on a new install still explains that install's icon once.
     */
    static final String SEEN = "second_icon_note_seen";
    /** Messenger's main screen, the chat list. Its launcher aliases all target it, and the sign-in screens are others. */
    static final String MAIN_SCREEN = "com.facebook.messenger.neue.MainActivity";
    /**
     * How long the chat list has to stay up with the focus before the note shows. Messenger's start screen hands over
     * to another screen within that, and a dialog of Messenger's own takes the focus, so the note waits for neither.
     */
    static final long SETTLE_MS = 1_500;
    /** The Quick access page, where Hide app drawer icon is. */
    static final String PAGE = "quick_access";

    enum Decision { SHOW, LATER, NEVER }

    private final Application app;
    private final Handler main = new Handler(Looper.getMainLooper());
    /** The chat list while it's resumed. */
    private Activity current;
    /** The chat list's window while a dialog of Messenger's own holds the focus, and what hears the focus come back. */
    private View focusView;
    private ViewTreeObserver.OnWindowFocusChangeListener focusBack;
    private final Runnable settled = () -> {
        if (current != null) settle(current);
    };

    private SecondIconNote(Application app) {
        this.app = app;
    }

    /** From HostScreens.applicationCreated, before Messenger's settings store is open, so nothing is read yet. */
    static void watch(Application app) {
        app.registerActivityLifecycleCallbacks(new SecondIconNote(app));
    }

    /** Whether the note shows over [context] now, waits for a later chat list, or is done with for this process. */
    static Decision decide(Context context) {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null) return Decision.LATER;
        if (prefs.getBoolean(SEEN, false)) return Decision.NEVER;
        // Pause and safe mode can end while Messenger runs, so the next chat list asks again.
        if (!Settings.running()) return Decision.LATER;
        // Without the Menu row, settings offer no switch that hides the icon (and a Root Mount install has no icon).
        if (!Settings.installed.contains(ChoiceCodec.MENU_ROW) || !SettingsReopen.drawerEntryOn(context)) return Decision.NEVER;
        // Someone who hid the icon has found the switch, so the note would only repeat it.
        if (Settings.drawerIconHidden()) {
            prefs.edit().putBoolean(SEEN, true).apply();
            return Decision.NEVER;
        }
        return Decision.SHOW;
    }

    /** Shows the note over [screen] if it's due. Answers whether this process is done with it. Never throws. */
    static boolean offer(Activity screen) {
        try {
            Decision decision = decide(screen);
            if (decision != Decision.SHOW) return decision == Decision.NEVER;
            Settings.preferences.edit().putBoolean(SEEN, true).apply();
            SettingsText text = new SettingsText(screen);
            AlertDialog note = new AlertDialog.Builder(screen, MaterialYouTheme.chatDialogTheme())
                .setTitle(text.get("second_icon_title"))
                .setMessage(text.get("second_icon_text"))
                .setPositiveButton(text.get("second_icon_open"), (dialog, which) -> openSwitch(screen))
                .setNegativeButton(text.get("got_it"), null)
                .create();
            ChatJump.showOverChat(note, screen);
            return true;
        } catch (RuntimeException | LinkageError error) {
            Log.w("HushMessenger", "Couldn't explain the second icon", error);
            return true;
        }
    }

    /** Settings on the Quick access page, where Hide app drawer icon is. */
    static void openSwitch(Activity screen) {
        try {
            screen.startActivity(HostScreens.intentFor(screen, HostScreens.SETTINGS).putExtra(SettingsActivity.OPEN_EXTRA, PAGE));
        } catch (RuntimeException error) {
            Log.w("HushMessenger", "Couldn't open Quick access", error);
        }
    }

    private void settle(Activity screen) {
        if (screen.isFinishing() || screen.isDestroyed()) return;
        // A dialog of Messenger's own is up. Closing it brings no resume, so the window's focus says when to try again.
        if (!screen.hasWindowFocus()) {
            awaitFocus(screen);
            return;
        }
        if (offer(screen)) {
            app.unregisterActivityLifecycleCallbacks(this);
            current = null;
            main.removeCallbacks(settled);
            stopAwaitingFocus();
        }
    }

    private void awaitFocus(Activity screen) {
        stopAwaitingFocus();
        View decor = screen.getWindow() == null ? null : screen.getWindow().peekDecorView();
        if (decor == null) return;
        focusView = decor;
        focusBack = focused -> {
            if (!focused || current != screen) return;
            stopAwaitingFocus();
            main.removeCallbacks(settled);
            main.postDelayed(settled, SETTLE_MS);
        };
        decor.getViewTreeObserver().addOnWindowFocusChangeListener(focusBack);
    }

    private void stopAwaitingFocus() {
        View view = focusView;
        ViewTreeObserver.OnWindowFocusChangeListener listener = focusBack;
        focusView = null;
        focusBack = null;
        if (view != null && listener != null && view.getViewTreeObserver().isAlive())
            view.getViewTreeObserver().removeOnWindowFocusChangeListener(listener);
    }

    @Override public void onActivityResumed(Activity activity) {
        if (!MAIN_SCREEN.equals(activity.getClass().getName())) return;
        current = activity;
        stopAwaitingFocus();
        main.removeCallbacks(settled);
        main.postDelayed(settled, SETTLE_MS);
    }

    @Override public void onActivityPaused(Activity activity) {
        if (activity != current) return;
        current = null;
        main.removeCallbacks(settled);
        stopAwaitingFocus();
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) { }
    @Override public void onActivityStarted(Activity activity) { }
    @Override public void onActivityStopped(Activity activity) { }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    @Override public void onActivityDestroyed(Activity activity) { }
}
