package net.gtvbox.videoplayer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * VIMU-4: reads Vimu's intro-skip settings or sets "Skip credits" from adb, without key presses (as CR-25 in Stremio):
 * {@code adb shell am broadcast --include-stopped-packages -n <Vimu package>/<this class> [--es value auto|button]}.
 * The manifest entry asks the sender for android.permission.DUMP, which the adb shell holds and an installed app cannot get
 * by itself. The answer line goes to the log and back to {@code am broadcast} as its result data.
 */
public final class VimuSettingsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            String line = answer(VimuIntroSkipPrefs.prefs(context), intent.getStringExtra("value"));
            Log.i("VimuIntroSkip", line);
            if (isOrderedBroadcast()) setResultData(line);
        } catch (Throwable bad) {
            Log.w("VimuIntroSkip", "Settings via adb failed: " + bad.getClass().getSimpleName());
        }
    }

    /** No value: only reads. "auto" or "button" is stored as the credits choice; anything else changes nothing. */
    static String answer(SharedPreferences prefs, String want) {
        if (want == null) return "Settings read via adb: " + VimuIntroSkipPrefs.describe(prefs);
        String old = VimuIntroSkipPrefs.creditsFrom(prefs.getString(VimuIntroSkipPrefs.KEY_CREDITS, null));
        if (!VimuIntroSkipPrefs.CREDITS_AUTO.equals(want) && !VimuIntroSkipPrefs.CREDITS_BUTTON.equals(want)) {
            return "Settings refused via adb: credits=" + old + " why=unknown-value";
        }
        // The marker too: a choice made here is not the old default, so the one-time migration must leave it.
        boolean kept = prefs.edit().putString(VimuIntroSkipPrefs.KEY_CREDITS, want)
                .putBoolean(VimuIntroSkipPrefs.KEY_CREDITS_MIGRATED, true).commit();
        return "Settings set via adb: credits old=" + old + " new=" + want + (kept ? "" : " why=not-written");
    }
}
