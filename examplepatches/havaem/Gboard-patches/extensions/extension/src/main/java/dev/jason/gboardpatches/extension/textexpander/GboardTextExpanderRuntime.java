package dev.jason.gboardpatches.extension.textexpander;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.UserDictionary;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.io.File;
import java.lang.reflect.Array;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.shiftdelete.GboardShiftDeleteEventBinding;

/**
 * Input-event entry for the text expander. On a soft Space press, a shortcut right before the
 * cursor is replaced with its expansion and the Space is consumed (the expansion carries its
 * own trailing space). Never throws; a reflection failure turns the feature off for the process.
 */
public final class GboardTextExpanderRuntime {
    private static final String TAG = "GboardTextExpander";
    private static final int SPACE = 62;

    private static final AtomicBoolean LOADING = new AtomicBoolean();
    private static volatile Snapshot snapshot;
    private static volatile GboardShiftDeleteEventBinding binding;
    private static volatile Throwable failure;
    /** Gboard's personal dictionary, shortcut to word; read off the input thread. */
    private static volatile Map<String, String> dictionary = Collections.emptyMap();
    private static final AtomicBoolean DICTIONARY_WATCHED = new AtomicBoolean();
    private static final String GBOARD_DICTIONARY = "PersonalDictionary.db";
    private static volatile long dictionaryCheckedAt = Long.MIN_VALUE / 2;
    private static volatile long dictionaryStamp = Long.MIN_VALUE;
    private static final SharedPreferences.OnSharedPreferenceChangeListener REFRESH =
            (preferences, key) -> {
                if (key == null || GboardTextExpanderSettings.ENABLED.equals(key)
                        || GboardTextExpanderSettings.SHORTCUTS.equals(key)
                        || GboardTextExpanderSettings.SUGGESTIONS.equals(key)
                        || GboardTextExpanderSettings.PERSONAL_DICTIONARY.equals(key)
                        || GboardTextExpanderSettings.STRIP_ACCENTS.equals(key)
                        || GboardTextExpanderSettings.WRAP_SELECTION.equals(key)) {
                    snapshot = Snapshot.read(preferences);
                }
            };

    private GboardTextExpanderRuntime() { }

    /** Returns true when the event was handled here and Gboard must not process it. */
    public static boolean onInput(Object service, Object event) {
        if (event == null || failure != null || !(service instanceof InputMethodService ime)) {
            return false;
        }
        try {
            Snapshot current = snapshot;
            if (current == null) {
                load(ime);
                return false;
            }
            if (current.enabled && current.wrapSelection && wrapSelection(ime, event)) {
                return true;
            }
            if (current.enabled && current.personalDictionary) watchDictionary(ime);
            Map<String, String> words = current.personalDictionary ? dictionary
                    : Collections.emptyMap();
            if (!current.enabled || current.shortcuts.isEmpty() && words.isEmpty()
                    || !isSpacePress(event)) {
                return false;
            }
            return expand(ime, GboardTextExpander.forApp(current.shortcuts, packageOf(ime)),
                    words);
        } catch (Throwable error) {
            failure = error;
            report(error);
            return false;
        }
    }

    /** Shortcuts to offer above the keyboard; empty while loading or when turned off. */
    public static Map<String, String> suggestionShortcuts(InputMethodService ime) {
        if (failure != null || ime == null) return Collections.emptyMap();
        Snapshot current = snapshot;
        if (current == null) {
            load(ime);
            return Collections.emptyMap();
        }
        return current.enabled && current.suggestions
                ? GboardTextExpander.forApp(current.shortcuts, packageOf(ime))
                : Collections.emptyMap();
    }

    /** Whether to offer the accent-free copy of selected text above the keyboard. */
    public static boolean stripAccentsOffered(InputMethodService ime) {
        if (failure != null || ime == null) return false;
        Snapshot current = snapshot;
        if (current == null) {
            load(ime);
            return false;
        }
        return current.enabled && current.stripAccents;
    }

