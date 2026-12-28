package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Opt-in live transcription preview during Rambler dictation.
 *
 * <p>Rambler's own {@code beyond-a2a-recognizer} backend does not stream partial words while you
 * speak. When enabled, this runtime opens a best-effort parallel stream to Gboard's regular
 * streaming S3 recognizer ({@code "recognizer"} / {@code "multi-recognizer"}) using the same
 * encoded OggOpus packets that Rambler is already sending, and renders incoming words in a subtle
 * floating preview bar above the keyboard ({@link RamblerLivePreviewOverlay}).</p>
 *
 * <p>Because the preview never touches the target app's {@code InputConnection}, it works
 * identically across WebViews, rich-text editors, native apps, and selection edits, and can never
 * duplicate words or corrupt {@code <CURRENT_TEXT>}. Any failure on the parallel stream is isolated
 * and never affects the primary Rambler session.</p>
 */
public final class RamblerLivePreviewRuntime {
    private static final String TAG = "RamblerLivePreview";

    /** Implemented via patch-time bridge methods on {@code NetworkSpeechRecognizer}. */
    public interface S3Host {
        Context ramblerLivePreviewS3Context();

        boolean ramblerLivePreviewIsJetson();

        Object ramblerLivePreviewOpenStream(int channelCount, Object kpp, StreamCallback callback);

        void ramblerLivePreviewSendAudio(Object stream, Object packet);

        void ramblerLivePreviewFinishStream(Object stream);

        void ramblerLivePreviewMutateHeader(Object originalMutator, Object builder);

        String ramblerLivePreviewExtractText(Object spanList);
    }

    /** Receives decoded live recognition events from the parallel regular S3 stream. */
    public interface StreamCallback {
        void onPartial(String text);

        void onFinalSegment(String text);

        void onComplete();

        void onError(Throwable error);
    }

    interface OverlaySink {
        void showListening();

        void update(String committed, String partial);

        void markProcessing();

        void markPaused();

        void hide();
    }

    interface MainThreadRunner {
        boolean isMainThread();

        void post(Runnable runnable);
    }

    private static final OverlaySink ANDROID_OVERLAY = new OverlaySink() {
        @Override
        public void showListening() {
            RamblerLivePreviewOverlay.showListening();
        }

        @Override
        public void update(String committed, String partial) {
            RamblerLivePreviewOverlay.update(committed, partial);
        }

        @Override
        public void markProcessing() {
            RamblerLivePreviewOverlay.markProcessing();
        }

        @Override
        public void markPaused() {
            RamblerLivePreviewOverlay.markPaused();
        }

        @Override
        public void hide() {
            RamblerLivePreviewOverlay.hide();
        }
    };

    private static final MainThreadRunner ANDROID_MAIN_RUNNER = new MainThreadRunner() {
        private volatile Handler handler;

        @Override
        public boolean isMainThread() {
            return Looper.myLooper() == Looper.getMainLooper();
        }

        @Override
        public void post(Runnable runnable) {
            Handler h = handler;
            if (h == null) {
                h = new Handler(Looper.getMainLooper());
                handler = h;
            }
            h.post(runnable);
        }
    };

    private static final class PreviewStreamState {
        final long sessionId;
        final S3Host host;
        final Object stream;
        volatile boolean closed;

        PreviewStreamState(long sessionId, S3Host host, Object stream) {
            this.sessionId = sessionId;
            this.host = host;
            this.stream = stream;
        }
    }

    private static final Object LOCK = new Object();
    private static final Map<S3Host, Object> PENDING_KPP = new WeakHashMap<S3Host, Object>();
    private static final Map<S3Host, PreviewStreamState> ACTIVE_STREAMS =
            new IdentityHashMap<S3Host, PreviewStreamState>();

    private static volatile MainThreadRunner mainRunner = ANDROID_MAIN_RUNNER;
    private static volatile OverlaySink overlaySink = ANDROID_OVERLAY;
    private static volatile Boolean enabledOverrideForTest;
    private static volatile Boolean showWhileWaitingOverrideForTest;
    private static volatile Boolean multilingualOverrideForTest;

