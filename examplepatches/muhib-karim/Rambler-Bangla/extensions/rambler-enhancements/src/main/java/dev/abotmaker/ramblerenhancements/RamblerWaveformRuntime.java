package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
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
    private static final long SETTINGS_CACHE_TTL_MS = 500L;
    private static final long COMMIT_SWEEP_DURATION_MS = 280L;
    private static final int DEFAULT_THEME_ACCENT = 0xFF4285F4;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Drawable, Session> SESSIONS =
            new WeakHashMap<Drawable, Session>();

    private static final Object SETTINGS_CACHE_LOCK = new Object();
    private static volatile RamblerWaveformSettings.SettingsSnapshot cachedSettings;
    private static volatile long settingsUpdatedMs = Long.MIN_VALUE;
    private static volatile SharedPreferences settingsListenerPrefs;
    private static final SharedPreferences.OnSharedPreferenceChangeListener SETTINGS_LISTENER =
            (prefs, key) -> invalidateSettingsCache();

    private static volatile Context applicationContext;
    private static volatile RamblerWaveformSettings.SettingsSnapshot snapshotOverrideForTesting;
    private static volatile long commitSweepStartMs = 0L;
    private static final Map<Class<?>, ReflectionHandles> handlesByDrawableClass =
            new ConcurrentHashMap<>();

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
        // RamblerWaveformSettings.write* calls seedApplicationContext; invalidate the frame cache
        // so user tuning/style changes take effect immediately on the next drawn frame.
        invalidateSettingsCache();
        RamblerFlagRuntime.seedAndRefreshIfNeeded(resolved);
    }

    static void setSnapshotOverrideForTesting(
            RamblerWaveformSettings.SettingsSnapshot override) {
        snapshotOverrideForTesting = override;
    }

    static void clearForTesting() {
        snapshotOverrideForTesting = null;
        applicationContext = null;
        commitSweepStartMs = 0L;
        handlesByDrawableClass.clear();
        synchronized (LOCK) {
            SESSIONS.clear();
        }
        synchronized (SETTINGS_CACHE_LOCK) {
            if (settingsListenerPrefs != null) {
                try {
                    settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(
                            SETTINGS_LISTENER);
                } catch (Throwable ignored) {
                }
                settingsListenerPrefs = null;
            }
            cachedSettings = null;
            settingsUpdatedMs = Long.MIN_VALUE;
        }
        synchronized (CONTEXT_META_LOCK) {
            contextMetaUpdatedMs = Long.MIN_VALUE;
            cachedReduceMotion = false;
            cachedThemeAccent = DEFAULT_THEME_ACCENT;
        }
    }

    /** Clears any active commit sweep when a new dictation session starts. */
    public static void onVoiceStart() {
        commitSweepStartMs = 0L;
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
    }

    /** Clears any active commit sweep when a dictation session aborts or errors. */
    public static void onVoiceAbort() {
        commitSweepStartMs = 0L;
        RamblerVoiceOrbRuntime.onVoiceStop();
    }

    /** Triggers a smooth 280 ms incandescent commit sweep across the active waveform bar. */
    public static void onDictationCommitted() {
        commitSweepStartMs = SystemClock.uptimeMillis();
        RamblerVoiceOrbRuntime.onDictationCommitted();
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
                    SESSIONS.put(drawable, session);
                }
                if (view != null && (session.hostView == null || session.hostView.get() != view)) {
                    session.hostView = new WeakReference<View>(view);
                }
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform onAttach", throwable);
        }
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        try {
            RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
            if (view != null && applicationContext == null) {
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
                    SESSIONS.put(drawable, session);
                }
                if (view != null && (session.hostView == null || session.hostView.get() != view)) {
                    session.hostView = new WeakReference<View>(view);
                }
                session.speechLevel = Math.max(0, Math.min(100, level));
                session.lastSpeechMs = nowMs;
            }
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
            synchronized (LOCK) {
                session = SESSIONS.get(drawable);
                if (session == null) {
                    session = new Session();
                    SESSIONS.put(drawable, session);
                }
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
                int stockLevel = (lastSpeechMs > 0L && (nowMs - lastSpeechMs) <= SPEECH_STALE_MS)
                        ? speechLevel
                        : 0;
                DrawableState stockState = readDrawableState(drawable, session, 1.0f / 60.0f);
                return session.engine.drawFrame(
                        canvas,
                        stockBounds,
                        stockDensity,
                        stockState.cornerRadiusPx,
                        0.0f,
                        0.0f,
                        0.0f,
                        true,
                        resolveThemeAccentCached(context, nowMs),
                        settings,
                        stockState.processing
                                ? HexDotScopeSimulation.Stage.PROCESSING
                                : HexDotScopeSimulation.Stage.RECORDING,
                        1.0f / 60.0f,
                        stockLevel / 100.0f,
                        HexDotScopeSimulation.loudnessFromSpeechLevel(stockLevel),
                        stockState.externalOpacity,
                        false,
                        0.0f);
            }

            Rect bounds = drawable.getBounds();
            if (bounds == null || bounds.width() <= 4 || bounds.height() <= 4) {
                return false;
            }

            float density = context != null
                    ? context.getResources().getDisplayMetrics().density
                    : 3.0f;
            boolean isDark = context == null || isDarkMode(context);
            boolean reduceMotion = context != null && isReduceMotionCached(context, nowMs);
            int themeAccent = resolveThemeAccentCached(context, nowMs);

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

            DrawableState state = readDrawableState(drawable, session, dt);
            if (state.externalOpacity <= 0.002f) {
                return false;
            }

            int effectiveLevel = (lastSpeechMs > 0L && (nowMs - lastSpeechMs) <= SPEECH_STALE_MS)
                    ? speechLevel
                    : 0;
            float loudnessDb = HexDotScopeSimulation.loudnessFromSpeechLevel(effectiveLevel);

            HexDotScopeSimulation.Stage stage;
            if (state.collapsing) {
                stage = HexDotScopeSimulation.Stage.DONE;
            } else if (state.processing) {
                stage = HexDotScopeSimulation.Stage.PROCESSING;
            } else {
                stage = HexDotScopeSimulation.Stage.RECORDING;
            }

            float widthDp = bounds.width() / Math.max(1.0f, density);
            computeEdgeInsetsDp(hostView, widthDp, density, session.edgeInsets);
            float windowFadeDp = widthDp >= 220.0f ? 28.0f : 16.0f;

            if (state.exitFade && !session.prevExitFade) {
                session.exitFadeSweepStartMs = nowMs;
            } else if (!state.exitFade) {
                session.exitFadeSweepStartMs = 0L;
            }
            session.prevExitFade = state.exitFade;

            float sweepProgress = computeCommitSweepProgress(
                    nowMs, session.exitFadeSweepStartMs, reduceMotion);
            return session.engine.drawFrame(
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
                    stage,
                    dt,
                    effectiveLevel / 100.0f,
                    loudnessDb,
                    state.externalOpacity,
                    reduceMotion,
                    sweepProgress);
        } catch (Throwable throwable) {
            logWarningSafely("Failed in Rambler waveform maybeDraw", throwable);
            return false;
        }
    }

    static RamblerWaveformSettings.SettingsSnapshot resolveSettingsForLegacy(Context context) {
        return resolveSettingsCached(context, SystemClock.uptimeMillis());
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

    private static RamblerWaveformSettings.SettingsSnapshot resolveSettingsCached(
            Context context, long nowMs) {
        RamblerWaveformSettings.SettingsSnapshot override = snapshotOverrideForTesting;
        if (override != null) {
            return override;
        }
        RamblerWaveformSettings.SettingsSnapshot snap = cachedSettings;
        long updated = settingsUpdatedMs;
        if (snap != null && updated != Long.MIN_VALUE) {
            long age = nowMs - updated;
            if (age >= 0L && age < SETTINGS_CACHE_TTL_MS) {
                return snap;
            }
        }
        synchronized (SETTINGS_CACHE_LOCK) {
            RamblerWaveformSettings.SettingsSnapshot lockedSnap = cachedSettings;
            long lockedUpdated = settingsUpdatedMs;
            if (lockedSnap != null && lockedUpdated != Long.MIN_VALUE) {
                long lockedAge = nowMs - lockedUpdated;
                if (lockedAge >= 0L && lockedAge < SETTINGS_CACHE_TTL_MS) {
                    return lockedSnap;
                }
            }
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(context);
            if (prefs != null && settingsListenerPrefs != prefs) {
                if (settingsListenerPrefs != null) {
                    try {
                        settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(
                                SETTINGS_LISTENER);
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    prefs.registerOnSharedPreferenceChangeListener(SETTINGS_LISTENER);
                } catch (Throwable ignored) {
                }
                settingsListenerPrefs = prefs;
            }
            RamblerWaveformSettings.SettingsSnapshot fresh =
                    RamblerWaveformSettings.snapshotFromPreferences(prefs);
            cachedSettings = fresh;
            settingsUpdatedMs = nowMs;
            return fresh;
        }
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
            if (child == null || child.getVisibility() != View.VISIBLE) {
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

    private static DrawableState readDrawableState(Drawable drawable, Session session, float dt) {
        DrawableState state = session.drawableState;
        state.reset();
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
                    ShaderFields fields = handles.ensureShaderFields(shader.getClass());
                    if (fields.processingField != null) {
                        state.processing = fields.processingField.getBoolean(shader);
                    }
                    if (fields.collapsingField != null) {
                        state.collapsing = fields.collapsingField.getBoolean(shader);
                    }
                    if (fields.exitFadeField != null) {
                        state.exitFade = fields.exitFadeField.getBoolean(shader);
                    }
                    // Gboard animates its own fade through globalAlpha. Avoid snapping
                    // alpha <= 0.002f straight to 1.0f on frame 1 (which caused a 1-frame
                    // full-bright flash on fade-in); instead ramp gently only if this session
                    // has never seen a positive alpha and is not collapsing, so both normal
                    // fade-in/out and broken-shader Gboard builds transition smoothly.
                    if (fields.globalAlphaField != null) {
                        float alpha = fields.globalAlphaField.getFloat(shader);
                        if (alpha > 0.002f) {
                            session.seenPositiveAlpha = true;
                            session.zeroAlphaFallbackOpacity = 0.0f;
                            state.externalOpacity = HexDotScopeSimulation.clamp(alpha, 0.0f, 1.0f);
                        } else if (state.collapsing || session.seenPositiveAlpha) {
                            session.zeroAlphaFallbackOpacity = 0.0f;
                            state.externalOpacity = HexDotScopeSimulation.clamp(alpha, 0.0f, 1.0f);
                        } else {
                            float step = Math.max(0.05f, dt * 5.0f);
                            session.zeroAlphaFallbackOpacity = Math.min(
                                    1.0f, session.zeroAlphaFallbackOpacity + step);
                            state.externalOpacity = session.zeroAlphaFallbackOpacity;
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

    private static final long CONTEXT_META_TTL_MS = 2_000L;
    private static final Object CONTEXT_META_LOCK = new Object();
    private static volatile long contextMetaUpdatedMs = Long.MIN_VALUE;
    private static volatile boolean cachedReduceMotion;
    private static volatile int cachedThemeAccent = DEFAULT_THEME_ACCENT;

    private static void refreshContextMetaIfNeeded(Context context, long nowMs) {
        if (context == null) {
            return;
        }
        long age = nowMs - contextMetaUpdatedMs;
        if (contextMetaUpdatedMs != Long.MIN_VALUE && age >= 0L && age < CONTEXT_META_TTL_MS) {
            return;
        }
        synchronized (CONTEXT_META_LOCK) {
            long lockedAge = nowMs - contextMetaUpdatedMs;
            if (contextMetaUpdatedMs != Long.MIN_VALUE && lockedAge >= 0L && lockedAge < CONTEXT_META_TTL_MS) {
                return;
            }
            cachedReduceMotion = isReduceMotion(context);
            cachedThemeAccent = resolveThemeAccent(context);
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
            return DEFAULT_THEME_ACCENT;
        }
        refreshContextMetaIfNeeded(context, nowMs);
        return cachedThemeAccent;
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
            return DEFAULT_THEME_ACCENT;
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
        return DEFAULT_THEME_ACCENT;
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static float computeCommitSweepProgress(
            long nowMs, long sessionExitFadeStartMs, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.0f;
        }
        long startMs = commitSweepStartMs;
        if (startMs > 0L) {
            long elapsed = nowMs - startMs;
            if (elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS) {
                return HexDotScopeSimulation.clamp(elapsed / (float) COMMIT_SWEEP_DURATION_MS, 0.0f, 1.0f);
            }
            if (elapsed >= COMMIT_SWEEP_DURATION_MS) {
                commitSweepStartMs = 0L;
            }
        }
        if (sessionExitFadeStartMs > 0L) {
            long elapsed = nowMs - sessionExitFadeStartMs;
            if (elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS) {
                return HexDotScopeSimulation.clamp(elapsed / (float) COMMIT_SWEEP_DURATION_MS, 0.0f, 1.0f);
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
        long lastSpeechMs;
        long lastDrawNanos;
        boolean seenPositiveAlpha;
        float zeroAlphaFallbackOpacity;
        boolean prevExitFade;
        long exitFadeSweepStartMs;
    }

    private static final class DrawableState {
        float cornerRadiusPx = 0.0f;
        boolean processing = false;
        boolean collapsing = false;
        float externalOpacity = 1.0f;
        boolean exitFade = false;

        void reset() {
            cornerRadiusPx = 0.0f;
            processing = false;
            collapsing = false;
            externalOpacity = 1.0f;
            exitFade = false;
        }
    }

    private static final class ShaderFields {
        final Class<?> shaderClass;
        final Field processingField;
        final Field collapsingField;
        final Field globalAlphaField;
        final Field exitFadeField;

        ShaderFields(
                Class<?> shaderClass,
                Field processingField,
                Field collapsingField,
                Field globalAlphaField,
                Field exitFadeField) {
            this.shaderClass = shaderClass;
            this.processingField = processingField;
            this.collapsingField = collapsingField;
            this.globalAlphaField = globalAlphaField;
            this.exitFadeField = exitFadeField;
        }
    }

    private static final class ReflectionHandles {
        final Class<?> drawableClass;
        final Field stateHolderField;
        final Field cornerRadiusField;
        private volatile ShaderFields shaderFields;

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
                ShaderFields next = new ShaderFields(
                        cls,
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
