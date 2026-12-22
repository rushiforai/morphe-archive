package app.template.extension.shared.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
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
 *
 * <p>Chrome follows the same host-style design as the Phase AI settings page: a
 * fixed host-coloured toolbar, grouped rounded cards with inset row dividers,
 * whole-row toggles, host text/accent colours with a contrast floor, native
 * single-choice dialogs and full-width content inset below the system bars.</p>
 */
public abstract class MorpheSettingsActivity extends Activity {
    private static final int CREATE_BACKUP = 7101;
    private static final int OPEN_BACKUP = 7102;

    private LinearLayout content;
    private LinearLayout currentCard;
    private int currentCardRows;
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
        palette = resolvePalette();
        // The app's own theme carries its splash artwork as the window background.
        // An opaque window of the app's page colour dismisses the splash instead
        // of leaving the launch logo painted over the settings rows.
        getWindow().setBackgroundDrawable(new ColorDrawable(palette.background));
        getWindow().setStatusBarColor(palette.background);
        getWindow().setNavigationBarColor(palette.background);
        applySystemBarIconAppearance();
    }

    @Override
    protected void onResume() {
        super.onResume();
        palette = resolvePalette();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(palette.background);
        // The host app is edge-to-edge on modern target SDKs. Inset the whole page
        // below the status bar and above the navigation bar so the app bar and the
        // last row are never tucked under the system bars.
        applySystemWindowInsets(page);

        page.addView(buildAppBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        View toolbarRule = new View(this);
        toolbarRule.setBackgroundColor(barDividerColor());
        page.addView(toolbarRule, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(palette.background);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(8), dp(12), dp(32));
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(page);
        buildContent(content);
    }

    private MorpheTheme resolvePalette() {
        MorpheTheme selected = theme();
        return selected != null ? selected : MorpheTheme.neutral();
    }

    private void applySystemWindowInsets(View page) {
        try {
            page.setOnApplyWindowInsetsListener((view, insets) -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    android.graphics.Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars()
                                    | WindowInsets.Type.displayCutout());
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                } else {
                    view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                            insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                }
                return insets;
            });
        } catch (Throwable ignored) {
            // Older platforms simply keep the base padding.
        }
    }

    private void applySystemBarIconAppearance() {
        try {
            View decor = getWindow().getDecorView();
            int barIcons = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (android.os.Build.VERSION.SDK_INT >= 27) {
                barIcons |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            int current = decor.getSystemUiVisibility();
            int updated = MorpheTheme.luminance(palette.background) > 0.55f
                    ? current | barIcons
                    : current & ~barIcons;
            decor.setSystemUiVisibility(updated);
        } catch (Throwable ignored) {
            // Keep the host's system bar icon colours.
        }
    }

    /** Fixed host-style top bar: host background, back affordance and bold title. */
    private View buildAppBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(palette.background);
        bar.setMinimumHeight(dp(56));
        bar.setPadding(dp(4), 0, dp(16), 0);

        int textColor = toolbarTextColor();
        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextColor(textColor);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText(appTitle());
        title.setTextColor(textColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    protected void section(String title) {
        currentCard = null;
        TextView view = new TextView(this);
        view.setText(title);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(sectionTextColor());
        view.setPadding(dp(8), dp(18), dp(8), dp(8));
        content.addView(view);
    }

    protected void note(String text) {
        currentCard = null;
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTextColor(sectionTextColor());
        view.setLineSpacing(dp(2), 1f);
        view.setPadding(dp(8), dp(4), dp(8), dp(10));
        content.addView(view);
    }

    /** Starts a grouped rounded card on demand; rows then share it with inset dividers. */
    private void ensureCard() {
        if (currentCard != null) return;
        currentCard = new LinearLayout(this);
        currentCard.setOrientation(LinearLayout.VERTICAL);
        currentCard.setBackground(card(palette.surface, 16));
        try {
            currentCard.setClipToOutline(true);
        } catch (Throwable ignored) {
            // Older platforms skip outline clipping.
        }
        currentCardRows = 0;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        content.addView(currentCard, params);
    }

    private void addRow(View row) {
        ensureCard();
        if (currentCardRows > 0) {
            View divider = new View(this);
            divider.setBackgroundColor(rowDividerColor());
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
            dividerParams.leftMargin = dp(16);
            dividerParams.rightMargin = dp(16);
            currentCard.addView(divider, dividerParams);
        }
        currentCard.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        currentCardRows++;
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(16), dp(10), dp(14), dp(10));
        row.setBackground(selectableBackground());
        return row;
    }

    /**
     * A row ripple tinted with the host accent.
     *
     * The host theme's own selectableItemBackground is NOT reused: some hosts
     * resolve it to a solid brand-colored drawable, which turns every row into a
     * brand-filled block. A locally built RippleDrawable keeps native press feedback.
     */
    private Drawable selectableBackground() {
        try {
            int rippleColor = (accentColor() & 0x00FFFFFF) | 0x33000000;
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, null);
        } catch (Throwable ignored) {
            return null;
        }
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
     * A whole-row toggle: title and summary on the left, switch on the right,
     * tappable anywhere along the row. The same shape the target app uses for
     * its own settings rows.
     */
    protected void addSwitchRow(String title, String summary, boolean checked, boolean installed,
                                java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = newRow();
        row.setAlpha(installed ? 1.0f : 0.45f);
        if (!installed) row.setBackground(null);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTextColor(cardTextColor());
        texts.addView(titleView);

        if (summary != null && !summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            summaryView.setText(summary);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            summaryView.setTextColor(cardSecondaryTextColor());
            summaryView.setPadding(0, dp(2), 0, 0);
            summaryView.setLineSpacing(dp(1), 1f);
            texts.addView(summaryView);
        }

        Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setEnabled(installed);
        toggle.setContentDescription(title);
        tintSwitch(toggle);

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(toggle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        toggle.setOnCheckedChangeListener((button, isChecked) -> {
            if (!installed) return;
            onChange.accept(isChecked);
        });
        if (installed) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        }

        addRow(row);
    }

    /**
     * A card row that opens a picker when tapped (no switch) — theme colours,
     * presets and other choice settings. Shows the current choice as its summary.
     */
    protected void optionRow(String title, String summary, boolean enabled, Runnable onClick) {
        LinearLayout row = newRow();
        row.setAlpha(enabled ? 1.0f : 0.45f);
        if (!enabled) row.setBackground(null);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTextColor(cardTextColor());
        texts.addView(titleView);

        if (summary != null && !summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            summaryView.setText(summary);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            summaryView.setTextColor(cardSecondaryTextColor());
            summaryView.setPadding(0, dp(2), 0, 0);
            summaryView.setLineSpacing(dp(1), 1f);
            texts.addView(summaryView);
        }

        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextColor(cardSecondaryTextColor());
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setPadding(dp(8), 0, 0, 0);
        row.addView(chevron, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (enabled) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> onClick.run());
        }
        addRow(row);
    }

    /**
     * One-line choice row: title on the left, current value and chevron on the
     * right. Tapping opens the platform single-choice dialog (never a bare spinner).
     */
    protected void choiceRow(String title, String[] options, String current, boolean enabled,
                             java.util.function.Consumer<String> onSelected) {
        if (options == null || options.length == 0) return;
        final String[] selected = { current == null ? options[0] : current };
        LinearLayout row = newRow();
        row.setAlpha(enabled ? 1.0f : 0.45f);
        if (!enabled) row.setBackground(null);

        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(cardTextColor());
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView value = new TextView(this);
        value.setText(selected[0]);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        value.setTextColor(cardSecondaryTextColor());
        value.setSingleLine(true);
        row.addView(value, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(cardSecondaryTextColor());
        chevron.setPadding(dp(8), 0, 0, 0);
        row.addView(chevron);

        if (enabled) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> showSingleChoiceDialog(title, options, selected[0], chosen -> {
                selected[0] = chosen;
                value.setText(chosen);
                if (onSelected != null) onSelected.accept(chosen);
            }));
        }
        addRow(row);
    }

    /** Native single-choice dialog shared by choice rows. */
    protected void showSingleChoiceDialog(String title, String[] options, String current,
                                          java.util.function.Consumer<String> onSelected) {
        if (options == null || options.length == 0) return;
        int selected = 0;
        for (int index = 0; index < options.length; index++) {
            if (options[index] != null && options[index].equals(current)) {
                selected = index;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(options, selected, (dialog, which) -> {
                    dialog.dismiss();
                    if (onSelected != null) onSelected.accept(options[which]);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    protected void button(String title, Runnable action) {
        LinearLayout row = newRow();
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(cardTextColor());
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(cardSecondaryTextColor());
        row.addView(chevron);

        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> action.run());
        addRow(row);
    }

    /** Accent-filled call to action (used for the community link). */
    protected void primaryButton(String title, Runnable action) {
        currentCard = null;
        int accent = accentColor();
        int onAccent = MorpheTheme.ensureContrast(palette.onAccent, accent, 4.5f);
        Button view = new Button(this);
        view.setText(title);
        view.setTextColor(onAccent);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setAllCaps(false);
        view.setBackground(card(accent, 16));
        view.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        content.addView(view, params);
        currentCard = null;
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

    /** Switch in the host accent colour, muted when off. */
    private void tintSwitch(Switch toggle) {
        int accent = accentColor();
        int offThumb = MorpheTheme.ensureContrast(
                MorpheTheme.blend(palette.surface, palette.textSecondary, 0.55f),
                palette.surface, 3.0f);
        int offTrack = MorpheTheme.blend(palette.surface, palette.textSecondary, 0.28f);
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
        };
        toggle.setThumbTintList(new ColorStateList(states, new int[] { accent, offThumb }));
        toggle.setTrackTintList(new ColorStateList(states, new int[] {
                withAlpha(accent, 0x66), offTrack }));
    }

    /** Host accent kept readable against the page/card background. */
    private int accentColor() {
        return MorpheTheme.ensureContrast(palette.accent, palette.background, 3.0f);
    }

    private int toolbarTextColor() {
        return MorpheTheme.ensureContrast(palette.textPrimary, palette.background, 4.5f);
    }

    private int cardTextColor() {
        return MorpheTheme.ensureContrast(palette.textPrimary, palette.surface, 4.5f);
    }

    private int cardSecondaryTextColor() {
        return MorpheTheme.ensureContrast(palette.textSecondary, palette.surface, 4.5f);
    }

    private int sectionTextColor() {
        return MorpheTheme.ensureContrast(palette.textSecondary, palette.background, 4.5f);
    }

    private int barDividerColor() {
        return MorpheTheme.blend(palette.background, palette.textSecondary, 0.18f);
    }

    private int rowDividerColor() {
        return MorpheTheme.blend(palette.surface, palette.textSecondary, 0.18f);
    }

    private int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
