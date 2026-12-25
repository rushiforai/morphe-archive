package app.mapsvoice.extension;

import android.content.Context;
import android.content.pm.PackageInstaller;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "Install apps" (Files): keeps Files from cancelling an install the user has just confirmed.
 * <p>
 * Files installs an APK with an installer session, and cancels it ("Canceling…") when the system's "Do you want to
 * install this app?" screen closes with any result but OK. Android's own installer never gives that result: on Install
 * it tells the session "accepted" and closes, which counts as "cancelled". When the user says no, it tells the session,
 * and Files gets that as the install's own status, so the screen's result isn't needed.
 * <p>
 * Only a screen that closed without an answer (for example, installs from Files not allowed) leaves the session
 * waiting: after {@link #WAIT_MS}, such a session is cancelled as Files would have.
 */
@SuppressWarnings("unused")
public final class FilesInstall {
    private static final String TAG = "FilesInstall";
    private static final long WAIT_MS = 10_000;
    /** A session waiting for an answer is at 0.8 (all copied); once accepted, it goes on from there. */
    private static final float WAITING = 0.85f;

    private FilesInstall() {
    }

    /** In place of Files' cancel, when the confirmation screen closed without OK. [installer]: Files' own installer. */
    public static void confirmationClosed(Object installer) {
        try {
            Set<Integer> waiting = waiting();
            Log.i(TAG, "confirmation closed, waiting sessions: " + waiting);
            if (waiting.isEmpty()) return;
            new Handler(Looper.getMainLooper()).postDelayed(() -> checkAnswered(installer, waiting), WAIT_MS);
        } catch (Throwable t) {
            Log.w(TAG, "could not check the install", t);
        }
    }

    private static void checkAnswered(Object installer, Set<Integer> before) {
        try {
            // Files drops its older sessions when it starts another install: that one isn't in [before].
            Set<Integer> waiting = waiting();
            waiting.retainAll(before);
            if (waiting.isEmpty()) return;
            Log.i(TAG, "no answer from the installer, cancelling " + waiting);
            cancel(installer);
        } catch (Throwable t) {
            Log.w(TAG, "could not cancel the install", t);
        }
    }

    private static List<PackageInstaller.SessionInfo> sessions() throws ReflectiveOperationException {
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        return context.getPackageManager().getPackageInstaller().getMySessions();
    }

    /** Files' install sessions that nobody has accepted (or refused: those are gone). */
    private static Set<Integer> waiting() throws ReflectiveOperationException {
        Set<Integer> waiting = new HashSet<>();
        for (PackageInstaller.SessionInfo session : sessions()) {
            if (session.getProgress() < WAITING) waiting.add(session.getSessionId());
        }
        return waiting;
    }

    // The storage screen, locked while it installs an app.

    private static final long CHECK_MS = 1_500;
    /** The storage screen locked by an install that hasn't been unlocked yet. */
    private static java.lang.ref.WeakReference<Object> locked = new java.lang.ref.WeakReference<>(null);

    /**
     * Injection point: the storage screen locked itself (no long-press, no menus) because an install started. Files
     * unlocks it when the screen hears that the install ended, but the progress bar hears it too, and if it is first
     * it resets the state: the screen then stays locked until it is opened again. So the install is also watched here.
     */
    public static void screenLocked(Object screen) {
        locked = new java.lang.ref.WeakReference<>(screen);
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            private int ended;

            @Override
            public void run() {
                try {
                    if (locked.get() != screen) return;
                    ended = sessions().isEmpty() ? ended + 1 : 0;
                    if (ended < 2) {
                        handler.postDelayed(this, CHECK_MS);
                        return;
                    }
                    Log.i(TAG, "install ended, unlocking the storage screen");
                    unlock(screen);
                } catch (Throwable t) {
                    Log.w(TAG, "could not unlock the storage screen", t);
                }
            }
        }, 2 * CHECK_MS);
    }

    /** Injection point: the storage screen is locked or unlocked, by anything. */
    public static void lockChanged(Object screen) {
        if (locked.get() == screen) locked.clear();
    }

    /** Unlocks the storage screen, as Files does. Its body is written by the patch. */
    private static void unlock(Object screen) {
        throw new UnsupportedOperationException("not patched");
    }

    /** Files' own cancel. Its body is written by the patch. */
    private static void cancel(Object installer) {
        throw new UnsupportedOperationException("not patched");
    }
}
