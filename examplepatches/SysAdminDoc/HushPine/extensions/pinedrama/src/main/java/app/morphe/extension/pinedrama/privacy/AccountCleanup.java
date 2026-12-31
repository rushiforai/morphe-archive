/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.privacy;

import android.app.ActivityManager;
import android.content.Context;

import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.Executor;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.SignedInUser;
import app.morphe.extension.pinedrama.privacy.AccountCleanupSources.Kind;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.End;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Failure;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Outcome;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Source;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.preference.SettingsActionBanner;

/**
 * Runs one of the Privacy page's removals: a countdown with Cancel, then the removal in the
 * background, then the count it reached.
 *
 * <p>The countdown has no dialog. It's the chance to back out, so it has to be seen to the end:
 * if its banner is tapped away, replaced or the settings window closes, nothing starts. The run
 * itself shows a {@link CleanupBox} with its count, Cancel and a log (Hushfeed #650), and waits
 * whenever PineDrama isn't on screen. Only one removal runs at a time.</p>
 */
public final class AccountCleanup {
    static final int COUNTDOWN_SECONDS = 5;

    private static final Object LOCK = new Object();
    /** The run in progress or counting down, or null. */
    private static Run active;
    /** The box of the last run that ended with its box on screen, closed when the next one starts. */
    private static CleanupBox lastBox;

    /** Stand-ins for a test: PineDrama's services, the waits, and where a run's thread comes from. */
    static volatile AccountCleanupSources.Services servicesForTests;
    static volatile CleanupRunner.Pacer pacerForTests;
    static volatile Executor executorForTests;

    private AccountCleanup() {
    }

    /** Starts the countdown for {@code kind}, or says why it can't. */
    public static void start(Context context, Kind kind) {
        Utils.runOnMainThreadNowOrLater(() -> begin(context, kind));
    }

    /**
     * Whether PineDrama is on screen. Its network layer drops the requests a removal sends once
     * the app has been in the background a minute (TikTok 48.1.3's background request filter,
     * which PineDrama shares), so a run waits while it isn't, screen off included (Hushfeed #650).
     */
    static boolean onScreen() {
        ActivityManager.RunningAppProcessInfo state = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(state);
        return state.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
    }

    /** PineDrama's services, or a test's stand-ins. */
    static AccountCleanupSources.Services services() {
        AccountCleanupSources.Services services = servicesForTests;
        return services != null ? services : AccountCleanupSources.PINEDRAMA;
    }

    private static void background(Runnable work) {
        Executor executor = executorForTests;
        if (executor != null) {
            executor.execute(work);
            return;
        }
        Thread thread = new Thread(work, "HushPine account cleanup");
        thread.setDaemon(true);
        thread.start();
    }

    private static void begin(Context context, Kind kind) {
        String owner = SignedInUser.id();
        if (owner == null) {
            SettingsActionBanner.showNotice(context, L10n.t(context, "Sign in to PineDrama first"));
            return;
        }
        Run run;
        synchronized (LOCK) {
            if (active != null) {
                Run running = active;
                // A countdown is on screen with its own Cancel. A running removal brings its box
                // back, or gets a Stop here when the box can't show.
                if (running.launched()) {
                    CleanupBox box = running.box;
                    if (box == null || !box.show(context)) {
                        SettingsActionBanner.showAction(context, L10n.t(context, "A removal is already running"),
                                L10n.t(context, "Stop"), running::stop, null);
                    }
                }
                return;
            }
            run = new Run(context, owner, kind);
            active = run;
        }
        CleanupBox last = lastBox;
        lastBox = null;
        if (last != null) last.close();
        run.tick(COUNTDOWN_SECONDS);
    }

    /** Whether a removal is counting down or running. */
    public static boolean running() {
        synchronized (LOCK) {
            return active != null;
        }
    }

    private static void finished(Run run) {
        synchronized (LOCK) {
            if (active == run) active = null;
        }
    }

    /** The countdown, and with a date range a line under it saying which items go (Hushfeed #598). */
    static String countdownText(Context context, Kind kind, int seconds, CleanupRange range) {
        if (range.everything()) return countdownText(context, kind, seconds);
        String first;
        switch (kind) {
            case REPOSTS:
                first = L10n.f(context, "Removing reposts in %1$d", seconds);
                break;
            case NOTIFICATIONS:
                first = L10n.f(context, "Removing notifications in %1$d", seconds);
                break;
            default:
                first = L10n.f(context, "Removing Favorites in %1$d", seconds);
                break;
        }
        return first + "\n" + range.countdownLine(context, kind);
    }

    static String countdownText(Context context, Kind kind, int seconds) {
        switch (kind) {
            case REPOSTS:
                return L10n.f(context, "Removing all reposts in %1$d", seconds);
            case NOTIFICATIONS:
                return L10n.f(context, "Removing all notifications in %1$d", seconds);
            default:
                return L10n.f(context, "Clearing Favorites in %1$d", seconds);
        }
    }

