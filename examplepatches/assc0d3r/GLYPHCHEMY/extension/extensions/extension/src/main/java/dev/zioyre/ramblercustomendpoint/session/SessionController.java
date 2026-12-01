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
 * never written into the editor with {@code setComposingText()} (WebView / Chrome duplication).</p>
 */
public final class SessionController implements DictationSession.Callbacks {
    public interface Listener {
        void onSessionEnded(SessionController controller);
    }

    /** Optional error interceptor (e.g. opt-in fallback to Google Rambler). */
    public interface ErrorHandler {
        /** @return {@code true} if the error was handled (e.g. handed off to Google Rambler). */
        boolean onError(DictationSession session, String code, String message, boolean retryable);
    }

    private final CustomEndpointSettings.Snapshot settings;
    private final EditorBridge editor;
    private final DictationFeedback feedback;
    private final CharSequence beforeSnapshot;
    private final CharSequence afterSnapshot;
    private final Listener listener;
    private final ErrorHandler errorHandler;
    private String lastPreview = "";
    private String committedText;

    public SessionController(CustomEndpointSettings.Snapshot settings, EditorBridge editor,
            DictationFeedback feedback, CharSequence beforeSnapshot, CharSequence afterSnapshot,
            Listener listener) {
        this(settings, editor, feedback, beforeSnapshot, afterSnapshot, listener, null);
    }

    public SessionController(CustomEndpointSettings.Snapshot settings, EditorBridge editor,
            DictationFeedback feedback, CharSequence beforeSnapshot, CharSequence afterSnapshot,
            Listener listener, ErrorHandler errorHandler) {
        this.settings = settings;
        this.editor = editor;
        this.feedback = feedback;
        this.beforeSnapshot = beforeSnapshot;
        this.afterSnapshot = afterSnapshot;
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
                        feedback.finished();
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
    public void onFinal(DictationSession session, String text, String rawTranscript, String mode) {
        String out = text == null ? "" : text;
        if (!out.isEmpty() && settings.ramblerEnhancementsTextPipeline
                && RamblerEnhancementsBridge.hasTextPipeline()) {
            out = RamblerEnhancementsBridge.processCommitText(
                    editor == null ? null : editor.gboardWrapper(), out);
            if (out == null) {
                out = "";
            }
        }
        if (out.trim().isEmpty()) {
            if (feedback != null) {
                feedback.notice("No speech detected");
            }
            committedText = "";
            return;
        }
        String spaced = AppendSpacing.adjust(beforeSnapshot, afterSnapshot, out);
        if (editor != null) {
            editor.commitText(spaced);
        }
        committedText = spaced;
        CustomEndpointRuntime.clearLastError();
    }

    @Override
    public void onError(DictationSession session, String code, String message, boolean retryable) {
        String text = (message == null || message.trim().isEmpty())
                ? "Dictation error (" + (code == null ? "unknown" : code) + ")"
                : message.trim();
        if (errorHandler != null && errorHandler.onError(session, code, text, retryable)) {
            return;
        }
        CustomEndpointRuntime.recordLastError(text);
        if (feedback != null) {
            feedback.error(text);
        }
    }
}
