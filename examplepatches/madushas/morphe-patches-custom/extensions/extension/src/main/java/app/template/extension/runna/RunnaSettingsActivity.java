package app.template.extension.runna;

import android.widget.LinearLayout;
import android.widget.TextView;
import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheSettingsActivity;
import app.template.extension.shared.settings.MorpheTheme;
import app.template.extension.shared.settings.Setting;
import android.content.Intent;

/** Runna's native Morphe settings page. Only installed patches are interactive. */
public final class RunnaSettingsActivity extends MorpheSettingsActivity {
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        MorpheSettings.init(this, definitions());
        super.onCreate(savedInstanceState);
    }

    /**
     * The settings surface wears the same colours as the app: the runtime
     * theme table the user picked under Appearance is read here, so the screen
     * they choose the colours in already looks like the app they picked them
     * for. Slots the user left alone keep Runna's own palette
     * (#181B21 page, #252B34 cards, #35CCB6 accent "neptune", #E2E8F0 text,
     * #64748B secondary).
     */
    @Override
    protected MorpheTheme theme() {
        String table = MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, "");
        return RunnaThemePalette.morpheTheme(RunnaThemeRuntime.parseTable(table));
    }

    @Override
    protected String appTitle() {
        return "Morphe settings";
    }

    @Override
    protected void buildContent(LinearLayout root) {
        section("Premium");
        toggle(RunnaSettings.PRO_UNLOCK, "Unlock Premium",
                "Reports an active premium entitlement and unlocks plan weeks, share images "
                    + "and stickers on-device. Also removes the join-Premium banners on the "
                    + "profile and support pages. Subscription management and restore "
                    + "purchases stay truthful.",
                installed(RunnaSettings.PRO_UNLOCK), true);

        section("Startup trackers");
        toggle(RunnaSettings.EMBRACE, "Disable Embrace (APM)",
                "Stops the performance monitor: startup spans, session capture and config "
                    + "fetching leave the cold-start path.",
                installed(RunnaSettings.EMBRACE), true);
        toggle(RunnaSettings.ITERABLE, "Disable Iterable (marketing)",
                "Stops in-app marketing messaging and its push handling. Marketing push from "
                    + "Iterable stops; transactional push is unaffected.",
                installed(RunnaSettings.ITERABLE), true);
        toggle(RunnaSettings.APPSFLYER, "Disable AppsFlyer (attribution)",
                "Stops install attribution and session tracking.",
                installed(RunnaSettings.APPSFLYER), true);
        toggle(RunnaSettings.MIXPANEL, "Disable Mixpanel (analytics)",
                "Stops product analytics collection.",
                installed(RunnaSettings.MIXPANEL), true);
        toggle(RunnaSettings.SENTRY, "Disable Sentry (crash reporting)",
                "Stops the native crash-reporting bridge; JavaScript crash capture stops too.",
                installed(RunnaSettings.SENTRY), true);

        section("Privacy");
        toggle(RunnaSettings.FIREBASE_ANALYTICS, "Disable Firebase Analytics events",
                "Screen views, events and user properties logged from JavaScript are dropped. "
                    + "Push (Firebase Messaging) keeps working.",
                installed(RunnaSettings.FIREBASE_ANALYTICS), true);
        toggle(RunnaSettings.FACEBOOK_EVENTS, "Disable Facebook app events",
                "Purchase, product, push-open and profile events logged from JavaScript are "
                    + "dropped. Facebook login keeps working.",
                installed(RunnaSettings.FACEBOOK_EVENTS), true);
        toggle(RunnaSettings.INTERCOM_EVENTS, "Disable Intercom event tracking",
                "Intercom analytics events are skipped; Help Center and Support conversations "
                    + "keep working.",
                installed(RunnaSettings.INTERCOM_EVENTS), true);

        section("Performance");
        toggle(RunnaSettings.EXPO_OTA, "Disable Expo OTA updates",
                "Stops the app from downloading a JavaScript bundle over the patched one on "
                    + "every launch.",
                installed(RunnaSettings.EXPO_OTA), true);

        section("Built-in changes");
        note("Ad identifiers, the pure-JavaScript event trackers, the analytics manifest "
            + "components and the Expo dev deep links are disabled at patch time and are not "
            + "runtime switches.");

        if (installed(RunnaSettings.THEME_COLORS) || installed(RunnaSettings.OVERLAY_COLORS)) {
            section("Appearance");
            optionRow("Themes and colours", "Palettes with live previews, custom colours "
                    + "and overlay artwork.", installed(RunnaSettings.THEME_COLORS),
                    this::showAppearance);
        }

        pauseControl();
        backupControls();
        aboutControls();
    }

    @Override
    protected String aboutText() {
        return "Morphe patches for Runna\n"
            + "Premium unlock, tracker debloat and runtime privacy switches.\n"
            + "Use the group below for updates, feedback and feature requests.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Deliberately minimal: individual switches remain the primary interface.
    }

    // ------------------------------------------------------------- appearance

    /** Opens the appearance screen (palette cards, custom colours, overlay artwork). */
    private void showAppearance() {
        try {
            startActivity(new android.content.Intent(this, RunnaAppearanceActivity.class));
        } catch (Throwable failure) {
            toast("Could not open the appearance screen");
        }
    }

    private static Setting<?>[] definitions() {
        return RunnaSettings.definitions();
    }

    private static boolean installed(String key) {
        return RunnaSettingsStatus.installed(key);
    }
}
