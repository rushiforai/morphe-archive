package dev.jason.gboardpatches.extension.customsettings;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import java.lang.reflect.Method;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Settings host for the GboardTweaks features (Swipe Selection, Favemoji, KeyShortcut snippets and
 * the two dynamic Phenotype flag overrides).
 *
 * <p>Ported from {@code leverageinventions/GboardTweaks} v1.0.52. The upstream Gemini key, JSON
 * backup/restore and root {@code settings.xml} page are not carried: this repository already owns
 * {@code GboardPatchesSettings}, the backup format and the settings activity.
 *
 * <p>The flags are {@code Long} Phenotype values in Gboard, so an override must keep the stock
 * result's type. Returning an {@code Integer} for an {@code undo_max_chunk} read throws
 * {@code ClassCastException} inside {@code Lomn;->g()}.
 */
public final class CustomSettingsHelper {
    private static final String PREFS_NAME = "gboard_customization_prefs";

    // Flag names routed through GboardFlagFamilyComposer.
    public static final String FLAG_UNDO_MAX_CHUNK = "undo_max_chunk";
    public static final String FLAG_EMOJI_PICKER_COLUMNS = "emoji_picker_columns";

    // Preference keys. The settings activity writes these names.
    public static final String KEY_HIDE_UNDO_SUGGESTIONS = "hide_undo_suggestions";
    public static final String KEY_EMOJI_PICKER_COLUMNS = "emoji_picker_columns";
    public static final String KEY_FAVEMOJI_ENABLED = "favemoji_enabled";
    public static final String KEY_FAVEMOJI_LIST = "favemoji_list";
    public static final String KEY_COLLAPSE_EMOJI_KITCHEN = "collapse_emoji_kitchen";
    public static final String KEY_SWIPE_SELECTION_ENABLED = "swipe_selection_enabled";
    public static final String KEY_SWIPE_HORIZONTAL_SENSITIVITY = "swipe_horizontal_sensitivity";
    public static final String KEY_SWIPE_VERTICAL_SENSITIVITY = "swipe_vertical_sensitivity";
    public static final String KEY_SNIPPET_PREFIX = "digit_snippet_";
    public static final String KEY_GEMINI_API_KEY = "gemini_api_key";
    public static final String KEY_GEMINI_ACTION_1_PROMPT = "gemini_action_1_prompt";
    public static final String KEY_GEMINI_ACTION_2_PROMPT = "gemini_action_2_prompt";

    private static Context appContext;
    private static volatile boolean cacheLoaded;
    private static final String[] cachedSnippets = new String[10];
    private static boolean cachedFavemojiEnabled;
    private static boolean cachedFavemojiActive;
    private static String cachedFavemojiList = "";
    private static boolean cachedCollapseEmojiKitchen;
    private static boolean cachedHideUndoSuggestions;
    private static int cachedEmojiPickerColumns;
    private static boolean cachedSwipeSelectionEnabled = true;
    private static float cachedHorizontalSensitivity = 1.0f;
    private static float cachedVerticalSensitivity = 1.0f;

    private CustomSettingsHelper() {
    }

    public static SharedPreferences preferences(Context context) {
        if (context == null) {
            return null;
        }
        return GboardPatchesSettings.openPreferences(context, PREFS_NAME);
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

    /**
     * Flags are read from {@code Lomn;->g()} during cold start, before any input view exists, so the
     * cache has to be filled from the process-wide application context when possible.
     */
    public static void ensureInitializedFromActivityThread() {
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
            Object appObject = method.invoke(null);
            if (appObject instanceof Context) {
                Context context = (Context) appObject;
                Context resolved = context.getApplicationContext();
                return resolved != null ? resolved : context;
            }
        } catch (Throwable ignored) {
            // Fallback: the cache is filled on the first onStartInputView instead.
        }
        return null;
    }

    /** Drops the cache so the next read sees values the settings activity just wrote. */
    public static void invalidateCache() {
        cacheLoaded = false;
    }

