package com.leverageinventions.gboardtweaks.extension;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ActivityNotFoundException;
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
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.UserManager;
import android.preference.PreferenceManager;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

public final class CustomSettingsHelper {

    /**************************************************************************
     *                        CONSTANTS & STORAGE KEYS                        *
     **************************************************************************/

    public static final String ACTION_OPEN_CUSTOMIZATION =
            "com.leverageinventions.gboardtweaks.OPEN_CUSTOMIZATION";

    private static final String[][] LETTER_SHORTCUT_DEFAULTS = {
        {"Select All", "A"},
        {"Copy", "C"},
        {"Cut", "X"},
        {"Paste Plain", "V"},
        {"Paste Formatted", "F"},
        {"Undo", "Z"},
        {"Redo", "Y"},
        {"Clear All", "D"},
        {"Line Start", "H"},
        {"Line End", "J"},
        {"Doc Start", "B"},
        {"Doc End", "E"},
        {"Select Line", "K"},
        {"Select Word", "W"},
        {"Indent", "T"},
        {"Unindent", "R"},
        {"Uppercase", "U"},
        {"Lowercase", "L"},
        {"Capitalize", "S"},
        {"Toggle Comment", "I"},
        {"Casual Message", "M"},
        {"Find Next", "N"},
        {"Find Previous", "P"},
        {"Replace All", "O"},
        {"Gemini Action 1", "G"},
        {"Gemini Action 2", "Q"}
    };

    private static final String PREFS_NAME = "gboard_tweaks_settings";
    private static final String KEY_SNIPPET_PREFIX = "digit_snippet_";
    private static final String KEY_FAVEMOJI_ENABLED = "favemoji_enabled";
    private static final String KEY_EMOJI_PICKER_COLUMNS = "emoji_picker_columns";
    private static final String KEY_FAVEMOJI_LIST = "favemoji_list";
    private static final String KEY_COLLAPSE_EMOJI_KITCHEN = "collapse_emoji_kitchen";
    private static final String KEY_HIDE_UNDO_SUGGESTIONS = "hide_undo_suggestions";
    private static final String KEY_GEMINI_API_KEY = "gemini_api_key";
    private static final String KEY_GEMINI_ACTION_1_PROMPT = "gemini_action_1_prompt";
    private static final String KEY_GEMINI_ACTION_2_PROMPT = "gemini_action_2_prompt";

    // Unique SAF request codes (distinct from Jason's 0x4742/0x4743).
    private static final int REQUEST_EXPORT_BACKUP_JSON = 0x5457;
    private static final int REQUEST_IMPORT_BACKUP_JSON = 0x5458;
    private static final String BACKUP_JSON_MIME_TYPE = "application/json";
    private static final String BACKUP_FILE_PREFIX = "gboard-tweaks-backup_";
    private static final String BACKUP_FILE_EXTENSION = ".json";

    private static final long RESTART_ICON_ROTATION_MS = 700L;
    private static final long RESTART_DELAY_MS = 500L;

    private static final String STOCK_CRASH_RECOVERY_CLEAN_FLAG_KEY =
            "crash_recovery_enable_clean_flag";
    private static final String KEY_RESTORE_CRASH_RECOVERY_FLAG =
            "restore_crash_recovery_clean_flag";
    private static final String GBOARD_SETTINGS_ACTIVITY_CLASS =
            "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";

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
    private static volatile boolean cachedCollapseEmojiKitchen = false;
    private static volatile boolean cachedHideUndoSuggestions = false;
    private static volatile String cachedGeminiApiKey = "";
    private static volatile String cachedGeminiAction1Prompt = "";
    private static volatile String cachedGeminiAction2Prompt = "";

    // Transient SAF state cleared immediately once the document picker finishes.
    private static String pendingExportJson = null;
    private static PendingImportTargets pendingImportTargets = null;

    private CustomSettingsHelper() {
    }

    /**************************************************************************
     *                      INSTALLED PATCH MARKERS                           *
     **************************************************************************/

    // Overridden to return true at patch time by KeyShortcutPatch.
    public static boolean isKeyShortcutInstalled() {
        return false;
    }

    // Overridden to return true at patch time by FavemojiPatch.
    public static boolean isFavemojiInstalled() {
        return false;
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
        cachedCollapseEmojiKitchen = prefs.getBoolean(KEY_COLLAPSE_EMOJI_KITCHEN, false);

        cachedHideUndoSuggestions = prefs.getBoolean(KEY_HIDE_UNDO_SUGGESTIONS, false);
        String apiKey = prefs.getString(KEY_GEMINI_API_KEY, "");
        cachedGeminiApiKey = apiKey != null ? apiKey : "";
        String action1Prompt = prefs.getString(KEY_GEMINI_ACTION_1_PROMPT, "");
        cachedGeminiAction1Prompt = action1Prompt != null ? action1Prompt : "";
        String action2Prompt = prefs.getString(KEY_GEMINI_ACTION_2_PROMPT, "");
        cachedGeminiAction2Prompt = action2Prompt != null ? action2Prompt : "";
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

    public static boolean isCollapseEmojiKitchenEnabled() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedCollapseEmojiKitchen;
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

    public static String getGeminiAction1Prompt() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedGeminiAction1Prompt != null ? cachedGeminiAction1Prompt : "";
    }

