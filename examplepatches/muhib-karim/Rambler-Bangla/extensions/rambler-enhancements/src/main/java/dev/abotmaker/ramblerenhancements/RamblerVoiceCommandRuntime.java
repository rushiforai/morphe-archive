package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;

/**
 * {@link InputConnection}-backed standalone voice command engine (English &amp; Bangla) with
 * per-field bounded Dictation Undo/Redo stacks and fail-closed privacy guards.
 * Matches only the entire normalized utterance so prose sentences are never intercepted.
 */
public final class RamblerVoiceCommandRuntime {
    private static final String TAG = "RamblerVoiceCmd";
    public static final int MAX_UNDO_DEPTH = 10;
    private static final int WORD_LOOKBACK_CHARS = 128;
    private static final int SENTENCE_LOOKBACK_CHARS = 400;
    private static final int CLEAR_FALLBACK_LOOKAROUND_CHARS = 8192;
    private static final int UNDO_CURSOR_EXTRA_CHARS = 4;
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");

    public static final class CommandResult {
        private static final CommandResult UNHANDLED = new CommandResult(false, null, false, null);

        public final boolean handled;
        public final String feedbackLabel;
        public final boolean canUndo;
        public final Runnable undoAction;

        public CommandResult(boolean handled, String feedbackLabel, boolean canUndo) {
            this(handled, feedbackLabel, canUndo, null);
        }

        public CommandResult(boolean handled, String feedbackLabel, boolean canUndo, Runnable undoAction) {
            this.handled = handled;
            this.feedbackLabel = feedbackLabel;
            this.canUndo = canUndo;
            this.undoAction = undoAction;
        }

        public static CommandResult unhandled() { return UNHANDLED; }
    }

    interface OrbBridge {
        void showCommandFeedbackPill(String label, Runnable undoAction);
        boolean switchLanguageByQuery(Context ctx, String query);
        void expandFromOrb();
        void shrinkToOrb();
        void exitFloatingMode();
    }

    private static final OrbBridge DEFAULT_ORB_BRIDGE = new OrbBridge() {
        @Override public void showCommandFeedbackPill(String label, Runnable undoAction) {
            RamblerVoiceOrbRuntime.showCommandFeedbackPill(label, undoAction);
        }
        @Override public boolean switchLanguageByQuery(Context ctx, String query) {
            return RamblerVoiceOrbRuntime.switchLanguageByQuery(ctx, query);
        }
        @Override public void expandFromOrb() { RamblerVoiceOrbRuntime.expandFromOrb(); }
        @Override public void shrinkToOrb() { RamblerVoiceOrbRuntime.shrinkToOrb(); }
        @Override public void exitFloatingMode() { RamblerVoiceOrbRuntime.exitFloatingMode(); }
    };

    private static final class UndoEntry {
        final boolean isDeletion;
        final String text;

        UndoEntry(boolean isDeletion, String text) {
            this.isDeletion = isDeletion;
            this.text = text;
        }
    }

    private enum Command {
        UNDO("undo", "scratch that", "undo that", "delete that",
                "আনডু", "বাদ দাও", "আগেরটা মুছো", "শেষেরটা মুছো"),
        REDO("redo", "redo that", "রিডু"),
        DELETE_WORD("delete last word", "delete word", "backspace",
                "শেষের শব্দ মুছো", "শেষ শব্দ মুছো", "শেষ শব্দটা মুছো",
                "এক শব্দ মুছো", "আগের শব্দ মুছো", "ডিলিট লাস্ট ওয়ার্ড"),
        DELETE_SENTENCE("delete last sentence", "delete sentence",
                "শেষের লাইন মুছো", "শেষ বাক্য মুছো", "আগের বাক্য মুছো"),
        CLEAR_ALL("clear all", "delete all", "clear text",
                "সব মুছো", "সব মুছে দাও", "সব ডিলিট করো"),
        NEW_LINE("new line", "next line", "নতুন লাইন", "নেক্সট লাইন"),
        NEW_PARAGRAPH("new paragraph", "next paragraph",
                "নতুন প্যারাগ্রাফ", "নেক্সট প্যারাগ্রাফ", "নতুন অনুচ্ছেদ"),
        SEND("send", "send it", "hit send", "send message",
                "পাঠিয়ে দাও", "পাঠাও", "সেন্ড করো", "সেন্ড"),
        SEARCH("search", "hit search", "search it", "খুঁজে দাও", "সার্চ করো"),
        LANG_BANGLA("switch to bangla", "bangla keyboard", "bengali keyboard", "বাংলা কিবোর্ড"),
        LANG_ENGLISH("switch to english", "english keyboard", "ইংলিশ কিবোর্ড", "ইংরেজি কিবোর্ড"),
        LANG_MIXED("switch to mixed", "mixed keyboard", "banglish keyboard", "মিক্স কিবোর্ড"),
        EXPAND_TOOLBAR("expand toolbar", "open toolbar", "show toolbar"),
        SHRINK_TOOLBAR("shrink toolbar", "orb mode", "shrink to orb"),
        FULL_KEYBOARD("full keyboard", "show keyboard", "open keyboard");

