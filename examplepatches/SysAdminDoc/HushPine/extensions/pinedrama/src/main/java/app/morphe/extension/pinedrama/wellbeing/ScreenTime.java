/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.wellbeing;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.playback.PausePlayback;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

/**
 * Where the Screen time patch reaches the rest of Screen time: PineDrama and its main activity
 * starting, and a video playing.
 */
public final class ScreenTime {
    /**
     * The most often a playing video asks whether the budget has run out. The player reports
     * several times a second, and a budget is counted in minutes.
     */
    static final long CLAIM_EVERY_MS = 1_000L;

    private static volatile long lastClaimAskedAt = Long.MIN_VALUE / 2;

    private ScreenTime() {
    }

    /**
     * Called from the application's attachBaseContext, before any screen exists. The hold, the
     * feed lock, the fade and the idle wait all follow PineDrama's screens, and the main activity
     * alone can't start that: after Android closes PineDrama in the background, opening it again
     * brings the episode that was playing straight back, and there's no main activity under it.
     *
     * <p>Nothing here reads a setting. The extension's context is there by now, but PineDrama has
     * barely started. Only the main process plays videos, so the others are left as they are.
     */
    public static void onApplication(Context context) {
        try {
            if (!(context instanceof Application) || !Utils.isMainProcess(context)) return;
            Application application = (Application) context;
            // First, so the others find the new screen in front when they're told about it.
            Utils.followActivities(application);
            IdleLeave.follow(application);
            PausePlayback.follow(application);
        } catch (Throwable failure) {
            Logger.printInfo(() -> "Screen time could not follow PineDrama's screens: " + failure);
        }
    }

    /**
     * Called at the start of the main activity's onCreate. Android hands a saved state back when
     * it builds PineDrama's screen again, and the intent then is the one from the first start, so
     * only a start without one can be a link's.
     */
    public static void onMainActivityCreate(Activity activity, Bundle state) {
        try {
            IdleLeave.onMainActivityCreate(activity);
            if (state == null && activity != null) FeedLock.onNewIntent(activity.getIntent());
            PausePlayback.install(activity, state);
        } catch (Throwable failure) {
            Logger.printException(() -> "Screen time could not follow the main activity", failure);
        }
    }

    /**
     * Called with the id of the video the player is playing, several times a second. It's the only
     * signal that arrives while a video plays, so it's the only thing that can measure how long
     * the feed has been running.
     */
    public static void onPlaying(String awemeId) {
        if (!SettingsStatus.screenTimeEnabled) return;
        SessionBudget.noteWatching();
        // The budget can run out halfway through a video, or be spent already once the reader
        // lowers it, and the notice and the hold are due then: left to the next video change, a
        // long or looping one played on past the budget. claimNotice answers once per spent
        // budget and re-arms itself when a raised budget puts the reader under it again.
        // Only while a budget counts: with none set there is nothing to run out, and the video
        // change still asks, which is what lets a removed budget's hold go.
        if (SessionBudget.isCounting()) {
            long now = SessionBudget.now();
            if (now - lastClaimAskedAt >= CLAIM_EVERY_MS || now < lastClaimAskedAt) {
                lastClaimAskedAt = now;
                if (SessionBudget.claimNotice()) SessionBudgetNotice.show(awemeId);
            }
        }
        SessionLockOverlay.ensureRunning();
        // Both follow the budget rather than a clock of their own, so they're redrawn from the
        // same signal that measures it. Off, which is the default, each returns on its setting
        // before it looks at anything.
        HoldRamp.sync();
        BudgetCue.sync();
    }

    /** Called when another video becomes the current one, or null when none is. */
    public static void onVideoChanged(String awemeId) {
        if (!SettingsStatus.screenTimeEnabled) return;
        SessionBudget.noteVideo(awemeId);
        // Before the budget is asked: a last video being finished ends when another comes
        // up, and the one that just came up may be the one that spends the budget.
        FinishLastVideo.onVideoChanged(awemeId);
        if (SessionBudget.claimNotice()) SessionBudgetNotice.show(awemeId);
        // Checked where the day's own notice is checked, on the video change rather than on
        // the progress callback: the reminder is measured in watched minutes but it should
        // arrive between videos rather than over one.
        SessionBudgetNotice.showIntervalNoticeIfDue();
    }

    static void resetForTests() {
        lastClaimAskedAt = Long.MIN_VALUE / 2;
    }
}
