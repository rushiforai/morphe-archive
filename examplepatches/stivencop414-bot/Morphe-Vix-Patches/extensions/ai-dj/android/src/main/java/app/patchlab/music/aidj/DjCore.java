package app.patchlab.music.aidj;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.util.Log;

import java.util.List;

/**
 * Central singleton facade for PatchLab AI DJ Intelligence 2.0.
 * Preserves 100% backward-compatible static entrypoints invoked by Morphe bytecode hooks,
 * while orchestrating the dual-engine agentic architecture (Motor A Brain + Motor B Voice).
 */
public final class DjCore {

    public interface TextCallback {
        void onResult(boolean ok, String message);
    }

    private static final String TAG = "PatchLabAIDJ";
    private static final DjCore INSTANCE = new DjCore();

    private volatile Context appContext;
    private volatile boolean initialized = false;

    private final DjStateMachine stateMachine = new DjStateMachine();
    private final DjAudioMixer audioMixer = new DjAudioMixer();
    private final DjAudioEngine audioEngine = new DjAudioEngine();
    private final DjContextEngine contextEngine = new DjContextEngine();
    private final VoiceProviderManager voiceManager = new VoiceProviderManager();
    private final LlmProviderManager llmManager = new LlmProviderManager();
    private final MusicCandidateRetrieval candidateRetrieval = new MusicCandidateRetrieval();
    private final PlaybackQueueController queueController = new PlaybackQueueController();
    private final DjDecisionEngine decisionEngine = new DjDecisionEngine();

    private volatile DjCacheManager cacheManager;
    private volatile ListeningProfileEngine profileEngine;
    private volatile DjMemoryEngine memoryEngine;
    private volatile MusicRecommendationEngine recommendationEngine;
    private volatile FeedbackLearningEngine feedbackEngine;
    private volatile DjOrchestrator orchestrator;
    private BroadcastReceiver noisyReceiver;

    // Track listen completion tracking for ListeningProfileEngine
    private volatile DjContextEngine.TrackInfo activeTrackForLearning;
    private volatile long activeTrackStartWallMs = 0L;

    private DjCore() {}

    public static DjCore get() {
        return INSTANCE;
    }

    /**
     * Hook entrypoint: called from Application.onCreate().
     * Lightweight init: spawns ZERO background threads when AI DJ is disabled.
     */
    public static void init(Context ctx) {
        if (ctx == null) return;
        INSTANCE.initInternal(ctx.getApplicationContext());
        if (ctx instanceof Activity && ctx.getClass().getName().endsWith("MusicActivity")) {
            DjUiController.attachFloatingPill((Activity) ctx);
        }
    }

    public static void onActivityAttached(Activity activity) {
        if (activity == null) return;
        INSTANCE.initInternal(activity.getApplicationContext());
        DjUiController.attachFloatingPill(activity);
    }

