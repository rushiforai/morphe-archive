package dev.arch.gboardairewrite;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.SurroundingText;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tracks Gboard's active {@link InputMethodService} lifecycle and provides race-safe full-field
 * text capture and atomic replacement via {@link InputConnection}.
 */
public final class AiRewriteSessionManager {
    private static final String TAG = "GboardAiRewrite";
    private static final int MAX_SURROUNDING_WINDOW = 16384;

    private static final Object LOCK = new Object();
    private static final AtomicLong REQUEST_SEQ = new AtomicLong(0L);
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static long sessionGeneration = 0L;
    private static long activeRequestId = 0L;
    private static LastRewriteRecord lastRewriteRecord;

    public static final class LastRewriteRecord {
        public final String originalText;
        public final String rewrittenText;
        public final String targetPackage;
        public final long timestampMs;

        LastRewriteRecord(
                String originalText,
                String rewrittenText,
                String targetPackage,
                long timestampMs) {
            this.originalText = originalText;
            this.rewrittenText = rewrittenText;
            this.targetPackage = targetPackage;
            this.timestampMs = timestampMs;
        }
    }

    public static final class UndoResult {
        public final boolean ok;
        public final String errorMessage;

        private UndoResult(boolean ok, String errorMessage) {
            this.ok = ok;
            this.errorMessage = errorMessage;
        }

        static UndoResult ok() {
            return new UndoResult(true, null);
        }

        static UndoResult fail(String message) {
            return new UndoResult(false, message);
        }
    }

    public static final class TextSnapshot {
        public final long generation;
        public final long requestId;
        public final InputConnection connection;
        public final EditorInfo editorInfo;
        public final String fullText;
        public final int beforeLength;
        public final int selectedLength;
        public final int afterLength;

        TextSnapshot(
                long generation,
                long requestId,
                InputConnection connection,
                EditorInfo editorInfo,
                String fullText,
                int beforeLength,
                int selectedLength,
                int afterLength) {
            this.generation = generation;
            this.requestId = requestId;
            this.connection = connection;
            this.editorInfo = editorInfo;
            this.fullText = fullText;
            this.beforeLength = beforeLength;
            this.selectedLength = selectedLength;
            this.afterLength = afterLength;
        }
    }

    public static final class CaptureResult {
        public final TextSnapshot snapshot;
        public final String errorMessage;

        private CaptureResult(TextSnapshot snapshot, String errorMessage) {
            this.snapshot = snapshot;
            this.errorMessage = errorMessage;
        }

        public static CaptureResult ok(TextSnapshot snapshot) {
            return new CaptureResult(snapshot, null);
        }

        public static CaptureResult fail(String message) {
            return new CaptureResult(null, message);
        }
    }

    private AiRewriteSessionManager() {
    }

    public static void onStartInputView(Object receiver, EditorInfo editorInfo) {
        try {
            if (receiver instanceof InputMethodService ims) {
                synchronized (LOCK) {
                    sessionGeneration++;
                    activeRequestId = 0L;
                    serviceRef = new WeakReference<>(ims);
                }
                OneTapRewriteButtonController.onInputViewStarted(ims, editorInfo);
                RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(ims);
            }
        } catch (Throwable err) {
            Log.w(TAG, "onStartInputView failed", err);
        }
    }

    public static void onInputChanged() {
        synchronized (LOCK) {
            sessionGeneration++;
            activeRequestId = 0L;
        }
        NativeRewriteBridge.cancelInFlight();
        OneTapRewriteButtonController.ensureAttached();
    }

    public static void onInputEnded() {
        synchronized (LOCK) {
            sessionGeneration++;
            activeRequestId = 0L;
        }
        NativeRewriteBridge.cancelInFlight();
        OneTapRewriteButtonController.onInputEnded();
    }

    public static void onServiceDestroyed(Object receiver) {
        InputMethodService current;
        synchronized (LOCK) {
            current = serviceRef.get();
            if (current == null || current == receiver) {
                sessionGeneration++;
                activeRequestId = 0L;
                serviceRef.clear();
            }
        }
        NativeRewriteBridge.cancelInFlight();
        OneTapRewriteButtonController.onServiceDestroyed();
    }

