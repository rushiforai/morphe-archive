package com.custom.gboard.extension;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.UserManager;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import org.json.JSONObject;

public final class CustomSettingsHelper {

    /**************************************************************************
     *                        CONSTANTS & STORAGE KEYS                        *
     **************************************************************************/

    public static final String ACTION_OPEN_CUSTOMIZATION =
            "com.custom.gboard.OPEN_CUSTOMIZATION";

    private static final String PREFS_NAME = "gboard_customization_prefs";
    private static final String KEY_SNIPPET_PREFIX = "digit_snippet_";
    private static final String KEY_FAVEMOJI_ENABLED = "favemoji_enabled";
    private static final String KEY_EMOJI_PICKER_COLUMNS = "emoji_picker_columns";
    private static final String KEY_FAVEMOJI_LIST = "favemoji_list";
    private static final String KEY_HIDE_UNDO_SUGGESTIONS = "hide_undo_suggestions";
    private static final String KEY_GEMINI_API_KEY = "gemini_api_key";

    private static final long RESTART_ICON_ROTATION_MS = 700L;
    private static final long RESTART_DELAY_MS = 500L;

    private static final String RESTART_GUARD_CLASS =
            "dev.jason.gboardpatches.extension.settings.GboardRestartCrashRecoveryGuard";

    private static final String FLAG_UNDO_MAX_CHUNK = "undo_max_chunk";
    private static final String FLAG_EMOJI_PICKER_COLUMNS = "emoji_picker_columns";

    private static final Long ZERO_LONG = 0L;
    private static final Integer ZERO_INT = 0;

    /**************************************************************************
     *                          IN-MEMORY CACHE                               *
     **************************************************************************/

    private static volatile Context appContext = null;
    private static volatile boolean cacheLoaded = false;

    private static final String[] cachedSnippets = new String[10];
    private static volatile boolean cachedFavemojiEnabled = false;
    private static volatile int cachedEmojiPickerColumns = 0;
    private static volatile String cachedFavemojiList = "";
    private static volatile boolean cachedFavemojiActive = false;
    private static volatile boolean cachedHideUndoSuggestions = false;
    private static volatile String cachedGeminiApiKey = "";

    private CustomSettingsHelper() {
    }

    /**************************************************************************
     *                     INITIALIZATION & DATA ACCESS                       *
     **************************************************************************/

    public static void ensureInitializedFromView(View view) {
        if (view != null) {
            ensureInitialized(view.getContext());
        }
    }

    public static void ensureInitialized(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        if (appContext == null) {
            appContext = app;
        }
        if (!cacheLoaded) {
            reloadCache(app);
        }
    }

    private static boolean isUserUnlocked(Context context) {
        if (context == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return true;
        }
        try {
            UserManager userManager = (UserManager) context.getSystemService(Context.USER_SERVICE);
            return userManager == null || userManager.isUserUnlocked();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static synchronized void reloadCache(Context context) {
        if (context == null || !isUserUnlocked(context)) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        for (int i = 0; i < 10; i++) {
            String value = prefs.getString(KEY_SNIPPET_PREFIX + i, "");
            cachedSnippets[i] = value != null ? value : "";
        }
        cachedFavemojiEnabled = prefs.getBoolean(KEY_FAVEMOJI_ENABLED, false);
        cachedEmojiPickerColumns = prefs.getInt(KEY_EMOJI_PICKER_COLUMNS, 0);
        String favList = prefs.getString(KEY_FAVEMOJI_LIST, "");
        cachedFavemojiList = favList != null ? favList : "";
        cachedFavemojiActive = cachedFavemojiEnabled && !cachedFavemojiList.trim().isEmpty();

        cachedHideUndoSuggestions = prefs.getBoolean(KEY_HIDE_UNDO_SUGGESTIONS, false);
        String apiKey = prefs.getString(KEY_GEMINI_API_KEY, "");
        cachedGeminiApiKey = apiKey != null ? apiKey : "";
        cacheLoaded = true;
    }

    public static String getSnippet(int digit) {
        if (digit < 0 || digit > 9) {
            return "";
        }
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        String value = cachedSnippets[digit];
        return value != null ? value : "";
    }

    public static boolean isFavemojiEnabled() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedFavemojiEnabled;
    }

    public static int getEmojiPickerColumns() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedEmojiPickerColumns;
    }

