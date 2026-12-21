package app.template.extension.mydialog;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;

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

    private int cardSurface() {
        return theme().surface;
    }

    private int primaryText() {
        return theme().textPrimary;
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
                addViewerRow(root, captured.get(i));
            }
        }

        section("Appearance");
        addThemeRow(root);

        section("Built-in changes");
        note(MyDialogSettingsText.builtInNote());

        pauseControl();
        backupControls();
        aboutControls();
    }

    /** Theme preset row: shows the current preset and opens the picker. */
    private void addThemeRow(LinearLayout root) {
        final String current = MyDialogThemeRuntime.currentPreset();
        final FrameLayout card = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable();
        background.setColor(cardSurface());
        background.setCornerRadius(dp(14));
        card.setBackground(background);
        card.setClickable(true);
        card.setFocusable(true);
        card.setPadding(dp(16), dp(10), dp(16), dp(10));

        final TextView label = new TextView(this);
        label.setText("Theme");
        label.setTextColor(primaryText());
        label.setTextSize(14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(label, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.START | Gravity.CENTER_VERTICAL));

        final TextView value = new TextView(this);
        value.setText(current);
        value.setTextColor(0xFF880167);
        value.setTextSize(14);
        value.setGravity(Gravity.CENTER);
        card.addView(value, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.END | Gravity.CENTER_VERTICAL));

        card.setOnClickListener(v -> {
            try {
                final String[] names = MyDialogThemeRuntime.presetNames()
                        .toArray(new String[0]);
                int checked = java.util.Arrays.asList(names).indexOf(
                        MyDialogThemeRuntime.currentPreset());
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Theme")
                        .setSingleChoiceItems(names, Math.max(checked, 0),
                                (dialog, which) -> {
                                    MyDialogThemeRuntime.setPreset(names[which]);
                                    dialog.dismiss();
                                    recreate();
                                })
                        .setNegativeButton("Close", null)
                        .show();
            } catch (Throwable ignored) {
            }
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(6);
        root.addView(card, params);

        note("Applies at the next app start. The brand purple is kept in every " +
                "preset; white surfaces and text on accent stay untouched.");
    }

    /** One captured payload: a card row that opens the body in a scrollable dialog. */
    private void addViewerRow(LinearLayout root, final MyDialogTrafficLog.Entry entry) {
        final FrameLayout card = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable();
        background.setColor(cardSurface());
        background.setCornerRadius(dp(14));
        card.setBackground(background);
        card.setClickable(true);
        card.setFocusable(true);
        card.setPadding(dp(16), dp(10), dp(16), dp(10));

        final TextView label = new TextView(this);
        label.setText(entry.label() + "  ·  " + MyDialogTrafficLog.age(entry));
        label.setTextColor(primaryText());
        label.setTextSize(14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(label, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.START | Gravity.CENTER_VERTICAL));

        final TextView chevron = new TextView(this);
        chevron.setText("›");
        chevron.setTextColor(0xFFF26522);
        chevron.setTextSize(20);
        chevron.setGravity(Gravity.CENTER);
        card.addView(chevron, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.END | Gravity.CENTER_VERTICAL));

        card.setOnClickListener(v -> {
            try {
                final android.widget.ScrollView scroll = new android.widget.ScrollView(this);
                final TextView body = new TextView(this);
                body.setText(entry.body);
                body.setTextSize(12);
                body.setTypeface(Typeface.MONOSPACE);
                body.setTextColor(primaryText());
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

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(6);
        root.addView(card, params);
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