    private synchronized void initInternal(Context ctx) {
        if (initialized || ctx == null) return;
        this.appContext = ctx;
        try {
            DjSettings.init(ctx);
            voiceManager.init(ctx);
            DjSecurity.init(ctx);
            ResourceCostManager.init(ctx);
            this.cacheManager = new DjCacheManager(ctx);
            this.profileEngine = new ListeningProfileEngine(ctx);
            this.memoryEngine = new DjMemoryEngine(ctx);
            this.recommendationEngine = new MusicRecommendationEngine(candidateRetrieval, profileEngine);
            this.feedbackEngine = new FeedbackLearningEngine(profileEngine, memoryEngine);
            this.orchestrator = new DjOrchestrator(
                    ctx, stateMachine, contextEngine, profileEngine, memoryEngine,
                    recommendationEngine, queueController, feedbackEngine,
                    llmManager, voiceManager, decisionEngine, cacheManager, audioEngine, audioMixer
            );
            stateMachine.transition(
                    DjSettings.isEnabled() ? DjStateMachine.State.IDLE : DjStateMachine.State.DISABLED,
                    "init_v2"
            );
            if (DjSettings.isEnabled()) {
                registerNoisyReceiver(ctx);
                orchestrator.ensureAmbientActive(false);
            }
            if (ctx instanceof Application) {
                ((Application) ctx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(Activity a, Bundle b) {}
                    @Override public void onActivityStarted(Activity a) {}
                    @Override public void onActivityResumed(Activity a) {
                        if (a != null && a.getClass().getName().endsWith("MusicActivity")) {
                            DjUiController.attachFloatingPill(a);
                        }
                    }
                    @Override public void onActivityPaused(Activity a) {}
                    @Override public void onActivityStopped(Activity a) {}
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                    @Override public void onActivityDestroyed(Activity a) {}
                });
            }
            initialized = true;
            Log.i(TAG, "PatchLab AI DJ Intelligence 2.0 initialized (enabled=" + DjSettings.isEnabled()
                    + ", brain=" + DjSettings.getBrainPrimaryConfig().name
                    + ", voice=" + DjSettings.getVoiceProvider().labelEs + ")");
        } catch (Throwable t) {
            Log.w(TAG, "init failed safely: " + t.getClass().getSimpleName());
        }
    }

    public Context getAppContext() { return appContext; }
    public DjStateMachine getStateMachine() { return stateMachine; }
    public DjAudioMixer getAudioMixer() { return audioMixer; }
    public DjCacheManager getCacheManager() { return cacheManager; }
    public DjContextEngine getContextEngine() { return contextEngine; }
    public ListeningProfileEngine getProfileEngine() { return profileEngine; }
    public DjMemoryEngine getMemoryEngine() { return memoryEngine; }
    public PlaybackQueueController getQueueController() { return queueController; }
    public FeedbackLearningEngine getFeedbackEngine() { return feedbackEngine; }
    public DjOrchestrator getOrchestrator() { return orchestrator; }
    public LlmProviderManager getLlmManager() { return llmManager; }
    public VoiceProviderManager getVoiceManager() { return voiceManager; }

    public void setEnabled(boolean enabled) {
        DjSettings.setEnabled(enabled);
        if (enabled) {
            stateMachine.transition(DjStateMachine.State.IDLE, "user_enabled");
            if (appContext != null) registerNoisyReceiver(appContext);
            if (orchestrator != null) orchestrator.ensureAmbientActive(false);
        } else {
            unregisterNoisyReceiver();
            if (orchestrator != null) orchestrator.shutdown();
            audioMixer.restoreImmediately();
            audioMixer.abandonTransientFocusDuck(appContext);
        }
        DjUiController.refreshIndicator();
    }

    // ---- Morphe Bytecode Hook Entrypoints (100% Signature-Compatible) ----

    public static void onMediaSessionBound(MediaSession session) {
        if (session == null) return;
        try {
            if (!INSTANCE.initialized) return;
            INSTANCE.queueController.bindMediaSession(INSTANCE.appContext, session);
        } catch (Throwable ignored) {}
    }

    public static void onMetadataChanged(MediaMetadata metadata) {
        if (!INSTANCE.initialized || metadata == null) return;
        try {
            DjContextEngine.TrackInfo prevTrack = INSTANCE.activeTrackForLearning;
            long prevStart = INSTANCE.activeTrackStartWallMs;
            long prevPlayedPosMs = INSTANCE.contextEngine.getEstimatedPositionMs();

            boolean changed = INSTANCE.contextEngine.onMetadataChanged(metadata);
            if (changed) {
                DjContextEngine.ContextSnapshot snap = INSTANCE.contextEngine.snapshot();
                if (prevTrack != null && prevTrack.isValid() && prevStart > 0L && INSTANCE.profileEngine != null) {
                    long wallMs = Math.max(0L, System.currentTimeMillis() - prevStart);
                    long listenedMs = prevPlayedPosMs > 0L ? Math.min(wallMs, prevPlayedPosMs) : wallMs;
                    double ratio = prevTrack.durationMs > 0L
                            ? Math.min(1.0, (double) listenedMs / (double) prevTrack.durationMs)
                            : (listenedMs >= 30_000L ? 0.85 : 0.15);
                    INSTANCE.profileEngine.recordListenOutcome(
                            prevTrack.mediaId, prevTrack.title, prevTrack.artist, ratio, false
                    );
                }
                INSTANCE.activeTrackForLearning = snap.current;
                INSTANCE.activeTrackStartWallMs = System.currentTimeMillis();

                if (INSTANCE.orchestrator != null) {
                    INSTANCE.orchestrator.onTrackChanged(snap);
                }
            } else if (INSTANCE.orchestrator != null) {
                INSTANCE.orchestrator.notifySessionListeners();
            }
        } catch (Throwable t) {
            Log.w(TAG, "onMetadataChanged ignored: " + t.getClass().getSimpleName());
        }
    }

    public static void onPlaybackStateChanged(PlaybackState state) {
        if (!INSTANCE.initialized || state == null) return;
        try {
            INSTANCE.contextEngine.onPlaybackStateChanged(state);
            if (INSTANCE.orchestrator != null) {
                INSTANCE.orchestrator.onPlaybackStateChanged(INSTANCE.contextEngine.snapshot());
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPlaybackStateChanged ignored: " + t.getClass().getSimpleName());
        }
    }

    public static void onQueueChanged(List<?> queue) {
        if (!INSTANCE.initialized) return;
        try {
            INSTANCE.contextEngine.onQueueChanged(queue);
            if (INSTANCE.orchestrator != null) {
                INSTANCE.orchestrator.notifySessionListeners();
            }
        } catch (Throwable ignored) {}
    }

    public static void onMusicTrackPlay(AudioTrack track) {
        if (!INSTANCE.initialized || track == null) return;
        if (DjAudioEngine.isOwnAudioTrack(track)) return;
        INSTANCE.audioMixer.registerMusicTrack(track);
    }

    public static float onMusicTrackSetVolume(AudioTrack track, float volume) {
        if (!INSTANCE.initialized || track == null) return volume;
        if (DjAudioEngine.isOwnAudioTrack(track)) return volume;
        return INSTANCE.audioMixer.onMusicTrackSetVolume(track, volume);
    }

    public static void onMediaPlayerStart(MediaPlayer mp) {
        if (!INSTANCE.initialized || mp == null) return;
        INSTANCE.audioMixer.registerMediaPlayer(mp);
    }

    public static float onMediaPlayerSetVolume(MediaPlayer mp, float volume) {
        if (!INSTANCE.initialized || mp == null) return volume;
        return INSTANCE.audioMixer.onMediaPlayerSetVolume(mp, volume);
    }

    // ---- Agentic Controls & Diagnostics ----

    public String applyFeedback(FeedbackLearningEngine.Action action) {
        if (feedbackEngine == null) return DjI18n.t("Motor no inicializado", "Engine not initialized");
        DjContextEngine.ContextSnapshot snap = contextEngine.snapshot();
        String msg = feedbackEngine.apply(action, snap != null ? snap.current : null, orchestrator);
        DjUiController.refreshIndicator();
        return msg;
    }

    public void startDjSessionAsync(TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.startDjSession(cb);
    }

    public void pauseDjSession() {
        if (orchestrator != null) orchestrator.pauseDjSession();
    }

    public void resumeDjSession() {
        if (orchestrator != null) orchestrator.resumeDjSession();
    }

    public void endDjSession() {
        if (orchestrator != null) orchestrator.endDjSession();
    }

    public void startCustomAiSessionAsync(String prompt, TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.startCustomAiSession(prompt, cb);
    }

    public void triggerDjNowAsync(TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.triggerOnDemandIntervention(cb);
    }

    public void regenerateDjLineAsync(TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.regenerateSpeechNow(cb);
    }

    public String playNextPlannedTrack() {
        if (orchestrator != null) {
            return orchestrator.skipToNextTrackManually();
        }
        if (!DjSettings.isAllowQueueAutomation()) {
            return DjI18n.t("Automatización de cola desactivada en Ajustes", "Queue automation disabled in Settings");
        }
        MusicCandidateRetrieval.CandidateTrack next = queueController.playNextPlannedTrack(appContext);
        if (next == null) {
            return DjI18n.t("No hay pistas verificadas en el bloque planeado todavía", "No verified tracks in the planned block yet");
        }
        return DjI18n.t("Reproduciendo del bloque AI DJ: ", "Playing from AI DJ block: ") + next.title + " · " + next.artist;
    }

    // ---- AI Brain Diagnostics ----

    public void listBrainModelsAsync(LlmProviderConfig cfg, boolean isFallback, TextCallback cb) {
        if (orchestrator == null) { if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized")); return; }
        orchestrator.runDiagnosticAsync(() -> {
            String key = DjSecurity.resolveBrainApiKey(cfg, isFallback);
            LlmProviderManager.ModelsResult res = llmManager.listModels(cfg, key);
            if (!res.ok) {
                if (cb != null) cb.onResult(false, res.message);
                return;
            }
            StringBuilder sb = new StringBuilder(DjI18n.t("Modelos (", "Models (") + res.modelIds.size() + ", " + res.latencyMs + " ms):\n");
            int limit = Math.min(12, res.modelIds.size());
            for (int i = 0; i < limit; i++) {
                if (i > 0) sb.append(", ");
                sb.append(res.modelIds.get(i));
            }
            if (cb != null) cb.onResult(true, sb.toString());
        });
    }

    public void testBrainConnectionAsync(LlmProviderConfig cfg, boolean isFallback, TextCallback cb) {
        if (orchestrator == null) { if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized")); return; }
        orchestrator.runDiagnosticAsync(() -> {
            String key = DjSecurity.resolveBrainApiKey(cfg, isFallback);
            LlmProviderManager.LlmResult res = llmManager.testConnection(cfg, key);
            if (cb != null) cb.onResult(res.ok, res.ok
                    ? DjI18n.t("Conexión OK (", "Connection OK (") + res.latencyMs + " ms · " + cfg.name + "): " + truncate(res.text, 60)
                    : res.errorMessage);
        });
    }

    public void testBrainReasoningAsync(LlmProviderConfig cfg, boolean isFallback, TextCallback cb) {
        if (orchestrator == null) { if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized")); return; }
        orchestrator.runDiagnosticAsync(() -> {
            String key = DjSecurity.resolveBrainApiKey(cfg, isFallback);
            LlmProviderManager.LlmResult res = llmManager.testReasoning(cfg, key);
            if (cb != null) cb.onResult(res.ok, res.ok
                    ? DjI18n.t("Razonamiento OK (", "Reasoning OK (") + res.latencyMs + " ms): " + truncate(res.text, 100)
                    : res.errorMessage);
        });
    }

    public void testBrainStructuredJsonAsync(LlmProviderConfig cfg, boolean isFallback, TextCallback cb) {
        if (orchestrator == null) { if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized")); return; }
        orchestrator.runDiagnosticAsync(() -> {
            String key = DjSecurity.resolveBrainApiKey(cfg, isFallback);
            LlmProviderManager.LlmResult res = llmManager.testStructuredJson(cfg, key);
            if (!res.ok) {
                if (cb != null) cb.onResult(false, res.errorMessage);
                return;
            }
            DjBrainContract.BrainDecision dec = DjBrainContract.parseAndValidate(res.text, null, false);
            if (cb != null) cb.onResult(dec.valid, dec.valid
                    ? DjI18n.t("JSON estructurado válido (", "Valid structured JSON (") + res.latencyMs + " ms · decision=" + dec.decision + ")"
                    : DjI18n.t("Respuesta recibida pero JSON inválido: ", "Response received but invalid JSON: ") + dec.error);
        });
    }

    // ---- Voice Engine Diagnostics ----

    public void validateApiKeyAsync(TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.runDiagnosticAsync(() -> {
            GeminiTtsClient.ValidationResult res = voiceManager.validateVoiceProvider();
            if (cb != null) cb.onResult(res.valid, res.message);
        });
    }

    public void testVoiceAsync(boolean deepgramOnly, TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.runDiagnosticAsync(() -> {
            boolean english = DjSettings.getLanguage() == DjSettings.Language.EN
                    || (DjSettings.getLanguage() == DjSettings.Language.AUTO && DjI18n.isEnglish());
            String sample = english
                    ? "PatchLab DJ live in the studio. Smooth transition, let the music roll."
                    : "Aquí está tu DJ de PatchLab en cabina. Mezcla suave, deja que corra la música.";
            String language = english ? "en" : "es";
            GeminiTtsClient.TtsResult res = deepgramOnly
                    ? voiceManager.synthesizeDeepgram(sample, language, () -> false)
                    : voiceManager.synthesize(
                            sample, language, DjSettings.getSessionMood(),
                            DjSettings.getEnergyLevel(), false, () -> false);
            String provider = deepgramOnly
                    ? ("Deepgram (" + DjSettings.getDeepgramVoiceForLanguage(language) + ")")
                    : (res.fallbackProvider.isEmpty()
                        ? DjPersonalityEngine.getProfileSummary()
                        : (DjI18n.t("Respaldo ", "Fallback ") + res.fallbackProvider));
            if (!res.ok) {
                DjDiagnostics.recordError(res.errorMessage);
                if (cb != null) cb.onResult(false, res.errorMessage);
                return;
            }
            DjDiagnostics.recordGenerated(res.latencyMs, res.audioBytes.length, sample);
            try {
                float duck = DjSettings.getMusicDuckLevel();
                audioMixer.requestTransientFocusDuckIfUnbound(appContext);
                audioMixer.duckForSpeech(duck, DjSettings.getDuckFadeInMs(), () -> false);
                DjAudioEngine.VoiceEnvelopeListener sidechain = DjSettings.isStudioEffectsEnabled()
                        ? (rms -> audioMixer.updateSidechainFromVocalRms(rms, duck))
                        : null;
                boolean ok = audioEngine.play(
                        res.audioBytes, res.mimeType, DjSettings.getDjVoiceVolume(),
                        DjSettings.getVoiceSpeed(), DjSettings.getVoicePitch(),
                        DjSettings.getInterventionStyle(), () -> false, sidechain,
                        !res.nativeSpeedApplied
                );
                if (ok) DjDiagnostics.recordPlayed();
                if (cb != null) cb.onResult(ok, ok
                        ? DjI18n.t("Voz OK (", "Voice OK (") + res.latencyMs + " ms, " + (res.audioBytes.length / 1024) + " KB · "
                                + provider + ")"
                        : DjI18n.t("Audio recibido pero fallo en AudioTrack", "Audio received but AudioTrack playback failed"));
            } finally {
                audioMixer.restoreAfterSpeech(DjSettings.getDuckFadeOutMs());
                audioMixer.abandonTransientFocusDuck(appContext);
            }
        });
    }

    public void testOfflineDuckingMixAsync(TextCallback cb) {
        if (orchestrator == null) {
            if (cb != null) cb.onResult(false, DjI18n.t("Motor no inicializado", "Engine not initialized"));
            return;
        }
        orchestrator.runDiagnosticAsync(() -> {
            long start = System.currentTimeMillis();
            int tracksBefore = audioMixer.getActiveTrackCount();
            Log.i(TAG, "Starting live ducking mix test (linkedMusicTracks=" + tracksBefore
                    + ", duck=" + DjSettings.getMusicDuckPercent() + "%, fadeIn=" + DjSettings.getDuckFadeInMs()
                    + "ms, fadeOut=" + DjSettings.getDuckFadeOutMs() + "ms)");
            try {
                byte[] wav = DjAudioEngine.generateDiagnosticChimeWav(24000, 1500);
                audioMixer.duckForSpeech(DjSettings.getMusicDuckLevel(), DjSettings.getDuckFadeInMs(), () -> false);
                float minMult = audioMixer.getCurrentMultiplier();
                boolean played = audioEngine.play(wav, "audio/wav", DjSettings.getDjVoiceVolume(),
                        1.0f, 1.0f, DjSettings.getInterventionStyle(), () -> false, null, false);
                audioMixer.restoreAfterSpeech(DjSettings.getDuckFadeOutMs());
                float restoredMult = audioMixer.getCurrentMultiplier();
                long elapsed = System.currentTimeMillis() - start;
                String msg = DjI18n.t("Mezcla OK (", "Mix OK (") + elapsed + " ms) · "
                        + DjI18n.t("Pistas enlazadas: ", "Linked tracks: ") + tracksBefore
                        + " · Ducking: " + Math.round(minMult * 100) + "% → "
                        + DjI18n.t("Restaurado: ", "Restored: ") + Math.round(restoredMult * 100) + "%";
                Log.i(TAG, msg);
                if (cb != null) cb.onResult(played, msg);
            } catch (Throwable t) {
                audioMixer.restoreImmediately();
                String err = DjI18n.t("Error en prueba de mezcla: ", "Mix test error: ") + t.getClass().getSimpleName();
                Log.w(TAG, err);
                if (cb != null) cb.onResult(false, err);
            }
        });
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        String clean = s.replace('\n', ' ').trim();
        return clean.length() <= max ? clean : clean.substring(0, max) + "…";
    }

    private void registerNoisyReceiver(Context ctx) {
        if (noisyReceiver != null || ctx == null) return;
        try {
            BroadcastReceiver r = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent != null ? intent.getAction() : null)) {
                        if (orchestrator != null) orchestrator.cancelSpeechNow();
                    }
                }
            };
            ctx.registerReceiver(r, new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
            noisyReceiver = r;
        } catch (Throwable ignored) {}
    }

    private void unregisterNoisyReceiver() {
        BroadcastReceiver r = noisyReceiver;
        noisyReceiver = null;
        if (r != null && appContext != null) {
            try { appContext.unregisterReceiver(r); } catch (Throwable ignored) {}
        }
    }
}