        final String[] phrases;
        Command(String... phrases) { this.phrases = phrases; }
    }

    private static final Map<String, Command> COMMAND_INDEX = buildCommandIndex();

    private static final Object LOCK = new Object();
    private static String activeFieldFingerprint;
    private static final Deque<UndoEntry> UNDO_STACK = new ArrayDeque<>(MAX_UNDO_DEPTH);
    private static final Deque<UndoEntry> REDO_STACK = new ArrayDeque<>(MAX_UNDO_DEPTH);
    private static String lastClearedSnapshot;
    private static volatile OrbBridge orbBridge = DEFAULT_ORB_BRIDGE;

    private RamblerVoiceCommandRuntime() {}

    private static Map<String, Command> buildCommandIndex() {
        Map<String, Command> map = new HashMap<>(128);
        for (Command cmd : Command.values()) {
            for (String phrase : cmd.phrases) {
                String norm = normalizeCommandUtterance(phrase);
                if (!norm.isEmpty()) map.putIfAbsent(norm, cmd);
            }
        }
        return map;
    }

    static void setOrbBridgeForTesting(OrbBridge bridge) {
        orbBridge = bridge != null ? bridge : DEFAULT_ORB_BRIDGE;
    }

    static void resetForTesting() {
        synchronized (LOCK) { clearStateLocked(); }
        orbBridge = DEFAULT_ORB_BRIDGE;
    }

    private static void clearStateLocked() {
        activeFieldFingerprint = null;
        UNDO_STACK.clear();
        REDO_STACK.clear();
        lastClearedSnapshot = null;
    }

    private static boolean isBlockedField(EditorInfo info) {
        return info == null
                || RamblerTextPipeline.isSensitiveOrIncognitoField(info)
                || (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER;
    }

    private static String fieldFingerprint(EditorInfo info) {
        if (info == null) return null;
        return (info.packageName != null ? info.packageName : "") + "|" + info.fieldId + "|"
                + info.inputType + "|" + (info.fieldName != null ? info.fieldName : "") + "|"
                + (info.hintText != null ? info.hintText : "") + "|"
                + (info.label != null ? info.label : "");
    }

    private static void syncFieldFingerprintLocked(EditorInfo info) {
        String fp = fieldFingerprint(info);
        if (activeFieldFingerprint == null || !activeFieldFingerprint.equals(fp)) {
            UNDO_STACK.clear();
            REDO_STACK.clear();
            lastClearedSnapshot = null;
            activeFieldFingerprint = fp;
        }
    }

    public static void onEditorFieldChanged(EditorInfo info) {
        synchronized (LOCK) {
            if (isBlockedField(info)) clearStateLocked();
            else syncFieldFingerprintLocked(info);
        }
    }

    public static void recordDictationCommit(EditorInfo info, String committedText) {
        if (isBlockedField(info)) {
            onEditorFieldChanged(info);
            return;
        }
        if (committedText == null || committedText.isEmpty()) return;
        synchronized (LOCK) {
            syncFieldFingerprintLocked(info);
            pushBoundedLocked(UNDO_STACK, new UndoEntry(false, committedText));
            REDO_STACK.clear();
            lastClearedSnapshot = null;
        }
    }

    private static void pushBoundedLocked(Deque<UndoEntry> stack, UndoEntry entry) {
        while (stack.size() >= MAX_UNDO_DEPTH) stack.removeLast();
        stack.addFirst(entry);
    }

    private static boolean hasClearedSnapshot() {
        synchronized (LOCK) { return lastClearedSnapshot != null && !lastClearedSnapshot.isEmpty(); }
    }

    private static InputConnection safeInputConnection(InputMethodService service) {
        if (service == null) return null;
        if (RamblerTextPipeline.isManualIncognitoActive()) {
            synchronized (LOCK) { clearStateLocked(); }
            return null;
        }
        try {
            EditorInfo liveInfo = service.getCurrentInputEditorInfo();
            onEditorFieldChanged(liveInfo);
            return isBlockedField(liveInfo) ? null : service.getCurrentInputConnection();
        } catch (Throwable err) {
            logWarningSafely("Failed to obtain InputConnection", err);
            return null;
        }
    }

    private static void batchEdit(InputConnection ic, Runnable action) {
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            action.run();
        } finally {
            ic.endBatchEdit();
        }
    }

