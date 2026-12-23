package app.tikkamasalla.stremio.introskip;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * CR-2b: reads or sets "Test: skip sources" from adb, without key presses:
 * {@code adb shell am broadcast --include-stopped-packages -n com.stremio.one/<this class> [--es value listener-only]}.
 * The manifest entry asks the sender for android.permission.DUMP, which the adb shell holds and an installed app cannot get
 * by itself. The answer line goes to the log and back to {@code am broadcast} as its result data.
 */
public final class TestSourcesReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            String line = answer(IntroSkipPrefs.prefs(context), intent.getStringExtra("value"));
            Log.i("IntroSkip", line);
            if (isOrderedBroadcast()) setResultData(line);
        } catch (Throwable bad) {
            Log.w("IntroSkip", "test-sources via adb failed: " + bad.getClass().getSimpleName());
        }
    }

    /** No value: only reads. A mode TestSources knows is stored; anything else is refused and changes nothing. */
    static String answer(SharedPreferences prefs, String want) {
        String old = TestSources.normalize(prefs.getString(IntroSkipPrefs.KEY_TEST_SOURCES, TestSources.ALL));
        if (want == null) return "test-sources read via adb value=" + old;
        if (!TestSources.normalize(want).equals(want)) return "test-sources refused via adb old=" + old + " why=unknown-value";
        boolean kept = prefs.edit().putString(IntroSkipPrefs.KEY_TEST_SOURCES, want).commit();
        return "test-sources set via adb old=" + old + " new=" + want + (kept ? "" : " why=not-written");
    }
}
