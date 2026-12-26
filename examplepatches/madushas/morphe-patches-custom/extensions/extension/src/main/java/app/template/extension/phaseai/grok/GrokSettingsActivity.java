package app.template.extension.phaseai.grok;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** Grok's Morphe settings page. Only selected patches appear here. */
public final class GrokSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean debugMenu = GrokSettingsStatus.debugMenu();
        boolean watermark = GrokSettingsStatus.watermark();
        boolean promotions = GrokSettingsStatus.promotions();
        boolean trackers = GrokSettingsStatus.trackers();
        boolean sessionReplay = GrokSettingsStatus.sessionReplay();
        boolean paywall = GrokSettingsStatus.paywall();
        boolean premiumReminders = GrokSettingsStatus.premiumReminders();

        if (debugMenu || watermark || promotions) {
            section("Feature flags");
            note("AUTO keeps Grok's own answer. ON and OFF affect only the selected flag. " +
                    "No model, subscription, or quota flags are changed.");
            if (debugMenu) {
                modeSelector(PhaseAiSettings.DEBUG_MENU_MODE, "Debug menu");
            }
            if (watermark) {
                modeSelector(PhaseAiSettings.WATERMARK_MODE, "Imagine watermark");
            }
            if (promotions) {
                modeSelector(PhaseAiSettings.PROMOTIONS_MODE, "SuperGrok-required promotion gate");
            }
        }

        if (trackers || sessionReplay) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress analytics and marketing telemetry. On by default.", trackers, true);
            toggle(PhaseAiSettings.SESSION_REPLAY, "Disable session replay",
                    "Suppress Mixpanel session replay. On by default.", sessionReplay, true);
        }

        if (paywall || premiumReminders) {
            section("Pop-ups");
            if (paywall) {
                toggle(PhaseAiSettings.GROK_APP_OPEN_PAYWALL, "Suppress paywall pop-ups",
                        "Stop the app-open upgrade popup from opening over the chat screen. " +
                                "On by default.", true, true);
            }
            if (premiumReminders) {
                toggle(PhaseAiSettings.GROK_HIDE_PREMIUM_REMINDERS, "Hide premium reminders",
                        "Hide the Try Premium pill, sidebar/settings upgrade banners and " +
                                "model-picker premium card. On by default. Account state, " +
                                "model access and quotas stay server-enforced.", true, true);
            }
        }

        if (!debugMenu && !watermark && !promotions && !trackers && !sessionReplay && !paywall && !premiumReminders) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }

        section("Quick setups");
        quickSetup("Stock");
        quickSetup("Privacy");
        quickSetup("Power user");

        pauseControl();
        backupControls();

        section("Built-in changes");
        note("PairIP bypass, MicroG metadata, certificate extraction, advertising-permission " +
                "removal, disabled manifest components, and Firebase registrar cleanup are static. " +
                "Pause cannot undo them; repatch without the relevant patch to change them. " +
                "These controls never unlock SuperGrok, X Premium, models, or generation quotas.");

        storageControls();
        aboutControls("Morphe patches for Grok\nRuntime settings, privacy controls and feature flags.\n" +
                "Use the group below for updates, feedback and feature requests.");
    }

    @Override protected void onQuickSetup(String name) {
        GrokHooks.quickSetup(name);
    }
}