    private static long activeSessionId = 0L;
    private static long streamOpenedAtNs = 0L;
    private static boolean firstPartialLogged = false;
    private static boolean listeningActive = false;
    private static boolean overlayVisible = false;
    /** The user paused: the words stay on screen, and the next recording adds to them. */
    private static boolean heldForPause = false;
    private static final StringBuilder COMMITTED_SEGMENTS = new StringBuilder();
    private static String currentPartial = "";
    private static String lastRenderedKey = "";

    private RamblerLivePreviewRuntime() {
    }

    static void resetForTesting() {
        synchronized (LOCK) {
            PENDING_KPP.clear();
            ACTIVE_STREAMS.clear();
            activeSessionId = 0L;
            streamOpenedAtNs = 0L;
            firstPartialLogged = false;
            listeningActive = false;
            overlayVisible = false;
            heldForPause = false;
            COMMITTED_SEGMENTS.setLength(0);
            currentPartial = "";
            lastRenderedKey = "";
        }
        mainRunner = ANDROID_MAIN_RUNNER;
        overlaySink = ANDROID_OVERLAY;
        enabledOverrideForTest = null;
        showWhileWaitingOverrideForTest = null;
        multilingualOverrideForTest = null;
    }

    static void setMainThreadRunnerForTesting(MainThreadRunner runner) {
        mainRunner = runner != null ? runner : ANDROID_MAIN_RUNNER;
    }

    static void setOverlaySinkForTesting(OverlaySink sink) {
        overlaySink = sink != null ? sink : ANDROID_OVERLAY;
    }

    static void setEnabledOverrideForTesting(Boolean enabled) {
        enabledOverrideForTest = enabled;
    }

    static void setShowWhileWaitingOverrideForTesting(Boolean show) {
        showWhileWaitingOverrideForTest = show;
    }

    static void setMultilingualOverrideForTesting(Boolean multilingual) {
        multilingualOverrideForTest = multilingual;
    }

    static boolean isEnabled(Context context) {
        Boolean override = enabledOverrideForTest;
        if (override != null) {
            return override.booleanValue();
        }
        return context != null && RamblerEnhancementsSettings.readLivePreviewEnabled(context);
    }

    static boolean shouldShowWhileWaiting(Context context) {
        Boolean override = showWhileWaitingOverrideForTest;
        if (override != null) {
            return override.booleanValue();
        }
        return context == null || RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(context);
    }

