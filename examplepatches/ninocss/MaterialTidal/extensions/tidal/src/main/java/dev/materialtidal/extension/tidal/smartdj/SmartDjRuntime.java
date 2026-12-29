package dev.materialtidal.extension.tidal.smartdj;

import android.content.Context;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.crossfade.CrossfadeTidalBridge;
import dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor.DeckDspState;
import dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor.DspParams;
import dev.materialtidal.extension.tidal.smartdj.SmartDjTransitionPlanner.TransitionPlan;

/**
 * Coordinates active Smart DJ AutoMix transitions across both ExoPlayer decks,
 * mapping each {@code ExoPlayer} wrapper to its underlying {@code DefaultAudioSink}
 * and feeding smooth real-time DSP parameters & optional Stage 2 tempo-sync updates.
 */
@SuppressWarnings("unused")
public final class SmartDjRuntime {

    private static final Object LOCK = new Object();

    private static final WeakHashMap<Object, DeckDspState> SINK_STATES = new WeakHashMap<>();
    private static final WeakHashMap<Object, DspParams> SINK_PARAMS = new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<Object>> PLAYER_TO_SINK = new WeakHashMap<>();

    private static volatile Object currentOutPlayer;
    private static volatile Object currentInPlayer;
    private static volatile Object currentOutSink;
    private static volatile Object currentInSink;
    private static volatile Object cuedInPlayer;
    private static volatile Object lastTempoSyncedPlayer;
    private static volatile float lastAppliedSpeed = 1.0f;

    private static volatile String activeOutTrackId;
    private static volatile String activeInTrackId;
    private static volatile TransitionPlan activePlan;
    private static volatile String lastTransitionSummary = "";

    // Cached Media3 reflection fields (unobfuscated in androidx.media3.*)
    private static volatile Field sinkConfigField;
    private static volatile Field cfgOutputModeField;
    private static volatile Field cfgOutputEncodingField;
    private static volatile Field cfgOutputSampleRateField;
    private static volatile Field cfgOutputPcmFrameSizeField;
    private static volatile boolean sinkFieldsResolved;

    private static volatile Field exoRenderersField;
    private static volatile Field audioSinkField;

    private SmartDjRuntime() {
    }

    public static String getLastTransitionSummary() {
        return lastTransitionSummary != null ? lastTransitionSummary : "";
    }

    public static void onUpcomingTrackCandidate(String nextTrackId) {
        if (!SmartDjConfig.isSmartDjActive() || nextTrackId == null || nextTrackId.trim().isEmpty()) {
            return;
        }
        String cleanNext = nextTrackId.trim();
        activeInTrackId = cleanNext;
        Context ctx = CrossfadeTidalBridge.getAppContext();
        if (ctx == null) {
            return;
        }
        String curTrack = SmartDjTidalBridge.fetchActiveTrackId();
        if (curTrack != null && !curTrack.trim().isEmpty()) {
            activeOutTrackId = curTrack.trim();
            SmartDjTrackPreAnalyzer.requestPreAnalysis(ctx, activeOutTrackId);
        }
        SmartDjTrackPreAnalyzer.requestPreAnalysis(ctx, cleanNext);
    }

    public static long resolveSessionDurationMs(long configuredMs, String nextTrackId) {
        if (!SmartDjConfig.isSmartDjActive()) {
            return configuredMs;
        }
        try {
            Context ctx = CrossfadeTidalBridge.getAppContext();
            String outId = SmartDjTidalBridge.fetchActiveTrackId();
            String inId = (nextTrackId != null && !nextTrackId.trim().isEmpty())
                    ? nextTrackId.trim()
                    : activeInTrackId;
            if (outId != null && !outId.trim().isEmpty()) {
                activeOutTrackId = outId.trim();
            }
            if (inId != null && !inId.isEmpty()) {
                activeInTrackId = inId;
            }
            SmartDjTrackProfile outProf = ctx != null ? SmartDjTrackPreAnalyzer.getCachedProfile(ctx, activeOutTrackId) : null;
            SmartDjTrackProfile inProf = ctx != null ? SmartDjTrackPreAnalyzer.getCachedProfile(ctx, activeInTrackId) : null;

            float liveBass = 0f;
            float liveRms = 0f;
            Object outSink = currentOutSink;
            if (outSink != null) {
                DeckDspState st = getOrCreateState(outSink);
                liveBass = st.liveBassRatio;
                liveRms = st.liveRms;
            }

            int baseSec = configuredMs >= 1000L
                    ? SmartDjConfig.clampDurationSeconds((int) Math.round(configuredMs / 1000.0))
                    : SmartDjConfig.getBaseDurationSeconds();

            TransitionPlan plan = SmartDjTransitionPlanner.buildPlan(
                    outProf,
                    inProf,
                    liveBass,
                    liveRms,
                    SmartDjConfig.getMixStyle(),
                    baseSec,
                    SmartDjConfig.isBassSwapDspEnabled(),
                    SmartDjConfig.isSilenceTrimEnabled(),
                    SmartDjConfig.isBeatKeyEngineEnabled(),
                    SmartDjConfig.isTempoSyncEnabled(),
                    SmartDjConfig.getStemIsolationMode()
            );
            activePlan = plan;
            lastTransitionSummary = plan.debugSummary;
            return plan.effectiveDurationMs;
        } catch (Throwable ignored) {
            return configuredMs;
        }
    }

