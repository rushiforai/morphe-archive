package dev.zioyre.ramblercustomendpoint;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.net.HealthChecker;
import dev.zioyre.ramblercustomendpoint.ui.SettingsStyle;

/**
 * Standalone settings screen (registered with {@code exported="false"}), opened from the
 * "Custom endpoint" row injected into Gboard's Voice typing / Rambler settings. Built purely with
 * Android SDK APIs (zero dependencies) and styled to match Gboard's Material You settings UI in
 * both dark and light mode.
 */
public final class CustomEndpointSettingsActivity extends Activity {
    static final String[] BACKEND_LABELS = {
        "Google Rambler (default)",
        "Custom Self-Hosted Endpoint",
    };
    static final String[] MODE_VALUES = {
        CustomEndpointSettings.MODE_AUTO,
        CustomEndpointSettings.MODE_STT_LLM,
        CustomEndpointSettings.MODE_VOXTRAL,
    };
    static final String[] MODE_LABELS = {"Auto (Server Default)", "STT + LLM", "Voxtral"};
    static final String[] SILENCE_LABELS = {"Off", "2 seconds", "3 seconds", "5 seconds", "10 seconds"};

    private final Handler main = new Handler(Looper.getMainLooper());
    private SettingsStyle.Palette palette;
    private boolean loading;
    private boolean testingConnection;
    private Dialog activeDialog;

    // Backing values for every pref_rce_* setting.
    private boolean enabled;
    private String url = "";
    private String token = "";
    private String mode = CustomEndpointSettings.MODE_AUTO;
    private String language = "auto";
    private boolean streamingPartials = true;
    private boolean cleanup = true;
    private int silenceTimeoutMs = CustomEndpointSettings.DEFAULT_SILENCE_TIMEOUT_MS;
    private String customInstruction = "";
    private boolean reuseReRules = true;
    private boolean forwardAppContext;
    private boolean appendOnly = true;
    private boolean forwardDictionary;
    private boolean reTextPipeline = true;
    private boolean statusOverlay = true;
    private boolean fallbackToGoogle;
    private String systemPrompt = CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT;
    private boolean editSelection = true;

    // Chrome views for scroll-linked collapse.
    private LinearLayout toolbar;
    private TextView collapsedTitle;
    private TextView expandedTitle;

