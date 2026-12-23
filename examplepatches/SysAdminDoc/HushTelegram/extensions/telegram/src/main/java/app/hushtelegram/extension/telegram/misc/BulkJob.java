/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import android.widget.Button;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;

/**
 * A long job for Telegram's server, such as deleting every message you sent in a group. It sends one
 * request at a time with a pause after each, and ends at the first flood wait, refusal or silence.
 * A small window shows how far it got, with Stop and Hide. Only one job runs at a time, and it's
 * never picked up again after the app closes.
 */
final class BulkJob implements Runnable {
    /** How a job came to its end. */
    enum End { DONE, STOPPED, WAIT, REFUSED, SILENT, ACCOUNT, FAILED }

    /** What a job does. Everything but {@link #progress} runs on the job's own thread. */
    interface Work {
        /** Whether the account it was started for is still the one signed in there. Asked before every request. */
        boolean sameAccount() throws Exception;

        /** Sends one request. How many of the job's things it finished, or -1 when none are left. */
        int step() throws Exception;

        /** How far the job is, in words. Short enough for a toast. */
        String progress(int done, int total);

        /** What to say of the ones that were left when the job came to its own end, or null. */
        String leftover();

        /** Runs once when the job is over, however it ended. */
        void over(int done) throws Exception;
    }

    /** The pause after each request. A test shortens it. */
    static volatile long pauseMs = 1_000L;

    private static volatile BulkJob current;

    private final String family;
    private final String title;
    private final Work work;
    private final int total;
    private volatile int done;
    private volatile boolean stop;
    private volatile End end;
    /** The window showing the job, on the main thread only. */
    private AlertDialog window;

    BulkJob(String family, String title, int total, Work work) {
        this.family = family;
        this.title = title;
        this.total = total;
        this.work = work;
    }

    /** The job going on now, or null. */
    static BulkJob current() {
        return current;
    }

    /** Starts [job] unless another is going on, and shows it, or the one going on, over [context]. Main thread. */
    static void start(BulkJob job, Context context) {
        BulkJob going = current;
        if (going == null) {
            current = going = job;
            Thread thread = new Thread(job, "HushTelegram bulk job");
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.start();
        }
        going.show(context);
    }

    /** Has the job end after the request that's out. */
    void stop() {
        stop = true;
    }

    int done() {
        return done;
    }

    End end() {
        return end;
    }

    @Override public void run() {
        End how = End.FAILED;
        try {
            how = goThrough();
        } finally {
            try {
                work.over(done);
            } catch (Throwable failure) {
                HookStatus.threw(family, "bulk job's end", failure);
            }
            end = how;
            Utils.runOnMainThread(this::say);
            current = null;
        }
    }

    private End goThrough() {
        try {
            while (true) {
                if (stop) return End.STOPPED;
                if (!work.sameAccount()) return End.ACCOUNT;
                int step = work.step();
                if (step < 0) return End.DONE;
                if (step > 0) {
                    done += step;
                    Utils.runOnMainThread(this::refresh);
                }
                for (long left = pauseMs; left > 0 && !stop; left -= 100) Thread.sleep(Math.min(left, 100));
            }
        } catch (ServerCall.Refused refused) {
            HookStatus.counted(family, "bulk job refused");
            return refused.asksToWait() ? End.WAIT : End.REFUSED;
        } catch (ServerCall.Silent silent) {
            return End.SILENT;
        } catch (Throwable failure) {
            HookStatus.threw(family, "bulk job", failure);
            return End.FAILED;
        }
    }

    private String progress() {
        return work.progress(done, Math.max(done, total));
    }

    /** Why it ended before its time, or null when there's nothing to add. */
    private String why() {
        switch (end) {
            case WAIT: return L10n.t("Telegram asked to wait. Try again later.");
            case REFUSED: return L10n.t("Telegram refused, so it stopped there.");
            case SILENT: return L10n.t("Telegram didn't answer, so it stopped there.");
            case ACCOUNT: return L10n.t("The account changed, so it stopped there.");
            case FAILED: return L10n.t("Something went wrong, so it stopped there.");
            case DONE: return done < total ? work.leftover() : null;
            default: return null;
        }
    }

    private void show(Context context) {
        if (showing()) return;
        Activity activity = activity(context);
        if (activity == null || activity.isFinishing()) return;
        window = Utils.dialogBuilder(activity)
                .setTitle(title)
                .setMessage(progress())
                .setPositiveButton(L10n.t("Stop"), (shown, which) -> stop())
                .setNegativeButton(L10n.t("Hide"), null)
                .show();
        if (end != null) say();
    }

    private boolean showing() {
        AlertDialog shown = window;
        if (shown == null || !shown.isShowing()) return false;
        // A window that went with its screen never hears it closed.
        Activity activity = activity(shown.getContext());
        return activity != null && !activity.isDestroyed();
    }

    private void refresh() {
        if (showing() && end == null) window.setMessage(progress());
    }

    /** How far it got and why it ended: in the window while that's open, or else in a toast each. */
    private void say() {
        String why = why();
        if (!showing()) {
            Utils.showToastLong(progress());
            if (why != null) Utils.showToastLong(why);
            return;
        }
        window.setMessage(why == null ? progress() : progress() + "\n\n" + why);
        Button stop = window.getButton(AlertDialog.BUTTON_POSITIVE);
        if (stop != null) stop.setVisibility(View.GONE);
        Button hide = window.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (hide != null) hide.setText(L10n.t("Close"));
    }

    /** The activity [context] belongs to, or null. */
    static Activity activity(Context context) {
        for (Context at = context; at instanceof ContextWrapper; at = ((ContextWrapper) at).getBaseContext()) {
            if (at instanceof Activity) return (Activity) at;
        }
        return null;
    }
}
