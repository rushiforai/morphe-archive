package app.template.extension.phaseai.copilot;

import android.content.Intent;
import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** Microsoft Copilot (Office hub) Morphe settings page. */
public final class CopilotSettingsActivity extends PhaseAiSettingsActivity {
    private static final String FLUID_DEV_ACTIVITY =
            "com.microsoft.office.officemobile.dashboard.settingsHub.FluidDeveloperSettingsActivity";

    @Override protected void buildContent(LinearLayout root) {
        section("Privacy");
        if (CopilotSettingsStatus.telemetry()) {
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Stops Microsoft Aria/ACT, UCS, AppCenter/MERP, Sentry, Singular and " +
                            "native Office Diagnostics trace telemetry clients. On by " +
                            "default; static manifest cleanup and ad-ID removal are built in " +
                            "at patch time.", true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_UCS, "Block UCS telemetry",
                    "Blocks Microsoft UcsLoggerInstaller telemetry initialization and events.",
                    true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_DIAGNOSTICS, "Block native Office diagnostics",
                    "Blocks the Office Diagnostics structured trace bridge. Besides being " +
                            "telemetry, this JNI path can null-dereference on login-cancel " +
                            "reports on a re-signed build.", true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_ARIA, "Block Aria/ACT telemetry",
                    "Blocks the Aria/ACT ILogger implementation and LogManager entry points.",
                    true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_APPCENTER, "Block AppCenter/MERP telemetry",
                    "Blocks Microsoft AppCenter/MERP TelemetryManager and TelemetryHelper " +
                            "logging.", true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_SENTRY, "Block Sentry telemetry",
                    "Blocks the optional Sentry telemetry initializer when present.",
                    true, true);
            toggle(PhaseAiSettings.COPILOT_TELEMETRY_SINGULAR, "Block Singular attribution",
                    "Blocks Singular attribution SDK initialization and event/revenue calls.",
                    true, true);
        } else {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }

        section("Developer tools");
        if (CopilotSettingsStatus.developerTools()) {
            toggle(PhaseAiSettings.COPILOT_DEV_SETTINGS, "Enable hidden developer settings",
                    "Allows Copilot's shipped Fluid Developer Settings screen to open. The " +
                            "patch must be selected at patch time; this toggle controls the " +
                            "runtime gate. Overrides apply on next cold start.",
                    true, false);
            button("Open Fluid Developer Settings", () -> {
                if (CopilotHooks.developerSettingsBlocked()) {
                    toast("Enable hidden developer settings first");
                    return;
                }
                try {
                    startActivity(new Intent().setClassName(getPackageName(), FLUID_DEV_ACTIVITY));
                } catch (Throwable failure) {
                    toast("Could not open Copilot developer settings");
                }
            });
            button("Reset hidden debug settings", () -> {
                CopilotHooks.resetHiddenDebugSettings(this);
                toast("Hidden debug settings reset");
            });
            note("Debug screens only set client request hints (endpoint / force-generate / " +
                    "feature overrides). They do not unlock Copilot Pro or M365 entitlements.");
        } else {
            note("Select 'Show hidden developer settings' at patch time to add the " +
                    "Copilot developer-tools controls.");
        }

        section("Onboarding and prompts");
        if (CopilotSettingsStatus.updatePrompts()) {
            toggle(PhaseAiSettings.COPILOT_UPDATE_PROMPTS, "Disable update prompts",
                    "Suppresses Copilot's forced/optional app-upgrade dialogs and the Play " +
                            "Core in-app update nudge at launch. Manual store updates remain " +
                            "available and the installed build keeps working. Server-required " +
                            "version upgrades are not bypassed.",
                    true, true);
        }
        if (CopilotSettingsStatus.hideUpsells()) {
            toggle(PhaseAiSettings.COPILOT_HIDE_UPSELLS, "Hide upgrade nudges",
                    "Hides client-side AI upsell nudges and the premium feature upsell sheet. " +
                            "Does not unlock Copilot Pro/Cowork Premium or remove server " +
                            "trial/upgrade banners.",
                    true, false);
        }
        if (CopilotSettingsStatus.skipOnboarding()) {
            toggle(PhaseAiSettings.COPILOT_SKIP_ONBOARDING, "Skip Copilot onboarding",
                    "Suppresses Copilot's own first-run/welcome FRE decisions. Privacy, " +
                            "consent, legal and account sign-in screens are untouched.",
                    true, false);
        }
        if (!CopilotSettingsStatus.updatePrompts()
                && !CopilotSettingsStatus.hideUpsells()
                && !CopilotSettingsStatus.skipOnboarding()) {
            note("No runtime onboarding or prompt patches are selected.");
        }

        section("Account and sign-in");
        note("Microsoft account sign-in is repaired after re-signing by restoring the original " +
                "Microsoft certificate through MSAL's signature-hash lookup. Microsoft's " +
                "account, MFA, tenant and M365 Copilot entitlement checks remain native and " +
                "server-side.");
        if (CopilotSettingsStatus.googleSignIn()) {
            toggle(PhaseAiSettings.COPILOT_GOOGLE_MICROG_SIGNIN, "Use MicroG Google account picker",
                    "Routes Copilot's native and Microsoft-login Google ID-token requests " +
                            "through the installed MicroG classic Google account picker. " +
                            "Requires a Google account added in MicroG; Google/Microsoft " +
                            "server validation still applies.",
                    true, true);
        } else {
            note("Google Sign-In compatibility patch is not selected.");
        }
        note("No Copilot Pro/M365 unlock is provided. Copilot Pro, Cowork Premium, Think " +
                "Deeper, Deep Research, Vision and Labs access are validated by Microsoft " +
                "services and cannot be changed locally.");

        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: Code Transparency " +
                "verification bypass after re-signing, Microsoft account sign-in certificate " +
                "repair, Google Sign-In/MicroG compatibility and account-picker adapter, " +
                "address-book/install-referrer/Singular permission cleanup, telemetry " +
                "manifest opt-ins, native Office Diagnostics bridge gating and manifest " +
                "debloat. Microsoft account, MFA and M365 Copilot entitlements are validated " +
                "natively/server-side and are not bypassed.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work. Copilot sign-in and M365 licensing " +
                "are validated by Microsoft's native libraries and services.");
    }
}