    public static boolean undoLastDictation(InputMethodService service) {
        return stepHistory(service, false);
    }

    public static boolean redoLastDictation(InputMethodService service) {
        return stepHistory(service, true);
    }

    private static boolean stepHistory(InputMethodService service, boolean isRedo) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        if (!isRedo && hasClearedSnapshot()) return restoreClearedText(service);

        Deque<UndoEntry> src = isRedo ? REDO_STACK : UNDO_STACK;
        Deque<UndoEntry> dst = isRedo ? UNDO_STACK : REDO_STACK;
        UndoEntry entry;
        synchronized (LOCK) { entry = src.peekFirst(); }
        if (entry == null || entry.text == null || entry.text.isEmpty()) return false;

        try {
            boolean shouldCommit = isRedo ? !entry.isDeletion : entry.isDeletion;
            UndoEntry pushedEntry;
            if (shouldCommit) {
                batchEdit(ic, () -> ic.commitText(entry.text, 1));
                pushedEntry = entry;
            } else {
                CharSequence beforeCs = ic.getTextBeforeCursor(entry.text.length() + UNDO_CURSOR_EXTRA_CHARS, 0);
                if (beforeCs == null || beforeCs.length() == 0) return false;
                String before = beforeCs.toString();
                int deleteLen = matchCommittedSuffixLength(before, entry.text);
                if (deleteLen <= 0 || deleteLen > before.length()) return false;
                String actualDeleted = before.substring(before.length() - deleteLen);
                batchEdit(ic, () -> ic.deleteSurroundingText(deleteLen, 0));
                pushedEntry = new UndoEntry(entry.isDeletion, actualDeleted);
            }
            synchronized (LOCK) {
                if (src.peekFirst() == entry) src.removeFirst();
                pushBoundedLocked(dst, pushedEntry);
                if (isRedo) lastClearedSnapshot = null;
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely((isRedo ? "redoLastDictation" : "undoLastDictation") + " failed", err);
            return false;
        }
    }

    public static boolean deleteLastWord(InputMethodService service) {
        return deleteBackward(service, WORD_LOOKBACK_CHARS,
                RamblerVoiceCommandRuntime::computeDeleteLastWordLength, "deleteLastWord");
    }

    public static boolean deleteLastSentence(InputMethodService service) {
        return deleteBackward(service, SENTENCE_LOOKBACK_CHARS,
                RamblerVoiceCommandRuntime::computeDeleteLastSentenceLength, "deleteLastSentence");
    }

    private static boolean deleteBackward(
            InputMethodService service, int lookback, ToIntFunction<CharSequence> lenFn, String opName) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        try {
            CharSequence beforeCs = ic.getTextBeforeCursor(lookback, 0);
            if (beforeCs == null || beforeCs.length() == 0) return false;
            String before = beforeCs.toString();
            int deleteLen = lenFn.applyAsInt(before);
            if (deleteLen <= 0 || deleteLen > before.length()) return false;
            String deleted = before.substring(before.length() - deleteLen);
            batchEdit(ic, () -> ic.deleteSurroundingText(deleteLen, 0));
            synchronized (LOCK) {
                pushBoundedLocked(UNDO_STACK, new UndoEntry(true, deleted));
                REDO_STACK.clear();
                lastClearedSnapshot = null;
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely(opName + " failed", err);
            return false;
        }
    }