    static String progressText(Context context, Kind kind, int count) {
        switch (kind) {
            case REPOSTS:
                return L10n.f(context, "Reposts removed: %1$d", count);
            case NOTIFICATIONS:
                return L10n.f(context, "Notifications removed: %1$d", count);
            default:
                return L10n.f(context, "Favorites removed: %1$d", count);
        }
    }

    /**
     * The run box's log line for one item (Hushfeed #650): what it is (a video's caption, or its
     * id when the list gave nothing better) with its date, and what became of it. Null for an item
     * a date range left for its date, which would only crowd the log; the box counts it as
     * checked all the same.
     */
    static String logLine(Context context, Outcome outcome, String id, String label, long seconds, int code) {
        String what = label == null ? id : CleanupBox.quoted(label);
        if (seconds > 0) {
            what += " (" + DateFormat.getDateInstance(DateFormat.MEDIUM, L10n.shownLocale(context))
                    .format(new Date(seconds * 1000L)) + ")";
        }
        switch (outcome) {
            case REMOVED:
                return L10n.f(context, "Removed: %1$s", what);
            case SKIPPED:
                return L10n.f(context, "Skipped %1$s: %2$s", what, code != 0
                        ? L10n.f(context, "PineDrama refused it (code %1$d)", code)
                        : L10n.t(context, "PineDrama refused it"));
            case NO_DATE:
                return L10n.f(context, "Left %1$s: no date", what);
            default:
                return null;
        }
    }

    /**
     * The last word with the items PineDrama wouldn't remove one by one, which the run went past
     * (Hushfeed #557). With none skipped it's the same as {@link #endText(Context, End, int)}.
     */
    static String endText(Context context, End end, int count, int skipped) {
        if (skipped <= 0) return endText(context, end, count);
        switch (end) {
            case DONE:
                return L10n.f(context, "Done. %1$d removed, %2$d skipped.", count, skipped);
            case STOPPED:
                return L10n.f(context, "Stopped. %1$d removed, %2$d skipped.", count, skipped);
            case REFUSED:
                return L10n.f(context, "PineDrama refused. %1$d removed, %2$d skipped.", count, skipped);
            case NETWORK:
                return L10n.f(context, "Network error. %1$d removed, %2$d skipped.", count, skipped);
            default:
                return L10n.t(context, "Not available on this PineDrama version");
        }
    }

    /**
     * As above, with a line for the items a date range left because their list gave no time
     * (Hushfeed #598). With none it's the same.
     */
    static String endText(Context context, End end, int count, int skipped, int undated) {
        String text = endText(context, end, count, skipped);
        if (undated <= 0 || end == End.UNSUPPORTED) return text;
        return text + "\n" + L10n.quantity(context, undated, "Skipped one with no date",
                "Skipped %1$s with no date", String.valueOf(undated));
    }

    static String endText(Context context, End end, int count) {
        switch (end) {
            case DONE:
                return count == 0 ? L10n.t(context, "Nothing to remove")
                        : L10n.f(context, "Done. %1$d removed.", count);
            case STOPPED:
                return L10n.f(context, "Stopped. %1$d removed.", count);
            case REFUSED:
                return L10n.f(context, "PineDrama refused. %1$d removed.", count);
            case NETWORK:
                return L10n.f(context, "Network error. %1$d removed.", count);
            default:
                return L10n.t(context, "Not available on this PineDrama version");
        }
    }

    /** One removal, from its countdown to its last word. */
    private static final class Run {
        private final WeakReference<Context> context;
        /** For text once the settings window is gone; never a screen. */
        private final Context application;
        private final String owner;
        private final Kind kind;
        /** The date range, read once as the countdown starts so the run takes what it said. */
        private final CleanupRange range;
        private final Runnable cancel = this::cancel;
        private final Runnable stop = this::stop;
        private volatile CleanupRunner runner;
        /** The running removal's box, from launch on; main thread. */
        CleanupBox box;
        private boolean cancelled;

        Run(Context context, String owner, Kind kind) {
            this.context = new WeakReference<>(context);
            this.owner = owner;
            Context app = context.getApplicationContext();
            this.application = app != null ? app : context;
            this.kind = kind;
            this.range = CleanupRange.saved();
        }

        private Context ui() {
            Context shown = context.get();
            return shown != null ? shown : application;
        }

        void tick(int seconds) {
            if (cancelled) return;
            Context ui = ui();
            // The first second puts the banner up; after that the countdown only goes on while
            // its banner is still in sight, so a run never starts unseen.
            boolean first = seconds == COUNTDOWN_SECONDS;
            if (!first && !SettingsActionBanner.showingProgressOf(cancel)) {
                cancelled = true;
                finished(this);
                return;
            }
            if ((first || seconds == 0) && !owner.equals(SignedInUser.id())) {
                if (!first) SettingsActionBanner.dismissProgress(cancel);
                cancel();
                return;
            }
            if (seconds == 0) {
                launch();
                return;
            }
            String text = countdownText(ui, kind, seconds, range);
            if (!SettingsActionBanner.showProgress(ui, text, L10n.t(ui, "Cancel"), cancel, first)) {
                cancelled = true;
                finished(this);
                return;
            }
            Utils.runOnMainThreadDelayed(() -> tick(seconds - 1), 1_000L);
        }

