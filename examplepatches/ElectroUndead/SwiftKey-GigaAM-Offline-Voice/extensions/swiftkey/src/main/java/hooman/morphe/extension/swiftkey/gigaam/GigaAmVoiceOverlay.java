package hooman.morphe.extension.swiftkey.gigaam;

import android.Manifest;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.mods.settings.ModJournal;

/**
 * Built-in IME dictation overlay for SwiftKey (ported from Gboard GigaAM modal):
 * - Mounts directly inside SwiftKey's inputArea (zero focus loss, no external Activity).
 * - Single owner of InputConnection commits -> eliminates double-insertion races.
 * - Direct AudioRecord capture -> supports long dictation without SwiftKey's native timeout.
 * - Supports ONNX, GGUF, Ukrainian ONNX, and Cloud ASR in both Streaming and After-Stop modes.
 * - Triggered from toolbar mic button OR right-side spacebar long-press.
 */
public final class GigaAmVoiceOverlay {
    private static final String TAG = "SwiftKeyGigaAM";
    private static final String OVERLAY_TAG = "swiftkey_gigaam_voice_overlay";
    private static final int SAMPLE_RATE = 16000;
    private static final long CHUNK_FLUSH_SILENCE_MS = 1800L;
    private static final int CHUNK_MAX_BYTES = 15 * SAMPLE_RATE * 2;
    private static final long IDLE_PROMPT_SILENCE_MS = 10000L;
    private static final long MAX_RECORD_MS = 600000L;
    private static final long STREAM_INTERVAL_MS = 1200L;
    private static final int TINYASR_PUSH_BYTES = 6400; // 200 ms at 16 kHz PCM16
    private static final long SPACEBAR_HOLD_MS = 320L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService SESSION_EXEC = Executors.newSingleThreadExecutor();
    private static final ExecutorService PARTIAL_EXEC = Executors.newSingleThreadExecutor();

    private static volatile boolean visible = false;
    private static volatile WeakReference<View> overlayRef = new WeakReference<>(null);
    private static volatile WeakReference<InputMethodService> imsRef = new WeakReference<>(null);
    private static volatile TextView statusTv;
    private static volatile TextView timerTv;
    private static volatile TextView enginePillTv;
    private static volatile TextView modePillTv;
    private static volatile FrameLayout pauseBtnBox;
    private static volatile PausePlayIconView pauseIconView;
    private static volatile WaveformView waveformView;
    private static volatile String activeEngine = GigaAmVoiceConfig.ENGINE_GIGAAM;

    private static final AtomicBoolean recording = new AtomicBoolean(false);
    private static final AtomicBoolean paused = new AtomicBoolean(false);
    private static final AtomicBoolean cancelled = new AtomicBoolean(false);
    private static final AtomicBoolean partialBusy = new AtomicBoolean(false);
    private static final AtomicInteger sessionSeq = new AtomicInteger(0);
    private static final AtomicInteger activeChunkEpoch = new AtomicInteger(0);
    private static final AtomicBoolean resetAudioRequested = new AtomicBoolean(false);
    private static final AtomicBoolean flushOnPauseRequested = new AtomicBoolean(false);
    private static final AtomicInteger sessionCommittedChars = new AtomicInteger(0);
    private static volatile long sessionStartMs = 0L;
    private static volatile long pausedAccumMs = 0L;
    private static volatile long pauseStartedMs = 0L;

    // Right-side spacebar long-press gesture tracking
    private static boolean trackingSpaceRight = false;
    private static float spaceDownX = 0f;
    private static float spaceDownY = 0f;
    private static Runnable spaceHoldRunnable = null;

