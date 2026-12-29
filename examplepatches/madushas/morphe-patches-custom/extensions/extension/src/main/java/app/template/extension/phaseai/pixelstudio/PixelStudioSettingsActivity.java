package app.template.extension.phaseai.pixelstudio;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** Pixel Studio's Morphe settings page. Only selected patches appear here. */
public final class PixelStudioSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean telemetry = PixelStudioSettingsStatus.telemetry();
        if (telemetry) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress Primes/Clearcut telemetry uploads. On by default.", true, true);
        } else {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }
        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: MicroG Google Sign-In, "
                + "non-Pixel device support and ad-ID/manifest cleanup.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work. Pixel Studio sign-in requires MicroG support " +
                "for the GoogleAuth (AANG) API; server-side checks still apply. Pixel Studio 2.3 is " +
                "Google's sunset build: its home screen intentionally shows the Open Gemini page " +
                "instead of the image feed.");
    }
}