    private static synchronized void reloadCache(Context context) {
        SharedPreferences prefs = preferences(context);
        if (prefs == null) {
            return;
        }
        for (int digit = 0; digit < 10; digit++) {
            cachedSnippets[digit] = prefs.getString(KEY_SNIPPET_PREFIX + digit, "");
        }
        String favemojiList = prefs.getString(KEY_FAVEMOJI_LIST, "");
        cachedFavemojiList = favemojiList != null ? favemojiList : "";
        cachedFavemojiEnabled = prefs.getBoolean(KEY_FAVEMOJI_ENABLED, false);
        cachedFavemojiActive = cachedFavemojiEnabled && !cachedFavemojiList.trim().isEmpty();
        cachedCollapseEmojiKitchen = prefs.getBoolean(KEY_COLLAPSE_EMOJI_KITCHEN, false);
        cachedHideUndoSuggestions = prefs.getBoolean(KEY_HIDE_UNDO_SUGGESTIONS, false);
        cachedEmojiPickerColumns = prefs.getInt(KEY_EMOJI_PICKER_COLUMNS, 0);
        cachedSwipeSelectionEnabled = prefs.getBoolean(KEY_SWIPE_SELECTION_ENABLED, true);
        cachedHorizontalSensitivity = readSensitivity(prefs, KEY_SWIPE_HORIZONTAL_SENSITIVITY);
        cachedVerticalSensitivity = readSensitivity(prefs, KEY_SWIPE_VERTICAL_SENSITIVITY);
        cacheLoaded = true;
    }

    private static float readSensitivity(SharedPreferences prefs, String key) {
        float value = prefs.getFloat(key, 1.0f);
        if (value < 0.5f) {
            return 0.5f;
        }
        return value > 2.0f ? 2.0f : value;
    }

    private static boolean ready() {
        if (!cacheLoaded && appContext != null) {
            reloadCache(appContext);
        }
        return cacheLoaded;
    }

    /**************************************************************************
     *                          DIGIT SNIPPETS (0-9)                          *
     **************************************************************************/

    public static String getSnippet(int digit) {
        if (digit < 0 || digit > 9) {
            return "";
        }
        ready();
        String value = cachedSnippets[digit];
        return value != null ? value : "";
    }

    public static boolean hasDigitSnippet(int digit) {
        return !getSnippet(digit).isEmpty();
    }

    public static void setSnippet(int digit, String value) {
        if (digit < 0 || digit > 9 || appContext == null) {
            return;
        }
        preferences(appContext).edit()
                .putString(KEY_SNIPPET_PREFIX + digit, value == null ? "" : value)
                .apply();
        invalidateCache();
    }

    /**************************************************************************
     *                                FAVEMOJI                                *
     **************************************************************************/

    public static boolean isFavemojiEnabled() {
        ready();
        return cachedFavemojiEnabled;
    }

    public static String getFavemojiList() {
        ready();
        return cachedFavemojiList != null ? cachedFavemojiList : "";
    }

    public static boolean isFavemojiActive() {
        ready();
        return cachedFavemojiActive;
    }

    public static boolean isCollapseEmojiKitchenEnabled() {
        ready();
        return cachedCollapseEmojiKitchen;
    }

    public static void setFavemojiEnabled(boolean enabled) {
        writeBoolean(KEY_FAVEMOJI_ENABLED, enabled);
    }

    public static void setFavemojiList(String rawEmojis) {
        if (appContext == null) {
            return;
        }
        preferences(appContext).edit()
                .putString(KEY_FAVEMOJI_LIST, rawEmojis == null ? "" : rawEmojis)
                .apply();
        invalidateCache();
    }

    public static void setCollapseEmojiKitchenEnabled(boolean enabled) {
        writeBoolean(KEY_COLLAPSE_EMOJI_KITCHEN, enabled);
    }

    /**************************************************************************
     *                    FLAG OVERRIDES AND SWIPE SELECTION                  *
     **************************************************************************/

    public static boolean isHideUndoSuggestionsEnabled() {
        ready();
        return cachedHideUndoSuggestions;
    }

    public static void setHideUndoSuggestionsEnabled(boolean enabled) {
        writeBoolean(KEY_HIDE_UNDO_SUGGESTIONS, enabled);
    }

    public static int getEmojiPickerColumns() {
        ready();
        return cachedEmojiPickerColumns;
    }

    public static void setEmojiPickerColumns(int columns) {
        if (appContext == null) {
            return;
        }
        preferences(appContext).edit().putInt(KEY_EMOJI_PICKER_COLUMNS, Math.max(0, columns)).apply();
        invalidateCache();
    }

    public static boolean isSwipeSelectionEnabled(Context context) {
        if (context != null && !cacheLoaded) {
            ensureInitialized(context);
        }
        ready();
        return cachedSwipeSelectionEnabled;
    }

