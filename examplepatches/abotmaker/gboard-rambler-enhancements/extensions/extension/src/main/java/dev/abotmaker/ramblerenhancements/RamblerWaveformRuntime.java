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
import java.util.WeakHashMap;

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
    static final float INLINE_BUTTON_TOUCH_TRIM_DP = 11.0f;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Drawable, Session> SESSIONS =
            new WeakHashMap<Drawable, Session>();
    private static long commitSignalUptimeMs = 0L;
    private static long commitSignalGeneration = 0L;
    private static long voiceStartGeneration = 0L;
    private static long abortSignalGeneration = 0L;

    private static volatile Context applicationContext;
    private static volatile RamblerWaveformSettings.SettingsSnapshot snapshotOverrideForTesting;
    private static volatile ReflectionHandles cachedHandles;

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
        cachedHandles = null;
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
            if (settings == null || settings.isStock()) {
                return false;
            }

            Rect bounds = drawable.getBounds();
            if (bounds == null || bounds.width() <= 4 || bounds.height() <= 4) {
                return false;
            }

            float density = context != null
                    ? context.getResources().getDisplayMetrics().density
                    : 3.0f;
            DrawableState state = readDrawableState(drawable);

            long nowMs = SystemClock.uptimeMillis();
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
                renderOpacity = commitOpacity(state.externalOpacity);
            }

            session.wasProcessing = state.processing;
            session.wasExitFade = state.exitFade;

            float widthDp = bounds.width() / Math.max(1.0f, density);
            float windowFadeDp = computeVisualEdgeInsetsDp(hostView, widthDp, density, session.edgeInsets);

            drawFrame(session, canvas, bounds, context, density, state.cornerRadiusPx, windowFadeDp,
                    settings, stage, speechLevel, lastSpeechMs, renderOpacity);
            return true;
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform maybeDraw", throwable);
            return false;
        }
    }

    /** Moves the wave on to now and draws it. {@code session.edgeInsets} must be set. */
    private static void drawFrame(
            Session session,
            Canvas canvas,
            Rect bounds,
            Context context,
            float density,
            float cornerRadiusPx,
            float windowFadeDp,
            RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage,
            int speechLevel,
            long lastSpeechMs,
            float opacity) {
        boolean isDark = context == null || isDarkMode(context);
        boolean reduceMotion = context != null && isReduceMotion(context);
        int themeAccent = resolveThemeAccent(context);

        long nowNanos = SystemClock.elapsedRealtimeNanos();
        float dt = session.lastDrawNanos == 0L
                ? 1.0f / 60.0f
                : (nowNanos - session.lastDrawNanos) * 1e-9f;
        if (dt < 0.0f || dt > 0.06f) {
            dt = 1.0f / 60.0f;
        }
        session.lastDrawNanos = nowNanos;

        int effectiveLevel = lastSpeechMs > 0L
                        && SystemClock.uptimeMillis() - lastSpeechMs <= SPEECH_STALE_MS
                ? speechLevel
                : 0;

        session.simulation.configureForBounds(
                bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
        session.simulation.setProcessingMode(settings.getProcessingMode());
        session.simulation.setVoiceResponse(settings.getVoiceResponse());

        if (settings.isAndroidWaveListening() && stage == HexDotScopeSimulation.Stage.RECORDING) {
            session.androidWaveSimulation.advance(
                    dt, effectiveLevel / 100.0f, settings.getVoiceResponse(), reduceMotion);
            session.simulation.primeVisibleForHandoff();
            session.androidWaveRenderer.draw(
                    canvas,
                    bounds,
                    density,
                    cornerRadiusPx,
                    session.edgeInsets[0],
                    session.edgeInsets[1],
                    windowFadeDp,
                    isDark,
                    themeAccent,
                    settings,
                    session.androidWaveSimulation,
                    opacity);
            return;
        }

        session.simulation.advance(
                dt,
                stage,
                true,
                HexDotScopeSimulation.loudnessFromSpeechLevel(effectiveLevel),
                reduceMotion);
        session.renderer.draw(
                canvas,
                bounds,
                density,
                cornerRadiusPx,
                session.edgeInsets[0],
                session.edgeInsets[1],
                windowFadeDp,
                isDark,
                themeAccent,
                settings,
                session.simulation,
                opacity);
    }

    /**
     * The same wave for the offline bar ({@link RamblerTinyAsrBar}), which has no Gboard drawable
     * to draw it on. Lives as long as one stretch of listening.
     */
    static final class BarWave {
        /** How long Gboard fades its bar out once the text is in. */
        static final long EXIT_MS = 166L;
        /** Gboard's corner radius for the row. */
        private static final float CORNER_DP = 22.0f;

        private final Session session = new Session();
        private final Rect bounds = new Rect();
        private volatile int speechLevel;
        private volatile long lastSpeechMs;
        private boolean processing;
        private long committedAtMs;

        void onSpeechLevel(int level) {
            speechLevel = Math.max(0, Math.min(100, level));
            lastSpeechMs = SystemClock.uptimeMillis();
        }

        void setProcessing(boolean value) {
            processing = value;
        }

        void commit() {
            committedAtMs = SystemClock.uptimeMillis();
            session.simulation.triggerCommitPulse();
        }

        HexDotScopeSimulation.Stage stage() {
            return committedAtMs > 0L
                    ? HexDotScopeSimulation.Stage.DONE
                    : processing
                            ? HexDotScopeSimulation.Stage.PROCESSING
                            : HexDotScopeSimulation.Stage.RECORDING;
        }

        /**
         * @param leadKeyDp how far the round button reaches in, from the left
         * @param leadButtonDp the same for the button next to it, or 0 without one
         */
        void draw(Canvas canvas, int width, int height, Context context,
                float leadKeyDp, float leadButtonDp, float trailKeyDp, float trailButtonDp) {
            if (width <= 4 || height <= 4) {
                return;
            }
            float density = context.getResources().getDisplayMetrics().density;
            bounds.set(0, 0, width, height);
            session.edgeInsets[0] = Math.max(leadKeyDp, leadButtonDp);
            session.edgeInsets[1] = Math.max(trailKeyDp, trailButtonDp);
            float fadeDp = trimEdgeInsetsDp(
                    leadKeyDp, trailKeyDp, width / Math.max(1.0f, density), session.edgeInsets);
            float opacity = 1.0f;
            if (committedAtMs > 0L) {
                float left = 1.0f
                        - (SystemClock.uptimeMillis() - committedAtMs) / (float) EXIT_MS;
                opacity = commitOpacity(Math.max(0.0f, left));
            }
            drawFrame(session, canvas, bounds, context, density, CORNER_DP * density, fadeDp,
                    resolveSettings(context), stage(), speechLevel, lastSpeechMs, opacity);
        }
    }

    /**
     * Holds full crisp brightness through the first half of Gboard's 166 ms exitFade so the
     * same-color Commit sweep reads clearly, then eases smoothly to 0 before detach.
     */
    private static float commitOpacity(float exitAlpha) {
        return HexDotScopeSimulation.smoothstep(0.0f, 0.52f, exitAlpha);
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
        return trimEdgeInsetsDp(baseLead, baseTrail, widthDp, outInsets);
    }

    /** Lets the wave run a little under the touch area of the buttons. Returns the fade length. */
    private static float trimEdgeInsetsDp(
            float baseLead, float baseTrail, float widthDp, float[] outInsets) {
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
                        if (handles.shaderGlobalAlphaField != null) {
                            state.externalOpacity = HexDotScopeSimulation.clamp(
                                    handles.shaderGlobalAlphaField.getFloat(shader), 0.0f, 1.0f);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall back to default recording state if reflection fails.
        }
        return state;
    }

    private static ReflectionHandles resolveHandles(Class<?> drawableClass) {
        ReflectionHandles current = cachedHandles;
        if (current != null && current.drawableClass == drawableClass) {
            return current;
        }
        ReflectionHandles next = ReflectionHandles.forDrawableClass(drawableClass);
        cachedHandles = next;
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
