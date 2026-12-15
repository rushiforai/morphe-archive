package app.patchlab.music.aidj;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Local token, request-rate, and budget governor for AI DJ Intelligence 2.0.
 * Enforces hourly & daily request limits and daily token budget without external calls.
 */
public final class ResourceCostManager {
    private static final String PREFS = "patchlab_aidj_usage";
    private static volatile SharedPreferences prefs;

    private ResourceCostManager() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        if (prefs == null) {
            prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }
    }

    private static synchronized void rollWindowsIfNeeded() {
        if (prefs == null) return;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String hourKey = new SimpleDateFormat("yyyy-MM-dd-HH", Locale.US).format(new Date());
        SharedPreferences.Editor ed = null;
        if (!today.equals(prefs.getString("day", ""))) {
            ed = prefs.edit();
            ed.putString("day", today)
                    .putInt("day_reqs", 0)
                    .putLong("day_prompt_tok", 0L)
                    .putLong("day_comp_tok", 0L)
                    .putLong("day_tts_sec", 0L);
        }
        if (!hourKey.equals(prefs.getString("hour", ""))) {
            if (ed == null) ed = prefs.edit();
            ed.putString("hour", hourKey).putInt("hour_reqs", 0);
        }
        if (ed != null) ed.apply();
    }

    public static synchronized boolean canConsumeBrainRequest() {
        rollWindowsIfNeeded();
        if (prefs == null) return true;
        int dayReqs = prefs.getInt("day_reqs", 0);
        int hourReqs = prefs.getInt("hour_reqs", 0);
        long dayTokens = prefs.getLong("day_prompt_tok", 0L) + prefs.getLong("day_comp_tok", 0L);
        return dayReqs < DjSettings.getDailyRequestLimit()
                && hourReqs < DjSettings.getHourlyRequestLimit()
                && dayTokens < DjSettings.getDailyTokenBudget();
    }

    public static synchronized void recordBrainUsage(int promptTokens, int completionTokens) {
        rollWindowsIfNeeded();
        if (prefs == null) return;
        prefs.edit()
                .putInt("day_reqs", prefs.getInt("day_reqs", 0) + 1)
                .putInt("hour_reqs", prefs.getInt("hour_reqs", 0) + 1)
                .putLong("day_prompt_tok", prefs.getLong("day_prompt_tok", 0L) + Math.max(0, promptTokens))
                .putLong("day_comp_tok", prefs.getLong("day_comp_tok", 0L) + Math.max(0, completionTokens))
                .apply();
    }

    public static synchronized void recordTtsAudioSeconds(int seconds) {
        rollWindowsIfNeeded();
        if (prefs == null) return;
        prefs.edit()
                .putLong("day_tts_sec", prefs.getLong("day_tts_sec", 0L) + Math.max(1, seconds))
                .apply();
    }

    public static synchronized int getDailyRequests() {
        rollWindowsIfNeeded();
        return prefs == null ? 0 : prefs.getInt("day_reqs", 0);
    }

    public static synchronized int getHourlyRequests() {
        rollWindowsIfNeeded();
        return prefs == null ? 0 : prefs.getInt("hour_reqs", 0);
    }

    public static synchronized long getDailyPromptTokens() {
        rollWindowsIfNeeded();
        return prefs == null ? 0L : prefs.getLong("day_prompt_tok", 0L);
    }

    public static synchronized long getDailyCompletionTokens() {
        rollWindowsIfNeeded();
        return prefs == null ? 0L : prefs.getLong("day_comp_tok", 0L);
    }

    public static synchronized long getDailyTtsSeconds() {
        rollWindowsIfNeeded();
        return prefs == null ? 0L : prefs.getLong("day_tts_sec", 0L);
    }

    public static synchronized double estimateDailyCostUsd() {
        // Conservative blended estimate (Gemini Flash-Lite brain + Gemini 3.8 Flash TTS ~$0.81/hr)
        double brainCost = (getDailyPromptTokens() / 1_000_000.0) * 0.30
                + (getDailyCompletionTokens() / 1_000_000.0) * 2.50;
        double ttsCost = (getDailyTtsSeconds() / 3600.0) * 0.81;
        return brainCost + ttsCost;
    }

    public static synchronized String getUsageSummary() {
        return String.format(Locale.US,
                DjI18n.t(
                        "Req hoy: %d/%d · Hora: %d/%d · Tokens: %d in / %d out · Voz: %ds · Est: $%.4f",
                        "Today: %d/%d req · Hour: %d/%d · Tokens: %d in / %d out · Voice: %ds · Est: $%.4f"),
                getDailyRequests(), DjSettings.getDailyRequestLimit(),
                getHourlyRequests(), DjSettings.getHourlyRequestLimit(),
                getDailyPromptTokens(), getDailyCompletionTokens(),
                getDailyTtsSeconds(), estimateDailyCostUsd());
    }
}
