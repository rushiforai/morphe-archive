package app.template.extension.phaseai.sider;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/**
 * Sider's Morphe settings page. Only selected patches appear here; the activity
 * inherits Sider's application theme and uses the shared host-styled controls.
 */
public final class SiderSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        boolean telemetry = SiderSettingsStatus.telemetry();
        boolean firebase = SiderSettingsStatus.firebaseAnalytics();
        boolean aws = SiderSettingsStatus.awsAnalytics();
        boolean push = SiderSettingsStatus.push();
        boolean promotions = SiderSettingsStatus.promotions();
        if (telemetry || firebase || aws || push) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress Sider's AppsFlyer attribution and event reporting. On by default.",
                    telemetry, true);
            toggle(PhaseAiSettings.FIREBASE_ANALYTICS, "Disable Firebase analytics",
                    "Drop Sider's Firebase Analytics event, user-property and screen-view " +
                            "reporting at the SDK dispatch point. On by default.",
                    firebase, true);
            toggle(PhaseAiSettings.AWS_ANALYTICS, "Disable AWS analytics",
                    "Skip AWS Amplify Clickstream initialization and drop its event recording, " +
                            "identity and flush calls. On by default; restart after re-enabling.",
                    aws, true);
            toggle(PhaseAiSettings.PUSH_NOTIFICATIONS, "Disable push notifications",
                    "Skip Sider's FCM startup registration so no push token is fetched or " +
                            "registered with the server. Chat and sign-in are unaffected. " +
                            "Repatch to re-enable fully.", push, true);
        }
        if (promotions) {
            section("Prompts");
            modeSelector(PhaseAiSettings.PROMOTIONS_MODE, "Upgrade prompts");
            note("AUTO and ON suppress upgrade prompts; OFF allows them. Pause disables all Morphe hooks.");
        }
        if (!telemetry && !firebase && !aws && !push && !promotions) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }
        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: MicroG Google Sign-In, "
                + "ad/strip cleanup and manifest privacy changes.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work; Sider's server-side subscriptions, AI " +
                "quotas and premium features still apply.");
    }
}
