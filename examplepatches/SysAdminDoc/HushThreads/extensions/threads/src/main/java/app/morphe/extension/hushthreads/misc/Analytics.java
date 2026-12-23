/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.morphe.extension.hushthreads.misc;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.hushthreads.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;

/**
 * Points Threads' analytics uploads at an address that answers nothing.
 *
 * <p>Threads builds the address it posts its event logs to in three places: the Pigeon logger's
 * URL ({@code /logging_client_events}, or {@code /pigeon_nest} for its batches), the
 * graph.facebook.com event endpoint, and the analytics endpoint of the MQTT client's settings.
 * Each passes the address it built through {@link #endpoint}, and while the switch is on the
 * upload goes to the loopback address on a port nothing listens on, so it fails at once on the
 * phone itself. Nothing else changes, so the requests Threads needs to work are left alone.
 *
 * <p>Those are the addresses the app's own uploader posts to. Meta's native event queue can also be
 * told, by a server flag that's off as shipped, to send by itself to an address inside the library,
 * which never comes through here. While the switch is on both flags keep the answers Threads ships
 * with: {@link #appUploader} stays, and {@link #nativeUploads} isn't turned on.
 */
public final class Analytics {
    private Analytics() {}

    /** Reuse the existing early exit. Never change the app's stored scheduled flag. */
    public static boolean skipBatchAlarm(boolean alreadyScheduled) {
        HookStatus.invoked(FamilyNames.SKIP_BATCH_ALARM);
        if (alreadyScheduled) return true;
        try {
            String why = alarmStaysBecause();
            if (why != null) {
                HookStatus.counted(FamilyNames.SKIP_BATCH_ALARM, "left the batch alarm to Threads: " + why);
                return false;
            }
        } catch (Throwable unavailable) {
            HookStatus.threw(FamilyNames.SKIP_BATCH_ALARM, "switch read", unavailable);
            return false;
        }
        HookStatus.counted(FamilyNames.SKIP_BATCH_ALARM, "batch alarm skipped");
        return true;
    }

    /** Why Threads sets its batch alarm now, or null when it's skipped. Reads no setting before they're ready. */
    private static String alarmStaysBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (HushThreadsPause.isPaused()) return "HushThreads paused";
        if (!SettingsStatus.disableAnalytics() || (SettingsStatus.analyticsAddressMask() & 7) != 7) {
            return "an upload address isn't covered";
        }
        return Settings.DISABLE_ANALYTICS.get() ? null : "switch off";
    }

    /** Where an upload goes while the switch is on: this phone, on a port nothing listens on. */
    static final String NOWHERE = "https://127.0.0.1:1/";

    /**
     * Injected where Threads has built an analytics upload address. Answers {@link #NOWHERE}, or
     * the address as it came while the switch is off, HushThreads is paused or the settings aren't
     * ready yet. Never throws.
     */
    public static String endpoint(String url) {
        if (!on()) return url;
        HookStatus.counted(FamilyNames.DISABLE_ANALYTICS, "upload address replaced");
        return NOWHERE;
    }

    /**
     * Injected where Threads decides whether its event queue gets the app's own uploader, with the
     * server flag it decides on. True while the switch is on, so the queue keeps posting to an
     * address {@link #endpoint} answered. Never throws.
     */
    public static boolean appUploader(int wanted) {
        if (wanted != 0) return true;
        if (!on()) return false;
        HookStatus.counted(FamilyNames.DISABLE_ANALYTICS, "app uploader kept");
        return true;
    }

    /**
     * Injected right before Threads tells native code to send the event queue itself. False while
     * the switch is on, and Threads goes on as it does with that server flag off. Never throws.
     */
    public static boolean nativeUploads() {
        if (!on()) return true;
        HookStatus.counted(FamilyNames.DISABLE_ANALYTICS, "native upload kept off");
        return false;
    }

    private static boolean on() {
        HookStatus.invoked(FamilyNames.DISABLE_ANALYTICS);
        try {
            return Utils.settingsReady() && Settings.DISABLE_ANALYTICS.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, "switch read", t);
            return false;
        }
    }
}