    public static void onCrossfadeTick(Object outPlayer, Object inPlayer, float progress) {
        if (!SmartDjConfig.isSmartDjActive()) {
            return;
        }
        try {
            boolean newTransition = (outPlayer != currentOutPlayer || inPlayer != currentInPlayer);
            if (newTransition) {
                beginTransition(outPlayer, inPlayer);
            }

            TransitionPlan plan = activePlan;
            if (plan == null) {
                return;
            }

            float t = clamp01(progress);
            updateDeckDspParams(currentOutSink, plan, SmartDjDspProcessor.ROLE_OUTGOING, t);
            updateDeckDspParams(currentInSink, plan, SmartDjDspProcessor.ROLE_INCOMING, t);

            // Stage 2: Smooth pitch-preserving tempo-sync on incoming deck
            if (inPlayer != null && SmartDjConfig.isBeatKeyEngineEnabled() && SmartDjConfig.isTempoSyncEnabled()) {
                float targetSpeed = SmartDjTransitionPlanner.computeIncomingSpeedAt(plan, t);
                if (inPlayer != lastTempoSyncedPlayer || Math.abs(targetSpeed - lastAppliedSpeed) >= 0.003f
                        || (t >= 0.95f && Math.abs(lastAppliedSpeed - 1.0f) >= 0.001f)) {
                    SmartDjTidalBridge.setPlayerSpeed(inPlayer, targetSpeed);
                    lastTempoSyncedPlayer = inPlayer;
                    lastAppliedSpeed = targetSpeed;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onCrossfadeEnded() {
        Object synced = lastTempoSyncedPlayer;
        if (synced != null && Math.abs(lastAppliedSpeed - 1.0f) >= 0.001f) {
            try {
                SmartDjTidalBridge.setPlayerSpeed(synced, 1.0f);
            } catch (Throwable ignored) {
            }
        }
        lastTempoSyncedPlayer = null;
        lastAppliedSpeed = 1.0f;

        Object outSink = currentOutSink;
        Object inSink = currentInSink;
        if (outSink != null) {
            DspParams p = getOrCreateParams(outSink);
            // Allow any active echo tail to drain smoothly on the outgoing deck
            p.bassGain = 1.0f;
            p.midHighGain = 1.0f;
            p.hpfCutoffHz = 20f;
            p.lpfCutoffHz = 20000f;
            p.vocalDuck = 0f;
            p.echoSend = 0f;
            p.bypass = true;
            p.role = SmartDjDspProcessor.ROLE_NONE;
        }
        if (inSink != null) {
            DspParams p = getOrCreateParams(inSink);
            p.resetToBypass();
        }
        currentOutPlayer = null;
        currentInPlayer = null;
        currentOutSink = null;
        currentInSink = null;
        cuedInPlayer = null;
    }

    public static float computeFadeOutGain(float progress, float targetVolume) {
        TransitionPlan plan = activePlan;
        return SmartDjTransitionPlanner.computeOutGain(plan, progress, targetVolume);
    }

    public static float computeFadeInGain(float progress, float targetVolume) {
        TransitionPlan plan = activePlan;
        return SmartDjTransitionPlanner.computeInGain(plan, progress, targetVolume);
    }

    public static void onAudioSinkReset(Object audioSink) {
        if (audioSink == null) {
            return;
        }
        DeckDspState state;
        DspParams params;
        synchronized (LOCK) {
            state = SINK_STATES.get(audioSink);
            params = SINK_PARAMS.get(audioSink);
        }
        if (state != null) {
            state.reset();
        }
        if (params != null && audioSink != currentOutSink && audioSink != currentInSink) {
            params.resetToBypass();
        }
    }

    public static ByteBuffer processAudioSinkOutputBuffer(Object audioSink, ByteBuffer buffer) {
        if (audioSink == null || buffer == null || buffer.remaining() <= 0) {
            return buffer;
        }
        if (!SmartDjConfig.isSmartDjActive()) {
            return buffer;
        }
        try {
            if (!resolveSinkFields(audioSink)) {
                return buffer;
            }
            Object cfg = sinkConfigField.get(audioSink);
            if (cfg == null) {
                return buffer;
            }
            int outputMode = cfgOutputModeField.getInt(cfg);
            if (outputMode != 0) { // Only OUTPUT_MODE_PCM (0)
                return buffer;
            }
            int encoding = cfgOutputEncodingField.getInt(cfg);
            int sampleRate = cfgOutputSampleRateField.getInt(cfg);
            int pcmFrameSize = cfgOutputPcmFrameSizeField.getInt(cfg);
            int bps = (encoding == SmartDjDspProcessor.ENCODING_PCM_16BIT) ? 2
                    : (encoding == SmartDjDspProcessor.ENCODING_PCM_24BIT ? 3 : 4);
            int channels = bps > 0 ? (pcmFrameSize / bps) : 0;
            if (!SmartDjDspProcessor.isSupportedFormat(encoding, channels, sampleRate)) {
                return buffer;
            }

            DeckDspState state = getOrCreateState(audioSink);
            DspParams params = getOrCreateParams(audioSink);
            return SmartDjDspProcessor.processBuffer(state, buffer, encoding, sampleRate, channels, params);
        } catch (Throwable ignored) {
            return buffer;
        }
    }

    private static void beginTransition(Object outPlayer, Object inPlayer) {
        // Reset previous tempo-sync if dangling
        Object prevSynced = lastTempoSyncedPlayer;
        if (prevSynced != null && prevSynced != inPlayer && Math.abs(lastAppliedSpeed - 1.0f) >= 0.001f) {
            SmartDjTidalBridge.setPlayerSpeed(prevSynced, 1.0f);
            lastAppliedSpeed = 1.0f;
            lastTempoSyncedPlayer = null;
        }

        currentOutPlayer = outPlayer;
        currentInPlayer = inPlayer;
        Object outSink = resolveAudioSink(outPlayer);
        Object inSink = resolveAudioSink(inPlayer);
        currentOutSink = outSink;
        currentInSink = inSink;

        if (outSink != null) {
            getOrCreateState(outSink);
        }
        if (inSink != null) {
            getOrCreateState(inSink).reset();
        }

        // Build final plan using latest live telemetry + cached track profiles
        Context ctx = CrossfadeTidalBridge.getAppContext();
        SmartDjTrackProfile outProf = ctx != null ? SmartDjTrackPreAnalyzer.getCachedProfile(ctx, activeOutTrackId) : null;
        SmartDjTrackProfile inProf = ctx != null ? SmartDjTrackPreAnalyzer.getCachedProfile(ctx, activeInTrackId) : null;
        float liveBass = outSink != null ? getOrCreateState(outSink).liveBassRatio : 0f;
        float liveRms = outSink != null ? getOrCreateState(outSink).liveRms : 0f;

        TransitionPlan plan = SmartDjTransitionPlanner.buildPlan(
                outProf,
                inProf,
                liveBass,
                liveRms,
                SmartDjConfig.getMixStyle(),
                SmartDjConfig.getBaseDurationSeconds(),
                SmartDjConfig.isBassSwapDspEnabled(),
                SmartDjConfig.isSilenceTrimEnabled(),
                SmartDjConfig.isBeatKeyEngineEnabled(),
                SmartDjConfig.isTempoSyncEnabled(),
                SmartDjConfig.getStemIsolationMode()
        );
        activePlan = plan;
        lastTransitionSummary = plan.debugSummary;

        // One-time incoming intro cue seek (skip leading silence)
        if (inPlayer != null && inPlayer != cuedInPlayer && plan.incomingIntroCueMs >= 150L) {
            long pos = SmartDjTidalBridge.getPlayerPositionMs(inPlayer);
            if (pos >= 0L && pos < 250L) {
                SmartDjTidalBridge.seekPlayer(inPlayer, plan.incomingIntroCueMs);
            }
            cuedInPlayer = inPlayer;
        }
    }

    private static void updateDeckDspParams(Object sink, TransitionPlan plan, int role, float t) {
        if (sink == null) {
            return;
        }
        DspParams p = getOrCreateParams(sink);
        boolean dspEnabled = SmartDjConfig.isBassSwapDspEnabled();
        boolean vocalEnabled = SmartDjConfig.getStemIsolationMode() != SmartDjConfig.STEM_MODE_OFF;

        if (!dspEnabled && !vocalEnabled) {
            p.resetToBypass();
            return;
        }

        p.role = role;
        p.bypass = false;
        p.bassCrossoverHz = plan.bassCrossoverHz;
        p.echoDelayMs = plan.echoDelayMs;

        if (role == SmartDjDspProcessor.ROLE_OUTGOING) {
            if (dspEnabled) {
                switch (plan.resolvedStyle) {
                    case SmartDjConfig.STYLE_BASS_SWAP:
                        p.bassGain = (float) (1.0 - SmartDjTransitionPlanner.smoothstep(
                                Math.max(0.0, plan.bassSwapCenter - 0.16),
                                Math.min(1.0, plan.bassSwapCenter + 0.08),
                                t
                        ));
                        p.midHighGain = 1.0f;
                        // Subtle high-pass polish toward the tail
                        p.hpfCutoffHz = expSweep(25f, 420f, (float) SmartDjTransitionPlanner.smoothstep(0.55, 1.0, t));
                        p.echoSend = 0f;
                        break;
                    case SmartDjConfig.STYLE_ECHO_OUT:
                        p.bassGain = (float) (1.0 - SmartDjTransitionPlanner.smoothstep(0.05, 0.35, t));
                        p.midHighGain = 1.0f;
                        p.hpfCutoffHz = expSweep(30f, 1600f, (float) SmartDjTransitionPlanner.smoothstep(0.10, 0.65, t));
                        // Open echo send into the cut, then close send so tail decays cleanly
                        if (t < 0.56f) {
                            p.echoSend = plan.echoSendAmount * (float) SmartDjTransitionPlanner.smoothstep(0.10, 0.42, t);
                        } else {
                            p.echoSend = 0f;
                        }
                        break;
                    case SmartDjConfig.STYLE_FILTER_SWEEP:
                    default:
                        p.bassGain = (float) (1.0 - SmartDjTransitionPlanner.smoothstep(0.18, 0.65, t));
                        p.midHighGain = 1.0f;
                        p.hpfCutoffHz = expSweep(25f, 2400f, (float) SmartDjTransitionPlanner.smoothstep(0.08, 0.95, t));
                        p.echoSend = 0f;
                        break;
                }
            } else {
                p.bassGain = 1.0f;
                p.midHighGain = 1.0f;
                p.hpfCutoffHz = 20f;
                p.echoSend = 0f;
            }
            p.lpfCutoffHz = 20000f;
            // Stage 3: Gently duck outgoing vocals in second half so incoming vocal stands clean
            p.vocalDuck = vocalEnabled
                    ? plan.vocalDuckDepth * (float) SmartDjTransitionPlanner.smoothstep(0.35, 0.85, t)
                    : 0f;
        } else {
            if (dspEnabled) {
                switch (plan.resolvedStyle) {
                    case SmartDjConfig.STYLE_BASS_SWAP:
                        p.bassGain = (float) SmartDjTransitionPlanner.smoothstep(
                                Math.max(0.0, plan.bassSwapCenter - 0.06),
                                Math.min(1.0, plan.bassSwapCenter + 0.16),
                                t
                        );
                        p.midHighGain = 1.0f;
                        p.lpfCutoffHz = expSweep(4500f, 19500f, (float) SmartDjTransitionPlanner.smoothstep(0.0, 0.55, t));
                        break;
                    case SmartDjConfig.STYLE_ECHO_OUT:
                        p.bassGain = (float) SmartDjTransitionPlanner.smoothstep(0.18, 0.45, t);
                        p.midHighGain = 1.0f;
                        p.lpfCutoffHz = expSweep(2800f, 19500f, (float) SmartDjTransitionPlanner.smoothstep(0.0, 0.42, t));
                        break;
                    case SmartDjConfig.STYLE_FILTER_SWEEP:
                    default:
                        p.bassGain = (float) SmartDjTransitionPlanner.smoothstep(0.32, 0.78, t);
                        p.midHighGain = 1.0f;
                        p.lpfCutoffHz = expSweep(900f, 19500f, (float) SmartDjTransitionPlanner.smoothstep(0.0, 0.85, t));
                        break;
                }
            } else {
                p.bassGain = 1.0f;
                p.midHighGain = 1.0f;
                p.lpfCutoffHz = 20000f;
            }
            p.hpfCutoffHz = 20f;
            p.echoSend = 0f;
            // Stage 3: Duck incoming vocal band during first half, then open smoothly
            p.vocalDuck = vocalEnabled
                    ? plan.vocalDuckDepth * (float) (1.0 - SmartDjTransitionPlanner.smoothstep(0.48, 0.82, t))
                    : 0f;
        }
    }

    private static float expSweep(float startHz, float endHz, float u) {
        float c = clamp01(u);
        return (float) (startHz * Math.pow(endHz / Math.max(1f, startHz), c));
    }

    private static DeckDspState getOrCreateState(Object sink) {
        synchronized (LOCK) {
            DeckDspState st = SINK_STATES.get(sink);
            if (st == null) {
                st = new DeckDspState();
                SINK_STATES.put(sink, st);
            }
            return st;
        }
    }

    private static DspParams getOrCreateParams(Object sink) {
        synchronized (LOCK) {
            DspParams p = SINK_PARAMS.get(sink);
            if (p == null) {
                p = new DspParams();
                SINK_PARAMS.put(sink, p);
            }
            return p;
        }
    }

    private static Object resolveAudioSink(Object playerWrapper) {
        if (playerWrapper == null) {
            return null;
        }
        synchronized (LOCK) {
            WeakReference<Object> cached = PLAYER_TO_SINK.get(playerWrapper);
            if (cached != null) {
                Object hit = cached.get();
                if (hit != null) {
                    return hit;
                }
            }
        }
        try {
            Object exoImpl = unwrapExoPlayerImpl(playerWrapper);
            if (exoImpl == null) {
                return null;
            }
            Field rf = exoRenderersField;
            if (rf == null || !rf.getDeclaringClass().isAssignableFrom(exoImpl.getClass())) {
                rf = findFieldRecursive(exoImpl.getClass(), "renderers");
                if (rf != null) {
                    rf.setAccessible(true);
                    exoRenderersField = rf;
                }
            }
            if (rf == null) {
                return null;
            }
            Object[] renderers = (Object[]) rf.get(exoImpl);
            if (renderers == null) {
                return null;
            }
            for (Object r : renderers) {
                if (r == null) continue;
                Field sf = audioSinkField;
                if (sf == null || !sf.getDeclaringClass().isAssignableFrom(r.getClass())) {
                    sf = findFieldRecursive(r.getClass(), "audioSink");
                    if (sf != null) {
                        sf.setAccessible(true);
                        audioSinkField = sf;
                    } else {
                        continue;
                    }
                }
                Object sink = sf.get(r);
                if (sink != null && sink.getClass().getName().contains("DefaultAudioSink")) {
                    synchronized (LOCK) {
                        PLAYER_TO_SINK.put(playerWrapper, new WeakReference<>(sink));
                    }
                    return sink;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object unwrapExoPlayerImpl(Object candidate) {
        if (candidate == null) {
            return null;
        }
        if (findFieldRecursive(candidate.getClass(), "renderers") != null) {
            return candidate;
        }
        // Unwrap TIDAL's Lxo6; wrapper (field `a` holds ExoPlayerImpl)
        for (Field f : candidate.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                Object v = f.get(candidate);
                if (v != null && v != candidate && findFieldRecursive(v.getClass(), "renderers") != null) {
                    return v;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Field findFieldRecursive(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static boolean resolveSinkFields(Object audioSink) {
        if (sinkFieldsResolved && sinkConfigField != null) {
            return true;
        }
        try {
            Field cf = findFieldRecursive(audioSink.getClass(), "configuration");
            if (cf == null) {
                return false;
            }
            cf.setAccessible(true);
            Object cfg = cf.get(audioSink);
            if (cfg == null) {
                return false;
            }
            Field fMode = findFieldRecursive(cfg.getClass(), "outputMode");
            Field fEnc = findFieldRecursive(cfg.getClass(), "outputEncoding");
            Field fRate = findFieldRecursive(cfg.getClass(), "outputSampleRate");
            Field fFrame = findFieldRecursive(cfg.getClass(), "outputPcmFrameSize");
            if (fMode == null || fEnc == null || fRate == null || fFrame == null) {
                return false;
            }
            fMode.setAccessible(true);
            fEnc.setAccessible(true);
            fRate.setAccessible(true);
            fFrame.setAccessible(true);
            sinkConfigField = cf;
            cfgOutputModeField = fMode;
            cfgOutputEncodingField = fEnc;
            cfgOutputSampleRateField = fRate;
            cfgOutputPcmFrameSizeField = fFrame;
            sinkFieldsResolved = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v) || v <= 0f) return 0f;
        if (v >= 1f) return 1f;
        return v;
    }
}
