package app.template.extension.phaseai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import app.template.extension.BuildConfig;
import app.template.extension.shared.MorpheLinks;

/**
 * Small dependency-free settings UI shared by Phase AI app adapters.
 *
 * Styled from the host activity's inherited theme: a fixed host-style toolbar,
 * grouped rounded cards with title-left/control-right rows, host colours and a
 * full-width scroll area inset below the status bar and above the navigation bar.
 */
public abstract class PhaseAiSettingsActivity extends Activity {
    private static final int CREATE_BACKUP = 7101;
    private static final int OPEN_BACKUP = 7102;
    private LinearLayout content;
    private LinearLayout currentCard;
    private int currentCardRows;
    /**
     * Host accent color (0 = unresolved; widgets keep the stock styling). The rest of
     * the palette comes from the inherited host application theme itself.
     */
    private int paletteAccent;
    private int pageBackground;

    protected abstract void buildContent(LinearLayout root);

    /** Shared backup/restore/diagnostics defaults; subclasses only override for app-specific data. */
    protected String exportSettings() {
        try {
            return PhaseAiBackup.exportJson(PhaseAiSettings.exportValues());
        } catch (Throwable failure) {
            return "{}";
        }
    }

    protected boolean importSettings(String json) {
        try {
            PhaseAiSettings.importValues(json);
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    protected String diagnosticsSnapshot() {
        StringBuilder report = new StringBuilder("Morphe Phase AI runtime\n");
        Map<PhaseAiDiagnostics.Counter, long[]> snapshot = PhaseAiDiagnostics.snapshot();
        for (Map.Entry<PhaseAiDiagnostics.Counter, long[]> entry : snapshot.entrySet()) {
            long[] values = entry.getValue();
            report.append(entry.getKey().name())
                    .append(": invoked=").append(values[0])
                    .append(" suppressed=").append(values[1])
                    .append(" errors=").append(values[2]).append('\n');
        }
        report.append("Paused: ").append(PhaseAiSettings.isPaused());
        return report.toString();
    }

    protected void resetDiagnostics() {
        PhaseAiDiagnostics.reset();
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            android.app.ActionBar actionBar = getActionBar();
            if (actionBar != null) actionBar.hide();
        } catch (Throwable ignored) {
            // Hosts without a platform ActionBar skip this.
        }
        setTitle("Morphe Settings");
        PhaseAiSettings.init(new SharedPreferencesStore(this));
        resolveHostAccent();
        pageBackground = resolvePageBackground();
        if (pageBackground != 0) {
            try {
                getWindow().setBackgroundDrawable(new ColorDrawable(pageBackground));
            } catch (Throwable ignored) {
                // Keep the host window background.
            }
        }
    }

    /**
     * Resolves the host accent for controls, preferring the theme's own
     * colorAccent/colorControlActivated (night-aware) before named color resources.
     * Very dark accents on dark pages are lightened so switches remain readable.
     */
    private void resolveHostAccent() {
        try {
            int color = themeColor(android.R.attr.colorAccent, 0);
            if (color == 0) color = themeColor(android.R.attr.colorControlActivated, 0);
            if (color == 0) {
                color = PhaseAiTheme.hostColor(this,
                        "colorAccent", "colorSecondary", "colorPrimary", "color_primary",
                        "brand_primary", "primary");
            }
            if (color != 0 && isDarkPage() && luminance(color) < 0.28f) {
                color = blend(color, 0xFFFFFFFF, 0.45f);
            }
            paletteAccent = color;
        } catch (Throwable ignored) {
            paletteAccent = 0;
        }
    }

    private int resolvePageBackground() {
        int color = themeColor(android.R.attr.colorBackground, 0);
        if (color == 0) color = themeColor(android.R.attr.windowBackground, 0);
        if (color == 0) return 0;
        return (color & 0x00FFFFFF) | 0xFF000000;
    }

    private boolean isDarkPage() {
        try {
            int probe = pageBackground;
            if (probe == 0) {
                TextView view = new TextView(this);
                // Dark host pages use light default text; infer from the text colour.
                return luminance(view.getCurrentTextColor()) > 0.5f;
            }
            return luminance(probe) < 0.5f;
        } catch (Throwable ignored) {
            return true;
        }
    }

    @Override protected void onResume() {
        super.onResume();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        if (pageBackground != 0) page.setBackgroundColor(pageBackground);
        page.addView(buildToolbar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        View toolbarRule = new View(this);
        toolbarRule.setBackgroundColor(dividerColor());
        page.addView(toolbarRule, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(8), 0, dp(32));
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        applySystemWindowInsets(page);
        setContentView(page);
        buildContent(content);
    }

    /** Fixed host-style top bar with back affordance and native title colours. */
    private View buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(56));
        bar.setPadding(dp(4), 0, dp(16), 0);

        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        back.setTextColor(primaryTextColor());
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setOnClickListener(view -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(
                dp(48), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText("Morphe Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(primaryTextColor());
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    /**
     * Insets the whole page below the status bar and above the navigation bar so
     * the toolbar and the last row are never tucked under the system bars.
     */
    private void applySystemWindowInsets(View page) {
        try {
            page.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets bars = windowInsets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                } else {
                    view.setPadding(windowInsets.getSystemWindowInsetLeft(),
                            windowInsets.getSystemWindowInsetTop(),
                            windowInsets.getSystemWindowInsetRight(),
                            windowInsets.getSystemWindowInsetBottom());
                }
                return windowInsets;
            });
        } catch (Throwable ignored) {
            // Older platforms simply keep the base padding.
        }
    }

    /** The theme's primary text color, probed from a default TextView. */
    private int primaryTextColor() {
        try {
            TextView probe = new TextView(this);
            return probe.getCurrentTextColor();
        } catch (Throwable ignored) {
            return 0xFFE6E1E5;
        }
    }

    private int secondaryTextColor() {
        int color = themeColor(android.R.attr.textColorSecondary, 0);
        if (color != 0) return color;
        return blend(primaryTextColor(), 0x80000000, 0.28f);
    }

    /** The theme's current default text color with the given alpha, or 0. */
    private int dimmmedCurrentColor(int alpha) {
        try {
            return (primaryTextColor() & 0x00FFFFFF) | (alpha << 24);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Section header: bold secondary text with generous top spacing, the way the
     * host apps start their settings sections.
     */
    protected void section(String title) {
        currentCard = null;
        TextView view = new TextView(this);
        view.setText(title);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(secondaryTextColor());
        view.setPadding(dp(20), dp(18), dp(20), dp(8));
        content.addView(view);
    }

    protected void note(String text) {
        currentCard = null;
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTextColor(secondaryTextColor());
        view.setLineSpacing(dp(2), 1f);
        view.setPadding(dp(20), dp(4), dp(20), dp(10));
        content.addView(view);
    }

    private void ensureCard() {
        if (currentCard != null) return;
        currentCard = new LinearLayout(this);
        currentCard.setOrientation(LinearLayout.VERTICAL);
        currentCard.setBackground(cardBackground());
        try {
            currentCard.setClipToOutline(true);
        } catch (Throwable ignored) {
            // Older platforms skip outline clipping.
        }
        currentCardRows = 0;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(12);
        params.rightMargin = dp(12);
        params.bottomMargin = dp(12);
        content.addView(currentCard, params);
    }

    private void addRow(View row) {
        ensureCard();
        if (currentCardRows > 0) {
            View divider = new View(this);
            divider.setBackgroundColor(dividerColor());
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
     * A rounded card fill for settings rows, following the host apps' grouped-card
     * settings lists. The fill blends the theme's background toward its contrast
     * direction so it reads on both dark and light host themes; failures keep rows flat.
     */
    private Drawable cardBackground() {
        try {
            int background = pageBackground != 0 ? pageBackground : 0;
            if (background == 0) {
                TypedValue value = new TypedValue();
                if (getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                        && value.data != 0) {
                    background = value.data;
                } else {
                    TextView probe = new TextView(this);
                    background = probe.getCurrentTextColor();
                }
            }
            float lum = luminance(background);
            int blend = lum < 0.5f
                    ? Color.argb(26, 255, 255, 255)
                    : Color.argb(18, 0, 0, 0);
            GradientDrawable card = new GradientDrawable();
            card.setColor(blend);
            card.setCornerRadius(dp(16));
            return card;
        } catch (Throwable ignored) {
            return null;
        }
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
            int rippleColor = paletteAccent != 0
                    ? (paletteAccent & 0x00FFFFFF) | 0x33000000
                    : 0x33ffffff;
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Drawable hostDivider() {
        View fallback = new View(this);
        fallback.setBackgroundColor(dividerColor());
        return fallback.getBackground();
    }

    private int dividerColor() {
        int color = themeColor(android.R.attr.dividerHorizontal, 0);
        if (color != 0) return color;
        return dimmmedCurrentColor(0x26);
    }

    /** Tints the switch toward the host accent color; failures keep stock styling. */
    private void applyAccent(Switch view) {
        if (paletteAccent == 0) return;
        try {
            int dimmed = (paletteAccent & 0x00FFFFFF) | 0x40000000;
            ColorStateList tint = new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {-android.R.attr.state_checked}},
                    new int[]{paletteAccent, dimmed});
            Drawable thumb = view.getThumbDrawable();
            if (thumb != null) thumb.setTintList(tint);
            Drawable track = view.getTrackDrawable();
            if (track != null) track.setTintList(tint);
        } catch (Throwable ignored) {
            // Keep the stock switch colors.
        }
    }

    /** Whole-row toggle row matching the host's title-left, switch-right settings rows. */
    private LinearLayout toggleRow(String title, boolean checked,
            android.widget.CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = newRow();
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primaryTextColor());
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch view = new Switch(this);
        view.setChecked(checked);
        view.setContentDescription(title);
        applyAccent(view);
        view.setOnCheckedChangeListener(listener);
        row.addView(view);
        row.setOnClickListener(v -> view.toggle());
        return row;
    }

    protected void toggle(String key, String title, String summary, boolean fallback) {
        addRow(toggleRow(title, PhaseAiSettings.savedBoolean(key, fallback),
                (button, checked) -> PhaseAiSettings.setBoolean(key, checked)));
    }

    /** Adds the switch only when its backing patch was selected in the patch list. */
    protected void toggle(String key, String title, String summary, boolean installed, boolean fallback) {
        if (!installed) return;
        toggle(key, title, summary, fallback);
    }

    protected void modeSelector(String key, String title) {
        choiceSelector(key, title, "AUTO", "ON", "OFF");
    }

    /**
     * One-line numeric row: title on the left, the value field on the right,
     * following the host apps' title-left/value-right settings rows.
     */
    protected void intRow(String key, String title, int fallback, String unit) {
        LinearLayout row = newRow();
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primaryTextColor());
        row.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        EditText field = new EditText(this);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setText(String.valueOf(PhaseAiSettings.savedInt(key, fallback)));
        field.setHint(unit);
        field.setGravity(Gravity.CENTER);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        field.setTextColor(primaryTextColor());
        field.setBackground(outlinedFieldBackground());
        field.setPadding(dp(10), dp(6), dp(10), dp(6));
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable editable) {
                try {
                    int value = Integer.parseInt(editable.toString().trim());
                    PhaseAiSettings.setInt(key, value);
                } catch (NumberFormatException ignored) {
                    // Wait for more digits.
                }
            }
        });
        row.addView(field, new LinearLayout.LayoutParams(
                dp(92), LinearLayout.LayoutParams.WRAP_CONTENT));
        addRow(row);
    }

    /** The outlined rounded box an editable value field draws. */
    private Drawable outlinedFieldBackground() {
        try {
            GradientDrawable box = new GradientDrawable();
            int stroke = dimmmedCurrentColor(0x66);
            if (stroke == 0) stroke = 0x66FFFFFF;
            box.setColor(0x00000000);
            box.setStroke(Math.max(1, dp(1)), stroke);
            box.setCornerRadius(dp(8));
            if (paletteAccent != 0) {
                box.setStroke(Math.max(1, dp(1)),
                        (paletteAccent & 0x00FFFFFF) | 0x66000000);
            }
            return box;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * One-line choice row: title on the left, current value plus chevron on the
     * right. Tapping opens a single-choice dialog instead of an unstyled spinner.
     */
    protected void choiceSelector(String key, String title, String... options) {
        if (options == null || options.length == 0) return;
        LinearLayout row = newRow();
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primaryTextColor());
        label.setSingleLine(true);
        row.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        String[] current = { PhaseAiSettings.store().getString(key, options[0]) };
        TextView value = new TextView(this);
        value.setText(current[0]);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        value.setTextColor(secondaryTextColor());
        value.setSingleLine(true);
        row.addView(value, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(secondaryTextColor());
        chevron.setPadding(dp(8), 0, 0, 0);
        row.addView(chevron);

        row.setOnClickListener(view -> {
            int selected = 0;
            for (int index = 0; index < options.length; index++) {
                if (options[index].equals(current[0])) selected = index;
            }
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setSingleChoiceItems(options, selected, (dialog, which) -> {
                        current[0] = options[which];
                        value.setText(current[0]);
                        PhaseAiSettings.setString(key, current[0]);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        addRow(row);
    }

    /**
     * One-line action row in the host apps' style (title left, chevron right),
     * tappable with the host accent ripple.
     */
    protected void button(String title, Runnable action) {
        LinearLayout row = newRow();
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primaryTextColor());
        label.setSingleLine(true);
        row.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(secondaryTextColor());
        row.addView(chevron);
        row.setOnClickListener(view -> action.run());
        addRow(row);
    }

    /** Non-clickable title/value row used for status lines such as the current account. */
    protected void infoRow(String title, String value) {
        LinearLayout row = newRow();
        row.setClickable(false);
        row.setBackground(null);
        TextView label = new TextView(this);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(primaryTextColor());
        row.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView detail = new TextView(this);
        detail.setText(value == null ? "" : value);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        detail.setTextColor(secondaryTextColor());
        detail.setGravity(Gravity.END);
        detail.setMaxLines(2);
        detail.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(detail);
        addRow(row);
    }

    /**
     * Shared Accounts section: encrypted local session snapshots, separate from server
     * accounts and chats. Add/switch stages an action and restarts the app; remove only
     * deletes the local saved snapshot.
     */
    protected void accountsControls(app.template.extension.phaseai.accounts.AccountSwitcher switcher,
                                    boolean installed, String appName) {
        if (!installed) return;
        section("Accounts");
        toggle(PhaseAiSettings.ACCOUNT_SWITCHING, "Multi-account switching",
                "Keep encrypted local snapshots of each signed-in " + appName +
                        " account and switch without signing out of each. Takes effect on restart.",
                true, true);
        if (switcher == null) {
            note("Saved accounts are unavailable on this build.");
            return;
        }
        try {
            app.template.extension.phaseai.accounts.AccountSession current = switcher.current();
            java.util.List<app.template.extension.phaseai.accounts.AccountStore.StoredEntry> others =
                    switcher.others();
            infoRow("Current account", current == null ? "Not signed in" : displayLabel(current.label(), "Account"));
            note("Snapshots are encrypted on device and store only sign-in state. Chats and other " +
                    "local app data are left untouched; removing a saved account does not delete " +
                    "the server account or its chats.");
            if (current == null) {
                note("Sign in to " + appName + " first, then return here to save this account and add another.");
            }
            button("Add another account", () -> confirmAddAccount(switcher, appName));
            int index = 1;
            for (app.template.extension.phaseai.accounts.AccountStore.StoredEntry entry : others) {
                final String id = entry.id();
                final String label = displayLabel(entry.label(), "Account " + (index + 1));
                button("Switch to " + label, () -> confirmSwitchAccount(switcher, id, label));
                button("Remove " + label, () -> confirmRemoveAccount(switcher, id, label));
                index++;
            }
        } catch (Throwable failure) {
            note("Could not read saved accounts right now.");
        }
    }

    private String displayLabel(String label, String fallback) {
        String cleaned = app.template.extension.phaseai.accounts.AccountSession.cleanLabel(label);
        return cleaned.isEmpty() ? fallback : cleaned;
    }

    private boolean accountsSwitchingEnabled() {
        if (PhaseAiSettings.effectiveBoolean(PhaseAiSettings.ACCOUNT_SWITCHING, true)) return true;
        toast("Turn on Multi-account switching (and disable pause) first");
        return false;
    }

    private void confirmAddAccount(app.template.extension.phaseai.accounts.AccountSwitcher switcher,
                                   String appName) {
        if (!accountsSwitchingEnabled()) return;
        if (switcher.current() == null) {
            toast("Sign in to " + appName + " first");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Add another account")
                .setMessage("The current sign-in is saved encrypted on this device. " + appName +
                        " will restart and open at sign-in so you can add another account. " +
                        "Your chats and local data are not deleted.")
                .setPositiveButton("Save and restart", (dialog, which) -> {
                    if (switcher.prepareAdd()) {
                        if (!app.template.extension.phaseai.accounts.AccountRestart.restart(this)) {
                            toast("Could not restart " + appName);
                        }
                    } else {
                        toast("Could not save the current account");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmSwitchAccount(app.template.extension.phaseai.accounts.AccountSwitcher switcher,
                                      String accountId, String label) {
        if (!accountsSwitchingEnabled()) return;
        new AlertDialog.Builder(this)
                .setTitle("Switch account")
                .setMessage("Switch to " + label + "? The current sign-in is saved encrypted first, " +
                        "then the app restarts to apply the selected account.")
                .setPositiveButton("Switch and restart", (dialog, which) -> {
                    if (switcher.prepareSwitch(accountId)) {
                        if (!app.template.extension.phaseai.accounts.AccountRestart.restart(this)) {
                            toast("Could not restart the app");
                        }
                    } else {
                        toast("Could not restore that saved account");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmRemoveAccount(app.template.extension.phaseai.accounts.AccountSwitcher switcher,
                                      String accountId, String label) {
        new AlertDialog.Builder(this)
                .setTitle("Remove saved account")
                .setMessage("Remove the saved sign-in snapshot for " + label + "? This does not " +
                        "delete the account, chats, or other local data, and you can add it again " +
                        "by signing in. The server session is not revoked.")
                .setPositiveButton("Remove", (dialog, which) -> {
                    if (switcher.remove(accountId)) {
                        toast("Saved account removed");
                        recreate();
                    } else {
                        toast("Could not remove that saved account");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Shared storage maintenance: opt-in deletion of old cached images on app start. */
    protected void storageControls() {
        section("Storage");
        toggle(PhaseAiSettings.CACHE_CLEANUP, "Clear old cached images",
                "On app start, deletes cached image files older than the chosen age from this " +
                        "app's cache. Off by default; nothing outside cache is touched.",
                true, false);
        choiceSelector(PhaseAiSettings.CACHE_CLEANUP_DAYS, "Keep cached images",
                "3 days", "7 days", "30 days");
    }

    /**
     * Standard About section for every Phase AI app: community note, the shared Telegram
     * updates/discussion group link, and the bundle version.
     */
    protected void aboutControls(String appNote) {
        section("About");
        if (appNote != null && !appNote.isEmpty()) {
            note(appNote);
        }
        button("Telegram updates & discussions", () -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MorpheLinks.TELEGRAM_URL)));
            } catch (Throwable failure) {
                toast("Could not open Telegram");
            }
        });
        note("Morphe patches " + BuildConfig.MORPHE_BUNDLE_VERSION);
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

    protected void onQuickSetup(String name) {
    }

    protected void pauseControl() {
        section("Recovery");
        addRow(toggleRow("Pause Morphe", PhaseAiSettings.isPaused(),
                (button, checked) -> {
                    if (checked) PhaseAiSettings.setPaused(true);
                    else PhaseAiPause.turnBackOn(this);
                }));
        note("Safe mode starts after three crashes within one minute. You can also create " +
                "phase-ai-safe-mode in this app's external files directory. Static compatibility " +
                "changes remain installed.");
    }

    protected void backupControls() {
        section("Backup and diagnostics");
        button("Export settings", () -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "phase-ai-settings.json");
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
                .setNeutralButton("Reset counters", (dialog, which) -> {
                    resetDiagnostics();
                    toast("Diagnostics reset");
                })
                .show());
        button("Reset to stock", () -> new AlertDialog.Builder(this)
                .setTitle("Reset runtime settings?")
                .setMessage("This clears feature choices and pause state. It does not remove " +
                        "compatibility patches or restore telemetry manifest components.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    if (PhaseAiPause.resetRecovery(this)) {
                        recreate();
                    } else {
                        toast("Could not remove the external safe-mode marker; settings were not changed");
                    }
                })
                .show());
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == CREATE_BACKUP) {
                try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
                    if (output == null) throw new IOException("No output stream");
                    output.write(exportSettings().getBytes(StandardCharsets.UTF_8));
                }
                toast("Settings exported");
            } else if (requestCode == OPEN_BACKUP) {
                String json;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    if (input == null) throw new IOException("No input stream");
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    int total = 0;
                    int read;
                    while ((read = input.read(buffer)) >= 0) {
                        total += read;
                        if (total > PhaseAiBackup.MAX_BYTES) throw new IOException("Backup too large");
                        output.write(buffer, 0, read);
                    }
                    json = output.toString("UTF-8");
                }
                if (!importSettings(json)) throw new IOException("Backup validation failed");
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

    private int themeColor(int attribute, int fallback) {
        try {
            TypedValue value = new TypedValue();
            if (getTheme().resolveAttribute(attribute, value, true)) {
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                        && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    return value.data;
                }
                if (value.resourceId != 0) {
                    try {
                        return getColor(value.resourceId);
                    } catch (Throwable ignored) {
                        return fallback;
                    }
                }
                return fallback;
            }
        } catch (Throwable ignored) {
            // Fall through.
        }
        return fallback;
    }

    static float luminance(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color)
                + 0.114f * Color.blue(color)) / 255f;
    }

    static int blend(int from, int to, float fraction) {
        return Color.argb(
                Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * fraction),
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * fraction),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * fraction),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * fraction));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
