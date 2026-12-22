package app.template.extension.mydialog;

import android.widget.LinearLayout;

import java.util.List;

import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheSettingsActivity;
import app.template.extension.shared.settings.MorpheTheme;
import app.template.extension.shared.settings.Setting;

/** MyDialog's native Morphe settings page. Only installed patches are interactive. */
public final class MyDialogSettingsActivity extends MorpheSettingsActivity {
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        MorpheSettings.init(this, definitions());
        super.onCreate(savedInstanceState);
    }

    /**
     * MyDialog's own light palette: the brand purple (#880167, sampled from the
     * app's usage card and the user-card phone icon on the running app) as the
     * accent on a white page with light grey cards (#f6f6f6/#333333/#555555,
     * verified against the rendered screens).
     */
    @Override
    protected MorpheTheme theme() {
        String preset = MyDialogThemeRuntime.currentPreset();
        boolean dark = "Dark".equals(preset) || "AMOLED".equals(preset);
        boolean amoled = "AMOLED".equals(preset);
        if (dark) {
            return new MorpheTheme(
                    amoled ? 0xFF000000 : 0xFF16161A, // page background
                    amoled ? 0xFF08080B : 0xFF202027, // card surface
                    0xFF880167, // accent (MyDialog brand purple)
                    0xFFFFFFFF, // text on accent
                    0xFFEDEDF2, // primary text
                    0xFFB9B9C4); // secondary text
        }
        return new MorpheTheme(
                0xFFFFFFFF, // page background
                0xFFF6F6F6, // card surface
                0xFF880167, // accent (MyDialog brand purple)
                0xFFFFFFFF, // text on accent
                0xFF333333, // primary text
                0xFF555555); // secondary text
    }

    @Override
    protected String appTitle() {
        return "Morphe settings";
    }

    @Override
    protected void buildContent(LinearLayout root) {
        section("Privacy");
        toggle(MyDialogSettings.APPSFLYER, "Disable AppsFlyer",
                "Stops attribution and marketing telemetry.", installed(MyDialogSettings.APPSFLYER), true);
        toggle(MyDialogSettings.CLEVERTAP, "Disable CleverTap",
                "Stops session, profile and click attribution telemetry. Push keeps working.",
                installed(MyDialogSettings.CLEVERTAP), true);
        toggle(MyDialogSettings.FIREBASE_PERFORMANCE, "Disable Firebase Performance",
                "Stops network and app-start performance collection.",
                installed(MyDialogSettings.FIREBASE_PERFORMANCE), true);
        toggle(MyDialogSettings.BEACONS, "Harden residual beacons",
                "Drops remaining analytics beacon requests.",
                installed(MyDialogSettings.BEACONS), true);

        section("Permissions");
        note(MyDialogSettingsText.permissionsNote());

        section("Data viewer");
        List<MyDialogTrafficLog.Entry> captured = MyDialogTrafficLog.entries();
        if (captured.isEmpty()) {
            note(MyDialogSettingsText.dataViewerEmpty());
        } else {
            note(captured.size() + " of the last " + MyDialogTrafficLog.MAX_ENTRIES
                    + " account payloads. Tap a row to read it. Secrets are removed "
                    + "before storing; nothing leaves the device.");
            for (int i = captured.size() - 1; i >= 0; i--) {
                addViewerRow(captured.get(i));
            }
        }

        section("Appearance");
        addThemeRow();

        section("Built-in changes");
        note(MyDialogSettingsText.builtInNote());

        pauseControl();
        backupControls();
        aboutControls();
    }

    /** Theme preset row: shows the current preset and opens the single-choice picker. */
    private void addThemeRow() {
        final String[] names = MyDialogThemeRuntime.presetNames().toArray(new String[0]);
        choiceRow("Theme", names, MyDialogThemeRuntime.currentPreset(), true, chosen -> {
            try {
                MyDialogThemeRuntime.setPreset(chosen);
                recreate();
            } catch (Throwable ignored) {
            }
        });
        note("Applies at the next app start. The brand purple is kept in every " +
                "preset; white surfaces and text on accent stay untouched.");
    }

    /** One captured payload: a shared row that opens the body in a scrollable dialog. */
    private void addViewerRow(final MyDialogTrafficLog.Entry entry) {
        optionRow(entry.label() + "  ·  " + MyDialogTrafficLog.age(entry), null, true, () -> {
            try {
                final android.widget.ScrollView scroll = new android.widget.ScrollView(this);
                final android.widget.TextView body = new android.widget.TextView(this);
                body.setText(entry.body);
                body.setTextSize(12);
                body.setTypeface(android.graphics.Typeface.MONOSPACE);
                body.setTextColor(theme().textPrimary);
                body.setPadding(dp(12), dp(12), dp(12), dp(12));
                body.setTextIsSelectable(true);
                scroll.addView(body);
                new android.app.AlertDialog.Builder(this)
                        .setTitle(entry.url)
                        .setView(scroll)
                        .setPositiveButton("Close", null)
                        .show();
            } catch (Throwable ignored) {
            }
        });
    }

    @Override
    protected String aboutText() {
        return "Morphe patches for MyDialog\n"
                + "Runtime settings, privacy controls and feature flags.\n"
                + "Use the group below for updates, feedback and feature requests.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Deliberately minimal: individual switches remain the primary interface.
    }

    static Setting<?>[] definitions() {
        return MyDialogHooks.definitions();
    }

    private static boolean installed(String key) {
        return MyDialogSettingsStatus.installed(key);
    }
}