    /** Remembers the app being typed in, so a shortcut can be limited to it in settings. */
    public static void noteApp(InputMethodService ime) {
        try {
            Snapshot current = snapshot;
            String packageName = packageOf(ime);
            if (current == null || !current.enabled || packageName == null
                    || packageName.equals(ime.getPackageName())) {
                return;
            }
            SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(ime);
            if (preferences == null) return;
            Map<String, String> recent = GboardTextExpanderSettings.recentApps(preferences);
            // Already the newest: nothing to write on every keyboard open in the same app.
            if (packageName.equals(recent.keySet().stream().findFirst().orElse(null))) return;
            String label = packageName;
            try {
                PackageManager packages = ime.getPackageManager();
                label = String.valueOf(packages.getApplicationLabel(
                        packages.getApplicationInfo(packageName, 0)));
            } catch (PackageManager.NameNotFoundException ignored) {
                // Keep the package name as the label.
            }
            preferences.edit().putString(GboardTextExpanderSettings.RECENT_APPS,
                    GboardManualIncognitoSettings.encodeApps(
                            GboardManualIncognitoSettings.withRecent(recent, packageName, label)))
                    .apply();
        } catch (Throwable error) {
            report(error);
        }
    }

    private static String packageOf(InputMethodService ime) {
        EditorInfo editor = ime == null ? null : ime.getCurrentInputEditorInfo();
        return editor == null ? null : editor.packageName;
    }

    /** A tapped suggestion: replaces the word being typed when it still leads to the shortcut. */
    public static boolean applyShortcut(InputMethodService ime, String shortcut) {
        try {
            Snapshot current = snapshot;
            String template = current == null || !current.enabled ? null
                    : GboardTextExpander.forApp(current.shortcuts, packageOf(ime)).get(shortcut);
            InputConnection input = ime == null ? null : ime.getCurrentInputConnection();
            if (template == null || input == null || isSecret(ime.getCurrentInputEditorInfo())
                    || !TextUtils.isEmpty(input.getSelectedText(0))) {
                return false;
            }
            String token = GboardTextExpander.trailingToken(
                    input.getTextBeforeCursor(GboardTextExpander.MAX_SHORTCUT_LENGTH + 1, 0));
            if (!GboardTextExpander.matchingShortcuts(
                    Collections.singletonMap(shortcut, template), token, 1).contains(shortcut)) {
                return false;
            }
            replace(ime, input, token, template);
            return true;
        } catch (Throwable error) {
            report(error);
            return false;
        }
    }

    private static boolean isSpacePress(Object event) throws ReflectiveOperationException {
        Object entry = softPress(event);
        if (entry == null || binding.code.getInt(entry) != SPACE) return false;
        // Gboard's Space softkey carries data=" " as its payload.
        Object payload = binding.payload.get(entry);
        return payload == null || " ".equals(String.valueOf(payload));
    }

    /** The single key entry of a soft-key PRESS, or null for anything else. */
    private static Object softPress(Object event) throws ReflectiveOperationException {
        GboardShiftDeleteEventBinding events = binding;
        if (events == null || events.eventType() != event.getClass()) {
            events = GboardShiftDeleteEventBinding.resolve(event.getClass());
            binding = events;
        }
        if (events.hardwareEvent.get(event) != null || events.metadata.get(event) == null
                || !(events.action.get(event) instanceof Enum<?> action)
                || !"PRESS".equals(action.name())) {
            return null;
        }
        Object entries = events.entries.get(event);
        if (entries == null || Array.getLength(entries) != 1) return null;
        return Array.get(entries, 0);
    }

    /**
     * Typing an opening mark such as ( or " while text is selected wraps the selection instead
     * of replacing it, and keeps the inner text selected so a second mark wraps again (**bold**).
     */
    private static boolean wrapSelection(InputMethodService ime, Object event)
            throws ReflectiveOperationException {
        Object entry = softPress(event);
        String close = entry == null ? null
                : GboardTextExpander.wrapClose(binding.payload.get(entry));
        InputConnection input = close == null ? null : ime.getCurrentInputConnection();
        CharSequence selected = input == null ? null : input.getSelectedText(0);
        if (TextUtils.isEmpty(selected)) return false;
        String open = String.valueOf(binding.payload.get(entry));
        ExtractedText extracted = input.getExtractedText(new ExtractedTextRequest(), 0);
        input.beginBatchEdit();
        try {
            input.commitText(open + selected + close, 1);
            if (extracted != null && extracted.selectionStart >= 0) {
                int start = extracted.startOffset
                        + Math.min(extracted.selectionStart, extracted.selectionEnd) + 1;
                input.setSelection(start, start + selected.length());
            }
        } finally {
            input.endBatchEdit();
        }
        return true;
    }

