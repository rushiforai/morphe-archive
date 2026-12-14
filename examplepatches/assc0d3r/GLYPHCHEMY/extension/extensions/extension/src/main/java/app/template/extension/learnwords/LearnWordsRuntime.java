package app.template.extension.learnwords;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Entry points called from the three hooks the patch adds to Gboard's input service
 * (onStartInputView, onUpdateSelection, onWindowHidden). Never throws into Gboard.
 *
 * While typing: when a word is finished it is learned; when the word being typed matches learned
 * words, they are offered in Gboard's own suggestion strip, ahead of Gboard's own suggestions.
 * Tapping one replaces what was typed with the word and a space.
 */
public final class LearnWordsRuntime {
    /** One letter is enough: WordStore then shows only words typed often enough to be a habit. */
    private static final int MIN_PREFIX_LETTERS = 1;

    private static final WordStore STORE = new WordStore();
    private static final LearnSession SESSION = new LearnSession();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<InputMethodService> service = new WeakReference<>(null);
    private static boolean fieldAllowed;
    private static boolean refreshQueued;

    private static final Runnable REFRESH = () -> {
        refreshQueued = false;
        try {
            refresh();
        } catch (Throwable ignored) {
            // A failed refresh leaves the next selection update to try again.
        }
    };

    private LearnWordsRuntime() {
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            if (!(receiver instanceof InputMethodService)) {
                return;
            }
            InputMethodService ime = (InputMethodService) receiver;
            service = new WeakReference<>(ime);
            fieldAllowed = isLearnableField(info);
            SESSION.reset();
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
            if (!fieldAllowed || !(receiver instanceof InputMethodService)) {
                return;
            }
            if (selectionStart < 0 || selectionStart != selectionEnd) {
                SESSION.reset();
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

    public static void onInputWindowHidden() {
        try {
            SESSION.reset();
            fieldAllowed = false;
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
            out.add(new Object[] {entry.display, entry.count});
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
            return;
        }
        InputConnection connection = ime.getCurrentInputConnection();
        CharSequence before = connection == null
                ? null : connection.getTextBeforeCursor(LearnSession.WINDOW, 0);
        if (before == null) {
            return;
        }
        String learned = SESSION.onTextBeforeCursor(before);
        if (learned != null) {
            STORE.learn(learned, System.currentTimeMillis());
        }
    }

    // ---- Injection into Gboard's own suggestion strip (Gboard 18.8.1 class names). ----

    /** Gboard's candidate class (Laegy; or Lozm;) and its builder, resolved once. */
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
    private static final Set<Object> injectedSet =
            Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
    /** Fallback for builds that clone candidates before dispatching a tap. */
    private static final Set<String> injectedTexts = new HashSet<>();
    private static final Comparator<Object> BY_SLOT = (a, b) -> slotOf(a) - slotOf(b);

    /** Slot values changed on Gboard's candidates by the last merge, put back before the next one. */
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
     * Returns the list to show instead: the learned words you type most come first, then Gboard's
     * own best suggestions fill the slots that are left.
     */
    public static List<Object> mergeCandidates(List<Object> original) {
        try {
            clearInjected();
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
            // At-mention and e-mail strips own these prefixes; never replace their chips.
            if (prefix.startsWith("@")) {
                return original;
            }
            if (!ensureReflection(original.get(0))) {
                return original;
            }
            List<String> words = STORE.suggest(prefix, MAX_INJECTED + 2);
            // Only skip what is exactly what was typed. A word Gboard also suggests still goes
            // first; Gboard's copy of it is dropped further down.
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

            // Gboard's candidates, best first, without the words learned words already cover.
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
                injectedSet.add(c);
                injectedTexts.add(fresh.get(i));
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
            // A per-call failure (an unexpected candidate, an InputConnection hiccup) must not
            // disable learned suggestions for the rest of the process. Only ensureReflection()
            // marks reflection as unusable.
            clearInjected();
            restoreShiftedSlots();
            return original;
        }
    }

    /**
     * Called first thing when a suggestion is tapped. True when it was one of ours: the typed
     * prefix is replaced by the word and Gboard's own handling is skipped.
     */
    public static boolean onCandidateSelected(Object candidate) {
        try {
            if (injectedSet.contains(candidate)) {
                String word = textOf(candidate);
                clearInjected();
                if (word != null) {
                    accept(word);
                }
                return true;
            }
            // Some builds clone or wrap candidates before dispatching the tap; fall back to the
            // text this merge injected, which is still better than Gboard's decoder swallowing it.
            String tapped = textOf(candidate);
            if (tapped != null && injectedTexts.contains(tapped)) {
                clearInjected();
                accept(tapped);
                return true;
            }
        } catch (Throwable ignored) {
            // Fall through to Gboard's own handling.
        }
        return false;
    }

    private static boolean ensureReflection(Object sample) {
        if (candidateClass != null) {
            return true;
        }
        try {
            candidateClass = sample.getClass();
            ClassLoader loader = candidateClass.getClassLoader();
            // 18.8.3 builds its candidate with Lozj;, 18.8.1 with Laegv;. The builder is accepted
            // only when its factory returns this candidate's own class, so a renamed class that
            // happens to share a name cannot be picked up.
            builderClass = findBuilder(loader);
            if (builderClass == null) {
                reflectFailed = true;
                return false;
            }
            fText = candidateClass.getDeclaredField("a");
            fText.setAccessible(true);
            fSlot = candidateClass.getDeclaredField("l");
            fSlot.setAccessible(true);
            try {
                // Candidates of this build may or may not allow their slot to be rewritten.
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
        } catch (Throwable t) {
            reflectFailed = true;
            return false;
        }
    }

    /** Builder class names the 18.8 line has used for its candidate class, newest first. */
    private static final String[] BUILDER_CANDIDATES = {"ozj", "aegv"};

    private static Class<?> findBuilder(ClassLoader loader) {
        for (String name : BUILDER_CANDIDATES) {
            try {
                Class<?> type = Class.forName(name, true, loader);
                Method build = type.getDeclaredMethod("a");
                if (build.getReturnType() == candidateClass) {
                    return type;
                }
            } catch (Throwable ignored) {
                // Not this build's builder; try the next name.
            }
        }
        return null;
    }

    private static void clearInjected() {
        injectedSet.clear();
        injectedTexts.clear();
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
        } catch (Throwable ignored) {
            // The editor keeps whatever it had; the next tap can retry.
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
