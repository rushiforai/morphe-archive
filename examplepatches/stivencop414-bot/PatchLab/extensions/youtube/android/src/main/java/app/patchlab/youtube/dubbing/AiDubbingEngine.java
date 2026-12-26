package app.patchlab.youtube.dubbing;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.PlaybackParams;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.audio.AudioEngine;

/**
 * Coordinates end-to-end AI Voice Dubbing inside YouTube:
 * 1. Fetches timed captions (or optional Deepgram Nova-3 STT if captions are missing).
 * 2. Asks Gemini Voice Casting Director to pick the most natural Deepgram Aura-2 Spanish voice.
 * 3. Translates upcoming sentence batches literally with Gemini (`EN -> ES`).
 * 4. Synthesizes 24kHz WAV clips with Deepgram Aura-2 (sliding 3-segment lookahead + LRU disk cache).
 * 5. Plays synced Spanish voice via AudioTrack while smoothly ducking YouTube's original audio,
 *    auto-pausing when playback stalls/pauses and gently fitting speech speed up to 1.25x.
 *
 * Performs ZERO network calls and ZERO audio interference when disabled.
 */
public final class AiDubbingEngine {
    private static final String TAG = "PatchLab-Dub";
    private static final int TRANSLATE_BATCH_SIZE = 6;
    private static final int LOOKAHEAD_CLIPS = 3;
    private static final long PAUSE_DETECT_MS = 700L;

