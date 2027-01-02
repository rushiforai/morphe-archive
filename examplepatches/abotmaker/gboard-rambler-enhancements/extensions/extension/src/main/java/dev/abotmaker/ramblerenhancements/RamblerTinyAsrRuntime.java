package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Offline dictation with Telegram's TinyASR, with pause and resume and its own control bar
 * ({@link RamblerTinyAsrBar}).
 *
 * <p>Spoken words are only thrown away when the user cancels. Whatever else ends a dictation early
 * (the keyboard closes, the microphone is taken, the text can't be inserted) leaves it paused, so
 * the words can still be inserted.</p>
 *
 * <p>Everything here runs on the main thread, except recording, which has a thread per part, and
 * the model, which is only touched on {@link #WORKER}. The model is loaded for the first dictation
 * and freed after {@value #IDLE_UNLOAD_DELAY_MS} ms without one.</p>
 */
public final class RamblerTinyAsrRuntime {
    private static final String TAG = "RamblerTinyAsr";
    private static final int SAMPLE_RATE_HZ = 16000;
    private static final int READ_SAMPLES = 512; // 32 ms, as Gboard reads for Rambler
    private static final int CHUNK_SAMPLES = RamblerTinyAsrAudio.CHUNK_SAMPLES;
    private static final int CHUNKS_PER_SECOND = SAMPLE_RATE_HZ / CHUNK_SAMPLES;
    /** Up to 5 minutes, about 10 MB. Longer dictations can't be written again in another language. */
    private static final int MAX_KEPT_CHUNKS = 300 * CHUNKS_PER_SECOND;
    /** Anyone who switches the language this soon only noticed the wrong one. */
    private static final int REDO_CHUNKS = 3 * CHUNKS_PER_SECOND;
    private static final int BEAM = 4;
    /** Checked with recordings of 5 seconds. Any less and it is wrong more often. */
    private static final int CHECKED_SPEECH_SAMPLES = 5 * SAMPLE_RATE_HZ;
    private static final int CHECKED_CHUNKS = 15 * CHUNKS_PER_SECOND;
    /** How much more it has to sound like another language before that is said. */
    private static final float SOUNDS_LIKE_FACTOR = 3f;
    private static final long IDLE_UNLOAD_DELAY_MS = 90_000L;
    /** Used unless the user chose a "Maximum length". Hands-free would never stop otherwise. */
    static final int DEFAULT_MAX_SECONDS = 300;
    /** Same as {@link RamblerRotationRuntime} gives a cloud dictation. */
    private static final long ROTATION_GRACE_MS = 2500L;
    private static final float CONTEXT_BIASING_SCORE = 1.5f;
    static final int MAX_BIASING_WORDS = 200;
    /** Longer than Gboard needs to minimize the keyboard or bring it back. */
    private static final long SIZE_SWITCH_GRACE_MS = 900L;

    enum State {
        IDLE,
        LISTENING,
        PAUSING,
        PAUSED,
        FINISHING
    }

    /** Runs a part of a dictation. Tests replace it, as they have no microphone or model. */
    interface Recorder {
        void start(Part part);
    }

    /** What only works with the models. Tests replace it too. */
    interface Listener {
        /** Writes the recording down in another language. Null if that failed. */
        void readAgain(RamblerTinyAsrTake take, RamblerTinyAsrModels.ResolvedModel model,
                Consumer<String> done);

        /** Names the user's language that it sounds like more than the one used, or null. */
        void checkLanguage(Context context, RamblerTinyAsrTake take, Consumer<String> done);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Recorder REAL_RECORDER = RamblerTinyAsrRuntime::startRecording;
    private static final Listener REAL_LISTENER = new Listener() {
        @Override
        public void readAgain(RamblerTinyAsrTake take, RamblerTinyAsrModels.ResolvedModel model,
                Consumer<String> done) {
            WORKER.execute(() -> {
                String text = readAgainOnWorker(take, model);
                MAIN.post(() -> done.accept(text));
            });
        }

        @Override
        public void checkLanguage(Context context, RamblerTinyAsrTake take, Consumer<String> done) {
            WORKER.execute(() -> {
                String language = soundsLikeOnWorker(context, take);
                MAIN.post(() -> done.accept(language));
            });
        }
    };
    private static Recorder recorder = REAL_RECORDER;
    private static Listener listener = REAL_LISTENER;

    private static volatile State state = State.IDLE;
    private static volatile Part activePart;
    private static Context appContext;

    /** The finished parts of a dictation that was paused. */
    private static final List<String> SEGMENTS = new ArrayList<String>();
    private static long spokenMs;
    /** Elapsed time when the user stopped listening to finish, for wait-time stats (0 if paused). */
    private static long commitRequestedElapsedMs;
    /** What was heard in those parts, and the languages it was written down in. */
    private static final List<RamblerTinyAsrAudio> RECORDINGS = new ArrayList<RamblerTinyAsrAudio>();
    private static final Set<String> LANGUAGES_USED = new LinkedHashSet<String>();
    private static boolean resumeAfterPause;
    private static boolean commitAfterPause;
    /** Dictation was started again while the last one was still being written out. */
    private static boolean restartAfterFinish;
    /** The keyboard closed or moved on to another text box, so there is nowhere to insert text. */
    private static boolean fieldLeft;
    private static boolean pausedByLeaving;
    /** Paused by leaving the text box, so there is nothing to come back to without words. */
    private static boolean pointlessIfEmpty;
    private static long fieldLeftAtMs;
    private static boolean leavePending;
    private static int startOrientation;

    // Only on the WORKER thread.
    private static boolean workerPinned;
    private static int workerBigCores;
    private static long cachedModelsHandle;
    private static boolean cachedWithParagraphs;
    private static String cachedPackId;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "TinyAsrWorker");
        t.setDaemon(true);
        return t;
    });

    /** One at a time, so a new recording never opens the microphone before the last one let go. */
    private static final ExecutorService CAPTURE = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "TinyAsrAudioCapture");
        t.setDaemon(true);
        return t;
    });

    private static final Runnable IDLE_UNLOAD_TASK = () -> {
        if (state == State.IDLE || state == State.PAUSED) {
            unloadModelsAsync();
        }
    };

    private static final Runnable LEAVE_AFTER_SWITCH = () -> {
        leavePending = false;
        leaveField();
    };

    /** One stretch of listening, up to a pause or the end. */
    static final class Part {
        final Context appContext;
        /** What to listen for. The user can switch it at any time. */
        volatile RamblerTinyAsrModels.ResolvedModel resolved;
        final String biasingWords;
        /** What was said before the last pause. */
        final String earlierWords;
        final long earlierMs;
        final long startElapsedMs = SystemClock.elapsedRealtime();
        final AtomicBoolean recording = new AtomicBoolean(true);
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        /** Ended by a problem, not by the user. */
        volatile boolean failed;
        final RamblerTinyAsrAudio audio = new RamblerTinyAsrAudio();
        /** How much of the audio may stay in memory after it was written down. */
        final int keptChunks;
        volatile AudioRecord audioRecord;
        /** Words in the language that is listened for now, and those from before it was switched. */
        final StringBuilder committed = new StringBuilder();
        String before = "";
        /** The languages with any words. */
        final Set<String> languages = new LinkedHashSet<String>();
        private long stopElapsedMs;

        Part(
                Context appContext,
                RamblerTinyAsrModels.ResolvedModel resolved,
                String biasingWords,
                String earlierWords,
                long earlierMs,
                int keptChunks) {
            this.appContext = appContext;
            this.resolved = resolved;
            this.biasingWords = biasingWords;
            this.earlierWords = earlierWords;
            this.earlierMs = earlierMs;
            this.keptChunks = keptChunks;
        }

        String words() {
            return joinPreview(before, committed.toString());
        }

        void stopRecording() {
            recording.set(false);
            if (stopElapsedMs == 0L) {
                stopElapsedMs = SystemClock.elapsedRealtime();
            }
            AudioRecord rec = audioRecord;
            if (rec != null) {
                try {
                    if (rec.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                        rec.stop();
                    }
                } catch (Throwable ignored) {
                    // The recording thread may have released it already.
                }
            }
        }

        long lengthMs() {
            long end = stopElapsedMs == 0L ? SystemClock.elapsedRealtime() : stopElapsedMs;
            return Math.max(0L, end - startElapsedMs);
        }

        long totalMs() {
            return earlierMs + lengthMs();
        }
    }

    private RamblerTinyAsrRuntime() {
    }

    static void resetForTesting(Recorder testRecorder) {
        resetForTesting(testRecorder, null);
    }

    static void resetForTesting(Recorder testRecorder, Listener testListener) {
        recorder = testRecorder == null ? REAL_RECORDER : testRecorder;
        listener = testListener == null ? REAL_LISTENER : testListener;
        MAIN.removeCallbacks(IDLE_UNLOAD_TASK);
        MAIN.removeCallbacks(LEAVE_AFTER_SWITCH);
        leavePending = false;
        activePart = null;
        appContext = null;
        restartAfterFinish = false;
        fieldLeft = false;
        pausedByLeaving = false;
        clearDictation();
    }

    static State getState() {
        return state;
    }

    public static boolean isActive() {
        return state != State.IDLE;
    }

    /** Listening, or about to once the last part is written out. */
    static boolean isListeningOrStarting() {
        return state == State.LISTENING
                || (state == State.FINISHING && restartAfterFinish)
                || (state == State.PAUSING && resumeAfterPause);
    }

    /** Whether a new dictation should run on the phone instead of in the cloud. */
    public static boolean shouldHandleNewDictation(Context context) {
        if (context == null || !RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return false;
        }
        String engine = RamblerEnhancementsSettings.readVoiceEngine(context);
        if (RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL.equals(engine)) {
            return true;
        }
        return RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)
                && !isNetworkOnline(context)
                && RamblerTinyAsrModels.hasAnyReadyModel(context);
    }

    /**
     * Whether the phone may step in for Google's separate voice keyboard. Gboard only opens that
     * when it can't reach Google itself, so Automatic doesn't check the connection again.
     */
    static boolean canReplaceVoiceKeyboard(Context context) {
        String engine = RamblerEnhancementsSettings.readVoiceEngine(context);
        return RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL.equals(engine)
                || (RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)
                        && RamblerTinyAsrModels.hasAnyReadyModel(context));
    }

    /** What the space bar and the mic button do: start, finish, or carry on after a pause. */
    public static void toggle(Context context) {
        switch (state) {
            case LISTENING:
                stopAndCommit();
                break;
            case PAUSING:
            case PAUSED:
                resumeFromPaused(context);
                break;
            case FINISHING:
                restartAfterFinish = true;
                break;
            case IDLE:
                startPart(context, false);
                break;
        }
    }

    static void resumeFromPaused(Context context) {
        if (state == State.PAUSING) {
            resumeAfterPause = true;
            commitAfterPause = false;
        } else if (state == State.PAUSED) {
            startPart(context != null ? context : appContext, true);
        }
    }

    /** The user let go of the space bar. */
    static void onHoldReleased() {
        if (state == State.LISTENING) {
            stopAndCommit();
        } else if (state == State.FINISHING) {
            restartAfterFinish = false;
        } else if (state == State.PAUSING && resumeAfterPause) {
            resumeAfterPause = false;
            commitAfterPause = true;
        }
    }

    private static void startPart(Context context, boolean resuming) {
        if (context == null || !RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return;
        }
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        appContext = app;

        String keyboardLocale = resolveActiveLocaleTag(app);
        String wanted = RamblerTinyAsrModels.languageToUse(app, keyboardLocale);
        RamblerTinyAsrModels.ResolvedModel resolved =
                RamblerTinyAsrModels.resolveReadyModel(app, wanted, keyboardLocale);
        if (resolved == null) {
            RamblerLog.w(TAG, "not started, language not downloaded: keyboard=" + keyboardLocale
                    + " chosen=" + wanted);
            RamblerKeyboardMessage.showLong(
                    app, RamblerTinyAsrModels.missingLanguageMessage(app, keyboardLocale));
            return;
        }
        if (app.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            RamblerLog.w(TAG, "not started, no microphone permission");
            RamblerKeyboardMessage.showLong(
                    app, RamblerText.get(app, R.string.rambler_local_asr_toast_no_mic_perm));
            return;
        }

        MAIN.removeCallbacks(IDLE_UNLOAD_TASK);
        if (!resuming) {
            clearDictation();
            RamblerLearnedFixesTracker.onVoiceStart();
            RamblerPostDictationByok.onNewDictationStarted();
        }
        resumeAfterPause = false;
        commitAfterPause = false;
        restartAfterFinish = false;
        pausedByLeaving = false;
        pointlessIfEmpty = false;
        fieldLeft = false;
        startOrientation = orientation(app);
        String earlier = RamblerPauseResumeRuntime.joinSegments(SEGMENTS, null);
        int kept = 0;
        for (RamblerTinyAsrAudio audio : RECORDINGS) {
            kept += audio.size();
        }
        final Part part = new Part(
                app, resolved, collectBiasingWords(app), earlier, spokenMs,
                RamblerTinyAsrModels.spokenLanguages(app).isEmpty()
                        ? 0 : Math.max(0, MAX_KEPT_CHUNKS - kept));
        activePart = part;
        state = State.LISTENING;
        RamblerLog.i(TAG, (resuming ? "resume" : "start")
                + " pack=" + resolved.pack.id + " lang=" + resolved.languageCode
                + " engine=" + RamblerEnhancementsSettings.readVoiceEngine(app));

        RamblerTinyAsrBar.showListening(app, () -> onBarUnavailable(part));
        if (showsLivePreview(app)) {
            if (!earlier.isEmpty()) {
                RamblerLivePreviewOverlay.update(earlier, "");
            } else if (RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(app)) {
                RamblerLivePreviewOverlay.showListening();
            }
        }
        RamblerDictationHaptics.playCue(app, RamblerDictationHaptics.Cue.START);
        RamblerDictationSounds.playCue(app, RamblerDictationSounds.Cue.START);
        recorder.start(part);
    }

    /** A setting left on by an earlier install does nothing once its page is gone. */
    private static boolean showsLivePreview(Context context) {
        return RamblerDynamicConfig.FEATURE_LIVE_PREVIEW
                && RamblerEnhancementsSettings.readLivePreviewEnabled(context);
    }

    /**
     * The language button: on to the user's next language. What was said before stays as it is,
     * unless that was only a moment ago.
     */
    static void switchLanguage() {
        if (appContext == null || state == State.IDLE || state == State.FINISHING) {
            return;
        }
        List<String> spoken = RamblerTinyAsrModels.spokenLanguages(appContext);
        if (spoken.isEmpty()) {
            return;
        }
        String next = RamblerTinyAsrModels.nextLanguage(spoken, currentLanguage(appContext));
        RamblerTinyAsrModels.ResolvedModel model =
                RamblerTinyAsrModels.resolveReadyModel(appContext, next, next);
        if (model == null) {
            return;
        }
        RamblerTinyAsrModels.useLanguage(appContext, next, resolveActiveLocaleTag(appContext));
        Part part = activePart;
        if (part != null && state == State.LISTENING) {
            part.resolved = model;
        }
        RamblerLog.i(TAG, "language switched to " + next + " state=" + state);
        RamblerDictationHaptics.playDetentCue(appContext);
        RamblerTinyAsrBar.onLanguageChanged();
    }

    static String currentLanguage(Context context) {
        return RamblerEnhancementsSettings.readLocalAsrLanguage(context);
    }

    private static void startRecording(Part part) {
        CAPTURE.execute(() -> runAudioCapture(part));
        WORKER.execute(() -> runInference(part));
    }

    /** Never listen without a visible way to stop, such as while the keyboard is minimized. */
    private static void onBarUnavailable(Part part) {
        if (part != activePart || state != State.LISTENING) {
            return;
        }
        RamblerKeyboardMessage.showLong(part.appContext, RamblerText.get(
                part.appContext, R.string.rambler_local_asr_toast_no_bar));
        stopAndCommit();
    }

    /** Stops the microphone and keeps the words until the user carries on, inserts or cancels. */
    public static void pauseListening() {
        if (state == State.PAUSING) {
            resumeAfterPause = false;
            return;
        }
        if (state == State.FINISHING) {
            restartAfterFinish = false;
            return;
        }
        Part part = activePart;
        if (state != State.LISTENING || part == null) {
            return;
        }
        pausePart(part);
        RamblerTinyAsrBar.showPaused(part.appContext, part.totalMs(), part.earlierWords);
        if (showsLivePreview(part.appContext)) {
            RamblerLivePreviewOverlay.markPaused();
        }
        RamblerDictationHaptics.playPauseCue(part.appContext);
    }

    private static void pausePart(Part part) {
        state = State.PAUSING;
        resumeAfterPause = false;
        commitAfterPause = false;
        part.stopRecording();
        RamblerLog.i(TAG, "pause requested");
    }

    /** The check mark: finish and insert everything, whether listening or paused. */
    public static void stopAndCommit() {
        Part part = activePart;
        if (state == State.PAUSED) {
            commitRequestedElapsedMs = 0L;
            RamblerDictationHaptics.playCue(appContext, RamblerDictationHaptics.Cue.STOP);
            commitSegments();
        } else if (state == State.PAUSING) {
            commitAfterPause = true;
            resumeAfterPause = false;
            commitRequestedElapsedMs = SystemClock.elapsedRealtime();
            RamblerTinyAsrBar.showFinishing(appContext);
        } else if (state == State.LISTENING && part != null) {
            state = State.FINISHING;
            part.stopRecording();
            commitRequestedElapsedMs = part.stopElapsedMs;
            RamblerTinyAsrBar.showFinishing(part.appContext);
            if (showsLivePreview(part.appContext)) {
                RamblerLivePreviewOverlay.markProcessing();
            }
            // The done sound follows once the text is in, the same as for a cloud dictation.
            RamblerDictationHaptics.playCue(part.appContext, RamblerDictationHaptics.Cue.STOP);
        }
    }

    public static void cancelAndDiscard() {
        if (state == State.IDLE) {
            return;
        }
        Part part = activePart;
        activePart = null;
        if (part != null) {
            part.cancelled.set(true);
            part.stopRecording();
            part.audio.clear();
        }
        restartAfterFinish = false;
        endDictation();
        RamblerDictationHaptics.playCue(appContext, RamblerDictationHaptics.Cue.CANCEL);
    }

    /** The keyboard closes, or moves to another text box. Stops listening but keeps the words. */
    static void onFieldLeft() {
        if (state != State.IDLE && RamblerTinyAsrBar.isSwitchingSize()) {
            // The keyboard is only being minimized or brought back. The user keeps talking.
            leavePending = true;
            MAIN.removeCallbacks(LEAVE_AFTER_SWITCH);
            MAIN.postDelayed(LEAVE_AFTER_SWITCH, SIZE_SWITCH_GRACE_MS);
            return;
        }
        leaveField();
    }

    private static void leaveField() {
        fieldLeft = true;
        fieldLeftAtMs = SystemClock.elapsedRealtime();
        restartAfterFinish = false;
        if (state == State.IDLE) {
            return;
        }
        Part part = activePart;
        if (state == State.LISTENING && part != null) {
            pausePart(part);
            pausedByLeaving = true;
            pointlessIfEmpty = true;
        } else if (state == State.FINISHING) {
            // The next text box may be another one, where these words don't belong.
            state = State.PAUSING;
            pointlessIfEmpty = true;
        }
        resumeAfterPause = false;
        commitAfterPause = false;
        RamblerTinyAsrBar.dismiss();
        RamblerLivePreviewOverlay.hide();
    }

    /** The keyboard is open again, maybe on another text box. */
    static void onFieldReady() {
        if (leavePending) {
            leavePending = false;
            MAIN.removeCallbacks(LEAVE_AFTER_SWITCH);
            return;
        }
        fieldLeft = false;
        boolean resume = pausedByLeaving
                && (!RamblerDynamicConfig.FEATURE_ROTATION_GRACE
                        || RamblerEnhancementsSettings.readSurviveScreenRotation(appContext))
                && orientation(appContext) != startOrientation
                && SystemClock.elapsedRealtime() - fieldLeftAtMs <= ROTATION_GRACE_MS;
        pausedByLeaving = false;
        if (state != State.PAUSED && state != State.PAUSING) {
            return;
        }
        if (resume) {
            resumeFromPaused(appContext);
        } else if (state == State.PAUSED && pointlessIfEmpty && SEGMENTS.isEmpty()) {
            endDictation();
        } else {
            showPausedBar();
        }
    }

    private static int orientation(Context context) {
        return context == null ? 0 : context.getResources().getConfiguration().orientation;
    }

    /** Called on the main thread once everything said in {@code part} is written out. */
    static void onPartDone(Part part, String text) {
        if (part != activePart) {
            return; // Cancelled.
        }
        activePart = null;
        part.stopRecording();
        spokenMs = part.totalMs();
        if (text != null && !text.trim().isEmpty()) {
            SEGMENTS.add(text.trim());
            if (part.languages.isEmpty()) {
                LANGUAGES_USED.add(part.resolved.languageCode);
            }
            LANGUAGES_USED.addAll(part.languages);
        }
        RECORDINGS.add(part.audio);
        if (state == State.PAUSING && !commitAfterPause) {
            boolean resume = resumeAfterPause;
            if (!resume && !fieldLeft && pointlessIfEmpty && SEGMENTS.isEmpty()) {
                endDictation();
                return;
            }
            enterPaused();
            if (resume) {
                startPart(part.appContext, true);
            }
        } else if (part.failed && state == State.LISTENING && !SEGMENTS.isEmpty()) {
            enterPaused();
        } else if (part.failed && SEGMENTS.isEmpty()) {
            // The reason is on screen already.
            endDictation();
            RamblerDictationHaptics.playCue(part.appContext, RamblerDictationHaptics.Cue.ERROR);
        } else {
            if (commitRequestedElapsedMs == 0L && part.stopElapsedMs > 0L) {
                commitRequestedElapsedMs = part.stopElapsedMs;
            }
            commitSegments();
        }
    }

    private static void enterPaused() {
        state = State.PAUSED;
        resumeAfterPause = false;
        commitAfterPause = false;
        scheduleUnload();
        if (!fieldLeft) {
            showPausedBar();
        }
    }

    private static void showPausedBar() {
        Part part = activePart;
        String words = part != null
                ? part.earlierWords
                : RamblerPauseResumeRuntime.joinSegments(SEGMENTS, null);
        words = RamblerTextPipeline.withoutLineBreaks(words); // There is only room for the end.
        RamblerTinyAsrBar.showPaused(appContext, part != null ? part.totalMs() : spokenMs, words);
        if (showsLivePreview(appContext)) {
            if (!words.isEmpty()) {
                RamblerLivePreviewOverlay.update(words, "");
            }
            RamblerLivePreviewOverlay.markPaused();
        }
    }

    private static void commitSegments() {
        Context ctx = appContext;
        List<String> words = new ArrayList<String>(SEGMENTS);
        List<RamblerTinyAsrAudio> recordings = new ArrayList<RamblerTinyAsrAudio>(RECORDINGS);
        List<String> languages = new ArrayList<String>(LANGUAGES_USED);
        long length = spokenMs;
        long waitMs = commitRequestedElapsedMs > 0L
                ? Math.max(0L, SystemClock.elapsedRealtime() - commitRequestedElapsedMs)
                : 0L;
        boolean restart = restartAfterFinish;
        restartAfterFinish = false;
        boolean inserting = !words.isEmpty() && !fieldLeft;
        endDictation(inserting && !restart);
        if (words.isEmpty()) {
            if (!restart && !fieldLeft) {
                RamblerLog.i(TAG, "nothing heard");
                RamblerKeyboardMessage.show(
                        ctx, RamblerText.get(ctx, R.string.rambler_local_asr_toast_nothing_heard));
                RamblerDictationHaptics.playCue(ctx, RamblerDictationHaptics.Cue.ERROR);
            }
        } else if (fieldLeft || !insert(
                ctx, words, takeOf(ctx, recordings, languages, restart), length, waitMs)) {
            RamblerLog.w(TAG, "could not insert, keeping the words: fieldLeft=" + fieldLeft);
            SEGMENTS.addAll(words);
            RECORDINGS.addAll(recordings);
            LANGUAGES_USED.addAll(languages);
            spokenMs = length;
            enterPaused();
            if (!fieldLeft) {
                RamblerKeyboardMessage.showLong(
                        ctx, RamblerText.get(ctx, R.string.rambler_local_asr_toast_kept));
            }
            return;
        }
        if (restart) {
            startPart(ctx, false);
        }
    }

    /** The recording, if there is another language to write it in and all of it was kept. */
    private static RamblerTinyAsrTake takeOf(
            Context context, List<RamblerTinyAsrAudio> recordings, List<String> languages,
            boolean restarting) {
        List<String> spoken = RamblerTinyAsrModels.spokenLanguages(context);
        if (spoken.isEmpty() || restarting) {
            return null;
        }
        List<RamblerTinyAsrAudio> heard = new ArrayList<RamblerTinyAsrAudio>();
        for (RamblerTinyAsrAudio audio : recordings) {
            if (audio.size() == 0) {
                continue;
            }
            if (!audio.isWhole()) {
                return null;
            }
            heard.add(audio);
        }
        return heard.isEmpty() ? null : new RamblerTinyAsrTake(
                heard, spoken, languages.size() == 1 ? languages.get(0) : null,
                collectBiasingWords(context));
    }

    /**
     * Writes a dictation down again in another language.
     *
     * @param done gets the words on the main thread, empty if there were none, null on a problem
     */
    static void readAgain(
            Context context, RamblerTinyAsrTake take, String language, Consumer<String> done) {
        RamblerTinyAsrModels.ResolvedModel model =
                RamblerTinyAsrModels.resolveReadyModel(context, language, language);
        if (model == null) {
            done.accept(null);
            return;
        }
        MAIN.removeCallbacks(IDLE_UNLOAD_TASK);
        listener.readAgain(take, model, text -> {
            if (state == State.IDLE || state == State.PAUSED) {
                scheduleUnload();
            }
            done.accept(text);
        });
    }

    /** Finds out if a dictation sounds like another of the user's languages, if they want that. */
    static void checkLanguage(Context context, RamblerTinyAsrTake take, Consumer<String> done) {
        if (take.firstLanguage != null && RamblerTinyAsrModels.suggestsLanguage(context)) {
            listener.checkLanguage(context, take, done);
        }
    }

    private static void endDictation() {
        endDictation(false);
    }

    private static void endDictation(boolean inserting) {
        clearDictation();
        scheduleUnload();
        if (inserting) {
            RamblerTinyAsrBar.finish();
        } else {
            RamblerTinyAsrBar.dismiss();
        }
        RamblerLivePreviewOverlay.hide();
    }

    private static void clearDictation() {
        SEGMENTS.clear();
        RECORDINGS.clear();
        LANGUAGES_USED.clear();
        spokenMs = 0L;
        commitRequestedElapsedMs = 0L;
        resumeAfterPause = false;
        commitAfterPause = false;
        pausedByLeaving = false;
        pointlessIfEmpty = false;
        state = State.IDLE;
    }

    private static void scheduleUnload() {
        MAIN.removeCallbacks(IDLE_UNLOAD_TASK);
        MAIN.postDelayed(IDLE_UNLOAD_TASK, IDLE_UNLOAD_DELAY_MS);
    }

    public static void unloadModelsAsync() {
        WORKER.execute(() -> {
            if (cachedModelsHandle != 0L) {
                RamblerLog.i(TAG, "unloading idle model pack=" + cachedPackId);
                freeCachedModels();
            }
        });
    }

    private static void freeCachedModels() {
        RamblerTinyAsrNative.nativeFreeModels(cachedModelsHandle);
        cachedModelsHandle = 0L;
        cachedWithParagraphs = false;
        cachedPackId = null;
    }

    public static String resolveActiveLocaleTag(Context context) {
        if (context != null) {
            try {
                InputMethodManager imm =
                        (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                String tag = imm == null ? null : localeTag(imm.getCurrentInputMethodSubtype());
                if (tag != null) {
                    return tag;
                }
            } catch (Throwable ignored) {
                // Falls back to the phone's language.
            }
        }
        Locale def = Locale.getDefault();
        return def == null ? "en" : def.toLanguageTag();
    }

    static String localeTag(InputMethodSubtype subtype) {
        if (subtype == null) {
            return null;
        }
        String tag = subtype.getLanguageTag();
        if (tag != null && !tag.trim().isEmpty()) {
            return tag.trim();
        }
        String loc = subtype.getLocale();
        return loc == null || loc.trim().isEmpty() ? null : loc.trim().replace('_', '-');
    }

    static boolean isNetworkOnline(Context context) {
        if (context == null) {
            return true;
        }
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return true;
            }
            Network active = cm.getActiveNetwork();
            NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
            if (!hasInternet(caps)) {
                return false;
            }
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                return true;
            }
            // A VPN can stay up in airplane mode, and Android then still calls it working
            // internet. What counts is whether there is a real connection beneath it. Android may
            // not call that one working when Google can only be reached through the VPN.
            for (Network network : cm.getAllNetworks()) {
                NetworkCapabilities under = cm.getNetworkCapabilities(network);
                if (under != null
                        && under.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && !under.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
                        && !under.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** For the problem report: a VPN can make a phone without a connection look online. */
    static boolean isVpnActive(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network active = cm == null ? null : cm.getActiveNetwork();
        NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
        return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
    }

    private static boolean hasInternet(NetworkCapabilities caps) {
        return caps != null
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    static int maxSeconds() {
        int chosen = RamblerFlagRuntime.getMaxSessionDurationSeconds();
        return chosen > 0 ? chosen : DEFAULT_MAX_SECONDS;
    }

    static void onMaxLengthReached(Part part) {
        if (part != activePart || state != State.LISTENING) {
            return;
        }
        RamblerLog.i(TAG, "stopped at the maximum length");
        RamblerKeyboardMessage.show(part.appContext, RamblerText.get(
                part.appContext, R.string.rambler_local_asr_toast_max_length));
        stopAndCommit();
    }

    private static void failPart(Part part, int messageRes) {
        part.failed = true;
        part.recording.set(false);
        if (!part.cancelled.get()) {
            RamblerKeyboardMessage.showLong(
                    part.appContext, RamblerText.get(part.appContext, messageRes));
        }
    }

    private static void runAudioCapture(Part part) {
        AudioRecord recorder = null;
        try {
            if (!part.recording.get()) {
                return; // Stopped or cancelled before the microphone was opened.
            }
            int minBuf = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE_HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            recorder = new AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    Math.max(minBuf * 2, CHUNK_SAMPLES * 2 * 4));
            part.audioRecord = recorder;
            if (recorder.getState() == AudioRecord.STATE_INITIALIZED && part.recording.get()) {
                recorder.startRecording();
            }
            if (recorder.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING
                    && part.recording.get()) {
                RamblerLog.w(TAG, "AudioRecord did not start");
                failPart(part, R.string.rambler_local_asr_toast_mic_busy);
                return;
            }
            long samplesLeft = maxSeconds() * (long) SAMPLE_RATE_HZ
                    - part.earlierMs * SAMPLE_RATE_HZ / 1000L;
            short[] pcm16 = new short[READ_SAMPLES];
            short[] batch = new short[CHUNK_SAMPLES];
            int batchPos = 0;
            SpeechLevel speechLevel = new SpeechLevel();
            while (part.recording.get() && !part.cancelled.get()) {
                int read = recorder.read(pcm16, 0, pcm16.length);
                if (read < 0) {
                    break;
                }
                if (read == 0) {
                    continue;
                }
                for (int i = 0; i < read; i++) {
                    batch[batchPos++] = pcm16[i];
                    if (batchPos == CHUNK_SAMPLES) {
                        part.audio.add(batch);
                        batch = new short[CHUNK_SAMPLES];
                        batchPos = 0;
                    }
                }
                int level = speechLevel.next(pcm16, read);
                RamblerLivePreviewOverlay.onSpeechLevel(level);
                RamblerTinyAsrBar.onSpeechLevel(level);
                samplesLeft -= read;
                if (samplesLeft <= 0) {
                    MAIN.post(() -> onMaxLengthReached(part));
                    break;
                }
            }
            if (batchPos > 0 && !part.cancelled.get()) {
                part.audio.add(Arrays.copyOf(batch, batchPos));
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Audio capture error", err);
            if (part.recording.get()) {
                failPart(part, R.string.rambler_local_asr_toast_mic_busy);
            }
        } finally {
            part.recording.set(false);
            part.audioRecord = null;
            if (recorder != null) {
                try {
                    recorder.release();
                } catch (Throwable ignored) {
                    // Nothing left to free.
                }
            }
        }
    }

    /**
     * How loud speech is from 0 to 100, worked out exactly as Gboard does it for Rambler, so the
     * wave moves the same way: compared to the noise in the room, which it keeps track of.
     */
    static final class SpeechLevel {
        private float noise = 75f;

        int next(short[] samples, int count) {
            if (count <= 0) {
                return 0;
            }
            double sum = 0.0;
            double squares = 0.0;
            for (int i = 0; i < count; i++) {
                sum += samples[i];
                squares += (double) samples[i] * samples[i];
            }
            float loudness = (float) Math.sqrt(
                    Math.max(0.0, squares * count - sum * sum) / ((double) count * count));
            // Gets used to louder noise slowly and to a quieter room fast.
            noise = noise < loudness
                    ? noise * 0.999f + loudness * 0.001f
                    : noise * 0.95f + loudness * 0.05f;
            double ratio = noise > 0f ? loudness / noise : 0.0;
            double db = ratio > 1e-6 ? 10.0 * Math.log10(ratio) : -120.0;
            return (int) ((Math.min(Math.max(db, -2.0), 10.0) + 2.0) * 100.0 / 12.0);
        }
    }

    private static void runInference(Part part) {
        RamblerTinyAsrModels.ResolvedModel using = null;
        long session = 0L;
        int next = 0;
        int usingSince = 0;
        try {
            while (!part.cancelled.get()) {
                RamblerTinyAsrModels.ResolvedModel wanted = part.resolved;
                if (wanted != using) {
                    if (session != 0L) {
                        if (next - usingSince > REDO_CHUNKS) {
                            finishWords(part, session, using);
                        } else {
                            part.committed.setLength(0);
                            next = usingSince;
                        }
                        RamblerTinyAsrNative.nativeSessionFree(session);
                        session = 0L;
                    }
                    if (!loadModel(wanted)) {
                        failPart(part, R.string.rambler_local_asr_toast_load_failed);
                        return;
                    }
                    session = RamblerTinyAsrNative.nativeSessionNew(
                            cachedModelsHandle, wanted.languageCode, BEAM, false, new String[1]);
                    if (session == 0L) {
                        RamblerLog.w(TAG, "Session init failed lang=" + wanted.languageCode);
                        failPart(part, R.string.rambler_local_asr_toast_load_failed);
                        return;
                    }
                    if (part.biasingWords != null) {
                        RamblerTinyAsrNative.nativeSessionSetContext(
                                session, null, part.biasingWords, null, CONTEXT_BIASING_SCORE);
                    }
                    using = wanted;
                    usingSince = next;
                }
                // The recording thread hands over its last samples before it lets go.
                boolean recorded = !part.recording.get() && part.audioRecord == null;
                float[] chunk = part.audio.get(next, recorded ? 0L : 80L);
                if (chunk != null) {
                    next++;
                    if (next > part.keptChunks) {
                        part.audio.freeBefore(next - REDO_CHUNKS);
                    }
                    String json = RamblerTinyAsrNative.nativeSessionPush(
                            session, chunk, 0, chunk.length);
                    showPreview(part, RamblerTinyAsrNative.extractEvents(json, part.committed));
                } else if (recorded && part.resolved == using) {
                    break;
                }
            }
            if (!part.cancelled.get()) {
                finishWords(part, session, using);
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "TinyASR inference error", err);
            // An engine that failed once may be broken inside, so the next one starts fresh.
            unloadModelsAsync();
            failPart(part, R.string.rambler_local_asr_toast_load_failed);
        } finally {
            if (session != 0L) {
                RamblerTinyAsrNative.nativeSessionFree(session);
            }
            // Also after an error: the words up to then are still good.
            String text = part.words();
            MAIN.post(() -> onPartDone(part, text));
        }
    }

    private static void finishWords(
            Part part, long session, RamblerTinyAsrModels.ResolvedModel using) {
        long started = System.nanoTime();
        RamblerTinyAsrNative.extractEvents(
                RamblerTinyAsrNative.nativeSessionFinish(session), part.committed);
        RamblerLog.i(TAG, "finish ms=" + (System.nanoTime() - started) / 1_000_000L
                + " chars=" + part.committed.length());
        if (part.committed.toString().trim().isEmpty()) {
            return;
        }
        part.languages.add(using.languageCode);
        part.before = part.words();
        part.committed.setLength(0);
    }

    private static String readAgainOnWorker(
            RamblerTinyAsrTake take, RamblerTinyAsrModels.ResolvedModel model) {
        try {
            if (take.isReleased() || !loadModel(model)) {
                return null;
            }
            long started = System.nanoTime();
            List<String> segments = new ArrayList<String>();
            for (RamblerTinyAsrAudio audio : take.recording) {
                segments.add(readFile(take, audio, model.languageCode));
            }
            String text = RamblerPauseResumeRuntime.joinSegments(segments, null);
            RamblerLog.i(TAG, "read again lang=" + model.languageCode
                    + " ms=" + (System.nanoTime() - started) / 1_000_000L
                    + " chars=" + text.length());
            return take.isReleased() ? null : text;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Reading again failed", err);
            unloadModelsAsync();
            return null;
        }
    }

    private static String readFile(
            RamblerTinyAsrTake take, RamblerTinyAsrAudio audio, String language) throws Exception {
        long file = RamblerTinyAsrNative.nativeFileNew(
                cachedModelsHandle, language, BEAM, new String[1]);
        if (file == 0L) {
            throw new IllegalStateException("no file for lang=" + language);
        }
        try {
            if (take.biasingWords != null) {
                RamblerTinyAsrNative.nativeFileSetContext(
                        file, take.biasingWords, CONTEXT_BIASING_SCORE);
            }
            StringBuilder text = new StringBuilder();
            for (int i = 0; !take.isReleased(); i++) {
                float[] chunk = audio.get(i, 0L);
                if (chunk == null) {
                    RamblerTinyAsrNative.nativeFileFinish(file);
                } else {
                    RamblerTinyAsrNative.nativeFilePush(file, chunk);
                }
                String words;
                while ((words = RamblerTinyAsrNative.nativeFileNext(file)) != null) {
                    RamblerTinyAsrNative.appendFileWords(words, text);
                }
                if (chunk == null) {
                    break;
                }
            }
            return text.toString();
        } finally {
            RamblerTinyAsrNative.nativeFileFree(file);
        }
    }

    private static String soundsLikeOnWorker(Context context, RamblerTinyAsrTake take) {
        try {
            if (take.isReleased() || !RamblerTinyAsrNative.ensureLoaded()) {
                return null;
            }
            long started = System.nanoTime();
            float[] pcm = new float[CHECKED_CHUNKS * CHUNK_SAMPLES];
            int length = 0;
            for (RamblerTinyAsrAudio audio : take.recording) {
                float[] chunk;
                for (int i = 0; (chunk = audio.get(i, 0L)) != null
                        && length + chunk.length <= pcm.length; i++) {
                    System.arraycopy(chunk, 0, pcm, length, chunk.length);
                    length += chunk.length;
                }
            }
            float[] scores = RamblerTinyAsrNative.nativeLanguageScores(
                    RamblerTinyAsrModels.packFile(
                            context, RamblerTinyAsrModels.LANGUAGE_CHECK).getAbsolutePath(),
                    RamblerTinyAsrModels.vadFile(context).getAbsolutePath(),
                    Arrays.copyOf(pcm, length), SAMPLE_RATE_HZ, CHECKED_SPEECH_SAMPLES,
                    take.languages.toArray(new String[0]));
            String language = soundsLike(take.languages, scores, take.firstLanguage);
            RamblerLog.i(TAG, "language check ms=" + (System.nanoTime() - started) / 1_000_000L
                    + " used=" + take.firstLanguage + " sounds like=" + language);
            return language;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Language check failed", err);
            return null;
        }
    }

    /** The language it clearly sounds more like than the one that was used, or null. */
    static String soundsLike(List<String> languages, float[] scores, String used) {
        int usedAt = languages.indexOf(used);
        if (scores == null || scores.length != languages.size() || usedAt < 0
                || scores[usedAt] <= 0f) {
            return null; // Also when it doesn't know the language that was used.
        }
        int best = usedAt;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] > scores[best]) {
                best = i;
            }
        }
        return scores[best] >= SOUNDS_LIKE_FACTOR * scores[usedAt] && best != usedAt
                ? languages.get(best) : null;
    }

    /** Without the file, or if it can't be read, everything is one paragraph as before. */
    private static void useParagraphs(File file) {
        if ((file != null) == cachedWithParagraphs) {
            return;
        }
        String[] error = new String[1];
        if (!RamblerTinyAsrNative.nativeSetParagraphs(
                cachedModelsHandle, file == null ? null : file.getAbsolutePath(), error)) {
            RamblerLog.w(TAG, "Paragraphs failed: " + error[0]);
        }
        cachedWithParagraphs = file != null;
    }

    /** Loads what {@code resolved} needs, in place of the pack loaded before. */
    private static boolean loadModel(RamblerTinyAsrModels.ResolvedModel resolved) {
        if (!RamblerTinyAsrNative.ensureLoaded()) {
            RamblerLog.w(TAG, "Native library failed to load: " + RamblerTinyAsrNative.getLoadError());
            return false;
        }
        if (!workerPinned) {
            workerBigCores = RamblerTinyAsrNative.nativePinToBigCores();
            workerPinned = true;
        }
        String packId = resolved.pack.id;
        if (cachedModelsHandle != 0L && packId.equals(cachedPackId)) {
            useParagraphs(resolved.paragraphsFile);
            return true;
        }
        if (cachedModelsHandle != 0L) {
            freeCachedModels();
        }
        long started = System.nanoTime();
        long loaded = RamblerTinyAsrNative.nativeLoadModels(
                resolved.asrFile.getAbsolutePath(),
                resolved.vadFile.getAbsolutePath(),
                new String[1]);
        if (loaded == 0L) {
            RamblerLog.w(TAG, "Model load failed pack=" + packId);
            return false;
        }
        int threads = workerBigCores > 0 ? Math.min(workerBigCores, 2) : 2;
        RamblerTinyAsrNative.nativeSetThreads(loaded, threads);
        cachedModelsHandle = loaded;
        cachedPackId = packId;
        useParagraphs(resolved.paragraphsFile);
        RamblerLog.i(TAG, "loaded pack=" + packId
                + " ms=" + (System.nanoTime() - started) / 1_000_000L + " threads=" + threads);
        return true;
    }

    private static void showPreview(Part part, String partial) {
        if (partial == null
                || !showsLivePreview(part.appContext)) {
            return;
        }
        String soFar = RamblerTextPipeline.withoutLineBreaks(
                joinPreview(part.earlierWords, part.words()));
        MAIN.post(() -> {
            if (part == activePart && state == State.LISTENING) {
                RamblerLivePreviewOverlay.update(soFar, partial);
            }
        });
    }

    static String joinPreview(String earlier, String current) {
        List<String> parts = new ArrayList<String>(2);
        parts.add(earlier);
        parts.add(current);
        return RamblerPauseResumeRuntime.joinSegments(parts, null);
    }

    /** @return false if nothing was inserted, so the words can be kept. */
    private static boolean insert(
            Context context, List<String> segments, RamblerTinyAsrTake take,
            long speakingMs, long waitMs) {
        InputMethodService ims = RamblerPostDictationByok.activeImeServiceOrNull();
        InputConnection ic = ims == null ? null : ims.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        EditorInfo editorInfo = ims.getCurrentInputEditorInfo();
        if (editorInfo == null) {
            editorInfo = RamblerTextPipeline.activeEditorInfoOrNull();
        }
        // The parts never repeat what is already in the text box, as cloud ones can.
        return RamblerTextPipeline.commitFromLocalAsr(
                context, ic, editorInfo, RamblerPauseResumeRuntime.joinSegments(segments, null),
                take, speakingMs, waitMs);
    }

    /**
     * The saved words that help with spelling, the user's own before names from the contacts, as
     * only the first {@value #MAX_BIASING_WORDS} are used.
     */
    static String collectBiasingWords(Context context) {
        try {
            if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                    && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                return null;
            }
            if (!RamblerEnhancementsSettings.readUseDictionaryWords(context)) {
                return null;
            }
            List<String> stored = RamblerMuseStatsBridge.readWords(context);
            if (stored == null || stored.isEmpty()) {
                return null;
            }
            Set<String> contacts = new HashSet<String>();
            for (String name : RamblerEnhancementsSettings.readSeededContacts(context)) {
                contacts.add(name.toLowerCase(Locale.ROOT));
            }
            List<String> words = new ArrayList<String>();
            List<String> names = new ArrayList<String>();
            for (String word : stored) {
                String clean = word == null ? "" : word.trim();
                if (!clean.isEmpty()) {
                    (contacts.contains(clean.toLowerCase(Locale.ROOT)) ? names : words).add(clean);
                }
            }
            words.addAll(names);
            return words.isEmpty() ? null : String.join(
                    ", ", words.subList(0, Math.min(words.size(), MAX_BIASING_WORDS)));
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Could not read the dictionary", err);
            return null;
        }
    }
}