    private static final Runnable TIMER_TICK = new Runnable() {
        @Override
        public void run() {
            if (!visible || !recording.get()) return;
            if (!paused.get()) {
                long elapsed = Math.max(0L, System.currentTimeMillis() - sessionStartMs - pausedAccumMs);
                long sec = elapsed / 1000L;
                TextView tv = timerTv;
                if (tv != null) {
                    tv.setText(String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L));
                }
            }
            HANDLER.postDelayed(this, 500L);
        }
    };

    private GigaAmVoiceOverlay() {}

    public static boolean isVisible() {
        View v = overlayRef.get();
        return visible && v != null && v.getParent() != null && v.getVisibility() == View.VISIBLE;
    }

    public static boolean isRecording() {
        return recording.get();
    }

    public static boolean toggle(InputMethodService ims) {
        if (ims == null) return false;
        if (isVisible()) {
            if (recording.get()) {
                stopAndCommit();
            } else {
                cancelAndHide();
            }
            return true;
        }
        return start(ims);
    }

    public static boolean start(InputMethodService ims) {
        if (ims == null) return false;
        Context ctx = ims.getApplicationContext();
        if (!GigaAmVoiceConfig.isCustomEngineSelected(ctx) || !GigaAmVoiceConfig.isSelectedModelReady(ctx)) {
            return false;
        }
        if (ims.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        final int mySession = sessionSeq.incrementAndGet();
        imsRef = new WeakReference<>(ims);
        recording.set(true);
        paused.set(false);
        cancelled.set(false);
        partialBusy.set(false);
        sessionCommittedChars.set(0);
        sessionStartMs = System.currentTimeMillis();
        pausedAccumMs = 0L;
        pauseStartedMs = 0L;

        HANDLER.post(() -> {
            showUi(ims);
            HANDLER.removeCallbacks(TIMER_TICK);
            HANDLER.postDelayed(TIMER_TICK, 500L);
        });

        SESSION_EXEC.execute(() -> runSession(ims, mySession));
        return true;
    }

    public static void togglePause() {
        if (!recording.get()) return;
        boolean nowPaused = !paused.get();
        if (nowPaused) {
            pauseStartedMs = System.currentTimeMillis();
            paused.set(true);
            // In streaming mode, lock in any already-streamed partial so nothing duplicates on resume.
            // For native TinyASR streaming, flush via nativeSessionFinish() so beam punctuation runs cleanly.
            InputMethodService ims = imsRef.get();
            boolean isStreaming = ims != null
                    && !GigaAmVoiceConfig.isCloudEngine(activeEngine)
                    && GigaAmVoiceConfig.isStreamingMode(ims);
            if (isStreaming && !GigaAmVoiceConfig.ENGINE_TINYASR.equals(activeEngine)) {
                int promoted = GigaAmVoiceHook.consumeStreamingPartialLengthSync();
                if (promoted > 0) {
                    sessionCommittedChars.addAndGet(promoted);
                    activeChunkEpoch.incrementAndGet();
                    resetAudioRequested.set(true);
                } else {
                    // Flush any buffered speech that streaming hasn't decoded yet
                    flushOnPauseRequested.set(true);
                }
            } else {
                flushOnPauseRequested.set(true);
            }
            Log.i(TAG, "VoiceOverlay: paused");
        } else {
            if (pauseStartedMs > 0L) {
                pausedAccumMs += Math.max(0L, System.currentTimeMillis() - pauseStartedMs);
                pauseStartedMs = 0L;
            }
            paused.set(false);
            Log.i(TAG, "VoiceOverlay: resumed");
        }
        final boolean isPaused = nowPaused;
        HANDLER.post(() -> {
            FrameLayout box = pauseBtnBox;
            if (box != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(isPaused ? 0xFF2563EB : 0xFFEF4444);
                box.setBackground(bg);
            }
            PausePlayIconView iv = pauseIconView;
            if (iv != null) iv.setPaused(isPaused);
            TextView st = statusTv;
            if (st != null) {
                st.setText(isPaused
                        ? I18n.tr("На паузе", "Paused", "En pausa")
                        : I18n.tr("Слушаю дальше…", "Listening…", "Escuchando…"));
            }
            TextView tm = timerTv;
            if (tm != null) {
                tm.setTextColor(isPaused ? 0xFF9CA3AF : 0xFFEF4444);
            }
        });
    }

    public static void stopAndCommit() {
        paused.set(false);
        if (recording.compareAndSet(true, false)) {
            Log.i(TAG, "VoiceOverlay: stopAndCommit requested");
            HANDLER.removeCallbacks(TIMER_TICK);
            HANDLER.post(() -> {
                TextView st = statusTv;
                if (st != null) {
                    st.setText(I18n.tr("Расшифровка…", "Transcribing…", "Transcribiendo…"));
                }
            });
        }
    }

    public static void cancelAndHide() {
        Log.i(TAG, "VoiceOverlay: cancelAndHide");
        cancelled.set(true);
        recording.set(false);
        paused.set(false);
        sessionSeq.incrementAndGet();
        HANDLER.removeCallbacks(TIMER_TICK);
        GigaAmVoiceHook.setComposingDirect("");
        InputMethodService ims = imsRef.get();
        hide(ims);
    }

    /** Called when the IME rebinds / hides: stops any active recording so dictation never leaks invisibly. */
    public static void cancelAndHideForIms(InputMethodService ims) {
        if (recording.get() || visible) {
            Log.i(TAG, "VoiceOverlay: cancelAndHideForIms (stopping active session)");
            cancelled.set(true);
            recording.set(false);
            paused.set(false);
            sessionSeq.incrementAndGet();
            HANDLER.removeCallbacks(TIMER_TICK);
            GigaAmVoiceHook.setComposingDirect("");
        }
        hide(ims);
    }

    private static void hideIfSession(InputMethodService ims, int mySession) {
        if (sessionSeq.get() == mySession) {
            hide(ims);
        }
    }

    public static void hide(InputMethodService ims) {
        visible = false;
        HANDLER.removeCallbacks(TIMER_TICK);
        clearSpacebarTracking();
        HANDLER.post(() -> {
            try {
                View prev = overlayRef.get();
                if (prev != null && prev.getParent() instanceof ViewGroup) {
                    ((ViewGroup) prev.getParent()).removeView(prev);
                }
                if (ims != null) {
                    Dialog dlg = ims.getWindow();
                    if (dlg != null && dlg.getWindow() != null) {
                        ViewGroup inputArea = dlg.getWindow().getDecorView().findViewById(android.R.id.inputArea);
                        if (inputArea != null) {
                            View tagged = inputArea.findViewWithTag(OVERLAY_TAG);
                            if (tagged != null) inputArea.removeView(tagged);
                        }
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                overlayRef = new WeakReference<>(null);
                statusTv = null;
                timerTv = null;
                enginePillTv = null;
                modePillTv = null;
                pauseBtnBox = null;
                pauseIconView = null;
                waveformView = null;
            }
        });
    }

    /**
     * Detects a long-press on the right half of the spacebar to start voice dictation
     * cleanly without interfering with normal spaces, cursor sliding, or swipe-down TextEditOverlay.
     */
    public static boolean handleSpacebarTouch(InputMethodService ims, Window win, MotionEvent ev) {
        if (ims == null || win == null || ev == null) return false;
        if (isVisible()) {
            clearSpacebarTracking();
            return false;
        }
        Context ctx = ims.getApplicationContext();
        if (!GigaAmVoiceConfig.isVoiceOverlayEnabled(ctx)
                || !GigaAmVoiceConfig.isSpacebarRightVoiceEnabled(ctx)
                || !GigaAmVoiceConfig.isCustomEngineSelected(ctx)
                || !GigaAmVoiceConfig.isSelectedModelReady(ctx)) {
            clearSpacebarTracking();
            return false;
        }
        if (ims.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        int action = ev.getActionMasked();
        float density = ims.getResources().getDisplayMetrics().density;

        if (action == MotionEvent.ACTION_DOWN) {
            clearSpacebarTracking();
            View inputArea = win.getDecorView().findViewById(android.R.id.inputArea);
            if (inputArea == null || inputArea.getWidth() <= 0 || inputArea.getHeight() <= 0) {
                return false;
            }
            View target = findKeyboardFrame(ims, inputArea);
            boolean isKeyFrame = target != null && target.getWidth() > 0 && target.getHeight() > 0;
            if (!isKeyFrame) {
                target = inputArea;
            }
            int[] loc = new int[2];
            target.getLocationOnScreen(loc);
            float rx = ev.getRawX() - loc[0];
            float ry = ev.getRawY() - loc[1];
            int w = target.getWidth();
            int h = target.getHeight();
            // keyboard_frame already sits above the nav bar on Android 15-17; only inputArea needs nav bar inset subtracted
            int bottomInset = isKeyFrame ? target.getPaddingBottom() : resolveBottomInset(target);
            float kbdBottom = Math.max(0f, h - bottomInset);
            float spaceRowHeight = 62f * density;
            float spaceTop = Math.max(kbdBottom - spaceRowHeight, kbdBottom * 0.78f);

            // Right half of the spacebar (safely left of '>' / '.' / Enter)
            boolean inRightSpaceX = rx >= w * 0.48f && rx <= w * 0.66f;
            boolean inSpaceY = ry >= spaceTop && ry <= kbdBottom;
            if (inRightSpaceX && inSpaceY) {
                trackingSpaceRight = true;
                spaceDownX = ev.getRawX();
                spaceDownY = ev.getRawY();
                final MotionEvent cancelTemplate = MotionEvent.obtain(ev);
                spaceHoldRunnable = () -> {
                    if (!trackingSpaceRight) {
                        cancelTemplate.recycle();
                        return;
                    }
                    trackingSpaceRight = false;
                    spaceHoldRunnable = null;
                    try {
                        cancelTemplate.setAction(MotionEvent.ACTION_CANCEL);
                        win.superDispatchTouchEvent(cancelTemplate);
                    } catch (Throwable ignored) {
                    } finally {
                        cancelTemplate.recycle();
                    }
                    try {
                        win.getDecorView().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    } catch (Throwable ignored) {}
                    Log.i(TAG, "Right-spacebar hold triggered GigaAmVoiceOverlay");
                    start(ims);
                };
                HANDLER.postDelayed(spaceHoldRunnable, SPACEBAR_HOLD_MS);
            }
            return false;
        }

        if (trackingSpaceRight && action == MotionEvent.ACTION_MOVE) {
            float dx = ev.getRawX() - spaceDownX;
            float dy = ev.getRawY() - spaceDownY;
            float maxSlop = 18f * density;
            if (Math.hypot(dx, dy) > maxSlop) {
                clearSpacebarTracking();
            }
            return false;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            clearSpacebarTracking();
        }
        return false;
    }

    private static void clearSpacebarTracking() {
        trackingSpaceRight = false;
        if (spaceHoldRunnable != null) {
            HANDLER.removeCallbacks(spaceHoldRunnable);
            spaceHoldRunnable = null;
        }
    }

    private static void runSession(InputMethodService ims, int mySession) {
        Context ctx = ims.getApplicationContext();
        GigaAmVoiceConfig.init(ctx);
        GigaAmVoiceHook.finishComposingOnStart();

        String kbLang = GigaAmVoiceHook.detectActiveKeyboardLanguage(ctx);
        String activeLang = "uk".equals(kbLang) ? "uk" : ("en".equals(kbLang) ? "en" : "ru");
        String configured = GigaAmVoiceConfig.getEngine(ctx);
        String engine;
        if (GigaAmVoiceConfig.isCloudEngine(configured)) {
            engine = configured;
        } else if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(configured)) {
            engine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else if (GigaAmVoiceConfig.isAutoUkByLayout(ctx)
                && "uk".equals(activeLang)
                && GigaAmVoiceConfig.findUkrainianModelDirectory(ctx) != null) {
            engine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else {
            engine = configured;
        }

        ModJournal.record(GigaAmVoiceConfig.isCloudEngine(engine)
                ? ModJournal.Event.VOICE_CLOUD
                : (GigaAmVoiceConfig.ENGINE_GGUF.equals(engine)
                        ? ModJournal.Event.VOICE_GGUF
                        : ModJournal.Event.VOICE_ONNX));

        boolean isCloud = GigaAmVoiceConfig.isCloudEngine(engine);
        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, SAMPLE_RATE);
        AudioRecord record = null;
        ByteArrayOutputStream pcm = new ByteArrayOutputStream(SAMPLE_RATE * 4);
        ByteArrayOutputStream tinyPendingPcm = new ByteArrayOutputStream(TINYASR_PUSH_BYTES * 2);
        // Accessed exclusively on single-threaded PARTIAL_EXEC
        final long[] tinySessionHandle = {0L};
        final AtomicBoolean tinySessionActive = new AtomicBoolean(false);
        final AtomicBoolean tinySessionFailed = new AtomicBoolean(false);
        final AtomicInteger chunkEpoch = activeChunkEpoch;
        chunkEpoch.incrementAndGet();
        resetAudioRequested.set(false);
        flushOnPauseRequested.set(false);
        final AtomicBoolean hasComposing = new AtomicBoolean(false);
        activeEngine = engine;
        final String finalLang = activeLang;

        if (cancelled.get() || sessionSeq.get() != mySession) {
            return;
        }
        try {
            record = new AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufSize);
            if (record.getState() != AudioRecord.STATE_INITIALIZED) {
                showToast(ctx, I18n.tr("Не удалось открыть микрофон", "Could not open microphone", "No se pudo abrir el micrófono"));
                hideIfSession(ims, mySession);
                return;
            }
            record.startRecording();
            byte[] chunk = new byte[1600];
            boolean speechStarted = false;
            boolean idlePromptShown = false;
            int voiceFramesStreak = 0;
            float noiseFloor = Float.NaN;
            int calibrationFrames = 0;
            final AtomicBoolean firstDecodeShown = new AtomicBoolean(false);
            long startMs = System.currentTimeMillis();
            long lastVoiceMs = startMs;
            long lastPartialMs = startMs;
            long lastWaveMs = 0L;
            int lastPartialBytes = 0;

            while (recording.get() && !cancelled.get() && sessionSeq.get() == mySession) {
                if (resetAudioRequested.getAndSet(false)) {
                    pcm.reset();
                    tinyPendingPcm.reset();
                    if (tinySessionActive.getAndSet(false)) {
                        PARTIAL_EXEC.execute(() -> closeTinySessionQuietly(tinySessionHandle));
                    }
                    speechStarted = false;
                    voiceFramesStreak = 0;
                    hasComposing.set(false);
                    lastPartialBytes = 0;
                    lastPartialMs = System.currentTimeMillis();
                    lastVoiceMs = lastPartialMs;
                }
                int read = record.read(chunk, 0, chunk.length);
                if (resetAudioRequested.getAndSet(false)) {
                    pcm.reset();
                    tinyPendingPcm.reset();
                    if (tinySessionActive.getAndSet(false)) {
                        PARTIAL_EXEC.execute(() -> closeTinySessionQuietly(tinySessionHandle));
                    }
                    speechStarted = false;
                    voiceFramesStreak = 0;
                    hasComposing.set(false);
                    lastPartialBytes = 0;
                    lastPartialMs = System.currentTimeMillis();
                    lastVoiceMs = lastPartialMs;
                    continue;
                }
                if (read > 0) {
                    if (paused.get()) {
                        idlePromptShown = false;
                        if (flushOnPauseRequested.getAndSet(false)) {
                            if (tinySessionActive.getAndSet(false) || tinyPendingPcm.size() > 0) {
                                final byte[] tailSnap = tinyPendingPcm.toByteArray();
                                tinyPendingPcm.reset();
                                speechStarted = false;
                                final int pauseEpoch = chunkEpoch.incrementAndGet();
                                HANDLER.post(() -> {
                                    TextView st = statusTv;
                                    if (st != null && recording.get()) {
                                        st.setText(I18n.tr("Расшифровка…", "Transcribing…", "Transcribiendo…"));
                                    }
                                });
                                PARTIAL_EXEC.execute(() -> {
                                    try {
                                        finishTinySessionAndCommit(ctx, tinySessionHandle, tailSnap, mySession, pauseEpoch, chunkEpoch, hasComposing, true);
                                        HANDLER.post(() -> {
                                            TextView st = statusTv;
                                            if (st != null && recording.get() && paused.get()) {
                                                st.setText(I18n.tr("На паузе", "Paused", "En pausa"));
                                            }
                                        });
                                    } catch (Throwable ignored) {}
                                });
                            } else if (pcm.size() >= 8000) {
                                final byte[] pauseSnap = pcm.toByteArray();
                                pcm.reset();
                                speechStarted = false;
                                lastPartialBytes = 0;
                                final int pauseEpoch = chunkEpoch.incrementAndGet();
                                final String pauseEngine = activeEngine;
                                HANDLER.post(() -> {
                                    TextView st = statusTv;
                                    if (st != null && recording.get()) {
                                        st.setText(I18n.tr("Расшифровка…", "Transcribing…", "Transcribiendo…"));
                                    }
                                });
                                PARTIAL_EXEC.execute(() -> {
                                    try {
                                        if (cancelled.get() || sessionSeq.get() != mySession || chunkEpoch.get() != pauseEpoch) return;
                                        String phrase = GigaAmRecognitionService.decodeAudioStatic(ctx, pauseEngine, finalLang, pauseSnap);
                                        if (cancelled.get() || sessionSeq.get() != mySession || chunkEpoch.get() != pauseEpoch) return;
                                        if (phrase != null && !phrase.isEmpty()) {
                                            hasComposing.set(false);
                                            GigaAmVoiceHook.commitStreamingFinalIfEpoch(phrase, pauseEpoch, chunkEpoch);
                                            sessionCommittedChars.addAndGet(phrase.length() + 1);
                                        }
                                        HANDLER.post(() -> {
                                            TextView st = statusTv;
                                            if (st != null && recording.get() && paused.get()) {
                                                st.setText(I18n.tr("На паузе", "Paused", "En pausa"));
                                            }
                                        });
                                    } catch (Throwable ignored) {}
                                });
                            }
                        }
                        long nowP = System.currentTimeMillis();
                        if (nowP - lastWaveMs >= 80L) {
                            lastWaveMs = nowP;
                            HANDLER.post(() -> {
                                WaveformView wv = waveformView;
                                if (wv != null) wv.pushLevel(0.12f);
                            });
                        }
                        lastVoiceMs = nowP;
                        continue;
                    }
                    float rms = GigaAmRecognitionService.computeRmsDbStatic(chunk, read);
                    long now = System.currentTimeMillis();
                    if (now - lastWaveMs >= 40L) {
                        lastWaveMs = now;
                        final float level = Math.max(0f, Math.min(1f, rms / 18f));
                        HANDLER.post(() -> {
                            WaveformView wv = waveformView;
                            if (wv != null) wv.pushLevel(level);
                        });
                    }
                    if (Float.isNaN(noiseFloor)) {
                        noiseFloor = Math.min(rms, 6.0f);
                    } else if (calibrationFrames < 6) {
                        noiseFloor = Math.min(noiseFloor, rms);
                        calibrationFrames++;
                    } else if (!speechStarted && rms < noiseFloor) {
                        noiseFloor = noiseFloor * 0.85f + rms * 0.15f;
                    }
                    int vadLevel = GigaAmVoiceConfig.getVadNoiseGateLevel(ctx);
                    float vadThreshold = vadLevel == 0
                            ? Math.max(1.5f, Math.min(6.0f, noiseFloor + 1.5f))
                            : Math.max(noiseFloor + 1.5f, 3.0f) + vadLevel * 0.6f;
                    int minStreak = vadLevel == 0 ? 1 : (vadLevel >= 5 ? 3 : 2);
                    if (rms > vadThreshold) {
                        voiceFramesStreak++;
                        if (voiceFramesStreak >= minStreak) {
                            speechStarted = true;
                        }
                        if (idlePromptShown) {
                            idlePromptShown = false;
                            HANDLER.post(() -> {
                                TextView st = statusTv;
                                if (st != null && recording.get() && !paused.get()) {
                                    st.setText(I18n.tr("Слушаю…", "Listening…", "Escuchando…"));
                                }
                            });
                        }
                        lastVoiceMs = now;
                    } else {
                        voiceFramesStreak = 0;
                        if (!idlePromptShown && (now - lastVoiceMs) >= IDLE_PROMPT_SILENCE_MS) {
                            idlePromptShown = true;
                            HANDLER.post(() -> {
                                TextView st = statusTv;
                                if (st != null && recording.get() && !paused.get()) {
                                    st.setText(I18n.tr("Вы ещё здесь?", "Are you still there?", "¿Sigues ahí?"));
                                }
                            });
                        }
                    }
                    boolean streaming = !GigaAmVoiceConfig.isCloudEngine(activeEngine) && GigaAmVoiceConfig.isStreamingMode(ctx);
                    boolean useTinyNativeStream = streaming
                            && GigaAmVoiceConfig.ENGINE_TINYASR.equals(activeEngine)
                            && !tinySessionFailed.get();
                    long silenceTimeoutMs = GigaAmVoiceConfig.getSilenceTimeoutMs(ctx);

                    if (useTinyNativeStream) {
                        tinyPendingPcm.write(chunk, 0, read);
                        if (tinyPendingPcm.size() >= TINYASR_PUSH_BYTES) {
                            final byte[] pushBytes = tinyPendingPcm.toByteArray();
                            tinyPendingPcm.reset();
                            tinySessionActive.set(true);
                            final int pushEpoch = chunkEpoch.get();
                            PARTIAL_EXEC.execute(() -> {
                                if (cancelled.get() || sessionSeq.get() != mySession || chunkEpoch.get() != pushEpoch) return;
                                if (tinySessionHandle[0] == 0L) {
                                    long h = GigaAmRecognitionService.openTinyAsrSession(ctx, finalLang);
                                    if (h == 0L) {
                                        tinySessionFailed.set(true);
                                        tinySessionActive.set(false);
                                        return;
                                    }
                                    tinySessionHandle[0] = h;
                                }
                                float[] samples = GigaAmRecognitionService.pcm16ToFloatStatic(pushBytes);
                                String evJson = TinyAsrNative.nativeSessionPush(tinySessionHandle[0], samples);
                                applyTinySessionUpdate(ctx, TinyAsrNative.parseSessionEvents(evJson),
                                        mySession, pushEpoch, chunkEpoch, hasComposing, true);
                            });
                        }
                        if (speechStarted && silenceTimeoutMs > 0L && (now - lastVoiceMs) >= silenceTimeoutMs) {
                            break;
                        }
                        if ((now - startMs) >= MAX_RECORD_MS) {
                            break;
                        }
                        continue;
                    } else if (tinySessionActive.getAndSet(false) || tinyPendingPcm.size() > 0) {
                        // User switched engine or toggled After-Stop mid-session: finalize current TinyASR stream cleanly
                        final byte[] switchTail = tinyPendingPcm.toByteArray();
                        tinyPendingPcm.reset();
                        final int switchEpoch = chunkEpoch.incrementAndGet();
                        PARTIAL_EXEC.execute(() -> finishTinySessionAndCommit(
                                ctx, tinySessionHandle, switchTail, mySession, switchEpoch, chunkEpoch, hasComposing, true));
                    }

                    pcm.write(chunk, 0, read);

                    if (streaming && speechStarted
                            && (now - lastPartialMs) >= STREAM_INTERVAL_MS
                            && (pcm.size() - lastPartialBytes) >= 16000
                            && partialBusy.compareAndSet(false, true)) {
                        lastPartialMs = now;
                        lastPartialBytes = pcm.size();
                        final byte[] snap = pcm.toByteArray();
                        final int myEpoch = chunkEpoch.get();
                        final String snapEngine = activeEngine;
                        PARTIAL_EXEC.execute(() -> {
                            try {
                                if (myEpoch != chunkEpoch.get() || !recording.get() || cancelled.get() || sessionSeq.get() != mySession) return;
                                if (firstDecodeShown.compareAndSet(false, true)) {
                                    HANDLER.post(() -> {
                                        TextView st = statusTv;
                                        if (st != null && recording.get() && !paused.get()) {
                                            st.setText(I18n.tr("Расшифровка…", "Transcribing…", "Transcribiendo…"));
                                        }
                                    });
                                }
                                String partial = GigaAmRecognitionService.decodeAudioStatic(ctx, snapEngine, finalLang, snap);
                                if (partial != null && !partial.isEmpty()
                                        && myEpoch == chunkEpoch.get()
                                        && recording.get() && !cancelled.get()
                                        && sessionSeq.get() == mySession) {
                                    hasComposing.set(true);
                                    GigaAmVoiceHook.setComposingDirectIfEpoch(partial, myEpoch, chunkEpoch);
                                    final String pText = partial;
                                    HANDLER.post(() -> {
                                        if (chunkEpoch.get() != myEpoch) return;
                                        TextView st = statusTv;
                                        if (st != null && recording.get()) st.setText(pText);
                                    });
                                }
                            } catch (Throwable ignored) {
                            } finally {
                                partialBusy.set(false);
                            }
                        });
                    }

                    if (streaming && speechStarted) {
                        if (silenceTimeoutMs > 0L && (now - lastVoiceMs) >= silenceTimeoutMs) {
                            break;
                        }
                        if (silenceTimeoutMs == 0L
                                && ((now - lastVoiceMs) >= CHUNK_FLUSH_SILENCE_MS || pcm.size() >= CHUNK_MAX_BYTES)
                                && pcm.size() >= 16000) {
                            final byte[] phraseSnap = pcm.toByteArray();
                            pcm.reset();
                            speechStarted = false;
                            lastPartialBytes = 0;
                            lastPartialMs = now;
                            lastVoiceMs = now;
                            final int flushEpoch = chunkEpoch.incrementAndGet();
                            final String flushEngine = activeEngine;
                            PARTIAL_EXEC.execute(() -> {
                                try {
                                    if (cancelled.get() || sessionSeq.get() != mySession || chunkEpoch.get() != flushEpoch) return;
                                    String phrase = GigaAmRecognitionService.decodeAudioStatic(ctx, flushEngine, finalLang, phraseSnap);
                                    if (cancelled.get() || sessionSeq.get() != mySession || chunkEpoch.get() != flushEpoch) return;
                                    if (phrase != null && !phrase.isEmpty()) {
                                        hasComposing.set(false);
                                        GigaAmVoiceHook.commitStreamingFinalIfEpoch(phrase, flushEpoch, chunkEpoch);
                                        sessionCommittedChars.addAndGet(phrase.length() + 1);
                                        HANDLER.post(() -> {
                                            if (chunkEpoch.get() != flushEpoch) return;
                                            TextView st = statusTv;
                                            if (st != null && recording.get()) {
                                                st.setText(I18n.tr("Слушаю дальше…", "Listening…", "Escuchando…"));
                                            }
                                        });
                                    } else if (hasComposing.getAndSet(false)) {
                                        GigaAmVoiceHook.setComposingDirectIfEpoch("", flushEpoch, chunkEpoch);
                                    }
                                } catch (Throwable ignored) {}
                            });
                        }
                    }

                    if ((now - startMs) >= MAX_RECORD_MS) {
                        break;
                    }
                }
            }
            if (!tinySessionActive.get() && tinyPendingPcm.size() == 0) {
                chunkEpoch.incrementAndGet();
            }
        } catch (Throwable t) {
            Log.e(TAG, "VoiceOverlay capture error", t);
            showToast(ctx, I18n.tr("Ошибка записи аудио", "Audio recording error", "Error de grabación"));
            hideIfSession(ims, mySession);
            return;
        } finally {
            if (sessionSeq.get() == mySession) {
                recording.set(false);
            }
            if (record != null) {
                try { record.stop(); } catch (Throwable ignored) {}
                try { record.release(); } catch (Throwable ignored) {}
            }
        }

        if (cancelled.get() || sessionSeq.get() != mySession) {
            if (tinySessionActive.getAndSet(false)) {
                PARTIAL_EXEC.execute(() -> closeTinySessionQuietly(tinySessionHandle));
            }
            if (sessionSeq.get() == mySession) {
                if (hasComposing.get()) GigaAmVoiceHook.setComposingDirect("");
                hideIfSession(ims, mySession);
            }
            return;
        }

        if (tinySessionActive.getAndSet(false) || tinyPendingPcm.size() > 0) {
            final byte[] finalTail = tinyPendingPcm.toByteArray();
            tinyPendingPcm.reset();
            final int finishEpoch = chunkEpoch.get();
            try {
                PARTIAL_EXEC.submit(() -> finishTinySessionAndCommit(
                        ctx, tinySessionHandle, finalTail, mySession, finishEpoch, chunkEpoch, hasComposing, false)).get();
            } catch (Throwable t) {
                Log.e(TAG, "TinyASR streaming finish failed", t);
                if (hasComposing.get()) GigaAmVoiceHook.setComposingDirect("");
            } finally {
                hideIfSession(ims, mySession);
            }
            return;
        }

        byte[] raw = pcm.toByteArray();
        if (raw.length < 3200) {
            if (hasComposing.get()) GigaAmVoiceHook.setComposingDirect("");
            hideIfSession(ims, mySession);
            return;
        }

        try {
            String text = GigaAmRecognitionService.decodeAudioStatic(ctx, activeEngine, finalLang, raw);
            if (cancelled.get() || sessionSeq.get() != mySession) {
                if (sessionSeq.get() == mySession) {
                    if (hasComposing.get()) GigaAmVoiceHook.setComposingDirect("");
                    hideIfSession(ims, mySession);
                }
                return;
            }
            if (text != null && !text.isEmpty()) {
                ModJournal.record(ModJournal.Event.VOICE_RESULT);
                if (hasComposing.get()) {
                    GigaAmVoiceHook.commitStreamingFinal(text);
                } else {
                    GigaAmVoiceHook.commitTextDirect(text);
                }
                sessionCommittedChars.addAndGet(text.length() + 1);
            } else if (hasComposing.get()) {
                GigaAmVoiceHook.setComposingDirect("");
            }
        } catch (Throwable t) {
            Log.e(TAG, "VoiceOverlay decode failed", t);
            if (hasComposing.get()) GigaAmVoiceHook.setComposingDirect("");
        } finally {
            hideIfSession(ims, mySession);
        }
    }

    private static void closeTinySessionQuietly(long[] handleBox) {
        long h = handleBox[0];
        handleBox[0] = 0L;
        if (h != 0L) {
            try {
                GigaAmRecognitionService.closeTinyAsrSession(h);
            } catch (Throwable ignored) {}
        }
    }

    private static void applyTinySessionUpdate(
            Context ctx,
            TinyAsrNative.SessionUpdate update,
            int mySession,
            int expectedEpoch,
            AtomicInteger epochRef,
            AtomicBoolean hasComposing,
            boolean checkEpoch) {
        if (update == null || cancelled.get() || sessionSeq.get() != mySession) return;
        if (checkEpoch && epochRef.get() != expectedEpoch) return;
        boolean filterHallucinations = GigaAmVoiceConfig.isSilenceHallucinationFilterEnabled(ctx);
        String committed = update.committedText;
        if (filterHallucinations && !committed.isEmpty()) {
            committed = GigaAmRecognitionService.stripSilenceHallucination(committed, null);
        }
        if (!committed.isEmpty()) {
            ModJournal.record(ModJournal.Event.VOICE_RESULT);
            hasComposing.set(false);
            if (checkEpoch) {
                GigaAmVoiceHook.commitStreamingFinalIfEpoch(committed, expectedEpoch, epochRef);
            } else {
                GigaAmVoiceHook.commitStreamingFinal(committed);
            }
            sessionCommittedChars.addAndGet(committed.length() + 1);
            if (!update.hasPartial || update.partialText.isEmpty()) {
                HANDLER.post(() -> {
                    if (checkEpoch && epochRef.get() != expectedEpoch) return;
                    TextView st = statusTv;
                    if (st != null && recording.get() && !paused.get()) {
                        st.setText(I18n.tr("Слушаю дальше…", "Listening…", "Escuchando…"));
                    }
                });
            }
        }
        if (update.hasPartial) {
            String partial = update.partialText;
            if (!partial.isEmpty()) {
                hasComposing.set(true);
                if (checkEpoch) {
                    GigaAmVoiceHook.setComposingDirectIfEpoch(partial, expectedEpoch, epochRef);
                } else {
                    GigaAmVoiceHook.setComposingDirect(partial);
                }
                final String pText = partial;
                HANDLER.post(() -> {
                    if (checkEpoch && epochRef.get() != expectedEpoch) return;
                    TextView st = statusTv;
                    if (st != null && recording.get()) st.setText(pText);
                });
            } else if (committed.isEmpty() && hasComposing.getAndSet(false)) {
                if (checkEpoch) {
                    GigaAmVoiceHook.setComposingDirectIfEpoch("", expectedEpoch, epochRef);
                } else {
                    GigaAmVoiceHook.setComposingDirect("");
                }
            }
        }
    }

    private static void finishTinySessionAndCommit(
            Context ctx,
            long[] handleBox,
            byte[] tailPcm,
            int mySession,
            int expectedEpoch,
            AtomicInteger epochRef,
            AtomicBoolean hasComposing,
            boolean checkEpoch) {
        long h = handleBox[0];
        handleBox[0] = 0L;
        if (h == 0L) {
            if (hasComposing.getAndSet(false)) {
                if (checkEpoch) {
                    GigaAmVoiceHook.setComposingDirectIfEpoch("", expectedEpoch, epochRef);
                } else {
                    GigaAmVoiceHook.setComposingDirect("");
                }
            }
            return;
        }
        try {
            if (tailPcm != null && tailPcm.length > 0 && !cancelled.get() && sessionSeq.get() == mySession) {
                float[] samples = GigaAmRecognitionService.pcm16ToFloatStatic(tailPcm);
                String pushJson = TinyAsrNative.nativeSessionPush(h, samples);
                applyTinySessionUpdate(ctx, TinyAsrNative.parseSessionEvents(pushJson),
                        mySession, expectedEpoch, epochRef, hasComposing, checkEpoch);
            }
            if (cancelled.get() || sessionSeq.get() != mySession) return;
            String finishJson = TinyAsrNative.nativeSessionFinish(h);
            TinyAsrNative.SessionUpdate fin = TinyAsrNative.parseSessionEvents(finishJson);
            if (!fin.committedText.isEmpty()) {
                applyTinySessionUpdate(ctx, new TinyAsrNative.SessionUpdate(fin.committedText, false, "", fin.hasEou),
                        mySession, expectedEpoch, epochRef, hasComposing, checkEpoch);
            } else if (!fin.partialText.isEmpty()) {
                applyTinySessionUpdate(ctx, new TinyAsrNative.SessionUpdate(fin.partialText, false, "", fin.hasEou),
                        mySession, expectedEpoch, epochRef, hasComposing, checkEpoch);
            } else if (hasComposing.getAndSet(false)) {
                if (checkEpoch) {
                    GigaAmVoiceHook.setComposingDirectIfEpoch("", expectedEpoch, epochRef);
                } else {
                    GigaAmVoiceHook.setComposingDirect("");
                }
            }
        } finally {
            try {
                GigaAmRecognitionService.closeTinyAsrSession(h);
            } catch (Throwable ignored) {}
        }
    }

    private static void showUi(InputMethodService ims) {
        try {
            Dialog dlg = ims.getWindow();
            if (dlg == null || dlg.getWindow() == null) return;
            ViewGroup inputArea = dlg.getWindow().getDecorView().findViewById(android.R.id.inputArea);
            if (inputArea == null) return;

            View existing = inputArea.findViewWithTag(OVERLAY_TAG);
            if (existing != null) inputArea.removeView(existing);

            int bottomInset = resolveBottomInset(inputArea);
            int panelH = computeKeyboardBodyHeight(ims, inputArea, bottomInset);
            View panel = buildPanel(ims, panelH, bottomInset);
            panel.setTag(OVERLAY_TAG);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, panelH);
            lp.gravity = Gravity.BOTTOM;
            inputArea.addView(panel, lp);
            overlayRef = new WeakReference<>(panel);
            visible = true;
        } catch (Throwable t) {
            Log.e(TAG, "VoiceOverlay showUi failed", t);
        }
    }

    private static View buildPanel(InputMethodService ims, int panelH, int bottomInset) {
        boolean dark = (ims.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        float d = ims.getResources().getDisplayMetrics().density;

        int bgCol = dark ? 0xF716181F : 0xF7F4F6FA;
        int cardCol = dark ? 0xFF232631 : 0xFFFFFFFF;
        int strokeCol = dark ? 0xFF313545 : 0xFFD6DCE6;
        int fgCol = dark ? 0xFFF8FAFC : 0xFF111827;
        int subCol = dark ? 0xFF9CA3AF : 0xFF4B5563;
        int accentCol = 0xFFEF4444; // live recording red
        int doneCol = 0xFF2563EB;   // commit blue

        LinearLayout root = new LinearLayout(ims);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClickable(true);
        root.setFocusable(true);
        root.setPadding(dp(d, 14), dp(d, 10), dp(d, 14), dp(d, 10) + bottomInset);

        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(bgCol);
        float r = dp(d, 16);
        rootBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        rootBg.setStroke(dp(d, 1), strokeCol);
        root.setBackground(rootBg);

        // 1. Top bar: engine switcher pill | mode pill | timer | close
        LinearLayout topBar = new LinearLayout(ims);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        final android.widget.HorizontalScrollView enginePickerScroll = new android.widget.HorizontalScrollView(ims);
        enginePickerScroll.setHorizontalScrollBarEnabled(false);
        enginePickerScroll.setVisibility(View.GONE);
        final LinearLayout enginePickerRow = new LinearLayout(ims);
        enginePickerRow.setOrientation(LinearLayout.HORIZONTAL);
        enginePickerRow.setGravity(Gravity.CENTER_VERTICAL);
        enginePickerRow.setPadding(0, dp(d, 4), 0, dp(d, 2));
        enginePickerScroll.addView(enginePickerRow);

        final Runnable[] applyCompactMode = new Runnable[2]; // [0] = expanded (picker closed), [1] = compact (picker open)

        final Runnable rebuildEnginePicker = () -> {
            enginePickerRow.removeAllViews();
            java.util.List<String> ready = listReadyEngines(ims);
            String cur = GigaAmVoiceConfig.getEngine(ims);
            for (String eng : ready) {
                boolean selected = eng.equals(cur);
                TextView chip = new TextView(ims);
                chip.setText(formatEngineChipLabel(eng));
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                chip.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                chip.setTextColor(selected ? 0xFFFFFFFF : fgCol);
                chip.setPadding(dp(d, 10), dp(d, 5), dp(d, 10), dp(d, 5));
                chip.setBackground(pill(selected ? accentCol : cardCol, selected ? accentCol : strokeCol, dp(d, 12), dp(d, 1)));
                chip.setOnClickListener(cv -> {
                    cv.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    GigaAmVoiceConfig.setEngine(ims, eng);
                    activeEngine = eng;
                    TextView ep = enginePillTv;
                    if (ep != null) ep.setText(formatEngineLabel(ims) + " ▾");
                    TextView mp = modePillTv;
                    if (mp != null) mp.setText(formatModeOnlyLabel(ims));
                    enginePickerScroll.setVisibility(View.GONE);
                    if (applyCompactMode[0] != null) applyCompactMode[0].run();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.rightMargin = dp(d, 6);
                enginePickerRow.addView(chip, clp);
            }
            TextView gearChip = new TextView(ims);
            gearChip.setText("⚙ " + I18n.tr("API / модели", "API / models", "API / modelos"));
            gearChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            gearChip.setTextColor(subCol);
            gearChip.setPadding(dp(d, 9), dp(d, 5), dp(d, 9), dp(d, 5));
            gearChip.setBackground(pill(cardCol, strokeCol, dp(d, 12), dp(d, 1)));
            gearChip.setOnClickListener(cv -> {
                cv.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                try {
                    android.content.Intent i = new android.content.Intent(ims, GigaAmSettingsActivity.class);
                    i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                    ims.startActivity(i);
                    cancelAndHide();
                } catch (Throwable ignored) {}
            });
            enginePickerRow.addView(gearChip, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        };

        enginePillTv = new TextView(ims);
        enginePillTv.setText(formatEngineLabel(ims) + " ▾");
        enginePillTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        enginePillTv.setTextColor(fgCol);
        enginePillTv.setTypeface(Typeface.DEFAULT_BOLD);
        enginePillTv.setPadding(dp(d, 10), dp(d, 5), dp(d, 10), dp(d, 5));
        enginePillTv.setBackground(pill(cardCol, strokeCol, dp(d, 12), dp(d, 1)));
        enginePillTv.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (enginePickerScroll.getVisibility() == View.VISIBLE) {
                enginePickerScroll.setVisibility(View.GONE);
                enginePillTv.setText(formatEngineLabel(ims) + " ▾");
                if (applyCompactMode[0] != null) applyCompactMode[0].run();
            } else {
                rebuildEnginePicker.run();
                enginePickerScroll.setVisibility(View.VISIBLE);
                enginePillTv.setText(formatEngineLabel(ims) + " ▴");
                if (applyCompactMode[1] != null) applyCompactMode[1].run();
            }
        });
        enginePillTv.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            try {
                android.content.Intent i = new android.content.Intent(ims, GigaAmSettingsActivity.class);
                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                ims.startActivity(i);
                cancelAndHide();
            } catch (Throwable ignored) {}
            return true;
        });
        LinearLayout.LayoutParams epLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        epLp.rightMargin = dp(d, 6);
        topBar.addView(enginePillTv, epLp);

        modePillTv = new TextView(ims);
        modePillTv.setText(formatModeOnlyLabel(ims));
        modePillTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        modePillTv.setTextColor(subCol);
        modePillTv.setTypeface(Typeface.DEFAULT_BOLD);
        modePillTv.setPadding(dp(d, 9), dp(d, 5), dp(d, 9), dp(d, 5));
        modePillTv.setBackground(pill(cardCol, strokeCol, dp(d, 12), dp(d, 1)));
        modePillTv.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (!GigaAmVoiceConfig.isCloudEngineSelected(ims)) {
                boolean nextStream = !GigaAmVoiceConfig.isStreamingMode(ims);
                GigaAmVoiceConfig.setDictationMode(ims, nextStream
                        ? GigaAmVoiceConfig.MODE_STREAMING : GigaAmVoiceConfig.MODE_ON_STOP);
                modePillTv.setText(formatModeOnlyLabel(ims));
            }
        });
        topBar.addView(modePillTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View spacer = new View(ims);
        topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        timerTv = new TextView(ims);
        timerTv.setText("00:00");
        timerTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        timerTv.setTextColor(accentCol);
        timerTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        timerTv.setPadding(dp(d, 8), 0, dp(d, 8), 0);
        topBar.addView(timerTv);

        TextView closeTv = new TextView(ims);
        closeTv.setText("×");
        closeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        closeTv.setTextColor(subCol);
        closeTv.setGravity(Gravity.CENTER);
        closeTv.setOnClickListener(v -> cancelAndHide());
        topBar.addView(closeTv, new LinearLayout.LayoutParams(dp(d, 34), dp(d, 34)));

        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(enginePickerScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 2. Center: live status/partial preview + live waveform + central stop circle
        LinearLayout center = new LinearLayout(ims);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.setClipChildren(false);
        center.setClipToPadding(false);

        statusTv = new TextView(ims);
        statusTv.setText(I18n.tr("Говорите…", "Speak now…", "Habla ahora…"));
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusTv.setTextColor(fgCol);
        statusTv.setGravity(Gravity.CENTER);
        statusTv.setSingleLine(true);
        statusTv.setEllipsize(TextUtils.TruncateAt.START);
        statusTv.setPadding(dp(d, 8), 0, dp(d, 8), 0);
        final LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(d, 24));
        stLp.bottomMargin = dp(d, 6);
        center.addView(statusTv, stLp);

        LinearLayout waveRow = new LinearLayout(ims);
        waveRow.setOrientation(LinearLayout.HORIZONTAL);
        waveRow.setGravity(Gravity.CENTER);
        waveRow.setClipChildren(false);
        waveRow.setClipToPadding(false);

        waveformView = new WaveformView(ims, dark);
        final LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(dp(d, 120), dp(d, 38));
        wlp.rightMargin = dp(d, 14);
        waveRow.addView(waveformView, wlp);

        pauseBtnBox = new FrameLayout(ims) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int wSize = MeasureSpec.getSize(widthMeasureSpec);
                int hSize = MeasureSpec.getSize(heightMeasureSpec);
                int hMode = MeasureSpec.getMode(heightMeasureSpec);
                int side = wSize > 0 ? wSize : dp(d, 48);
                if (hMode != MeasureSpec.UNSPECIFIED && hSize > 0) {
                    side = Math.min(side, hSize);
                }
                side = Math.max(dp(d, 28), side);
                int exact = MeasureSpec.makeMeasureSpec(side, MeasureSpec.EXACTLY);
                super.onMeasure(exact, exact);
            }
        };
        GradientDrawable stopBg = new GradientDrawable();
        stopBg.setShape(GradientDrawable.OVAL);
        stopBg.setColor(accentCol);
        pauseBtnBox.setBackground(stopBg);
        pauseIconView = new PausePlayIconView(ims, Color.WHITE);
        pauseBtnBox.addView(pauseIconView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pauseBtnBox.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            togglePause();
        });
        final LinearLayout.LayoutParams pauseLp = new LinearLayout.LayoutParams(dp(d, 48), dp(d, 48));
        waveRow.addView(pauseBtnBox, pauseLp);

        center.addView(waveRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(center, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 3. Quick tools row: Выделить | Копировать | Стереть | ↵
        LinearLayout toolsBar = new LinearLayout(ims);
        toolsBar.setOrientation(LinearLayout.HORIZONTAL);
        toolsBar.setGravity(Gravity.CENTER_VERTICAL);
        final LinearLayout.LayoutParams toolsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toolsLp.bottomMargin = dp(d, 8);

        applyCompactMode[0] = () -> {
            root.setPadding(dp(d, 14), dp(d, 10), dp(d, 14), dp(d, 10) + bottomInset);
            stLp.height = dp(d, 24);
            stLp.bottomMargin = dp(d, 6);
            statusTv.setLayoutParams(stLp);
            wlp.height = dp(d, 38);
            waveformView.setLayoutParams(wlp);
            pauseLp.width = dp(d, 48);
            pauseLp.height = dp(d, 48);
            pauseBtnBox.setLayoutParams(pauseLp);
            toolsLp.bottomMargin = dp(d, 8);
            toolsBar.setLayoutParams(toolsLp);
        };
        applyCompactMode[1] = () -> {
            root.setPadding(dp(d, 14), dp(d, 7), dp(d, 14), dp(d, 7) + bottomInset);
            stLp.height = dp(d, 20);
            stLp.bottomMargin = dp(d, 2);
            statusTv.setLayoutParams(stLp);
            wlp.height = dp(d, 30);
            waveformView.setLayoutParams(wlp);
            pauseLp.width = dp(d, 38);
            pauseLp.height = dp(d, 38);
            pauseBtnBox.setLayoutParams(pauseLp);
            toolsLp.bottomMargin = dp(d, 5);
            toolsBar.setLayoutParams(toolsLp);
        };

        TextView selBtn = makeToolBtn(ims, I18n.tr("Выделить", "Select", "Selec."), cardCol, strokeCol, fgCol, d);
        selBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            selectDictatedOrAll(ims, false);
        });
        selBtn.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            selectDictatedOrAll(ims, true);
            return true;
        });
        LinearLayout.LayoutParams t1 = new LinearLayout.LayoutParams(0, dp(d, 34), 1f);
        t1.rightMargin = dp(d, 6);
        toolsBar.addView(selBtn, t1);

        TextView copyBtn = makeToolBtn(ims, I18n.tr("Копировать", "Copy", "Copiar"), cardCol, strokeCol, fgCol, d);
        copyBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            copyDictatedOrSelection(ims);
        });
        LinearLayout.LayoutParams t2 = new LinearLayout.LayoutParams(0, dp(d, 34), 1f);
        t2.rightMargin = dp(d, 6);
        toolsBar.addView(copyBtn, t2);

        TextView clearBtn = makeToolBtn(ims, I18n.tr("Стереть", "Clear", "Borrar"), cardCol, strokeCol, fgCol, d);
        clearBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            clearDictated(ims);
        });
        clearBtn.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            clearAllField(ims);
            return true;
        });
        LinearLayout.LayoutParams t3 = new LinearLayout.LayoutParams(0, dp(d, 34), 1f);
        t3.rightMargin = dp(d, 6);
        toolsBar.addView(clearBtn, t3);

        if (!GigaAmVoiceConfig.getGroqApiKey(ims).isEmpty()) {
            TextView aiBtn = makeToolBtn(ims, "✨ AI", cardCol, accentCol, accentCol, d);
            aiBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                refineSelectedOrDictated(ims);
            });
            LinearLayout.LayoutParams tAi = new LinearLayout.LayoutParams(dp(d, 56), dp(d, 34));
            tAi.rightMargin = dp(d, 6);
            toolsBar.addView(aiBtn, tAi);
        }

        FrameLayout enterBtn = new FrameLayout(ims);
        enterBtn.setBackground(pill(cardCol, strokeCol, dp(d, 8), dp(d, 1)));
        enterBtn.addView(new EnterIconView(ims, fgCol), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        enterBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            insertNewline(ims);
        });
        toolsBar.addView(enterBtn, new LinearLayout.LayoutParams(dp(d, 48), dp(d, 34)));

        root.addView(toolsBar, toolsLp);

        // 4. Bottom action bar: Отмена | ⌫ | Готово
        LinearLayout bottomBar = new LinearLayout(ims);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView cancelBtn = makeActionBtn(ims, I18n.tr("Отмена", "Cancel", "Cancelar"),
                cardCol, strokeCol, fgCol, d);
        cancelBtn.setOnClickListener(v -> cancelAndHide());
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(d, 40), 1f);
        b1.rightMargin = dp(d, 8);
        bottomBar.addView(cancelBtn, b1);

        FrameLayout bsBtn = new FrameLayout(ims);
        bsBtn.setBackground(pill(cardCol, strokeCol, dp(d, 10), dp(d, 1)));
        bsBtn.addView(new BackspaceIconView(ims, fgCol), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bsBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            deleteLastWord(ims);
        });
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(dp(d, 54), dp(d, 40));
        b2.rightMargin = dp(d, 8);
        bottomBar.addView(bsBtn, b2);

        TextView doneBtn = makeActionBtn(ims, I18n.tr("Готово", "Done", "Listo"),
                doneCol, doneCol, Color.WHITE, d);
        doneBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            stopAndCommit();
        });
        bottomBar.addView(doneBtn, new LinearLayout.LayoutParams(0, dp(d, 40), 1f));

        root.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return root;
    }

    private static TextView makeActionBtn(Context ctx, String text, int fill, int stroke, int fg, float d) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTextColor(fg);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(pill(fill, stroke, dp(d, 10), dp(d, 1)));
        return tv;
    }

    private static TextView makeToolBtn(Context ctx, String text, int fill, int stroke, int fg, float d) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTextColor(fg);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(d, 4), 0, dp(d, 4), 0);
        tv.setBackground(pill(fill, stroke, dp(d, 8), dp(d, 1)));
        return tv;
    }

    private static void selectDictatedOrAll(InputMethodService ims, boolean forceAll) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            int promoted = GigaAmVoiceHook.consumeStreamingPartialLengthSync();
            if (promoted > 0) {
                sessionCommittedChars.addAndGet(promoted);
                activeChunkEpoch.incrementAndGet();
                resetAudioRequested.set(true);
            }
            ic.finishComposingText();
            int dictated = sessionCommittedChars.get();
            if (!forceAll && dictated > 0) {
                ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (et != null && et.text != null) {
                    int end = Math.max(0, Math.min(et.selectionEnd, et.text.length()));
                    int start = Math.max(0, end - dictated);
                    if (end > start) {
                        ic.setSelection(start, end);
                        showToast(ims, I18n.tr("Выделено надиктованное", "Dictated text selected", "Texto dictado seleccionado"));
                        return;
                    }
                }
            }
            ic.performContextMenuAction(android.R.id.selectAll);
            showToast(ims, I18n.tr("Выделено всё", "All text selected", "Todo seleccionado"));
        } catch (Throwable ignored) {}
    }

    private static void copyDictatedOrSelection(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            int promoted = GigaAmVoiceHook.consumeStreamingPartialLengthSync();
            if (promoted > 0) {
                sessionCommittedChars.addAndGet(promoted);
                activeChunkEpoch.incrementAndGet();
                resetAudioRequested.set(true);
            }
            ic.finishComposingText();
            CharSequence sel = ic.getSelectedText(0);
            String toCopy = sel != null && sel.length() > 0 ? sel.toString() : null;
            if (toCopy == null) {
                int dictated = sessionCommittedChars.get();
                if (dictated > 0) {
                    CharSequence before = ic.getTextBeforeCursor(dictated, 0);
                    if (before != null && before.length() > 0) {
                        toCopy = before.toString();
                    }
                }
            }
            if (toCopy != null && !toCopy.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("dictation", toCopy));
                    showToast(ims, I18n.tr("Скопировано", "Copied", "Copiado"));
                    return;
                }
            }
            ic.performContextMenuAction(android.R.id.copy);
        } catch (Throwable ignored) {}
    }

    private static void resetCurrentPhraseBuffer() {
        activeChunkEpoch.incrementAndGet();
        resetAudioRequested.set(true);
        int promoted = GigaAmVoiceHook.consumeStreamingPartialLengthSync();
        if (promoted > 0) {
            sessionCommittedChars.addAndGet(promoted);
        }
    }

    private static void clearDictated(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            activeChunkEpoch.incrementAndGet();
            resetAudioRequested.set(true);
            int dictated = sessionCommittedChars.getAndSet(0);
            boolean deletedAny = false;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) {
                    ic.commitText("", 1);
                    GigaAmVoiceHook.clearStreamingPartialSync();
                    deletedAny = true;
                } else {
                    int erasedPartial = GigaAmVoiceHook.eraseTrackedPartialSync(ic);
                    if (erasedPartial > 0) deletedAny = true;
                    if (dictated > 0) {
                        ic.deleteSurroundingText(dictated, 0);
                        deletedAny = true;
                    }
                }
            } finally {
                ic.endBatchEdit();
            }
            if (deletedAny) {
                TextView st = statusTv;
                if (st != null && recording.get()) {
                    st.setText(I18n.tr("Надиктованное удалено", "Dictated text cleared", "Texto borrado"));
                }
            } else {
                showToast(ims, I18n.tr(
                        "Нечего стирать — удержите «Стереть» для очистки всего поля",
                        "Nothing to clear — long-press Clear to wipe field",
                        "Nada que borrar — mantén pulsado para limpiar todo"));
            }
        } catch (Throwable ignored) {}
    }

    private static void clearAllField(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            activeChunkEpoch.incrementAndGet();
            resetAudioRequested.set(true);
            GigaAmVoiceHook.clearStreamingPartialSync();
            sessionCommittedChars.set(0);
            ic.finishComposingText();
            ic.performContextMenuAction(android.R.id.selectAll);
            ic.commitText("", 1);
            TextView st = statusTv;
            if (st != null && recording.get()) {
                st.setText(I18n.tr("Поле очищено", "Field cleared", "Campo borrado"));
            }
        } catch (Throwable ignored) {}
    }

    private static void insertNewline(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            // Lock in the already-streamed phrase and drop its audio from pcm so it is never re-decoded on the new line.
            resetCurrentPhraseBuffer();
            ic.finishComposingText();
            ic.commitText("\n", 1);
            sessionCommittedChars.addAndGet(1);
        } catch (Throwable ignored) {}
    }

    private static void deleteLastWord(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            resetCurrentPhraseBuffer();
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) {
                    ic.commitText("", 1);
                    int cur = sessionCommittedChars.get();
                    sessionCommittedChars.set(Math.max(0, cur - sel.length()));
                    return;
                }
                CharSequence before = ic.getTextBeforeCursor(64, 0);
                if (before == null || before.length() == 0) return;
                String s = before.toString();
                int i = s.length() - 1;
                while (i > 0 && Character.isWhitespace(s.charAt(i))) i--;
                while (i > 0 && !Character.isWhitespace(s.charAt(i - 1))) i--;
                int count = Math.max(1, s.length() - i);
                ic.deleteSurroundingText(count, 0);
                int cur = sessionCommittedChars.get();
                sessionCommittedChars.set(Math.max(0, cur - count));
            } finally {
                ic.endBatchEdit();
            }
        } catch (Throwable ignored) {}
    }

    private static void refineSelectedOrDictated(InputMethodService ims) {
        if (ims == null) return;
        final String apiKey = GigaAmVoiceConfig.getGroqApiKey(ims);
        if (apiKey.isEmpty()) {
            showToast(ims, I18n.tr("Укажите API-ключ Groq в настройках", "Set Groq API key in settings", "Configura la clave API de Groq"));
            return;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) return;

        // Promote any active streaming partial so it is included in the text to refine
        int promoted = GigaAmVoiceHook.consumeStreamingPartialLengthSync();
        if (promoted > 0) {
            sessionCommittedChars.addAndGet(promoted);
            activeChunkEpoch.incrementAndGet();
            resetAudioRequested.set(true);
        }
        ic.finishComposingText();

        final boolean replaceSelection;
        final boolean replaceEntireField;
        final int charsBeforeCursor;
        final String sourceText;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) {
            replaceSelection = true;
            replaceEntireField = false;
            charsBeforeCursor = 0;
            sourceText = sel.toString();
        } else {
            int committed = sessionCommittedChars.get();
            int fetchLen = committed > 0 ? Math.min(committed + 4, 2000) : 1000;
            CharSequence before = ic.getTextBeforeCursor(fetchLen, 0);
            if (before != null && before.length() > 0 && !before.toString().trim().isEmpty()) {
                String s = before.toString();
                if (committed > 0 && s.length() > committed) {
                    s = s.substring(s.length() - committed);
                }
                replaceSelection = false;
                replaceEntireField = false;
                charsBeforeCursor = s.length();
                sourceText = s;
            } else {
                // Fallback: read entire field when cursor is at position 0 or getTextBeforeCursor is empty
                ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (et == null || et.text == null || et.text.toString().trim().isEmpty()) {
                    showToast(ims, I18n.tr("Нет текста для правки", "No text to refine", "No hay texto para corregir"));
                    return;
                }
                replaceSelection = false;
                replaceEntireField = true;
                charsBeforeCursor = 0;
                sourceText = et.text.toString();
            }
        }
        if (sourceText.trim().isEmpty()) {
            showToast(ims, I18n.tr("Нет текста для правки", "No text to refine", "No hay texto para corregir"));
            return;
        }
        HANDLER.post(() -> {
            TextView st = statusTv;
            if (st != null) st.setText(I18n.tr("✨ Исправление…", "✨ Refining…", "✨ Corrigiendo…"));
        });
        new Thread(() -> {
            try {
                final String refined = CloudAsrClient.refineTextWithGroq(apiKey, sourceText);
                Log.i(TAG, "AI refine done: in=" + sourceText.length() + " out=" + (refined == null ? 0 : refined.length()));
                HANDLER.post(() -> {
                    if (refined == null || refined.isEmpty()) {
                        TextView st = statusTv;
                        if (st != null) st.setText(I18n.tr("Слушаю…", "Listening…", "Escuchando…"));
                        return;
                    }
                    if (refined.trim().equals(sourceText.trim())) {
                        TextView st = statusTv;
                        if (st != null) st.setText(I18n.tr("✨ Ошибок не найдено", "✨ Already looks good", "✨ Sin errores"));
                        showToast(ims, I18n.tr("✨ Текст уже без ошибок", "✨ No changes needed", "✨ Sin cambios necesarios"));
                        return;
                    }
                    try {
                        InputConnection curIc = ims.getCurrentInputConnection();
                        if (curIc != null) {
                            curIc.beginBatchEdit();
                            try {
                                curIc.finishComposingText();
                                if (replaceEntireField) {
                                    curIc.performContextMenuAction(android.R.id.selectAll);
                                } else if (!replaceSelection && charsBeforeCursor > 0) {
                                    curIc.deleteSurroundingText(charsBeforeCursor, 0);
                                }
                                String out = sourceText.endsWith(" ") && !refined.endsWith(" ") ? (refined + " ") : refined;
                                curIc.commitText(out, 1);
                                if (!replaceSelection) {
                                    sessionCommittedChars.set(out.length());
                                }
                            } finally {
                                curIc.endBatchEdit();
                            }
                        }
                    } catch (Throwable ignored) {}
                    TextView st = statusTv;
                    if (st != null) st.setText(I18n.tr("✨ Исправлено", "✨ Refined", "✨ Corregido"));
                });
            } catch (Throwable t) {
                Log.w(TAG, "AI refine failed", t);
                showToast(ims, I18n.tr("Ошибка AI-правки: ", "AI refine error: ", "Error de IA: ") + t.getMessage());
                HANDLER.post(() -> {
                    TextView st = statusTv;
                    if (st != null) st.setText(I18n.tr("Слушаю…", "Listening…", "Escuchando…"));
                });
            }
        }, "groq-ai-refine").start();
    }

    private static java.util.List<String> listReadyEngines(Context ctx) {
        java.util.ArrayList<String> ready = new java.util.ArrayList<>();
        if (GigaAmVoiceConfig.findModelDirectory(ctx) != null) ready.add(GigaAmVoiceConfig.ENGINE_GIGAAM);
        if (GigaAmVoiceConfig.findGgufModelFile(ctx) != null) ready.add(GigaAmVoiceConfig.ENGINE_GGUF);
        if (GigaAmVoiceConfig.isMultilingualReady(ctx)) ready.add(GigaAmVoiceConfig.ENGINE_MULTILINGUAL);
        if (GigaAmVoiceConfig.isTinyAsrReady(ctx)) ready.add(GigaAmVoiceConfig.ENGINE_TINYASR);
        if (GigaAmVoiceConfig.hasUkrainian() && GigaAmVoiceConfig.findUkrainianModelDirectory(ctx) != null) {
            ready.add(GigaAmVoiceConfig.ENGINE_UKRAINIAN);
        }
        if (!GigaAmVoiceConfig.getDeepgramApiKey(ctx).isEmpty()) ready.add(GigaAmVoiceConfig.ENGINE_DEEPGRAM);
        if (!GigaAmVoiceConfig.getGroqApiKey(ctx).isEmpty()) ready.add(GigaAmVoiceConfig.ENGINE_GROQ);
        if (!GigaAmVoiceConfig.getElevenLabsApiKey(ctx).isEmpty()) ready.add(GigaAmVoiceConfig.ENGINE_ELEVENLABS);
        return ready;
    }

    private static String formatEngineChipLabel(String eng) {
        if (GigaAmVoiceConfig.ENGINE_GGUF.equals(eng)) return "GigaAM v4 Dev";
        if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(eng)) return "🌐 Multi v2";
        if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(eng)) return "⚡ TinyASR";
        if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(eng)) return "GigaAM UK";
        if (GigaAmVoiceConfig.ENGINE_DEEPGRAM.equals(eng)) return "☁ Deepgram";
        if (GigaAmVoiceConfig.ENGINE_GROQ.equals(eng)) return "☁ Groq";
        if (GigaAmVoiceConfig.ENGINE_ELEVENLABS.equals(eng)) return "☁ ElevenLabs";
        return "GigaAM v4";
    }

    private static void cycleReadyEngine(Context ctx) {
        java.util.List<String> ready = listReadyEngines(ctx);

        if (ready.size() <= 1) {
            showToast(ctx, I18n.tr(
                    "Нет других готовых моделей/API — долгое нажатие откроет настройки",
                    "No other ready models/APIs — long-press to open settings",
                    "No hay otros motores listos — mantén pulsado para ajustes"));
            return;
        }
        String cur = GigaAmVoiceConfig.getEngine(ctx);
        int idx = ready.indexOf(cur);
        String next = ready.get((idx + 1) % ready.size());
        GigaAmVoiceConfig.setEngine(ctx, next);
        activeEngine = next;
        TextView ep = enginePillTv;
        if (ep != null) ep.setText(formatEngineLabel(ctx) + " ▾");
        TextView mp = modePillTv;
        if (mp != null) mp.setText(formatModeOnlyLabel(ctx));
    }

    private static String formatEngineLabel(Context ctx) {
        String eng = GigaAmVoiceConfig.getEngine(ctx);
        if (GigaAmVoiceConfig.ENGINE_GGUF.equals(eng)) return "GigaAM v4 Dev";
        if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(eng)) return "GigaAM Multi v2";
        if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(eng)) return "TinyASR";
        if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(eng)) return "GigaAM UK";
        if (GigaAmVoiceConfig.ENGINE_DEEPGRAM.equals(eng)) return "Deepgram";
        if (GigaAmVoiceConfig.ENGINE_GROQ.equals(eng)) return "Groq";
        if (GigaAmVoiceConfig.ENGINE_ELEVENLABS.equals(eng)) return "ElevenLabs";
        return "GigaAM v4";
    }

    private static String formatModeOnlyLabel(Context ctx) {
        String eng = GigaAmVoiceConfig.getEngine(ctx);
        if (GigaAmVoiceConfig.isCloudEngine(eng)) {
            return I18n.tr("Облако", "Cloud", "Nube");
        }
        boolean stream = GigaAmVoiceConfig.isStreamingMode(ctx);
        return stream
                ? I18n.tr("Стриминг", "Streaming", "Directo")
                : I18n.tr("После стопа", "After stop", "Al parar");
    }

    private static GradientDrawable pill(int fill, int stroke, int radius, int strokeW) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        if (strokeW > 0) g.setStroke(strokeW, stroke);
        return g;
    }

    private static int dp(float density, int v) {
        return Math.round(v * density);
    }

    private static void showToast(Context ctx, String msg) {
        if (ctx == null || msg == null || msg.isEmpty()) return;
        HANDLER.post(() -> {
            try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
        });
    }

    private static View findKeyboardFrame(InputMethodService ims, View root) {
        try {
            int id = ims.getResources().getIdentifier("keyboard_frame", "id", ims.getPackageName());
            if (id != 0) {
                View v = root.findViewById(id);
                if (v != null && v.getHeight() > 0) return v;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static int resolveBottomInset(View view) {
        int inset = view.getPaddingBottom();
        try {
            WindowInsets wi = view.getRootWindowInsets();
            if (wi != null) {
                int navBottom = Build.VERSION.SDK_INT >= 30
                        ? wi.getInsets(WindowInsets.Type.navigationBars()).bottom
                        : wi.getSystemWindowInsetBottom();
                if (navBottom > inset) inset = navBottom;
            }
        } catch (Throwable ignored) {}
        return Math.max(0, inset);
    }

    private static int computeKeyboardBodyHeight(InputMethodService ims, ViewGroup inputArea, int bottomInset) {
        float d = ims.getResources().getDisplayMetrics().density;
        View kf = findKeyboardFrame(ims, inputArea);
        int h = (kf != null && kf.getHeight() > 0) ? (kf.getHeight() + bottomInset) : inputArea.getHeight();
        int minH = dp(d, 228) + bottomInset;
        int maxH = dp(d, 340) + bottomInset;
        if (h < minH) h = Math.max(minH, dp(d, 250) + bottomInset);
        if (h > maxH) h = maxH;
        return h;
    }

    /** Crisp Material-style vector Pause (||) / Play (triangle) icon. */
    private static final class PausePlayIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final RectF r1 = new RectF();
        private final RectF r2 = new RectF();
        private final float d;
        private boolean isPaused = false;

        PausePlayIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        void setPaused(boolean pausedState) {
            this.isPaused = pausedState;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float scale = Math.max(0.65f, Math.min(1.15f, Math.min(w, h) / (48f * d)));
            if (!isPaused) {
                float barW = 4.2f * d * scale;
                float barH = 15f * d * scale;
                float gap = 4.2f * d * scale;
                float cr = 1.5f * d * scale;
                r1.set(cx - gap / 2f - barW, cy - barH / 2f, cx - gap / 2f, cy + barH / 2f);
                r2.set(cx + gap / 2f, cy - barH / 2f, cx + gap / 2f + barW, cy + barH / 2f);
                canvas.drawRoundRect(r1, cr, cr, paint);
                canvas.drawRoundRect(r2, cr, cr, paint);
            } else {
                float sz = 7.5f * d * scale;
                float ox = 1.5f * d * scale;
                path.reset();
                path.moveTo(cx - sz * 0.7f + ox, cy - sz);
                path.lineTo(cx + sz + ox, cy);
                path.lineTo(cx - sz * 0.7f + ox, cy + sz);
                path.close();
                canvas.drawPath(path, paint);
            }
        }
    }

    /** Crisp Material-style vector Enter / Return arrow icon (19x13dp optical box). */
    private static final class EnterIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final float d;

        EnterIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float iw = 18f * d;
            float ih = 12f * d;
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float midY = cy + ih * 0.22f;
            float head = 4.5f * d;

            path.reset();
            path.moveTo(right, top);
            path.lineTo(right, midY);
            path.lineTo(left, midY);
            path.moveTo(left + head, midY - head);
            path.lineTo(left, midY);
            path.lineTo(left + head, midY + head);
            canvas.drawPath(path, paint);
        }
    }

    /** Crisp Material-style vector Backspace icon matching EnterIconView stroke & optical size. */
    private static final class BackspaceIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final float d;

        BackspaceIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float iw = 20f * d;
            float ih = 14f * d;
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float bottom = cy + ih / 2f;
            float tipX = left + 5.5f * d;

            path.reset();
            // Pentagonal backspace outline
            path.moveTo(left, cy);
            path.lineTo(tipX, top);
            path.lineTo(right, top);
            path.lineTo(right, bottom);
            path.lineTo(tipX, bottom);
            path.close();
            // Inner X
            float xCx = cx + 2.2f * d;
            float xR = 3.0f * d;
            path.moveTo(xCx - xR, cy - xR);
            path.lineTo(xCx + xR, cy + xR);
            path.moveTo(xCx + xR, cy - xR);
            path.lineTo(xCx - xR, cy + xR);
            canvas.drawPath(path, paint);
        }
    }

    /** Lightweight animated vertical-bar waveform driven by real RMS audio levels. */
    private static final class WaveformView extends View {
        private static final int BARS = 14;
        private final float[] levels = new float[BARS];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        WaveformView(Context ctx, boolean dark) {
            super(ctx);
            paint.setColor(dark ? 0xFF60A5FA : 0xFF2563EB);
            for (int i = 0; i < BARS; i++) levels[i] = 0.15f;
        }

        void pushLevel(float lvl) {
            System.arraycopy(levels, 1, levels, 0, BARS - 1);
            levels[BARS - 1] = Math.max(0.12f, Math.min(1f, lvl));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float slot = (float) w / BARS;
            float barW = Math.max(3f, slot * 0.52f);
            float r = barW / 2f;
            for (int i = 0; i < BARS; i++) {
                float bh = Math.max(barW, h * levels[i]);
                float cx = i * slot + slot / 2f;
                float top = (h - bh) / 2f;
                rect.set(cx - barW / 2f, top, cx + barW / 2f, top + bh);
                canvas.drawRoundRect(rect, r, r, paint);
            }
        }
    }
}
