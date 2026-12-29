package dev.jason.gboardpatches.extension.typingsuggestions;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.applanguage.GboardAppLanguageRuntime;
import dev.jason.gboardpatches.extension.customstickers.GboardCustomStickersRuntime;
import dev.jason.gboardpatches.extension.customstickers.GboardCustomStickersSuggestions;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.textexpander.GboardTextExpander;
import dev.jason.gboardpatches.extension.textexpander.GboardTextExpanderRuntime;

/**
 * Shows Text Expander shortcuts and tagged stickers that match the word being typed, or an
 * accent-free copy of the selected text, as a row of chips at the top of the keyboard. Called
 * from Gboard's input method service lifecycle.
 */
public final class GboardTypingSuggestionsRuntime {
    private static final String TAG = "GboardPatches";
    private static final String INPUT_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.inputview.InputView";
    private static final int SHORTCUT_LIMIT = 3;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // One worker: lookups read sticker packs from disk and decode thumbnails.
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "GboardTypingSuggestions");
        thread.setDaemon(true);
        return thread;
    });
    private static WeakReference<FrameLayout> inputView = new WeakReference<>(null);
    private static volatile long generation;
    private static Boolean expanderPatched;
    private static Boolean stickersPatched;
    // Closed with the x chip: stays hidden while the person keeps typing this word.
    private static String dismissedWord;
    // Closed with the x chip while this text was selected.
    private static String dismissedSelection;
    // Longer selections are left alone: reading and rewriting them is slow.
    private static final int MAX_SELECTION = 2000;

    private GboardTypingSuggestionsRuntime() { }

    public static void onInputViewStarted(Object receiver) {
        MAIN.post(() -> {
            dismissedWord = null;
            dismissedSelection = null;
            if (!(receiver instanceof InputMethodService ime)) return;
            GboardAppLanguageRuntime.onInputViewStarted(ime);
            try {
                resolveFeatures(ime);
                if (Boolean.TRUE.equals(expanderPatched)) GboardTextExpanderRuntime.noteApp(ime);
            } catch (Throwable failure) {
                Log.w(TAG, "Failed to note the app being typed in", failure);
            }
        });
        hide();
    }

    public static void onWindowHidden(Object receiver) {
        if (receiver instanceof InputMethodService ime) {
            MAIN.post(() -> GboardAppLanguageRuntime.onWindowHidden(ime));
        }
        hide();
    }

    public static void onSelectionUpdated(Object receiver) {
        if (!(receiver instanceof InputMethodService ime)) return;
        long current = ++generation;
        MAIN.post(() -> {
            try {
                if (current == generation) refresh(ime, current);
            } catch (Throwable failure) {
                Log.w(TAG, "Typing suggestions failed", failure);
                hideNow();
            }
        });
    }

    private static void hide() {
        generation++;
        MAIN.post(GboardTypingSuggestionsRuntime::hideNow);
    }

    private static void hideNow() {
        GboardTypingSuggestionsView.removeFrom(inputView.get());
    }

    private static void refresh(InputMethodService ime, long current) {
        resolveFeatures(ime);
        InputConnection input = ime.getCurrentInputConnection();
        if (input == null || GboardTextExpanderRuntime.isSecret(ime.getCurrentInputEditorInfo())) {
            hideNow();
            return;
        }
        CharSequence selected = input.getSelectedText(0);
        if (!TextUtils.isEmpty(selected)) {
            showStripAccents(ime, selected.toString());
            return;
        }
        dismissedSelection = null;
        String token = GboardTextExpander.trailingToken(
                input.getTextBeforeCursor(GboardTextExpander.MAX_SHORTCUT_LENGTH + 1, 0));
        if (token == null || token.length() > GboardTextExpander.MAX_SHORTCUT_LENGTH) {
            dismissedWord = null;
            hideNow();
            return;
        }
        if (dismissedWord != null) {
            if (token.startsWith(dismissedWord)) {
                hideNow();
                return;
            }
            dismissedWord = null;
        }
        // Each matching shortcut with its text, so the chip can show what it inserts.
        Map<String, String> shortcuts = new LinkedHashMap<>();
        if (Boolean.TRUE.equals(expanderPatched)) {
            Map<String, String> all = GboardTextExpanderRuntime.suggestionShortcuts(ime);
            for (String name : GboardTextExpander.matchingShortcuts(all, token, SHORTCUT_LIMIT)) {
                shortcuts.put(name, all.get(name));
            }
        }
        boolean lookForStickers = Boolean.TRUE.equals(stickersPatched)
                && GboardCustomStickersSuggestions.enabled(
                        GboardPatchesSettings.preferencesOrNull(ime));
        if (!lookForStickers) {
            show(ime, token, shortcuts, Collections.emptyList());
            return;
        }
        // Fields that take no images (most plain text boxes) get no sticker chips.
        EditorInfo editor = ime.getCurrentInputEditorInfo();
        String[] accepted = editor == null ? null : editor.contentMimeTypes;
        if (accepted == null || accepted.length == 0) {
            show(ime, token, shortcuts, Collections.emptyList());
            return;
        }
        String word = token.replaceAll("\\p{P}+$", "");
        Context context = ime.getApplicationContext();
        int thumbnailSize = GboardTypingSuggestionsView.thumbnailSize(ime);
        WORKER.execute(() -> {
            if (current != generation) return;
            List<StickerChip> stickers = new ArrayList<>();
            for (GboardCustomStickersSuggestions.Match match
                    : GboardCustomStickersSuggestions.find(context, word, accepted)) {
                Bitmap thumbnail = thumbnail(match.file(context), thumbnailSize);
                if (thumbnail != null) stickers.add(new StickerChip(match, thumbnail));
            }
            MAIN.post(() -> {
                if (current == generation) show(ime, token, shortcuts, stickers);
            });
        });
    }

    private static void show(InputMethodService ime, String token, Map<String, String> shortcuts,
            List<StickerChip> stickers) {
        if (shortcuts.isEmpty() && stickers.isEmpty()) {
            hideNow();
            return;
        }
        FrameLayout host = findInputView(ime);
        if (host == null) return;
        GboardTypingSuggestionsView.show(host, shortcuts, stickers,
                new GboardTypingSuggestionsView.Actions() {
                    @Override public void shortcut(String shortcut) {
                        hideNow();
                        GboardTextExpanderRuntime.applyShortcut(ime, shortcut);
                    }

                    @Override public void sticker(GboardCustomStickersSuggestions.Match match) {
                        hideNow();
                        sendSticker(ime, match);
                    }

                    @Override public void stickerSettings() {
                        hideNow();
                        try {
                            GboardCustomStickersRuntime.openSettings(ime);
                        } catch (Throwable failure) {
                            Log.w(TAG, "Failed to open sticker settings", failure);
                        }
                    }

                    @Override public void dismiss() {
                        dismissedWord = token;
                        hideNow();
                    }
                });
    }

    /** Offers the selected text without accents; tapping it replaces the selection. */
    private static void showStripAccents(InputMethodService ime, String selected) {
        String plain = selected.length() > MAX_SELECTION || selected.equals(dismissedSelection)
                || !Boolean.TRUE.equals(expanderPatched)
                || !GboardTextExpanderRuntime.stripAccentsOffered(ime)
                ? null : GboardTextExpander.stripAccents(selected);
        FrameLayout host = plain == null || plain.equals(selected) ? null : findInputView(ime);
        if (host == null) {
            hideNow();
            return;
        }
        String label = GboardSettingsText.get(ime,
                R.string.gboard_patches_text_expander_strip_accents_chip);
        GboardTypingSuggestionsView.show(host, Collections.singletonMap(label, plain),
                Collections.emptyList(), new GboardTypingSuggestionsView.Actions() {
                    @Override public void shortcut(String ignored) {
                        hideNow();
                        InputConnection input = ime.getCurrentInputConnection();
                        // Only if the same text is still selected.
                        if (input != null && selected.contentEquals(
                                String.valueOf(input.getSelectedText(0)))) {
                            input.commitText(plain, 1);
                        }
                    }

                    @Override public void sticker(GboardCustomStickersSuggestions.Match match) { }

                    @Override public void stickerSettings() { }

                    @Override public void dismiss() {
                        dismissedSelection = selected;
                        hideNow();
                    }
                });
    }

    private static void sendSticker(InputMethodService ime,
            GboardCustomStickersSuggestions.Match match) {
        InputConnection input = ime.getCurrentInputConnection();
        if (input == null) return;
        String token = GboardTextExpander.trailingToken(
                input.getTextBeforeCursor(GboardTextExpander.MAX_SHORTCUT_LENGTH + 1, 0));
        WORKER.execute(() -> {
            boolean sent;
            try {
                // The copy into Gboard's share folder is disk work; commit happens here too.
                sent = GboardCustomStickersSuggestions.send(ime, match, token);
            } catch (Throwable failure) {
                Log.w(TAG, "Failed to send suggested sticker", failure);
                sent = false;
            }
            if (!sent) {
                MAIN.post(() -> Toast.makeText(ime, GboardSettingsText.get(ime,
                        R.string.gboard_patches_custom_stickers_suggestion_unsupported),
                        Toast.LENGTH_SHORT).show());
            }
        });
    }

    private static void resolveFeatures(Context context) {
        if (expanderPatched == null) {
            expanderPatched = GboardPatchesFeatureAvailability.hasFeature(context,
                    GboardPatchesFeatureAvailability.FEATURE_TEXT_EXPANDER);
        }
        if (stickersPatched == null) {
            stickersPatched = GboardPatchesFeatureAvailability.hasFeature(context,
                    GboardPatchesFeatureAvailability.FEATURE_CUSTOM_STICKERS);
        }
    }

    private static FrameLayout findInputView(InputMethodService ime) {
        FrameLayout cached = inputView.get();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        Window window = ime.getWindow() == null ? null : ime.getWindow().getWindow();
        FrameLayout found = window == null ? null : find(window.getDecorView(), 0);
        inputView = new WeakReference<>(found);
        return found;
    }

    private static FrameLayout find(View view, int depth) {
        if (view == null || depth > 12) return null;
        if (view instanceof FrameLayout frame
                && INPUT_VIEW_CLASS.equals(view.getClass().getName())) {
            return frame;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                FrameLayout found = find(group.getChildAt(index), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Bitmap thumbnail(File file, int size) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), bounds);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= size && bounds.outHeight / (sample * 2) >= size) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (Throwable failure) {
            return null;
        }
    }

    /** A sticker match with its decoded thumbnail. */
    static final class StickerChip {
        final GboardCustomStickersSuggestions.Match match;
        final Bitmap thumbnail;

        StickerChip(GboardCustomStickersSuggestions.Match match, Bitmap thumbnail) {
            this.match = match;
            this.thumbnail = thumbnail;
        }
    }
}
