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
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * True {@link InputConnection}-backed standalone voice command engine (English &amp; Bangla) with
 * per-field bounded Dictation Undo/Redo stacks and fail-closed privacy guards.
 *
 * <p>All commands match the <em>entire</em> normalized utterance only so ordinary prose sentences
 * containing words like "undo", "send", or "clear all" are never intercepted.</p>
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

        public CommandResult(
                boolean handled, String feedbackLabel, boolean canUndo, Runnable undoAction) {
            this.handled = handled;
            this.feedbackLabel = feedbackLabel;
            this.canUndo = canUndo;
            this.undoAction = undoAction;
        }

        public static CommandResult unhandled() {
            return UNHANDLED;
        }
    }

    interface OrbBridge {
        void showCommandFeedbackPill(String label, Runnable undoAction);

        boolean switchLanguageByQuery(Context ctx, String query);

        void expandFromOrb();

        void shrinkToOrb();

        void exitFloatingMode();
    }

    private static final OrbBridge DEFAULT_ORB_BRIDGE = new OrbBridge() {
        @Override
        public void showCommandFeedbackPill(String label, Runnable undoAction) {
            RamblerVoiceOrbRuntime.showCommandFeedbackPill(label, undoAction);
        }

        @Override
        public boolean switchLanguageByQuery(Context ctx, String query) {
            return RamblerVoiceOrbRuntime.switchLanguageByQuery(ctx, query);
        }

        @Override
        public void expandFromOrb() {
            RamblerVoiceOrbRuntime.expandFromOrb();
        }

        @Override
        public void shrinkToOrb() {
            RamblerVoiceOrbRuntime.shrinkToOrb();
        }

        @Override
        public void exitFloatingMode() {
            RamblerVoiceOrbRuntime.exitFloatingMode();
        }
    };

    private static final class UndoEntry {
        final boolean isDeletion;
        final String text;

        UndoEntry(boolean isDeletion, String text) {
            this.isDeletion = isDeletion;
            this.text = text;
        }
    }

    // Command phrase sets (NFC-normalized, lowercase)
    private static final Set<String> CMD_UNDO = normalizedSet(
            "undo", "scratch that", "undo that", "delete that",
            "আনডু", "বাদ দাও", "আগেরটা মুছো", "শেষেরটা মুছো");

    private static final Set<String> CMD_REDO = normalizedSet(
            "redo", "redo that", "রিডু");

    private static final Set<String> CMD_DELETE_WORD = normalizedSet(
            "delete last word", "delete word", "backspace",
            "শেষের শব্দ মুছো", "শেষ শব্দ মুছো", "শেষ শব্দটা মুছো",
            "এক শব্দ মুছো", "আগের শব্দ মুছো", "ডিলিট লাস্ট ওয়ার্ড");

    private static final Set<String> CMD_DELETE_SENTENCE = normalizedSet(
            "delete last sentence", "delete sentence",
            "শেষের লাইন মুছো", "শেষ বাক্য মুছো", "আগের বাক্য মুছো");

    private static final Set<String> CMD_CLEAR_ALL = normalizedSet(
            "clear all", "delete all", "clear text",
            "সব মুছো", "সব মুছে দাও", "সব ডিলিট করো");

    private static final Set<String> CMD_NEW_LINE = normalizedSet(
            "new line", "next line", "নতুন লাইন", "নেক্সট লাইন");

    private static final Set<String> CMD_NEW_PARAGRAPH = normalizedSet(
            "new paragraph", "next paragraph",
            "নতুন প্যারাগ্রাফ", "নেক্সট প্যারাগ্রাফ", "নতুন অনুচ্ছেদ");

    private static final Set<String> CMD_SEND = normalizedSet(
            "send", "send it", "hit send", "send message",
            "পাঠিয়ে দাও", "পাঠাও", "সেন্ড করো", "সেন্ড");

    private static final Set<String> CMD_SEARCH = normalizedSet(
            "search", "hit search", "search it",
            "খুঁজে দাও", "সার্চ করো");

    private static final Set<String> CMD_LANG_BANGLA = normalizedSet(
            "switch to bangla", "bangla keyboard", "bengali keyboard", "বাংলা কিবোর্ড");

    private static final Set<String> CMD_LANG_ENGLISH = normalizedSet(
            "switch to english", "english keyboard", "ইংলিশ কিবোর্ড", "ইংরেজি কিবোর্ড");

    private static final Set<String> CMD_LANG_MIXED = normalizedSet(
            "switch to mixed", "mixed keyboard", "banglish keyboard", "মিক্স কিবোর্ড");

    private static final Set<String> CMD_EXPAND_TOOLBAR = normalizedSet(
            "expand toolbar", "open toolbar", "show toolbar");

    private static final Set<String> CMD_SHRINK_TOOLBAR = normalizedSet(
            "shrink toolbar", "orb mode", "shrink to orb");

    private static final Set<String> CMD_FULL_KEYBOARD = normalizedSet(
            "full keyboard", "show keyboard", "open keyboard");

    private static final Object LOCK = new Object();
    private static String activeFieldFingerprint;
    private static final Deque<UndoEntry> UNDO_STACK = new ArrayDeque<UndoEntry>(MAX_UNDO_DEPTH);
    private static final Deque<UndoEntry> REDO_STACK = new ArrayDeque<UndoEntry>(MAX_UNDO_DEPTH);
    private static String lastClearedSnapshot;
    private static volatile OrbBridge orbBridge = DEFAULT_ORB_BRIDGE;

    private RamblerVoiceCommandRuntime() {
    }

    static void setOrbBridgeForTesting(OrbBridge bridge) {
        orbBridge = bridge != null ? bridge : DEFAULT_ORB_BRIDGE;
    }

    static void resetForTesting() {
        synchronized (LOCK) {
            clearStateLocked();
        }
        orbBridge = DEFAULT_ORB_BRIDGE;
    }

    private static void clearStateLocked() {
        activeFieldFingerprint = null;
        UNDO_STACK.clear();
        REDO_STACK.clear();
        lastClearedSnapshot = null;
    }

    private static boolean isBlockedField(EditorInfo info) {
        if (info == null || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            return true;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_NUMBER;
    }

    private static String fieldFingerprint(EditorInfo info) {
        if (info == null) {
            return null;
        }
        String pkg = info.packageName != null ? info.packageName : "";
        String fieldName = info.fieldName != null ? info.fieldName : "";
        String hint = info.hintText != null ? info.hintText.toString() : "";
        String label = info.label != null ? info.label.toString() : "";
        return pkg + "|" + info.fieldId + "|" + info.inputType
                + "|" + fieldName + "|" + hint + "|" + label;
    }

    /**
     * Tracks the active editor field and wipes per-field dictation undo/redo stacks whenever the
     * user moves to a different field or into a sensitive/incognito/unknown/numeric field.
     */
    public static void onEditorFieldChanged(EditorInfo info) {
        synchronized (LOCK) {
            if (isBlockedField(info)) {
                clearStateLocked();
                return;
            }
            String fp = fieldFingerprint(info);
            if (activeFieldFingerprint == null || !activeFieldFingerprint.equals(fp)) {
                UNDO_STACK.clear();
                REDO_STACK.clear();
                lastClearedSnapshot = null;
                activeFieldFingerprint = fp;
            }
        }
    }

    /**
     * Records a committed dictation span on the active field's bounded undo stack (max 10).
     * Fail-closed on sensitive, incognito, numeric/OTP, or null {@link EditorInfo}.
     */
    public static void recordDictationCommit(EditorInfo info, String committedText) {
        if (isBlockedField(info)) {
            onEditorFieldChanged(info);
            return;
        }
        if (committedText == null || committedText.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            String fp = fieldFingerprint(info);
            if (activeFieldFingerprint == null || !activeFieldFingerprint.equals(fp)) {
                UNDO_STACK.clear();
                REDO_STACK.clear();
                lastClearedSnapshot = null;
                activeFieldFingerprint = fp;
            }
            pushBoundedLocked(UNDO_STACK, new UndoEntry(false, committedText));
            REDO_STACK.clear();
            lastClearedSnapshot = null;
        }
    }

    private static void pushBoundedLocked(Deque<UndoEntry> stack, UndoEntry entry) {
        while (stack.size() >= MAX_UNDO_DEPTH) {
            stack.removeLast();
        }
        stack.addFirst(entry);
    }

    private static boolean hasClearedSnapshot() {
        synchronized (LOCK) {
            return lastClearedSnapshot != null && !lastClearedSnapshot.isEmpty();
        }
    }

    private static InputConnection safeInputConnection(InputMethodService service) {
        if (service == null) {
            return null;
        }
        if (RamblerTextPipeline.isManualIncognitoActive()) {
            synchronized (LOCK) {
                clearStateLocked();
            }
            return null;
        }
        try {
            EditorInfo liveInfo = service.getCurrentInputEditorInfo();
            if (isBlockedField(liveInfo)) {
                onEditorFieldChanged(liveInfo);
                return null;
            }
            onEditorFieldChanged(liveInfo);
            return service.getCurrentInputConnection();
        } catch (Throwable err) {
            logWarningSafely("Failed to obtain InputConnection", err);
            return null;
        }
    }

    /**
     * Undoes the most recent dictation commit (or restores the last deleted word/sentence/clear-all
     * snapshot). Verifies the expected text is actually at the cursor via
     * {@link InputConnection#getTextBeforeCursor(int, int)} before deleting.
     */
    public static boolean undoLastDictation(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        if (hasClearedSnapshot()) {
            return restoreClearedText(service);
        }
        UndoEntry entry;
        synchronized (LOCK) {
            entry = UNDO_STACK.peekFirst();
        }
        if (entry == null || entry.text == null || entry.text.isEmpty()) {
            return false;
        }
        try {
            if (entry.isDeletion) {
                ic.beginBatchEdit();
                try {
                    ic.finishComposingText();
                    ic.commitText(entry.text, 1);
                } finally {
                    ic.endBatchEdit();
                }
                synchronized (LOCK) {
                    if (UNDO_STACK.peekFirst() == entry) {
                        UNDO_STACK.removeFirst();
                    }
                    pushBoundedLocked(REDO_STACK, entry);
                }
                return true;
            }

            CharSequence beforeCs = ic.getTextBeforeCursor(
                    entry.text.length() + UNDO_CURSOR_EXTRA_CHARS, 0);
            if (beforeCs == null || beforeCs.length() == 0) {
                return false;
            }
            String before = beforeCs.toString();
            int deleteLen = matchCommittedSuffixLength(before, entry.text);
            if (deleteLen <= 0 || deleteLen > before.length()) {
                return false;
            }
            String actualDeleted = before.substring(before.length() - deleteLen);
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.deleteSurroundingText(deleteLen, 0);
            } finally {
                ic.endBatchEdit();
            }
            synchronized (LOCK) {
                if (UNDO_STACK.peekFirst() == entry) {
                    UNDO_STACK.removeFirst();
                }
                pushBoundedLocked(REDO_STACK, new UndoEntry(false, actualDeleted));
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("undoLastDictation failed", err);
            return false;
        }
    }

    /**
     * Redoes the most recently undone dictation commit (or re-deletes a restored deletion).
     */
    public static boolean redoLastDictation(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        UndoEntry entry;
        synchronized (LOCK) {
            entry = REDO_STACK.peekFirst();
        }
        if (entry == null || entry.text == null || entry.text.isEmpty()) {
            return false;
        }
        try {
            if (entry.isDeletion) {
                CharSequence beforeCs = ic.getTextBeforeCursor(
                        entry.text.length() + UNDO_CURSOR_EXTRA_CHARS, 0);
                if (beforeCs == null || beforeCs.length() == 0) {
                    return false;
                }
                String before = beforeCs.toString();
                int deleteLen = matchCommittedSuffixLength(before, entry.text);
                if (deleteLen <= 0 || deleteLen > before.length()) {
                    return false;
                }
                String deleted = before.substring(before.length() - deleteLen);
                ic.beginBatchEdit();
                try {
                    ic.finishComposingText();
                    ic.deleteSurroundingText(deleteLen, 0);
                } finally {
                    ic.endBatchEdit();
                }
                synchronized (LOCK) {
                    if (REDO_STACK.peekFirst() == entry) {
                        REDO_STACK.removeFirst();
                    }
                    pushBoundedLocked(UNDO_STACK, new UndoEntry(true, deleted));
                    lastClearedSnapshot = null;
                }
                return true;
            }

            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.commitText(entry.text, 1);
            } finally {
                ic.endBatchEdit();
            }
            synchronized (LOCK) {
                if (REDO_STACK.peekFirst() == entry) {
                    REDO_STACK.removeFirst();
                }
                pushBoundedLocked(UNDO_STACK, entry);
                lastClearedSnapshot = null;
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("redoLastDictation failed", err);
            return false;
        }
    }

    /**
     * Deletes the last word before the cursor (plus any trailing horizontal whitespace and
     * punctuation), handling Unicode Bengali ({@code U+0980..U+09FF}), combining marks
     * ({@code \p{M}}), ZWJ/ZWNJ conjuncts, Latin, and digits cleanly. Undo restores the deleted
     * text.
     */
    public static boolean deleteLastWord(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            CharSequence beforeCs = ic.getTextBeforeCursor(WORD_LOOKBACK_CHARS, 0);
            if (beforeCs == null || beforeCs.length() == 0) {
                return false;
            }
            String before = beforeCs.toString();
            int deleteLen = computeDeleteLastWordLength(before);
            if (deleteLen <= 0 || deleteLen > before.length()) {
                return false;
            }
            String deleted = before.substring(before.length() - deleteLen);
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.deleteSurroundingText(deleteLen, 0);
            } finally {
                ic.endBatchEdit();
            }
            synchronized (LOCK) {
                pushBoundedLocked(UNDO_STACK, new UndoEntry(true, deleted));
                REDO_STACK.clear();
                lastClearedSnapshot = null;
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("deleteLastWord failed", err);
            return false;
        }
    }

    /**
     * Deletes back to the previous sentence boundary ({@code .}, {@code ।}, {@code ?}, {@code !},
     * or {@code \n}), saving the deleted text on the undo stack so Undo restores it cleanly.
     */
    public static boolean deleteLastSentence(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            CharSequence beforeCs = ic.getTextBeforeCursor(SENTENCE_LOOKBACK_CHARS, 0);
            if (beforeCs == null || beforeCs.length() == 0) {
                return false;
            }
            String before = beforeCs.toString();
            int deleteLen = computeDeleteLastSentenceLength(before);
            if (deleteLen <= 0 || deleteLen > before.length()) {
                return false;
            }
            String deleted = before.substring(before.length() - deleteLen);
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.deleteSurroundingText(deleteLen, 0);
            } finally {
                ic.endBatchEdit();
            }
            synchronized (LOCK) {
                pushBoundedLocked(UNDO_STACK, new UndoEntry(true, deleted));
                REDO_STACK.clear();
                lastClearedSnapshot = null;
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("deleteLastSentence failed", err);
            return false;
        }
    }

    /**
     * Clears the entire active editor field while snapshotting its full text so
     * {@link #restoreClearedText(InputMethodService)} (or Undo) can restore it cleanly.
     */
    public static boolean clearAllWithUndo(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            ExtractedText extracted = null;
            try {
                extracted = ic.getExtractedText(new ExtractedTextRequest(), 0);
            } catch (Throwable ignored) {
                extracted = null;
            }

            if (extracted != null && extracted.text != null) {
                String fullText = extracted.text.toString();
                if (fullText.isEmpty()) {
                    return false;
                }
                ic.beginBatchEdit();
                try {
                    ic.finishComposingText();
                    boolean selectedAll = ic.setSelection(0, fullText.length());
                    if (selectedAll) {
                        ic.commitText("", 1);
                    } else {
                        CharSequence b = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                        CharSequence a = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
                        int bLen = b != null ? b.length() : 0;
                        int aLen = a != null ? a.length() : 0;
                        if (bLen > 0 || aLen > 0) {
                            ic.deleteSurroundingText(bLen, aLen);
                        }
                    }
                } finally {
                    ic.endBatchEdit();
                }
                synchronized (LOCK) {
                    lastClearedSnapshot = fullText;
                    REDO_STACK.clear();
                }
                return true;
            }

            // Fallback when getExtractedText is unsupported (e.g. WebViews / custom editors)
            CharSequence beforeCs = ic.getTextBeforeCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
            CharSequence selectedCs = ic.getSelectedText(0);
            CharSequence afterCs = ic.getTextAfterCursor(CLEAR_FALLBACK_LOOKAROUND_CHARS, 0);
            String beforeStr = beforeCs != null ? beforeCs.toString() : "";
            String selectedStr = selectedCs != null ? selectedCs.toString() : "";
            String afterStr = afterCs != null ? afterCs.toString() : "";
            String fullText = beforeStr + selectedStr + afterStr;
            if (fullText.isEmpty()) {
                return false;
            }
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                if (!selectedStr.isEmpty()) {
                    ic.commitText("", 1);
                }
                if (!beforeStr.isEmpty() || !afterStr.isEmpty()) {
                    ic.deleteSurroundingText(beforeStr.length(), afterStr.length());
                }
            } finally {
                ic.endBatchEdit();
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

    /** Restores text previously cleared by {@link #clearAllWithUndo(InputMethodService)}. */
    public static boolean restoreClearedText(InputMethodService service) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        String snapshot;
        synchronized (LOCK) {
            snapshot = lastClearedSnapshot;
            if (snapshot == null || snapshot.isEmpty()) {
                return false;
            }
            lastClearedSnapshot = null;
        }
        try {
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.commitText(snapshot, 1);
            } finally {
                ic.endBatchEdit();
            }
            return true;
        } catch (Throwable err) {
            logWarningSafely("restoreClearedText failed", err);
            synchronized (LOCK) {
                if (lastClearedSnapshot == null) {
                    lastClearedSnapshot = snapshot;
                }
            }
            return false;
        }
    }

    /**
     * Evaluates whether a dictated utterance is an exact standalone English or Bangla voice command
     * and executes it directly against the active {@link InputConnection} / Orb runtime.
     */
    public static CommandResult tryExecuteStandaloneCommand(
            Context ctx,
            InputMethodService service,
            Object pcn,
            EditorInfo editorInfo,
            String rawText,
            String postBanglaText) {
        if (ctx == null) {
            return CommandResult.unhandled();
        }
        if (!RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(ctx)) {
            return CommandResult.unhandled();
        }
        if (isBlockedField(editorInfo)) {
            onEditorFieldChanged(editorInfo);
            return CommandResult.unhandled();
        }
        onEditorFieldChanged(editorInfo);

        String rawNorm = normalizeCommandUtterance(rawText);
        String postNorm = normalizeCommandUtterance(postBanglaText);
        if (rawNorm.isEmpty() && postNorm.isEmpty()) {
            return CommandResult.unhandled();
        }

        // 1. Undo / Scratch that
        if (matchesAny(CMD_UNDO, rawNorm, postNorm)) {
            boolean undone = hasClearedSnapshot()
                    ? restoreClearedText(service)
                    : undoLastDictation(service);
            if (!undone) {
                return CommandResult.unhandled();
            }
            return emitFeedback("↩ Undid", false, null);
        }

        // 2. Redo
        if (matchesAny(CMD_REDO, rawNorm, postNorm)) {
            if (!redoLastDictation(service)) {
                return CommandResult.unhandled();
            }
            Runnable undoRedo = service != null ? () -> undoLastDictation(service) : null;
            return emitFeedback("↪ Redid", undoRedo != null, undoRedo);
        }

        // 3. Delete last word
        if (matchesAny(CMD_DELETE_WORD, rawNorm, postNorm)) {
            if (!deleteLastWord(service)) {
                return CommandResult.unhandled();
            }
            Runnable undoDelete = service != null ? () -> undoLastDictation(service) : null;
            return emitFeedback("⌫ Deleted word", undoDelete != null, undoDelete);
        }

        // 4. Delete last sentence (undoable)
        if (matchesAny(CMD_DELETE_SENTENCE, rawNorm, postNorm)) {
            if (!deleteLastSentence(service)) {
                return CommandResult.unhandled();
            }
            Runnable undoDelete = service != null ? () -> undoLastDictation(service) : null;
            return emitFeedback("⌫ Deleted sentence", undoDelete != null, undoDelete);
        }

        // 5. Clear all (undoable via restoreClearedText)
        if (matchesAny(CMD_CLEAR_ALL, rawNorm, postNorm)) {
            if (!clearAllWithUndo(service)) {
                return CommandResult.unhandled();
            }
            Runnable undoClear = service != null ? () -> restoreClearedText(service) : null;
            return emitFeedback("🗑 Cleared", undoClear != null, undoClear);
        }

        // 6. New line / New paragraph (only when !isSearchBar and multiline allowed)
        if (matchesAny(CMD_NEW_LINE, rawNorm, postNorm)) {
            if (!allowsLineBreak(editorInfo)) {
                return CommandResult.unhandled();
            }
            if (!commitLineBreak(service, editorInfo, "\n")) {
                return CommandResult.unhandled();
            }
            Runnable undoNewLine = service != null ? () -> undoLastDictation(service) : null;
            return emitFeedback("↵ New line", undoNewLine != null, undoNewLine);
        }
        if (matchesAny(CMD_NEW_PARAGRAPH, rawNorm, postNorm)) {
            if (!allowsLineBreak(editorInfo)) {
                return CommandResult.unhandled();
            }
            if (!commitLineBreak(service, editorInfo, "\n\n")) {
                return CommandResult.unhandled();
            }
            Runnable undoParagraph = service != null ? () -> undoLastDictation(service) : null;
            return emitFeedback("¶ New paragraph", undoParagraph != null, undoParagraph);
        }

        // 7. Send
        if (matchesAny(CMD_SEND, rawNorm, postNorm)) {
            if (!dispatchSendAction(service, pcn, editorInfo)) {
                return CommandResult.unhandled();
            }
            return emitFeedback("➤ Sent", false, null);
        }

        // 8. Search (only when editor supports search!)
        if (matchesAny(CMD_SEARCH, rawNorm, postNorm)) {
            int searchAction = RamblerTextPipeline.supportedSearchBarAction(editorInfo);
            if (searchAction == 0) {
                return CommandResult.unhandled();
            }
            if (!dispatchSearchAction(service, pcn, searchAction)) {
                return CommandResult.unhandled();
            }
            return emitFeedback("🔍 Search", false, null);
        }

        // 9. Language voice control
        if (matchesAny(CMD_LANG_BANGLA, rawNorm, postNorm)) {
            if (!orbBridge.switchLanguageByQuery(ctx, "bn")) {
                return CommandResult.unhandled();
            }
            return emitFeedback("🌐 বাংলা", false, null);
        }
        if (matchesAny(CMD_LANG_ENGLISH, rawNorm, postNorm)) {
            if (!orbBridge.switchLanguageByQuery(ctx, "en")) {
                return CommandResult.unhandled();
            }
            return emitFeedback("🌐 English", false, null);
        }
        if (matchesAny(CMD_LANG_MIXED, rawNorm, postNorm)) {
            if (!orbBridge.switchLanguageByQuery(ctx, "mixed")) {
                return CommandResult.unhandled();
            }
            return emitFeedback("🌐 Mixed", false, null);
        }

        // 10. Orb & Toolbar voice control
        if (matchesAny(CMD_EXPAND_TOOLBAR, rawNorm, postNorm)) {
            orbBridge.expandFromOrb();
            return emitFeedback("⤢ Expanded", false, null);
        }
        if (matchesAny(CMD_SHRINK_TOOLBAR, rawNorm, postNorm)) {
            orbBridge.shrinkToOrb();
            return emitFeedback("● Orb mode", false, null);
        }
        if (matchesAny(CMD_FULL_KEYBOARD, rawNorm, postNorm)) {
            orbBridge.exitFloatingMode();
            return emitFeedback("⌨ Full keyboard", false, null);
        }

        return CommandResult.unhandled();
    }

    private static CommandResult emitFeedback(String label, boolean canUndo, Runnable undoAction) {
        try {
            orbBridge.showCommandFeedbackPill(label, canUndo ? undoAction : null);
        } catch (Throwable err) {
            logWarningSafely("showCommandFeedbackPill failed", err);
        }
        return new CommandResult(true, label, canUndo, canUndo ? undoAction : null);
    }

    private static boolean allowsLineBreak(EditorInfo editorInfo) {
        return !RamblerTextPipeline.isSearchBarField(editorInfo)
                && !RamblerTextPipeline.isSingleLineField(editorInfo);
    }

    private static boolean commitLineBreak(
            InputMethodService service, EditorInfo editorInfo, String text) {
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.commitText(text, 1);
            } finally {
                ic.endBatchEdit();
            }
            recordDictationCommit(editorInfo, text);
            return true;
        } catch (Throwable err) {
            logWarningSafely("commitLineBreak failed", err);
            return false;
        }
    }

    private static boolean dispatchSendAction(
            InputMethodService service, Object pcn, EditorInfo editorInfo) {
        int opts = editorInfo != null ? editorInfo.imeOptions : 0;
        boolean noEnter = (opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        int action = opts & EditorInfo.IME_MASK_ACTION;
        boolean supportsDirectAction = !noEnter
                && (action == EditorInfo.IME_ACTION_SEND
                        || action == EditorInfo.IME_ACTION_GO
                        || action == EditorInfo.IME_ACTION_DONE);
        if (supportsDirectAction
                && pcn != null
                && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, action)) {
            return true;
        }
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            if (supportsDirectAction && ic.performEditorAction(action)) {
                return true;
            }
            long now = SystemClock.uptimeMillis();
            ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER, 0));
            ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER, 0));
            return true;
        } catch (Throwable err) {
            logWarningSafely("dispatchSendAction failed", err);
            return false;
        }
    }

    private static boolean dispatchSearchAction(
            InputMethodService service, Object pcn, int searchAction) {
        int effectiveAction = searchAction == EditorInfo.IME_ACTION_GO
                ? EditorInfo.IME_ACTION_GO
                : EditorInfo.IME_ACTION_SEARCH;
        if (pcn != null
                && RamblerTextPipeline.dispatchVoiceCommandImeAction(pcn, effectiveAction)) {
            return true;
        }
        InputConnection ic = safeInputConnection(service);
        if (ic == null) {
            return false;
        }
        try {
            return ic.performEditorAction(effectiveAction);
        } catch (Throwable err) {
            logWarningSafely("dispatchSearchAction failed", err);
            return false;
        }
    }

    static String normalizeCommandUtterance(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String nfc = Normalizer.normalize(input, Normalizer.Form.NFC);
        int start = 0;
        int end = nfc.length();
        while (start < end && isTrimOrSentencePunct(nfc.charAt(start))) {
            start++;
        }
        while (end > start && isTrimOrSentencePunct(nfc.charAt(end - 1))) {
            end--;
        }
        if (start >= end) {
            return "";
        }
        String core = nfc.substring(start, end);
        return WHITESPACE_RUN.matcher(core).replaceAll(" ").toLowerCase(Locale.ROOT);
    }

    private static boolean isTrimOrSentencePunct(char c) {
        return Character.isWhitespace(c)
                || c == '.'
                || c == '।'
                || c == ','
                || c == '!';
    }

    private static boolean matchesAny(Set<String> commandSet, String rawNorm, String postNorm) {
        return (!rawNorm.isEmpty() && commandSet.contains(rawNorm))
                || (!postNorm.isEmpty() && commandSet.contains(postNorm));
    }

    private static Set<String> normalizedSet(String... phrases) {
        Set<String> set = new HashSet<String>(phrases.length * 2);
        for (String phrase : phrases) {
            String norm = normalizeCommandUtterance(phrase);
            if (!norm.isEmpty()) {
                set.add(norm);
            }
        }
        return Collections.unmodifiableSet(set);
    }

    /**
     * Verifies whether {@code target} appears at the end of {@code before}, tolerating up to 2
     * trailing horizontal spaces or leading/trailing whitespace differences introduced by Gboard.
     * Returns the exact number of characters to delete before the cursor, or {@code 0} if the
     * cursor text does not match.
     */
    static int matchCommittedSuffixLength(String before, String target) {
        if (before == null || before.isEmpty() || target == null || target.isEmpty()) {
            return 0;
        }
        // 1. Exact match right at cursor
        if (before.endsWith(target)) {
            return target.length();
        }
        // 2. Trailing horizontal space(s) added after commit (e.g. "Hello world ")
        int trailSpaces = countTrailingHorizontalSpaces(before, 2);
        if (trailSpaces > 0) {
            String beforeNoTrail = before.substring(0, before.length() - trailSpaces);
            if (beforeNoTrail.endsWith(target)) {
                return target.length() + trailSpaces;
            }
        }
        // 3. Target itself had leading/trailing space that Gboard normalized away at field start/end
        String trimmedTarget = target.trim();
        if (!trimmedTarget.isEmpty() && !trimmedTarget.equals(target)) {
            boolean targetHadLeadingSpace = Character.isWhitespace(target.charAt(0));
            if (before.endsWith(trimmedTarget)) {
                int len = trimmedTarget.length();
                if (targetHadLeadingSpace
                        && before.length() > len
                        && isHorizontalSpace(before.charAt(before.length() - len - 1))) {
                    len++;
                }
                return len;
            }
            if (trailSpaces > 0) {
                String beforeNoTrail = before.substring(0, before.length() - trailSpaces);
                if (beforeNoTrail.endsWith(trimmedTarget)) {
                    int len = trimmedTarget.length() + trailSpaces;
                    if (targetHadLeadingSpace
                            && beforeNoTrail.length() > trimmedTarget.length()
                            && isHorizontalSpace(
                                    beforeNoTrail.charAt(
                                            beforeNoTrail.length() - trimmedTarget.length() - 1))) {
                        len++;
                    }
                    return len;
                }
            }
        }
        return 0;
    }

    private static int countTrailingHorizontalSpaces(String text, int maxCount) {
        int count = 0;
        int idx = text.length() - 1;
        while (idx >= 0 && count < maxCount && isHorizontalSpace(text.charAt(idx))) {
            count++;
            idx--;
        }
        return count;
    }

    static int computeDeleteLastWordLength(CharSequence before) {
        if (before == null || before.length() == 0) {
            return 0;
        }
        int len = before.length();
        int i = len;

        // If cursor is right after a newline, remove just that newline (or CRLF).
        if (before.charAt(i - 1) == '\n' || before.charAt(i - 1) == '\r') {
            if (before.charAt(i - 1) == '\n') {
                i--;
                if (i > 0 && before.charAt(i - 1) == '\r') {
                    i--;
                }
            } else {
                i--;
            }
            return len - i;
        }

        // 1. Skip trailing horizontal whitespace.
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            if (!isHorizontalSpaceCodePoint(cp)) {
                break;
            }
            i -= Character.charCount(cp);
        }
        if (i == 0) {
            return len;
        }
        if (before.charAt(i - 1) == '\n' || before.charAt(i - 1) == '\r') {
            return len - i;
        }

        // 2. Skip trailing punctuation attached to the word (., !, ?, ।, etc.).
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            if (isWordCodePoint(cp) || isHorizontalSpaceCodePoint(cp) || cp == '\n' || cp == '\r') {
                break;
            }
            i -= Character.charCount(cp);
        }

        // 3. Consume the last word (Unicode letters/digits + Bengali + combining marks \p{M} + ZWJ).
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            int charLen = Character.charCount(cp);
            if (isWordCodePoint(cp)) {
                i -= charLen;
            } else if ((cp == '\'' || cp == '\u2019' || cp == '-')
                    && i - charLen > 0
                    && isWordCodePoint(Character.codePointBefore(before, i - charLen))) {
                i -= charLen;
            } else {
                break;
            }
        }

        int deleteLen = len - i;
        if (deleteLen == 0) {
            return Character.charCount(Character.codePointBefore(before, len));
        }
        return deleteLen;
    }

    static int computeDeleteLastSentenceLength(CharSequence before) {
        if (before == null || before.length() == 0) {
            return 0;
        }
        int len = before.length();
        int i = len;

        // 1. Skip trailing horizontal whitespace.
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) {
            i--;
        }
        if (i == 0) {
            return len;
        }
        // If only a newline sits before the cursor, delete that newline cleanly.
        if (before.charAt(i - 1) == '\n') {
            i--;
            if (i > 0 && before.charAt(i - 1) == '\r') {
                i--;
            }
            return len - i;
        }

        // 2. Skip trailing sentence-ending punctuation belonging to the sentence being deleted.
        while (i > 0 && isSentenceEndPunct(before.charAt(i - 1))) {
            i--;
        }
        // Skip optional spaces right before that trailing punctuation.
        while (i > 0 && isHorizontalSpace(before.charAt(i - 1))) {
            i--;
        }

        // 3. Walk back to the previous sentence boundary (., ।, ?, !, \n).
        while (i > 0) {
            char c = before.charAt(i - 1);
            if (c == '.' || c == '।' || c == '?' || c == '!' || c == '\n') {
                break;
            }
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
        if (Character.isLetterOrDigit(cp)) {
            return true;
        }
        if (cp >= 0x0980 && cp <= 0x09FF && cp != 0x09F7 && cp != 0x09FD) {
            // Bengali Unicode block (letters, digits, vowel signs, hasanta, nukta)
            return true;
        }
        int type = Character.getType(cp);
        if (type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK) {
            return true;
        }
        return cp == '\u200D' || cp == '\u200C' || cp == '_';
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Voice command errors must never disrupt Gboard.
        }
    }
}