    private static boolean expand(InputMethodService ime, Map<String, String> shortcuts,
            Map<String, String> words) {
        InputConnection input = ime.getCurrentInputConnection();
        if (input == null || isSecret(ime.getCurrentInputEditorInfo())) return false;
        if (!TextUtils.isEmpty(input.getSelectedText(0))) return false;
        String token = GboardTextExpander.trailingToken(
                input.getTextBeforeCursor(GboardTextExpander.MAX_SHORTCUT_LENGTH + 1, 0));
        String template = token == null ? null : shortcuts.get(token);
        // Text Expander's own shortcuts win over the personal dictionary.
        if (template == null && token != null) template = words.get(token);
        if (template == null) return false;
        replace(ime, input, token, template);
        return true;
    }

    private static void replace(InputMethodService ime, InputConnection input, String token,
            String template) {
        GboardTextExpander.Expansion expansion =
                GboardTextExpander.expand(template, new Variables(ime));
        input.beginBatchEdit();
        try {
            // Commit Gboard's composing word first so the delete covers the shortcut as shown.
            input.finishComposingText();
            input.deleteSurroundingText(token.length(), 0);
            if (expansion.cursor < 0) {
                input.commitText(expansion.text + " ", 1);
            } else {
                input.commitText(expansion.text.substring(0, expansion.cursor), 1);
                // 0 keeps the cursor before the remaining text.
                input.commitText(expansion.text.substring(expansion.cursor), 0);
            }
        } finally {
            input.endBatchEdit();
        }
    }