    /**
     * Called from patched {@code NetworkSpeechRecognizer} bridge methods to decide whether the
     * parallel preview stream should use {@code multi-recognizer} (auto-detect linked languages,
     * slower start) or fast single-language {@code recognizer} (active keyboard language only).
     */
    public static boolean shouldUseMultilingualPreview(S3Host host) {
        Boolean override = multilingualOverrideForTest;
        if (override != null) {
            return override.booleanValue();
        }
        if (host == null) {
            return false;
        }
        try {
            Context ctx = host.ramblerLivePreviewS3Context();
            if (ctx == null) {
                return false;
            }
            return RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO.equals(
                    RamblerEnhancementsSettings.readLivePreviewLanguageMode(ctx));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called at the start of {@code AgenticDictationExtension.onVoiceStart}. */
    public static void onExtensionSessionStart() {
        boolean shouldHideOld = false;
        synchronized (LOCK) {
            if (heldForPause && continuesPausedDictation()) {
                continueAfterPauseLocked();
                return;
            }
            // NetworkSpeechRecognizer.startListening / startSendingS3Requests fires ~50-100ms
            // BEFORE AgenticDictationExtension.onVoiceStart. Keep the already-opened sessionId
            // instead of invalidating the parallel preview stream that just started.
            if (!listeningActive) {
                shouldHideOld = overlayVisible;
                overlayVisible = false;
                heldForPause = false;
                activeSessionId++;
                listeningActive = true;
                COMMITTED_SEGMENTS.setLength(0);
                currentPartial = "";
                lastRenderedKey = "";
            }
        }
        if (shouldHideOld) {
            hideOverlaySafely();
        }
    }

    /**
     * Called on {@code AgenticDictationExtension.onListeningStop}: stops accepting late partials
     * and gently dims the floating preview while Rambler finishes processing.
     */
    public static void onListeningStopped() {
        if (RamblerPauseResumeRuntime.isPausedOrPausing()) {
            holdForPause();
            return;
        }
        boolean wasVisible;
        synchronized (LOCK) {
            listeningActive = false;
            wasVisible = overlayVisible;
        }
        if (wasVisible) {
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    overlaySink.markProcessing();
                }
            });
        }
    }

    /** Keeps the words on screen while the dictation is paused. Safe to call more than once. */
    static void holdForPause() {
        final String committed;
        final String partial;
        final boolean show;
        synchronized (LOCK) {
            boolean hasWords = COMMITTED_SEGMENTS.length() > 0 || !currentPartial.isEmpty();
            if (!overlayVisible && !hasWords) {
                return;
            }
            listeningActive = false;
            heldForPause = true;
            // A failed resume may have hidden the words already.
            show = !overlayVisible;
            overlayVisible = true;
            committed = COMMITTED_SEGMENTS.toString();
            partial = currentPartial;
        }
        runOnMain(() -> {
            synchronized (LOCK) {
                if (!heldForPause) {
                    return;
                }
            }
            if (show) {
                overlaySink.update(committed, partial);
            }
            overlaySink.markPaused();
        });
    }

    /** The paused dictation was sent or thrown away. */
    static void releaseAfterPause() {
        boolean wasHeld;
        synchronized (LOCK) {
            wasHeld = heldForPause;
            heldForPause = false;
        }
        if (wasHeld) {
            dismissOverlay();
        }
    }

    private static boolean continuesPausedDictation() {
        return RamblerPauseResumeRuntime.isSessionActive();
    }

    private static void continueAfterPauseLocked() {
        heldForPause = false;
        activeSessionId++;
        listeningActive = true;
        appendWithSpace(COMMITTED_SEGMENTS, currentPartial);
        currentPartial = "";
        lastRenderedKey = "";
        final long resumedSessionId = activeSessionId;
        final String words = COMMITTED_SEGMENTS.toString();
        runOnMain(() -> {
            synchronized (LOCK) {
                if (resumedSessionId != activeSessionId || !listeningActive || !overlayVisible) {
                    return;
                }
            }
            if (words.isEmpty()) {
                overlaySink.showListening();
            } else {
                overlaySink.update(words, "");
            }
        });
    }

    /** Called on {@code onVoiceText} right as Rambler delivers the final result. */
    public static void onFinalResultDelivered() {
        dismissOverlay();
    }

    /** Called on {@code onVoiceStop}, {@code onVoiceError}, {@code abortVoiceSession}, {@code onDeactivate}. */
    public static void onExtensionSessionEnd() {
        dismissOverlay();
        List<PreviewStreamState> open;
        synchronized (LOCK) {
            open = new ArrayList<PreviewStreamState>(ACTIVE_STREAMS.values());
            ACTIVE_STREAMS.clear();
            PENDING_KPP.clear();
        }
        // A cancelled dictation never sends its end of data, so nothing else closes these.
        for (PreviewStreamState state : open) {
            closeStream(state);
        }
    }

    /** Called from {@code NetworkSpeechRecognizer.startListening} to stash {@code kpp}. */
    public static void onS3RememberKpp(S3Host host, Object kpp) {
        if (host == null || kpp == null) {
            return;
        }
        try {
            if (!host.ramblerLivePreviewIsJetson()) {
                return;
            }
            if (!isEnabled(host.ramblerLivePreviewS3Context())) {
                return;
            }
            boolean shouldHideOld;
            synchronized (LOCK) {
                if (heldForPause && continuesPausedDictation()) {
                    continueAfterPauseLocked();
                    PENDING_KPP.put(host, kpp);
                    return;
                }
                heldForPause = false;
                shouldHideOld = overlayVisible;
                overlayVisible = false;
                activeSessionId++;
                listeningActive = true;
                COMMITTED_SEGMENTS.setLength(0);
                currentPartial = "";
                lastRenderedKey = "";
                PENDING_KPP.put(host, kpp);
            }
            if (shouldHideOld) {
                hideOverlaySafely();
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "onS3RememberKpp failed", t);
        }
    }

    /**
     * Called from {@code NetworkSpeechRecognizer}'s background send lambda right after the
     * primary S3 header is sent. Opens a parallel regular S3 stream for live partials.
     */
    public static void onS3AudioStreamStart(S3Host host, int channelCount) {
        if (host == null) {
            return;
        }
        Object kpp;
        long sessionId;
        synchronized (LOCK) {
            kpp = PENDING_KPP.remove(host);
            if (kpp == null || !listeningActive) {
                return;
            }
            sessionId = activeSessionId;
        }
        try {
            if (!host.ramblerLivePreviewIsJetson() || !isEnabled(host.ramblerLivePreviewS3Context())) {
                return;
            }
            StreamCallback callback = new SessionStreamCallback(sessionId, host);
            Object stream = host.ramblerLivePreviewOpenStream(channelCount, kpp, callback);
            if (stream == null) {
                RamblerLog.w(TAG, "Parallel preview S3 stream returned null");
                return;
            }
            synchronized (LOCK) {
                if (sessionId != activeSessionId || !listeningActive) {
                    finishStreamSafely(host, stream);
                    return;
                }
                streamOpenedAtNs = System.nanoTime();
                firstPartialLogged = false;
                ACTIVE_STREAMS.put(host, new PreviewStreamState(sessionId, host, stream));
            }
            RamblerLog.i(TAG, "Parallel live preview S3 stream opened (session=" + sessionId + ")");
            boolean showingEarlierWords;
            synchronized (LOCK) {
                showingEarlierWords = overlayVisible && COMMITTED_SEGMENTS.length() > 0;
            }
            if (!showingEarlierWords
                    && shouldShowWhileWaiting(host.ramblerLivePreviewS3Context())) {
                final long openedSessionId = sessionId;
                runOnMain(new Runnable() {
                    @Override
                    public void run() {
                        synchronized (LOCK) {
                            if (openedSessionId != activeSessionId || !listeningActive) {
                                return;
                            }
                            overlayVisible = true;
                        }
                        overlaySink.showListening();
                    }
                });
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to open parallel live preview S3 stream", t);
        }
    }

    /** Forwards an already-encoded OggOpus S3 audio packet to the parallel preview stream. */
    public static void onS3AudioPacket(S3Host host, Object packet) {
        if (host == null || packet == null) {
            return;
        }
        PreviewStreamState state;
        synchronized (LOCK) {
            state = ACTIVE_STREAMS.get(host);
        }
        if (state == null || state.closed) {
            return;
        }
        try {
            host.ramblerLivePreviewSendAudio(state.stream, packet);
        } catch (Throwable t) {
            state.closed = true;
            synchronized (LOCK) {
                ACTIVE_STREAMS.remove(host);
            }
            RamblerLog.w(TAG, "Parallel preview S3 send failed; closing preview stream", t);
        }
    }

    /** Called from {@code NetworkSpeechRecognizer.sendEndOfDataS3Request}. */
    public static void onS3AudioStreamEnd(S3Host host) {
        if (host == null) {
            return;
        }
        PreviewStreamState state;
        synchronized (LOCK) {
            PENDING_KPP.remove(host);
            state = ACTIVE_STREAMS.remove(host);
        }
        closeStream(state);
    }

    /** Called from {@code NetworkSpeechRecognizer.closeNetworkIfNeeded}. */
    public static void onS3SessionClose(S3Host host) {
        if (host == null) {
            return;
        }
        PreviewStreamState state;
        synchronized (LOCK) {
            PENDING_KPP.remove(host);
            state = ACTIVE_STREAMS.remove(host);
        }
        closeStream(state);
    }

    /**
     * Builds a dynamic proxy implementing Gboard's {@code ino} listener interface so Gboard's own
     * S3 response observer ({@code inv}) decodes partial and final results for us.
     */
    public static Object createInoProxy(
            Class<?> inoInterface,
            final String onPartialMethod,
            final String onFinalMethod,
            final String onCompleteMethod,
            final String onErrorMethod,
            final S3Host host,
            final StreamCallback callback) {
        if (inoInterface == null || host == null || callback == null) {
            return null;
        }
        return Proxy.newProxyInstance(
                inoInterface.getClassLoader(),
                new Class<?>[]{inoInterface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("equals".equals(name)) {
                            return args != null && args.length == 1 && proxy == args[0];
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("toString".equals(name)) {
                            return "RamblerLivePreviewInoProxy";
                        }
                        try {
                            if (name.equals(onPartialMethod) && args != null && args.length == 1) {
                                String text = host.ramblerLivePreviewExtractText(args[0]);
                                if (text != null) {
                                    callback.onPartial(text);
                                }
                            } else if (name.equals(onFinalMethod) && args != null && args.length == 1) {
                                String text = host.ramblerLivePreviewExtractText(args[0]);
                                if (text != null) {
                                    callback.onFinalSegment(text);
                                }
                            } else if (name.equals(onCompleteMethod)) {
                                callback.onComplete();
                            } else if (name.equals(onErrorMethod)) {
                                Throwable err = (args != null && args.length == 1 && args[0] instanceof Throwable)
                                        ? (Throwable) args[0]
                                        : null;
                                callback.onError(err);
                            }
                        } catch (Throwable t) {
                            RamblerLog.w(TAG, "Preview ino callback error", t);
                        }
                        if (method.getReturnType() == boolean.class) {
                            return Boolean.FALSE;
                        }
                        return null;
                    }
                });
    }

    /**
     * Builds a dynamic proxy implementing Gboard's {@code ioe} S3 header mutator interface that
     * delegates to the original mutator and then strips Jetson-specific routing fields.
     */
    public static Object createHeaderMutatorProxy(
            Class<?> ioeInterface,
            final S3Host host,
            final Object originalMutator) {
        if (ioeInterface == null || host == null || originalMutator == null) {
            return null;
        }
        return Proxy.newProxyInstance(
                ioeInterface.getClassLoader(),
                new Class<?>[]{ioeInterface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("equals".equals(name)) {
                            return args != null && args.length == 1 && proxy == args[0];
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("toString".equals(name)) {
                            return "RamblerLivePreviewHeaderMutator";
                        }
                        if (args != null && args.length == 1 && args[0] != null) {
                            host.ramblerLivePreviewMutateHeader(originalMutator, args[0]);
                        }
                        return null;
                    }
                });
    }

    private static void handlePreviewUpdate(
            final long sessionId,
            String text,
            boolean isFinalSegment) {
        if (text == null) {
            return;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        final String committedSnapshot;
        final String partialSnapshot;
        long firstPartialElapsedMs = -1L;
        synchronized (LOCK) {
            // The last word can still arrive right after pausing.
            if (sessionId != activeSessionId || !(listeningActive || heldForPause)) {
                return;
            }
            if (!firstPartialLogged && streamOpenedAtNs > 0L) {
                firstPartialLogged = true;
                firstPartialElapsedMs = Math.max(0L, (System.nanoTime() - streamOpenedAtNs) / 1_000_000L);
            }
            if (isFinalSegment) {
                appendWithSpace(COMMITTED_SEGMENTS, trimmed);
                currentPartial = "";
            } else {
                currentPartial = trimmed;
            }
            committedSnapshot = COMMITTED_SEGMENTS.toString();
            partialSnapshot = currentPartial;
            String key = committedSnapshot + "\u0000" + partialSnapshot;
            if (key.equals(lastRenderedKey)) {
                return;
            }
            lastRenderedKey = key;
        }
        if (firstPartialElapsedMs >= 0L) {
            RamblerLog.i(
                    TAG,
                    "First live preview text in " + firstPartialElapsedMs
                            + "ms (session=" + sessionId + ", len=" + trimmed.length() + ")");
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                boolean paused;
                synchronized (LOCK) {
                    if (sessionId != activeSessionId || !(listeningActive || heldForPause)) {
                        return;
                    }
                    overlayVisible = true;
                    paused = heldForPause;
                }
                overlaySink.update(committedSnapshot, partialSnapshot);
                if (paused) {
                    overlaySink.markPaused();
                }
            }
        });
    }

    private static void dismissOverlay() {
        if (RamblerPauseResumeRuntime.isPausedOrPausing()) {
            holdForPause();
            return;
        }
        boolean wasVisible;
        synchronized (LOCK) {
            if (heldForPause && continuesPausedDictation()) {
                // Late news from the recording before the pause. The next one hasn't started yet.
                return;
            }
            listeningActive = false;
            wasVisible = overlayVisible;
            overlayVisible = false;
        }
        if (wasVisible) {
            hideOverlaySafely();
        }
    }

    private static void hideOverlaySafely() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                overlaySink.hide();
            }
        });
    }

    private static void runOnMain(Runnable runnable) {
        MainThreadRunner runner = mainRunner;
        if (runner.isMainThread()) {
            runnable.run();
        } else {
            runner.post(runnable);
        }
    }

    private static void closeStream(PreviewStreamState state) {
        if (state == null) {
            return;
        }
        synchronized (LOCK) {
            if (state.closed) {
                return;
            }
            state.closed = true;
        }
        finishStreamSafely(state.host, state.stream);
    }

    private static void finishStreamSafely(S3Host host, Object stream) {
        try {
            host.ramblerLivePreviewFinishStream(stream);
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to finish parallel preview S3 stream", t);
        }
    }

    private static void appendWithSpace(StringBuilder sb, String piece) {
        if (piece.isEmpty()) {
            return;
        }
        if (sb.length() > 0 && !Character.isWhitespace(sb.charAt(sb.length() - 1))
                && !isPunctuationPrefix(piece.charAt(0))) {
            sb.append(' ');
        }
        sb.append(piece);
    }

    private static boolean isPunctuationPrefix(char c) {
        return c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':';
    }

    private static final class SessionStreamCallback implements StreamCallback {
        private final long sessionId;
        private final S3Host host;

        SessionStreamCallback(long sessionId, S3Host host) {
            this.sessionId = sessionId;
            this.host = host;
        }

        @Override
        public void onPartial(String text) {
            handlePreviewUpdate(sessionId, text, false);
        }

        @Override
        public void onFinalSegment(String text) {
            handlePreviewUpdate(sessionId, text, true);
        }

        @Override
        public void onComplete() {
            synchronized (LOCK) {
                PreviewStreamState state = ACTIVE_STREAMS.remove(host);
                if (state != null) {
                    state.closed = true;
                }
            }
            RamblerLog.i(TAG, "Parallel live preview S3 stream completed (session=" + sessionId + ")");
        }

        @Override
        public void onError(Throwable error) {
            boolean shouldHide = false;
            synchronized (LOCK) {
                PreviewStreamState state = ACTIVE_STREAMS.remove(host);
                if (state != null) {
                    state.closed = true;
                }
                if (sessionId == activeSessionId && overlayVisible && !heldForPause) {
                    overlayVisible = false;
                    shouldHide = true;
                }
            }
            RamblerLog.w(TAG, "Parallel live preview S3 stream error (session=" + sessionId + ")", error);
            if (shouldHide) {
                hideOverlaySafely();
            }
        }
    }
}
