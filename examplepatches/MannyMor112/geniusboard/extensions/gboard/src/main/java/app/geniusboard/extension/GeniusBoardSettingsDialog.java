package app.geniusboard.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GeniusBoardSettingsDialog {
    private static final String[] PROVIDERS = {"openai", "gemini", "claude"};
    private static final String[] PROVIDER_LABELS = {"OpenAI", "Gemini", "Claude"};
    private static final String[] AC_MODES = {"auto", "suggest", "off"};
    private static final String[] AC_LABELS = {"Auto", "Suggest", "Off"};
    private static final int[] WORDS = {1, 2, 3, SuggestionStore.WHOLE_PHRASE};
    private static final String[] WORDS_LABELS = {"1", "2", "3", "Phrase"};
    private static final int[] MEMORY_MINUTES = {0, 60, 240, 1440};
    private static final String[] MEMORY_LABELS = {"Off", "1 hour", "4 hours", "1 day"};
    private static final String[] CONN_MODES = {"direct", "local"};
    private static final String[] CONN_LABELS = {"Direct (Built-in)", "Local Termux"};

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private GeniusBoardSettingsDialog() {}

    public static void show(Context context, IBinder windowToken, Runnable onSaved) {
        final Context appCtx = context.getApplicationContext();
        final boolean isDark = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        final int bgSheet = isDark ? Color.parseColor("#181A1F") : Color.parseColor("#F5F7FB");
        final int bgCard = isDark ? Color.parseColor("#23262E") : Color.parseColor("#FFFFFF");
        final int bgPillOff = isDark ? Color.parseColor("#2E323C") : Color.parseColor("#E6EAF2");
        final int bgInput = isDark ? Color.parseColor("#16181D") : Color.parseColor("#F1F4F9");
        final int strokeColor = isDark ? Color.parseColor("#353945") : Color.parseColor("#D5DCE8");
        final int textPrimary = isDark ? Color.parseColor("#F1F3F4") : Color.parseColor("#1A1C1E");
        final int textSecondary = isDark ? Color.parseColor("#A4ABB6") : Color.parseColor("#5C6370");
        final int accent = Color.parseColor("#3B82F6");
        final int accentText = Color.WHITE;
        final int okColor = isDark ? Color.parseColor("#4ADE80") : Color.parseColor("#15803D");
        final int warnColor = isDark ? Color.parseColor("#FBBF24") : Color.parseColor("#B45309");
        final int errColor = isDark ? Color.parseColor("#F87171") : Color.parseColor("#B91C1C");

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout shell = new LinearLayout(context);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackground(roundRect(bgSheet, dp(context, 22), strokeColor, dp(context, 1)));

        // --- Pinned Header ---
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(context, 20), dp(context, 18), dp(context, 20), dp(context, 12));

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = makeText(context, "✦ GeniusBoard LLM", 19f, textPrimary, true);
        titleRow.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView statusBadge = makeText(context, "", 11.5f, okColor, true);
        statusBadge.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
        titleRow.addView(statusBadge);
        header.addView(titleRow);

        TextView telemetryView = makeText(context, GeniusBoardHook.getLastStatusSummary(appCtx), 12f, textSecondary, false);
        telemetryView.setPadding(0, dp(context, 4), 0, 0);
        header.addView(telemetryView);
        shell.addView(header);

        // --- Scrollable Body ---
        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(true);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(context, 16), dp(context, 2), dp(context, 16), dp(context, 12));
        scrollView.addView(body);
        shell.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // State holders
        final String[] selectedProvider = {GeniusBoardConfig.getProvider(appCtx)};
        final String[] selectedAcMode = {GeniusBoardConfig.getAutocorrectMode(appCtx)};
        final String[] selectedConnMode = {GeniusBoardConfig.getConnectionMode(appCtx)};
        final int[] selectedWords = {GeniusBoardConfig.getMaxWords(appCtx)};
        final int[] selectedMemory = {GeniusBoardConfig.getMemoryMinutes(appCtx)};
        final boolean[] advancedOpen = {false};
        final String[] pendingAuthUrl = {""};

        // --- Card 1: Toggles ---
        LinearLayout togglesCard = makeCard(context, bgCard, strokeColor);
        Switch enabledSwitch = makeSwitch(context, "Enable AI autocomplete & autocorrect",
                GeniusBoardConfig.isEnabled(appCtx), textPrimary, accent, bgPillOff);
        togglesCard.addView(enabledSwitch);

        View div1 = makeDivider(context, strokeColor);
        togglesCard.addView(div1);

        Switch badgeSwitch = makeSwitch(context, "Show ✦ badge on AI suggestions",
                GeniusBoardConfig.isShowAiBadge(appCtx), textPrimary, accent, bgPillOff);
        togglesCard.addView(badgeSwitch);

        togglesCard.addView(makeDivider(context, strokeColor));
        togglesCard.addView(makeText(context, "Most words per suggestion", 14f, textPrimary, false));
        final TextView[] wordsPills = addPillRow(context, togglesCard, WORDS_LABELS);
        body.addView(togglesCard, cardLp(context));

        // --- Card 2: Provider & Account ---
        LinearLayout accountCard = makeCard(context, bgCard, strokeColor);
        accountCard.addView(makeSectionTitle(context, "PROVIDER & ACCOUNT", textSecondary));

        LinearLayout providerRow = new LinearLayout(context);
        providerRow.setOrientation(LinearLayout.HORIZONTAL);
        providerRow.setPadding(0, dp(context, 8), 0, dp(context, 10));
        final TextView[] providerPills = new TextView[PROVIDERS.length];
        for (int i = 0; i < PROVIDERS.length; i++) {
            TextView pill = makePill(context, PROVIDER_LABELS[i], 13f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(context, 38), 1f);
            if (i < PROVIDERS.length - 1) lp.rightMargin = dp(context, 8);
            providerPills[i] = pill;
            providerRow.addView(pill, lp);
        }
        accountCard.addView(providerRow);

        TextView authLine = makeText(context, "", 13f, textSecondary, false);
        authLine.setPadding(0, 0, 0, dp(context, 10));
        accountCard.addView(authLine);

        LinearLayout authBtnRow = new LinearLayout(context);
        authBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView signInPill = makePill(context, "Sign in with OpenAI", 13.5f);
        signInPill.setBackground(roundRect(accent, dp(context, 12), 0, 0));
        signInPill.setTextColor(accentText);
        signInPill.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(0, dp(context, 42), 1f);
        authBtnRow.addView(signInPill, siLp);

        TextView signOutPill = makePill(context, "Sign out", 13f);
        signOutPill.setBackground(roundRect(bgPillOff, dp(context, 12), strokeColor, dp(context, 1)));
        signOutPill.setTextColor(textPrimary);
        LinearLayout.LayoutParams soLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 42));
        soLp.leftMargin = dp(context, 8);
        signOutPill.setPadding(dp(context, 14), 0, dp(context, 14), 0);
        authBtnRow.addView(signOutPill, soLp);
        accountCard.addView(authBtnRow);

        // OAuth Sign-In Box (hidden until OpenAI browser sign-in starts)
        LinearLayout oauthBox = new LinearLayout(context);
        oauthBox.setOrientation(LinearLayout.VERTICAL);
        oauthBox.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        oauthBox.setBackground(roundRect(isDark ? Color.parseColor("#13233E") : Color.parseColor("#E8F0FE"),
                dp(context, 12), accent, dp(context, 1)));
        LinearLayout.LayoutParams obLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        obLp.topMargin = dp(context, 10);
        oauthBox.setVisibility(View.GONE);

        TextView oauthHint = makeText(context,
                "Sign in with ChatGPT in the browser — it finishes automatically when you return. If the browser shows a localhost error, copy the page URL and tap Paste & Finish:",
                12f, textPrimary, false);
        oauthBox.addView(oauthHint);

        EditText callbackUrlInput = makeInput(context, "",
                "Optional: http://localhost:1455/auth/callback?...", false,
                bgInput, strokeColor, textPrimary, textSecondary);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 40));
        cbLp.topMargin = dp(context, 8);
        cbLp.bottomMargin = dp(context, 8);
        oauthBox.addView(callbackUrlInput, cbLp);

        LinearLayout oauthBtnRow = new LinearLayout(context);
        oauthBtnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView openBrowserPill = makePill(context, "Open Browser", 13f);
        openBrowserPill.setBackground(roundRect(accent, dp(context, 10), 0, 0));
        openBrowserPill.setTextColor(accentText);
        LinearLayout.LayoutParams obpLp = new LinearLayout.LayoutParams(0, dp(context, 38), 1f);
        obpLp.rightMargin = dp(context, 8);
        oauthBtnRow.addView(openBrowserPill, obpLp);

        TextView pasteFinishPill = makePill(context, "Paste & Finish", 13f);
        pasteFinishPill.setBackground(roundRect(bgPillOff, dp(context, 10), strokeColor, dp(context, 1)));
        pasteFinishPill.setTextColor(textPrimary);
        oauthBtnRow.addView(pasteFinishPill, new LinearLayout.LayoutParams(0, dp(context, 38), 1f));

        oauthBox.addView(oauthBtnRow);

        // Shown only when the callback listener is unreachable behind the browser (e.g. Power saving)
        TextView batteryPill = makePill(context, "Open Gboard App Info (Battery)", 13f);
        batteryPill.setBackground(roundRect(bgPillOff, dp(context, 10), strokeColor, dp(context, 1)));
        batteryPill.setTextColor(textPrimary);
        batteryPill.setVisibility(View.GONE);
        batteryPill.setOnClickListener(v -> GeniusBoardAuth.openAppBatterySettings(context));
        LinearLayout.LayoutParams bpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 38));
        bpLp.topMargin = dp(context, 8);
        oauthBox.addView(batteryPill, bpLp);
        accountCard.addView(oauthBox, obLp);

        // API key input (shown directly for Gemini/Claude, moved/copied for OpenAI under Advanced or kept accessible)
        LinearLayout keyWrap = new LinearLayout(context);
        keyWrap.setOrientation(LinearLayout.VERTICAL);
        keyWrap.setPadding(0, dp(context, 10), 0, 0);
        TextView keyLabel = makeText(context, "API Key", 12f, textSecondary, false);
        keyWrap.addView(keyLabel);
        EditText apiKeyInput = makeInput(context, GeniusBoardConfig.getApiKey(appCtx, selectedProvider[0]),
                "Paste API key", true, bgInput, strokeColor, textPrimary, textSecondary);
        keyWrap.addView(apiKeyInput, inputLp(context));
        accountCard.addView(keyWrap);
        body.addView(accountCard, cardLp(context));

        // --- Card 3: Model ---
        LinearLayout modelCard = makeCard(context, bgCard, strokeColor);
        modelCard.addView(makeSectionTitle(context, "MODEL", textSecondary));

        HorizontalScrollView modelScroll = new HorizontalScrollView(context);
        modelScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout modelRow = new LinearLayout(context);
        modelRow.setOrientation(LinearLayout.HORIZONTAL);
        modelRow.setPadding(0, dp(context, 8), 0, dp(context, 10));
        modelScroll.addView(modelRow);
        modelCard.addView(modelScroll);

        modelCard.addView(makeText(context, "Custom Model ID", 12f, textSecondary, false));
        EditText modelInput = makeInput(context, GeniusBoardConfig.getModel(appCtx),
                "e.g. gpt-6-luna", false, bgInput, strokeColor, textPrimary, textSecondary);
        modelCard.addView(modelInput, inputLp(context));
        body.addView(modelCard, cardLp(context));

        // --- Card 4: Autocorrect ---
        LinearLayout acCard = makeCard(context, bgCard, strokeColor);
        acCard.addView(makeSectionTitle(context, "AUTOCORRECT", textSecondary));

        final TextView[] acPills = addPillRow(context, acCard, AC_LABELS);
        body.addView(acCard, cardLp(context));

        // --- Card: Screen context ---
        LinearLayout screenCard = makeCard(context, bgCard, strokeColor);
        screenCard.addView(makeSectionTitle(context, "SCREEN CONTEXT", textSecondary));
        Switch screenSwitch = makeSwitch(context, "Understand the chat or page I'm typing in",
                GeniusBoardConfig.isScreenContext(appCtx), textPrimary, accent, bgPillOff);
        screenCard.addView(screenSwitch);
        screenCard.addView(makeDivider(context, strokeColor));
        Switch followSwitch = makeSwitch(context, "Also follow me between apps",
                GeniusBoardConfig.isScreenFollow(appCtx), textPrimary, accent, bgPillOff);
        screenCard.addView(followSwitch);

        TextView screenStatus = makeText(context, "", 12.5f, textSecondary, false);
        screenStatus.setPadding(0, dp(context, 6), 0, dp(context, 8));
        screenCard.addView(screenStatus);

        TextView screenPermissionPill = makePill(context, "Allow Screen Reading", 13.5f);
        screenPermissionPill.setBackground(roundRect(accent, dp(context, 12), 0, 0));
        screenPermissionPill.setTextColor(accentText);
        screenPermissionPill.setOnClickListener(v -> GeniusBoardAuth.openAccessibilitySettings(context));
        screenCard.addView(screenPermissionPill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 42)));

        TextView blockLabel = makeText(context, "Never read these apps (names, separated by commas)",
                12f, textSecondary, false);
        blockLabel.setPadding(0, dp(context, 10), 0, 0);
        screenCard.addView(blockLabel);
        EditText blockInput = makeInput(context, GeniusBoardConfig.getScreenBlockList(appCtx),
                "e.g. Health, Notes", false, bgInput, strokeColor, textPrimary, textSecondary);
        screenCard.addView(blockInput, inputLp(context));
        body.addView(screenCard, cardLp(context));

        // --- Card: Memory & privacy ---
        LinearLayout privacyCard = makeCard(context, bgCard, strokeColor);
        privacyCard.addView(makeSectionTitle(context, "MEMORY & PRIVACY", textSecondary));
        TextView memoryLabel = makeText(context, "Remember earlier messages for", 14f, textPrimary, false);
        memoryLabel.setPadding(0, dp(context, 8), 0, 0);
        privacyCard.addView(memoryLabel);
        final TextView[] memoryPills = addPillRow(context, privacyCard, MEMORY_LABELS);

        TextView privacyNote = makeText(context,
                "Kept in the phone's memory only, and used as context for the same app.\n\n"
                        + "Keys, codes, card and phone numbers, email addresses and passwords are replaced before anything "
                        + "is sent. A password made of ordinary words can be missed. Before typing one, open the "
                        + "keyboard's panel and tap AI on to turn the AI off.",
                12.5f, textSecondary, false);
        privacyNote.setPadding(0, dp(context, 10), 0, dp(context, 10));
        privacyCard.addView(privacyNote);

        TextView sentPill = makePill(context, "Show What Was Last Sent", 13f);
        TextView forgetPill = makePill(context, "Forget Everything Now", 13f);
        for (TextView pill : new TextView[]{sentPill, forgetPill}) {
            pill.setBackground(roundRect(bgPillOff, dp(context, 12), strokeColor, dp(context, 1)));
            pill.setTextColor(textPrimary);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 38));
            lp.bottomMargin = dp(context, 8);
            privacyCard.addView(pill, lp);
        }
        TextView sentPreview = makeText(context, "", 12.5f, textPrimary, false);
        sentPreview.setVisibility(View.GONE);
        privacyCard.addView(sentPreview);
        body.addView(privacyCard, cardLp(context));

        // --- Card 5: Live Test ---
        LinearLayout testCard = makeCard(context, bgCard, strokeColor);
        TextView testBtn = makePill(context, "Test Live Suggestions", 14f);
        testBtn.setBackground(roundRect(accent, dp(context, 12), 0, 0));
        testBtn.setTextColor(accentText);
        testBtn.setTypeface(Typeface.DEFAULT_BOLD);
        testCard.addView(testBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 42)));

        TextView testResult = makeText(context,
                "Runs a real autocomplete query using your current settings.", 12.5f, textSecondary, false);
        testResult.setPadding(dp(context, 4), dp(context, 10), dp(context, 4), 0);
        testCard.addView(testResult);
        body.addView(testCard, cardLp(context));

        // --- Collapsible Card 6: Advanced Settings ---
        LinearLayout advCard = makeCard(context, bgCard, strokeColor);
        TextView advToggle = makeText(context, "Advanced Settings ▸", 13f, textSecondary, true);
        advToggle.setPadding(0, dp(context, 2), 0, dp(context, 2));
        advCard.addView(advToggle);

        LinearLayout advBody = new LinearLayout(context);
        advBody.setOrientation(LinearLayout.VERTICAL);
        advBody.setVisibility(View.GONE);
        advBody.setPadding(0, dp(context, 10), 0, 0);

        advBody.addView(makeText(context, "Connection Mode", 12f, textSecondary, false));
        LinearLayout connRow = new LinearLayout(context);
        connRow.setOrientation(LinearLayout.HORIZONTAL);
        connRow.setPadding(0, dp(context, 6), 0, dp(context, 10));
        final TextView[] connPills = new TextView[CONN_MODES.length];
        for (int i = 0; i < CONN_MODES.length; i++) {
            TextView pill = makePill(context, CONN_LABELS[i], 12.5f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(context, 36), 1f);
            if (i < CONN_MODES.length - 1) lp.rightMargin = dp(context, 8);
            connPills[i] = pill;
            connRow.addView(pill, lp);
        }
        advBody.addView(connRow);

        advBody.addView(makeText(context, "Optional OpenAI API Key override", 12f, textSecondary, false));
        EditText openAiKeyAdv = makeInput(context, GeniusBoardConfig.getApiKey(appCtx, "openai"),
                "sk-... (overrides ChatGPT sign-in)", true, bgInput, strokeColor, textPrimary, textSecondary);
        advBody.addView(openAiKeyAdv, inputLp(context));

        advBody.addView(makeText(context, "Debounce (ms)", 12f, textSecondary, false));
        EditText debounceInput = makeInput(context, String.valueOf(GeniusBoardConfig.getDebounceMs(appCtx)),
                "120", false, bgInput, strokeColor, textPrimary, textSecondary);
        debounceInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        advBody.addView(debounceInput, inputLp(context));

        advBody.addView(makeText(context, "Local Backend URL", 12f, textSecondary, false));
        EditText urlInput = makeInput(context, GeniusBoardConfig.getBackendUrl(appCtx),
                "http://127.0.0.1:8765", false, bgInput, strokeColor, textPrimary, textSecondary);
        advBody.addView(urlInput, inputLp(context));

        advCard.addView(advBody);
        body.addView(advCard, cardLp(context));

        // --- Pinned Footer ---
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 16));
        footer.setBackground(roundRect(bgSheet, dp(context, 0), 0, 0));

        TextView cancelBtn = makePill(context, "Cancel", 14f);
        cancelBtn.setBackground(roundRect(bgPillOff, dp(context, 14), strokeColor, dp(context, 1)));
        cancelBtn.setTextColor(textPrimary);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(context, 44), 1f);
        cLp.rightMargin = dp(context, 10);
        footer.addView(cancelBtn, cLp);

        TextView saveBtn = makePill(context, "Save", 14f);
        saveBtn.setBackground(roundRect(accent, dp(context, 14), 0, 0));
        saveBtn.setTextColor(accentText);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        footer.addView(saveBtn, new LinearLayout.LayoutParams(0, dp(context, 44), 1f));
        shell.addView(footer);

        // --- UI refresh helpers ---
        final Runnable refreshScreenSection = () -> {
            boolean on = screenSwitch.isChecked();
            boolean allowed = ScreenContext.isServiceOn();
            followSwitch.setEnabled(on);
            followSwitch.setAlpha(on ? 1f : 0.45f);
            screenPermissionPill.setVisibility(on && !allowed ? View.VISIBLE : View.GONE);
            String text;
            if (!on) {
                text = "Off. When on, visible text from the app you're typing in is sent to your AI provider.";
            } else if (!allowed) {
                text = "One step left: tap below, open Installed apps, and turn on GeniusBoard screen context. If "
                        + "Android refuses, open Gboard's App info, tap ⋮, then Allow restricted settings.";
            } else {
                text = "✓ On. Visible text goes to your AI provider while you type. Password screens, incognito, banking, "
                        + "wallet and password apps are skipped.";
            }
            screenStatus.setText(text);
            screenStatus.setTextColor(on ? (allowed ? okColor : warnColor) : textSecondary);
        };

        final Runnable refreshHeaderBadge = () -> {
            String prov = selectedProvider[0];
            String conn = selectedConnMode[0];
            if (!enabledSwitch.isChecked()) {
                statusBadge.setText("Off");
                statusBadge.setTextColor(textSecondary);
                statusBadge.setBackground(roundRect(bgPillOff, dp(context, 10), 0, 0));
            } else if ("local".equals(conn)) {
                statusBadge.setText("Local");
                statusBadge.setTextColor(warnColor);
                statusBadge.setBackground(roundRect(isDark ? Color.parseColor("#3B2E12") : Color.parseColor("#FEF3C7"), dp(context, 10), 0, 0));
            } else if (GeniusBoardConfig.hasDirectCredentials(appCtx, prov)) {
                statusBadge.setText("Connected");
                statusBadge.setTextColor(okColor);
                statusBadge.setBackground(roundRect(isDark ? Color.parseColor("#143322") : Color.parseColor("#DCFCE7"), dp(context, 10), 0, 0));
            } else {
                statusBadge.setText("Sign in");
                statusBadge.setTextColor(errColor);
                statusBadge.setBackground(roundRect(isDark ? Color.parseColor("#3B1919") : Color.parseColor("#FEE2E2"), dp(context, 10), 0, 0));
            }
        };

        final Runnable refreshAuthSection = () -> {
            String prov = selectedProvider[0];
            for (int i = 0; i < PROVIDERS.length; i++) {
                boolean active = PROVIDERS[i].equals(prov);
                stylePill(providerPills[i], active, accent, accentText, bgPillOff, textPrimary, strokeColor);
            }

            if ("openai".equals(prov)) {
                boolean oauth = GeniusBoardConfig.isOpenAiSignedIn(appCtx);
                String key = GeniusBoardConfig.getApiKey(appCtx, "openai");
                if (!key.isEmpty()) {
                    authLine.setText("✓ OpenAI API key saved (direct HTTPS)");
                    authLine.setTextColor(okColor);
                } else if (oauth) {
                    authLine.setText("✓ Signed in with OpenAI (ChatGPT)");
                    authLine.setTextColor(okColor);
                } else {
                    authLine.setText("Not signed in — tap below to sign in with ChatGPT");
                    authLine.setTextColor(errColor);
                }
                signInPill.setText(oauth ? "Re-sign in (OpenAI)" : "Sign in with OpenAI");
                signOutPill.setVisibility(oauth ? View.VISIBLE : View.GONE);
                keyWrap.setVisibility(View.GONE);
            } else if ("gemini".equals(prov)) {
                String key = GeniusBoardConfig.getApiKey(appCtx, "gemini");
                authLine.setText(!key.isEmpty() ? "✓ Gemini API key saved (direct HTTPS)"
                        : "Paste a Gemini API key from Google AI Studio");
                authLine.setTextColor(!key.isEmpty() ? okColor : errColor);
                signInPill.setText("Get Gemini API Key");
                signOutPill.setVisibility(View.GONE);
                oauthBox.setVisibility(View.GONE);
                keyLabel.setText("Gemini API Key (AIza...)");
                keyWrap.setVisibility(View.VISIBLE);
            } else {
                String key = GeniusBoardConfig.getApiKey(appCtx, "claude");
                authLine.setText(!key.isEmpty() ? "✓ Claude API key saved (direct HTTPS)"
                        : "Paste a Claude API key from Anthropic Console");
                authLine.setTextColor(!key.isEmpty() ? okColor : errColor);
                signInPill.setText("Get Claude API Key");
                signOutPill.setVisibility(View.GONE);
                oauthBox.setVisibility(View.GONE);
                keyLabel.setText("Anthropic API Key (sk-ant-...)");
                keyWrap.setVisibility(View.VISIBLE);
            }
            refreshHeaderBadge.run();
        };

        final Runnable refreshModelChips = new Runnable() {
            @Override
            public void run() {
                modelRow.removeAllViews();
                String[] presets = GeniusBoardConfig.getPresetModels(selectedProvider[0]);
                String cur = modelInput.getText().toString().trim();
                for (int i = 0; i < presets.length; i++) {
                    final String modelId = presets[i];
                    TextView chip = makePill(context, modelId, 12.5f);
                    chip.setPadding(dp(context, 14), 0, dp(context, 14), 0);
                    stylePill(chip, modelId.equals(cur), accent, accentText, bgPillOff, textPrimary, strokeColor);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 36));
                    if (i < presets.length - 1) lp.rightMargin = dp(context, 8);
                    chip.setOnClickListener(v -> {
                        modelInput.setText(modelId);
                        run();
                    });
                    modelRow.addView(chip, lp);
                }
            }
        };

        final Runnable refreshAcPills = () -> {
            for (int i = 0; i < AC_MODES.length; i++) {
                stylePill(acPills[i], AC_MODES[i].equals(selectedAcMode[0]),
                        accent, accentText, bgPillOff, textPrimary, strokeColor);
            }
        };

        final Runnable refreshNumberPills = () -> {
            for (int i = 0; i < WORDS.length; i++) {
                stylePill(wordsPills[i], WORDS[i] == selectedWords[0],
                        accent, accentText, bgPillOff, textPrimary, strokeColor);
            }
            for (int i = 0; i < MEMORY_MINUTES.length; i++) {
                stylePill(memoryPills[i], MEMORY_MINUTES[i] == selectedMemory[0],
                        accent, accentText, bgPillOff, textPrimary, strokeColor);
            }
        };

        final Runnable refreshConnPills = () -> {
            for (int i = 0; i < CONN_MODES.length; i++) {
                stylePill(connPills[i], CONN_MODES[i].equals(selectedConnMode[0]),
                        accent, accentText, bgPillOff, textPrimary, strokeColor);
            }
            refreshHeaderBadge.run();
        };

        final Runnable persistForm = () -> {
            GeniusBoardConfig.setShowAiBadge(appCtx, badgeSwitch.isChecked());
            GeniusBoardConfig.setMaxWords(appCtx, selectedWords[0]);
            GeniusBoardConfig.setMemoryMinutes(appCtx, selectedMemory[0]);
            String blocked = blockInput.getText().toString().trim();
            // Newly listed apps may have been read already.
            if (selectedMemory[0] == 0 || !blocked.equals(GeniusBoardConfig.getScreenBlockList(appCtx))) {
                ScreenContext.clear();
            }
            GeniusBoardConfig.setScreenBlockList(appCtx, blocked);
            GeniusBoardConfig.setConnectionMode(appCtx, selectedConnMode[0]);
            String prov = selectedProvider[0];
            GeniusBoardConfig.setProvider(appCtx, prov);
            if ("openai".equals(prov)) {
                GeniusBoardConfig.setApiKey(appCtx, "openai", openAiKeyAdv.getText().toString());
            } else {
                GeniusBoardConfig.setApiKey(appCtx, prov, apiKeyInput.getText().toString());
                GeniusBoardConfig.setApiKey(appCtx, "openai", openAiKeyAdv.getText().toString());
            }
            GeniusBoardConfig.setModel(appCtx, modelInput.getText().toString());
            GeniusBoardConfig.setAutocorrectMode(appCtx, selectedAcMode[0]);
            GeniusBoardConfig.setBackendUrl(appCtx, urlInput.getText().toString());
            try {
                GeniusBoardConfig.setDebounceMs(appCtx,
                        Integer.parseInt(debounceInput.getText().toString().trim()));
            } catch (NumberFormatException ignored) {}
        };

        // --- Wire listeners ---
        // These switches are saved at once: turning one off must work even if the sheet is then dismissed.
        enabledSwitch.setOnCheckedChangeListener((b, on) -> {
            GeniusBoardConfig.setEnabled(appCtx, on);
            refreshHeaderBadge.run();
        });
        screenSwitch.setOnCheckedChangeListener((b, on) -> {
            GeniusBoardConfig.setScreenContext(appCtx, on);
            if (!on) ScreenContext.clear();
            refreshScreenSection.run();
        });
        followSwitch.setOnCheckedChangeListener((b, on) -> {
            GeniusBoardConfig.setScreenFollow(appCtx, on);
            if (!on) ScreenContext.clear();
        });
        sentPill.setOnClickListener(v -> {
            sentPreview.setVisibility(View.VISIBLE);
            String sent = GeniusBoardClient.lastSent();
            if (!sent.isEmpty()) {
                sentPreview.setText(sent);
                return;
            }
            sentPreview.setText("Nothing sent yet.");
            if (!screenSwitch.isChecked() || !ScreenContext.isServiceOn()) return;
            IO_EXECUTOR.execute(() -> {
                String own = ScreenContext.readOwnScreen(appCtx);
                MAIN_HANDLER.post(() -> sentPreview.setText(own.isEmpty()
                        ? "Nothing sent yet, and this screen could not be read. Try turning screen reading off and on."
                        : "Nothing sent yet. Screen reading works; for example, it can see this page:\n\n" + own));
            });
        });
        forgetPill.setOnClickListener(v -> {
            ScreenContext.clear();
            GeniusBoardClient.forget();
            sentPreview.setText("Forgotten. Nothing is remembered now.");
            sentPreview.setVisibility(View.VISIBLE);
        });

        for (int i = 0; i < WORDS.length; i++) {
            final int words = WORDS[i];
            wordsPills[i].setOnClickListener(v -> {
                selectedWords[0] = words;
                refreshNumberPills.run();
            });
        }

        for (int i = 0; i < MEMORY_MINUTES.length; i++) {
            final int minutes = MEMORY_MINUTES[i];
            memoryPills[i].setOnClickListener(v -> {
                selectedMemory[0] = minutes;
                refreshNumberPills.run();
            });
        }

        for (int i = 0; i < PROVIDERS.length; i++) {
            final String nextProv = PROVIDERS[i];
            providerPills[i].setOnClickListener(v -> {
                if (nextProv.equals(selectedProvider[0])) return;
                // Save previous provider's key
                if ("openai".equals(selectedProvider[0])) {
                    GeniusBoardConfig.setApiKey(appCtx, "openai", openAiKeyAdv.getText().toString());
                } else {
                    GeniusBoardConfig.setApiKey(appCtx, selectedProvider[0], apiKeyInput.getText().toString());
                }
                selectedProvider[0] = nextProv;
                apiKeyInput.setText(GeniusBoardConfig.getApiKey(appCtx, nextProv));
                modelInput.setText(GeniusBoardConfig.defaultModelForProvider(nextProv));
                refreshAuthSection.run();
                refreshModelChips.run();
            });
        }

        for (int i = 0; i < AC_MODES.length; i++) {
            final String mode = AC_MODES[i];
            acPills[i].setOnClickListener(v -> {
                selectedAcMode[0] = mode;
                refreshAcPills.run();
            });
        }

        for (int i = 0; i < CONN_MODES.length; i++) {
            final String mode = CONN_MODES[i];
            connPills[i].setOnClickListener(v -> {
                selectedConnMode[0] = mode;
                refreshConnPills.run();
            });
        }

        advToggle.setOnClickListener(v -> {
            advancedOpen[0] = !advancedOpen[0];
            advBody.setVisibility(advancedOpen[0] ? View.VISIBLE : View.GONE);
            advToggle.setText(advancedOpen[0] ? "Advanced Settings ▾" : "Advanced Settings ▸");
        });

        final GeniusBoardAuth.OAuthCallback oauthCallback = new GeniusBoardAuth.OAuthCallback() {
            @Override
            public void onAuthStarted(String authUrl) {
                pendingAuthUrl[0] = authUrl;
                batteryPill.setVisibility(View.GONE);
                oauthBox.setVisibility(View.VISIBLE);
                authLine.setText("Waiting for ChatGPT sign-in in browser...");
                authLine.setTextColor(warnColor);
                testResult.setText("Sign in via browser, then return here to finish.");
                testResult.setTextColor(textSecondary);
            }

            @Override
            public void onStatus(String status) {
                authLine.setText(status);
                authLine.setTextColor(warnColor);
                testResult.setText(status);
                testResult.setTextColor(warnColor);
            }

            @Override
            public void onLoopbackBlocked() {
                String msg = "Power saving is blocking Gboard's sign-in. Turn Power saving off, or set Gboard's "
                        + "Battery to Unrestricted, then sign in again.";
                batteryPill.setVisibility(View.VISIBLE);
                authLine.setText(msg);
                authLine.setTextColor(errColor);
                testResult.setText(msg);
                testResult.setTextColor(errColor);
                Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onSuccess(String message) {
                pendingAuthUrl[0] = "";
                callbackUrlInput.setText("");
                oauthBox.setVisibility(View.GONE);
                selectedConnMode[0] = "direct";
                refreshConnPills.run();
                refreshAuthSection.run();
                testResult.setText(message);
                testResult.setTextColor(okColor);
                if (onSaved != null) onSaved.run();
            }

            @Override
            public void onError(String error) {
                if (error != null && (error.contains("Copy the redirect URL")
                        || error.contains("No authorization code")
                        || error.contains("Could not parse"))) {
                    authLine.setText(error);
                    authLine.setTextColor(warnColor);
                    testResult.setText(error);
                    testResult.setTextColor(warnColor);
                    return;
                }
                pendingAuthUrl[0] = "";
                oauthBox.setVisibility(View.GONE);
                refreshAuthSection.run();
                testResult.setText(error);
                testResult.setTextColor(errColor);
            }
        };

        signInPill.setOnClickListener(v -> {
            String prov = selectedProvider[0];
            if ("openai".equals(prov)) {
                authLine.setText("Opening ChatGPT sign-in...");
                authLine.setTextColor(warnColor);
                testResult.setText("Starting OpenAI browser sign-in...");
                testResult.setTextColor(textSecondary);
                GeniusBoardAuth.startOpenAiSignIn(context, oauthCallback);
            } else if ("gemini".equals(prov)) {
                GeniusBoardAuth.openUrlInBrowser(context, GeniusBoardAuth.GEMINI_KEY_URL);
                testResult.setText("Opened Google AI Studio — copy your key and paste it above.");
            } else {
                GeniusBoardAuth.openUrlInBrowser(context, GeniusBoardAuth.CLAUDE_KEY_URL);
                testResult.setText("Opened Anthropic Console — copy your key and paste it above.");
            }
        });

        openBrowserPill.setOnClickListener(v -> {
            if (!pendingAuthUrl[0].isEmpty()) {
                GeniusBoardAuth.openSignInTab(context, pendingAuthUrl[0]);
            }
        });

        pasteFinishPill.setOnClickListener(v -> {
            String raw = callbackUrlInput.getText().toString().trim();
            if (raw.isEmpty()) {
                raw = GeniusBoardAuth.readClipboardText(appCtx);
                if (!raw.isEmpty()) {
                    callbackUrlInput.setText(raw);
                }
            }
            GeniusBoardAuth.completeOpenAiFromCallbackUrl(context, raw, oauthCallback);
        });

        shell.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (hasFocus) refreshScreenSection.run();
            if (hasFocus && !pendingAuthUrl[0].isEmpty()) {
                GeniusBoardAuth.nudgePendingAuth();
            }
        });

        signOutPill.setOnClickListener(v -> {
            GeniusBoardAuth.cancelPendingSignIn();
            GeniusBoardConfig.clearOpenAiAuth(appCtx);
            pendingAuthUrl[0] = "";
            callbackUrlInput.setText("");
            oauthBox.setVisibility(View.GONE);
            refreshAuthSection.run();
            testResult.setText("Signed out of OpenAI.");
            if (onSaved != null) onSaved.run();
        });

        testBtn.setOnClickListener(v -> {
            persistForm.run();
            refreshAuthSection.run();
            testResult.setText("Testing live suggestions...");
            testResult.setTextColor(warnColor);
            IO_EXECUTOR.execute(() -> {
                String res = GeniusBoardClient.testLiveConnection(appCtx);
                boolean ok = res.startsWith("Connected");
                MAIN_HANDLER.post(() -> {
                    testResult.setText(res);
                    testResult.setTextColor(ok ? okColor : errColor);
                });
            });
        });

        cancelBtn.setOnClickListener(v -> {
            if (pendingAuthUrl[0].isEmpty()) {
                GeniusBoardAuth.cancelPendingSignIn();
            }
            dialog.dismiss();
        });

        saveBtn.setOnClickListener(v -> {
            persistForm.run();
            if (onSaved != null) onSaved.run();
            dialog.dismiss();
        });

        // Initial render
        refreshScreenSection.run();
        refreshAuthSection.run();
        refreshModelChips.run();
        refreshAcPills.run();
        refreshNumberPills.run();
        refreshConnPills.run();

        dialog.setContentView(shell);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int w = (int) (dm.widthPixels * 0.94f);
            int h = (int) (dm.heightPixels * 0.86f);
            if (windowToken != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.token = windowToken;
                lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
                window.setAttributes(lp);
                window.addFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            }
            window.setLayout(w, h);
        }
        dialog.show();
    }

    private static LinearLayout makeCard(Context ctx, int bg, int stroke) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14));
        card.setBackground(roundRect(bg, dp(ctx, 16), stroke, dp(ctx, 1)));
        return card;
    }

    private static LinearLayout.LayoutParams cardLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 12);
        return lp;
    }

    private static LinearLayout.LayoutParams inputLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 42));
        lp.topMargin = dp(ctx, 4);
        lp.bottomMargin = dp(ctx, 8);
        return lp;
    }

    private static View makeDivider(Context ctx, int color) {
        View v = new View(ctx);
        v.setBackgroundColor(color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.topMargin = dp(ctx, 10);
        lp.bottomMargin = dp(ctx, 10);
        v.setLayoutParams(lp);
        return v;
    }

    private static Switch makeSwitch(Context ctx, String text, boolean checked, int textColor, int accent, int offTrack) {
        Switch sw = new Switch(ctx);
        sw.setText(text);
        sw.setTextColor(textColor);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sw.setChecked(checked);
        sw.setMinHeight(dp(ctx, 36));
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[]{Color.WHITE, Color.parseColor("#E0E3E8")}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{accent, offTrack}));
        return sw;
    }

    private static TextView makeSectionTitle(Context ctx, String text, int color) {
        TextView tv = makeText(ctx, text, 11f, color, true);
        tv.setLetterSpacing(0.08f);
        return tv;
    }

    private static TextView makeText(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView makePill(Context ctx, String text, float sp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        return tv;
    }

    /** Adds a row of equally wide choices to {@code parent}. */
    private static TextView[] addPillRow(Context ctx, LinearLayout parent, String[] labels) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(ctx, 8), 0, 0);
        TextView[] pills = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            pills[i] = makePill(ctx, labels[i], 13f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(ctx, 38), 1f);
            if (i < labels.length - 1) lp.rightMargin = dp(ctx, 8);
            row.addView(pills[i], lp);
        }
        parent.addView(row);
        return pills;
    }

    private static void stylePill(TextView pill, boolean selected, int accent, int accentText,
                                  int bgOff, int textOff, int stroke) {
        if (selected) {
            pill.setBackground(roundRect(accent, dp(pill.getContext(), 12), 0, 0));
            pill.setTextColor(accentText);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            pill.setBackground(roundRect(bgOff, dp(pill.getContext(), 12), stroke, dp(pill.getContext(), 1)));
            pill.setTextColor(textOff);
            pill.setTypeface(Typeface.DEFAULT);
        }
    }

    private static EditText makeInput(Context ctx, String value, String hint, boolean password,
                                      int bg, int stroke, int textColor, int hintColor) {
        EditText et = new EditText(ctx);
        et.setText(value == null ? "" : value);
        et.setHint(hint);
        et.setTextColor(textColor);
        et.setHintTextColor(hintColor);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        et.setSingleLine(true);
        et.setPadding(dp(ctx, 12), 0, dp(ctx, 12), 0);
        et.setBackground(roundRect(bg, dp(ctx, 10), stroke, dp(ctx, 1)));
        if (password) {
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        return et;
    }

    private static GradientDrawable roundRect(int fill, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radius);
        if (strokeWidth > 0) {
            d.setStroke(strokeWidth, strokeColor);
        }
        return d;
    }

    private static int dp(Context ctx, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics());
    }
}