    public static boolean clearAllWithUndo(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        try {
            ExtractedText extracted = null;
            try { extracted = ic.getExtractedText(new ExtractedTextRequest(), 0); }
            catch (Throwable ignored) {}

            final String fullText;
            if (extracted != null && extracted.text != null) {
                fullText = extracted.text.toString();
                if (fullText.isEmpty()) return false;
                batchEdit(ic, () -> {
                    if (ic.setSelection(0, fullText.length())) {
                        ic.commitText("", 1);
                    } else {
                        CharSequence b = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                        CharSequence a = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                        int bLen = b != null ? b.length() : 0, aLen = a != null ? a.length() : 0;
                        if (bLen > 0 || aLen > 0) ic.deleteSurroundingText(bLen, aLen);
                    }
                });
            } else {
                CharSequence beforeCs = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                CharSequence selectedCs = ic.getSelectedText(0);
                CharSequence afterCs = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                String b = beforeCs != null ? beforeCs.toString() : "";
                String s = selectedCs != null ? selectedCs.toString() : "";
                String a = afterCs != null ? afterCs.toString() : "";
                fullText = b + s + a;
                if (fullText.isEmpty()) return false;
                batchEdit(ic, () -> {
                    if (!s.isEmpty()) ic.commitText("", 1);
                    if (!b.isEmpty() || !a.isEmpty()) ic.deleteSurroundingText(b.length(), a.length());
                });
            }
            synchronized (LOCK) {
                lastClearedSnapshot = fullText;
                REDO_STACK.clear();
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("clearAllWithUndo failed", err);
            return false;
        }
    }

    public static boolean restoreClearedText(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        String snapshot;
        synchronized (LOCK) {
            snapshot = lastClearedSnapshot;
            if (snapshot == null || snapshot.isEmpty()) return false;
            lastClearedSnapshot = null;
        }
        try {
            batchEdit(ic, () -> ic.commitText(snapshot, 1));
            return true;
        } catch (Throwable err) {
            logWarningSafely("restoreClearedText failed", err);
            synchronized (LOCK) {
                if (lastClearedSnapshot == null) lastClearedSnapshot = snapshot;
            }
            return false;
        }
    }

    public static CommandResult tryExecuteStandaloneCommand(
            Context ctx, InputMethodService service, Object pcn,
            EditorInfo editorInfo, String rawText, String postBanglaText) {
        if (ctx == null || !RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(ctx)) {
            return CommandResult.unhandled();
        }
        if (isBlockedField(editorInfo)) {
            onEditorFieldChanged(editorInfo);
            return CommandResult.unhandled();
        }
        onEditorFieldChanged(editorInfo);

        String rawNorm = normalizeCommandUtterance(rawText);
        String postNorm = normalizeCommandUtterance(postBanglaText);
        Command rawCmd = rawNorm.isEmpty() ? null : COMMAND_INDEX.get(rawNorm);
        Command postCmd = postNorm.isEmpty() ? null : COMMAND_INDEX.get(postNorm);
        Command cmd = (rawCmd != null && (postCmd == null || rawCmd.ordinal() <= postCmd.ordinal()))
                ? rawCmd : postCmd;
        if (cmd == null) return CommandResult.unhandled();

        Runnable undoLast = service != null ? () -> undoLastDictation(service) : null;
        return switch (cmd) {
            case UNDO -> (hasClearedSnapshot() ? restoreClearedText(service) : undoLastDictation(service))
                    ? emitFeedback("↩ Undid", false, null) : CommandResult.unhandled();
            case REDO -> redoLastDictation(service)
                    ? emitFeedback("↪ Redid", undoLast != null, undoLast) : CommandResult.unhandled();
            case DELETE_WORD -> deleteLastWord(service)
                    ? emitFeedback("⌫ Deleted word", undoLast != null, undoLast) : CommandResult.unhandled();
            case DELETE_SENTENCE -> deleteLastSentence(service)
                    ? emitFeedback("⌫ Deleted sentence", undoLast != null, undoLast) : CommandResult.unhandled();
            case CLEAR_ALL -> {
                if (!clearAllWithUndo(service)) yield CommandResult.unhandled();
                Runnable undoClear = service != null ? () -> restoreClearedText(service) : null;
                yield emitFeedback("🗑 Cleared", undoClear != null, undoClear);
            }
            case NEW_LINE -> (allowsLineBreak(editorInfo) && commitLineBreak(service, editorInfo, "\n"))
                    ? emitFeedback("↵ New line", undoLast != null, undoLast) : CommandResult.unhandled();
            case NEW_PARAGRAPH -> (allowsLineBreak(editorInfo) && commitLineBreak(service, editorInfo, "\n\n"))
                    ? emitFeedback("¶ New paragraph", undoLast != null, undoLast) : CommandResult.unhandled();
            case SEND -> dispatchSendAction(service, pcn, editorInfo)
                    ? emitFeedback("➤ Sent", false, null) : CommandResult.unhandled();
            case SEARCH -> {
                int searchAction = RamblerTextPipeline.supportedSearchBarAction(editorInfo);
                yield (searchAction != 0 && dispatchSearchAction(service, pcn, searchAction))
                        ? emitFeedback("🔍 Search", false, null) : CommandResult.unhandled();
            }
            case LANG_BANGLA -> orbBridge.switchLanguageByQuery(ctx, "bn")
                    ? emitFeedback("🌐 বাংলা", false, null) : CommandResult.unhandled();
            case LANG_ENGLISH -> orbBridge.switchLanguageByQuery(ctx, "en")
                    ? emitFeedback("🌐 English", false, null) : CommandResult.unhandled();
            case LANG_MIXED -> orbBridge.switchLanguageByQuery(ctx, "mixed")
                    ? emitFeedback("🌐 Mixed", false, null) : CommandResult.unhandled();
            case EXPAND_TOOLBAR -> { orbBridge.expandFromOrb(); yield emitFeedback("⤢ Expanded", false, null); }
            case SHRINK_TOOLBAR -> { orbBridge.shrinkToOrb(); yield emitFeedback("● Orb mode", false, null); }
            case FULL_KEYBOARD -> { orbBridge.exitFloatingMode(); yield emitFeedback("⌨ Full keyboard", false, null); }
        };
    }

    private static CommandResult emitFeedback(String label, boolean canUndo, Runnable undoAction) {
        Runnable effectiveUndo = canUndo ? undoAction : null;
        try { orbBridge.showCommandFeedbackPill(label, effectiveUndo); }
        catch (Throwable err) { logWarningSafely("showCommandFeedbackPill failed", err); }
        return new CommandResult(true, label, canUndo, effectiveUndo);
    }

    private static boolean allowsLineBreak(EditorInfo editorInfo) {
        return !RamblerTextPipeline.isSearchBarField(editorInfo)
                && !RamblerTextPipeline.isSingleLineField(editorInfo);
    }

    private static boolean commitLineBreak(InputMethodService service, EditorInfo editorInfo, String text) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        try {
            batchEdit(ic, () -> ic.commitText(text, 1));
            recordDictationCommit(editorInfo, text);
            return true;
        } catch (Throwable err) {
            logWarningSafely("commitLineBreak failed", err);
            return false;
        }
    }

