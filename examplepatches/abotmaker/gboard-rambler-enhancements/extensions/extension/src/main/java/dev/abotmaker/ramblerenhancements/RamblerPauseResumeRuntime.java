package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Live-streaming segmented Pause &amp; Resume runtime (Approach C).
 *
 * <p>Normal dictations (when Pause is never used) stay 100% stock Gboard. On Pause, the mic stops
 * immediately via {@code host.ramblerRotationStop()} while Gboard's live-stream finalizes the
 * current segment (~400–600 ms in the background) and {@link #onVoiceText} quietly buffers its
 * text without inserting or triggering Stats/History/AI Post-Processing/Voice Send. On Resume, a
 * fresh live-streaming Rambler session opens with Gboard's native bar and Hex waveform. On Finish,
 * buffered segments are joined locally with boundary cleanup and committed once — instantaneously
 * if tapped while paused, or right after the final live segment if tapped while listening.</p>
 */
final class RamblerPauseResumeRuntime {
    private static final String TAG = "RamblerEnhancements";
    static final long PAUSE_CAPTURE_TIMEOUT_MS = 3500L;
    static final long VOICE_STOP_GRACE_MS = 80L;
    static final long RESUME_SETTLE_DELAY_MS = 150L;
    static final long RETURN_TO_PAUSED_DELAY_MS = 400L;

    private static final Pattern DOTTED_ABBREVIATION = Pattern.compile(
            "(?i)(?:^|[\\s(\\[\"'])(?:(?:[a-z]\\.){2,}|(?:mr|mrs|ms|dr|prof|jr|sr|st|vs|etc|fig|no)\\.)$");

    private static final Set<String> DANGLING_WORDS = new HashSet<String>(Arrays.asList(
            // English connectors, prepositions, articles, possessives, auxiliaries, subordinators
            "and", "or", "but", "so", "because", "that", "which", "who",
            "to", "for", "of", "in", "on", "at", "with", "from", "about",
            "into", "onto", "over", "under", "between", "through", "after", "before",
            "the", "a", "an", "my", "your", "our", "their", "his", "her",
            "this", "these", "those",
            "is", "are", "was", "were", "be", "been",
            "will", "would", "can", "could", "should", "may", "might", "must",
            "have", "has", "had",
            "if", "when", "while", "where", "whether", "than", "as",
            // French connectors, prepositions, articles
            "et", "ou", "mais", "donc", "parce", "que",
            "de", "du", "des", "le", "la", "les", "un", "une",
            "pour", "avec", "dans", "sur", "au", "aux"));

    /** Gboard's error when it heard no words. There is nothing to retry. */
    private static final String NOTHING_SAID = "EMPTY_RESULT";

    enum State {
        IDLE,
        PAUSING_SEGMENT,
        PAUSED,
        RESUMED_LISTENING
    }

    interface Listener {
        void onStateChanged(State state, long elapsedSpeakingMs, boolean finishing);
    }

    interface Clock {
        long elapsedRealtime();
    }

    static final class JoinResult {
        final String text;
        final long priorSpeakingMs;
        final boolean fromPausedBar;

        JoinResult(String text, long priorSpeakingMs, boolean fromPausedBar) {
            this.text = text;
            this.priorSpeakingMs = Math.max(0L, priorSpeakingMs);
            this.fromPausedBar = fromPausedBar;
        }
    }

    private static final Clock SYSTEM_CLOCK = SystemClock::elapsedRealtime;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();
    private static final List<String> TEXT_SEGMENTS = new ArrayList<String>();

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile State state = State.IDLE;
    private static volatile List<String> pendingOverrideSegments;
    private static long pendingOverrideSpeakingMs;
    private static volatile Listener listener;

    private static long accumulatedMs;
    private static long segmentStartElapsedMs;
    private static RamblerRotationRuntime.Host lastHost;
    private static Object lastResult;
    private static Object lastMode;
    private static String lastExtra;
    private static boolean finishAfterCapture;
    private static boolean resumeAfterCapture;
    private static boolean voiceStopReceived;
    private static boolean resumeWaitingForVoiceStop;
    private static Context savedAppContext;
    /** We stopped waiting for a paused part, but its text may still come. */
    private static boolean lateTextPossible;
    private static boolean resumedIsLive;
    private static volatile boolean leavingField;
    private static final Runnable RETURN_TO_PAUSED = RamblerPauseResumeRuntime::returnToPausedNow;
    private static Runnable captureTimeoutRunnable;
    private static Runnable voiceStopGraceRunnable;
    private static Runnable resumeDelayRunnable;

    private RamblerPauseResumeRuntime() {
    }

    static void setClockForTesting(Clock testClock) {
        clock = testClock == null ? SYSTEM_CLOCK : testClock;
    }

    static void resetForTesting() {
        cancelTimers();
        synchronized (LOCK) {
            clock = SYSTEM_CLOCK;
            TEXT_SEGMENTS.clear();
            pendingOverrideSegments = null;
            pendingOverrideSpeakingMs = 0L;
            state = State.IDLE;
            accumulatedMs = 0L;
            segmentStartElapsedMs = 0L;
            lastHost = null;
            lastResult = null;
            lastMode = null;
            lastExtra = null;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            voiceStopReceived = false;
            resumeWaitingForVoiceStop = false;
            savedAppContext = null;
            lateTextPossible = false;
            resumedIsLive = false;
            leavingField = false;
            listener = null;
        }
    }

    static State getState() {
        return state;
    }

    static boolean isSessionActive() {
        State s = state;
        return s == State.PAUSING_SEGMENT || s == State.PAUSED || s == State.RESUMED_LISTENING;
    }

    static boolean isPausingSegment() {
        return state == State.PAUSING_SEGMENT;
    }

    static boolean isPausedOrPausing() {
        State s = state;
        return s == State.PAUSING_SEGMENT || s == State.PAUSED;
    }

    static boolean isResumePending() {
        synchronized (LOCK) {
            return (state == State.PAUSING_SEGMENT && resumeAfterCapture)
                    || (state == State.PAUSED && resumeWaitingForVoiceStop);
        }
    }

    static boolean hasPendingJoinSegments() {
        if (pendingOverrideSegments != null) {
            return true;
        }
        if (state != State.RESUMED_LISTENING) {
            return false;
        }
        synchronized (LOCK) {
            return !TEXT_SEGMENTS.isEmpty();
        }
    }

    /** Returns the captured text buffered across paused segments so far, or empty string. */
    static String currentCapturedText() {
        List<String> copy;
        synchronized (LOCK) {
            if (TEXT_SEGMENTS.isEmpty()) {
                return "";
            }
            copy = new ArrayList<String>(TEXT_SEGMENTS);
        }
        String joined = joinSegments(copy, null);
        return joined == null ? "" : joined.trim();
    }

    static void setListener(Listener l) {
        listener = l;
    }

    static long currentElapsedSpeakingMs() {
        synchronized (LOCK) {
            long base = accumulatedMs;
            if ((state == State.RESUMED_LISTENING || state == State.IDLE)
                    && segmentStartElapsedMs > 0L) {
                base += Math.max(0L, clock.elapsedRealtime() - segmentStartElapsedMs);
            }
            return base;
        }
    }

    static String formatDuration(long millis) {
        long totalSec = Math.max(0L, millis / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%02d:%02d", Long.valueOf(min), Long.valueOf(sec));
    }

    /** Called at entry of {@code AgenticDictationExtension.onVoiceStart}. */
    static void onListeningStarted() {
        long now = clock.elapsedRealtime();
        leavingField = false;
        synchronized (LOCK) {
            resumedIsLive = state == State.RESUMED_LISTENING;
            if (state == State.IDLE) {
                TEXT_SEGMENTS.clear();
                pendingOverrideSegments = null;
                pendingOverrideSpeakingMs = 0L;
                accumulatedMs = 0L;
                lastHost = null;
                lastResult = null;
                lastMode = null;
                lastExtra = null;
                finishAfterCapture = false;
                resumeAfterCapture = false;
                voiceStopReceived = false;
                resumeWaitingForVoiceStop = false;
            }
            segmentStartElapsedMs = now;
        }
    }

    /**
     * Stops listening immediately on the active live session and buffers its finalizing transcript
     * into {@link #TEXT_SEGMENTS} once {@link #onVoiceText} arrives.
     *
     * @return {@code true} if pause was initiated and the Paused bar should be shown.
     */
    static boolean pauseFromLiveSession(Context context) {
        if (!RamblerDynamicConfig.FEATURE_PAUSE_RESUME) {
            logInfo("pause skipped: FEATURE_PAUSE_RESUME=false");
            toast(context, RamblerText.get(context, R.string.rambler_pause_toast_unavailable));
            return false;
        }
        Object active = RamblerSpacebarTrigger.activeAgenticOrNull();
        if (!(active instanceof RamblerRotationRuntime.Host host)) {
            logInfo("pause skipped: activeAgentic is not a RotationRuntime.Host");
            toast(context, RamblerText.get(context, R.string.rambler_pause_toast_unavailable));
            return false;
        }
        return pauseFromHost(context, host);
    }

    static boolean pauseFromHost(Context context, RamblerRotationRuntime.Host host) {
        if (host == null) {
            return false;
        }
        long now = clock.elapsedRealtime();
        Context app = context != null && context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        cancelTimers();
        long elapsed;
        synchronized (LOCK) {
            if (segmentStartElapsedMs > 0L) {
                accumulatedMs += Math.max(0L, now - segmentStartElapsedMs);
                segmentStartElapsedMs = 0L;
            }
            elapsed = accumulatedMs;
            lastHost = host;
            savedAppContext = app;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            voiceStopReceived = false;
            resumeWaitingForVoiceStop = false;
            lateTextPossible = false;
            resumedIsLive = false;
            state = State.PAUSING_SEGMENT;
        }

        boolean stopped;
        try {
            stopped = host.ramblerRotationStop();
        } catch (Throwable err) {
            logInfo("ramblerRotationStop failed: " + err.getClass().getSimpleName());
            stopped = false;
        }
        if (!stopped) {
            synchronized (LOCK) {
                if (!TEXT_SEGMENTS.isEmpty()) {
                    state = State.PAUSED;
                    elapsed = accumulatedMs;
                    notifyListener(State.PAUSED, elapsed, false);
                    return true;
                }
                resetStateLocked();
            }
            logInfo("pause failed: ramblerRotationStop returned false with no prior segments");
            toast(context, RamblerText.get(context, R.string.rambler_pause_toast_unavailable));
            return false;
        }

        RamblerLivePreviewRuntime.holdForPause();
        RamblerDictationHaptics.playPauseCue(context);
        State afterStop;
        long currentElapsed;
        synchronized (LOCK) {
            afterStop = state;
            currentElapsed = accumulatedMs;
        }
        if (afterStop == State.PAUSING_SEGMENT) {
            scheduleCaptureTimeout();
            logInfo("pausing live segment: elapsedMs=" + currentElapsed);
            notifyListener(State.PAUSING_SEGMENT, currentElapsed, false);
        } else if (afterStop == State.PAUSED) {
            logInfo("paused live segment immediately (settled during stop): elapsedMs=" + currentElapsed);
            notifyListener(State.PAUSED, currentElapsed, false);
        }
        return true;
    }

    /**
     * Called from {@link RamblerRotationRuntime#onVoiceText}. Intercepts finalizing transcripts
     * only while {@link State#PAUSING_SEGMENT} is active.
     */
    static boolean onVoiceText(
            RamblerRotationRuntime.Host host, Object result, Object mode, String extra) {
        boolean late = state == State.PAUSED && lateTextPossible;
        if (state != State.PAUSING_SEGMENT && !late) {
            return false;
        }
        cancelTimers();
        String text = null;
        try {
            text = host.ramblerRotationText(result);
        } catch (Throwable err) {
            logInfo("ramblerRotationText failed: " + err.getClass().getSimpleName());
        }

        boolean doFinish;
        boolean doResume;
        Context ctx;
        long elapsed;
        int segCount;
        synchronized (LOCK) {
            if (state != (late ? State.PAUSED : State.PAUSING_SEGMENT)) {
                return false;
            }
            lateTextPossible = false;
            lastHost = host;
            if (text != null) {
                String trimmed = text.trim();
                if (!trimmed.isEmpty()) {
                    TEXT_SEGMENTS.add(trimmed);
                    if (result != null) {
                        lastResult = result;
                        lastMode = mode;
                        lastExtra = extra;
                    }
                }
            }
            segCount = TEXT_SEGMENTS.size();
            elapsed = accumulatedMs;
            doFinish = finishAfterCapture;
            doResume = resumeAfterCapture;
            ctx = savedAppContext;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            state = State.PAUSED;
        }

        logInfo("captured paused segment #" + segCount + " chars="
                + (text == null ? 0 : text.trim().length())
                + " finish=" + doFinish + " resume=" + doResume);

        if (doFinish) {
            deliverCombinedFromPaused(true);
        } else if (doResume) {
            triggerOrDeferResume(ctx);
        } else {
            notifyListener(State.PAUSED, elapsed, false);
        }
        return true;
    }

    /**
     * Called from {@link RamblerDictationStats#onVoiceAbort()}. Settles {@link State#PAUSING_SEGMENT}
     * immediately to {@link State#PAUSED} and returns {@code true} so stray Cancel haptics are suppressed.
     */
    static boolean onVoiceAbort() {
        if (state == State.RESUMED_LISTENING && resumedIsLive) {
            if (leavingField) {
                returnToPausedIfStopped();
                return true;
            }
            // Gboard's own cancel button. Earlier words must not turn up in the next dictation.
            cancelAndDiscard();
            return false;
        }
        if (state != State.PAUSING_SEGMENT) {
            return false;
        }
        boolean doFinish;
        boolean doResume;
        Context ctx;
        long elapsed;
        synchronized (LOCK) {
            if (state != State.PAUSING_SEGMENT) {
                return false;
            }
            voiceStopReceived = true;
            elapsed = accumulatedMs;
            doFinish = finishAfterCapture;
            doResume = resumeAfterCapture;
            ctx = savedAppContext;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            resumeWaitingForVoiceStop = false;
            state = State.PAUSED;
        }
        cancelTimers();
        logInfo("settled pausing segment via voiceAbort finish=" + doFinish + " resume=" + doResume);
        if (doFinish) {
            deliverCombinedFromPaused(true);
        } else if (doResume) {
            triggerOrDeferResume(ctx);
        } else {
            notifyListener(State.PAUSED, elapsed, false);
        }
        return true;
    }

    /** Called at entry of {@code AgenticDictationExtension.onVoiceStop}. */
    static void onVoiceStop() {
        returnToPausedIfStopped();
        Runnable prevGrace = null;
        Runnable grace = null;
        Context resumeCtx = null;
        Runnable prevResume = null;
        synchronized (LOCK) {
            if (state == State.PAUSING_SEGMENT) {
                voiceStopReceived = true;
                prevGrace = voiceStopGraceRunnable;
                grace = () -> settlePausedSegmentIfStillWaiting("voiceStopGrace");
                voiceStopGraceRunnable = grace;
            } else if (state == State.PAUSED) {
                voiceStopReceived = true;
                if (resumeWaitingForVoiceStop) {
                    resumeWaitingForVoiceStop = false;
                    prevResume = resumeDelayRunnable;
                    resumeDelayRunnable = null;
                    resumeCtx = savedAppContext;
                } else {
                    return;
                }
            } else {
                return;
            }
        }
        if (prevGrace != null) {
            MAIN.removeCallbacks(prevGrace);
        }
        if (grace != null) {
            MAIN.postDelayed(grace, VOICE_STOP_GRACE_MS);
            return;
        }
        if (prevResume != null) {
            MAIN.removeCallbacks(prevResume);
        }
        final Context targetCtx = resumeCtx;
        MAIN.post(() -> resumeLiveSession(targetCtx));
    }

    /**
     * Called from {@link RamblerDictationStats#onVoiceErrorFinished()}.
     *
     * @param reason Gboard's name for the error
     * @param autoRetry Gboard tries again by itself, so the text can still come
     * @return {@code true} if the error was absorbed by Pause &amp; Resume and the error haptic
     *         should be suppressed.
     */
    static boolean onVoiceError(String reason, boolean autoRetry) {
        State current = state;
        if (current == State.IDLE || (current == State.PAUSED && !lateTextPossible)) {
            return false;
        }
        if (autoRetry) {
            return true;
        }
        if (NOTHING_SAID.equals(reason)) {
            if (current == State.PAUSING_SEGMENT) {
                settlePausedSegmentIfStillWaiting("voiceError");
            } else if (current == State.RESUMED_LISTENING) {
                long elapsed;
                synchronized (LOCK) {
                    if (TEXT_SEGMENTS.isEmpty()) {
                        resetStateLocked();
                        return false;
                    }
                    elapsed = backToPausedLocked();
                }
                logInfo("nothing said after resuming; returning to PAUSED");
                showPausedAgain(elapsed);
            }
            return true;
        }
        // Gboard says what went wrong and usually kept the audio for its retry button. Don't cover
        // that with the paused bar. The words from the retry are joined to the earlier ones.
        cancelTimers();
        boolean earlierWords;
        synchronized (LOCK) {
            earlierWords = !TEXT_SEGMENTS.isEmpty();
            if (earlierWords) {
                if (segmentStartElapsedMs > 0L) {
                    accumulatedMs += Math.max(0L, clock.elapsedRealtime() - segmentStartElapsedMs);
                    segmentStartElapsedMs = 0L;
                }
                finishAfterCapture = false;
                resumeAfterCapture = false;
                resumeWaitingForVoiceStop = false;
                lateTextPossible = false;
                resumedIsLive = false;
                state = State.RESUMED_LISTENING;
            } else {
                resetStateLocked();
            }
        }
        logInfo("error, leaving it to Gboard's retry: earlierWords=" + earlierWords);
        RamblerPauseButton.dismissPausedBar();
        RamblerLivePreviewRuntime.releaseAfterPause();
        return false;
    }

    /** Resumes dictation by opening a real live-streaming Rambler session. */
    static boolean resumeLiveSession(Context context) {
        Context app = context != null && context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        boolean needDefer = false;
        boolean shouldNotify = false;
        boolean wasPausing = false;
        long elapsed = 0L;
        synchronized (LOCK) {
            if (state == State.PAUSING_SEGMENT) {
                wasPausing = true;
                shouldNotify = !resumeAfterCapture;
                resumeAfterCapture = true;
                if (app != null) {
                    savedAppContext = app;
                }
                elapsed = accumulatedMs;
            } else if (state != State.PAUSED) {
                return false;
            } else if (!voiceStopReceived && RamblerSpacebarTrigger.isActiveAgenticBusy()) {
                needDefer = true;
                shouldNotify = !resumeWaitingForVoiceStop;
                resumeWaitingForVoiceStop = true;
                if (app != null) {
                    savedAppContext = app;
                }
                elapsed = accumulatedMs;
            } else {
                state = State.RESUMED_LISTENING;
                segmentStartElapsedMs = clock.elapsedRealtime();
                finishAfterCapture = false;
                resumeAfterCapture = false;
                resumeWaitingForVoiceStop = false;
                voiceStopReceived = false;
                lateTextPossible = false;
                resumedIsLive = false;
            }
        }
        if (wasPausing) {
            if (shouldNotify) {
                RamblerDictationHaptics.playDetentCue(context);
                notifyListener(State.PAUSING_SEGMENT, elapsed, false);
            }
            logInfo("queued resume after pending segment capture");
            return true;
        }
        if (needDefer) {
            if (shouldNotify) {
                RamblerDictationHaptics.playDetentCue(context);
                scheduleDelayedResume(app);
                notifyListener(State.PAUSED, elapsed, false);
            }
            logInfo("deferring resume until voiceStop completes");
            return true;
        }
        cancelTimers();
        RamblerPauseButton.dismissPausedBar();
        boolean triggered = RamblerSpacebarTrigger.triggerActiveAgentic(app);
        if (!triggered) {
            synchronized (LOCK) {
                state = State.PAUSED;
                segmentStartElapsedMs = 0L;
                voiceStopReceived = true;
                elapsed = accumulatedMs;
            }
            logInfo("resume failed: triggerActiveAgentic returned false");
            RamblerPauseButton.reshowPausedBar(elapsed);
            RamblerLivePreviewRuntime.holdForPause();
            notifyListener(State.PAUSED, elapsed, false);
            return false;
        }
        logInfo("resumed live streaming session");
        return true;
    }

    private static void triggerOrDeferResume(Context ctx) {
        boolean readyNow;
        long elapsed;
        synchronized (LOCK) {
            if (state != State.PAUSED) {
                return;
            }
            readyNow = voiceStopReceived || !RamblerSpacebarTrigger.isActiveAgenticBusy();
            if (readyNow) {
                resumeWaitingForVoiceStop = false;
            } else {
                resumeWaitingForVoiceStop = true;
                if (ctx != null) {
                    savedAppContext = ctx;
                }
            }
            elapsed = accumulatedMs;
        }
        final Context targetCtx = ctx;
        if (readyNow) {
            MAIN.post(() -> resumeLiveSession(targetCtx));
        } else {
            scheduleDelayedResume(targetCtx);
            notifyListener(State.PAUSED, elapsed, false);
        }
    }

    /**
     * Marks a {@link State#PAUSED} session as resuming before an external trigger (Spacebar hold
     * or mic tap) launches a new live Rambler session, keeping buffered segments intact.
     */
    static boolean prepareResumeForExternalTrigger() {
        synchronized (LOCK) {
            if (state != State.PAUSED) {
                return false;
            }
            state = State.RESUMED_LISTENING;
            segmentStartElapsedMs = clock.elapsedRealtime();
            finishAfterCapture = false;
            resumeAfterCapture = false;
            lateTextPossible = false;
        }
        RamblerPauseButton.dismissPausedBar();
        logInfo("resuming paused session via external/spacebar trigger");
        return true;
    }

    /** Reverts {@link #prepareResumeForExternalTrigger()} if the trigger did not start listening. */
    static void revertFailedExternalResume() {
        long elapsed;
        synchronized (LOCK) {
            if (state != State.RESUMED_LISTENING || TEXT_SEGMENTS.isEmpty()) {
                return;
            }
            state = State.PAUSED;
            segmentStartElapsedMs = 0L;
            elapsed = accumulatedMs;
        }
        logInfo("external resume failed; returning to PAUSED");
        RamblerLivePreviewRuntime.holdForPause();
        RamblerPauseButton.reshowPausedBar(elapsed);
        notifyListener(State.PAUSED, elapsed, false);
    }

    /** Commits all buffered segments immediately (or as soon as the finalizing segment arrives). */
    static void finishAndCommit(Context context) {
        long elapsed;
        synchronized (LOCK) {
            if (state == State.PAUSING_SEGMENT) {
                finishAfterCapture = true;
                elapsed = accumulatedMs;
                logInfo("queued finish after pending segment capture");
            } else if (state == State.PAUSED) {
                deliverCombinedFromPaused(false);
                return;
            } else {
                return;
            }
        }
        notifyListener(State.PAUSING_SEGMENT, elapsed, true);
    }

    /**
     * Called inside {@link RamblerTextPipeline#processCommitText} to join any buffered segments
     * with the final committed dictation text once.
     */
    static String consumeAndJoinWithFinal(String finalSegmentText, String beforeCursor) {
        return consumeJoinWithFinal(finalSegmentText, beforeCursor).text;
    }

    /**
     * Same as {@link #consumeAndJoinWithFinal}, also returning the accumulated speaking duration
     * from earlier segments and whether this commit came directly from the paused bar.
     */
    static JoinResult consumeJoinWithFinal(String finalSegmentText, String beforeCursor) {
        List<String> segmentsToJoin = null;
        long priorMs = 0L;
        boolean fromPaused = false;
        synchronized (LOCK) {
            if (pendingOverrideSegments != null) {
                segmentsToJoin = pendingOverrideSegments;
                priorMs = pendingOverrideSpeakingMs;
                fromPaused = true;
                pendingOverrideSegments = null;
                pendingOverrideSpeakingMs = 0L;
                resetStateLocked();
            } else if (state == State.RESUMED_LISTENING && !TEXT_SEGMENTS.isEmpty()) {
                segmentsToJoin = new ArrayList<String>(TEXT_SEGMENTS.size() + 1);
                segmentsToJoin.addAll(TEXT_SEGMENTS);
                if (finalSegmentText != null && !finalSegmentText.trim().isEmpty()) {
                    segmentsToJoin.add(finalSegmentText);
                }
                priorMs = accumulatedMs;
                resetStateLocked();
            }
        }
        if (segmentsToJoin == null) {
            return new JoinResult(finalSegmentText, 0L, false);
        }
        String joined = joinSegments(segmentsToJoin, beforeCursor);
        logInfo("joined " + segmentsToJoin.size() + " segment(s) -> " + joined.length() + " chars");
        return new JoinResult(joined, priorMs, fromPaused);
    }

    /** Discards all buffered segments and returns to {@link State#IDLE}. */
    static void cancelAndDiscard() {
        cancelTimers();
        synchronized (LOCK) {
            if (state == State.IDLE && TEXT_SEGMENTS.isEmpty() && pendingOverrideSegments == null) {
                return;
            }
            resetStateLocked();
        }
        logInfo("cancelled and discarded paused segments");
        RamblerPauseButton.dismissPausedBar();
        RamblerLivePreviewRuntime.releaseAfterPause();
        notifyListener(State.IDLE, 0L, false);
    }

    /**
     * Voice typing attached to a text field, maybe another one. A paused dictation is kept: its bar
     * stays visible, and the words only go where the user taps the check mark.
     */
    static void onFieldChanged() {
        leavingField = false;
        returnToPausedIfStopped();
    }

    /** Voice typing left its text field, so a stop that follows isn't the user cancelling. */
    static void onFieldLeft() {
        leavingField = true;
    }

    /**
     * After resuming, Gboard can stop without giving us text: nothing was said, the user left the
     * field, or closed an error. Goes back to the paused bar then, so earlier words stay in reach.
     */
    static void returnToPausedIfStopped() {
        if (state != State.RESUMED_LISTENING) {
            return;
        }
        MAIN.removeCallbacks(RETURN_TO_PAUSED);
        MAIN.postDelayed(RETURN_TO_PAUSED, RETURN_TO_PAUSED_DELAY_MS);
    }

    private static void returnToPausedNow() {
        if (state != State.RESUMED_LISTENING) {
            return;
        }
        String gboard = RamblerSpacebarTrigger.activeStateNameOrNull();
        if ("PROCESSING".equals(gboard) || "RETRYING".equals(gboard)) {
            MAIN.postDelayed(RETURN_TO_PAUSED, RETURN_TO_PAUSED_DELAY_MS);
            return;
        }
        if ("WAITING".equals(gboard) || "LISTENING".equals(gboard)
                || "ERROR".equals(gboard) || "POST_SESSION_NOTICE".equals(gboard)) {
            // Still going, or Gboard is showing a message. Its next change brings us back here.
            return;
        }
        long elapsed;
        synchronized (LOCK) {
            if (state != State.RESUMED_LISTENING) {
                return;
            }
            if (TEXT_SEGMENTS.isEmpty()) {
                resetStateLocked();
                return;
            }
            elapsed = backToPausedLocked();
            lateTextPossible = true;
        }
        logInfo("stopped without text after resuming; returning to PAUSED");
        showPausedAgain(elapsed);
    }

    private static long backToPausedLocked() {
        if (segmentStartElapsedMs > 0L) {
            accumulatedMs += Math.max(0L, clock.elapsedRealtime() - segmentStartElapsedMs);
            segmentStartElapsedMs = 0L;
        }
        voiceStopReceived = true;
        state = State.PAUSED;
        return accumulatedMs;
    }

    private static void showPausedAgain(long elapsed) {
        RamblerPauseButton.reshowPausedBar(elapsed);
        RamblerLivePreviewRuntime.holdForPause();
        notifyListener(State.PAUSED, elapsed, false);
    }

    /**
     * Joins consecutive transcript segments cleanly:
     * <ul>
     *   <li>Removes duplicated pre-existing text prefixes when Append-only is OFF.</li>
     *   <li>Removes a trailing period after dangling connectors/prepositions/articles (EN/FR)
     *       and lowercases the next ordinary word so mid-sentence pauses read naturally.</li>
     *   <li>Preserves {@code "I"}, contractions ({@code "I'm"}, {@code "I'll"}), acronyms
     *       ({@code "API"}), ellipses ({@code "..."}), and dotted abbreviations ({@code "e.g."}).</li>
     * </ul>
     */
    static String joinSegments(List<String> segments, String preExistingBeforeCursor) {
        if (segments == null || segments.isEmpty()) {
            return "";
        }
        String prefix = preExistingBeforeCursor == null ? "" : preExistingBeforeCursor.trim();
        List<String> cleaned = new ArrayList<String>(segments.size());
        boolean firstStartsWithPrefix = false;
        for (int i = 0; i < segments.size(); i++) {
            String raw = segments.get(i);
            if (raw == null) {
                continue;
            }
            String s = raw.trim();
            if (s.isEmpty()) {
                continue;
            }
            if (cleaned.isEmpty()) {
                if (!prefix.isEmpty() && startsWithPrefixBoundary(s, prefix)) {
                    firstStartsWithPrefix = true;
                }
                cleaned.add(s);
            } else {
                if (firstStartsWithPrefix && startsWithPrefixBoundary(s, prefix)) {
                    s = s.substring(prefix.length()).trim();
                }
                if (!s.isEmpty()) {
                    cleaned.add(s);
                }
            }
        }
        if (cleaned.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(cleaned.get(0));
        for (int i = 1; i < cleaned.size(); i++) {
            String next = cleaned.get(i);
            String prev = out.toString();
            boolean lowerNext = false;

            if (endsWithDanglingPeriod(prev)) {
                out.setLength(out.length() - 1);
                lowerNext = shouldLowercaseFirstWord(next);
            } else if (endsWithContinuationPunctuation(prev)) {
                lowerNext = shouldLowercaseFirstWord(next);
            }

            if (lowerNext && !next.isEmpty()) {
                next = Character.toLowerCase(next.charAt(0)) + next.substring(1);
            }

            if (out.length() > 0 && !Character.isWhitespace(out.charAt(out.length() - 1))
                    && !startsWithClosingPunctuation(next)) {
                out.append(' ');
            }
            out.append(next);
        }
        return out.toString();
    }

    private static boolean startsWithPrefixBoundary(String text, String prefix) {
        if (!text.startsWith(prefix)) {
            return false;
        }
        return text.length() == prefix.length() || Character.isWhitespace(text.charAt(prefix.length()));
    }

    private static boolean endsWithDanglingPeriod(String text) {
        int len = text.length();
        if (len < 2 || text.charAt(len - 1) != '.') {
            return false;
        }
        // Keep ellipses ("...") and dotted abbreviations ("e.g.", "Mr.", "Dr.").
        if (text.charAt(len - 2) == '.' || DOTTED_ABBREVIATION.matcher(text).find()) {
            return false;
        }
        int end = len - 1;
        int start = end;
        while (start > 0 && Character.isLetter(text.charAt(start - 1))) {
            start--;
        }
        if (start == end) {
            return false;
        }
        String lastWord = text.substring(start, end).toLowerCase(Locale.ROOT);
        return DANGLING_WORDS.contains(lastWord);
    }

    private static boolean endsWithContinuationPunctuation(String text) {
        if (text.isEmpty()) {
            return false;
        }
        char last = text.charAt(text.length() - 1);
        return last == ',' || last == ';' || last == ':' || last == '-' || last == '\u2014';
    }

    private static boolean startsWithClosingPunctuation(String text) {
        if (text.isEmpty()) {
            return false;
        }
        char first = text.charAt(0);
        return first == ',' || first == '.' || first == '?' || first == '!'
                || first == ':' || first == ';';
    }

    private static boolean shouldLowercaseFirstWord(String next) {
        if (next.isEmpty() || !Character.isUpperCase(next.charAt(0))) {
            return false;
        }
        int end = 0;
        while (end < next.length()) {
            char c = next.charAt(end);
            if (Character.isLetter(c) || c == '\'' || c == '\u2019') {
                end++;
            } else {
                break;
            }
        }
        String word = next.substring(0, end);
        // Preserve English "I" and its contractions.
        if ("I".equals(word) || word.startsWith("I'") || word.startsWith("I\u2019")) {
            return false;
        }
        // Preserve all-caps acronyms (e.g. "API", "SQL", "JSON").
        if (word.length() >= 2 && word.equals(word.toUpperCase(Locale.ROOT))) {
            return false;
        }
        return word.length() >= 2 && Character.isLowerCase(word.charAt(1));
    }

    private static void deliverCombinedFromPaused(boolean postIfNeeded) {
        final RamblerRotationRuntime.Host deliverHost;
        final Object deliverResult;
        final Object deliverMode;
        final String deliverExtra;
        final List<String> snapshot;
        final long elapsed;
        synchronized (LOCK) {
            elapsed = accumulatedMs;
            if (TEXT_SEGMENTS.isEmpty() || lastHost == null || lastResult == null) {
                resetStateLocked();
                RamblerPauseButton.dismissPausedBar();
                RamblerLivePreviewRuntime.releaseAfterPause();
                notifyListener(State.IDLE, 0L, false);
                return;
            }
            deliverHost = lastHost;
            deliverResult = lastResult;
            deliverMode = lastMode;
            deliverExtra = lastExtra;
            snapshot = new ArrayList<String>(TEXT_SEGMENTS);
            pendingOverrideSegments = snapshot;
            pendingOverrideSpeakingMs = elapsed;
            TEXT_SEGMENTS.clear();
            state = State.IDLE;
            accumulatedMs = 0L;
            segmentStartElapsedMs = 0L;
            lastHost = null;
            lastResult = null;
            lastMode = null;
            lastExtra = null;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            voiceStopReceived = false;
            resumeWaitingForVoiceStop = false;
            savedAppContext = null;
            lateTextPossible = false;
            resumedIsLive = false;
        }

        cancelTimers();
        RamblerPauseButton.dismissPausedBar();
        RamblerLivePreviewRuntime.releaseAfterPause();
        notifyListener(State.IDLE, 0L, false);

        Runnable deliverTask = () -> {
            try {
                deliverHost.ramblerRotationDeliver(deliverResult, deliverMode, deliverExtra);
            } catch (Throwable err) {
                logInfo("ramblerRotationDeliver failed: " + err.getClass().getSimpleName());
            }
            synchronized (LOCK) {
                if (pendingOverrideSegments != snapshot) {
                    return;
                }
                pendingOverrideSegments = null;
                pendingOverrideSpeakingMs = 0L;
                if (state != State.IDLE) {
                    return;
                }
                TEXT_SEGMENTS.clear();
                TEXT_SEGMENTS.addAll(snapshot);
                accumulatedMs = elapsed;
                lastHost = deliverHost;
                lastResult = deliverResult;
                lastMode = deliverMode;
                lastExtra = deliverExtra;
                voiceStopReceived = true;
                state = State.PAUSED;
            }
            logInfo("Gboard didn't insert the words; keeping them paused");
            showPausedAgain(elapsed);
        };
        if (postIfNeeded || Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(deliverTask);
        } else {
            deliverTask.run();
        }
    }

    private static void settlePausedSegmentIfStillWaiting(String reason) {
        boolean doFinish;
        boolean doResume;
        Context ctx;
        long elapsed;
        synchronized (LOCK) {
            if (state != State.PAUSING_SEGMENT) {
                return;
            }
            elapsed = accumulatedMs;
            doFinish = finishAfterCapture;
            doResume = resumeAfterCapture;
            ctx = savedAppContext;
            finishAfterCapture = false;
            resumeAfterCapture = false;
            lateTextPossible = !"voiceError".equals(reason);
            state = State.PAUSED;
        }
        cancelTimers();
        logInfo("settled pausing segment via " + reason + " finish=" + doFinish + " resume=" + doResume);
        if (doFinish) {
            deliverCombinedFromPaused(true);
        } else if (doResume) {
            triggerOrDeferResume(ctx);
        } else {
            notifyListener(State.PAUSED, elapsed, false);
        }
    }

    private static void scheduleCaptureTimeout() {
        Runnable prev;
        Runnable timeout = () -> settlePausedSegmentIfStillWaiting("timeout");
        synchronized (LOCK) {
            prev = captureTimeoutRunnable;
            captureTimeoutRunnable = timeout;
        }
        if (prev != null) {
            MAIN.removeCallbacks(prev);
        }
        MAIN.postDelayed(timeout, PAUSE_CAPTURE_TIMEOUT_MS);
    }

    private static void scheduleDelayedResume(Context ctx) {
        Runnable prev;
        final Context targetCtx = ctx;
        Runnable resumeTask = () -> {
            synchronized (LOCK) {
                resumeDelayRunnable = null;
                voiceStopReceived = true;
                resumeWaitingForVoiceStop = false;
            }
            resumeLiveSession(targetCtx);
        };
        synchronized (LOCK) {
            prev = resumeDelayRunnable;
            resumeDelayRunnable = resumeTask;
        }
        if (prev != null) {
            MAIN.removeCallbacks(prev);
        }
        MAIN.postDelayed(resumeTask, RESUME_SETTLE_DELAY_MS);
    }

    private static void cancelTimers() {
        Runnable timeout;
        Runnable grace;
        Runnable resume;
        synchronized (LOCK) {
            timeout = captureTimeoutRunnable;
            captureTimeoutRunnable = null;
            grace = voiceStopGraceRunnable;
            voiceStopGraceRunnable = null;
            resume = resumeDelayRunnable;
            resumeDelayRunnable = null;
        }
        if (timeout != null) {
            MAIN.removeCallbacks(timeout);
        }
        if (grace != null) {
            MAIN.removeCallbacks(grace);
        }
        if (resume != null) {
            MAIN.removeCallbacks(resume);
        }
    }

    private static Runnable getOrClearVoiceStopGrace(boolean clear) {
        synchronized (LOCK) {
            Runnable r = voiceStopGraceRunnable;
            if (clear) {
                voiceStopGraceRunnable = null;
            }
            return r;
        }
    }

    private static void resetStateLocked() {
        TEXT_SEGMENTS.clear();
        state = State.IDLE;
        accumulatedMs = 0L;
        segmentStartElapsedMs = 0L;
        lastHost = null;
        lastResult = null;
        lastMode = null;
        lastExtra = null;
        finishAfterCapture = false;
        resumeAfterCapture = false;
        voiceStopReceived = false;
        resumeWaitingForVoiceStop = false;
        savedAppContext = null;
        lateTextPossible = false;
        resumedIsLive = false;
    }

    private static void notifyListener(State s, long elapsedMs, boolean finishing) {
        Listener l = listener;
        if (l == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            l.onStateChanged(s, elapsedMs, finishing);
        } else {
            MAIN.post(() -> l.onStateChanged(s, elapsedMs, finishing));
        }
    }

    private static void toast(Context context, String msg) {
        RamblerKeyboardMessage.show(context, msg);
    }

    private static void logInfo(String msg) {
        try {
            RamblerLog.i(TAG, "PauseResume: " + msg);
        } catch (Throwable ignored) {
        }
    }
}
