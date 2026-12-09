package dev.zioyre.ramblercustomendpoint.session;

import dev.zioyre.ramblercustomendpoint.CustomEndpointRuntime;
import dev.zioyre.ramblercustomendpoint.CustomEndpointSettings;
import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.text.AppendSpacing;
import dev.zioyre.ramblercustomendpoint.text.EditorBridge;
import dev.zioyre.ramblercustomendpoint.ui.DictationFeedback;

/**
 * Glues a {@link DictationSession} to the editor and the user-visible feedback (Gboard's native
 * Rambler header, or the status pill fallback). Runs on the main thread.
 *
 * <p>Text is committed exactly once, atomically, on {@link #onFinal}; streaming partials are
 * never written into the editor with {@code setComposingText()} (WebView / Chrome duplication).
 * At final time the editor is re-acquired (never the one captured at tap time), composing text is
 * finished, and the spacing context is re-read. When the original field is gone, the editor is
 * unreachable, a voice-edited selection changed, or the commit fails, the text is copied to the
 * clipboard instead and a notice is shown, so a dictation is never silently lost.</p>
 */
public final class SessionController implements DictationSession.Callbacks {
    public static final String COPIED_NOTICE = "Dictation copied to clipboard";
    public static final String SELECTION_CHANGED_NOTICE =
            "Selection changed — edited text copied to clipboard";
    public static final String COMMIT_FAILED_ERROR =
            "Couldn't insert the dictation — copied to clipboard";

    public interface Listener {
        void onSessionEnded(SessionController controller);
    }

    /** Optional error interceptor (e.g. opt-in fallback to Google Rambler). */
    public interface ErrorHandler {
        /** @return {@code true} if the error was handled (e.g. handed off to Google Rambler). */
        boolean onError(DictationSession session, String code, String message, boolean retryable);
    }

    /** Re-acquires the focused editor at commit time (may return null). */
    public interface EditorProvider {
        EditorBridge current();
    }

    /** Whether the field the dictation started in is still the one the keyboard is attached to. */
    public interface FieldCheck {
        boolean stillTarget();
    }

    /** Clipboard sink; returns false if the text could not be copied. */
    public interface Clipboard {
        boolean copy(String text);
    }

    /** Where the final text goes. */
    public static final class Target {
        public EditorProvider editors;
        public FieldCheck field;
        public Clipboard clipboard;
        /** Last char before the cursor at start (fallback when it cannot be re-read). */
        public CharSequence beforeSnapshot;
        /** First char after the cursor at start (fallback when it cannot be re-read). */
        public CharSequence afterSnapshot;
        /** Non-null in selected-text voice editing: the selection the final text replaces. */
        public String selection;

        public static Target fixed(EditorBridge editor, CharSequence before, CharSequence after) {
            Target t = new Target();
            t.editors = () -> editor;
            t.beforeSnapshot = before;
            t.afterSnapshot = after;
            return t;
        }
    }

    private final CustomEndpointSettings.Snapshot settings;
    private final Target target;
    private final DictationFeedback feedback;
    private final Listener listener;
    private final ErrorHandler errorHandler;
    private String lastPreview = "";
    private String committedText;
    private String clipboardText;
    private boolean uiEnded;

    public SessionController(CustomEndpointSettings.Snapshot settings, EditorBridge editor,
            DictationFeedback feedback, CharSequence beforeSnapshot, CharSequence afterSnapshot,
            Listener listener) {
        this(settings, Target.fixed(editor, beforeSnapshot, afterSnapshot), feedback, listener, null);
    }

    public SessionController(CustomEndpointSettings.Snapshot settings, EditorBridge editor,
            DictationFeedback feedback, CharSequence beforeSnapshot, CharSequence afterSnapshot,
            Listener listener, ErrorHandler errorHandler) {
        this(settings, Target.fixed(editor, beforeSnapshot, afterSnapshot), feedback, listener,
                errorHandler);
    }

    public SessionController(CustomEndpointSettings.Snapshot settings, Target target,
            DictationFeedback feedback, Listener listener, ErrorHandler errorHandler) {
        this.settings = settings;
        this.target = target == null ? new Target() : target;
        this.feedback = feedback;
        this.listener = listener;
        this.errorHandler = errorHandler;
    }

    /** Latest streaming partial (shown in the fallback pill only) (for tests / diagnostics). */
    public String lastPreview() {
        return lastPreview;
    }

    /** Last text committed to the editor (for tests / diagnostics). */
    public String committedText() {
        return committedText;
    }

    /** Text copied to the clipboard instead of being committed, if any (for tests / diagnostics). */
    public String clipboardText() {
        return clipboardText;
    }

    /** True when this dictation voice-edits a selection. */
    public boolean isSelectionEdit() {
        return target.selection != null;
    }

    /** The feedback surface driving the UI for this session (for tests / diagnostics). */
    public DictationFeedback feedback() {
        return feedback;
    }

