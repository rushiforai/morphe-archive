package app.template.extension.phaseai.kimi;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** Kimi's Morphe settings page. Only selected patches appear here. */
public final class KimiSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean trackers = KimiSettingsStatus.trackers();
        boolean gatedModels = KimiSettingsStatus.gatedModels();
        boolean abFeatures = KimiSettingsStatus.abFeatures();
        boolean debugPanels = KimiSettingsStatus.debugPanels();
        boolean asrProvider = KimiSettingsStatus.asrProvider();

        if (trackers) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress Kimi analytics and third-party telemetry. On by default.",
                    true, true);
        }

        if (gatedModels) {
            section("Feature flags");
            toggle(PhaseAiSettings.GATED_MODELS, "Show gated models (UI only)",
                    "Show model entries the app keeps hidden. Server membership decides what " +
                            "actually works.", true, false);
        }

        if (abFeatures) {
            section("Hidden features (AB flags)");
            toggle(PhaseAiSettings.KIMI_CLAW_GROUP, "Claw group entry",
                    "Report Kimi's has_claw_group AB variable as enabled so the Claw group " +
                            "entry appears. Kimi's server still decides what Claw does.",
                    true, false);
            toggle(PhaseAiSettings.KIMI_PLUGINS, "Plugin list",
                    "Report Kimi's plugin-list AB variable as enabled. Plugins may still be " +
                            "refused server-side.", true, false);
            toggle(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION, "Audio transcription entry",
                    "Report Kimi's audio_transcription_exp AB variable as enabled so the Android " +
                            "recording-transcription entry can appear. Kimi's server and ASR " +
                            "backend still decide what works.", true, false);
        }

        if (debugPanels) {
            section("Developer tools (debug)");
            toggle(PhaseAiSettings.KIMI_DEBUG_PANEL, "Hidden debug panel",
                    "Reveal Kimi's hidden debug panel with its model and task routes. A " +
                            "developer surface, off by default.", true, false);
            toggle(PhaseAiSettings.KIMI_ASR_DEBUG, "ASR debug panel",
                    "Reveal Kimi's ASR debug panel. A developer surface, off by default.",
                    true, false);
        }

        if (asrProvider) {
            section("Voice input");
            toggle(PhaseAiSettings.KIMI_ASR_PROVIDER, "ASR vendor: Aliyun",
                    "Use Kimi's Aliyun speech-recognition vendor instead of Tencent " +
                            "(applies after a restart). Off restores the Tencent default on the " +
                            "next start.", true, false);
        }

        if (!trackers && !gatedModels && !abFeatures && !debugPanels && !asrProvider) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }

        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: PairIP bypass, MicroG "
                + "Google Sign-In, ad-ID permission stripping and the manifest privacy cleanup.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work; Kimi server-side membership, balance and " +
                "model quota checks still apply.");
    }
}