    // Preference rows.
    private RowHolder backendRow;
    private RowHolder urlRow;
    private RowHolder tokenRow;
    private RowHolder testRow;
    private RowHolder lastErrorRow;
    private RowHolder modeRow;
    private RowHolder languageRow;
    private SwitchRowHolder partialsRow;
    private SwitchRowHolder cleanupRow;
    private RowHolder silenceRow;
    private RowHolder instructionRow;
    private SwitchRowHolder reuseRulesRow;
    private SwitchRowHolder appContextRow;
    private SwitchRowHolder appendOnlyRow;
    private SwitchRowHolder dictionaryRow;
    private SwitchRowHolder pipelineRow;
    private SwitchRowHolder overlayRow;
    private SwitchRowHolder fallbackToGoogleRow;
    private RowHolder systemPromptRow;
    private SwitchRowHolder editSelectionRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        palette = SettingsStyle.Palette.resolve(this);
        applySystemBars(palette.background);
        setTitle("Rambler Custom Endpoint");
        setContentView(buildContent());
        bind(CustomEndpointSettings.read(this));
        refreshLastError();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshLastError();
    }

    @Override
    protected void onPause() {
        persist();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        dismissActiveDialog();
        super.onDestroy();
    }

    Dialog getActiveDialog() {
        return activeDialog;
    }

    private void applySystemBars(int statusBarColor) {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(statusBarColor);
        window.setNavigationBarColor(palette.navBar);
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(palette.dark ? 0 : lightBars, lightBars);
            }
        } else {
            setLegacyLightSystemBars(decor, !palette.dark);
        }
    }

    @SuppressWarnings("deprecation")
    private static void setLegacyLightSystemBars(View decor, boolean light) {
        int flags = decor.getSystemUiVisibility();
        int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        decor.setSystemUiVisibility(light ? (flags | mask) : (flags & ~mask));
    }

    private View buildContent() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(palette.background);
        page.setFitsSystemWindows(true);

        // Pinned Material 3 top bar (back arrow + title revealed on scroll collapse).
        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setBackgroundColor(palette.background);
        toolbar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        SettingsStyle.BackArrowView back = new SettingsStyle.BackArrowView(this, palette);
        back.setOnClickListener(v -> finish());
        toolbar.addView(back);

        collapsedTitle = new TextView(this);
        collapsedTitle.setText("Rambler Custom Endpoint");
        collapsedTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        collapsedTitle.setTypeface(SettingsStyle.regularFont());
        collapsedTitle.setTextColor(palette.onSurface);
        collapsedTitle.setSingleLine(true);
        collapsedTitle.setEllipsize(TextUtils.TruncateAt.END);
        collapsedTitle.setAlpha(0f);
        LinearLayout.LayoutParams collapsedLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        collapsedLp.setMarginStart(dp(8));
        collapsedLp.setMarginEnd(dp(16));
        toolbar.addView(collapsedTitle, collapsedLp);

        page.addView(toolbar);

        // Scrollable settings list.
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(palette.background);
        scroll.setOnScrollChangeListener((v, sx, sy, osx, osy) -> updateCollapse(sy));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(36));
        scroll.addView(list, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Expanded collapsing header title (matches Gboard's SettingsLib header height).
        expandedTitle = new TextView(this);
        expandedTitle.setText("Rambler Custom Endpoint");
        expandedTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        expandedTitle.setTypeface(SettingsStyle.regularFont());
        expandedTitle.setTextColor(palette.onSurface);
        expandedTitle.setMaxLines(2);
        expandedTitle.setLineSpacing(0f, 1.06f);
        expandedTitle.setPadding(dp(24), dp(44), dp(16), dp(20));
        list.addView(expandedTitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // --- Backend section ---
        addCategory(list, "Backend");
        backendRow = addClickRow(list, "Voice typing backend", "", v -> showBackendDialog());
        addFooterNote(list, "When the custom endpoint is selected, the Rambler mic key and "
                + "Spacebar long-press stream audio only to your gateway — nothing is sent to Google.");

        // --- Gateway section ---
        addCategory(list, "Gateway");
        urlRow = addClickRow(list, "Gateway WebSocket URL", "", v -> showUrlDialog());
        tokenRow = addClickRow(list, "Auth Bearer Token", "", v -> showTokenDialog());
        testRow = addClickRow(list, "Test connection", "Check gateway /v1/rambler/health endpoint",
                v -> testConnection());
        lastErrorRow = addClickRow(list, "Last dictation error", "", v -> {});
        lastErrorRow.title.setTextColor(palette.error);
        lastErrorRow.row.setClickable(false);
        lastErrorRow.row.setVisibility(View.GONE);

        // --- Recognition section ---
        addCategory(list, "Recognition");
        modeRow = addClickRow(list, "Pipeline mode", "", v -> showModeDialog());
        languageRow = addClickRow(list, "Language hint", "", v -> showLanguageDialog());
        partialsRow = addSwitchRow(list, "Streaming partials",
                "Show live composing preview while speaking",
                checked -> {
                    streamingPartials = checked;
                    persist();
                });
        cleanupRow = addSwitchRow(list, "LLM cleanup",
                "Clean up grammar and punctuation with the gateway LLM",
                checked -> {
                    cleanup = checked;
                    persist();
                });
        systemPromptRow = addClickRow(list, "Cleanup prompt", "", v -> showSystemPromptDialog());
        systemPromptRow.summary.setMaxLines(2);
        systemPromptRow.summary.setEllipsize(TextUtils.TruncateAt.END);
        silenceRow = addClickRow(list, "Silence auto-stop", "", v -> showSilenceDialog());

        // --- Privacy & context section ---
        addCategory(list, "Privacy & context");
        instructionRow = addClickRow(list, "Custom instruction", "", v -> showInstructionDialog());
        instructionRow.summary.setMaxLines(2);
        instructionRow.summary.setEllipsize(TextUtils.TruncateAt.END);

        boolean re = RamblerEnhancementsBridge.isInstalled();
        reuseRulesRow = addSwitchRow(list, "Reuse Rambler Enhancements rules",
                "Append default and per-app rules when installed"
                        + (re ? " (detected)" : " (not detected)"),
                checked -> {
                    reuseReRules = checked;
                    persist();
                });
        appContextRow = addSwitchRow(list, "Forward app context",
                "Send app name, field type, and hint to the gateway",
                checked -> {
                    forwardAppContext = checked;
                    persist();
                });
        appendOnlyRow = addSwitchRow(list, "Append-only",
                "Never send surrounding text around the cursor",
                checked -> {
                    appendOnly = checked;
                    persist();
                });
        editSelectionRow = addSwitchRow(list, "Edit selected text by voice",
                "With text selected, say an instruction (\"make this more formal\") to rewrite it",
                checked -> {
                    editSelection = checked;
                    persist();
                });
        dictionaryRow = addSwitchRow(list, "Forward personal dictionary",
                "Send personal dictionary words to improve recognition",
                checked -> {
                    forwardDictionary = checked;
                    persist();
                });
        pipelineRow = addSwitchRow(list, "Apply RE text pipeline",
                "Run Rambler Enhancements snippets, replace, and voice send"
                        + (re ? "" : " (not detected)"),
                checked -> {
                    reTextPipeline = checked;
                    persist();
                });
        overlayRow = addSwitchRow(list, "Fallback status pill",
                "Show overlay only if Gboard's native Rambler header is unavailable",
                checked -> {
                    statusOverlay = checked;
                    persist();
                });
        fallbackToGoogleRow = addSwitchRow(list, "Fall back to Google Rambler",
                "If the gateway cannot be reached when you start, use stock Google Rambler (sends audio to Google)",
                checked -> {
                    fallbackToGoogle = checked;
                    persist();
                });
        addFooterNote(list, "Password fields and fields that opt out of personalized learning never "
                + "forward surrounding text or hints, regardless of these settings.");

        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return page;
    }

    private void updateCollapse(int scrollY) {
        float range = Math.max(1f, dp(84));
        float progress = Math.max(0f, Math.min(1f, scrollY / range));
        expandedTitle.setAlpha(1f - Math.min(1f, progress * 1.6f));
        collapsedTitle.setAlpha(Math.max(0f, (progress - 0.52f) / 0.48f));
        int barColor = SettingsStyle.blend(palette.background, palette.toolbarCollapsed, progress);
        toolbar.setBackgroundColor(barColor);
        Window w = getWindow();
        if (w != null) {
            w.setStatusBarColor(barColor);
        }
    }

    private void bind(CustomEndpointSettings.Snapshot s) {
        loading = true;
        enabled = s.enabled;
        url = s.url;
        token = s.token;
        mode = s.mode;
        language = s.language;
        streamingPartials = s.streamingPartials;
        cleanup = s.cleanup;
        silenceTimeoutMs = s.silenceTimeoutMs;
        customInstruction = s.customInstruction;
        reuseReRules = s.reuseRamblerEnhancementsRules;
        forwardAppContext = s.forwardAppContext;
        appendOnly = s.appendOnly;
        forwardDictionary = s.forwardDictionaryWords;
        reTextPipeline = s.ramblerEnhancementsTextPipeline;
        statusOverlay = s.statusOverlay;
        fallbackToGoogle = s.fallbackToGoogle;
        systemPrompt = s.systemPrompt;
        editSelection = s.editSelection;

        partialsRow.switchView.setCheckedImmediate(streamingPartials);
        cleanupRow.switchView.setCheckedImmediate(cleanup);
        reuseRulesRow.switchView.setCheckedImmediate(reuseReRules);
        appContextRow.switchView.setCheckedImmediate(forwardAppContext);
        appendOnlyRow.switchView.setCheckedImmediate(appendOnly);
        dictionaryRow.switchView.setCheckedImmediate(forwardDictionary);
        pipelineRow.switchView.setCheckedImmediate(reTextPipeline);
        overlayRow.switchView.setCheckedImmediate(statusOverlay);
        fallbackToGoogleRow.switchView.setCheckedImmediate(fallbackToGoogle);
        editSelectionRow.switchView.setCheckedImmediate(editSelection);
        loading = false;
        refreshSummaries();
    }

    private void refreshSummaries() {
        backendRow.summary.setText(BACKEND_LABELS[enabled ? 1 : 0]);
        refreshUrlSummary();
        tokenRow.summary.setText(token.isEmpty() ? "Not set (optional)" : "••••••••");
        modeRow.summary.setText(MODE_LABELS[indexOf(MODE_VALUES, mode)]);
        languageRow.summary.setText(language.isEmpty() ? "auto" : language);
        silenceRow.summary.setText(SILENCE_LABELS[silenceIndex(silenceTimeoutMs)]);
        instructionRow.summary.setText(customInstruction.isEmpty() ? "None" : customInstruction);
        systemPromptRow.summary.setText(
                CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT.equals(systemPrompt)
                        ? "Default" : "Custom: " + systemPrompt.replace('\n', ' '));
    }

    private void refreshUrlSummary() {
        String raw = url.trim();
        if (raw.isEmpty()) {
            if (enabled) {
                urlRow.summary.setTextColor(palette.error);
                urlRow.summary.setText("Required — tap to enter ws:// or wss:// URL");
            } else {
                urlRow.summary.setTextColor(palette.onSurfaceVariant);
                urlRow.summary.setText("Not set");
            }
            return;
        }
        try {
            EndpointUrl.parse(raw);
            urlRow.summary.setTextColor(palette.onSurfaceVariant);
            urlRow.summary.setText(raw);
        } catch (IllegalArgumentException ex) {
            urlRow.summary.setTextColor(palette.error);
            urlRow.summary.setText(raw + " (" + ex.getMessage() + ")");
        }
    }

    private CustomEndpointSettings.Snapshot collect() {
        return new CustomEndpointSettings.Snapshot(
                enabled,
                url,
                token,
                mode,
                language,
                streamingPartials,
                cleanup,
                silenceTimeoutMs,
                customInstruction,
                reuseReRules,
                forwardAppContext,
                appendOnly,
                forwardDictionary,
                reTextPipeline,
                statusOverlay,
                fallbackToGoogle,
                systemPrompt,
                editSelection);
    }

    void persist() {
        if (loading || backendRow == null) {
            return;
        }
        CustomEndpointSettings.Snapshot s = collect();
        CustomEndpointSettings.write(this, s);
        // Keep in-memory fields aligned with Snapshot normalization (e.g. language, url trim).
        url = s.url;
        token = s.token;
        mode = s.mode;
        language = s.language;
        silenceTimeoutMs = s.silenceTimeoutMs;
        customInstruction = s.customInstruction;
        systemPrompt = s.systemPrompt;
        refreshSummaries();
    }

    private void refreshLastError() {
        if (lastErrorRow == null) {
            return;
        }
        String last = CustomEndpointSettings.readLastError(this);
        if (last.isEmpty()) {
            lastErrorRow.row.setVisibility(View.GONE);
        } else {
            lastErrorRow.summary.setText(last);
            lastErrorRow.row.setVisibility(View.VISIBLE);
        }
    }

    private void testConnection() {
        if (testingConnection) {
            return;
        }
        persist();
        final CustomEndpointSettings.Snapshot s = collect();
        final EndpointUrl endpoint = EndpointUrl.parseOrNull(s.url);
        if (endpoint == null) {
            testRow.summary.setTextColor(palette.error);
            testRow.summary.setText("✗ Enter a valid ws:// or wss:// URL first");
            return;
        }
        testingConnection = true;
        testRow.row.setEnabled(false);
        testRow.row.setAlpha(0.6f);
        testRow.summary.setTextColor(palette.onSurfaceVariant);
        testRow.summary.setText("Testing " + endpoint.healthUrl() + " …");
        Thread t = new Thread(() -> {
            final HealthChecker.Result r = HealthChecker.check(endpoint, s.token, 8000);
            main.post(() -> {
                testingConnection = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                testRow.row.setEnabled(true);
                testRow.row.setAlpha(1f);
                testRow.summary.setTextColor(r.ok ? palette.onSurfaceVariant : palette.error);
                testRow.summary.setText(r.describe());
            });
        }, "rce-health");
        t.setDaemon(true);
        t.start();
    }

    // --- Dialogs ------------------------------------------------------------------------------

    private void showBackendDialog() {
        showSingleChoiceDialog(
                "Voice typing backend",
                BACKEND_LABELS,
                enabled ? 1 : 0,
                which -> {
                    enabled = which == 1;
                    persist();
                });
    }

    private void showModeDialog() {
        showSingleChoiceDialog(
                "Pipeline mode",
                MODE_LABELS,
                indexOf(MODE_VALUES, mode),
                which -> {
                    mode = MODE_VALUES[which];
                    persist();
                });
    }

    private void showSilenceDialog() {
        showSingleChoiceDialog(
                "Silence auto-stop",
                SILENCE_LABELS,
                silenceIndex(silenceTimeoutMs),
                which -> {
                    silenceTimeoutMs = CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS[which];
                    persist();
                });
    }

    private void showUrlDialog() {
        showEditTextDialog(
                "Gateway WebSocket URL",
                url,
                "wss://gateway.example.com/v1/rambler/stream",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI,
                false,
                false,
                raw -> {
                    String trimmed = raw.trim();
                    if (trimmed.isEmpty()) {
                        return enabled
                                ? HelperText.error("A gateway URL is required for the custom endpoint.")
                                : HelperText.info("Example: wss://gateway.example.com/v1/rambler/stream");
                    }
                    try {
                        return HelperText.info("→ " + EndpointUrl.parse(trimmed).streamUrl());
                    } catch (IllegalArgumentException ex) {
                        return HelperText.error(ex.getMessage());
                    }
                },
                value -> {
                    url = value.trim();
                    persist();
                });
    }

    private void showTokenDialog() {
        showEditTextDialog(
                "Auth Bearer Token",
                token,
                "Optional bearer token",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                false,
                true,
                raw -> HelperText.info("Sent as Authorization: Bearer … on WebSocket and health requests."),
                value -> {
                    token = value.trim();
                    persist();
                });
    }

    private void showLanguageDialog() {
        showEditTextDialog(
                "Language hint",
                language,
                "auto",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                false,
                false,
                raw -> HelperText.info("BCP-47 tag (e.g. en, zh-TW) or auto. Invalid tags fall back to auto."),
                value -> {
                    language = CustomEndpointSettings.normalizeLanguage(value);
                    persist();
                });
    }

    private void showInstructionDialog() {
        showEditTextDialog(
                "Custom instruction",
                customInstruction,
                "Keep it concise and natural.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                true,
                false,
                raw -> HelperText.info("Sent to the gateway as context.custom_instruction."),
                value -> {
                    customInstruction = value.trim();
                    persist();
                });
    }

    private void showSystemPromptDialog() {
        showEditTextDialog(
                "Cleanup prompt",
                systemPrompt,
                "System prompt for the LLM cleanup step",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                true,
                false,
                raw -> HelperText.info("Sent to the gateway as context.system_prompt. "
                        + "Leave empty to use the default."),
                value -> {
                    systemPrompt = CustomEndpointSettings.normalizeSystemPrompt(value);
                    persist();
                },
                12,
                () -> {
                    systemPrompt = CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT;
                    persist();
                });
    }

    private void showSingleChoiceDialog(
            String title, String[] labels, int selectedIndex, IntConsumer onSelect) {
        Dialog dialog = createBaseDialog();
        LinearLayout card = createDialogCard();

        card.addView(dialogTitle(title));

        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams optLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        optLp.topMargin = dp(8);
        card.addView(options, optLp);

        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setClickable(true);
            item.setFocusable(true);
            item.setBackground(SettingsStyle.roundedRipple(this, palette.ripple, 12));
            item.setPadding(dp(4), dp(12), dp(8), dp(12));

            SettingsStyle.M3RadioView radio =
                    new SettingsStyle.M3RadioView(this, palette, i == selectedIndex);
            item.addView(radio);

            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            tv.setTypeface(SettingsStyle.regularFont());
            tv.setTextColor(palette.onSurface);
            LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tvLp.setMarginStart(dp(16));
            item.addView(tv, tvLp);

            item.setOnClickListener(v -> {
                onSelect.accept(index);
                dialog.dismiss();
            });
            options.addView(item, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        LinearLayout actions = dialogActionsRow();
        actions.addView(SettingsStyle.dialogButton(this, "Cancel", palette, v -> dialog.dismiss()));
        card.addView(actions);

        showDialogCard(dialog, card, false);
    }

    private void showEditTextDialog(
            String title,
            String initialValue,
            String hint,
            int inputType,
            boolean multiLine,
            boolean passwordToggle,
            HelperResolver helperResolver,
            StringConsumer onSave) {
        showEditTextDialog(title, initialValue, hint, inputType, multiLine, passwordToggle,
                helperResolver, onSave, 6, null);
    }

    private void showEditTextDialog(
            String title,
            String initialValue,
            String hint,
            int inputType,
            boolean multiLine,
            boolean passwordToggle,
            HelperResolver helperResolver,
            StringConsumer onSave,
            int maxLines,
            Runnable onReset) {
        Dialog dialog = createBaseDialog();
        LinearLayout card = createDialogCard();

        card.addView(dialogTitle(title));

        EditText input = new EditText(this);
        input.setText(initialValue);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setSingleLine(!multiLine);
        if (multiLine) {
            input.setMinLines(3);
            input.setMaxLines(maxLines);
            input.setVerticalScrollBarEnabled(true);
            input.setGravity(Gravity.TOP | Gravity.START);
        } else {
            input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        }
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        input.setTypeface(SettingsStyle.regularFont());
        input.setTextColor(palette.onSurface);
        input.setHintTextColor(SettingsStyle.withAlpha(palette.onSurfaceVariant, 0x99));
        input.setBackground(SettingsStyle.outlinedBox(
                this, palette.inputBg, palette.primary, 1.5f, 10));
        input.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (initialValue != null && !initialValue.isEmpty()) {
            input.setSelection(initialValue.length());
        }
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(16);
        card.addView(input, inputLp);

        TextView helper = new TextView(this);
        helper.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        helper.setTypeface(SettingsStyle.regularFont());
        helper.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams helperLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        helperLp.topMargin = dp(8);
        card.addView(helper, helperLp);

        Runnable updateHelper = () -> {
            HelperText ht = helperResolver.resolve(input.getText().toString());
            helper.setText(ht.text);
            helper.setTextColor(ht.isError ? palette.error : palette.onSurfaceVariant);
            helper.setVisibility(ht.text.isEmpty() ? View.GONE : View.VISIBLE);
        };
        updateHelper.run();
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateHelper.run();
            }
        });

        if (passwordToggle) {
            CheckBox show = new CheckBox(this);
            show.setText("Show token");
            show.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            show.setTypeface(SettingsStyle.regularFont());
            show.setTextColor(palette.onSurface);
            show.setButtonTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{palette.primary, palette.onSurfaceVariant}));
            show.setOnCheckedChangeListener((b, visible) -> {
                int sel = input.getSelectionEnd();
                input.setInputType(InputType.TYPE_CLASS_TEXT | (visible
                        ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                input.setTypeface(SettingsStyle.regularFont());
                input.setSelection(Math.max(0, sel));
            });
            LinearLayout.LayoutParams showLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            showLp.topMargin = dp(8);
            card.addView(show, showLp);
        }

        LinearLayout actions = dialogActionsRow();
        if (onReset != null) {
            TextView resetBtn = SettingsStyle.dialogButton(this, "Reset to default", palette, v -> {
                onReset.run();
                dialog.dismiss();
            });
            actions.addView(resetBtn);
            // Push Cancel / OK to the end (Material dialog: neutral action on the start side).
            actions.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));
        }
        actions.addView(SettingsStyle.dialogButton(this, "Cancel", palette, v -> dialog.dismiss()));
        TextView okBtn = SettingsStyle.dialogButton(this, "OK", palette, v -> {
            onSave.accept(input.getText().toString());
            dialog.dismiss();
        });
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        okLp.setMarginStart(dp(8));
        actions.addView(okBtn, okLp);
        card.addView(actions);

        showDialogCard(dialog, card, true);
        input.requestFocus();
    }

    private Dialog createBaseDialog() {
        dismissActiveDialog();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setOnDismissListener(d -> {
            if (activeDialog == d) {
                activeDialog = null;
            }
        });
        activeDialog = dialog;
        return dialog;
    }

    private LinearLayout createDialogCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(SettingsStyle.roundedRect(this, palette.dialogBg, 28));
        card.setPadding(dp(24), dp(24), dp(24), dp(18));
        return card;
    }

    private TextView dialogTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tv.setTypeface(SettingsStyle.mediumFont());
        tv.setTextColor(palette.onSurface);
        return tv;
    }

    private LinearLayout dialogActionsRow() {
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(18);
        actions.setLayoutParams(lp);
        return actions;
    }

    private void showDialogCard(Dialog dialog, View card, boolean showKeyboard) {
        FrameLayout wrapper = new FrameLayout(this);
        wrapper.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setContentView(wrapper);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = getResources().getDisplayMetrics();
            int dialogWidth = Math.min(dm.widthPixels - dp(48), dp(360));
            if (dialogWidth <= 0) {
                dialogWidth = ViewGroup.LayoutParams.MATCH_PARENT;
            }
            w.setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(0.55f);
            if (showKeyboard) {
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
        }
        dialog.show();
    }

    private void dismissActiveDialog() {
        if (activeDialog != null) {
            try {
                if (activeDialog.isShowing()) {
                    activeDialog.dismiss();
                }
            } catch (Throwable ignored) {
                // Best effort during teardown.
            }
            activeDialog = null;
        }
    }

    // --- Preference row builders --------------------------------------------------------------

    private void addCategory(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(SettingsStyle.mediumFont());
        tv.setTextColor(palette.categoryAccent);
        tv.setPadding(dp(24), dp(24), dp(16), dp(8));
        parent.addView(tv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private RowHolder addClickRow(
            LinearLayout parent, String titleText, String summaryText, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(SettingsStyle.rectRipple(palette.ripple));
        row.setPadding(dp(24), dp(16), dp(16), dp(16));
        row.setOnClickListener(onClick);

        TextView title = createRowTitle(titleText);
        TextView summary = createRowSummary(summaryText);
        row.addView(title);
        row.addView(summary);
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new RowHolder(row, title, summary);
    }

    private SwitchRowHolder addSwitchRow(
            LinearLayout parent, String titleText, String summaryText, BooleanConsumer onChanged) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(SettingsStyle.rectRipple(palette.ripple));
        row.setPadding(dp(24), dp(16), dp(16), dp(16));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = createRowTitle(titleText);
        TextView summary = createRowSummary(summaryText);
        textCol.addView(title);
        textCol.addView(summary);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginEnd(dp(16));
        row.addView(textCol, textLp);

        SettingsStyle.M3SwitchView sw = new SettingsStyle.M3SwitchView(this, palette);
        sw.setContentDescription(titleText);
        row.addView(sw);

        row.setOnClickListener(v -> {
            sw.toggle();
            onChanged.accept(sw.isChecked());
        });

        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new SwitchRowHolder(row, title, summary, sw);
    }

    private void addFooterNote(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(SettingsStyle.regularFont());
        tv.setTextColor(palette.onSurfaceVariant);
        tv.setLineSpacing(dp(2), 1f);
        tv.setPadding(dp(24), dp(8), dp(16), dp(12));
        parent.addView(tv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private TextView createRowTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tv.setTypeface(SettingsStyle.regularFont());
        tv.setTextColor(palette.onSurface);
        return tv;
    }

    private TextView createRowSummary(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(SettingsStyle.regularFont());
        tv.setTextColor(palette.onSurfaceVariant);
        tv.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        tv.setLayoutParams(lp);
        return tv;
    }

    // --- Helpers ------------------------------------------------------------------------------

    private static int indexOf(String[] values, String v) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(v)) {
                return i;
            }
        }
        return 0;
    }

    private static int silenceIndex(int ms) {
        for (int i = 0; i < CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS.length; i++) {
            if (CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS[i] == ms) {
                return i;
            }
        }
        return 0;
    }

    private int dp(float v) {
        return SettingsStyle.dp(this, v);
    }

    private static final class RowHolder {
        final View row;
        final TextView title;
        final TextView summary;

        RowHolder(View row, TextView title, TextView summary) {
            this.row = row;
            this.title = title;
            this.summary = summary;
        }
    }

    private static final class SwitchRowHolder {
        final View row;
        final TextView title;
        final TextView summary;
        final SettingsStyle.M3SwitchView switchView;

        SwitchRowHolder(View row, TextView title, TextView summary, SettingsStyle.M3SwitchView switchView) {
            this.row = row;
            this.title = title;
            this.summary = summary;
            this.switchView = switchView;
        }
    }

    private static final class HelperText {
        final String text;
        final boolean isError;

        private HelperText(String text, boolean isError) {
            this.text = text;
            this.isError = isError;
        }

        static HelperText info(String text) {
            return new HelperText(text, false);
        }

        static HelperText error(String text) {
            return new HelperText(text, true);
        }
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private interface BooleanConsumer {
        void accept(boolean value);
    }

    private interface StringConsumer {
        void accept(String value);
    }

    private interface HelperResolver {
        HelperText resolve(String value);
    }
}