    public static final String PREF_ENABLED = "ai_dubbing_enabled";
    public static final String PREF_AUTO_CAST = "ai_dubbing_auto_cast";
    public static final String PREF_MANUAL_VOICE = "ai_dubbing_manual_voice";
    public static final String PREF_ACCENT = "ai_dubbing_accent";       // auto | latam | mx | es
    public static final String PREF_GEMINI_MODEL = "ai_dubbing_gemini_model";
    public static final String PREF_DUCK_PCT = "ai_dubbing_duck_pct";   // 0..40 (% of original audio)
    public static final String PREF_STT_FALLBACK = "ai_dubbing_stt_fallback";
    public static final String PREF_MAX_FIT_SPEED_PCT = "ai_dubbing_max_speed_pct"; // 100..135

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService PREP_EXEC = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "PatchLab-DubPrep");
            t.setDaemon(true);
            return t;
        }
    });
    private static final ExecutorService PLAY_EXEC = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "PatchLab-DubPlay");
            t.setDaemon(true);
            return t;
        }
    });

    private static final AtomicInteger EPOCH = new AtomicInteger(0);
    private static final AtomicInteger PREVIEW_GEN = new AtomicInteger(0);
    private static volatile String activeVideoId = null;
    private static volatile String lastNoKeyToastVideoId = null;
    private static volatile long lastPosMs = -1L;
    private static volatile long lastAdvanceElapsed = 0L;
    private static volatile boolean loadingTranscript = false;
    private static volatile boolean fetchingClip = false;
    private static volatile boolean tlangTriedForVideo = false;
    private static volatile boolean geminiFallbackWarned = false;

    private static volatile TranscriptExtractor.VideoTranscript currentTranscript = null;
    private static volatile GeminiDubDirector.VoiceCastResult currentCast = null;
    private static volatile String statusText = "";
    private static volatile String lastCastSummary = "";

    private static final ConcurrentHashMap<Integer, String> TRANSLATED_ES =
            new ConcurrentHashMap<Integer, String>();
    private static final ConcurrentHashMap<Integer, DeepgramTtsClient.TtsClip> READY_CLIPS =
            new ConcurrentHashMap<Integer, DeepgramTtsClient.TtsClip>();
    private static final ConcurrentHashMap<String, GeminiDubDirector.VoiceCastResult> CAST_CACHE =
            new ConcurrentHashMap<String, GeminiDubDirector.VoiceCastResult>();

    private static volatile boolean speaking = false;
    private static volatile int playingSegIndex = -1;
    private static volatile AudioTrack activeTrack = null;

    private AiDubbingEngine() {}

    public static boolean isEnabled() {
        return PatchLabPrefs.isEnabled(PREF_ENABLED, false);
    }

    /**
     * Called on ExoPlayer AudioTrack volume updates (lock-free, hot path).
     * Returns 1.0f whenever dubbing is disabled or no Spanish voice clip is currently speaking.
     */
    public static float getOriginalVolumeMultiplier() {
        if (!speaking || !isEnabled()) return 1.0f;
        GeminiDubDirector.VoiceCastResult cast = currentCast;
        float defaultDuck = PatchLabPrefs.getInt(PREF_DUCK_PCT, 12) / 100.0f;
        if (PatchLabPrefs.isEnabled(PREF_AUTO_CAST, true) && cast != null && PatchLabPrefs.getInt(PREF_DUCK_PCT, 12) == 12) {
            return Math.max(0.0f, Math.min(0.45f, cast.duckLevel));
        }
        return Math.max(0.0f, Math.min(0.45f, defaultDuck));
    }

    /**
     * Hooked cleanly from AdvancedPlayerController.onPlaybackProgress().
     */
    public static void onPlaybackTick(final String videoId, final long posMs, final long durMs) {
        if (!isEnabled()) {
            if (speaking || activeTrack != null) stopAndRestore();
            return;
        }
        if (videoId == null || videoId.isEmpty()) return;

        final Context ctx = PatchLabPrefs.getAppContext();
        if (ctx == null) return;

        long now = SystemClock.elapsedRealtime();
        boolean videoChanged = !videoId.equals(activeVideoId);
        if (videoChanged) {
            resetForVideo(videoId);
            ensurePreparedAsync(ctx, videoId);
            return;
        }

        // Detect pause / stall so Spanish audio pauses immediately instead of drifting
        if (posMs != lastPosMs) {
            lastPosMs = posMs;
            lastAdvanceElapsed = now;
        } else if (speaking && now - lastAdvanceElapsed > PAUSE_DETECT_MS) {
            stopCurrentTrackOnly();
            return;
        }

        TranscriptExtractor.VideoTranscript tr = currentTranscript;
        if (tr == null) {
            if (!loadingTranscript) ensurePreparedAsync(ctx, videoId);
            return;
        }
        if (tr.hasNativeSpanishAudio || tr.segments.isEmpty()) {
            return;
        }

        // Find active segment matching current YouTube timestamp
        int segIdx = findSegmentIndex(tr.segments, posMs);
        if (segIdx < 0) return;

        // If user seeked far away from currently speaking segment, stop immediately
        if (speaking && playingSegIndex != segIdx) {
            stopCurrentTrackOnly();
        }

        // Kick off sliding lookahead translation + Deepgram Aura-2 synthesis
        ensureLookaheadAsync(ctx, tr, segIdx, EPOCH.get());

        // Trigger playback of ready clip when inside its window (and not already played)
        if (!speaking && playingSegIndex != segIdx && (now - lastAdvanceElapsed) <= PAUSE_DETECT_MS) {
            TranscriptExtractor.CaptionSegment seg = tr.segments.get(segIdx);
            if (posMs >= seg.startMs - 250L && posMs < seg.endMs - 300L) {
                DeepgramTtsClient.TtsClip clip = READY_CLIPS.get(Integer.valueOf(segIdx));
                if (clip != null && clip.ok) {
                    playClipAsync(segIdx, seg, clip, EPOCH.get());
                }
            }
        }
    }

    public static void startForCurrentVideo(final Context ctx, final String videoId) {
        if (ctx == null || videoId == null || videoId.isEmpty()) {
            String msg = PatchLabPrefs.tr("Abre un video primero", "Open a video first");
            setStatus(msg);
            toast(ctx, msg);
            return;
        }
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        PatchLabPrefs.setEnabled(PREF_ENABLED, true);
        String dgKey = DubbingSecurity.getSecret(app, DubbingSecurity.SLOT_DEEPGRAM_KEY);
        if (dgKey == null || dgKey.trim().isEmpty()) {
            String msg = PatchLabPrefs.tr("Configura primero la API key de Deepgram", "Set your Deepgram API key first");
            setStatus(msg);
            toast(app, msg);
            return;
        }
        Log.i(TAG, "Starting dubbing for videoId=" + videoId);
        resetForVideo(videoId);
        lastNoKeyToastVideoId = null;
        ensurePreparedAsync(app, videoId);
    }

    public static void onKeysUpdated(final Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        lastNoKeyToastVideoId = null;
        geminiFallbackWarned = false;
        CAST_CACHE.clear();
        if (isEnabled()) {
            String dgKey = DubbingSecurity.getSecret(app, DubbingSecurity.SLOT_DEEPGRAM_KEY);
            if (dgKey == null || dgKey.trim().isEmpty()) {
                stopAndRestore();
                setStatus(PatchLabPrefs.tr("Falta API key de Deepgram", "Missing Deepgram API key"));
                return;
            }
            String vid = activeVideoId;
            if (vid != null && !vid.isEmpty()) {
                resetForVideo(vid);
                ensurePreparedAsync(app, vid);
            } else {
                setStatus(PatchLabPrefs.tr("Listo — abre un video", "Ready — open a video"));
            }
        }
    }

    public static void onVoicePrefChanged() {
        CAST_CACHE.clear();
        READY_CLIPS.clear();
        currentCast = null;
        lastCastSummary = "";
        String vid = activeVideoId;
        Context ctx = PatchLabPrefs.getAppContext();
        if (isEnabled() && ctx != null && vid != null && !vid.isEmpty()) {
            resetForVideo(vid);
            ensurePreparedAsync(ctx, vid);
        }
    }

    public static void stopAndRestore() {
        EPOCH.incrementAndGet();
        stopCurrentTrackOnly();
        playingSegIndex = -1;
        AudioEngine.reapplyTrackVolumePublic();
    }

    public static void resetForVideo(String videoId) {
        EPOCH.incrementAndGet();
        stopCurrentTrackOnly();
        activeVideoId = videoId;
        lastPosMs = -1L;
        lastAdvanceElapsed = SystemClock.elapsedRealtime();
        playingSegIndex = -1;
        loadingTranscript = false;
        fetchingClip = false;
        tlangTriedForVideo = false;
        geminiFallbackWarned = false;
        currentTranscript = null;
        currentCast = null;
        TRANSLATED_ES.clear();
        READY_CLIPS.clear();
    }

    public static String getStatusLine() {
        if (statusText == null || statusText.isEmpty()) {
            return isEnabled()
                    ? PatchLabPrefs.tr("Listo — abre un video", "Ready — open a video")
                    : PatchLabPrefs.tr("Desactivado", "Disabled");
        }
        return statusText;
    }

    public static String getLastCastSummary() {
        return lastCastSummary == null ? "" : lastCastSummary;
    }

    public static void clearCache(Context ctx) {
        CAST_CACHE.clear();
        TRANSLATED_ES.clear();
        READY_CLIPS.clear();
        DeepgramTtsClient.clearCache(ctx);
        setStatus(PatchLabPrefs.tr("Caché limpiada", "Cache cleared"));
    }

    public static void previewVoiceAsync(final Context ctx, final Runnable onDone) {
        if (ctx == null) return;
        final String dgKey = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
        if (dgKey == null || dgKey.trim().isEmpty()) {
            toast(ctx, PatchLabPrefs.tr("Configura primero la API key de Deepgram", "Set your Deepgram API key first"));
            if (onDone != null) MAIN.post(onDone);
            return;
        }
        final String voiceId = currentVoiceId();
        final DeepgramVoiceCatalog.VoiceProfile vp = DeepgramVoiceCatalog.resolveOrDefault(voiceId);
        final int gen = PREVIEW_GEN.incrementAndGet();
        final int epoch = EPOCH.get();
        Log.i(TAG, "Preview requested voice=" + vp.modelId);
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        Thread previewThread = new Thread(new Runnable() {
            @Override
            public void run() {
                String sample = "Hola, soy " + vp.displayName
                        + ". Así sonaría el doblaje natural en español con PatchLab.";
                DeepgramTtsClient.TtsClip clip = DeepgramTtsClient.synthesize(
                        app, "preview", vp.modelId, 0L, sample, dgKey, () -> gen != PREVIEW_GEN.get());
                if (gen != PREVIEW_GEN.get()) return;
                if (clip.ok) {
                    Log.i(TAG, "Preview synthesized voice=" + vp.modelId + " sr=" + clip.sampleRate + " durMs=" + clip.durationMs);
                    PLAY_EXEC.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (gen != PREVIEW_GEN.get()) return;
                            playRawTrackBlocking(clip, 1.0f, epoch, -999);
                        }
                    });
                } else {
                    Log.w(TAG, "Preview failed: " + clip.error);
                    toast(app, clip.error != null ? clip.error : "Deepgram error");
                }
                if (onDone != null) MAIN.post(onDone);
            }
        }, "PatchLab-DubPreview");
        previewThread.setDaemon(true);
        previewThread.start();
    }

    public static String currentVoiceId() {
        GeminiDubDirector.VoiceCastResult cast = currentCast;
        if (PatchLabPrefs.isEnabled(PREF_AUTO_CAST, true) && cast != null) {
            return cast.voiceId;
        }
        return DeepgramVoiceCatalog.resolveOrDefault(
                PatchLabPrefs.getString(PREF_MANUAL_VOICE, DeepgramVoiceCatalog.DEFAULT_VOICE_ID)).modelId;
    }

    private static void ensurePreparedAsync(final Context ctx, final String videoId) {
        if (loadingTranscript) return;
        final String geminiKey = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_GEMINI_KEY);
        final String dgKey = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
        final boolean hasGemini = geminiKey != null && !geminiKey.trim().isEmpty();
        if (dgKey == null || dgKey.trim().isEmpty()) {
            String msg = PatchLabPrefs.tr(
                    "Falta API key de Deepgram",
                    "Missing Deepgram API key");
            setStatus(msg);
            if (!videoId.equals(lastNoKeyToastVideoId)) {
                lastNoKeyToastVideoId = videoId;
                Log.w(TAG, "Prepare skipped: missing Deepgram API key for videoId=" + videoId);
                toast(ctx, msg);
            }
            return;
        }
        final int epoch = EPOCH.get();
        loadingTranscript = true;
        setStatus(PatchLabPrefs.tr("Extrayendo subtítulos…", "Extracting captions…"));
        Log.i(TAG, "Prepare start videoId=" + videoId + " mode=" + (hasGemini ? "gemini+deepgram" : "deepgram-only"));

        PREP_EXEC.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    TranscriptExtractor.VideoTranscript tr = TranscriptExtractor.fetch(videoId);
                    if (epoch != EPOCH.get()) return;

                    if (tr.hasNativeSpanishAudio) {
                        currentTranscript = tr;
                        Log.i(TAG, "Skip dubbing: video already has native Spanish audio track (" + videoId + ")");
                        setStatus(PatchLabPrefs.tr(
                                "Este video ya tiene audio en español nativo",
                                "This video already has a native Spanish audio track"));
                        toast(ctx, getStatusLine());
                        return;
                    }

                    if (!"OK".equalsIgnoreCase(tr.playabilityStatus) && tr.segments.isEmpty()) {
                        currentTranscript = tr;
                        String reason = tr.playabilityReason.isEmpty() ? tr.playabilityStatus : tr.playabilityReason;
                        Log.w(TAG, "Innertube non-OK playability videoId=" + videoId
                                + " status=" + tr.playabilityStatus + " reason=" + reason);
                        String msg = PatchLabPrefs.tr(
                                "YouTube bloqueó subtítulos en esta red: ",
                                "YouTube blocked captions on this network: ") + reason;
                        setStatus(msg);
                        toast(ctx, msg);
                        return;
                    }

                    if (tr.segments.isEmpty()) {
                        if (PatchLabPrefs.isEnabled(PREF_STT_FALLBACK, false) && tr.fallbackAudioUrl != null) {
                            Log.i(TAG, "No captions — trying Deepgram Nova-3 STT fallback for " + videoId);
                            setStatus(PatchLabPrefs.tr(
                                    "Sin subtítulos — transcribiendo con Deepgram Nova-3…",
                                    "No captions — transcribing with Deepgram Nova-3…"));
                            List<TranscriptExtractor.CaptionSegment> stt =
                                    TranscriptExtractor.transcribeWithDeepgramStt(
                                            tr.fallbackAudioUrl, tr.fallbackAudioMime, dgKey);
                            tr = new TranscriptExtractor.VideoTranscript(
                                    tr.videoId, tr.title, tr.author, tr.description,
                                    tr.lengthSeconds, "auto", false, true,
                                    tr.fallbackAudioUrl, tr.fallbackAudioMime, null, "OK", "", stt);
                            Log.i(TAG, "Deepgram STT fallback returned segments=" + stt.size());
                        }
                    }
                    if (epoch != EPOCH.get()) return;

                    if (tr.segments.isEmpty()) {
                        currentTranscript = tr;
                        Log.w(TAG, "No captions available for videoId=" + videoId
                                + " (sttFallback=" + PatchLabPrefs.isEnabled(PREF_STT_FALLBACK, false)
                                + " hasAudioUrl=" + (tr.fallbackAudioUrl != null) + ")");
                        setStatus(PatchLabPrefs.tr(
                                "Sin subtítulos disponibles (activa fallback STT)",
                                "No captions available (enable STT fallback)"));
                        return;
                    }

                    if (tr.sourceLang != null && tr.sourceLang.toLowerCase().startsWith("es")) {
                        currentTranscript = tr;
                        Log.i(TAG, "Skip dubbing: video sourceLang is already " + tr.sourceLang);
                        setStatus(PatchLabPrefs.tr(
                                "El video ya está en español",
                                "Video is already in Spanish"));
                        return;
                    }

                    currentTranscript = tr;
                    Log.i(TAG, "Transcript ready videoId=" + videoId + " lang=" + tr.sourceLang
                            + " isAsr=" + tr.isAsr + " segments=" + tr.segments.size());

                    // Voice Casting (Gemini when available, smart heuristic when Deepgram-only)
                    String accent = PatchLabPrefs.getString(PREF_ACCENT, "auto");
                    String model = PatchLabPrefs.getString(PREF_GEMINI_MODEL, GeminiDubDirector.DEFAULT_MODEL);
                    if (PatchLabPrefs.isEnabled(PREF_AUTO_CAST, true)) {
                        String cacheKey = videoId + "|" + accent + (hasGemini ? "|gem" : "|heur");
                        GeminiDubDirector.VoiceCastResult cast = CAST_CACHE.get(cacheKey);
                        if (cast == null) {
                            if (hasGemini) {
                                setStatus(PatchLabPrefs.tr(
                                        "Gemini eligiendo la mejor voz natural…",
                                        "Gemini casting the most natural voice…"));
                                try {
                                    cast = GeminiDubDirector.castVoice(geminiKey, model, tr, accent);
                                } catch (Throwable gErr) {
                                    Log.w(TAG, "Gemini cast failed, using heuristic: " + gErr.getMessage());
                                    cast = GeminiDubDirector.heuristicCastVoice(tr, accent);
                                }
                            } else {
                                cast = GeminiDubDirector.heuristicCastVoice(tr, accent);
                            }
                            CAST_CACHE.put(cacheKey, cast);
                        }
                        if (epoch != EPOCH.get()) return;
                        currentCast = cast;
                        lastCastSummary = cast.displayName + " (" + cast.voiceId + ") · " + cast.reason;
                        setStatus((hasGemini ? PatchLabPrefs.tr("Voz elegida: ", "Cast voice: ")
                                : PatchLabPrefs.tr("Modo sin Gemini · ", "No-Gemini mode · ")) + cast.displayName);
                        Log.i(TAG, "Cast for " + videoId + ": " + lastCastSummary);
                    } else {
                        DeepgramVoiceCatalog.VoiceProfile vp = DeepgramVoiceCatalog.resolveOrDefault(
                                PatchLabPrefs.getString(PREF_MANUAL_VOICE, DeepgramVoiceCatalog.DEFAULT_VOICE_ID));
                        currentCast = new GeminiDubDirector.VoiceCastResult(
                                vp.modelId, vp.displayName, vp.style, 1.0f,
                                PatchLabPrefs.getInt(PREF_DUCK_PCT, 12) / 100.0f);
                        lastCastSummary = vp.displayName + " (" + vp.modelId + ")";
                        setStatus(PatchLabPrefs.tr("Voz manual: ", "Manual voice: ") + vp.displayName);
                        Log.i(TAG, "Manual voice for " + videoId + ": " + lastCastSummary);
                    }

                    // Best-effort single attempt for YouTube auto-translated Spanish captions in Deepgram-only mode
                    if (!hasGemini && !tlangTriedForVideo && tr.tlangEsUrl != null) {
                        tlangTriedForVideo = true;
                        List<TranscriptExtractor.CaptionSegment> esSegs =
                                TranscriptExtractor.fetchTlangEs(tr.tlangEsUrl);
                        if (epoch != EPOCH.get()) return;
                        if (esSegs.size() >= Math.max(1, tr.segments.size() / 2)) {
                            int mapped = 0;
                            for (int i = 0; i < tr.segments.size(); i++) {
                                long target = tr.segments.get(i).startMs;
                                String bestTxt = findClosestText(esSegs, target);
                                if (bestTxt != null && !bestTxt.isEmpty()) {
                                    TRANSLATED_ES.put(Integer.valueOf(i), bestTxt);
                                    mapped++;
                                }
                            }
                            Log.i(TAG, "tlang=es mapped " + mapped + "/" + tr.segments.size() + " segments");
                        } else {
                            Log.i(TAG, "tlang=es unavailable (size=" + esSegs.size() + "), will use MyMemory fallback");
                        }
                    }

                    ensureLookaheadAsync(ctx, tr, Math.max(0, findSegmentIndex(tr.segments, lastPosMs)), epoch);
                } catch (Throwable t) {
                    Log.w(TAG, "Prepare failed: " + t.getMessage());
                    setStatus(PatchLabPrefs.tr("Error preparando doblaje: ", "Dubbing prep error: ") + t.getMessage());
                } finally {
                    loadingTranscript = false;
                }
            }
        });
    }

    private static void ensureLookaheadAsync(
            final Context ctx,
            final TranscriptExtractor.VideoTranscript tr,
            final int startIdx,
            final int epoch
    ) {
        if (fetchingClip || startIdx < 0 || startIdx >= tr.segments.size()) return;
        boolean needWork = false;
        int end = Math.min(tr.segments.size(), startIdx + LOOKAHEAD_CLIPS);
        for (int i = startIdx; i < end; i++) {
            if (!READY_CLIPS.containsKey(Integer.valueOf(i))) {
                needWork = true;
                break;
            }
        }
        if (!needWork) return;

        final String geminiKey = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_GEMINI_KEY);
        final String dgKey = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
        final boolean hasGemini = geminiKey != null && !geminiKey.trim().isEmpty();
        if (dgKey == null || dgKey.trim().isEmpty()) return;

        fetchingClip = true;
        PREP_EXEC.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    if (epoch != EPOCH.get()) return;
                    String model = PatchLabPrefs.getString(PREF_GEMINI_MODEL, GeminiDubDirector.DEFAULT_MODEL);
                    String voiceId = currentVoiceId();
                    DeepgramVoiceCatalog.VoiceProfile vp = DeepgramVoiceCatalog.resolveOrDefault(voiceId);

                    // 1. Translate batch if any upcoming segment is missing
                    boolean missingTx = false;
                    for (int i = startIdx; i < end; i++) {
                        if (!TRANSLATED_ES.containsKey(Integer.valueOf(i))) {
                            missingTx = true;
                            break;
                        }
                    }
                    if (missingTx) {
                        Map<Integer, String> batch = null;
                        if (hasGemini) {
                            try {
                                batch = GeminiDubDirector.translateBatch(
                                        geminiKey, model, tr.segments,
                                        startIdx, startIdx + TRANSLATE_BATCH_SIZE,
                                        tr.sourceLang, vp.codeSwitch);
                                Log.i(TAG, "Gemini translated " + batch.size() + " segments from idx=" + startIdx);
                            } catch (Throwable gErr) {
                                Log.w(TAG, "Gemini translate failed, falling back to MyMemory: " + gErr.getMessage());
                                if (!geminiFallbackWarned) {
                                    geminiFallbackWarned = true;
                                    toast(ctx, PatchLabPrefs.tr(
                                            "Gemini falló — usando traductor alternativo",
                                            "Gemini failed — using fallback translator"));
                                }
                            }
                        }
                        if (epoch != EPOCH.get()) return;
                        if (batch == null || batch.isEmpty()) {
                            batch = GeminiDubDirector.translateBatchFree(
                                    tr.segments, startIdx, end, tr.sourceLang);
                            Log.i(TAG, "MyMemory translated " + batch.size() + " segments from idx=" + startIdx);
                        }
                        TRANSLATED_ES.putAll(batch);
                    }

                    // 2. Synthesize only the next LOOKAHEAD_CLIPS via Deepgram Aura-2
                    for (int i = startIdx; i < end; i++) {
                        if (epoch != EPOCH.get()) return;
                        if (READY_CLIPS.containsKey(Integer.valueOf(i))) continue;
                        String es = TRANSLATED_ES.get(Integer.valueOf(i));
                        if (es == null || es.isEmpty()) continue;
                        TranscriptExtractor.CaptionSegment seg = tr.segments.get(i);
                        DeepgramTtsClient.TtsClip clip = DeepgramTtsClient.synthesize(
                                ctx, tr.videoId, vp.modelId, seg.startMs, es, dgKey,
                                () -> epoch != EPOCH.get());
                        if (epoch != EPOCH.get()) return;
                        if (clip.ok) {
                            READY_CLIPS.put(Integer.valueOf(i), clip);
                            Log.i(TAG, "Synth ready seg=" + i + " voice=" + vp.modelId
                                    + " sr=" + clip.sampleRate + " durMs=" + clip.durationMs);
                            setStatus((hasGemini ? PatchLabPrefs.tr("Doblaje activo · ", "Dubbing active · ")
                                    : PatchLabPrefs.tr("Doblaje activo (sin Gemini) · ", "Dubbing active (no Gemini) · "))
                                    + vp.displayName);
                        } else if (clip.httpCode == 401 || clip.httpCode == 402 || clip.httpCode == 403) {
                            Log.w(TAG, "Deepgram fatal HTTP " + clip.httpCode + ": " + clip.error);
                            setStatus(clip.error);
                            toast(ctx, clip.error);
                            return;
                        } else {
                            Log.w(TAG, "Deepgram synth failed seg=" + i + ": " + clip.error);
                        }
                    }

                    // Bound RAM cache around active playback position
                    for (Integer k : READY_CLIPS.keySet()) {
                        if (k.intValue() < startIdx - 4 || k.intValue() > startIdx + 12) {
                            READY_CLIPS.remove(k);
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Lookahead failed: " + t.getMessage());
                    setStatus(PatchLabPrefs.tr("Error traduciendo: ", "Translation error: ") + t.getMessage());
                } finally {
                    fetchingClip = false;
                }
            }
        });
    }

    private static void playClipAsync(
            final int segIdx,
            final TranscriptExtractor.CaptionSegment seg,
            final DeepgramTtsClient.TtsClip clip,
            final int epoch
    ) {
        playingSegIndex = segIdx;
        float baseSpeed = (currentCast != null) ? currentCast.speed : 1.0f;
        float maxFit = Math.max(1.0f, Math.min(1.35f,
                PatchLabPrefs.getInt(PREF_MAX_FIT_SPEED_PCT, 125) / 100.0f));
        long slotMs = seg.durationMs();
        float targetSpeed = baseSpeed;
        if (clip.durationMs > 0L && slotMs > 0L) {
            float needed = (float) clip.durationMs / (float) slotMs;
            if (needed > targetSpeed) targetSpeed = Math.min(maxFit, needed);
        }
        final float speed = Math.max(0.90f, Math.min(maxFit, targetSpeed));

        PLAY_EXEC.execute(new Runnable() {
            @Override
            public void run() {
                playRawTrackBlocking(clip, speed, epoch, segIdx);
            }
        });
    }

    private static void playRawTrackBlocking(DeepgramTtsClient.TtsClip clip, float speed, int epoch, int segIdx) {
        if (epoch != EPOCH.get() || !clip.ok) return;
        int dataOffset = DeepgramTtsClient.findWavDataOffset(clip.wavBytes);
        int pcmLen = clip.wavBytes.length - dataOffset;
        if (pcmLen <= 0) return;

        int sampleRate = clip.sampleRate > 0 ? clip.sampleRate : 24000;
        int totalFrames = pcmLen / 2; // 16-bit mono
        AudioTrack track = null;
        try {
            int minBuf = AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
            int bufSize = Math.max(minBuf > 0 ? minBuf * 2 : 16384, 16384);
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufSize)
                    .build();

            activeTrack = track;
            speaking = true;
            float duck = getOriginalVolumeMultiplier();
            AudioEngine.reapplyTrackVolumePublic();
            Log.i(TAG, "Play start seg=" + segIdx + " sr=" + sampleRate + " frames=" + totalFrames
                    + " durMs=" + clip.durationMs + " speed=" + speed + " duck=" + duck + " mode=STREAM");

            track.play();
            if (Math.abs(speed - 1.0f) > 0.03f) {
                try {
                    PlaybackParams pp = new PlaybackParams();
                    pp.setSpeed(speed);
                    pp.setPitch(1.0f);
                    track.setPlaybackParams(pp);
                } catch (Throwable pt) {
                    Log.w(TAG, "PlaybackParams ignored: " + pt.getMessage());
                }
            }

            // Stream PCM in chunks so pause/seek cancels promptly without huge static AudioFlinger buffers
            int offset = dataOffset;
            int remaining = pcmLen;
            int chunkSize = 4096;
            while (remaining > 0 && epoch == EPOCH.get() && activeTrack == track) {
                int toWrite = Math.min(chunkSize, remaining);
                int written = track.write(clip.wavBytes, offset, toWrite);
                if (written <= 0) {
                    Log.w(TAG, "AudioTrack write returned " + written);
                    break;
                }
                offset += written;
                remaining -= written;
            }

            // Wait for hardware playback head to drain completely (bounded by deadline + stall guard)
            long waitMs = Math.max(400L, Math.round(clip.durationMs / Math.max(0.8f, speed)) + 900L);
            long deadline = SystemClock.elapsedRealtime() + waitMs;
            int lastHead = -1;
            long lastHeadMove = SystemClock.elapsedRealtime();
            while (epoch == EPOCH.get()
                    && activeTrack == track
                    && SystemClock.elapsedRealtime() < deadline) {
                int head = track.getPlaybackHeadPosition();
                if (head >= totalFrames) break;
                if (head != lastHead) {
                    lastHead = head;
                    lastHeadMove = SystemClock.elapsedRealtime();
                } else if (SystemClock.elapsedRealtime() - lastHeadMove > 1200L) {
                    break;
                }
                Thread.sleep(40L);
            }
            Log.i(TAG, "Play done seg=" + segIdx + " head=" + (track != null ? track.getPlaybackHeadPosition() : -1)
                    + "/" + totalFrames);
        } catch (Throwable t) {
            Log.w(TAG, "AudioTrack playback error: " + t.getMessage());
        } finally {
            if (track != null) {
                try { track.stop(); } catch (Throwable ignored) {}
                try { track.release(); } catch (Throwable ignored) {}
            }
            if (activeTrack == track) {
                activeTrack = null;
                speaking = false;
                AudioEngine.reapplyTrackVolumePublic();
                Log.i(TAG, "Duck restored seg=" + segIdx);
            }
        }
    }

    private static String findClosestText(List<TranscriptExtractor.CaptionSegment> segs, long targetMs) {
        String best = null;
        long bestDiff = 2500L;
        for (TranscriptExtractor.CaptionSegment s : segs) {
            long diff = Math.abs(s.startMs - targetMs);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = s.text;
            }
        }
        return best;
    }

    private static void stopCurrentTrackOnly() {
        AudioTrack t = activeTrack;
        activeTrack = null;
        speaking = false;
        if (t != null) {
            try { t.pause(); t.flush(); } catch (Throwable ignored) {}
        }
        AudioEngine.reapplyTrackVolumePublic();
    }

    private static int findSegmentIndex(List<TranscriptExtractor.CaptionSegment> segs, long posMs) {
        if (segs == null || segs.isEmpty() || posMs < 0L) return -1;
        for (int i = 0; i < segs.size(); i++) {
            TranscriptExtractor.CaptionSegment s = segs.get(i);
            if (posMs >= s.startMs - 250L && posMs < s.endMs) return i;
            if (s.startMs > posMs) return i;
        }
        return -1;
    }

    private static void setStatus(String s) {
        statusText = s != null ? s : "";
    }

    private static void toast(final Context ctx, final String msg) {
        if (ctx == null || msg == null || msg.isEmpty()) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(ctx, "PatchLab Dubbing: " + msg, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            }
        });
    }
}