    public static boolean isSecret(EditorInfo editor) {
        if (editor == null) return false;
        int variation = editor.inputType & InputType.TYPE_MASK_VARIATION;
        int kind = editor.inputType & InputType.TYPE_MASK_CLASS;
        return kind == InputType.TYPE_CLASS_TEXT
                && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                        || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
                || kind == InputType.TYPE_CLASS_NUMBER
                        && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    /** First use reads settings off the input thread; keys typed meanwhile pass through. */
    private static void load(Context context) {
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (!GboardPatchesSettings.isUserUnlocked(app) || !LOADING.compareAndSet(false, true)) {
            return;
        }
        new Thread(() -> {
            try {
                SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(app);
                if (preferences == null) {
                    LOADING.set(false);
                    return;
                }
                Snapshot loaded = Snapshot.read(preferences);
                new Handler(Looper.getMainLooper()).post(() -> {
                    preferences.registerOnSharedPreferenceChangeListener(REFRESH);
                    snapshot = Snapshot.read(preferences);
                });
                snapshot = loaded;
            } catch (Throwable error) {
                LOADING.set(false);
                report(error);
            }
        }, TAG).start();
    }

    /**
     * Reads the dictionary once, then again when it changes. Gboard keeps its own personal
     * dictionary in PersonalDictionary.db, which has no change notification, so its files are
     * checked at most once a second while typing; the Android dictionary has an observer.
     */
    private static void watchDictionary(Context context) {
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (DICTIONARY_WATCHED.compareAndSet(false, true)) {
            try {
                app.getContentResolver().registerContentObserver(
                        UserDictionary.Words.CONTENT_URI, true,
                        new ContentObserver(new Handler(Looper.getMainLooper())) {
                            @Override public void onChange(boolean selfChange) {
                                readDictionary(app);
                            }
                        });
            } catch (Throwable error) {
                report(error);
            }
        }
        long now = SystemClock.uptimeMillis();
        if (now - dictionaryCheckedAt < 1000L) return;
        dictionaryCheckedAt = now;
        long stamp = 0;
        for (File file : dictionaryFiles(app)) {
            stamp = 31 * stamp + file.lastModified() + file.length();
        }
        if (stamp == dictionaryStamp) return;
        dictionaryStamp = stamp;
        readDictionary(app);
    }

    /** Gboard's database may live in credential or device-protected storage. */
    private static File[] dictionaryFiles(Context app) {
        File credential = app.getDatabasePath(GBOARD_DICTIONARY);
        File device = app.createDeviceProtectedStorageContext().getDatabasePath(GBOARD_DICTIONARY);
        return new File[] { credential, new File(credential.getPath() + "-wal"),
                device, new File(device.getPath() + "-wal") };
    }

    private static void readDictionary(Context app) {
        new Thread(() -> {
            Map<String, String> words = new HashMap<>();
            // Gboard's own dictionary first: it wins over the Android one on the same shortcut.
            File[] files = dictionaryFiles(app);
            for (File file : new File[] { files[0], files[2] }) {
                if (!file.isFile()) continue;
                try (SQLiteDatabase database = SQLiteDatabase.openDatabase(file.getPath(), null,
                        SQLiteDatabase.OPEN_READONLY);
                        Cursor cursor = database.query("entry",
                                new String[] { "shortcut", "word" },
                                // "rambler" rows are Gboard's own voice-typing entries.
                                "shortcut IS NOT NULL AND shortcut != '' AND shortcut != 'rambler'",
                                null, null, null, null)) {
                    addWords(cursor, words);
                } catch (Throwable error) {
                    report(error);
                }
            }
            try (Cursor cursor = app.getContentResolver().query(UserDictionary.Words.CONTENT_URI,
                    new String[] { UserDictionary.Words.SHORTCUT, UserDictionary.Words.WORD },
                    UserDictionary.Words.SHORTCUT + " IS NOT NULL AND "
                            + UserDictionary.Words.SHORTCUT + " != ''", null, null)) {
                addWords(cursor, words);
            } catch (Throwable error) {
                report(error);
            }
            dictionary = Collections.unmodifiableMap(words);
        }, TAG).start();
    }

    private static void addWords(Cursor cursor, Map<String, String> words) {
        while (cursor != null && cursor.moveToNext()) {
            String shortcut = cursor.getString(0);
            String word = cursor.getString(1);
            if (!TextUtils.isEmpty(shortcut) && !TextUtils.isEmpty(word)) {
                words.putIfAbsent(shortcut, word);
            }
        }
    }

    private static void report(Throwable error) {
        try {
            Log.w(TAG, "Text expander unavailable", error);
        } catch (Throwable ignored) { }
    }

    private static final class Snapshot {
        final boolean enabled;
        final boolean suggestions;
        final boolean personalDictionary;
        final boolean stripAccents;
        final boolean wrapSelection;
        final Map<String, String> shortcuts;

        Snapshot(boolean enabled, boolean suggestions, boolean personalDictionary,
                boolean stripAccents, boolean wrapSelection, Map<String, String> shortcuts) {
            this.enabled = enabled;
            this.suggestions = suggestions;
            this.personalDictionary = personalDictionary;
            this.stripAccents = stripAccents;
            this.wrapSelection = wrapSelection;
            this.shortcuts = shortcuts;
        }

        static Snapshot read(SharedPreferences preferences) {
            return new Snapshot(GboardTextExpanderSettings.enabled(preferences),
                    GboardTextExpanderSettings.suggestions(preferences),
                    GboardTextExpanderSettings.personalDictionary(preferences),
                    GboardTextExpanderSettings.stripAccents(preferences),
                    GboardTextExpanderSettings.wrapSelection(preferences),
                    Collections.unmodifiableMap(GboardTextExpanderSettings.shortcuts(preferences)));
        }
    }

    private static final class Variables implements GboardTextExpander.Variables {
        private final Context context;

        Variables(Context context) {
            this.context = context;
        }

        @Override public Calendar now() {
            return Calendar.getInstance();
        }

        @Override public String date(Date when) {
            return DateFormat.getDateInstance(DateFormat.SHORT).format(when);
        }

        @Override public String time(Date when) {
            return DateFormat.getTimeInstance(DateFormat.SHORT).format(when);
        }

        @Override public String clipboard() {
            ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
            ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return "";
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            return text == null ? "" : text.toString();
        }
    }
}
