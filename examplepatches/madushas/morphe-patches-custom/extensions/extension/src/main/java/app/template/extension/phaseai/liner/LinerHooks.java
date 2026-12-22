package app.template.extension.phaseai.liner;

import android.content.Context;

/** Entry points injected into Liner: the settings shortcut and the runtime gates. */
public final class LinerHooks {
    private LinerHooks() {}

    /** Entry point for Liner's patched MainActivity: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(Context context) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, LinerSettingsActivity.class);
    }

    /** Runtime telemetry gate: true suppresses the tracker calls the patch hooks. */
    public static boolean telemetryDisabled() {
        try {
            return LinerSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run Liner's original behavior
        }
    }

    /** Runtime ads gate: true prevents the Velocity SDK from initializing or loading ads. */
    public static boolean adsDisabled() {
        try {
            return LinerSettingsStatus.ads()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.ADS, true);
        } catch (Throwable failure) {
            return false; // fail open: run Liner's original behavior
        }
    }
}