    @Override
    public void onStateChanged(DictationSession session, DictationSession.State state) {
        if (feedback != null) {
            try {
                switch (state) {
                    case CONNECTING:
                        feedback.connecting();
                        break;
                    case LISTENING:
                        feedback.listening();
                        break;
                    case PROCESSING:
                        feedback.processing();
                        break;
                    case CANCELLED:
                        feedback.cancelled();
                        break;
                    case FINISHED:
                        if (!uiEnded) {
                            feedback.finished();
                        } // else: a notice / error already ended the visible UI.
                        break;
                    default:
                        break; // FAILED: onError already ended the UI with a message.
                }
            } catch (Throwable ignored) {
                // UI is best effort; the session state machine must keep going.
            }
        }
        if (state == DictationSession.State.FINISHED
                || state == DictationSession.State.CANCELLED
                || state == DictationSession.State.FAILED) {
            if (listener != null) {
                listener.onSessionEnded(this);
            }
        }
    }

    @Override
    public void onLevel(DictationSession session, int level) {
        if (feedback != null) {
            feedback.level(level);
        }
    }

    @Override
    public void onPartial(DictationSession session, String stage, String text) {
        // Show live streaming partials in the overlay pill ONLY — never call setComposingText()
        // into the focused editor. Android WebViews, Chrome, and React inputs frequently break
        // composing spans on spaces/punctuation, turning partial[stt] + partial[llm] + final into
        // duplicated text pasted back-to-back. Just like stock Rambler, commit once on onFinal().
        if (!settings.streamingPartials) {
            return;
        }
        String preview = text == null ? "" : text;
        lastPreview = preview;
        if (feedback != null) {
            feedback.preview(preview);
        }
    }

    @Override
    public void onRetry(DictationSession session, int attempt, int maxAttempts, String code,
            String message) {
        // The native header stays in its current state (PROCESSING / LISTENING) while retrying.
    }

    @Override
    public void onFinal(DictationSession session, String text, String rawTranscript, String mode) {
        String out = text == null ? "" : text;
        EditorBridge editor = currentEditor();
        boolean fieldOk = target.field == null || safeStillTarget();
        boolean canCommit = editor != null && fieldOk;
        if (!out.isEmpty() && settings.ramblerEnhancementsTextPipeline
                && RamblerEnhancementsBridge.hasTextPipeline()) {
            // Never hand RE (voice send, …) the wrapper of a field the dictation did not start in.
            out = RamblerEnhancementsBridge.processCommitText(
                    canCommit ? editor.gboardWrapper() : null, out);
            if (out == null) {
                out = "";
            }
        }
        if (out.trim().isEmpty()) {
            notice("No speech detected");
            committedText = "";
            return;
        }
        if (!canCommit) {
            copyInstead(out, COPIED_NOTICE, false);
            return;
        }
        String toCommit;
        if (target.selection != null) {
            // Selected-text voice editing: only replace the selection if it is still the same.
            editor.finishComposingText();
            CharSequence now = editor.selectedText();
            if (now == null || !target.selection.contentEquals(now)) {
                copyInstead(out, SELECTION_CHANGED_NOTICE, false);
                return;
            }
            toCommit = out;
        } else {
            // A word the user was composing must not be replaced by commitText.
            editor.finishComposingText();
            CharSequence before = editor.textBeforeCursor(1);
            CharSequence after = editor.textAfterCursor(1);
            toCommit = AppendSpacing.adjust(
                    before != null ? before : target.beforeSnapshot,
                    after != null ? after : target.afterSnapshot,
                    out);
        }
        EditorBridge.CommitResult result = editor.commit(toCommit);
        if (result == EditorBridge.CommitResult.COMMITTED) {
            committedText = toCommit;
            CustomEndpointRuntime.clearLastError();
            return;
        }
        copyInstead(out, COMMIT_FAILED_ERROR, true);
    }

    @Override
    public void onError(DictationSession session, String code, String message, boolean retryable) {
        String text = (message == null || message.trim().isEmpty())
                ? "Dictation error (" + (code == null ? "unknown" : code) + ")"
                : message.trim();
        if (errorHandler != null && errorHandler.onError(session, code, text, retryable)) {
            return;
        }
        if (session != null && !"edit_failed".equals(code)) {
            // Keep what the user already dictated: the best partial (LLM over STT).
            String best = session.bestPartialText();
            if (best != null && !best.trim().isEmpty() && copy(best.trim())) {
                text = text + " — partial text copied to clipboard";
            }
        }
        CustomEndpointRuntime.recordLastError(text);
        if (feedback != null) {
            feedback.error(text);
        }
        uiEnded = true;
    }

    private EditorBridge currentEditor() {
        try {
            return target.editors == null ? null : target.editors.current();
        } catch (Throwable t) {
            return null;
        }
    }

    private boolean safeStillTarget() {
        try {
            return target.field.stillTarget();
        } catch (Throwable t) {
            return false;
        }
    }

    private void copyInstead(String text, String message, boolean isError) {
        boolean copied = copy(text);
        String shown = copied ? message
                : (isError ? "Couldn't insert the dictation" : "Dictation could not be inserted");
        if (!copied || isError) {
            CustomEndpointRuntime.recordLastError(shown);
            if (feedback != null) {
                feedback.error(shown);
            }
            uiEnded = true;
        } else {
            notice(shown);
        }
    }

    private boolean copy(String text) {
        if (target.clipboard == null || text == null) {
            return false;
        }
        try {
            if (target.clipboard.copy(text)) {
                clipboardText = text;
                return true;
            }
        } catch (Throwable ignored) {
            // Fall through.
        }
        return false;
    }

    private void notice(String text) {
        if (feedback != null) {
            try {
                feedback.notice(text);
            } catch (Throwable ignored) {
                // Best effort.
            }
        }
        uiEnded = true;
    }
}