    public static void setSwipeSelectionEnabled(boolean enabled) {
        writeBoolean(KEY_SWIPE_SELECTION_ENABLED, enabled);
    }

    public static float getHorizontalSensitivity() {
        ready();
        return cachedHorizontalSensitivity;
    }

    public static float getVerticalSensitivity() {
        ready();
        return cachedVerticalSensitivity;
    }

    public static void setSwipeSensitivity(float horizontal, float vertical) {
        if (appContext == null) {
            return;
        }
        preferences(appContext).edit()
                .putFloat(KEY_SWIPE_HORIZONTAL_SENSITIVITY, clampSensitivity(horizontal))
                .putFloat(KEY_SWIPE_VERTICAL_SENSITIVITY, clampSensitivity(vertical))
                .apply();
        invalidateCache();
    }

    private static float clampSensitivity(float value) {
        if (value < 0.5f) {
            return 0.5f;
        }
        return value > 2.0f ? 2.0f : value;
    }

    private static void writeBoolean(String key, boolean value) {
        if (appContext == null) {
            return;
        }
        preferences(appContext).edit().putBoolean(key, value).apply();
        invalidateCache();
    }

    /**
     * Flag-value override entry point for {@code GboardFlagFamilyComposer}. Returns the stock result
     * unless this is one of our flags and the user enabled the override, and keeps the stock type.
     */
    public static Object applyOverriddenFlagValue(String flagName, Object stockResult) {
        try {
            ensureInitializedFromActivityThread();
            if (FLAG_UNDO_MAX_CHUNK.equals(flagName)) {
                if (isHideUndoSuggestionsEnabled()) {
                    return stockResult instanceof Integer
                            ? (Object) Integer.valueOf(0)
                            : (Object) Long.valueOf(0L);
                }
                return stockResult;
            }
            if (FLAG_EMOJI_PICKER_COLUMNS.equals(flagName)) {
                int columns = getEmojiPickerColumns();
                if (columns > 0) {
                    return stockResult instanceof Integer
                            ? (Object) Integer.valueOf(columns)
                            : (Object) Long.valueOf(columns);
                }
                return stockResult;
            }
            return stockResult;
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    /**
     * Per-flag entry points. The flag-family composer gives each selected feature its own runtime
     * reference, so the two overrides cannot share one method.
     */
    public static Object applyUndoMaxChunkFlagValue(String flagName, Object stockResult) {
        return applyOverriddenFlagValue(FLAG_UNDO_MAX_CHUNK, stockResult);
    }

    public static Object applyEmojiPickerColumnsFlagValue(String flagName, Object stockResult) {
        return applyOverriddenFlagValue(FLAG_EMOJI_PICKER_COLUMNS, stockResult);
    }

    /**************************************************************************
     *                           GEMINI TEXT ACTIONS                          *
     **************************************************************************/

    public static String getGeminiApiKey() {
        return readString(KEY_GEMINI_API_KEY, "");
    }

    public static void setGeminiApiKey(String value) {
        writeString(KEY_GEMINI_API_KEY, value);
    }

    public static String getGeminiAction1Prompt() {
        return readString(KEY_GEMINI_ACTION_1_PROMPT, "");
    }

    public static void setGeminiAction1Prompt(String value) {
        writeString(KEY_GEMINI_ACTION_1_PROMPT, value);
    }

    public static String getGeminiAction2Prompt() {
        return readString(KEY_GEMINI_ACTION_2_PROMPT, "");
    }

    public static void setGeminiAction2Prompt(String value) {
        writeString(KEY_GEMINI_ACTION_2_PROMPT, value);
    }

    private static String readString(String key, String fallback) {
        if (!ready() || appContext == null) {
            return fallback;
        }
        String value = preferences(appContext).getString(key, fallback);
        return value != null ? value : fallback;
    }

    private static void writeString(String key, String value) {
        if (appContext == null) {
            ensureInitializedFromActivityThread();
        }
        if (appContext == null) {
            return;
        }
        preferences(appContext).edit()
                .putString(key, value == null ? "" : value)
                .apply();
    }

    /**
     * The Gemini API key and the flag store live in their own store; keep them out of the settings
     * backup. The name matches the key used by {@code GboardPatchesSettings}.
     */
    public static boolean isSensitiveKey(String key) {
        return KEY_GEMINI_API_KEY.equals(key);
    }
}