        private void cancel() {
            if (cancelled || runner != null) return;
            cancelled = true;
            finished(this);
            SettingsActionBanner.showNotice(ui(), L10n.t(ui(), "Cancelled"));
        }

        boolean launched() {
            return runner != null;
        }

        void stop() {
            CleanupRunner started = runner;
            if (started != null) {
                started.stop();
            } else {
                cancel();
            }
        }

        private void launch() {
            Source source;
            try {
                source = AccountCleanupSources.sourceFor(kind, services());
            } catch (Failure failure) {
                end(failure.end(), 0);
                return;
            }
            CleanupBox shown = new CleanupBox(kind, stop);
            box = shown;
            CleanupRunner.Listener heard = new CleanupRunner.Listener() {
                @Override
                public void removed(int count) {
                    Utils.runOnMainThread(() -> {
                        shown.removed(count);
                        // The banner a run falls back on when its box can't show.
                        Context ui = ui();
                        SettingsActionBanner.showProgress(ui, progressText(ui, kind, count),
                                L10n.t(ui, "Stop"), stop, false);
                    });
                }

                @Override
                public void item(String id, String label, Outcome outcome, long seconds, int code) {
                    Utils.runOnMainThread(() -> shown.checked(logLine(ui(), outcome, id, label, seconds, code)));
                }

                @Override
                public void away() {
                    Logger.printInfo(() -> "Account cleanup " + kind + " waits for PineDrama to be on screen");
                    Utils.runOnMainThread(() -> shown.note(L10n.t(ui(), "Paused while PineDrama wasn't on screen")));
                }
            };
            CleanupRunner.Pacer pacer = pacerForTests;
            CleanupRunner started = new CleanupRunner(source,
                    pacer != null ? pacer : new CleanupRunner.LockPacer(), new Random(), heard,
                    range.everything() ? null : range, AccountCleanup::onScreen);
            runner = started;
            Context ui = ui();
            // The countdown's banner gives way to the box, or to a banner with Stop when the box
            // can't show.
            SettingsActionBanner.dismissProgress(cancel);
            if (!shown.show(ui)) {
                SettingsActionBanner.showProgress(ui, progressText(ui, kind, 0), L10n.t(ui, "Stop"), stop, true);
            }
            Runnable work = () -> {
                End end;
                try {
                    end = started.run();
                } catch (Throwable unexpected) {
                    Logger.printException(() -> "Account cleanup stopped on an error", unexpected);
                    end = End.UNSUPPORTED;
                }
                End result = end;
                String refusal = started.lastRefusal();
                // What PineDrama answered goes in the log, so a report shows why a run stopped.
                Logger.printInfo(() -> "Account cleanup " + kind + " ended " + result
                        + " after " + started.removed()
                        + (started.skipped() > 0 ? ", " + started.skipped() + " skipped" : "")
                        + (range.everything() ? "" : ", range " + range.saveText()
                        + ", " + started.undated() + " with no time")
                        + (refusal != null ? " (" + refusal + ")" : ""));
                Utils.runOnMainThread(() -> {
                    if (refusal != null && (result == End.REFUSED || result == End.NETWORK)) {
                        shown.note(L10n.f(ui(), "PineDrama's answer: %1$s", refusal));
                    }
                    end(result, started.removed(), started.skipped(), started.undated());
                });
            };
            background(work);
        }

        private void end(End end, int count) {
            end(end, count, 0, 0);
        }

        private void end(End end, int count, int skipped, int undated) {
            finished(this);
            SettingsActionBanner.dismissProgress(stop);
            Context ui = ui();
            String text = end == End.STOPPED && count == 0 && skipped == 0 && SignedInUser.id() == null
                    ? L10n.t(ui, "Sign in to PineDrama first") : endText(ui, end, count, skipped, undated);
            // The box says it where the run was watched, and stays until it's closed.
            CleanupBox shown = box;
            if (shown != null && shown.end(text)) {
                lastBox = shown;
                return;
            }
            notice(ui, text);
        }
    }

    /**
     * A notice in the settings window when it's open, a toast anywhere else, one toast for each
     * line so none is cut off.
     */
    private static void notice(Context ui, String text) {
        if (text.indexOf('\n') < 0 || SettingsActionBanner.isOpen(ui)) {
            SettingsActionBanner.showNotice(ui, text);
            return;
        }
        for (String line : text.split("\n")) Utils.showToastShort(line);
    }

    static void resetForTests() {
        synchronized (LOCK) {
            active = null;
        }
        CleanupBox last = lastBox;
        lastBox = null;
        if (last != null) last.close();
        servicesForTests = null;
        pacerForTests = null;
        executorForTests = null;
    }
}
