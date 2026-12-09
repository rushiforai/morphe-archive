// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSessionLedger.java
// Java / Android API 26+ / Offline Editing & Render Session Statistics Ledger (Zero Network)

package app.zaxor.extension.capcut;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class CapCutSessionLedger {
    private static final String KEY_LEDGER_DAY = "capcut_ledger_day";
    private static final String KEY_EDIT_SESSIONS = "capcut_ledger_edit_sessions";
    private static final String KEY_EDIT_SECONDS = "capcut_ledger_edit_seconds";
    private static final String KEY_EXPORT_COUNT = "capcut_ledger_export_count";
    private static final String KEY_LAST_EXPORT_SEC = "capcut_ledger_last_export_sec";

    private CapCutSessionLedger() { }

    public static void recordEditorEntry() {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.RENDER_SESSION_LEDGER)) return;
        rolloverDayIfNeeded();
        CapCutSettings.putInt(KEY_EDIT_SESSIONS, CapCutSettings.getInt(KEY_EDIT_SESSIONS, 0) + 1);
        CapCutLogger.recordHit("render_session_ledger");
    }

    public static void recordEditorDurationSec(long seconds) {
        if (seconds <= 0L || !CapCutSettings.isFeatureActive(CapCutPatchFeature.RENDER_SESSION_LEDGER)) return;
        rolloverDayIfNeeded();
        long prev = CapCutSettings.getLong(KEY_EDIT_SECONDS, 0L);
        CapCutSettings.putLong(KEY_EDIT_SECONDS, prev + seconds);
    }

    public static void recordCompletedExport(long durationSec) {
        if (durationSec <= 0L || !CapCutSettings.isFeatureActive(CapCutPatchFeature.RENDER_SESSION_LEDGER)) return;
        rolloverDayIfNeeded();
        CapCutSettings.putInt(KEY_EXPORT_COUNT, CapCutSettings.getInt(KEY_EXPORT_COUNT, 0) + 1);
        CapCutSettings.putLong(KEY_LAST_EXPORT_SEC, durationSec);
        CapCutLogger.recordHit("render_session_ledger");
    }

    public static int getTodayEditSessions() {
        rolloverDayIfNeeded();
        return CapCutSettings.getInt(KEY_EDIT_SESSIONS, 0);
    }

    public static long getTodayEditMinutes() {
        rolloverDayIfNeeded();
        return CapCutSettings.getLong(KEY_EDIT_SECONDS, 0L) / 60L;
    }

    public static int getTodayExportCount() {
        rolloverDayIfNeeded();
        return CapCutSettings.getInt(KEY_EXPORT_COUNT, 0);
    }

    public static long getLastExportSeconds() {
        rolloverDayIfNeeded();
        return CapCutSettings.getLong(KEY_LAST_EXPORT_SEC, 0L);
    }

    public static String buildSummaryText() {
        rolloverDayIfNeeded();
        return "CapCut X0R Today · Sessions: " + getTodayEditSessions()
                + " · Edit: " + getTodayEditMinutes() + " min"
                + " · Exports: " + getTodayExportCount()
                + " (last " + getLastExportSeconds() + "s)";
    }

    private static void rolloverDayIfNeeded() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String saved = CapCutSettings.getString(KEY_LEDGER_DAY, "");
        if (!today.equals(saved)) {
            CapCutSettings.putString(KEY_LEDGER_DAY, today);
            CapCutSettings.putInt(KEY_EDIT_SESSIONS, 0);
            CapCutSettings.putLong(KEY_EDIT_SECONDS, 0L);
            CapCutSettings.putInt(KEY_EXPORT_COUNT, 0);
            CapCutSettings.putLong(KEY_LAST_EXPORT_SEC, 0L);
        }
    }
}
