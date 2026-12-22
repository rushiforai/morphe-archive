package app.template.extension.phaseai.liner;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/**
 * Liner's Morphe settings page. Only selected patches appear here; the activity
 * inherits Liner's AppTheme and uses the shared host-styled controls.
 */
public final class LinerSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean telemetry = LinerSettingsStatus.telemetry();
        boolean ads = LinerSettingsStatus.ads();
        if (telemetry || ads) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress Liner's Sentry, Airbridge and Firebase Analytics reporting. " +
                            "On by default.", telemetry, true);
            toggle(PhaseAiSettings.ADS, "Disable ads",
                    "Prevent the Velocity ad SDK from initializing or loading native ads, so " +
                            "search-result ad slots stay empty. On by default.", ads, true);
        }
        if (!telemetry && !ads) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }
        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: PairIP bypass, MicroG "
                + "Google Sign-In, tracker/ad cleanup and manifest privacy changes.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work; Liner's server-side subscriptions, AI " +
                "quotas and premium features still apply.");
    }
}
