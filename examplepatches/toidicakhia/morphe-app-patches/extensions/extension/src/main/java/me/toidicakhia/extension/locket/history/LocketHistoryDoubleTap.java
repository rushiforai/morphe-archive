/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.app.Activity;
import android.os.SystemClock;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.widget.LocketWidgetTap;

/** Double-tap a friend's Locket in History to send a yellow heart, like the widget does. */
public final class LocketHistoryDoubleTap {
    private static final String TAG = "LocketHistoryDoubleTap";
    /** A burst of taps on one Locket is one heart. */
    static final long REPEAT_MS = 2000L;

    private static String lastUid = "";
    private static long lastAt;

    private LocketHistoryDoubleTap() {}

    /** Hook: the photo box of a History card, with the Locket it shows. */
    @SuppressWarnings("unused")
    public static Object photo(Object modifier, Object moment) {
        try {
            LocketComposeBridge.observeHistoryTick();
            if (!LocketSettings.HISTORY_DOUBLE_TAP.isActive()) {
                return modifier;
            }
            LocketHistoryMoment shown = LocketHistoryBridge.extractMomentFromWl7(moment);
            if (!canReact(shown)) {
                return modifier;
            }
            return LocketComposeBridge.doubleClickable(modifier, () -> onDoubleTap(shown.uid));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Double-tap unavailable for this Locket", error);
            return modifier;
        }
    }

    static boolean canReact(LocketHistoryMoment moment) {
        return moment != null && !moment.isOwn && LocketWidgetTap.isMomentUid(moment.uid);
    }

    private static void onDoubleTap(String uid) {
        Activity activity = LocketExtraEntry.getResumedActivity();
        if (activity != null && LocketSettings.HISTORY_DOUBLE_TAP.isActive()
                && accept(uid, SystemClock.uptimeMillis())) {
            LocketWidgetTap.sendHeartFromHistory(activity, uid);
        }
    }

    static boolean accept(String uid, long now) {
        if (uid.equals(lastUid) && now - lastAt < REPEAT_MS) {
            return false;
        }
        lastUid = uid;
        lastAt = now;
        return true;
    }
}
