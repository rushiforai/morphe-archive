package dev.zioyre.ramblercustomendpoint.testing;

import android.content.Context;
import android.view.inputmethod.EditorInfo;

/**
 * Stand-ins for Gboard 18.5.4's obfuscated classes, using the exact member names the runtime
 * reaches through {@code CustomEndpointConfig} defaults (fhv.b / fhv.c / fhv.u(), pcn.q/E/u/L/K/J/k).
 */
public final class FakeGboard {
    private FakeGboard() {
    }

    public enum UiState { IDLING, LISTENING }

    public static final class UiManager {
        public volatile UiState state = UiState.IDLING;

        public UiState h() {
            return state;
        }
    }

    /** Models an editor buffer with a composing region (like a real InputConnection). */
    public static final class Pcn {
        public final StringBuilder before = new StringBuilder();
        public final StringBuilder after = new StringBuilder();
        public String selected = "";
        public String composing = "";
        public final java.util.List<String> composingHistory = new java.util.ArrayList<>();
        public EditorInfo editorInfo = new EditorInfo();

        public Pcn(String before, String after) {
            this.before.append(before);
            this.after.append(after);
        }

        public synchronized void q(CharSequence text, int cursor) { // commitText
            selected = "";
            composing = "";
            before.append(text);
        }

        public synchronized void E(CharSequence text, int cursor, Object unused) { // setComposingText
            composing = text.toString();
            composingHistory.add(composing);
        }

        public synchronized void u() { // finishComposingText
            before.append(composing);
            composing = "";
        }

        public synchronized CharSequence L(int n) { // getTextBeforeCursor
            return before.substring(Math.max(0, before.length() - n));
        }

        public synchronized CharSequence K(int n) { // getTextAfterCursor
            return after.substring(0, Math.min(n, after.length()));
        }

        public synchronized CharSequence J() { // getSelectedText
            return selected;
        }

        public EditorInfo k() {
            return editorInfo;
        }

        public synchronized String fullText() {
            return before + composing + after;
        }
    }

    /** AgenticDictationExtension stand-in: {@code b} = Context, {@code c} = UI manager, {@code u()} = pcn. */
    public static final class Agentic {
        public final Context b;
        public final UiManager c = new UiManager();
        /** Mutable so tests can model Gboard handing out a new wrapper after a field rebind. */
        public volatile Pcn pcn;

        public Agentic(Context context, Pcn pcn) {
            this.b = context;
            this.pcn = pcn;
        }

        public Pcn u() {
            return pcn;
        }
    }

    /** {@code fkw} in 18.5.4 (same constant order). */
    public enum RamblerState { IDLING, WAITING, LISTENING, PROCESSING, RETRYING, ERROR }

    /**
     * {@code fkj} (AgenticDictationUiManager) stand-in with the real 18.5.4 member names:
     * {@code h()} state getter, {@code x(fkw)} setState, {@code w(I)} speech level (forwarded only
     * while WAITING/LISTENING, like the real method).
     */
    public static class RamblerUiManager {
        public final java.util.List<RamblerState> history =
                new java.util.concurrent.CopyOnWriteArrayList<>();
        public final java.util.List<Integer> levels = new java.util.concurrent.CopyOnWriteArrayList<>();
        public volatile RamblerState state = RamblerState.IDLING;
        public volatile RuntimeException failOnSet;
        public volatile RamblerState failOnState;
        public volatile Thread lastSetThread;

        public final RamblerState h() {
            return state;
        }

        public final void x(RamblerState s) {
            RuntimeException f = failOnSet;
            if (f != null && (failOnState == null || failOnState == s)) {
                throw f;
            }
            lastSetThread = Thread.currentThread();
            history.add(s);
            state = s;
        }

        public final void w(int level) {
            if (state == RamblerState.LISTENING || state == RamblerState.WAITING) {
                levels.add(level);
            }
        }
    }

    /** {@code flj extends fkj} (methods are inherited, as in the real APK). */
    public static final class DefaultRamblerUiManager extends RamblerUiManager {
    }

    /**
     * AgenticDictationExtension stand-in whose {@code C()} / {@code x()} carry the exact index-0
     * prepends the patch installs ({@code interceptTrigger} / {@code onAbortVoiceSession}).
     */
    public static final class NativeAgentic {
        public final Context b;
        public final RamblerUiManager c = new DefaultRamblerUiManager();
        public volatile Pcn pcn;
        public final java.util.concurrent.atomic.AtomicInteger stockTriggers =
                new java.util.concurrent.atomic.AtomicInteger();
        public final java.util.concurrent.atomic.AtomicInteger stockAborts =
                new java.util.concurrent.atomic.AtomicInteger();

        public NativeAgentic(Context context, Pcn pcn) {
            this.b = context;
            this.pcn = pcn;
        }

        public Pcn u() {
            return pcn;
        }

        /** Rambler trigger (mic key, header Stop {@code push_to_ramble}, RE Spacebar). */
        public boolean C() {
            if (dev.zioyre.ramblercustomendpoint.CustomEndpointRuntime.interceptTrigger(this)) {
                return true;
            }
            stockTriggers.incrementAndGet(); // Google Rambler would start/stop here.
            return true;
        }

        /** abortVoiceSession (header Close {@code ramble_close}). */
        public void x() {
            if (dev.zioyre.ramblercustomendpoint.CustomEndpointRuntime.onAbortVoiceSession(this)) {
                return;
            }
            stockAborts.incrementAndGet(); // Google's abort path.
            c.x(RamblerState.IDLING);
        }
    }
}
