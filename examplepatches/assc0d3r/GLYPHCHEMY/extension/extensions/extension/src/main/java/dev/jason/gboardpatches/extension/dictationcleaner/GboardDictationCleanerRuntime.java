package dev.jason.gboardpatches.extension.dictationcleaner;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.ime.ImeService;

/**
 * Offline dictation filler and stutter cleaner.
 *
 * <p>Gboard hands every on-device recognizer result to {@code Lwkc.k(Lbbhl)}. That result holds a
 * list of hypotheses; each hypothesis carries its text, a final flag, and a few display fields. We
 * mutate the text of final hypotheses only, in place, before Gboard's voice manager forwards and
 * commits them. Partial hypotheses are never touched, so a changing partial never jumps around.</p>
 *
 * <p>Every check fails closed: an unknown field, a password/private editor, a null service, an
 * unchanged result, or a cleaned result that would become empty leaves the recognised text exactly
 * as Gboard produced it. The undo chip only appears when the committed text still matches the
 * cleaned chunk byte for byte, so a later edit can never be rolled back by mistake.</p>
 */
public final class GboardDictationCleanerRuntime {
    private static final String TAG = "GboardDictationCleaner";
    private static volatile Handler mainHandler;

    private static final String[] DEFAULT_FILLERS = {
            "um", "uh", "uhh", "umm", "erm", "er", "ah", "eh", "hmm", "hmmm", "mm", "mmm", "mhm",
    };

    /** Repeated words that are almost always a stutter; "had had" and "that that" stay intact. */
    private static final Set<String> STUTTER_WORDS = new HashSet<String>(Arrays.asList(
            "i", "a", "an", "the", "and", "to", "of", "in", "it", "is", "we", "he", "she", "me",
            "my", "do", "so", "if", "or", "as", "at", "be", "by", "no", "on", "up", "us", "you",
            "they", "but", "for", "was", "with", "this"));

    private static final Pattern HYPHEN_START =
            Pattern.compile("(?iu)\\b(\\p{L}{1,3})-(\\p{L}{2,})\\b");
    private static final Pattern HYPHEN_REPEAT =
            Pattern.compile("(?iu)\\b(\\p{L}{1,3})-\\1\\b");
    private static final Pattern REPEATED_WORD =
            Pattern.compile("(?iu)\\b([\\p{L}']{1,4})([\\s,]+)\\1\\b");
    private static final Pattern SPACE_BEFORE_PUNCTUATION = Pattern.compile("\\s+([,.;:!?])");
    private static final Pattern SPACE_AFTER_PUNCTUATION = Pattern.compile("([,.;:!?])(?=\\p{L})");
    private static final Pattern LEADING_PUNCTUATION = Pattern.compile("^[,.;:!?\\-\\s]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private static volatile PendingUndo pendingUndo;
    private static volatile View undoView;

    private GboardDictationCleanerRuntime() {
    }

    /**
     * Called at the entry of every Gboard {@code RecognizerCallback.result} implementation. The
     * result class, its list field, and each hypothesis' text/final fields are discovered from the
     * object shape so the hook carries no obfuscated field names into the caller.
     */
    public static void cleanResult(Object result) {
        try {
            if (result == null) {
                return;
            }
            Context context = context();
            if (context == null || !GboardDictationCleanerSettings.isEnabled(context)) {
                return;
            }
            if (!isEditorAllowed()) {
                return;
            }
            Object list = listValue(result);
            if (list == null) {
                return;
            }
            String custom = GboardDictationCleanerSettings.readCustomFillers(context);
            List<PendingUndo.Variant> variants = new ArrayList<>();
            int size = size(list);
            if (size <= 0) {
                return;
            }
            for (int index = 0; index < size; index++) {
                Object hypothesis = item(list, index);
                if (hypothesis == null) {
                    continue;
                }
                Field finalField = booleanField(hypothesis.getClass());
                if (finalField == null || !finalField.getBoolean(hypothesis)) {
                    continue;
                }
                List<Field> textFields = textFields(hypothesis.getClass());
                if (textFields.isEmpty()) {
                    return; // Ambiguous result shape: leave the whole result alone.
                }
                for (Field textField : textFields) {
                    Object value = textField.get(hypothesis);
                    if (!(value instanceof String)) {
                        continue;
                    }
                    String text = (String) value;
                    String next = cleanText(text, custom);
                    if (next.equals(text)) {
                        continue;
                    }
                    textField.set(hypothesis, next);
                    variants.add(new PendingUndo.Variant(text, next));
                }
            }
            if (!variants.isEmpty()) {
                scheduleUndo(context, variants);
            }
        } catch (Throwable ignored) {
            // Fail closed: stock Gboard keeps the recognised text.
        }
    }

    /** Visible for the unit tests; no Android APIs are used here. */
    static String cleanText(String raw, String customFillers) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        int start = 0;
        while (start < raw.length() && Character.isWhitespace(raw.charAt(start))) {
            start++;
        }
        int end = raw.length();
        while (end > start && Character.isWhitespace(raw.charAt(end - 1))) {
            end--;
        }
        String prefix = raw.substring(0, start);
        String suffix = raw.substring(end);
        String core = raw.substring(start, end);
        if (core.isEmpty()) {
            return raw;
        }

        String cleaned = removeFillers(core, fillerList(customFillers));
        cleaned = collapseHyphenatedStarts(cleaned);
        cleaned = collapseRepeatedWords(cleaned);
        cleaned = SPACE_BEFORE_PUNCTUATION.matcher(cleaned).replaceAll("$1");
        cleaned = SPACE_AFTER_PUNCTUATION.matcher(cleaned).replaceAll("$1 ");
        cleaned = WHITESPACE.matcher(cleaned).replaceAll(" ").trim();
        cleaned = cleaned.replaceAll("([,.;:!?])(?:\\s*\\1)+", "$1");
        cleaned = LEADING_PUNCTUATION.matcher(cleaned).replaceAll("");
        cleaned = capitaliseSentences(cleaned);
        if (cleaned.isEmpty()) {
            return raw; // The whole chunk was a filler: never commit nothing.
        }
        if (Character.isUpperCase(firstLetter(core)) && Character.isLowerCase(cleaned.charAt(0))) {
            cleaned = Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
        }
        String next = prefix + cleaned + suffix;
        return next.equals(raw) ? raw : next;
    }

