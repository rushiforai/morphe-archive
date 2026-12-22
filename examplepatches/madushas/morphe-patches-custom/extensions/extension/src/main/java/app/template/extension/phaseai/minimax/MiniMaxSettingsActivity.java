package app.template.extension.phaseai.minimax;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** MiniMax's Morphe settings page. Only selected patches appear here. */
public final class MiniMaxSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean telemetry = MiniMaxSettingsStatus.telemetry();
        boolean bundledWebAssets = MiniMaxSettingsStatus.bundledWebAssets();
        boolean gatedModels = MiniMaxSettingsStatus.gatedModels();
        if (telemetry) {
            section("Privacy");
            toggle(PhaseAiSettings.MINIMAX_SENSORS, "Disable Sensors & Meerkat analytics",
                    "Stop SensorsData initialization/events and Meerkat reporting. On by default.",
                    true, true);
            toggle(PhaseAiSettings.MINIMAX_WEB_TELEMETRY, "Disable web telemetry",
                    "Stop MiniMax's WebView telemetry callbacks. On by default.", true, true);
            toggle(PhaseAiSettings.MINIMAX_NETWORK_LOG, "Disable network logging",
                    "Stop OkHttp request/response logging. On by default.", true, true);
        }
        if (bundledWebAssets) {
            section("Web UI");
            toggle(PhaseAiSettings.MINIMAX_BUNDLED_WEB_ASSETS, "Use bundled web assets",
                    "Keep MiniMax's Next.js UI on the packaged asset bundle and disable remote "
                            + "offline asset updates. Off allows the app's original remote-update "
                            + "path. On by default.", true, true);
        }
        if (gatedModels) {
            section("Feature flags");
            toggle(PhaseAiSettings.GATED_MODELS, "Show gated models (UI only)",
                    "Show model/media picker entries the app keeps hidden. Server access, credits "
                            + "and quotas still apply.", true, false);
        }
        if (!telemetry && !bundledWebAssets && !gatedModels) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }

        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: PairIP/boot checks, MicroG "
                + "Google Sign-In, ad-ID permission stripping, the subscription banner cleanup "
                + "and Facebook automatic-event/advertiser-ID metadata.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work; MiniMax server-side account, credit and "
                + "model checks still apply.");
    }
}
