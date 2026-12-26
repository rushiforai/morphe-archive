/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.privacy;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily.Capability;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Tumblr's own event log, its "Kraken" events: screen views, impressions, sessions, tab switches,
 * taps on blog names, long presses on photos and the like. Its LittleSister tracker queues them on
 * the phone and posts them in batches to {@code ls.srvcs.tumblr.com/services/bblog}. While Disable
 * analytics is on they stay on the phone:
 *
 * <ul>
 *   <li>{@link #dropEvent} is asked first where Tumblr queues an event. True drops it, so the
 *   queue doesn't grow.</li>
 *   <li>{@link #holdUpload} is asked first where a batch is posted. True posts nothing, so events
 *   queued before the switch went on stay where they are. A skipped post schedules nothing: the
 *   queue's own timer just finds nothing to do next time.</li>
 * </ul>
 *
 * <p>Both read the switch on every call, so it takes hold at once, and with it off Tumblr's own
 * code runs as it was. Until HushTumblr's settings are ready they answer false: naming a setting
 * or a capability before then opens the preferences with no context and breaks the class for the
 * rest of the process.
 */
public final class KrakenEvents {
    /** What the diagnostic report counts. Fixed text only. */
    static final String DROPPED = "Tumblr event dropped";
    static final String HELD = "Tumblr event upload skipped";

    private KrakenEvents() {
    }

    /** Asked first where Tumblr queues an event. True drops the event. */
    public static boolean dropEvent() {
        return kept(DROPPED);
    }

    /** Asked first where Tumblr posts a batch of events. True posts nothing. */
    public static boolean holdUpload() {
        return kept(HELD);
    }

    private static boolean kept(String what) {
        HookStatus.invoked(FamilyNames.DISABLE_ANALYTICS);
        try {
            if (!Utils.settingsReady() || !Capability.KRAKEN_EVENTS.installed() || !Settings.DISABLE_ANALYTICS.get()) return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, what, failure);
            return false;
        }
        HookStatus.counted(FamilyNames.DISABLE_ANALYTICS, what);
        return true;
    }
}
