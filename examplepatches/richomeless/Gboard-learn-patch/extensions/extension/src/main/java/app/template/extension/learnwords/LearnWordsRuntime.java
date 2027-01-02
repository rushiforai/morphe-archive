package app.template.extension.learnwords;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Entry points called from the three hooks the patch adds to Gboard's input service
 * (onStartInputView, onUpdateSelection, onWindowHidden). Never throws into Gboard.
 *
 * While typing: when a word is finished it is learned; when the word being typed matches learned
 * words, a bar with up to three of them is shown over Gboard's suggestion row. Tapping one replaces
 * what was typed with the word and a space.
 */
public final class LearnWordsRuntime {
    private static final int MAX_SUGGESTIONS = 3;
    private static final int MIN_PREFIX_LETTERS = 1;

    private static final WordStore STORE = new WordStore();
    private static final LearnSession SESSION = new LearnSession();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<InputMethodService> service = new WeakReference<>(null);
    private static WeakReference<FrameLayout> host = new WeakReference<>(null);
    private static boolean fieldAllowed;
    private static boolean refreshQueued;
    private static int lastSelectionStart = -1;

    private static final Runnable REFRESH = () -> {
        refreshQueued = false;
        try {
            refresh();
        } catch (Throwable t) {
            hideNow();
        }
    };

    private static final Runnable HIDE = LearnWordsRuntime::hideNow;

