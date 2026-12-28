package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

/** Tells the user when their own AI service is not doing the work, without nagging. */
final class RamblerAiServiceHint {
    static final long DAY_MS = 24L * 60L * 60L * 1000L;
    /** Someone who is happy with Google's AI should not keep hearing about it. */
    static final int MAX_GOOGLE_HINTS = 3;

    private static final String PREF_KEY_PREFIX = "pref_rambler_ai_hint_v1_";

    private RamblerAiServiceHint() {
    }

    /** The hint for an edit Google does because the service is missing or paused, or null. */
    static String takeGoogleHint(
            Context context, RamblerWritingToolsByokClient.Config config, long nowMs) {
        boolean paused = config.hasCredentials();
        if (!takeTurn(context, paused ? "google_paused" : "google_setup", MAX_GOOGLE_HINTS, nowMs)) {
            return null;
        }
        return RamblerText.get(
                context,
                paused ? R.string.rambler_ai_toast_google_paused : R.string.rambler_ai_toast_google_setup);
    }

    /** The hint for a translation or prompt that was skipped right after dictation, or null. */
    static String takeSkippedHint(
            Context context, RamblerWritingToolsByokClient.Config config, long nowMs) {
        if (!takeTurn(context, "skipped", Integer.MAX_VALUE, nowMs)) {
            return null;
        }
        return RamblerText.format(
                context, R.string.rambler_err_kept, notReadyMessage(context, config));
    }

    static String notReadyMessage(Context context, RamblerWritingToolsByokClient.Config config) {
        return RamblerText.get(
                context,
                config.hasCredentials()
                        ? R.string.rambler_ai_toast_paused
                        : R.string.rambler_pd_chips_toast_setup_byok);
    }

    /** At most once a day, and never more than {@code maxTimes} in total. */
    private static synchronized boolean takeTurn(
            Context context, String id, int maxTimes, long nowMs) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        String countKey = PREF_KEY_PREFIX + id + "_count";
        String lastKey = PREF_KEY_PREFIX + id + "_last";
        int count = prefs.getInt(countKey, 0);
        long since = nowMs - prefs.getLong(lastKey, 0L);
        if (count >= maxTimes || (count > 0 && since >= 0L && since < DAY_MS)) {
            return false;
        }
        prefs.edit().putInt(countKey, count + 1).putLong(lastKey, nowMs).apply();
        return true;
    }
}
