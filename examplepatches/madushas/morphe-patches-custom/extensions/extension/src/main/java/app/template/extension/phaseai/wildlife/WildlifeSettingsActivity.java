package app.template.extension.phaseai.wildlife;

import android.content.Intent;
import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** VPN by Google's Morphe settings page. */
public final class WildlifeSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        section("Non-Google device compatibility");
        if (WildlifeSettingsStatus.compatibility()) {
            toggle(PhaseAiSettings.WILDLIFE_PIXEL_FLAG, "Force Pixel VPN device flag",
                    "Forces the Phenotype Pixel VPN device flag query true so the client " +
                            "isAllowedAccount and quick-settings tile gates pass on non-Pixel " +
                            "hardware. Server account/location checks still apply.",
                    true, true);
            toggle(PhaseAiSettings.WILDLIFE_MOBILE_NETWORK, "Allow VPN on mobile networks",
                    "Treats the carrier-config mobile-network policy as allowed instead of " +
                            "blocking on the Google CarrierConfig key, so the VPN can be used " +
                            "on mobile data.", true, true);
            toggle(PhaseAiSettings.WILDLIFE_WIDER_IP, "Request wider IP region (country)",
                    "Forces the app's broader_ip_region preference so provisioning asks for " +
                            "country-level IP egress instead of city. Google's server may " +
                            "honor or ignore the requested IP region.", true, false);
            toggle(PhaseAiSettings.WILDLIFE_FALLBACK_SETTINGS, "Use system VPN settings fallback",
                    "Opens Android's standard VPN settings when the Pixel-only lockdown or " +
                            "app-bypass Settings activities are missing, and safely handles the " +
                            "missing Google AdvancedVpnContentProvider always-on queries.",
                    true, true);
            button("Open system VPN settings", () -> {
                try {
                    startActivity(new Intent("android.settings.VPN_SETTINGS"));
                } catch (Throwable failure) {
                    toast("Could not open system VPN settings");
                }
            });
        } else {
            note("The non-Google device compatibility patch is not selected; only static " +
                    "compatibility changes from other selected patches are active.");
        }

        if (WildlifeSettingsStatus.eligibilityUi()) {
            section("Experimental (client UI only)");
            toggle(PhaseAiSettings.WILDLIFE_ELIGIBILITY_UI, "Bypass account eligibility UI",
                    "Lets the app attempt provisioning when cached/server eligibility says " +
                            "the account is not allowed. This is client-side UI only and does " +
                            "not unlock the VPN service: Google eligibility, Play Integrity " +
                            "and PPN provisioning remain server-validated.",
                    true, false);
        }

        section("Privacy");
        if (WildlifeSettingsStatus.telemetry()) {
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Stops Cobalt event logging, Westworld engagement workers, OneGoogle " +
                            "Streamz metrics, the app's Clearcut event logger and Primes " +
                            "metric transmission in the app. On by default; VPN provisioning " +
                            "and account checks stay unchanged.", true, true);
            toggle(PhaseAiSettings.WILDLIFE_TELEMETRY_COBALT, "Block Cobalt event logs",
                    "Blocks Wildlife Cobalt logging: event logger, TelemetryLoggerImpl, " +
                            "VpnSetupCobaltLogger, onboarding/notification loggers and the " +
                            "GMS Cobalt logInteger/logOccurrence entry points.",
                    true, true);
            toggle(PhaseAiSettings.WILDLIFE_TELEMETRY_WESTWORLD, "Block Westworld engagement logs",
                    "Blocks Westworld engagement workers and the UI Westworld logger.",
                    true, true);
            toggle(PhaseAiSettings.WILDLIFE_TELEMETRY_PRIMES, "Block Primes/Clearcut metrics",
                    "Blocks the Primes Clearcut transmitter and client metric paths.",
                    true, true);
            toggle(PhaseAiSettings.WILDLIFE_TELEMETRY_ONEGOOGLE, "Block OneGoogle metrics",
                    "Blocks OneGoogle Streamz counters/latency/flush and the account-menu " +
                            "Clearcut logger plugin.", true, true);
            toggle(PhaseAiSettings.WILDLIFE_TELEMETRY_CLEARCUT, "Block Wildlife event logger",
                    "Blocks the app's own Clearcut event logger submission.",
                    true, true);
        } else {
            note("No runtime telemetry patch is selected; static compatibility changes are active.");
        }

        section("Connection notes");
        note("Always-on VPN / lockdown is configured in Android system VPN settings (" +
                "the button above opens it). The app's own Network Bypass screen remains " +
                "available for trusted networks. There is no client-side subscription or " +
                "premium gate in this app: VPN access is free for eligible accounts and " +
                "requires Google account/location eligibility, Play Integrity attestation " +
                "and PPN server provisioning.");

        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: Pixel 2022 experience " +
                "uses-feature relaxed for installation, Compose preview tooling, the hidden " +
                "debug flags editor, diagnostic receivers, Primes lifeboat receiver and HTTP " +
                "telemetry metadata cleanup. Google account eligibility, Play Integrity and " +
                "VPN provisioning are server-validated and cannot be client-side unlocked.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work. VPN by Google requires an eligible " +
                "Google account and server-side provisioning; re-signing can break Google " +
                "account/OAuth and Play Integrity attestation, so the VPN may not connect on " +
                "a patched build. The Non-Google device compatibility patch targets client " +
                "non-Pixel gates only.");
    }
}