    public static String getFavemojiList() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedFavemojiList != null ? cachedFavemojiList : "";
    }

    public static boolean isFavemojiActive() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedFavemojiActive;
    }

    public static boolean isHideUndoSuggestionsEnabled() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedHideUndoSuggestions;
    }

    public static String getGeminiApiKey() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedGeminiApiKey != null ? cachedGeminiApiKey : "";
    }

    public static Object applyFlagOverride(String flagName, Object stockResult) {
        try {
            if (flagName == null || !(stockResult instanceof Number)) {
                return stockResult;
            }
            if (FLAG_UNDO_MAX_CHUNK.equals(flagName)) {
                if (!cacheLoaded) {
                    ensureInitializedFromActivityThread();
                }
                if (cachedHideUndoSuggestions) {
                    return (stockResult instanceof Integer) ? ZERO_INT : ZERO_LONG;
                }
                return stockResult;
            }
            if (FLAG_EMOJI_PICKER_COLUMNS.equals(flagName)) {
                if (!cacheLoaded) {
                    ensureInitializedFromActivityThread();
                }
                if (cachedEmojiPickerColumns > 0) {
                    return (stockResult instanceof Integer)
                            ? Integer.valueOf(cachedEmojiPickerColumns)
                            : Long.valueOf(cachedEmojiPickerColumns);
                }
                return stockResult;
            }
            return stockResult;
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    private static void ensureInitializedFromActivityThread() {
        if (cacheLoaded) {
            return;
        }
        Context reflected = reflectApplicationContext("android.app.ActivityThread", "currentApplication");
        if (reflected == null) {
            reflected = reflectApplicationContext("android.app.AppGlobals", "getInitialApplication");
        }
        if (reflected != null) {
            ensureInitialized(reflected);
        }
    }

    private static Context reflectApplicationContext(String className, String methodName) {
        try {
            Method method = Class.forName(className).getDeclaredMethod(methodName);
            method.setAccessible(true);
            Object appObj = method.invoke(null);
            if (appObj instanceof Context) {
                Context context = (Context) appObj;
                Context resolved = context.getApplicationContext();
                return resolved != null ? resolved : context;
            }
        } catch (Throwable ignored) {
            // Fallback: will initialize on onStartInputView.
        }
        return null;
    }

    private static synchronized String saveAll(
            Context context,
            String[] snippets,
            boolean favemojiEnabled,
            int emojiPickerColumns,
            String favemojiList,
            boolean hideUndoSuggestions,
            String apiKey) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        appContext = app;

        SharedPreferences.Editor editor =
                app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        for (int i = 0; i < 10; i++) {
            String value = (snippets != null && i < snippets.length && snippets[i] != null)
                    ? snippets[i]
                    : "";
            cachedSnippets[i] = value;
            editor.putString(KEY_SNIPPET_PREFIX + i, value);
        }

        int safeCols = emojiPickerColumns > 0 ? emojiPickerColumns : 0;
        String safeFavemojis = favemojiList != null ? favemojiList : "";
        cachedFavemojiEnabled = favemojiEnabled;
        cachedEmojiPickerColumns = safeCols;
        cachedFavemojiList = safeFavemojis;
        cachedFavemojiActive = favemojiEnabled && !safeFavemojis.trim().isEmpty();
        editor.putBoolean(KEY_FAVEMOJI_ENABLED, favemojiEnabled);
        editor.putInt(KEY_EMOJI_PICKER_COLUMNS, safeCols);
        editor.putString(KEY_FAVEMOJI_LIST, safeFavemojis);

        cachedHideUndoSuggestions = hideUndoSuggestions;
        editor.putBoolean(KEY_HIDE_UNDO_SUGGESTIONS, hideUndoSuggestions);

        String safeKey = apiKey != null ? apiKey.trim() : "";
        cachedGeminiApiKey = safeKey;
        editor.putString(KEY_GEMINI_API_KEY, safeKey);
        editor.commit();
        cacheLoaded = true;

        return FavemojiHelper.syncFavoritesToDatabase(app, favemojiEnabled, safeFavemojis);
    }

    private static int parsePositiveInt(String raw) {
        if (raw == null) {
            return 0;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        try {
            int parsed = Integer.parseInt(trimmed);
            return parsed > 0 ? parsed : 0;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**************************************************************************
     *           FULL-SCREEN SETTINGS PAGE (GBOARD MATERIAL 3 STYLE)          *
     **************************************************************************/

    public static void maybeAttachCustomSettingsPage(final Activity activity) {
        if (activity == null) {
            return;
        }
        Intent intent = activity.getIntent();
        if (intent == null || !ACTION_OPEN_CUSTOMIZATION.equals(intent.getAction())) {
            return;
        }

        ensureInitialized(activity);

        boolean dark = isDarkTheme(activity);
        int pageBg = dark ? 0xFF131316 : 0xFFEEEDF4;
        int cardBg = dark ? 0xFF1E1F24 : 0xFFFFFFFF;
        int primaryText = dark ? 0xFFE4E2E9 : 0xFF1A1B20;
        int sectionSubtitleColor = dark ? 0xFFB8C7F8 : 0xFF475D92;
        int helperText = dark ? 0xFFA2A3AE : 0xFF44464F;
        int hintText = dark ? 0xFF6F717A : 0xFFB7B7BD;
        int accentColor = dark ? 0xFFB8C7F8 : 0xFF475D92;
        int tonalButtonBg = dark ? 0xFF2D3448 : 0xFFDCE2F9;
        int tonalButtonText = dark ? 0xFFDCE2F9 : 0xFF475D92;
        int inputBg = dark ? 0xFF282930 : 0xFFEEEDF4;
        int dividerColor = dark ? 0xFF2D2F36 : 0xFFEEEDF4;
        int rippleColor = dark ? 0x33FFFFFF : 0x1F000000;

        applySystemBarStyle(activity, pageBg, dark);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pageBg);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // --- Top Bar (Back Arrow + Circular Reload Button) ---
        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 4));
        toolbar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, 56)));

        View backButton = buildBackButton(activity, primaryText, rippleColor);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.finish();
            }
        });
        toolbar.addView(backButton);

        View spacer = new View(activity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        toolbar.addView(spacer);

        final Runnable[] onReloadSaveAction = new Runnable[1];
        View reloadButton = buildReloadButton(activity, accentColor, rippleColor, onReloadSaveAction);
        toolbar.addView(reloadButton);

        root.addView(toolbar);

        // --- Scrollable Full-Screen Content ---
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int sidePad = dp(activity, 16);
        content.setPadding(sidePad, dp(activity, 4), sidePad, dp(activity, 28));
        scrollView.addView(content);
        root.addView(scrollView);

        // --- Large Gboard-Style Page Header ---
        TextView pageTitle = new TextView(activity);
        pageTitle.setText("Tweaks");
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
        pageTitle.setTypeface(Typeface.DEFAULT);
        pageTitle.setTextColor(primaryText);
        LinearLayout.LayoutParams pageTitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pageTitleParams.leftMargin = dp(activity, 4);
        pageTitleParams.topMargin = dp(activity, 8);
        pageTitleParams.bottomMargin = dp(activity, 16);
        pageTitle.setLayoutParams(pageTitleParams);
        content.addView(pageTitle);

        // =====================================================================
        // Section 1: KeyShortcut Settings
        // =====================================================================
        content.addView(createExternalSectionSubtitle(activity, "KeyShortcut Settings", sectionSubtitleColor, false));

        LinearLayout snippetsCard = createSectionCard(activity, cardBg);
        snippetsCard.addView(createItemTitle(activity, "Number Key Snippets (0-9)", primaryText));
        snippetsCard.addView(createHelperText(
                activity,
                "Long-press 0-9 on the ?123 keyboard to insert. Leave blank to keep stock. Tap Reload (top-right) to apply.",
                helperText));

        final EditText[] snippetInputs = new EditText[10];
        for (int i = 0; i < 10; i++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = dp(activity, 10);
            row.setLayoutParams(rowParams);

            TextView badge = new TextView(activity);
            badge.setText(String.valueOf(i));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(sectionSubtitleColor);
            badge.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                    dp(activity, 28),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeParams.rightMargin = dp(activity, 8);
            badge.setLayoutParams(badgeParams);
            row.addView(badge);

            EditText input = createStyledInput(
                    activity,
                    getSnippet(i),
                    "Snippet for key " + i,
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                    primaryText,
                    hintText,
                    inputBg);
            input.setMaxLines(4);
            input.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(input);

            snippetInputs[i] = input;
            snippetsCard.addView(row);
        }
        content.addView(snippetsCard);

        // =====================================================================
        // Section 2: Favemoji Settings (Enabled + Emoji Columns + Favorite Emojis)
        // =====================================================================
        content.addView(createExternalSectionSubtitle(activity, "Favemoji Settings", sectionSubtitleColor, true));

        LinearLayout favemojiCard = createSectionCard(activity, cardBg);

        // --- Item 2.1: Enabled switch ---
        LinearLayout favEnabledRow = new LinearLayout(activity);
        favEnabledRow.setOrientation(LinearLayout.HORIZONTAL);
        favEnabledRow.setGravity(Gravity.CENTER_VERTICAL);
        favEnabledRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout favEnabledTextCol = new LinearLayout(activity);
        favEnabledTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams favEnabledTextParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        favEnabledTextParams.rightMargin = dp(activity, 14);
        favEnabledTextCol.setLayoutParams(favEnabledTextParams);
        favEnabledTextCol.addView(createItemTitle(activity, "Enabled", primaryText));
        favEnabledTextCol.addView(createHelperText(
                activity,
                "Pin your emojis in Recents in exact order and freeze automatic reordering.",
                helperText));
        favEnabledRow.addView(favEnabledTextCol);

        final Material3SwitchView favemojiSwitch = new Material3SwitchView(activity, dark, accentColor);
        favemojiSwitch.setChecked(isFavemojiEnabled(), false);
        favEnabledRow.addView(favemojiSwitch);

        favEnabledRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favemojiSwitch.toggle();
            }
        });
        favemojiCard.addView(favEnabledRow);

        favemojiCard.addView(createInnerDivider(activity, dividerColor));

        // --- Item 2.2: Emoji Columns (emoji_picker_columns override) ---
        LinearLayout colsRow = new LinearLayout(activity);
        colsRow.setOrientation(LinearLayout.HORIZONTAL);
        colsRow.setGravity(Gravity.CENTER_VERTICAL);
        colsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout colsTextCol = new LinearLayout(activity);
        colsTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colsTextParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colsTextParams.rightMargin = dp(activity, 14);
        colsTextCol.setLayoutParams(colsTextParams);
        colsTextCol.addView(createItemTitle(activity, "Emoji Columns", primaryText));
        colsTextCol.addView(createHelperText(
                activity,
                "Overrides emoji_picker_columns (e.g. 9 = 36, 10 = 40 emojis). Leave blank for default.",
                helperText));
        colsRow.addView(colsTextCol);

        int savedCols = getEmojiPickerColumns();
        final EditText emojiColumnsInput = createStyledInput(
                activity,
                savedCols > 0 ? String.valueOf(savedCols) : "",
                "Default",
                InputType.TYPE_CLASS_NUMBER,
                primaryText,
                hintText,
                inputBg);
        emojiColumnsInput.setSingleLine(true);
        emojiColumnsInput.setGravity(Gravity.CENTER);
        emojiColumnsInput.setLayoutParams(new LinearLayout.LayoutParams(
                dp(activity, 84),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        colsRow.addView(emojiColumnsInput);
        favemojiCard.addView(colsRow);

        favemojiCard.addView(createInnerDivider(activity, dividerColor));

        // --- Item 2.3: Favorite Emojis list (calibrated to N columns x 4 rows) ---
        favemojiCard.addView(createItemTitle(activity, "Favorite Emojis", primaryText));
        favemojiCard.addView(createHelperText(
                activity,
                "Enter emojis in the exact order to display in Recents. Tap Reload (top-right) to apply.",
                helperText));

        final EditText favemojiInput = createStyledInput(
                activity,
                getFavemojiList(),
                "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                primaryText,
                hintText,
                inputBg);
        favemojiInput.setMinLines(4);
        favemojiInput.setMaxLines(6);
        favemojiInput.setGravity(Gravity.TOP | Gravity.START);
        favemojiInput.setLineSpacing(0f, 1.25f);
        favemojiInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        LinearLayout.LayoutParams favInputParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        favInputParams.topMargin = dp(activity, 12);
        favemojiInput.setLayoutParams(favInputParams);
        favemojiCard.addView(favemojiInput);

        content.addView(favemojiCard);

        // =====================================================================
        // Section 3: Advanced Settings (Undo/Redo Switch + Gemini API Key)
        // =====================================================================
        content.addView(createExternalSectionSubtitle(activity, "Advanced Settings", sectionSubtitleColor, true));

        LinearLayout advancedCard = createSectionCard(activity, cardBg);

        // --- Item 3.1: Hide Undo/Redo suggestions toggle ---
        LinearLayout undoRow = new LinearLayout(activity);
        undoRow.setOrientation(LinearLayout.HORIZONTAL);
        undoRow.setGravity(Gravity.CENTER_VERTICAL);
        undoRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout undoTextCol = new LinearLayout(activity);
        undoTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams undoTextParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        undoTextParams.rightMargin = dp(activity, 14);
        undoTextCol.setLayoutParams(undoTextParams);
        undoTextCol.addView(createItemTitle(activity, "Hide Undo/Redo suggestions", primaryText));
        undoTextCol.addView(createHelperText(
                activity,
                "Overrides undo_max_chunk to 0 so proactive Undo/Redo chips never appear.",
                helperText));
        undoRow.addView(undoTextCol);

        final Material3SwitchView undoSwitch = new Material3SwitchView(activity, dark, accentColor);
        undoSwitch.setChecked(isHideUndoSuggestionsEnabled(), false);
        undoRow.addView(undoSwitch);

        undoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                undoSwitch.toggle();
            }
        });
        advancedCard.addView(undoRow);

        // Subtle divider between Undo/Redo switch and Gemini API Key inside the same card.
        advancedCard.addView(createInnerDivider(activity, dividerColor));

        // --- Item 3.2: Gemini API Key ---
        advancedCard.addView(createItemTitle(activity, "Gemini API Key", primaryText));
        advancedCard.addView(createHelperText(
                activity,
                "Stored privately on this device only.",
                helperText));

        LinearLayout apiRow = new LinearLayout(activity);
        apiRow.setOrientation(LinearLayout.HORIZONTAL);
        apiRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams apiRowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        apiRowParams.topMargin = dp(activity, 12);
        apiRow.setLayoutParams(apiRowParams);

        final int maskedInputType =
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        final int visibleInputType =
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;

        final EditText apiKeyInput = createStyledInput(
                activity,
                getGeminiApiKey(),
                "AIza...",
                maskedInputType,
                primaryText,
                hintText,
                inputBg);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        apiRow.addView(apiKeyInput);

        final Button toggleButton = createPillButton(
                activity, "Show", tonalButtonBg, tonalButtonText, rippleColor);
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = dp(activity, 10);
        toggleButton.setLayoutParams(toggleParams);
        final boolean[] isKeyVisible = new boolean[]{false};
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isKeyVisible[0] = !isKeyVisible[0];
                int sel = apiKeyInput.getSelectionEnd();
                apiKeyInput.setInputType(isKeyVisible[0] ? visibleInputType : maskedInputType);
                if (sel >= 0) {
                    apiKeyInput.setSelection(Math.min(sel, apiKeyInput.getText().length()));
                }
                toggleButton.setText(isKeyVisible[0] ? "Hide" : "Show");
            }
        });
        apiRow.addView(toggleButton);
        advancedCard.addView(apiRow);
        content.addView(advancedCard);

        // Wire top-right Reload button to synchronously save all settings before restarting Gboard.
        onReloadSaveAction[0] = new Runnable() {
            @Override
            public void run() {
                String[] updated = new String[10];
                for (int i = 0; i < 10; i++) {
                    updated[i] = snippetInputs[i].getText().toString();
                }
                String syncError = saveAll(
                        activity,
                        updated,
                        favemojiSwitch.isChecked(),
                        parsePositiveInt(emojiColumnsInput.getText().toString()),
                        favemojiInput.getText().toString(),
                        undoSwitch.isChecked(),
                        apiKeyInput.getText().toString());
                if (syncError != null) {
                    Toast.makeText(activity, syncError, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(activity, "Saved. Reloading Gboard...", Toast.LENGTH_SHORT).show();
                }
            }
        };

        // =====================================================================
        // Section 4: Backup & Restore (Export/Import JSON)
        // =====================================================================
        content.addView(createExternalSectionSubtitle(activity, "Backup & Restore", sectionSubtitleColor, true));

        LinearLayout backupCard = createSectionCard(activity, cardBg);

        LinearLayout backupRow = new LinearLayout(activity);
        backupRow.setOrientation(LinearLayout.HORIZONTAL);
        backupRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        Button exportButton = createPillButton(
                activity, "Export JSON", tonalButtonBg, tonalButtonText, rippleColor);
        exportButton.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        exportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportConfigToClipboard(
                        activity,
                        snippetInputs,
                        favemojiSwitch,
                        emojiColumnsInput,
                        favemojiInput,
                        undoSwitch,
                        apiKeyInput);
            }
        });
        backupRow.addView(exportButton);

        Button importButton = createPillButton(
                activity, "Import JSON", tonalButtonBg, tonalButtonText, rippleColor);
        LinearLayout.LayoutParams importParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        importParams.leftMargin = dp(activity, 10);
        importButton.setLayoutParams(importParams);
        importButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                importConfigFromClipboard(
                        activity,
                        snippetInputs,
                        favemojiSwitch,
                        emojiColumnsInput,
                        favemojiInput,
                        undoSwitch,
                        apiKeyInput);
            }
        });
        backupRow.addView(importButton);
        backupCard.addView(backupRow);
        content.addView(backupCard);

        // Handle status bar & navigation bar insets cleanly.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    int top = insets.getSystemWindowInsetTop();
                    int bottom = insets.getSystemWindowInsetBottom();
                    int left = insets.getSystemWindowInsetLeft();
                    int right = insets.getSystemWindowInsetRight();
                    v.setPadding(left, top, right, bottom);
                    return insets;
                }
            });
        }

        activity.setContentView(root);
    }

    @SuppressWarnings("deprecation")
    private static void applySystemBarStyle(Activity activity, int barColor, boolean dark) {
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window.setStatusBarColor(barColor);
                window.setNavigationBarColor(barColor);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                if (decorView != null) {
                    int flags = decorView.getSystemUiVisibility();
                    if (dark) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    } else {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    }
                    decorView.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {
            // System bar tinting is best-effort.
        }
    }

    /**************************************************************************
     *               MATERIAL 3 TOGGLE SWITCH (GBOARD STYLE)                  *
     **************************************************************************/

    private static final class Material3SwitchView extends View {
        private final Paint trackFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trackStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();

        private final int trackOnColor;
        private final int trackOffColor;
        private final int trackOffStrokeColor;
        private final int thumbOnColor;
        private final int thumbOffColor;

        private boolean checked = false;
        private float progress = 0f;
        private ValueAnimator animator;

        Material3SwitchView(Context context, boolean dark, int accentColor) {
            super(context);
            this.trackOnColor = accentColor;
            this.trackOffColor = dark ? 0xFF2D2F36 : 0xFFE6E5EE;
            this.trackOffStrokeColor = dark ? 0xFF8E9099 : 0xFF757780;
            this.thumbOnColor = dark ? 0xFF14234A : 0xFFFFFFFF;
            this.thumbOffColor = dark ? 0xFF8E9099 : 0xFF757780;

            trackFillPaint.setStyle(Paint.Style.FILL);
            trackStrokePaint.setStyle(Paint.Style.STROKE);
            thumbPaint.setStyle(Paint.Style.FILL);

            int widthPx = dp(context, 52);
            int heightPx = dp(context, 32);
            setLayoutParams(new LinearLayout.LayoutParams(widthPx, heightPx));
        }

        boolean isChecked() {
            return checked;
        }

        void toggle() {
            setChecked(!checked, true);
        }

        void setChecked(boolean value, boolean animate) {
            if (checked == value && !animate) {
                progress = value ? 1f : 0f;
                invalidate();
                return;
            }
            checked = value;
            if (animator != null) {
                animator.cancel();
            }
            float target = checked ? 1f : 0f;
            if (!animate) {
                progress = target;
                invalidate();
                return;
            }
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(180L);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    progress = (Float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            animator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float density = getResources().getDisplayMetrics().density;
            float strokeWidth = density * 2f;
            float halfStroke = strokeWidth / 2f;
            float cornerRadius = h / 2f;

            // Track fill
            trackRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
            trackFillPaint.setColor(blendColors(trackOffColor, trackOnColor, progress));
            canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackFillPaint);

            // Track outline fades out smoothly when ON
            int strokeAlpha = Math.round(255f * (1f - progress));
            if (strokeAlpha > 0) {
                trackStrokePaint.setColor(trackOffStrokeColor);
                trackStrokePaint.setAlpha(strokeAlpha);
                trackStrokePaint.setStrokeWidth(strokeWidth);
                canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackStrokePaint);
            }

            // Thumb grows from 16dp (OFF) to 24dp (ON)
            float thumbRadiusOff = density * 8f;
            float thumbRadiusOn = density * 12f;
            float thumbRadius = thumbRadiusOff + (thumbRadiusOn - thumbRadiusOff) * progress;

            float startCx = h / 2f;
            float endCx = w - (h / 2f);
            float cx = startCx + (endCx - startCx) * progress;
            float cy = h / 2f;

            thumbPaint.setColor(blendColors(thumbOffColor, thumbOnColor, progress));
            canvas.drawCircle(cx, cy, thumbRadius, thumbPaint);
        }

        private static int blendColors(int fromColor, int toColor, float ratio) {
            float inv = 1f - ratio;
            int a = Math.round(Color.alpha(fromColor) * inv + Color.alpha(toColor) * ratio);
            int r = Math.round(Color.red(fromColor) * inv + Color.red(toColor) * ratio);
            int g = Math.round(Color.green(fromColor) * inv + Color.green(toColor) * ratio);
            int b = Math.round(Color.blue(fromColor) * inv + Color.blue(toColor) * ratio);
            return Color.argb(a, r, g, b);
        }
    }

    /**************************************************************************
     *               JASON-STYLE RELOAD BUTTON & COLD RESTART                 *
     **************************************************************************/

    private static View buildReloadButton(
            final Activity activity,
            final int iconColor,
            int rippleColor,
            final Runnable[] onBeforeRestart) {
        FrameLayout container = new FrameLayout(activity);
        container.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));

        final View iconView = new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.8f);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float density = getResources().getDisplayMetrics().density;
                float iconSize = density * 24f;
                float left = (getWidth() - iconSize) / 2f;
                float top = (getHeight() - iconSize) / 2f;
                float scale = iconSize / 24f;

                paint.setColor(iconColor);
                path.reset();
                path.moveTo(left + (4.48f * scale), top + (14.5f * scale));
                path.cubicTo(
                        left + (5.6f * scale), top + (17.7f * scale),
                        left + (8.65f * scale), top + (20f * scale),
                        left + (12.25f * scale), top + (20f * scale));
                path.cubicTo(
                        left + (16.8f * scale), top + (20f * scale),
                        left + (20.5f * scale), top + (16.3f * scale),
                        left + (20.5f * scale), top + (11.75f * scale));
                path.cubicTo(
                        left + (20.5f * scale), top + (7.2f * scale),
                        left + (16.8f * scale), top + (3.5f * scale),
                        left + (12.25f * scale), top + (3.5f * scale));
                path.cubicTo(
                        left + (8.55f * scale), top + (3.5f * scale),
                        left + (5.55f * scale), top + (5.95f * scale),
                        left + (4.5f * scale), top + (9.5f * scale));
                canvas.drawPath(path, paint);

                path.reset();
                path.moveTo(left + (4.5f * scale), top + (4.5f * scale));
                path.lineTo(left + (4.5f * scale), top + (9.5f * scale));
                path.lineTo(left + (9.5f * scale), top + (9.5f * scale));
                canvas.drawPath(path, paint);
            }
        };
        iconView.setContentDescription("Restart Gboard");
        iconView.setBackground(buildCircleRipple(activity, rippleColor, dp(activity, 24)));
        iconView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onBeforeRestart != null && onBeforeRestart.length > 0 && onBeforeRestart[0] != null) {
                    onBeforeRestart[0].run();
                }
                requestGboardRestart(activity, iconView);
            }
        });

        container.addView(iconView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return container;
    }

    private static void requestGboardRestart(final Activity activity, View iconView) {
        try {
            ObjectAnimator anim = ObjectAnimator.ofFloat(iconView, "rotation", 0f, -360f);
            anim.setDuration(RESTART_ICON_ROTATION_MS);
            anim.setInterpolator(new AccelerateDecelerateInterpolator());
            anim.start();
        } catch (Throwable ignored) {
            // Animation is optional.
        }

        final Context app = activity.getApplicationContext() != null
                ? activity.getApplicationContext()
                : activity;

        // Prepare Jason's crash recovery guard if present.
        try {
            Class<?> guardClass = Class.forName(RESTART_GUARD_CLASS);
            Method prepareMethod = guardClass.getDeclaredMethod("prepare", Context.class);
            prepareMethod.setAccessible(true);
            prepareMethod.invoke(null, app);
        } catch (Throwable ignored) {
            // Proceed even if guard class is absent.
        }

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    ComponentName component = new ComponentName(app, activity.getClass());
                    Intent restartIntent = Intent.makeRestartActivityTask(component);
                    restartIntent.setAction(ACTION_OPEN_CUSTOMIZATION);
                    restartIntent.setPackage(app.getPackageName());
                    app.startActivity(restartIntent);
                    System.exit(0);
                } catch (Throwable ignored) {
                    Toast.makeText(app, "Restart failed.", Toast.LENGTH_SHORT).show();
                }
            }
        }, RESTART_DELAY_MS);
    }

    private static View buildBackButton(
            Context context,
            final int iconColor,
            int rippleColor) {
        View backView = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setStrokeWidth(getResources().getDisplayMetrics().density * 2.0f);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float density = getResources().getDisplayMetrics().density;
                float iconSize = density * 24f;
                float left = (getWidth() - iconSize) / 2f;
                float top = (getHeight() - iconSize) / 2f;
                float scale = iconSize / 24f;

                paint.setColor(iconColor);
                path.reset();
                path.moveTo(left + (19f * scale), top + (12f * scale));
                path.lineTo(left + (5f * scale), top + (12f * scale));
                path.moveTo(left + (12f * scale), top + (5f * scale));
                path.lineTo(left + (5f * scale), top + (12f * scale));
                path.lineTo(left + (12f * scale), top + (19f * scale));
                canvas.drawPath(path, paint);
            }
        };
        backView.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        backView.setContentDescription("Navigate up");
        backView.setBackground(buildCircleRipple(context, rippleColor, dp(context, 24)));
        return backView;
    }

    /**************************************************************************
     *                       CLIPBOARD JSON BACKUP                            *
     **************************************************************************/

    private static void exportConfigToClipboard(
            Context context,
            EditText[] snippetInputs,
            Material3SwitchView favemojiSwitch,
            EditText emojiColumnsInput,
            EditText favemojiInput,
            Material3SwitchView undoSwitch,
            EditText apiKeyInput) {
        try {
            JSONObject root = new JSONObject();
            JSONObject snippetsObj = new JSONObject();
            for (int i = 0; i < 10; i++) {
                String value = snippetInputs[i].getText().toString();
                if (!value.isEmpty()) {
                    snippetsObj.put(String.valueOf(i), value);
                }
            }
            root.put("snippets", snippetsObj);
            root.put("favemojiEnabled", favemojiSwitch.isChecked());
            root.put("emojiPickerColumns", parsePositiveInt(emojiColumnsInput.getText().toString()));
            root.put("favemojiList", favemojiInput.getText().toString());
            root.put("hideUndoSuggestions", undoSwitch.isChecked());
            root.put("geminiApiKey", apiKeyInput.getText().toString().trim());

            ClipboardManager cm =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(
                        "GboardTweaks Backup", root.toString(2)));
                Toast.makeText(context, "Backup JSON copied to clipboard.", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
            Toast.makeText(context, "Failed to export backup.", Toast.LENGTH_SHORT).show();
        }
    }

    private static void importConfigFromClipboard(
            Context context,
            EditText[] snippetInputs,
            Material3SwitchView favemojiSwitch,
            EditText emojiColumnsInput,
            EditText favemojiInput,
            Material3SwitchView undoSwitch,
            EditText apiKeyInput) {
        try {
            ClipboardManager cm =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                Toast.makeText(context, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                Toast.makeText(context, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            if (text == null || text.length() == 0) {
                Toast.makeText(context, "Clipboard has no text.", Toast.LENGTH_SHORT).show();
                return;
            }

            JSONObject root = new JSONObject(text.toString().trim());
            JSONObject snippetsObj = root.optJSONObject("snippets");
            if (snippetsObj != null) {
                for (int i = 0; i < 10; i++) {
                    snippetInputs[i].setText(snippetsObj.optString(String.valueOf(i), ""));
                }
            }
            if (root.has("favemojiEnabled")) {
                favemojiSwitch.setChecked(root.optBoolean("favemojiEnabled", false), true);
            }
            if (root.has("emojiPickerColumns")) {
                int cols = root.optInt("emojiPickerColumns", 0);
                emojiColumnsInput.setText(cols > 0 ? String.valueOf(cols) : "");
            }
            if (root.has("favemojiList")) {
                favemojiInput.setText(root.optString("favemojiList", ""));
            }
            if (root.has("hideUndoSuggestions")) {
                undoSwitch.setChecked(root.optBoolean("hideUndoSuggestions", false), true);
            }
            if (root.has("geminiApiKey")) {
                apiKeyInput.setText(root.optString("geminiApiKey", ""));
            }
            Toast.makeText(context, "Imported. Tap Reload (top-right) to apply.", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            Toast.makeText(context, "Clipboard does not contain valid JSON.", Toast.LENGTH_SHORT).show();
        }
    }

    /**************************************************************************
     *                              UI HELPERS                                *
     **************************************************************************/

    private static TextView createExternalSectionSubtitle(
            Context context,
            String text,
            int color,
            boolean addTopSpace) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        view.setTypeface(Typeface.DEFAULT);
        view.setTextColor(color);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(context, 4);
        params.topMargin = addTopSpace ? dp(context, 10) : dp(context, 2);
        params.bottomMargin = dp(context, 10);
        view.setLayoutParams(params);
        return view;
    }

    private static View createInnerDivider(Context context, int dividerColor) {
        View divider = new View(context);
        divider.setBackgroundColor(dividerColor);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(context, 1));
        params.topMargin = dp(context, 16);
        params.bottomMargin = dp(context, 16);
        divider.setLayoutParams(params);
        return divider;
    }

    private static LinearLayout createSectionCard(Context context, int bgColor) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 18);
        card.setPadding(pad, pad, pad, pad);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(context, 14);
        card.setLayoutParams(params);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 24));
        card.setBackground(bg);
        return card;
    }

    private static TextView createItemTitle(Context context, String text, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        view.setTypeface(Typeface.DEFAULT);
        view.setTextColor(color);
        return view;
    }

    private static TextView createHelperText(Context context, String text, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        view.setTextColor(color);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 3);
        view.setLayoutParams(params);
        return view;
    }

    private static EditText createStyledInput(
            Context context,
            String initialValue,
            String hint,
            int inputType,
            int textColor,
            int hintColor,
            int bgColor) {
        EditText editText = new EditText(context);
        editText.setText(initialValue);
        editText.setHint(hint);
        editText.setInputType(inputType);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        editText.setTextColor(textColor);
        editText.setHintTextColor(hintColor);

        int padH = dp(context, 14);
        int padV = dp(context, 11);
        editText.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 14));
        editText.setBackground(bg);

        return editText;
    }

    private static Button createPillButton(
            Context context,
            String label,
            int bgColor,
            int textColor,
            int rippleColor) {
        Button button = new Button(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(textColor);
        button.setMinHeight(dp(context, 44));
        button.setMinimumHeight(dp(context, 44));
        button.setPadding(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 10));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            button.setElevation(0f);
            button.setStateListAnimator(null);
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 22));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, null));
        return button;
    }

    private static RippleDrawable buildCircleRipple(Context context, int rippleColor, int radiusPx) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    private static boolean isDarkTheme(Context context) {
        int nightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
