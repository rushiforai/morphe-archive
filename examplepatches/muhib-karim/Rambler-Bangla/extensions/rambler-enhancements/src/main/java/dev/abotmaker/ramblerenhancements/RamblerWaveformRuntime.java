package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime hook backing the Rambler Waveform Animation patch. Reads obfuscated field names from
 * {@link RamblerDynamicConfig} so the hook works across Gboard versions without hardcoded names.
 */
public final class RamblerWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    private static final long SPEECH_STALE_MS = 260L;
    private static final long SETTINGS_CACHE_TTL_MS = 500L;
    private static final long CONTEXT_META_TTL_MS = 2_000L;
    private static final long COMMIT_SWEEP_DURATION_MS = 280L;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Drawable, Session> SESSIONS = new WeakHashMap<>();

    private static final Object SETTINGS_CACHE_LOCK = new Object();
    private static volatile RamblerWaveformSettings.SettingsSnapshot cachedSettings;
    private static volatile long settingsUpdatedMs = Long.MIN_VALUE;
    private static volatile SharedPreferences settingsListenerPrefs;
    private static final SharedPreferences.OnSharedPreferenceChangeListener SETTINGS_LISTENER =
            (prefs, key) -> invalidateSettingsCache();

    private static final Object CONTEXT_META_LOCK = new Object();
    private static volatile long contextMetaUpdatedMs = Long.MIN_VALUE;
    private static volatile boolean cachedReduceMotion;
    private static volatile int cachedThemeAccent = RamblerWaveformPrimitives.DEFAULT_ACCENT;

    private static volatile Context applicationContext;
    private static volatile RamblerWaveformSettings.SettingsSnapshot snapshotOverrideForTesting;
    private static volatile long commitSweepStartMs;
    private static volatile WeakReference<View> lastAttachedHostView = new WeakReference<>(null);
    private static final Map<Class<?>, ReflectionHandles> handlesByDrawableClass = new ConcurrentHashMap<>();

    private RamblerWaveformRuntime() {
    }

    private static void invalidateSettingsCache() {
        cachedSettings = null;
        settingsUpdatedMs = Long.MIN_VALUE;
    }

    public static void seedApplicationContext(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        Context resolved = app != null ? app : context;
        applicationContext = resolved;
        invalidateSettingsCache();
        RamblerFlagRuntime.seedAndRefreshIfNeeded(resolved);
    }

    static void setSnapshotOverrideForTesting(RamblerWaveformSettings.SettingsSnapshot override) {
        snapshotOverrideForTesting = override;
    }

    static void clearForTesting() {
        snapshotOverrideForTesting = null;
        applicationContext = null;
        commitSweepStartMs = 0L;
        lastAttachedHostView = new WeakReference<>(null);
        handlesByDrawableClass.clear();
        synchronized (LOCK) {
            SESSIONS.clear();
        }
        synchronized (SETTINGS_CACHE_LOCK) {
            if (settingsListenerPrefs != null) {
                try {
                    settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(SETTINGS_LISTENER);
                } catch (Throwable ignored) {
                }
                settingsListenerPrefs = null;
            }
            invalidateSettingsCache();
        }
        synchronized (CONTEXT_META_LOCK) {
            contextMetaUpdatedMs = Long.MIN_VALUE;
            cachedReduceMotion = false;
            cachedThemeAccent = RamblerWaveformPrimitives.DEFAULT_ACCENT;
        }
    }

    public static void onVoiceStart() {
        commitSweepStartMs = 0L;
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
    }

    public static void onVoiceAbort() {
        commitSweepStartMs = 0L;
        RamblerVoiceOrbRuntime.onVoiceStop();
    }

    public static void onDictationCommitted() {
        commitSweepStartMs = SystemClock.uptimeMillis();
        RamblerVoiceOrbRuntime.onDictationCommitted();
    }

    public static void onAttach(View view, Drawable drawable) {
        try {
            if (view != null) {
                seedApplicationContext(view.getContext());
                lastAttachedHostView = new WeakReference<>(view);
            }
            if (drawable != null) {
                synchronized (LOCK) {
                    getOrCreateSessionLocked(drawable, view);
                }
            }
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform onAttach", throwable);
        }
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        try {
            RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
            if (view != null) {
                lastAttachedHostView = new WeakReference<>(view);
                if (applicationContext == null) {
                    seedApplicationContext(view.getContext());
                }
            }
            if (drawable == null) {
                return;
            }
            long nowMs = SystemClock.uptimeMillis();
            synchronized (LOCK) {
                Session session = getOrCreateSessionLocked(drawable, view);
                session.speechLevel = RamblerWaveformPrimitives.clampInt(level, 0, 100);
                session.lastSpeechMs = nowMs;
            }
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform onSpeechLevel", throwable);
        }
    }

    private static Session getOrCreateSessionLocked(Drawable drawable, View view) {
        Session session = SESSIONS.get(drawable);
        if (session == null) {
            session = new Session();
            SESSIONS.put(drawable, session);
        }
        if (view != null && (session.hostView == null || session.hostView.get() != view)) {
            session.hostView = new WeakReference<>(view);
        }
        return session;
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
            synchronized (LOCK) {
                session = getOrCreateSessionLocked(drawable, null);
                hostView = session.hostView == null ? null : session.hostView.get();
                speechLevel = session.speechLevel;
                lastSpeechMs = session.lastSpeechMs;
            }

            Context context = hostView != null ? hostView.getContext() : applicationContext;
            if (applicationContext == null && context != null) {
                Context app = context.getApplicationContext();
                applicationContext = app != null ? app : context;
            }
            long nowMs = SystemClock.uptimeMillis();
            RamblerWaveformSettings.SettingsSnapshot settings = resolveSettingsCached(context, nowMs);
            if (settings == null) {
                return false;
            }
            int effectiveLevel = (lastSpeechMs > 0L && (nowMs - lastSpeechMs) <= SPEECH_STALE_MS) ? speechLevel : 0;
            float density = RamblerWaveformPrimitives.densityOrDefault(context, 3.0f);

            if (settings.isGboardDefault()) {
                if (!RamblerLegacyWaveformRuntime.usesLegacyPath()
                        && !(drawable instanceof RamblerLegacyWaveformDrawable)) {
                    return false;
                }
                Rect stockBounds = drawable.getBounds();
                if (stockBounds == null || stockBounds.width() <= 8 || stockBounds.height() <= 8) {
                    return false;
                }
                DrawableState stockState = readDrawableState(drawable, session, 1.0f / 60.0f);
                return session.engine.drawFrame(canvas, stockBounds, density, stockState.cornerRadiusPx,
                        0.0f, 0.0f, 0.0f, true, resolveThemeAccentCached(context, nowMs), settings,
                        stockState.processing ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING,
                        1.0f / 60.0f, effectiveLevel / 100.0f,
                        HexDotScopeSimulation.loudnessFromSpeechLevel(effectiveLevel),
                        stockState.externalOpacity, false, 0.0f);
            }

            Rect bounds = drawable.getBounds();
            if (bounds == null || bounds.width() <= 4 || bounds.height() <= 4) {
                return false;
            }
            long nowNanos = SystemClock.elapsedRealtimeNanos();
            float dt = session.lastDrawNanos == 0L ? (1.0f / 60.0f) : ((nowNanos - session.lastDrawNanos) * 1e-9f);
            if (dt < 0.0f || dt > 0.06f) {
                dt = 1.0f / 60.0f;
            }
            session.lastDrawNanos = nowNanos;

            DrawableState state = readDrawableState(drawable, session, dt);
            if (state.externalOpacity <= 0.002f) {
                return false;
            }
            boolean isDark = context == null || RamblerWaveformPrimitives.isDarkMode(context);
            boolean reduceMotion = context != null && isReduceMotionCached(context, nowMs);
            int themeAccent = resolveThemeAccentCached(context, nowMs);
            HexDotScopeSimulation.Stage stage = state.collapsing ? HexDotScopeSimulation.Stage.DONE
                    : (state.processing ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING);

            float widthDp = bounds.width() / Math.max(1.0f, density);
            String activeStyle = stage == HexDotScopeSimulation.Stage.PROCESSING
                    ? settings.getProcessingStyle() : settings.getListeningStyle();
            boolean isFullArea = RamblerWaveformSettings.isFullAreaStyle(activeStyle);
            float leadDp = 0.0f;
            float trailDp = 0.0f;
            float fadeDp = 0.0f;
            if (!isFullArea) {
                computeEdgeInsetsDp(hostView, widthDp, density, session.edgeInsets);
                if (settings.isFullBarGlowEnabled()) {
                    leadDp = session.edgeInsets[0] * 0.55f;
                    trailDp = session.edgeInsets[1] * 0.55f;
                    fadeDp = widthDp >= 220.0f ? 16.0f : 10.0f;
                } else {
                    leadDp = session.edgeInsets[0];
                    trailDp = session.edgeInsets[1];
                    fadeDp = widthDp >= 220.0f ? 28.0f : 16.0f;
                }
            }

            if (state.exitFade && !session.prevExitFade) {
                session.exitFadeSweepStartMs = nowMs;
            } else if (!state.exitFade) {
                session.exitFadeSweepStartMs = 0L;
            }
            session.prevExitFade = state.exitFade;

            return session.engine.drawFrame(canvas, bounds, density, state.cornerRadiusPx,
                    leadDp, trailDp, fadeDp,
                    isDark, themeAccent, settings, stage, dt, effectiveLevel / 100.0f,
                    HexDotScopeSimulation.loudnessFromSpeechLevel(effectiveLevel),
                    state.externalOpacity, reduceMotion,
                    computeCommitSweepProgress(nowMs, session.exitFadeSweepStartMs, reduceMotion));
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform maybeDraw", throwable);
            return false;
        }
    }

    static RamblerWaveformSettings.SettingsSnapshot resolveSettingsForLegacy(Context context) {
        return resolveSettingsCached(context, SystemClock.uptimeMillis());
    }

    static View getActiveHostView() {
        View last = lastAttachedHostView.get();
        if (last != null && last.getVisibility() == View.VISIBLE && last.isShown()) {
            return last;
        }
        synchronized (LOCK) {
            for (Session session : SESSIONS.values()) {
                if (session != null && session.hostView != null) {
                    View candidate = session.hostView.get();
                    if (candidate != null && candidate.getVisibility() == View.VISIBLE && candidate.isShown()) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    static boolean isReduceMotionForDrawable(Drawable drawable) {
        View hostView = null;
        if (drawable != null) {
            synchronized (LOCK) {
                Session session = SESSIONS.get(drawable);
                if (session != null && session.hostView != null) {
                    hostView = session.hostView.get();
                }
            }
        }
        Context context = hostView != null ? hostView.getContext() : applicationContext;
        return context != null && isReduceMotionCached(context, SystemClock.uptimeMillis());
    }

    private static boolean isCacheFresh(long nowMs, long updatedMs, long ttlMs) {
        if (updatedMs == Long.MIN_VALUE) {
            return false;
        }
        long age = nowMs - updatedMs;
        return age >= 0L && age < ttlMs;
    }

    private static RamblerWaveformSettings.SettingsSnapshot resolveSettingsCached(Context context, long nowMs) {
        RamblerWaveformSettings.SettingsSnapshot override = snapshotOverrideForTesting;
        if (override != null) {
            return override;
        }
        RamblerWaveformSettings.SettingsSnapshot snap = cachedSettings;
        if (snap != null && isCacheFresh(nowMs, settingsUpdatedMs, SETTINGS_CACHE_TTL_MS)) {
            return snap;
        }
        synchronized (SETTINGS_CACHE_LOCK) {
            snap = cachedSettings;
            if (snap != null && isCacheFresh(nowMs, settingsUpdatedMs, SETTINGS_CACHE_TTL_MS)) {
                return snap;
            }
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(context);
            if (prefs != null && settingsListenerPrefs != prefs) {
                if (settingsListenerPrefs != null) {
                    try { settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(SETTINGS_LISTENER); } catch (Throwable ignored) {}
                }
                try { prefs.registerOnSharedPreferenceChangeListener(SETTINGS_LISTENER); } catch (Throwable ignored) {}
                settingsListenerPrefs = prefs;
            }
            RamblerWaveformSettings.SettingsSnapshot fresh = RamblerWaveformSettings.snapshotFromPreferences(prefs);
            cachedSettings = fresh;
            settingsUpdatedMs = nowMs;
            return fresh;
        }
    }

    private static void computeEdgeInsetsDp(View hostView, float widthDp, float density, float[] outInsets) {
        float defaultInset = widthDp >= 220.0f ? 44.0f : 12.0f;
        if (!(hostView instanceof ViewGroup group) || widthDp < 180.0f || group.getWidth() <= 0) {
            outInsets[0] = outInsets[1] = defaultInset;
            return;
        }
        int hostWidth = group.getWidth();
        float maxEdgePx = hostWidth * 0.25f, measuredLeadPx = 0.0f, measuredTrailPx = 0.0f;
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0.05f) {
                continue;
            }
            int cw = child.getWidth();
            if (cw <= 0 || cw > maxEdgePx) {
                continue;
            }
            float childAlpha = child.getAlpha();
            if (child.getLeft() <= maxEdgePx * 0.5f) {
                measuredLeadPx = Math.max(measuredLeadPx, child.getRight() * childAlpha);
            }
            if (hostWidth - child.getRight() <= maxEdgePx * 0.5f) {
                measuredTrailPx = Math.max(measuredTrailPx, (hostWidth - child.getLeft()) * childAlpha);
            }
        }
        float invDensity = 1.0f / Math.max(1.0f, density);
        outInsets[0] = measuredLeadPx > 0.0f ? Math.min(measuredLeadPx * invDensity, widthDp * 0.22f) : defaultInset;
        outInsets[1] = measuredTrailPx > 0.0f ? Math.min(measuredTrailPx * invDensity, widthDp * 0.22f)
                : (widthDp >= 220.0f ? 16.0f : defaultInset);
    }

    private static DrawableState readDrawableState(Drawable drawable, Session session, float dt) {
        DrawableState state = session.drawableState;
        state.reset();
        if (drawable instanceof RamblerLegacyWaveformDrawable legacy) {
            state.processing = legacy.isProcessing();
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
                    ShaderFields fields = handles.ensureShaderFields(shader.getClass());
                    if (fields.processingField != null) state.processing = fields.processingField.getBoolean(shader);
                    if (fields.collapsingField != null) state.collapsing = fields.collapsingField.getBoolean(shader);
                    if (fields.exitFadeField != null) state.exitFade = fields.exitFadeField.getBoolean(shader);
                    if (fields.globalAlphaField != null) {
                        float alpha = fields.globalAlphaField.getFloat(shader);
                        if (alpha > 0.002f) {
                            session.seenPositiveAlpha = true;
                            session.zeroAlphaFallbackOpacity = 0.0f;
                            state.externalOpacity = RamblerWaveformPrimitives.clamp(alpha, 0.0f, 1.0f);
                        } else if (state.collapsing || session.seenPositiveAlpha) {
                            session.zeroAlphaFallbackOpacity = 0.0f;
                            state.externalOpacity = RamblerWaveformPrimitives.clamp(alpha, 0.0f, 1.0f);
                        } else {
                            session.zeroAlphaFallbackOpacity = Math.min(1.0f, session.zeroAlphaFallbackOpacity + Math.max(0.05f, dt * 5.0f));
                            state.externalOpacity = session.zeroAlphaFallbackOpacity;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return state;
    }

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

    private static void refreshContextMetaIfNeeded(Context context, long nowMs) {
        if (context == null || isCacheFresh(nowMs, contextMetaUpdatedMs, CONTEXT_META_TTL_MS)) {
            return;
        }
        synchronized (CONTEXT_META_LOCK) {
            if (isCacheFresh(nowMs, contextMetaUpdatedMs, CONTEXT_META_TTL_MS)) {
                return;
            }
            cachedReduceMotion = RamblerWaveformPrimitives.isReduceMotion(context);
            cachedThemeAccent = RamblerWaveformPrimitives.resolveThemeAccent(context);
            contextMetaUpdatedMs = nowMs;
        }
    }

    private static boolean isReduceMotionCached(Context context, long nowMs) {
        if (context == null) {
            return false;
        }
        refreshContextMetaIfNeeded(context, nowMs);
        return cachedReduceMotion;
    }

    private static int resolveThemeAccentCached(Context context, long nowMs) {
        if (context == null) {
            return RamblerWaveformPrimitives.DEFAULT_ACCENT;
        }
        refreshContextMetaIfNeeded(context, nowMs);
        return cachedThemeAccent;
    }

    private static float computeCommitSweepProgress(long nowMs, long sessionExitFadeStartMs, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.0f;
        }
        long startMs = commitSweepStartMs;
        if (startMs > 0L) {
            long elapsed = nowMs - startMs;
            if (elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS) {
                return RamblerWaveformPrimitives.clamp(elapsed / (float) COMMIT_SWEEP_DURATION_MS, 0.0f, 1.0f);
            }
            if (elapsed >= COMMIT_SWEEP_DURATION_MS) {
                commitSweepStartMs = 0L;
            }
        }
        if (sessionExitFadeStartMs > 0L) {
            long elapsed = nowMs - sessionExitFadeStartMs;
            if (elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS) {
                return RamblerWaveformPrimitives.clamp(elapsed / (float) COMMIT_SWEEP_DURATION_MS, 0.0f, 1.0f);
            }
        }
        return 0.0f;
    }

    private static final class Session {
        final RamblerWaveformEngine engine = new RamblerWaveformEngine();
        final DrawableState drawableState = new DrawableState();
        final float[] edgeInsets = new float[2];
        WeakReference<View> hostView;
        int speechLevel;
        long lastSpeechMs, lastDrawNanos, exitFadeSweepStartMs;
        boolean seenPositiveAlpha, prevExitFade;
        float zeroAlphaFallbackOpacity;
    }

    private static final class DrawableState {
        float cornerRadiusPx, externalOpacity = 1.0f;
        boolean processing, collapsing, exitFade;

        void reset() {
            cornerRadiusPx = 0.0f;
            externalOpacity = 1.0f;
            processing = collapsing = exitFade = false;
        }
    }

    private static final class ShaderFields {
        final Class<?> shaderClass;
        final Field processingField, collapsingField, globalAlphaField, exitFadeField;

        ShaderFields(Class<?> cls, Field proc, Field coll, Field alpha, Field exit) {
            this.shaderClass = cls; this.processingField = proc; this.collapsingField = coll;
            this.globalAlphaField = alpha; this.exitFadeField = exit;
        }
    }

    private static final class ReflectionHandles {
        final Field stateHolderField, cornerRadiusField;
        private volatile ShaderFields shaderFields;

        private ReflectionHandles(Field stateHolderField, Field cornerRadiusField) {
            this.stateHolderField = stateHolderField;
            this.cornerRadiusField = cornerRadiusField;
        }

        static ReflectionHandles forDrawableClass(Class<?> cls) {
            Field shaderField = findField(cls, RamblerDynamicConfig.DRAWABLE_SHADER_FIELD, null);
            Field radiusField = findField(cls, RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD, float.class);
            return (shaderField == null && radiusField == null) ? null : new ReflectionHandles(shaderField, radiusField);
        }

        ShaderFields ensureShaderFields(Class<?> cls) {
            ShaderFields current = shaderFields;
            if (current != null && current.shaderClass == cls) {
                return current;
            }
            synchronized (this) {
                current = shaderFields;
                if (current != null && current.shaderClass == cls) {
                    return current;
                }
                ShaderFields next = new ShaderFields(cls,
                        findField(cls, RamblerDynamicConfig.SHADER_PROCESSING_FIELD, boolean.class),
                        findField(cls, RamblerDynamicConfig.SHADER_COLLAPSING_FIELD, boolean.class),
                        findField(cls, RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD, float.class),
                        findField(cls, RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD, boolean.class));
                shaderFields = next;
                return next;
            }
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