    private LearnWordsRuntime() {
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            if (!(receiver instanceof InputMethodService)) {
                return;
            }
            InputMethodService ime = (InputMethodService) receiver;
            service = new WeakReference<>(ime);
            host = new WeakReference<>(null);
            lastSelectionStart = -1;
            fieldAllowed = isLearnableField(info);
            SESSION.reset();
            hideNow();
            if (fieldAllowed) {
                Context app = ime.getApplicationContext();
                STORE.open(app != null ? app : ime);
            }
        } catch (Throwable ignored) {
            // Never break typing.
        }
    }

    public static void onSelectionUpdated(Object receiver, int selectionStart, int selectionEnd) {
        try {
            if (!(receiver instanceof InputMethodService)) {
                return;
            }
            hideAfterOtpPaste((InputMethodService) receiver, selectionStart, selectionEnd);
            if (!fieldAllowed) {
                return;
            }
            if (selectionStart < 0 || selectionStart != selectionEnd) {
                SESSION.reset();
                MAIN.post(HIDE);
                return;
            }
            if (!refreshQueued) {
                refreshQueued = true;
                MAIN.post(REFRESH);
            }
        } catch (Throwable ignored) {
            // Never break typing.
        }
    }

    /**
     * Tapping the OTP suggestion pastes the whole code at once: the cursor jumps by the code's
     * length in one selection update, and the field then holds only the code's digits. Typing
     * digit by digit moves the cursor one step at a time, so it never triggers this. When it
     * happens, the keyboard goes down by itself, the code already in the field.
     */
    private static void hideAfterOtpPaste(InputMethodService ime, int start, int end) {
        int previous = lastSelectionStart;
        lastSelectionStart = start;
        // previous < 0 means the paste is the first selection update after the keyboard
        // opened (the common case: open the field, tap the suggestion). Allow it when
        // the cursor already sits where a whole 4-8 digit code would leave it; the
        // field check below then confirms nothing but the code is there.
        if (start != end
                || (previous >= 0 && start - previous < 4)
                || (previous < 0 && (start < 4 || start > 8))) {
            return;
        }
        InputConnection connection = ime.getCurrentInputConnection();
        if (connection == null) {
            return;
        }
        CharSequence before = connection.getTextBeforeCursor(12, 0);
        CharSequence after = connection.getTextAfterCursor(12, 0);
        String field = (before == null ? "" : before.toString())
                + (after == null ? "" : after.toString());
        if (field.length() < 4 || field.length() > 8) {
            return;
        }
        if (previous < 0 && after != null && after.length() > 0) {
            return;
        }
        for (int i = 0; i < field.length(); i++) {
            if (!Character.isDigit(field.charAt(i))) {
                return;
            }
        }
        MAIN.postDelayed(() -> {
            try {
                ime.requestHideSelf(0);
            } catch (Throwable ignored) {
                // The keyboard staying up is the worst case.
            }
        }, 120);
    }

    public static void onInputWindowHidden() {
        try {
            hideNow();
            SESSION.reset();
            fieldAllowed = false;
            host = new WeakReference<>(null);
            service = new WeakReference<>(null);
        } catch (Throwable ignored) {
            // Never break typing.
        }
    }

    // ---- Backup bridge, used by the "Learned words" settings screen (background thread). ----

    /** Loads the saved words if needed and waits for them. False when storage is not ready. */
    public static boolean prepareForBackup(Context context) {
        Context app = context.getApplicationContext();
        STORE.open(app != null ? app : context);
        return STORE.awaitReady(8000);
    }

    public static int learnedWordCount() {
        return STORE.size();
    }

    /** Learned words with how many times each was typed, most used first: {String word, Integer count}. */
    public static List<Object[]> learnedWordsWithCounts() {
        List<Object[]> out = new ArrayList<>();
        for (WordIndex.Entry entry : STORE.snapshot()) {
            out.add(new Object[] {entry.display, entry.count, entry.first});
        }
        return out;
    }

    /** The learned words as plain text, most used first (for the "View learned words" screen). */
    public static List<String> learnedWordsList() {
        List<String> out = new ArrayList<>();
        for (WordIndex.Entry entry : STORE.snapshot()) {
            out.add(entry.display);
        }
        return out;
    }

    /** All learned words as a JSON backup. */
    public static String exportLearnedWords() throws org.json.JSONException {
        return WordBackup.toJson(STORE.snapshot());
    }

    /** Merges a JSON backup into the learned words. Returns how many words were added or changed. */
    public static int importLearnedWords(String json) throws org.json.JSONException {
        return STORE.merge(WordBackup.fromJson(json));
    }

    private static void refresh() {
        InputMethodService ime = service.get();
        if (ime == null || !fieldAllowed) {
            hideNow();
            return;
        }
        InputConnection connection = ime.getCurrentInputConnection();
        CharSequence before = connection == null
                ? null : connection.getTextBeforeCursor(LearnSession.WINDOW, 0);
        if (before == null) {
            hideNow();
            return;
        }
        String learned = SESSION.onTextBeforeCursor(before);
        if (learned != null) {
            STORE.learn(learned, System.currentTimeMillis());
        }
        String prefix = WordText.currentPrefix(before);
        if (prefix == null || WordText.letterCount(prefix) < MIN_PREFIX_LETTERS) {
            hideNow();
            return;
        }
        // The suggestions are no longer drawn as a separate bar: Gboard asks for them in
        // mergeCandidates() every time it refreshes its own suggestion strip.
        hideNow();
    }

    // ---- Injection into Gboard's own suggestion strip (Gboard 18.5.4 class names). ----

    /** Gboard's candidate class (Lowu;) and its builder (Lowr;), found by name once. */
    private static final int STRIP_SLOTS = 3;
    private static final int MAX_INJECTED = 2;
    private static Class<?> candidateClass;
    private static Class<?> builderClass;
    private static Field fText;
    private static Field fSlot;
    private static Field fSlotB;
    private static Method mBuild;
    private static boolean reflectFailed;
    /** The candidates created by the last merge, to recognise them when one is tapped. */
    private static final List<Object> injected = new ArrayList<>();
    private static final Comparator<Object> BY_SLOT = (a, b) -> slotOf(a) - slotOf(b);

    /** Slot values changed on Gboard candidates by the last merge, put back before the next one. */
    private static final List<Object> shiftedCandidates = new ArrayList<>();
    private static final List<Integer> shiftedOriginalSlots = new ArrayList<>();
    private static boolean canShiftSlots;

    private static void restoreShiftedSlots() {
        for (int i = 0; i < shiftedCandidates.size(); i++) {
            try {
                fSlot.setInt(shiftedCandidates.get(i), shiftedOriginalSlots.get(i));
            } catch (Throwable ignored) {
                // Nothing to restore.
            }
        }
        shiftedCandidates.clear();
        shiftedOriginalSlots.clear();
    }

    /**
     * Called at the start of Gboard's suggestion-strip update with the list it is about to show.
     * Returns the list to show instead: the learned words you type most come FIRST, then
     * Gboard's own best suggestions fill the remaining slots.
     */
    public static List<Object> mergeCandidates(List<Object> original) {
        try {
            if (candidateClass != null) {
                restoreShiftedSlots();
            }
            injected.clear();
            if (original == null || original.isEmpty() || !fieldAllowed || reflectFailed) {
                return original;
            }
            InputMethodService ime = service.get();
            InputConnection connection = ime == null ? null : ime.getCurrentInputConnection();
            CharSequence before = connection == null
                    ? null : connection.getTextBeforeCursor(LearnSession.WINDOW, 0);
            if (before == null) {
                return original;
            }
            String prefix = WordText.currentPrefix(before);
            if (prefix == null || WordText.letterCount(prefix) < MIN_PREFIX_LETTERS) {
                return original;
            }
            if (!ensureReflection(original.get(0))) {
                return original;
            }
            List<String> words = STORE.suggest(prefix, MAX_INJECTED + 2);
            // Only skip what is exactly what was typed. A word Gboard also suggests still goes
            // first; Gboard's copy of it is dropped below.
            List<String> fresh = new ArrayList<>();
            for (String w : words) {
                String shown = WordText.applyCase(prefix, w);
                if (shown.equals(prefix) || fresh.contains(shown)) {
                    continue;
                }
                fresh.add(shown);
                if (fresh.size() == MAX_INJECTED) {
                    break;
                }
            }
            if (fresh.isEmpty()) {
                return original;
            }
            List<Object> sorted = new ArrayList<>(original);
            Collections.sort(sorted, BY_SLOT);
            int base = slotOf(sorted.get(0));

            // Gboard's candidates, best first, without the words we show ourselves.
            List<Object> rest = new ArrayList<>();
            for (Object c : sorted) {
                String t = textOf(c);
                if (t != null && fresh.contains(t)) {
                    continue;
                }
                rest.add(c);
            }
            int room = Math.max(0, STRIP_SLOTS - fresh.size());

            List<Object> result = new ArrayList<>();
            // Learned words take the first slots.
            for (int i = 0; i < fresh.size(); i++) {
                Object c = newCandidate(fresh.get(i), base + i);
                if (c == null) {
                    return original;
                }
                result.add(c);
                injected.add(c);
            }
            // Gboard's candidates move behind them (or, if slots cannot be moved, only the ones
            // that do not collide with a learned word are kept).
            int next = base + fresh.size();
            for (Object c : rest) {
                if (result.size() - fresh.size() >= room) {
                    break;
                }
                if (canShiftSlots) {
                    int old = slotOf(c);
                    fSlot.setInt(c, next++);
                    shiftedCandidates.add(c);
                    shiftedOriginalSlots.add(old);
                } else if (slotOf(c) < base + fresh.size()) {
                    continue;
                }
                result.add(c);
            }
            return result;
        } catch (Throwable t) {
            reflectFailed = true;
            restoreShiftedSlots();
            injected.clear();
            return original;
        }
    }

    /**
     * Called first thing when a suggestion is tapped. True when it was one of ours: the typed
     * prefix is replaced by the word and Gboard's own handling is skipped.
     */
    public static boolean onCandidateSelected(Object candidate) {
        try {
            for (Object c : injected) {
                if (c == candidate) {
                    String word = textOf(c);
                    injected.clear();
                    if (word != null) {
                        accept(word);
                    }
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // Fall through to Gboard's own handling.
        }
        return false;
    }

    private static boolean ensureReflection(Object sample) throws Exception {
        if (candidateClass != null) {
            return true;
        }
        candidateClass = sample.getClass();
        ClassLoader loader = candidateClass.getClassLoader();
        builderClass = Class.forName("ozj", true, loader);
        fText = candidateClass.getDeclaredField("a");
        fText.setAccessible(true);
        fSlot = candidateClass.getDeclaredField("l");
        fSlot.setAccessible(true);
        try {
            fSlot.setInt(sample, fSlot.getInt(sample));
            canShiftSlots = true;
        } catch (Throwable t) {
            canShiftSlots = false;
        }
        fSlotB = builderClass.getDeclaredField("l");
        fSlotB.setAccessible(true);
        Field builderText = builderClass.getDeclaredField("a");
        builderText.setAccessible(true);
        builderTextField = builderText;
        mBuild = builderClass.getDeclaredMethod("a");
        mBuild.setAccessible(true);
        return true;
    }

    private static Field builderTextField;

    private static Object newCandidate(String word, int slot) throws Exception {
        Object builder = builderClass.getDeclaredConstructor().newInstance();
        builderTextField.set(builder, word);
        fSlotB.setInt(builder, slot);
        return mBuild.invoke(builder);
    }

    private static int slotOf(Object candidate) {
        try {
            return fSlot.getInt(candidate);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static String textOf(Object candidate) {
        try {
            Object t = fText.get(candidate);
            return t == null ? null : t.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean containsText(List<Object> list, String text) {
        for (Object c : list) {
            String t = textOf(c);
            if (t != null && t.equals(text)) {
                return true;
            }
        }
        return false;
    }

    private static void accept(String word) {
        try {
            InputMethodService ime = service.get();
            InputConnection connection = ime == null ? null : ime.getCurrentInputConnection();
            if (connection == null) {
                return;
            }
            CharSequence before = connection.getTextBeforeCursor(LearnSession.WINDOW, 0);
            String prefix = before == null ? null : WordText.currentPrefix(before);
            if (prefix == null) {
                hideNow();
                return;
            }
            connection.beginBatchEdit();
            try {
                connection.finishComposingText();
                connection.deleteSurroundingText(prefix.length(), 0);
                connection.commitText(word + " ", 1);
            } finally {
                connection.endBatchEdit();
            }
            hideNow();
        } catch (Throwable t) {
            hideNow();
        }
    }

    private static FrameLayout resolveHost(InputMethodService ime) {
        FrameLayout cached = host.get();
        if (cached != null && cached.isAttachedToWindow()) {
            return cached;
        }
        FrameLayout found = StripView.findHost(ime);
        host = new WeakReference<>(found);
        return found;
    }

    private static void hideNow() {
        try {
            StripView.removeFrom(host.get());
        } catch (Throwable ignored) {
            // Nothing to clean up.
        }
    }

    /** Plain text fields only: no passwords, e-mail or URL fields, nothing the app marks private. */
    private static boolean isLearnableField(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int type = info.inputType;
        if ((type & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        int variation = type & InputType.TYPE_MASK_VARIATION;
        if (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_URI) {
            return false;
        }
        if ((type & InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0) {
            return false;
        }
        return (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0;
    }
}