    private static String capitaliseSentences(String text) {
        Matcher matcher = Pattern.compile("([.!?]\\s+)(\\p{Ll})").matcher(text);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(output, Matcher.quoteReplacement(
                    matcher.group(1) + Character.toUpperCase(matcher.group(2).charAt(0))));
        }
        matcher.appendTail(output);
        return output.toString();
    }

    private static char firstLetter(String text) {
        for (int index = 0; index < text.length(); index++) {
            char value = text.charAt(index);
            if (Character.isLetter(value)) {
                return value;
            }
        }
        return 0;
    }

    private static List<String> fillerList(String customFillers) {
        LinkedHashSet<String> fillers = new LinkedHashSet<String>();
        Collections.addAll(fillers, DEFAULT_FILLERS);
        if (customFillers != null) {
            for (String part : customFillers.split("[,\\n;]+")) {
                String value = part.trim().toLowerCase(Locale.ROOT);
                if (value.length() >= 1 && value.length() <= 40 && value.matches(".*\\p{L}.*")) {
                    fillers.add(value);
                }
            }
        }
        List<String> ordered = new ArrayList<String>(fillers);
        ordered.sort((left, right) -> Integer.compare(right.length(), left.length()));
        return ordered;
    }

    private static String removeFillers(String text, List<String> fillers) {
        if (fillers.isEmpty()) {
            return text;
        }
        StringBuilder alternation = new StringBuilder();
        for (String filler : fillers) {
            if (alternation.length() > 0) {
                alternation.append('|');
            }
            alternation.append(Pattern.quote(filler));
        }
        // A filler is often dictated with the commas around it ("This, uh, is fine").
        // Take one comma on either side so the cleaned sentence does not keep a stray comma.
        Pattern pattern = Pattern.compile(
                "(?iu)(?:\\s*,\\s*)?(?<![\\p{L}\\p{N}_])(?:" + alternation +
                        ")(?![\\p{L}\\p{N}_])(?:\\s*,\\s*)?");
        return pattern.matcher(text).replaceAll(" ");
    }

    private static String collapseHyphenatedStarts(String text) {
        Matcher matcher = HYPHEN_START.matcher(text);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            String prefix = matcher.group(1);
            String rest = matcher.group(2);
            String replacement = rest.regionMatches(true, 0, prefix, 0, prefix.length())
                    ? rest : prefix + "-" + rest;
            matcher.appendReplacement(output, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(output);
        return HYPHEN_REPEAT.matcher(output.toString()).replaceAll("$1");
    }

    private static String collapseRepeatedWords(String text) {
        Matcher matcher = REPEATED_WORD.matcher(text);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            String word = matcher.group(1);
            String replacement = STUTTER_WORDS.contains(word.toLowerCase(Locale.ROOT))
                    ? word : matcher.group(0);
            matcher.appendReplacement(output, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(output);
        return output.toString();
    }

    private static boolean isEditorAllowed() {
        InputMethodService service = ImeService.get();
        if (service == null) {
            return false;
        }
        EditorInfo info = service.getCurrentInputEditorInfo();
        if (info == null) {
            return false;
        }
        int inputType = info.inputType;
        if ((inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (!isAllowedVariation(variation)) {
            return false;
        }
        if ((info.inputType & InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
                || (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
            return false;
        }
        return info.packageName != null && !info.packageName.trim().isEmpty();
    }

    private static boolean isAllowedVariation(int variation) {
        // Capitals, auto-correct and multi-line are flags, not variations; the variation below
        // stays NORMAL for all of them. Email, URI, password, filter and name fields are excluded.
        return variation == InputType.TYPE_TEXT_VARIATION_NORMAL
                || variation == InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE
                || variation == InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT;
    }

    private static Context context() {
        InputMethodService service = ImeService.get();
        if (service == null) {
            return null;
        }
        Context application = service.getApplicationContext();
        return application != null ? application : service;
    }

    private static Object listValue(Object result) throws Exception {
        Field field = listField(result.getClass());
        if (field == null) {
            return null;
        }
        Object value = field.get(result);
        if (value != null && (value instanceof List || hasSizeAndGet(value.getClass()))) {
            return value;
        }
        return null;
    }

    private static Field listField(Class<?> type) {
        Field onlyList = null;
        int listFields = 0;
        for (Field field : type.getDeclaredFields()) {
            if (field.getType().isPrimitive()) {
                continue;
            }
            boolean candidate = List.class.isAssignableFrom(field.getType())
                    || hasSizeAndGet(field.getType());
            if (!candidate) {
                continue;
            }
            listFields++;
            onlyList = field;
        }
        if (listFields != 1) {
            return null;
        }
        onlyList.setAccessible(true);
        return onlyList;
    }

    private static boolean hasSizeAndGet(Class<?> type) {
        try {
            type.getMethod("size");
            type.getMethod("get", int.class);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int size(Object list) {
        try {
            if (list instanceof List) {
                return ((List<?>) list).size();
            }
            return ((Number) list.getClass().getMethod("size").invoke(list)).intValue();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static Object item(Object list, int index) {
        try {
            if (list instanceof List) {
                return ((List<?>) list).get(index);
            }
            return list.getClass().getMethod("get", int.class).invoke(list, index);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * The result carries the raw hypothesis text and, on some recognizers, a formatted variant.
     * Both are text the manager may commit, so both are cleaned. A field that is not a String is
     * ignored; a hypothesis with no String field aborts the whole result (fail closed).
     */
    private static List<Field> textFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() == String.class) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    private static Field booleanField(Class<?> type) {
        Field named = declared(type, "d", boolean.class);
        if (named != null) {
            return named;
        }
        Field onlyBoolean = null;
        int booleans = 0;
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() == boolean.class) {
                booleans++;
                onlyBoolean = field;
            }
        }
        if (booleans != 1) {
            return null;
        }
        onlyBoolean.setAccessible(true);
        return onlyBoolean;
    }

    private static Field declared(Class<?> type, String name, Class<?> fieldType) {
        try {
            Field field = type.getDeclaredField(name);
            if (field.getType() != fieldType) {
                return null;
            }
            field.setAccessible(true);
            return field;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void scheduleUndo(Context context, List<PendingUndo.Variant> variants) {
        PendingUndo pending = new PendingUndo(variants);
        pendingUndo = pending;
        Handler handler = mainHandler();
        if (handler != null) {
            handler.postDelayed(() -> showUndo(pending), 350L);
        }
    }

    private static Handler mainHandler() {
        Handler existing = mainHandler;
        if (existing != null) {
            return existing;
        }
        synchronized (GboardDictationCleanerRuntime.class) {
            if (mainHandler == null) {
                try {
                    mainHandler = new Handler(Looper.getMainLooper());
                } catch (Throwable ignored) {
                    return null;
                }
            }
            return mainHandler;
        }
    }

    private static void showUndo(PendingUndo pending) {
        try {
            if (pendingUndo != pending) {
                return;
            }
            InputMethodService service = ImeService.get();
            if (service == null) {
                return;
            }
            InputConnection connection = service.getCurrentInputConnection();
            EditorInfo info = service.getCurrentInputEditorInfo();
            if (connection == null || info == null) {
                return;
            }
            Committed committed = committed(connection, pending);
            if (committed == null) {
                pendingUndo = null;
                return;
            }
            showUndoView(service, pending, committed, connection, info);
        } catch (Throwable ignored) {
            // No chip: the cleaned text stays, which is the safe stock-like result.
        }
    }

    private static Committed committed(InputConnection connection, PendingUndo pending) {
        for (PendingUndo.Variant variant : pending.variants) {
            try {
                CharSequence before = connection.getTextBeforeCursor(variant.cleaned.length(), 0);
                String beforeText = before == null ? null : before.toString();
                CharSequence extended = null;
                if ((beforeText == null || !beforeText.equals(variant.cleaned))
                        && !variant.cleaned.isEmpty()
                        && !Character.isWhitespace(variant.cleaned.charAt(0))) {
                    extended = connection.getTextBeforeCursor(variant.cleaned.length() + 1, 0);
                }
                String[] match = matchUndo(beforeText,
                        extended == null ? null : extended.toString(),
                        variant.cleaned, variant.raw);
                if (match != null) {
                    return new Committed(match[0], match[1]);
                }
            } catch (Throwable ignored) {
                // Try the other variant; if none matches, no chip is shown.
            }
        }
        return null;
    }

    /**
     * Decides whether the text before the cursor is still exactly the cleaned chunk. Returns
     * {@code {committedText, rawText}} for the Undo, or null when a later edit replaced it. The
     * committed text includes Gboard's separator space when it was added before a chunk.
     *
     * <p>Visible for the unit tests; no Android APIs are used here.</p>
     */
    static String[] matchUndo(String before, String extended, String cleaned, String raw) {
        if (cleaned == null || cleaned.isEmpty() || raw == null) {
            return null;
        }
        if (before != null && before.equals(cleaned)) {
            return new String[]{cleaned, raw};
        }
        if (Character.isWhitespace(cleaned.charAt(0))
                || extended == null
                || extended.length() != cleaned.length() + 1
                || !Character.isWhitespace(extended.charAt(0))
                || !extended.substring(1).equals(cleaned)) {
            return null;
        }
        String prefix = extended.substring(0, 1);
        String restored = raw.isEmpty() || Character.isWhitespace(raw.charAt(0))
                ? raw : prefix + raw;
        return new String[]{extended, restored};
    }

    private static void showUndoView(InputMethodService service, PendingUndo pending,
            Committed committed, InputConnection connection, EditorInfo info) {
        View decor = service.getWindow() == null || service.getWindow().getWindow() == null
                ? null : service.getWindow().getWindow().getDecorView();
        View content = decor == null ? null : decor.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) {
            return;
        }
        removeUndoView();
        TextView button = new TextView(service);
        button.setText(undoLabel(service));
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(14f);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(service, 18), dp(service, 11), dp(service, 18), dp(service, 11));
        button.setBackgroundColor(0xE6202124);
        button.setElevation(dp(service, 6));
        button.setClickable(true);
        button.setFocusable(false);
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        layout.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        layout.bottomMargin = dp(service, 84);
        button.setOnClickListener(view -> undo(service, pending, committed, connection, info));
        ((FrameLayout) content).addView(button, layout);
        undoView = button;
        button.postDelayed(GboardDictationCleanerRuntime::removeUndoView, 6000L);
    }

    private static void undo(InputMethodService service, PendingUndo pending,
            Committed committed, InputConnection connection, EditorInfo info) {
        try {
            if (pendingUndo != pending
                    || service.getCurrentInputConnection() != connection
                    || service.getCurrentInputEditorInfo() != info) {
                removeUndoView();
                return;
            }
            CharSequence before = connection.getTextBeforeCursor(committed.cleaned.length(), 0);
            if (before == null || !before.toString().equals(committed.cleaned)) {
                removeUndoView();
                return;
            }
            connection.beginBatchEdit();
            try {
                if (connection.deleteSurroundingText(committed.cleaned.length(), 0)) {
                    connection.commitText(committed.raw, 1);
                }
            } finally {
                connection.endBatchEdit();
            }
        } catch (Throwable ignored) {
            // Leave the cleaned text rather than risk replacing a different edit.
        } finally {
            pendingUndo = null;
            removeUndoView();
        }
    }

    private static String undoLabel(InputMethodService service) {
        try {
            return service.getString(R.string.gboard_patches_dictation_cleaner_undo);
        } catch (Throwable ignored) {
            return "Undo cleanup";
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void removeUndoView() {
        View view = undoView;
        undoView = null;
        if (view == null) {
            return;
        }
        try {
            if (view.getParent() instanceof FrameLayout) {
                ((FrameLayout) view.getParent()).removeView(view);
            }
        } catch (Throwable ignored) {
            // The window was already torn down.
        }
    }

    private static final class PendingUndo {
        final List<Variant> variants;

        PendingUndo(List<Variant> variants) {
            this.variants = variants;
        }

        static final class Variant {
            final String raw;
            final String cleaned;

            Variant(String raw, String cleaned) {
                this.raw = raw;
                this.cleaned = cleaned;
            }
        }
    }

    private static final class Committed {
        final String cleaned;
        final String raw;

        Committed(String cleaned, String raw) {
            this.cleaned = cleaned;
            this.raw = raw;
        }
    }
}
