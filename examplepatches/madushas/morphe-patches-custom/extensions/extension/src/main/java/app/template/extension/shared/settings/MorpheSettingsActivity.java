package app.template.extension.shared.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import app.template.extension.BuildConfig;
import app.template.extension.shared.MorpheLinks;
import java.nio.charset.StandardCharsets;

/**
 * Shared native settings surface. App adapters only describe their own controls
 * and their own palette — the surface renders in the target app's colours so it
 * looks like a screen of that app, not a generic Morphe page.
 */
public abstract class MorpheSettingsActivity extends Activity {
    private static final int CREATE_BACKUP = 7101;
    private static final int OPEN_BACKUP = 7102;

    private LinearLayout content;
    private MorpheTheme palette;

    protected abstract void buildContent(LinearLayout root);

    protected abstract String appTitle();

    protected abstract String aboutText();

    protected abstract void onQuickSetup(String name);

    /**
     * The target app's own palette. Override to wear the app's identity; the
     * neutral palette is only a fallback for apps without a declared theme.
     */
    protected MorpheTheme theme() {
        return MorpheTheme.neutral();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            android.app.ActionBar actionBar = getActionBar();
            if (actionBar != null) actionBar.hide();
        } catch (Throwable ignored) {
        }
        setTitle(appTitle());
        palette = theme();
        // The app's own theme carries its splash artwork as the window background.
        // An opaque window of the app's page colour dismisses the splash instead
        // of leaving the launch logo painted over the settings rows.
        getWindow().setBackgroundDrawable(new ColorDrawable(palette.background));
        getWindow().setStatusBarColor(palette.background);
        getWindow().setNavigationBarColor(palette.background);
    }

    @Override
    protected void onResume() {
        super.onResume();
        palette = theme();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(palette.background);
        // The host app is edge-to-edge on modern target SDKs. Inset the whole page
        // below the status bar and above the navigation bar so the app bar and the
        // last row are never tucked under the system bars.
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                                | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });

        page.addView(buildAppBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(palette.background);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(16);
        content.setPadding(padding, dp(10), padding, dp(28));
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(page);
        buildContent(content);
    }

    /** Native-style top app bar: host palette, back affordance and bold title. */
    private View buildAppBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(palette.surface);
        bar.setElevation(dp(3));
        bar.setPadding(dp(4), 0, dp(12), 0);

        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextColor(palette.accent);
        back.setTextSize(24);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(44), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText(appTitle());
        title.setTextColor(palette.textPrimary);
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    /** Title row with a back affordance, styled like the app's own header. */
    private void addHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(4), 0, dp(4));

        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextColor(palette.accent);
        back.setTextSize(30);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setPadding(0, 0, dp(10), 0);
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(28), dp(36)));

        TextView title = new TextView(this);
        title.setText(appTitle());
        title.setTextColor(palette.textPrimary);
        title.setTextSize(21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    protected void section(String title) {
        TextView view = new TextView(this);
        view.setText(title.toUpperCase());
        view.setTextSize(12);
        view.setLetterSpacing(0.12f);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(palette.textSecondary);
        view.setPadding(dp(4), dp(20), dp(4), dp(8));
        content.addView(view);
    }

    protected void note(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(13);
        view.setTextColor(palette.textSecondary);
        view.setPadding(dp(4), dp(4), dp(4), dp(8));
        content.addView(view);
    }

    protected void toggle(String key, String title, String summary, boolean installed, boolean fallback) {
        addSwitchRow(title, summary, MorpheSettings.savedBoolean(key, fallback), installed, checked -> {
            try {
                MorpheSettings.setBoolean(key, checked);
            } catch (Throwable failure) {
                toast("Could not save this switch");
            }
        });
    }

    /**
     * A card row carrying a title, a summary and a switch — the same shape the
     * target app uses for its own settings rows.
     */
    protected void addSwitchRow(String title, String summary, boolean checked, boolean installed,
                                java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(10), dp(12));
        row.setBackground(card(palette.surface, 16));
        row.setAlpha(installed ? 1.0f : 0.45f);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(palette.textPrimary);
        texts.addView(titleView);

        if (summary != null && !summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            summaryView.setText(summary);
            summaryView.setTextSize(13);
            summaryView.setTextColor(palette.textSecondary);
            summaryView.setPadding(0, dp(3), 0, 0);
            texts.addView(summaryView);
        }

        Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setEnabled(installed);
        toggle.setShowText(false);
        tintSwitch(toggle);

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(toggle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        toggle.setOnCheckedChangeListener((button, isChecked) -> {
            if (!installed) return;
            onChange.accept(isChecked);
        });
        row.setOnClickListener(v -> {
            if (!installed) return;
            toggle.setChecked(!toggle.isChecked());
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        content.addView(row, params);
    }

    /**
     * A card row that opens a picker when tapped (no switch) — theme colours,
     * presets and other choice settings. Shows the current choice as its summary.
     */
    protected void optionRow(String title, String summary, boolean enabled, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(card(palette.surface, 16));
        row.setAlpha(enabled ? 1.0f : 0.45f);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(palette.textPrimary);
        row.addView(titleView);

        if (summary != null && !summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            summaryView.setText(summary);
            summaryView.setTextSize(13);
            summaryView.setTextColor(palette.textSecondary);
            summaryView.setPadding(0, dp(3), 0, 0);
            row.addView(summaryView);
        }

        row.setOnClickListener(v -> {
            if (enabled) onClick.run();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        content.addView(row, params);
    }

    protected void button(String title, Runnable action) {
        Button view = new Button(this);
        view.setText(title);
        view.setTextColor(palette.accent);
        view.setTextSize(14);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setAllCaps(false);
        view.setBackground(card(palette.surface, 14));
        view.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        content.addView(view, params);
    }

    /** Accent-filled call to action (used for the community link). */
    protected void primaryButton(String title, Runnable action) {
        Button view = new Button(this);
        view.setText(title);
        view.setTextColor(palette.onAccent);
        view.setTextSize(14);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setAllCaps(false);
        view.setBackground(card(palette.accent, 14));
        view.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        content.addView(view, params);
    }

    protected void quickSetup(String name) {
        button(name, () -> {
            try {
                onQuickSetup(name);
                recreate();
            } catch (Throwable failure) {
                toast("Could not apply " + name);
            }
        });
    }

    protected void pauseControl() {
        section("Recovery");
        addSwitchRow("Pause Morphe", "Saved choices stay intact; runtime hooks use stock behavior.",
                MorpheSettings.isPaused(), true, checked -> {
                    try {
                        MorpheSettings.setPaused(checked);
                    } catch (Throwable failure) {
                        toast("Could not change pause state");
                    }
                });
        note("Safe mode starts after three unfinished startups in a row. Static compatibility changes remain installed.");
    }

    protected void backupControls() {
        section("Backup and diagnostics");
        button("Export settings", () -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "morphe-settings.json");
            startActivityForResult(intent, CREATE_BACKUP);
        });
        button("Import settings", () -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            startActivityForResult(intent, OPEN_BACKUP);
        });
        button("Diagnostics", () -> new AlertDialog.Builder(this)
                .setTitle("Runtime diagnostics")
                .setMessage(diagnosticsSnapshot())
                .setPositiveButton("Close", null)
                .show());
        button("Reset to stock", () -> new AlertDialog.Builder(this)
                .setTitle("Reset runtime settings?")
                .setMessage("This clears Morphe choices and pause state. It does not remove static compatibility changes.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    try {
                        MorpheSettings.reset();
                        recreate();
                    } catch (Throwable failure) {
                        toast("Reset failed; settings were not changed");
                    }
                })
                .show());
    }

    protected void aboutControls() {
        section("About");
        note(aboutText());
        primaryButton("Telegram updates & discussions", () -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MorpheLinks.TELEGRAM_URL)));
            } catch (Throwable failure) {
                toast("Could not open Telegram");
            }
        });
        versionFooter();
    }

    /** App and patch versions, at the very bottom of the screen. */
    protected void versionFooter() {
        StringBuilder line = new StringBuilder();
        try {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            CharSequence label = getApplicationInfo().loadLabel(getPackageManager());
            long code = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P
                    ? info.getLongVersionCode()
                    : info.versionCode;
            line.append(label).append(' ').append(info.versionName).append(" (").append(code).append(')');
        } catch (Throwable ignored) {
            line.append("version unknown");
        }
        line.append("\nMorphe patches ").append(BuildConfig.MORPHE_BUNDLE_VERSION);
        note(line.toString());
    }

    protected String diagnosticsSnapshot() {
        return "Ready: " + MorpheSettings.isReady()
                + "\nPaused: " + MorpheSettings.isPaused();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == CREATE_BACKUP) {
                try (var output = getContentResolver().openOutputStream(uri, "wt")) {
                    if (output == null) throw new IllegalStateException("No output stream");
                    output.write(MorpheSettings.export().getBytes(StandardCharsets.UTF_8));
                }
                toast("Settings exported");
            } else if (requestCode == OPEN_BACKUP) {
                StringBuilder json = new StringBuilder();
                try (var input = getContentResolver().openInputStream(uri)) {
                    if (input == null) throw new IllegalStateException("No input stream");
                    byte[] buffer = new byte[4096];
                    int read;
                    while ((read = input.read(buffer)) > 0) {
                        json.append(new String(buffer, 0, read, StandardCharsets.UTF_8));
                    }
                }
                MorpheSettings.restore(json.toString());
                toast("Settings imported");
                recreate();
            }
        } catch (Throwable failure) {
            toast("Backup operation failed; current settings were not changed");
        }
    }

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /** Rounded surface used for cards and buttons. */
    private GradientDrawable card(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    /** Switch in the app's accent colour, muted when off. */
    private void tintSwitch(Switch toggle) {
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        toggle.setThumbTintList(new ColorStateList(states, new int[] { palette.accent, 0xFF6E747D }));
        toggle.setTrackTintList(new ColorStateList(states, new int[] {
                withAlpha(palette.accent, 0x66), 0xFF3E4856 }));
    }

    private int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
