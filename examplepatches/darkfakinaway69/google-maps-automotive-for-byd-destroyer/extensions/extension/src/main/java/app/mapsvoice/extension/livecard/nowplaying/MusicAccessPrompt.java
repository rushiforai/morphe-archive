package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import java.io.File;

import app.mapsvoice.extension.settings.SettingsPage;

/**
 * Asks for {@link MusicAccess}: through the head unit's own ADB (BYD's Android has no screen for it), else on Android's
 * screen (phones, other head units), else with the command to run from a computer.
 */
final class MusicAccessPrompt {
    private static final String KEY_FILE = "mapsvoice_adb_key";
    /** Android needs a moment after the command. */
    private static final long GIVEN_WAIT_MS = 3_000;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private MusicAccessPrompt() {
    }

    /** [done] runs when the answer may have changed (main thread). */
    static void ask(Activity host, Runnable done) {
        if (host.isFinishing()) return;
        if (MusicAccess.given(host)) {
            given(host, done);
            return;
        }
        builder(host, "Let Maps see what's playing?",
                "Android calls this notification access. It is how Maps can follow the radio and unpatched music apps. Your notifications stay "
                        + "unread.\n\nIf the car asks \"Allow USB debugging?\", tap Allow.")
                .setPositiveButton(t("Continue"), (dialog, which) -> viaAdb(host, done))
                .setNegativeButton(t("Not now"), null)
                .show();
    }

    private static void viaAdb(Activity host, Runnable done) {
        final boolean[] left = new boolean[1];
        final AlertDialog waiting = builder(host, "Asking the car…", "If it asks \"Allow USB debugging?\", tap Allow.")
                .setNegativeButton(t("Cancel"), null)
                .setOnDismissListener(dialog -> left[0] = true)
                .show();
        final Context app = host.getApplicationContext();
        Thread thread = new Thread(() -> {
            Throwable error = null;
            String said = "";
            File key = new File(app.getFilesDir(), KEY_FILE);
            try {
                said = CarAdb.run(CarAdb.PORT, key, MusicAccess.command(app));
                for (long end = SystemClock.uptimeMillis() + GIVEN_WAIT_MS;
                     !MusicAccess.given(app) && SystemClock.uptimeMillis() < end; ) SystemClock.sleep(200);
            } catch (Throwable t) {
                error = t;
            }
            final boolean ok = MusicAccess.given(app);
            if (ok) CarAdb.forget(key);
            Log.i(NowPlaying.TAG, "notification access through ADB: " + (ok ? "given" : error != null ? error : "not given")
                    + (said.isEmpty() ? "" : ", it said: " + said));
            final Throwable problem = error;
            main.post(() -> {
                boolean cancelled = left[0];
                if (ok) NowPlaying.musicAccessChanged();
                if (host.isFinishing() || host.isDestroyed()) return;
                if (waiting.isShowing()) waiting.dismiss();
                if (ok) given(host, done);
                else if (!cancelled) byHand(host, done, problem);
            });
        }, "MapsMusicAccess");
        thread.setDaemon(true);
        thread.start();
    }

    /** ADB didn't do it: Android's own screen where there is one, and the command for a computer. */
    private static void byHand(Activity host, Runnable done, Throwable problem) {
        Intent screen = screen(host);
        boolean noAdb = problem instanceof CarAdb.Unreachable;
        if (noAdb && screen != null) {   // a phone, say
            open(host, screen, done);
            return;
        }
        String why = t(noAdb ? "This device's ADB isn't on. Turn on USB debugging in the developer options and try again."
                : problem instanceof CarAdb.NotAllowed ? "\"Allow USB debugging?\" wasn't allowed. Try again and tap Allow."
                : problem != null ? "ADB didn't answer as expected. Try again."
                : "Android didn't give the access. Some head units block it; then patch your music app with "
                        + "\"Live card: Now playing support\" instead.");
        final String command = "adb shell " + MusicAccess.command(host);
        AlertDialog.Builder dialog = builder(host, "Not allowed yet",
                t("{0}\n\nOr run this once from a computer:\n{1}", why, command))
                .setPositiveButton(t("Try again"), (d, which) -> ask(host, done))
                .setNegativeButton(t("Close"), null);
        if (screen != null) dialog.setNeutralButton(t("Open settings"), (d, which) -> open(host, screen, done));
        else dialog.setNeutralButton(t("Copy command"), (d, which) -> {
            ClipboardManager clipboard = host.getSystemService(ClipboardManager.class);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("ADB command", command));
        });
        dialog.show();
    }

    private static void given(Activity host, Runnable done) {
        Toast.makeText(host, t("Maps can see what's playing"), Toast.LENGTH_SHORT).show();
        NowPlaying.musicAccessChanged();
        done.run();
    }

    /** Android's screen for it: this app's own (Android 11 and newer), else the list of apps; null without one. */
    private static Intent screen(Context context) {
        if (Build.VERSION.SDK_INT >= 30) {
            Intent own = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                    .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                            MusicAccess.component(context).flattenToString());
            if (own.resolveActivity(context.getPackageManager()) != null) return own;
        }
        Intent list = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        return list.resolveActivity(context.getPackageManager()) != null ? list : null;
    }

    /** Opens it; back in Maps, [done] runs. */
    private static void open(Activity host, Intent screen, Runnable done) {
        try {
            host.startActivity(screen);
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "no settings screen for notification access", t);
            return;
        }
        Toast.makeText(host, t("Allow Maps here, then go back"), Toast.LENGTH_LONG).show();
        final Application app = host.getApplication();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (activity != host) return;
                app.unregisterActivityLifecycleCallbacks(this);
                NowPlaying.musicAccessChanged();
                done.run();
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (activity == host) app.unregisterActivityLifecycleCallbacks(this);
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        });
    }

    private static AlertDialog.Builder builder(Activity host, String title, String message) {
        return new AlertDialog.Builder(host, SettingsPage.alertTheme(host)).setTitle(t(title)).setMessage(t(message));
    }
}