    public static String getGeminiAction2Prompt() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cachedGeminiAction2Prompt != null ? cachedGeminiAction2Prompt : "";
    }

    public static Object applyFlagOverride(String flagName, Object stockResult) {
        try {
            if (flagName == null || !(stockResult instanceof Number)) {
                return stockResult;
            }
            if (FLAG_UNDO_MAX_CHUNK.equals(flagName)) {
                if (!isKeyShortcutInstalled()) {
                    return stockResult;
                }
                if (!cacheLoaded) {
                    ensureInitializedFromActivityThread();
                }
                if (cachedHideUndoSuggestions) {
                    return (stockResult instanceof Integer) ? ZERO_INT : ZERO_LONG;
                }
                return stockResult;
            }
            if (FLAG_EMOJI_PICKER_COLUMNS.equals(flagName)) {
                if (!isFavemojiInstalled()) {
                    return stockResult;
                }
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
            boolean saveKeyShortcutSection,
            String[] snippets,
            boolean saveFavemojiSection,
            boolean favemojiEnabled,
            int emojiPickerColumns,
            String favemojiList,
            boolean collapseEmojiKitchen,
            boolean hideUndoSuggestions,
            String apiKey,
            String geminiAction1Prompt,
            String geminiAction2Prompt) {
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
        if (snippets != null) {
            for (int i = 0; i < 10; i++) {
                String value = (i < snippets.length && snippets[i] != null)
                        ? snippets[i]
                        : "";
                cachedSnippets[i] = value;
                editor.putString(KEY_SNIPPET_PREFIX + i, value);
            }
        }

        String safeFavemojis = cachedFavemojiList != null ? cachedFavemojiList : "";
        if (saveFavemojiSection) {
            int safeCols = emojiPickerColumns > 0 ? emojiPickerColumns : 0;
            safeFavemojis = favemojiList != null ? favemojiList : "";
            cachedFavemojiEnabled = favemojiEnabled;
            cachedEmojiPickerColumns = safeCols;
            cachedFavemojiList = safeFavemojis;
            cachedFavemojiActive = favemojiEnabled && !safeFavemojis.trim().isEmpty();
            cachedCollapseEmojiKitchen = collapseEmojiKitchen;
            editor.putBoolean(KEY_FAVEMOJI_ENABLED, favemojiEnabled);
            editor.putInt(KEY_EMOJI_PICKER_COLUMNS, safeCols);
            editor.putString(KEY_FAVEMOJI_LIST, safeFavemojis);
            editor.putBoolean(KEY_COLLAPSE_EMOJI_KITCHEN, collapseEmojiKitchen);
        }

        if (saveKeyShortcutSection) {
            cachedHideUndoSuggestions = hideUndoSuggestions;
            editor.putBoolean(KEY_HIDE_UNDO_SUGGESTIONS, hideUndoSuggestions);
            if (apiKey != null) {
                String safeKey = apiKey.trim();
                cachedGeminiApiKey = safeKey;
                editor.putString(KEY_GEMINI_API_KEY, safeKey);
            }
            if (geminiAction1Prompt != null) {
                String safePrompt1 = geminiAction1Prompt.trim();
                cachedGeminiAction1Prompt = safePrompt1;
                editor.putString(KEY_GEMINI_ACTION_1_PROMPT, safePrompt1);
            }
            if (geminiAction2Prompt != null) {
                String safePrompt2 = geminiAction2Prompt.trim();
                cachedGeminiAction2Prompt = safePrompt2;
                editor.putString(KEY_GEMINI_ACTION_2_PROMPT, safePrompt2);
            }
        }
        editor.commit();
        cacheLoaded = true;

        if (saveFavemojiSection) {
            return FavemojiHelper.syncFavoritesToDatabase(app, favemojiEnabled, safeFavemojis);
        }
        return null;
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

    public static void attachCustomSettingsPage(final Activity activity) {
        if (activity == null) {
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
        pageTitleParams.bottomMargin = dp(activity, 4);
        pageTitle.setLayoutParams(pageTitleParams);
        content.addView(pageTitle);

        TextView pageSubtitle = new TextView(activity);
        pageSubtitle.setText("Tap Reload (top-right) to apply any changes.");
        pageSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        pageSubtitle.setTypeface(Typeface.DEFAULT);
        pageSubtitle.setTextColor(primaryText);
        LinearLayout.LayoutParams pageSubtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pageSubtitleParams.leftMargin = dp(activity, 4);
        pageSubtitleParams.bottomMargin = dp(activity, 16);
        pageSubtitle.setLayoutParams(pageSubtitleParams);
        content.addView(pageSubtitle);

        final boolean showKeyShortcutSection = isKeyShortcutInstalled();
        final boolean showFavemojiSection = isFavemojiInstalled();
        boolean hasPreviousSection = false;

        // =====================================================================
        // Section 1: KeyShortcut Settings [shown only when KeyShortcutPatch is installed]
        // =====================================================================
        final EditText[] snippetInputs = showKeyShortcutSection ? new EditText[10] : null;
        final EditText apiKeyInput;
        final EditText geminiAction1Input;
        final EditText geminiAction2Input;
        final Material3SwitchView undoSwitch;
        if (showKeyShortcutSection) {
            content.addView(createExternalSectionSubtitle(
                    activity, "KeyShortcut Settings", sectionSubtitleColor, hasPreviousSection));
            hasPreviousSection = true;

            LinearLayout snippetsCard = createSectionCard(activity, cardBg);

            // --- Item 1.0: Letter Key Shortcuts (A-Z) [collapsible, read-only preview] ---
            LinearLayout letterShortcutsBody = new LinearLayout(activity);
            letterShortcutsBody.setOrientation(LinearLayout.VERTICAL);
            letterShortcutsBody.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            InputFilter[] singleCharFilter = new InputFilter[]{new InputFilter.LengthFilter(1)};
            int compactPadV = dp(activity, 7);
            int letterPadH = dp(activity, 4);
            int letterBoxWidth = dp(activity, 44);

            for (String[] entry : LETTER_SHORTCUT_DEFAULTS) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.topMargin = dp(activity, 6);
                row.setLayoutParams(rowParams);

                TextView actionLabel = new TextView(activity);
                actionLabel.setText(entry[0]);
                actionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                actionLabel.setTypeface(Typeface.DEFAULT_BOLD);
                actionLabel.setTextColor(sectionSubtitleColor);
                LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                labelParams.rightMargin = dp(activity, 12);
                actionLabel.setLayoutParams(labelParams);
                row.addView(actionLabel);

                EditText letterInput = createStyledInput(
                        activity,
                        entry[1],
                        "",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,
                        primaryText,
                        hintText,
                        inputBg);
                letterInput.setSingleLine(true);
                letterInput.setGravity(Gravity.CENTER);
                letterInput.setMinHeight(0);
                letterInput.setMinimumHeight(0);
                letterInput.setPadding(letterPadH, compactPadV, letterPadH, compactPadV);
                letterInput.setFilters(singleCharFilter);
                letterInput.setFocusable(false);
                letterInput.setFocusableInTouchMode(false);
                letterInput.setClickable(false);
                letterInput.setLongClickable(false);
                letterInput.setCursorVisible(false);
                letterInput.setKeyListener(null);
                letterInput.setLayoutParams(new LinearLayout.LayoutParams(
                        letterBoxWidth, ViewGroup.LayoutParams.WRAP_CONTENT));
                row.addView(letterInput);

                letterShortcutsBody.addView(row);
            }
            addCollapsibleSubsection(
                    activity,
                    snippetsCard,
                    "Letter Key Shortcuts (A-Z)",
                    "Long-press A-Z on the letter keyboard to trigger each action. List of key-action pairs below.",
                    letterShortcutsBody,
                    primaryText,
                    helperText,
                    rippleColor);

            snippetsCard.addView(createInnerDivider(activity, dividerColor));

            // --- Item 1.1: Number Key Snippets (0-9) [collapsible, collapsed by default] ---
            LinearLayout snippetsBody = new LinearLayout(activity);
            snippetsBody.setOrientation(LinearLayout.VERTICAL);
            snippetsBody.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            int snippetPadH = dp(activity, 14);
            for (int i = 0; i < 10; i++) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.topMargin = dp(activity, 6);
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
                input.setMinHeight(0);
                input.setMinimumHeight(0);
                input.setPadding(snippetPadH, compactPadV, snippetPadH, compactPadV);
                input.setLayoutParams(new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(input);

                snippetInputs[i] = input;
                snippetsBody.addView(row);
            }
            addCollapsibleSubsection(
                    activity,
                    snippetsCard,
                    "Number Key Snippets (0-9)",
                    "Long-press 0-9 on the ?123 keyboard to insert each snippet. Leave blank the corresponding fields below to keep stock.",
                    snippetsBody,
                    primaryText,
                    helperText,
                    rippleColor);

            snippetsCard.addView(createInnerDivider(activity, dividerColor));

            // --- Item 1.2: Gemini Configuration [collapsible parent with nested collapsibles] ---
            LinearLayout geminiConfigBody = new LinearLayout(activity);
            geminiConfigBody.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams geminiConfigParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            geminiConfigParams.topMargin = dp(activity, 12);
            geminiConfigBody.setLayoutParams(geminiConfigParams);

            View hierarchyBar = new View(activity);
            hierarchyBar.setBackgroundColor(dividerColor);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    dp(activity, 2),
                    ViewGroup.LayoutParams.MATCH_PARENT);
            barParams.rightMargin = dp(activity, 8);
            hierarchyBar.setLayoutParams(barParams);
            geminiConfigBody.addView(hierarchyBar);

            LinearLayout geminiItemsCol = new LinearLayout(activity);
            geminiItemsCol.setOrientation(LinearLayout.VERTICAL);
            geminiItemsCol.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            geminiConfigBody.addView(geminiItemsCol);

            // --- Sub-item 1.2.1: Gemini API Key [collapsible, collapsed by default] ---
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

            apiKeyInput = createStyledInput(
                    activity,
                    getGeminiApiKey(),
                    "AIza...",
                    maskedInputType,
                    primaryText,
                    hintText,
                    inputBg);
            apiKeyInput.setSingleLine(true);
            // Re-apply password masking because setSingleLine(true) resets TransformationMethod.
            apiKeyInput.setTransformationMethod(PasswordTransformationMethod.getInstance());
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
                    int selStart = apiKeyInput.getSelectionStart();
                    int selEnd = apiKeyInput.getSelectionEnd();
                    apiKeyInput.setTransformationMethod(isKeyVisible[0]
                            ? SingleLineTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance());
                    if (selStart >= 0 && selEnd >= 0) {
                        int len = apiKeyInput.getText().length();
                        apiKeyInput.setSelection(Math.min(selStart, len), Math.min(selEnd, len));
                    }
                    toggleButton.setText(isKeyVisible[0] ? "Hide" : "Show");
                }
            });
            apiRow.addView(toggleButton);
            addCollapsibleSubsection(
                    activity,
                    geminiItemsCol,
                    "Gemini API Key",
                    "Used by AI-powered KeyShortcut actions. Stored privately on this device only.",
                    apiRow,
                    primaryText,
                    helperText,
                    rippleColor);

            geminiItemsCol.addView(createInnerDivider(activity, dividerColor));

            // --- Sub-item 1.2.2: Gemini Action 1 [collapsible, min 5 lines, unbounded, no word wrap] ---
            geminiAction1Input = createSystemPromptInput(
                    activity,
                    getGeminiAction1Prompt(),
                    primaryText,
                    hintText,
                    inputBg);
            addCollapsibleSubsection(
                    activity,
                    geminiItemsCol,
                    "Gemini Action 1",
                    "systemInstruction defining Gemini's role, tone, and output rules for Action 1 (userContent extracted from input field with optional custom instruction added below '---' or 3 blank lines).",
                    geminiAction1Input,
                    primaryText,
                    helperText,
                    rippleColor);

            geminiItemsCol.addView(createInnerDivider(activity, dividerColor));

            // --- Sub-item 1.2.3: Gemini Action 2 [collapsible, min 5 lines, unbounded, no word wrap] ---
            geminiAction2Input = createSystemPromptInput(
                    activity,
                    getGeminiAction2Prompt(),
                    primaryText,
                    hintText,
                    inputBg);
            addCollapsibleSubsection(
                    activity,
                    geminiItemsCol,
                    "Gemini Action 2",
                    "systemInstruction defining Gemini's role, tone, and output rules for Action 2 (userContent extracted from clipboard text with optional custom instruction added in input field).",
                    geminiAction2Input,
                    primaryText,
                    helperText,
                    rippleColor);

            geminiItemsCol.addView(createInnerDivider(activity, dividerColor));

            // --- Sub-item 1.2.4: Gemini Last Log [collapsible, read-only, Copy/Clear] ---
            LinearLayout lastLogBody = new LinearLayout(activity);
            lastLogBody.setOrientation(LinearLayout.VERTICAL);
            lastLogBody.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            final EditText lastLogView = createStyledInput(
                    activity,
                    GeminiHelper.getLastLog(activity),
                    "No Gemini activity logged yet.",
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                    primaryText,
                    hintText,
                    inputBg);
            lastLogView.setLines(5);
            lastLogView.setMinLines(5);
            lastLogView.setMaxLines(5);
            lastLogView.setGravity(Gravity.TOP | Gravity.START);
            lastLogView.setVerticalScrollBarEnabled(true);
            lastLogView.setKeyListener(null);
            lastLogView.setTextIsSelectable(true);
            lastLogView.setCursorVisible(false);
            lastLogView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (v.canScrollVertically(1) || v.canScrollVertically(-1)) {
                        v.getParent().requestDisallowInterceptTouchEvent(
                                event.getAction() != MotionEvent.ACTION_UP
                                        && event.getAction() != MotionEvent.ACTION_CANCEL);
                    }
                    return false;
                }
            });
            LinearLayout.LayoutParams lastLogViewParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lastLogViewParams.topMargin = dp(activity, 12);
            lastLogView.setLayoutParams(lastLogViewParams);
            lastLogBody.addView(lastLogView);

            LinearLayout lastLogActionsRow = new LinearLayout(activity);
            lastLogActionsRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lastLogActionsParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lastLogActionsParams.topMargin = dp(activity, 10);
            lastLogActionsRow.setLayoutParams(lastLogActionsParams);

            Button copyLogButton = createPillButton(
                    activity, "Copy", tonalButtonBg, tonalButtonText, rippleColor);
            copyLogButton.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            copyLogButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String logText = lastLogView.getText().toString();
                    if (logText.isEmpty()) {
                        Toast.makeText(activity, "Nothing to copy", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(
                                Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Gemini Last Log", logText));
                            Toast.makeText(activity, "Copied to clipboard", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, "Unable to copy", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            lastLogActionsRow.addView(copyLogButton);

            Button clearLogButton = createPillButton(
                    activity, "Clear", tonalButtonBg, tonalButtonText, rippleColor);
            LinearLayout.LayoutParams clearLogParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clearLogParams.leftMargin = dp(activity, 10);
            clearLogButton.setLayoutParams(clearLogParams);
            clearLogButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    GeminiHelper.clearLastLog(activity);
                    lastLogView.setText("");
                    Toast.makeText(activity, "Gemini log cleared", Toast.LENGTH_SHORT).show();
                }
            });
            lastLogActionsRow.addView(clearLogButton);
            lastLogBody.addView(lastLogActionsRow);

            addCollapsibleSubsection(
                    activity,
                    geminiItemsCol,
                    "Gemini Last Log",
                    "Latest Gemini API result, fallback notes, and error details.",
                    lastLogBody,
                    primaryText,
                    helperText,
                    rippleColor,
                    new Runnable() {
                        @Override
                        public void run() {
                            lastLogView.setText(GeminiHelper.getLastLog(activity));
                        }
                    });

            addCollapsibleSubsection(
                    activity,
                    snippetsCard,
                    "Gemini Configuration",
                    "API key, system instructions, and latest execution log.",
                    geminiConfigBody,
                    primaryText,
                    helperText,
                    rippleColor);

            snippetsCard.addView(createInnerDivider(activity, dividerColor));

            // --- Item 1.5: Hide Undo/Redo suggestions toggle (always visible) ---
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

            undoSwitch = new Material3SwitchView(activity, dark, accentColor);
            undoSwitch.setChecked(isHideUndoSuggestionsEnabled(), false);
            undoRow.addView(undoSwitch);

            undoRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    undoSwitch.toggle();
                }
            });
            snippetsCard.addView(undoRow);

            content.addView(snippetsCard);
        } else {
            apiKeyInput = null;
            geminiAction1Input = null;
            geminiAction2Input = null;
            undoSwitch = null;
        }

        // =====================================================================
        // Section 2: Favemoji Settings [shown only when FavemojiPatch is installed]
        // =====================================================================
        final Material3SwitchView favemojiSwitch;
        final EditText emojiColumnsInput;
        final EditText favemojiInput;
        final Material3SwitchView collapseEmojiKitchenSwitch;

        if (showFavemojiSection) {
            content.addView(createExternalSectionSubtitle(
                    activity, "Favemoji Settings", sectionSubtitleColor, hasPreviousSection));
            hasPreviousSection = true;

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

            favemojiSwitch = new Material3SwitchView(activity, dark, accentColor);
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
            emojiColumnsInput = createStyledInput(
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

            favemojiInput = createStyledInput(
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

            favemojiCard.addView(createInnerDivider(activity, dividerColor));

            // --- Item 2.4: Collapse Emoji Kitchen toggle ---
            LinearLayout kitchenRow = new LinearLayout(activity);
            kitchenRow.setOrientation(LinearLayout.HORIZONTAL);
            kitchenRow.setGravity(Gravity.CENTER_VERTICAL);
            kitchenRow.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout kitchenTextCol = new LinearLayout(activity);
            kitchenTextCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams kitchenTextParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            kitchenTextParams.rightMargin = dp(activity, 14);
            kitchenTextCol.setLayoutParams(kitchenTextParams);
            kitchenTextCol.addView(createItemTitle(activity, "Collapse Emoji Kitchen", primaryText));
            kitchenTextCol.addView(createHelperText(
                    activity,
                    "Start Emoji Kitchen collapsed and keep it pinned at the top of the emoji panel.",
                    helperText));
            kitchenRow.addView(kitchenTextCol);

            collapseEmojiKitchenSwitch = new Material3SwitchView(activity, dark, accentColor);
            collapseEmojiKitchenSwitch.setChecked(isCollapseEmojiKitchenEnabled(), false);
            kitchenRow.addView(collapseEmojiKitchenSwitch);

            kitchenRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    collapseEmojiKitchenSwitch.toggle();
                }
            });
            favemojiCard.addView(kitchenRow);

            content.addView(favemojiCard);
        } else {
            favemojiSwitch = null;
            emojiColumnsInput = null;
            favemojiInput = null;
            collapseEmojiKitchenSwitch = null;
        }

        // Wire top-right Reload button to synchronously save all settings before restarting Gboard.
        onReloadSaveAction[0] = new Runnable() {
            @Override
            public void run() {
                String[] updatedSnippets = null;
                if (snippetInputs != null) {
                    updatedSnippets = new String[10];
                    for (int i = 0; i < 10; i++) {
                        updatedSnippets[i] = snippetInputs[i].getText().toString();
                    }
                }
                String syncError = saveAll(
                        activity,
                        showKeyShortcutSection,
                        updatedSnippets,
                        showFavemojiSection,
                        favemojiSwitch != null && favemojiSwitch.isChecked(),
                        emojiColumnsInput != null
                                ? parsePositiveInt(emojiColumnsInput.getText().toString())
                                : 0,
                        favemojiInput != null ? favemojiInput.getText().toString() : "",
                        collapseEmojiKitchenSwitch != null && collapseEmojiKitchenSwitch.isChecked(),
                        undoSwitch != null && undoSwitch.isChecked(),
                        apiKeyInput != null ? apiKeyInput.getText().toString() : null,
                        geminiAction1Input != null ? geminiAction1Input.getText().toString() : null,
                        geminiAction2Input != null ? geminiAction2Input.getText().toString() : null);
                if (syncError != null) {
                    Toast.makeText(activity, syncError, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(activity, "Saved. Reloading Gboard...", Toast.LENGTH_SHORT).show();
                }
            }
        };

        // =====================================================================
        // Section 3: Backup & Restore (Export/Import .json via SAF)
        // =====================================================================
        content.addView(createExternalSectionSubtitle(
                activity, "Backup & Restore", sectionSubtitleColor, hasPreviousSection));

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
                startExportConfigToFile(
                        activity,
                        snippetInputs,
                        favemojiSwitch,
                        emojiColumnsInput,
                        favemojiInput,
                        collapseEmojiKitchenSwitch,
                        undoSwitch,
                        apiKeyInput,
                        geminiAction1Input,
                        geminiAction2Input);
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
                startImportConfigFromFile(
                        activity,
                        snippetInputs,
                        favemojiSwitch,
                        emojiColumnsInput,
                        favemojiInput,
                        collapseEmojiKitchenSwitch,
                        undoSwitch,
                        apiKeyInput,
                        geminiAction1Input,
                        geminiAction2Input);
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window.setStatusBarColor(barColor);
                window.setNavigationBarColor(barColor);
            }
            applySystemBarIconContrast(window, dark);
        } catch (Throwable ignored) {
            // System bar tinting is best-effort.
        }
    }

    public static void refreshSystemBarsAppearance(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window != null) {
                applySystemBarIconContrast(window, isDarkTheme(activity));
            }
        } catch (Throwable ignored) {
            // System bar tinting is best-effort.
        }
    }

    @SuppressWarnings("deprecation")
    private static void applySystemBarIconContrast(Window window, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
                return;
            }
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

    @SuppressWarnings("deprecation")
    private static SharedPreferences getStockCrashRecoveryPrefs(Context context) {
        Context target = context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !context.isDeviceProtectedStorage()) {
            Context deviceProtected = context.createDeviceProtectedStorageContext();
            if (deviceProtected != null) {
                target = deviceProtected;
            }
        }
        return PreferenceManager.getDefaultSharedPreferences(target);
    }

    private static void prepareCrashRecoveryGuard(Context context) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences stockPrefs = getStockCrashRecoveryPrefs(context);
            if (!stockPrefs.getBoolean(STOCK_CRASH_RECOVERY_CLEAN_FLAG_KEY, true)) {
                return;
            }
            SharedPreferences tweaksPrefs =
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (tweaksPrefs.edit().putBoolean(KEY_RESTORE_CRASH_RECOVERY_FLAG, true).commit()) {
                if (!stockPrefs.edit()
                        .putBoolean(STOCK_CRASH_RECOVERY_CLEAN_FLAG_KEY, false)
                        .commit()) {
                    tweaksPrefs.edit().remove(KEY_RESTORE_CRASH_RECOVERY_FLAG).commit();
                }
            }
        } catch (Throwable ignored) {
            // Best-effort guard; never block restart.
        }
    }

    public static void restoreCrashRecoveryFlagIfPending(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            SharedPreferences tweaksPrefs =
                    target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (!tweaksPrefs.getBoolean(KEY_RESTORE_CRASH_RECOVERY_FLAG, false)) {
                return;
            }
            if (getStockCrashRecoveryPrefs(target).edit()
                    .putBoolean(STOCK_CRASH_RECOVERY_CLEAN_FLAG_KEY, true)
                    .commit()) {
                tweaksPrefs.edit().remove(KEY_RESTORE_CRASH_RECOVERY_FLAG).commit();
            }
        } catch (Throwable ignored) {
            // Best-effort restore.
        }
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

        // Temporarily pause Gboard's crash-recovery flag cleanup across an intentional restart.
        prepareCrashRecoveryGuard(app);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent rootIntent = new Intent();
                    rootIntent.setComponent(
                            new ComponentName(app, GBOARD_SETTINGS_ACTIVITY_CLASS));
                    rootIntent.setPackage(app.getPackageName());
                    rootIntent.addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    Intent tweaksIntent = new Intent(ACTION_OPEN_CUSTOMIZATION);
                    tweaksIntent.setClass(app, activity.getClass());
                    tweaksIntent.setPackage(app.getPackageName());

                    activity.startActivities(new Intent[] { rootIntent, tweaksIntent });
                    activity.finishAffinity();
                    System.exit(0);
                } catch (Throwable primaryError) {
                    try {
                        ComponentName component = new ComponentName(app, activity.getClass());
                        Intent fallbackIntent = Intent.makeRestartActivityTask(component);
                        fallbackIntent.setAction(ACTION_OPEN_CUSTOMIZATION);
                        fallbackIntent.setPackage(app.getPackageName());
                        app.startActivity(fallbackIntent);
                        System.exit(0);
                    } catch (Throwable ignored) {
                        Toast.makeText(app, "Restart failed.", Toast.LENGTH_SHORT).show();
                    }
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
     *                       FILE JSON BACKUP (SAF)                           *
     **************************************************************************/

    private static final class PendingImportTargets {
        final EditText[] snippetInputs;
        final Material3SwitchView favemojiSwitch;
        final EditText emojiColumnsInput;
        final EditText favemojiInput;
        final Material3SwitchView collapseEmojiKitchenSwitch;
        final Material3SwitchView undoSwitch;
        final EditText apiKeyInput;
        final EditText geminiAction1Input;
        final EditText geminiAction2Input;

        PendingImportTargets(
                EditText[] snippetInputs,
                Material3SwitchView favemojiSwitch,
                EditText emojiColumnsInput,
                EditText favemojiInput,
                Material3SwitchView collapseEmojiKitchenSwitch,
                Material3SwitchView undoSwitch,
                EditText apiKeyInput,
                EditText geminiAction1Input,
                EditText geminiAction2Input) {
            this.snippetInputs = snippetInputs;
            this.favemojiSwitch = favemojiSwitch;
            this.emojiColumnsInput = emojiColumnsInput;
            this.favemojiInput = favemojiInput;
            this.collapseEmojiKitchenSwitch = collapseEmojiKitchenSwitch;
            this.undoSwitch = undoSwitch;
            this.apiKeyInput = apiKeyInput;
            this.geminiAction1Input = geminiAction1Input;
            this.geminiAction2Input = geminiAction2Input;
        }
    }

    @SuppressWarnings("deprecation")
    private static void startExportConfigToFile(
            Activity activity,
            EditText[] snippetInputs,
            Material3SwitchView favemojiSwitch,
            EditText emojiColumnsInput,
            EditText favemojiInput,
            Material3SwitchView collapseEmojiKitchenSwitch,
            Material3SwitchView undoSwitch,
            EditText apiKeyInput,
            EditText geminiAction1Input,
            EditText geminiAction2Input) {
        try {
            JSONObject root = new JSONObject();
            JSONObject snippetsObj = new JSONObject();
            for (int i = 0; i < 10; i++) {
                String value = snippetInputs != null
                        ? snippetInputs[i].getText().toString()
                        : getSnippet(i);
                if (!value.isEmpty()) {
                    snippetsObj.put(String.valueOf(i), value);
                }
            }
            root.put("snippets", snippetsObj);
            root.put("favemojiEnabled",
                    favemojiSwitch != null ? favemojiSwitch.isChecked() : isFavemojiEnabled());
            root.put("emojiPickerColumns",
                    emojiColumnsInput != null
                            ? parsePositiveInt(emojiColumnsInput.getText().toString())
                            : getEmojiPickerColumns());
            root.put("favemojiList",
                    favemojiInput != null ? favemojiInput.getText().toString() : getFavemojiList());
            root.put("collapseEmojiKitchen",
                    collapseEmojiKitchenSwitch != null
                            ? collapseEmojiKitchenSwitch.isChecked()
                            : isCollapseEmojiKitchenEnabled());
            root.put("hideUndoSuggestions",
                    undoSwitch != null ? undoSwitch.isChecked() : isHideUndoSuggestionsEnabled());
            root.put("geminiApiKey",
                    apiKeyInput != null ? apiKeyInput.getText().toString().trim() : getGeminiApiKey());
            root.put("geminiAction1Prompt",
                    geminiAction1Input != null
                            ? geminiAction1Input.getText().toString().trim()
                            : getGeminiAction1Prompt());
            root.put("geminiAction2Prompt",
                    geminiAction2Input != null
                            ? geminiAction2Input.getText().toString().trim()
                            : getGeminiAction2Prompt());

            pendingExportJson = root.toString(2);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String suggestedName = BACKUP_FILE_PREFIX + timestamp + BACKUP_FILE_EXTENSION;

            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.setType(BACKUP_JSON_MIME_TYPE);
            intent.putExtra(Intent.EXTRA_TITLE, suggestedName);
            activity.startActivityForResult(intent, REQUEST_EXPORT_BACKUP_JSON);
        } catch (ActivityNotFoundException ignored) {
            pendingExportJson = null;
            Toast.makeText(activity, "Unable to open file picker.", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            pendingExportJson = null;
            Toast.makeText(activity, "Failed to export backup.", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("deprecation")
    private static void startImportConfigFromFile(
            Activity activity,
            EditText[] snippetInputs,
            Material3SwitchView favemojiSwitch,
            EditText emojiColumnsInput,
            EditText favemojiInput,
            Material3SwitchView collapseEmojiKitchenSwitch,
            Material3SwitchView undoSwitch,
            EditText apiKeyInput,
            EditText geminiAction1Input,
            EditText geminiAction2Input) {
        pendingImportTargets = new PendingImportTargets(
                snippetInputs,
                favemojiSwitch,
                emojiColumnsInput,
                favemojiInput,
                collapseEmojiKitchenSwitch,
                undoSwitch,
                apiKeyInput,
                geminiAction1Input,
                geminiAction2Input);
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            intent.setType("*/*");
            intent.putExtra(
                    Intent.EXTRA_MIME_TYPES,
                    new String[] { BACKUP_JSON_MIME_TYPE, "text/plain" });
            activity.startActivityForResult(intent, REQUEST_IMPORT_BACKUP_JSON);
        } catch (ActivityNotFoundException ignored) {
            pendingImportTargets = null;
            Toast.makeText(activity, "Unable to open file picker.", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            pendingImportTargets = null;
            Toast.makeText(activity, "Failed to open backup file.", Toast.LENGTH_SHORT).show();
        }
    }

    public static void clearPendingActivityState() {
        pendingExportJson = null;
        pendingImportTargets = null;
    }

    public static boolean onActivityResult(
            Activity activity,
            int requestCode,
            int resultCode,
            Intent data) {
        if (requestCode == REQUEST_EXPORT_BACKUP_JSON) {
            String jsonToWrite = pendingExportJson;
            pendingExportJson = null;
            if (activity == null || resultCode != Activity.RESULT_OK || data == null || jsonToWrite == null) {
                return true;
            }
            Uri uri = data.getData();
            if (uri == null) {
                return true;
            }
            OutputStream output = null;
            try {
                output = activity.getContentResolver().openOutputStream(uri, "wt");
                if (output == null) {
                    output = activity.getContentResolver().openOutputStream(uri);
                }
                if (output == null) {
                    Toast.makeText(activity, "Failed to export backup.", Toast.LENGTH_SHORT).show();
                    return true;
                }
                output.write(jsonToWrite.getBytes(StandardCharsets.UTF_8));
                output.flush();
                Toast.makeText(activity, "Backup JSON exported.", Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
                Toast.makeText(activity, "Failed to export backup.", Toast.LENGTH_SHORT).show();
            } finally {
                if (output != null) {
                    try {
                        output.close();
                    } catch (Throwable ignored) {
                        // Ignore close error.
                    }
                }
            }
            return true;
        }

        if (requestCode == REQUEST_IMPORT_BACKUP_JSON) {
            PendingImportTargets targets = pendingImportTargets;
            pendingImportTargets = null;
            if (activity == null || resultCode != Activity.RESULT_OK || data == null || targets == null) {
                return true;
            }
            Uri uri = data.getData();
            if (uri == null) {
                return true;
            }
            InputStream input = null;
            try {
                input = activity.getContentResolver().openInputStream(uri);
                if (input == null) {
                    Toast.makeText(activity, "Failed to read backup file.", Toast.LENGTH_SHORT).show();
                    return true;
                }
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int read;
                while ((read = input.read(chunk)) != -1) {
                    buffer.write(chunk, 0, read);
                }
                String rawJson = new String(buffer.toByteArray(), StandardCharsets.UTF_8).trim();
                applyImportedJson(activity, rawJson, targets);
            } catch (Throwable ignored) {
                Toast.makeText(activity, "File does not contain valid JSON.", Toast.LENGTH_SHORT).show();
            } finally {
                if (input != null) {
                    try {
                        input.close();
                    } catch (Throwable ignored) {
                        // Ignore close error.
                    }
                }
            }
            return true;
        }

        return false;
    }

    private static void applyImportedJson(
            Context context,
            String rawJson,
            PendingImportTargets targets) throws Throwable {
        JSONObject root = new JSONObject(rawJson);
        JSONObject snippetsObj = root.optJSONObject("snippets");
        if (snippetsObj != null && targets.snippetInputs != null) {
            for (int i = 0; i < 10; i++) {
                targets.snippetInputs[i].setText(snippetsObj.optString(String.valueOf(i), ""));
            }
        }
        if (targets.favemojiSwitch != null && root.has("favemojiEnabled")) {
            targets.favemojiSwitch.setChecked(root.optBoolean("favemojiEnabled", false), true);
        }
        if (targets.emojiColumnsInput != null && root.has("emojiPickerColumns")) {
            int cols = root.optInt("emojiPickerColumns", 0);
            targets.emojiColumnsInput.setText(cols > 0 ? String.valueOf(cols) : "");
        }
        if (targets.favemojiInput != null && root.has("favemojiList")) {
            targets.favemojiInput.setText(root.optString("favemojiList", ""));
        }
        if (targets.collapseEmojiKitchenSwitch != null) {
            boolean collapse = root.has("collapseEmojiKitchen")
                    && root.optBoolean("collapseEmojiKitchen", false);
            targets.collapseEmojiKitchenSwitch.setChecked(collapse, true);
        }
        if (targets.undoSwitch != null && root.has("hideUndoSuggestions")) {
            targets.undoSwitch.setChecked(root.optBoolean("hideUndoSuggestions", false), true);
        }
        if (targets.apiKeyInput != null && root.has("geminiApiKey")) {
            targets.apiKeyInput.setText(root.optString("geminiApiKey", ""));
        }
        if (targets.geminiAction1Input != null && root.has("geminiAction1Prompt")) {
            targets.geminiAction1Input.setText(root.optString("geminiAction1Prompt", ""));
        }
        if (targets.geminiAction2Input != null && root.has("geminiAction2Prompt")) {
            targets.geminiAction2Input.setText(root.optString("geminiAction2Prompt", ""));
        }
        Toast.makeText(context, "Imported. Tap Reload (top-right) to apply.", Toast.LENGTH_SHORT).show();
    }

    /**************************************************************************
     *                              UI HELPERS                                *
     **************************************************************************/

    private static void addCollapsibleSubsection(
            Context context,
            LinearLayout parentCard,
            String title,
            String subtitle,
            final View bodyView,
            int primaryText,
            int helperText,
            int rippleColor) {
        addCollapsibleSubsection(
                context, parentCard, title, subtitle, bodyView,
                primaryText, helperText, rippleColor, null);
    }

    private static void addCollapsibleSubsection(
            Context context,
            LinearLayout parentCard,
            String title,
            String subtitle,
            final View bodyView,
            int primaryText,
            int helperText,
            int rippleColor,
            final Runnable onExpand) {
        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        headerRow.setBackground(buildRoundedRipple(context, rippleColor, dp(context, 12)));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.rightMargin = dp(context, 12);
        textCol.setLayoutParams(textParams);
        textCol.addView(createItemTitle(context, title, primaryText));
        textCol.addView(createHelperText(context, subtitle, helperText));
        headerRow.addView(textCol);

        final View chevronView = buildChevronView(context, helperText);
        headerRow.addView(chevronView);

        bodyView.setVisibility(View.GONE);
        headerRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean expanding = bodyView.getVisibility() != View.VISIBLE;
                if (expanding && onExpand != null) {
                    onExpand.run();
                }
                bodyView.setVisibility(expanding ? View.VISIBLE : View.GONE);
                try {
                    ObjectAnimator anim = ObjectAnimator.ofFloat(
                            chevronView,
                            "rotation",
                            chevronView.getRotation(),
                            expanding ? 180f : 0f);
                    anim.setDuration(180L);
                    anim.setInterpolator(new AccelerateDecelerateInterpolator());
                    anim.start();
                } catch (Throwable ignored) {
                    chevronView.setRotation(expanding ? 180f : 0f);
                }
            }
        });

        parentCard.addView(headerRow);
        parentCard.addView(bodyView);
    }

    private static View buildChevronView(Context context, final int strokeColor) {
        View chevron = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(strokeColor);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                float d = getResources().getDisplayMetrics().density;
                paint.setStrokeWidth(2.0f * d);
                float halfW = 5.5f * d;
                float halfH = 3.0f * d;
                path.reset();
                path.moveTo(cx - halfW, cy - halfH);
                path.lineTo(cx, cy + halfH);
                path.lineTo(cx + halfW, cy - halfH);
                canvas.drawPath(path, paint);
            }
        };
        int size = dp(context, 32);
        chevron.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return chevron;
    }

    private static RippleDrawable buildRoundedRipple(Context context, int rippleColor, int radiusPx) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    private static EditText createSystemPromptInput(
            Context context,
            String initialValue,
            int textColor,
            int hintColor,
            int bgColor) {
        EditText input = createStyledInput(
                context,
                initialValue,
                "",
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                textColor,
                hintColor,
                bgColor);
        input.setSingleLine(false);
        input.setMinLines(5);
        input.setHorizontallyScrolling(true);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 12);
        input.setLayoutParams(params);
        return input;
    }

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
