package app.template.extension.smartlauncher;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.UserManager;
import android.provider.Settings;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Locks home screen editing again (#311): when the screen turns off, or a chosen time after it was unlocked. It only writes
 * the app's own lock setting, the one its lock slider writes, so the PIN option and every stock check keep working.
 *
 * The patch calls {@link #start} from the app's Application.onCreate, on the main thread; everything here runs there. The
 * screen receiver exists only while its switch is on, once per process, on the application context.
 */
@SuppressWarnings("unused")
public final class HomeLock implements Application.ActivityLifecycleCallbacks, SharedPreferences.OnSharedPreferenceChangeListener {
    /** The Patch settings ids; LockHomeEditingPatch.kt registers the same ones. */
    static final String SCREEN_OFF = "smartlauncher.lock_on_screen_off";
    static final String AFTER = "smartlauncher.lock_after_";

    /** The app's setting, in the preferences file named after its package: true is locked, absent is unlocked. */
    private static final String LOCKED = "PreventChanges";

    private static final String STATE = "heval_home_lock";
    private static final String AWAY = "away";
    private static final String SINCE = "since";
    private static final String BOOT = "boot";

    /** Kept here because SharedPreferences holds its listeners weakly. */
    private static HomeLock instance;

    private final Application app;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timeUp = new Runnable() {
        @Override
        public void run() {
            refresh();
        }
    };
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction()) && HevalSettings.isEnabled(SCREEN_OFF)) lock();
            } catch (Throwable failure) {
                HevalSettings.reportFailure(SCREEN_OFF, failure);
            }
        }
    };

    private SharedPreferences settings;
    private SharedPreferences state;
    private boolean listening;
    private int started;

    private HomeLock(Application app) {
        this.app = app;
    }

    /** Called by the patch at the start of Application.onCreate. */
    public static void start(Application app) {
        try {
            if (app == null || instance != null) return;
            HomeLock lock = new HomeLock(app);
            instance = lock;
            app.registerActivityLifecycleCallbacks(lock);
            lock.refresh();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(SCREEN_OFF, failure);
        }
    }

    /** Opens both preference files, the first time after the phone was unlocked; before that there is nothing to read. */
    private boolean open() {
        if (settings != null) return true;
        UserManager users = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (users != null && !users.isUserUnlocked()) return false;
        state = app.getSharedPreferences(STATE, Context.MODE_PRIVATE);
        settings = app.getSharedPreferences(app.getPackageName(), Context.MODE_PRIVATE);
        settings.registerOnSharedPreferenceChangeListener(this);
        if (HevalSettings.isEnabled(SCREEN_OFF) && LockRules.lockAtStart(isUnlocked(), state.getBoolean(AWAY, false))) lock();
        return true;
    }

    /** Follows the switches and the clock; runs at process start, whenever a screen of the app starts or pauses, and when the time is up. */
    private void refresh() {
        try {
            if (!open()) return;
            listen(HevalSettings.isEnabled(SCREEN_OFF));
            checkTime();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(SCREEN_OFF, failure);
        }
    }

    private void listen(boolean wanted) {
        if (wanted == listening) return;
        if (wanted) {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(screenOff, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(screenOff, filter);
            }
        } else {
            app.unregisterReceiver(screenOff);
        }
        listening = wanted;
    }

    private void checkTime() {
        handler.removeCallbacks(timeUp);
        int minutes = minutes();
        if (minutes == 0 || !isUnlocked()) {
            if (state.contains(SINCE)) state.edit().remove(SINCE).remove(BOOT).apply();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        int boot = Settings.Global.getInt(app.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        if (!state.contains(SINCE)) state.edit().putLong(SINCE, now).putInt(BOOT, boot).apply();
        long left = LockRules.left(minutes * 60_000L, state.getLong(SINCE, now), state.getInt(BOOT, boot), now, boot);
        // The handler's clock stops while the phone sleeps, so the time is also checked when a screen starts.
        if (left == 0) lock();
        else handler.postDelayed(timeUp, left);
    }

    /** The chosen number of minutes, 0 for "Normal". */
    private static int minutes() {
        for (int minutes : LockRules.MINUTES) {
            if (HevalSettings.isEnabled(AFTER + minutes)) return minutes;
        }
        return 0;
    }

    private boolean isUnlocked() {
        return !settings.getBoolean(LOCKED, false);
    }

    private void lock() {
        if (isUnlocked()) settings.edit().putBoolean(LOCKED, true).apply();
    }

    /** The lock changed, by the app or by {@link #lock}: a new unlock starts the time again. The key is null after a clear. */
    @Override
    public void onSharedPreferenceChanged(SharedPreferences changed, String key) {
        if (key != null && !LOCKED.equals(key)) return;
        try {
            state.edit().remove(SINCE).remove(BOOT).apply();
            checkTime();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(SCREEN_OFF, failure);
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
        started++;
        refresh();
        if (started == 1) setAway(false);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (started > 0) started--;
        if (started == 0) setAway(true);
    }

    /** Remembers for the next process that no screen of the app was open while editing was unlocked. */
    private void setAway(boolean away) {
        try {
            if (!open()) return;
            boolean value = away && isUnlocked() && HevalSettings.isEnabled(SCREEN_OFF);
            if (state.getBoolean(AWAY, false) != value) state.edit().putBoolean(AWAY, value).apply();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(SCREEN_OFF, failure);
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle saved) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
        refresh(); // the switch was just turned on in Patch settings, and the screen goes off right there
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle out) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