    private static boolean dispatchSendAction(InputMethodService service, Object pcn, EditorInfo editorInfo) {
        int opts = editorInfo != null ? editorInfo.imeOptions : 0;
        int action = opts & EditorInfo.IME_MASK_ACTION;
        boolean supportsDirect = (opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && (action == EditorInfo.IME_ACTION_SEND
                || action == EditorInfo.IME_ACTION_GO
                || action == EditorInfo.IME_ACTION_DONE);
        if (supportsDirect && pcn != null && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, action)) {
            return true;
        }
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        try {
            if (supportsDirect && ic.performEditorAction(action)) return true;
            long now = SystemClock.uptimeMillis();
            ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0));
            ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0));
            return true;
        } catch (Throwable err) {
            logWarningSafely("dispatchSendAction failed", err);
            return false;
        }
    }

    private static boolean dispatchSearchAction(InputMethodService service, Object pcn, int searchAction) {
        int effectiveAction = searchAction == EditorInfo.IME_ACTION_GO
                ? EditorInfo.IME_ACTION_GO : EditorInfo.IME_ACTION_SEARCH;
        if (pcn != null && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, effectiveAction)) return true;
        InputConnection ic = safeInputConnection(service);
        if (ic == null) return false;
        try { return ic.performEditorAction(effectiveAction); }
        catch (Throwable err) {
            logWarningSafely("dispatchSearchAction failed", err);
            return false;
        }
    }

    static String normalizeCommandUtterance(String input) {
        if (input == null || input.isEmpty()) return "";
        String nfc = Normalizer.normalize(input, Normalizer.Form.NFC);
        int start = 0, end = nfc.length();
        while (start < end && isTrimOrSentencePunct(nfc.charAt(start))) start++;
        while (end > start && isTrimOrSentencePunct(nfc.charAt(end - 1))) end--;
        if (start >= end) return "";
        return WHITESPACE_RUN.matcher(nfc.substring(start, end)).replaceAll(" ").toLowerCase(Locale.ROOT);
    }

    private static boolean isTrimOrSentencePunct(char c) {
        return Character.isWhitespace(c) || c == '.' || c == '।' || c == ',' || c == '!';
    }

    static int matchCommittedSuffixLength(String before, String target) {
        if (before == null || before.isEmpty() || target == null || target.isEmpty()) return 0;
        if (before.endsWith(target)) return target.length();
        int trailSpaces = countTrailingHorizontalSpaces(before, 2);
        String beforeNoTrail = trailSpaces > 0 ? before.substring(0, before.length() - trailSpaces) : null;
        if (beforeNoTrail != null && beforeNoTrail.endsWith(target)) return target.length() + trailSpaces;

        String trimmedTarget = target.trim();
        if (!trimmedTarget.isEmpty() && !trimmedTarget.equals(target)) {
            boolean leadSpace = Character.isWhitespace(target.charAt(0));
            int len = matchTrimmedSuffix(before, trimmedTarget, leadSpace, 0);
            if (len > 0) return len;
            if (beforeNoTrail != null) {
                return matchTrimmedSuffix(beforeNoTrail, trimmedTarget, leadSpace, trailSpaces);
            }
        }
        return 0;
    }

    private static int matchTrimmedSuffix(
            String text, String trimmedTarget, boolean targetHadLeadingSpace, int extraTrail) {
        if (!text.endsWith(trimmedTarget)) return 0;
        int len = trimmedTarget.length() + extraTrail;
        if (targetHadLeadingSpace && text.length() > trimmedTarget.length()
                && isHorizontalSpace(text.charAt(text.length() - trimmedTarget.length() - 1))) {
            len++;
        }
        return len;
    }

    private static int countTrailingHorizontalSpaces(String text, int maxCount) {
        int count = 0;
        for (int idx = text.length() - 1; idx >= 0 && count < maxCount && isHorizontalSpace(text.charAt(idx)); idx--) {
            count++;
        }
        return count;
    }

    static int computeDeleteLastWordLength(CharSequence before) {
        if (before == null || before.length() == 0) return 0;
        int len = before.length(), i = len;
        char last = before.charAt(i - 1);
        if (last == '\n' || last == '\r') {
            i--;
            if (last == '\n' && i > 0 && before.charAt(i - 1) == '\r') i--;
            return len - i;
        }
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            if (!isHorizontalSpaceCodePoint(cp)) break;
            i -= Character.charCount(cp);
        }
        if (i == 0) return len;
        if (before.charAt(i - 1) == '\n' || before.charAt(i - 1) == '\r') return len - i;

        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            if (isWordCodePoint(cp) || isHorizontalSpaceCodePoint(cp) || cp == '\n' || cp == '\r') break;
            i -= Character.charCount(cp);
        }
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            int charLen = Character.charCount(cp);
            if (isWordCodePoint(cp)
                    || ((cp == '\'' || cp == '\u2019' || cp == '-')
                            && i - charLen > 0
                            && isWordCodePoint(Character.codePointBefore(before, i - charLen)))) {
                i -= charLen;
            } else {
                break;
            }
        }
        int deleteLen = len - i;
        return deleteLen == 0 ? Character.charCount(Character.codePointBefore(before, len)) : deleteLen;
    }

    static int computeDeleteLastSentenceLength(CharSequence before) {
        if (before == null || before.length() == 0) return 0;
        int len = before.length(), i = len;
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) i--;
        if (i == 0) return len;
        if (before.charAt(i - 1) == '\n') {
            i--;
            if (i > 0 && before.charAt(i - 1) == '\r') i--;
            return len - i;
        }
        while (i > 0 && isSentenceEndPunct(before.charAt(i - 1))) i--;
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) i--;
        while (i > 0) {
            char c = before.charAt(i - 1);
            if (c == '.' || c == '।' || c == '?' || c == '!' || c == '\n') break;
            i--;
        }
        return len - i;
    }

    private static boolean isSentenceEndPunct(char c) {
        return c == '.' || c == '।' || c == '?' || c == '!' || c == '…';
    }

    private static boolean isHorizontalSpace(char c) {
        return c == ' ' || c == '\t' || c == '\u00A0';
    }

    private static boolean isHorizontalSpaceCodePoint(int cp) {
        return cp == ' ' || cp == '\t' || cp == '\u00A0'
                || (cp != '\n' && cp != '\r' && Character.isSpaceChar(cp));
    }

    private static boolean isWordCodePoint(int cp) {
        if (Character.isLetterOrDigit(cp)
                || (cp >= 0x0980 && cp <= 0x09FF && cp != 0x09F7 && cp != 0x09FD)) {
            return true;
        }
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK
                || cp == '\u200D' || cp == '\u200C' || cp == '_';
    }

    private static void logWarningSafely(String message, Throwable err) {
        try { Log.w(TAG, message, err); } catch (Throwable ignored) {}
    }
}