    public static Context activeContext() {
        synchronized (LOCK) {
            return serviceRef.get();
        }
    }

    public static InputMethodService activeService() {
        synchronized (LOCK) {
            return serviceRef.get();
        }
    }

    public static boolean isRewriteAvailableForEditor(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int inputClass = info.inputType & InputType.TYPE_MASK_CLASS;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (inputClass == InputType.TYPE_CLASS_TEXT) {
            if (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                return false;
            }
        } else if (inputClass == InputType.TYPE_CLASS_NUMBER
                && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) {
            return false;
        }
        return true;
    }

    public static boolean isRequestActive() {
        synchronized (LOCK) {
            return activeRequestId != 0L;
        }
    }

    public static void clearActiveRequest(long requestId) {
        synchronized (LOCK) {
            if (activeRequestId == requestId) {
                activeRequestId = 0L;
            }
        }
    }

    public static CaptureResult captureFullText() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return CaptureResult.fail("Must capture text on main thread");
        }
        final InputMethodService service;
        final long gen;
        synchronized (LOCK) {
            service = serviceRef.get();
            gen = sessionGeneration;
        }
        if (service == null) {
            return CaptureResult.fail("Keyboard session unavailable");
        }
        EditorInfo info = service.getCurrentInputEditorInfo();
        if (!isRewriteAvailableForEditor(info)) {
            return CaptureResult.fail("AI Rewrite disabled in password or non-text fields");
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            return CaptureResult.fail("No active text field");
        }

        ReadOutcome read = readFullTextFromConnection(ic);
        if (read.truncated) {
            return CaptureResult.fail("Text is too long to rewrite safely");
        }
        if (read.fullText == null || read.fullText.trim().isEmpty()) {
            return CaptureResult.fail("Type some text first");
        }
        if (read.fullText.length() > PromptBuilder.MAX_INPUT_CHARS) {
            return CaptureResult.fail(
                    "Text exceeds " + PromptBuilder.MAX_INPUT_CHARS + " character limit");
        }

        long reqId = REQUEST_SEQ.incrementAndGet();
        synchronized (LOCK) {
            if (sessionGeneration != gen || serviceRef.get() != service) {
                return CaptureResult.fail("Input field changed");
            }
            activeRequestId = reqId;
        }
        return CaptureResult.ok(new TextSnapshot(
                gen,
                reqId,
                ic,
                info,
                read.fullText,
                read.beforeLength,
                read.selectedLength,
                read.afterLength));
    }

    public static boolean isSnapshotStillValid(TextSnapshot snapshot) {
        if (snapshot == null) {
            return false;
        }
        synchronized (LOCK) {
            InputMethodService service = serviceRef.get();
            return service != null
                    && snapshot.generation == sessionGeneration
                    && snapshot.requestId == activeRequestId
                    && service.getCurrentInputConnection() == snapshot.connection;
        }
    }

    public static boolean applyRewriteResult(TextSnapshot snapshot, String rewritten) {
        if (Looper.myLooper() != Looper.getMainLooper() || snapshot == null || rewritten == null) {
            Log.w(TAG, "applyRewriteResult rejected: invalid arguments or thread");
            return false;
        }
        if (!isSnapshotStillValid(snapshot)) {
            Log.w(TAG, "applyRewriteResult rejected: snapshot no longer valid (gen/req/ic mismatch)");
            return false;
        }
        InputConnection ic = snapshot.connection;
        if (ic == null) {
            return false;
        }
        ReadOutcome current = readFullTextFromConnection(ic);
        if (current.truncated || current.fullText == null) {
            Log.w(TAG, "applyRewriteResult rejected: current text truncated or null");
            return false;
        }
        if (!current.fullText.equals(snapshot.fullText)) {
            // Some editors add/strip a trailing newline or finish composing; accept if trimmed matches.
            if (!current.fullText.trim().equals(snapshot.fullText.trim())) {
                Log.w(TAG, "applyRewriteResult rejected: text changed mid-request (origLen="
                        + snapshot.fullText.length() + ", curLen=" + current.fullText.length() + ")");
                return false;
            }
        }
        boolean replaced = replaceAllText(ic, current, rewritten);
        if (replaced) {
            String pkg = snapshot.editorInfo != null ? snapshot.editorInfo.packageName : null;
            synchronized (LOCK) {
                lastRewriteRecord = new LastRewriteRecord(
                        snapshot.fullText,
                        rewritten,
                        pkg,
                        SystemClock.elapsedRealtime());
            }
        }
        return replaced;
    }

    public static LastRewriteRecord peekUndoRecord() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return null;
        }
        final InputMethodService service;
        final LastRewriteRecord record;
        synchronized (LOCK) {
            service = serviceRef.get();
            record = lastRewriteRecord;
        }
        if (service == null || record == null) {
            return null;
        }
        InputConnection ic = service.getCurrentInputConnection();
        EditorInfo info = service.getCurrentInputEditorInfo();
        if (ic == null || !isRewriteAvailableForEditor(info)) {
            return null;
        }
        if (record.targetPackage != null
                && info != null
                && info.packageName != null
                && !record.targetPackage.equals(info.packageName)) {
            return null;
        }
        ReadOutcome current = readFullTextFromConnection(ic);
        if (current.truncated || current.fullText == null) {
            return null;
        }
        if (!current.fullText.equals(record.rewrittenText)
                && !current.fullText.trim().equals(record.rewrittenText.trim())) {
            return null;
        }
        return record;
    }

    public static boolean canUndoLastRewrite() {
        return peekUndoRecord() != null;
    }

    public static UndoResult undoLastRewrite() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return UndoResult.fail("Undo must run on main thread");
        }
        final InputMethodService service;
        final LastRewriteRecord record;
        synchronized (LOCK) {
            service = serviceRef.get();
            record = lastRewriteRecord;
        }
        if (service == null || record == null) {
            return UndoResult.fail("Nothing to undo");
        }
        InputConnection ic = service.getCurrentInputConnection();
        EditorInfo info = service.getCurrentInputEditorInfo();
        if (ic == null || !isRewriteAvailableForEditor(info)) {
            return UndoResult.fail("No active text field");
        }
        if (record.targetPackage != null
                && info != null
                && info.packageName != null
                && !record.targetPackage.equals(info.packageName)) {
            return UndoResult.fail("Switched app since last rewrite");
        }
        ReadOutcome current = readFullTextFromConnection(ic);
        if (current.truncated || current.fullText == null) {
            return UndoResult.fail("Unable to read current field text");
        }
        if (!current.fullText.equals(record.rewrittenText)
                && !current.fullText.trim().equals(record.rewrittenText.trim())) {
            return UndoResult.fail("Text edited since last rewrite");
        }
        boolean restored = replaceAllText(ic, current, record.originalText);
        if (!restored) {
            return UndoResult.fail("Failed restoring original text");
        }
        synchronized (LOCK) {
            if (lastRewriteRecord == record) {
                lastRewriteRecord = null;
            }
        }
        return UndoResult.ok();
    }

    /**
     * Dispatches Send or Enter to the active editor after a successful rewrite replacement.
     * Should run on the main thread while the same target package/editor remains active.
     */
    public static boolean dispatchAutoSend(TextSnapshot snapshot, String autoSendMode) {
        if (Looper.myLooper() != Looper.getMainLooper() || snapshot == null) {
            return false;
        }
        String mode = PromptConfigStore.normalizeAutoSendMode(autoSendMode);
        if (PromptConfigStore.AUTO_SEND_OFF.equals(mode)) {
            return false;
        }
        final InputMethodService service;
        synchronized (LOCK) {
            service = serviceRef.get();
        }
        if (service == null) {
            Log.w(TAG, "dispatchAutoSend aborted: InputMethodService unavailable");
            return false;
        }
        InputConnection liveIc = service.getCurrentInputConnection();
        if (liveIc == null) {
            liveIc = snapshot.connection;
        }
        if (liveIc == null) {
            Log.w(TAG, "dispatchAutoSend aborted: no active InputConnection");
            return false;
        }
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        EditorInfo info = liveInfo != null ? liveInfo : snapshot.editorInfo;
        if (!sameTargetPackage(snapshot.editorInfo, info) || !isRewriteAvailableForEditor(info)) {
            Log.w(TAG, "dispatchAutoSend aborted: editor changed or restricted");
            return false;
        }
        return performAutoSendOnConnection(liveIc, info, mode);
    }

    private static boolean sameTargetPackage(EditorInfo before, EditorInfo after) {
        if (before == null || after == null) {
            return true;
        }
        if (before.packageName == null || after.packageName == null) {
            return true;
        }
        return before.packageName.equals(after.packageName);
    }

    static boolean performAutoSendOnConnection(
            InputConnection ic, EditorInfo info, String mode) {
        if (ic == null) {
            return false;
        }
        String normMode = PromptConfigStore.normalizeAutoSendMode(mode);
        if (PromptConfigStore.AUTO_SEND_OFF.equals(normMode)) {
            return false;
        }
        int opts = info != null ? info.imeOptions : 0;
        int maskedAction = opts & EditorInfo.IME_MASK_ACTION;
        boolean noEnterAction = (opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;

        if (PromptConfigStore.AUTO_SEND_ENTER.equals(normMode)) {
            boolean sent = sendEnterKey(ic);
            Log.i(TAG, "autoSend(enter): imeOptions=0x" + Integer.toHexString(opts)
                    + " enterHandled=" + sent);
            return sent;
        }

        // Direct IME action: multi-line chat boxes (e.g. Signal, Instagram) routinely set
        // IME_FLAG_NO_ENTER_ACTION so Enter stays newline visually, while onEditorAction still
        // handles performEditorAction(IME_ACTION_SEND). Always attempt IME action directly.
        int actionToTry = supportedImeAction(info);
        if (actionToTry == 0) {
            actionToTry = EditorInfo.IME_ACTION_SEND;
        }
        boolean handled = ic.performEditorAction(actionToTry);
        Log.i(TAG, "autoSend(" + normMode + "): imeOptions=0x" + Integer.toHexString(opts)
                + " maskedAction=" + maskedAction
                + " noEnterFlag=" + noEnterAction
                + " triedAction=" + actionToTry
                + " performEditorActionResult=" + handled);

        if (PromptConfigStore.AUTO_SEND_IME_ACTION.equals(normMode)) {
            return handled;
        }
        if (handled) {
            return true;
        }
        boolean enterHandled = sendEnterKey(ic);
        Log.i(TAG, "autoSend(smart) fallback KEYCODE_ENTER handled=" + enterHandled);
        return enterHandled;
    }

    static int supportedImeAction(EditorInfo info) {
        if (info == null) {
            return 0;
        }
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEND
                || action == EditorInfo.IME_ACTION_SEARCH
                || action == EditorInfo.IME_ACTION_GO
                || action == EditorInfo.IME_ACTION_DONE) {
            return action;
        }
        return 0;
    }

    static boolean sendEnterKey(InputConnection ic) {
        if (ic == null) {
            return false;
        }
        long eventTime = SystemClock.uptimeMillis();
        int flags = KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE;
        KeyEvent down = new KeyEvent(
                eventTime,
                eventTime,
                KeyEvent.ACTION_DOWN,
                KeyEvent.KEYCODE_ENTER,
                0,
                0,
                KeyCharacterMap.VIRTUAL_KEYBOARD,
                0,
                flags);
        if (!ic.sendKeyEvent(down)) {
            return false;
        }
        KeyEvent up = new KeyEvent(
                eventTime,
                SystemClock.uptimeMillis(),
                KeyEvent.ACTION_UP,
                KeyEvent.KEYCODE_ENTER,
                0,
                0,
                KeyCharacterMap.VIRTUAL_KEYBOARD,
                0,
                flags);
        return ic.sendKeyEvent(up);
    }

    static final class ReadOutcome {
        final String fullText;
        final int beforeLength;
        final int selectedLength;
        final int afterLength;
        final boolean truncated;

        ReadOutcome(
                String fullText,
                int beforeLength,
                int selectedLength,
                int afterLength,
                boolean truncated) {
            this.fullText = fullText;
            this.beforeLength = beforeLength;
            this.selectedLength = selectedLength;
            this.afterLength = afterLength;
            this.truncated = truncated;
        }
    }

    static ReadOutcome readFullTextFromConnection(InputConnection ic) {
        if (ic == null) {
            return new ReadOutcome("", 0, 0, 0, false);
        }

        // Prefer ExtractedText first when supported because it reports the true whole document
        // without window offsets, then verify/supplement with SurroundingText on API 31+.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                SurroundingText st = ic.getSurroundingText(
                        MAX_SURROUNDING_WINDOW, MAX_SURROUNDING_WINDOW, 0);
                if (st != null) {
                    CharSequence seq = st.getText();
                    String text = seq == null ? "" : seq.toString();
                    int selStart = Math.max(0, Math.min(st.getSelectionStart(), text.length()));
                    int selEnd = Math.max(selStart, Math.min(st.getSelectionEnd(), text.length()));
                    boolean truncated = st.getOffset() > 0 || text.length() >= (MAX_SURROUNDING_WINDOW * 2);
                    return new ReadOutcome(
                            text,
                            selStart,
                            selEnd - selStart,
                            text.length() - selEnd,
                            truncated);
                }
            } catch (Throwable ignored) {
                // Fall back to legacy ExtractedText / before+after queries.
            }
        }

        try {
            ExtractedText extracted = ic.getExtractedText(new ExtractedTextRequest(), 0);
            if (extracted != null && extracted.text != null) {
                String text = extracted.text.toString();
                int selStart = Math.max(0, Math.min(extracted.selectionStart, text.length()));
                int selEnd = Math.max(selStart, Math.min(extracted.selectionEnd, text.length()));
                if (selStart > selEnd) {
                    int tmp = selStart;
                    selStart = selEnd;
                    selEnd = tmp;
                }
                return new ReadOutcome(
                        text,
                        selStart,
                        selEnd - selStart,
                        text.length() - selEnd,
                        false);
            }
        } catch (Throwable ignored) {
            // Fall through to cursor window queries.
        }

        CharSequence before = safeGetTextBefore(ic);
        CharSequence selected = safeGetSelected(ic);
        CharSequence after = safeGetTextAfter(ic);
        String b = before == null ? "" : before.toString();
        String s = selected == null ? "" : selected.toString();
        String a = after == null ? "" : after.toString();
        boolean truncated = b.length() >= MAX_SURROUNDING_WINDOW
                || a.length() >= MAX_SURROUNDING_WINDOW;
        return new ReadOutcome(b + s + a, b.length(), s.length(), a.length(), truncated);
    }

    static boolean replaceAllText(
            InputConnection ic, ReadOutcome current, String rewritten) {
        if (ic == null || current == null || current.fullText == null || rewritten == null) {
            return false;
        }
        int totalLen = current.fullText.length();
        if (totalLen == 0) {
            return false;
        }
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            if (Build.VERSION.SDK_INT >= 34) {
                try {
                    if (ic.replaceText(0, totalLen, rewritten, 1, null)) {
                        return true;
                    }
                } catch (Throwable ignored) {
                    // Fall back to selection + commitText.
                }
            }
            if (ic.setSelection(0, totalLen)) {
                CharSequence selected = ic.getSelectedText(0);
                if (selected != null && selected.length() == totalLen) {
                    return ic.commitText(rewritten, 1);
                }
            }
            // Final fallback: collapse any selection, delete surrounding text, commit new text.
            if (current.selectedLength > 0) {
                int caret = current.beforeLength;
                ic.setSelection(caret, caret);
                ic.deleteSurroundingText(caret, current.selectedLength + current.afterLength);
            } else {
                ic.deleteSurroundingText(current.beforeLength, current.afterLength);
            }
            return ic.commitText(rewritten, 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    private static CharSequence safeGetTextBefore(InputConnection ic) {
        try {
            return ic.getTextBeforeCursor(MAX_SURROUNDING_WINDOW, 0);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static CharSequence safeGetSelected(InputConnection ic) {
        try {
            return ic.getSelectedText(0);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static CharSequence safeGetTextAfter(InputConnection ic) {
        try {
            return ic.getTextAfterCursor(MAX_SURROUNDING_WINDOW, 0);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
