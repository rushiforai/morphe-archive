package app.template.extension.fotmob;

import android.content.Context;

import java.util.Calendar;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.QuietHours;

/**
 * "Quiet hours" (2026-12-24): patched in right after FotMob reads its own "mute all alerts" setting, in the push
 * dispatcher and in the live update worker. Quiet hours answer like that setting, so FotMob itself drops the alert.
 */
@SuppressWarnings("unused")
public final class QuietAlerts {
    static final String FEATURE_ID = "fotmob.quiet_hours";

    private QuietAlerts() {
    }

    /** {@code muted} is FotMob's own answer. QuietHours never throws and is false on any doubt. */
    public static boolean muted(boolean muted) {
        return muted || QuietHours.active(FEATURE_ID);
    }

    /**
     * The same for the live match notification. Muted alerts end FotMob's worker until the user unmutes them; the end
     * of the quiet hours is no such moment, so the worker is asked to look again right after it.
     */
    public static boolean mutedLive(boolean muted) {
        if (muted) return true;
        if (!QuietHours.active(FEATURE_ID)) return false;
        try {
            int[] range = QuietHours.of(HevalSettings.getHidden(FEATURE_ID));
            Context context = AppContext.currentApplication();
            if (range != null && context != null) wakeUp(context, secondsUntil(range[1], Calendar.getInstance()), null);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
        return true;
    }

    /** From {@code now} to a few seconds after the next time the clock shows {@code minute} (of the day). */
    static long secondsUntil(int minute, Calendar now) {
        Calendar end = (Calendar) now.clone();
        end.set(Calendar.HOUR_OF_DAY, minute / 60);
        end.set(Calendar.MINUTE, minute % 60);
        end.set(Calendar.SECOND, 0);
        end.set(Calendar.MILLISECOND, 0);
        if (!end.after(now)) end.add(Calendar.DAY_OF_YEAR, 1);
        return (end.getTimeInMillis() - now.getTimeInMillis()) / 1000L + 5L;
    }

    /**
     * Patched to FotMob's own "start the live update worker in this many seconds", which replaces an earlier request.
     * {@code match} is one to show again after the user removed it: none here.
     */
    static void wakeUp(Context context, long seconds, String match) {
    }
}
