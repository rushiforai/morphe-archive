package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime hook backing the Rambler Waveform Animation patch.
 * Reads obfuscated field names from {@link RamblerDynamicConfig} so the hook works across
 * obfuscated Gboard versions without hardcoded field names.
 */
public final class RamblerWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    private static final long SPEECH_STALE_MS = 260L;
    private static final long COMMIT_SIGNAL_TTL_MS = 650L;
    private static final long COMMIT_FALLBACK_RESET_MS = 500L;
    private static final float INLINE_BUTTON_TOUCH_TRIM_DP = 11.0f;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Drawable, Session> SESSIONS =
            new WeakHashMap<Drawable, Session>();
    private static long commitSignalUptimeMs = 0L;
    private static long commitSignalGeneration = 0L;
    private static long voiceStartGeneration = 0L;
    private static long abortSignalGeneration = 0L;

    private static volatile Context applicationContext;
    private static volatile RamblerWaveformSettings.SettingsSnapshot snapshotOverrideForTesting;
    private static final Map<Class<?>, ReflectionHandles> handlesByDrawableClass =
            new ConcurrentHashMap<>();

    private RamblerWaveformRuntime() {
    }

    public static void seedApplicationContext(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        applicationContext = app != null ? app : context;
        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
    }

    static void setSnapshotOverrideForTesting(
            RamblerWaveformSettings.SettingsSnapshot override) {
        snapshotOverrideForTesting = override;
    }

    static boolean isCommitActiveForTesting(Drawable drawable) {
        if (drawable == null) {
            return false;
        }
        synchronized (LOCK) {
            Session session = SESSIONS.get(drawable);
            return session != null && session.commitActive && session.simulation.isCommitPulseActive();
        }
    }

    static void clearForTesting() {
        snapshotOverrideForTesting = null;
        handlesByDrawableClass.clear();
        synchronized (LOCK) {
            SESSIONS.clear();
            commitSignalUptimeMs = 0L;
            commitSignalGeneration = 0L;
            voiceStartGeneration = 0L;
            abortSignalGeneration = 0L;
        }
    }

    public static void onVoiceStart() {
        try {
            synchronized (LOCK) {
                commitSignalUptimeMs = 0L;
                voiceStartGeneration++;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onVoiceStart", throwable);
        }
    }

    public static void onVoiceAbort() {
        try {
            synchronized (LOCK) {
                commitSignalUptimeMs = 0L;
                abortSignalGeneration++;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onVoiceAbort", throwable);
        }
    }

    public static void onDictationCommitted() {
        try {
            long nowMs = SystemClock.uptimeMillis();
            synchronized (LOCK) {
                commitSignalUptimeMs = nowMs;
                commitSignalGeneration++;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onDictationCommitted", throwable);
        }
    }

    public static void onAttach(View view, Drawable drawable) {
        try {
            if (view != null) {
                seedApplicationContext(view.getContext());
            }
            if (drawable == null) {
                return;
            }
            synchronized (LOCK) {
                Session session = SESSIONS.get(drawable);
                if (session == null) {
                    session = new Session();
                    session.consumedCommitGeneration = commitSignalGeneration;
                    session.consumedVoiceStartGeneration = voiceStartGeneration;
                    session.consumedAbortGeneration = abortSignalGeneration;
                    SESSIONS.put(drawable, session);
                }
                if (view != null) {
                    session.hostView = new WeakReference<View>(view);
                }
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onAttach", throwable);
        }
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        try {
            if (view != null) {
                seedApplicationContext(view.getContext());
            }
            if (drawable == null) {
                return;
            }
            long nowMs = SystemClock.uptimeMillis();
            synchronized (LOCK) {
                Session session = SESSIONS.get(drawable);
                if (session == null) {
                    session = new Session();
                    session.consumedCommitGeneration = commitSignalGeneration;
                    session.consumedVoiceStartGeneration = voiceStartGeneration;
                    session.consumedAbortGeneration = abortSignalGeneration;
                    SESSIONS.put(drawable, session);
                }
                if (view != null) {
                    session.hostView = new WeakReference<View>(view);
                }
                int clamped = Math.max(0, Math.min(100, level));
                session.speechLevel = clamped;
                session.lastSpeechMs = nowMs;
            }
            RamblerLivePreviewOverlay.onSpeechLevel(level);
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onSpeechLevel", throwable);
        }
    }

    public static boolean maybeDraw(Drawable drawable, Canvas canvas) {
        try {
            if (drawable == null || canvas == null) {
                return false;
            }
            Session session;
            View hostView;
            int speechLevel;
            long lastSpeechMs;
            long commitGen;
            long commitMs;
            long startGen;
            long abortGen;
            synchronized (LOCK) {
                session = SESSIONS.get(drawable);
                if (session == null) {
                    session = new Session();
                    session.consumedCommitGeneration = commitSignalGeneration;
                    session.consumedVoiceStartGeneration = voiceStartGeneration;
                    session.consumedAbortGeneration = abortSignalGeneration;
                    SESSIONS.put(drawable, session);
                }
                hostView = session.hostView == null ? null : session.hostView.get();
                speechLevel = session.speechLevel;
                lastSpeechMs = session.lastSpeechMs;
                commitGen = commitSignalGeneration;
                commitMs = commitSignalUptimeMs;
                startGen = voiceStartGeneration;
                abortGen = abortSignalGeneration;
            }

            Context context = hostView != null ? hostView.getContext() : applicationContext;
            if (context != null) {
                seedApplicationContext(context);
            }
            RamblerWaveformSettings.SettingsSnapshot settings = resolveSettings(context);
            if (settings == null) {
                return false;
            }
            if (settings.isGboardDefault()) {
                // API 33+: Gboard draws its own bar, so stay out of the way.
                if (!RamblerLegacyWaveformRuntime.usesLegacyPath()) {
                    return false;
                }
                // Android 10-12: Gboard has no light bar at all, so "Gboard Default" used to show
                // nothing. Draw a stock-style bar instead so the option behaves everywhere.
                Rect stockBounds = drawable.getBounds();
                if (stockBounds == null || stockBounds.width() <= 8 || stockBounds.height() <= 8) {
                    return false;
                }
                float stockDensity = context != null
                        ? context.getResources().getDisplayMetrics().density
                        : 3.0f;
                long stockNow = SystemClock.uptimeMillis();
                int stockLevel = (lastSpeechMs > 0L && (stockNow - lastSpeechMs) <= SPEECH_STALE_MS)
                        ? speechLevel
                        : 0;
                DrawableState stockState = readDrawableState(drawable);
                boolean stockPainted = session.stockBarRenderer.draw(
                        canvas,
                        stockBounds,
                        stockDensity,
                        resolveThemeAccent(context),
                        stockLevel / 100.0f,
                        stockState.externalOpacity,
                        stockState.processing,
                        settings.isStockGradient());
                return stockPainted;
            }

            Rect bounds = drawable.getBounds();
            if (bounds == null || bounds.width() <= 4 || bounds.height() <= 4) {
                return false;
            }

            float density = context != null
                    ? context.getResources().getDisplayMetrics().density
                    : 3.0f;
            boolean isDark = context == null || isDarkMode(context);
            boolean reduceMotion = context != null && isReduceMotion(context);
            int themeAccent = resolveThemeAccent(context);

            DrawableState state = readDrawableState(drawable);

            long nowNanos = SystemClock.elapsedRealtimeNanos();
            float dt;
            if (session.lastDrawNanos == 0L) {
                dt = 1.0f / 60.0f;
            } else {
                dt = (nowNanos - session.lastDrawNanos) * 1e-9f;
                if (dt < 0.0f || dt > 0.06f) {
                    dt = 1.0f / 60.0f;
                }
            }
            session.lastDrawNanos = nowNanos;

            long nowMs = SystemClock.uptimeMillis();
            int effectiveLevel = (lastSpeechMs > 0L && (nowMs - lastSpeechMs) <= SPEECH_STALE_MS)
                    ? speechLevel
                    : 0;
            float loudnessDb = HexDotScopeSimulation.loudnessFromSpeechLevel(effectiveLevel);

            if (startGen != session.consumedVoiceStartGeneration) {
                session.consumedVoiceStartGeneration = startGen;
                session.commitActive = false;
                session.simulation.clearCommitPulse();
            }
            if (abortGen != session.consumedAbortGeneration) {
                session.consumedAbortGeneration = abortGen;
                session.commitActive = false;
                session.simulation.clearCommitPulse();
            }
            if (session.commitActive
                    && !state.processing
                    && !state.collapsing
                    && !state.exitFade
                    && (session.wasExitFade
                            || (nowMs - session.commitStartedMs) > COMMIT_FALLBACK_RESET_MS)) {
                session.commitActive = false;
                session.simulation.clearCommitPulse();
            }
            if (commitGen != session.consumedCommitGeneration
                    && commitMs > 0L
                    && (nowMs - commitMs) <= COMMIT_SIGNAL_TTL_MS) {
                session.consumedCommitGeneration = commitGen;
                session.commitActive = true;
                session.commitStartedMs = nowMs;
                session.simulation.triggerCommitPulse();
            } else if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    && !session.commitActive
                    && session.wasProcessing
                    && !session.wasExitFade
                    && state.processing
                    && state.exitFade
                    && !state.collapsing) {
                // Standalone Waveform patch (without Productivity Tools): Gboard exits
                // PROCESSING via exitFade (fkm.j=true) on commit and via collapsing (fkm.i=true)
                // on listening cancel.
                session.commitActive = true;
                session.commitStartedMs = nowMs;
                session.simulation.triggerCommitPulse();
            }

            HexDotScopeSimulation.Stage stage;
            if (session.commitActive || state.collapsing) {
                stage = HexDotScopeSimulation.Stage.DONE;
            } else if (state.processing) {
                stage = HexDotScopeSimulation.Stage.PROCESSING;
            } else {
                stage = HexDotScopeSimulation.Stage.RECORDING;
            }

            float renderOpacity = state.externalOpacity;
            if (session.commitActive && state.exitFade) {
                // Hold full crisp brightness through the first half of Gboard's 166 ms exitFade
                // so the same-color Commit sweep reads clearly, then ease smoothly to 0 before detach.
                renderOpacity = HexDotScopeSimulation.smoothstep(
                        0.0f, 0.52f, state.externalOpacity);
            }

            session.wasProcessing = state.processing;
            session.wasExitFade = state.exitFade;

            float widthDp = bounds.width() / Math.max(1.0f, density);
            float windowFadeDp = computeVisualEdgeInsetsDp(hostView, widthDp, density, session.edgeInsets);

            if (settings.isAndroidWaveListening()
                    && stage == HexDotScopeSimulation.Stage.RECORDING) {
                session.androidWaveSimulation.advance(
                        dt, effectiveLevel / 100.0f, settings.getVoiceResponse(), reduceMotion);
                session.simulation.configureForBounds(
                        bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
                session.simulation.setProcessingMode(settings.getProcessingMode());
                session.simulation.setVoiceResponse(settings.getVoiceResponse());
                session.simulation.primeVisibleForHandoff();

                boolean painted = session.androidWaveRenderer.draw(
                        canvas,
                        bounds,
                        density,
                        state.cornerRadiusPx,
                        session.edgeInsets[0],
                        session.edgeInsets[1],
                        windowFadeDp,
                        isDark,
                        themeAccent,
                        settings,
                        session.androidWaveSimulation,
                        renderOpacity);
                return painted;
            }

            session.simulation.configureForBounds(
                    bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
            session.simulation.setProcessingMode(settings.getProcessingMode());
            session.simulation.setVoiceResponse(settings.getVoiceResponse());
            session.simulation.advance(dt, stage, true, loudnessDb, reduceMotion);

            boolean painted = session.renderer.draw(
                    canvas,
                    bounds,
                    density,
                    state.cornerRadiusPx,
                    session.edgeInsets[0],
                    session.edgeInsets[1],
                    windowFadeDp,
                    isDark,
                    themeAccent,
                    settings,
                    session.simulation,
                    renderOpacity);
            return painted;
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform maybeDraw", throwable);
            return false;
        }
    }

    static RamblerWaveformSettings.SettingsSnapshot resolveSettingsForLegacy(Context context) {
        return resolveSettings(context);
    }

    private static RamblerWaveformSettings.SettingsSnapshot resolveSettings(Context context) {
        RamblerWaveformSettings.SettingsSnapshot override = snapshotOverrideForTesting;
        if (override != null) {
            return override;
        }
        return RamblerWaveformSettings.snapshot(context);
    }

    static float computeVisualEdgeInsetsDp(
            View hostView, float widthDp, float density, float[] outInsets) {
        computeEdgeInsetsDp(hostView, widthDp, density, outInsets);
        float baseLead = outInsets[0];
        float baseTrail = outInsets[1];
        RamblerCloseButton.reserveWaveformSpace(hostView, density, outInsets);
        RamblerPauseButton.reserveWaveformSpace(hostView, density, outInsets);
        boolean trimmed = false;
        if (outInsets[0] > baseLead + 1.0f) {
            outInsets[0] = Math.max(baseLead, outInsets[0] - INLINE_BUTTON_TOUCH_TRIM_DP);
            trimmed = true;
        }
        if (outInsets[1] > baseTrail + 1.0f) {
            outInsets[1] = Math.max(baseTrail, outInsets[1] - INLINE_BUTTON_TOUCH_TRIM_DP);
            trimmed = true;
        }
        return widthDp >= 220.0f ? (trimmed ? 18.0f : 28.0f) : (trimmed ? 14.0f : 16.0f);
    }

    private static void computeEdgeInsetsDp(
            View hostView, float widthDp, float density, float[] outInsets) {
        float defaultLead = widthDp >= 220.0f ? 44.0f : 12.0f;
        float defaultTrail = widthDp >= 220.0f ? 44.0f : 12.0f;
        if (!(hostView instanceof ViewGroup group) || widthDp < 180.0f) {
            outInsets[0] = defaultLead;
            outInsets[1] = defaultTrail;
            return;
        }
        int hostWidth = group.getWidth();
        if (hostWidth <= 0) {
            outInsets[0] = defaultLead;
            outInsets[1] = defaultTrail;
            return;
        }
        float maxEdgePx = hostWidth * 0.25f;
        float measuredLeadPx = 0.0f;
        float measuredTrailPx = 0.0f;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null
                    || child.getVisibility() != View.VISIBLE
                    || child instanceof RamblerCloseButton
                    || child instanceof RamblerPauseButton) {
                continue;
            }
            float childAlpha = child.getAlpha();
            if (childAlpha <= 0.05f) {
                continue;
            }
            int cw = child.getWidth();
            if (cw <= 0 || cw > maxEdgePx) {
                continue;
            }
            int left = child.getLeft();
            int right = child.getRight();
            if (left <= maxEdgePx * 0.5f) {
                measuredLeadPx = Math.max(measuredLeadPx, right * childAlpha);
            }
            if (hostWidth - right <= maxEdgePx * 0.5f) {
                measuredTrailPx = Math.max(measuredTrailPx, (hostWidth - left) * childAlpha);
            }
        }
        float invDensity = 1.0f / Math.max(1.0f, density);
        outInsets[0] = measuredLeadPx > 0.0f
                ? Math.min(measuredLeadPx * invDensity, widthDp * 0.22f)
                : defaultLead;
        outInsets[1] = measuredTrailPx > 0.0f
                ? Math.min(measuredTrailPx * invDensity, widthDp * 0.22f)
                : (widthDp >= 220.0f ? 16.0f : defaultTrail);
    }

    private static DrawableState readDrawableState(Drawable drawable) {
        DrawableState state = new DrawableState();
        if (drawable instanceof RamblerLegacyWaveformDrawable) {
            // Android 12 and below: no Gboard shader exists; the legacy host carries the stage.
            state.processing = ((RamblerLegacyWaveformDrawable) drawable).isProcessing();
            return state;
        }
        ReflectionHandles handles = resolveHandles(drawable.getClass());
        if (handles == null) {
            return state;
        }
        try {
            if (handles.cornerRadiusField != null) {
                state.cornerRadiusPx = Math.max(0.0f, handles.cornerRadiusField.getFloat(drawable));
            }
            if (handles.stateHolderField != null) {
                Object shader = handles.stateHolderField.get(drawable);
                if (shader != null) {
                    handles.ensureShaderFields(shader.getClass());
                    if (handles.shaderProcessingField != null) {
                        state.processing = handles.shaderProcessingField.getBoolean(shader);
                    }
                    if (handles.shaderCollapsingField != null) {
                        state.collapsing = handles.shaderCollapsingField.getBoolean(shader);
                    }
                    if (handles.shaderExitFadeField != null
                            && handles.shaderExitFadeField.getBoolean(shader)) {
                        state.exitFade = true;
                    }
                    // Gboard animates its own fade through globalAlpha. A Gboard build whose
                    // shader fields do not line up can report ~0 here for a whole session; the
                    // patcher then suppresses Gboard's bar for a frame we drew nothing in, which
                    // leaves the light bar completely blank. Treat a near-zero read as "no
                    // external fade" so the Hex animation stays visible; a genuine fade still
                    // wins because it decays from 1 and only the last invisible frames are hit.
                    if (handles.shaderGlobalAlphaField != null) {
                        float alpha = handles.shaderGlobalAlphaField.getFloat(shader);
                        state.externalOpacity = alpha > 0.002f
                                ? HexDotScopeSimulation.clamp(alpha, 0.0f, 1.0f)
                                : 1.0f;
                    }
                    if (handles.shaderCollapsingField == null
                            || !handles.shaderCollapsingField.getBoolean(shader)) {
                        // Still recording or processing: never carry a stale fade.
                        if (state.externalOpacity <= 0.002f) {
                            state.externalOpacity = 1.0f;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall back to default recording state if reflection fails.
        }
        return state;
    }

    /**
     * Resolves the reflection handles for one drawable class.
     *
     * <p>Gboard can touch more than one light-bar drawable instance (e.g. tracking and final
     * views). A single shared cache slot used to be overwritten by whichever class resolved
     * last, which could leave the other class with null handles and silently kill the Hex
     * animation. The cache is now keyed by class and never poisoned by a failed lookup.</p>
     */
    private static ReflectionHandles resolveHandles(Class<?> drawableClass) {
        ReflectionHandles current = handlesByDrawableClass.get(drawableClass);
        if (current != null) {
            return current;
        }
        ReflectionHandles next = ReflectionHandles.forDrawableClass(drawableClass);
        if (next != null) {
            handlesByDrawableClass.put(drawableClass, next);
        }
        return next;
    }

    private static boolean isDarkMode(Context context) {
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static boolean isReduceMotion(Context context) {
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int resolveThemeAccent(Context context) {
        if (context == null) {
            return Color.parseColor("#4285F4");
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
                // Fall back to theme attribute lookup.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return out.data;
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return Color.parseColor("#4285F4");
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            RamblerLog.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static final class Session {
        final HexDotScopeSimulation simulation = new HexDotScopeSimulation();
        final HexDotScopeRenderer renderer = new HexDotScopeRenderer();
        final HexAndroidWaveSimulation androidWaveSimulation = new HexAndroidWaveSimulation();
        final HexAndroidWaveRenderer androidWaveRenderer = new HexAndroidWaveRenderer();
        final GboardDefaultBarRenderer stockBarRenderer = new GboardDefaultBarRenderer();
        final float[] edgeInsets = new float[2];
        WeakReference<View> hostView;
        int speechLevel;
        long lastSpeechMs;
        long lastDrawNanos;
        boolean wasProcessing;
        boolean wasExitFade;
        boolean commitActive;
        long commitStartedMs;
        long consumedCommitGeneration;
        long consumedVoiceStartGeneration;
        long consumedAbortGeneration;
    }

    private static final class DrawableState {
        float cornerRadiusPx = 0.0f;
        boolean processing = false;
        boolean collapsing = false;
        boolean exitFade = false;
        float externalOpacity = 1.0f;
    }

    private static final class ReflectionHandles {
        final Class<?> drawableClass;
        final Field stateHolderField;
        final Field cornerRadiusField;
        volatile Class<?> shaderClass;
        volatile Field shaderProcessingField;
        volatile Field shaderCollapsingField;
        volatile Field shaderExitFadeField;
        volatile Field shaderGlobalAlphaField;

        private ReflectionHandles(
                Class<?> drawableClass, Field stateHolderField, Field cornerRadiusField) {
            this.drawableClass = drawableClass;
            this.stateHolderField = stateHolderField;
            this.cornerRadiusField = cornerRadiusField;
        }

        static ReflectionHandles forDrawableClass(Class<?> cls) {
            Field shaderField = findField(cls, RamblerDynamicConfig.DRAWABLE_SHADER_FIELD, null);
            Field radiusField = findField(
                    cls, RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD, float.class);
            if (shaderField == null && radiusField == null) {
                return null;
            }
            return new ReflectionHandles(cls, shaderField, radiusField);
        }

        void ensureShaderFields(Class<?> cls) {
            if (shaderClass == cls) {
                return;
            }
            shaderProcessingField = findField(
                    cls, RamblerDynamicConfig.SHADER_PROCESSING_FIELD, boolean.class);
            shaderCollapsingField = findField(
                    cls, RamblerDynamicConfig.SHADER_COLLAPSING_FIELD, boolean.class);
            shaderExitFadeField = findField(
                    cls, RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD, boolean.class);
            shaderGlobalAlphaField = findField(
                    cls, RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD, float.class);
            shaderClass = cls;
        }

        private static Field findField(Class<?> cls, String name, Class<?> expectedType) {
            if (name == null || name.isEmpty()) {
                return null;
            }
            try {
                Field f = cls.getDeclaredField(name);
                if (expectedType != null && f.getType() != expectedType) {
                    return null;
                }
                f.setAccessible(true);
                return f;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
