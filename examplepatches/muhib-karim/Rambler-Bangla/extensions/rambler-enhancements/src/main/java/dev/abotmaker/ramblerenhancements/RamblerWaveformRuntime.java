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

/** Runtime hook backing the Rambler Waveform Animation patch. */
public final class RamblerWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    private static final long SPEECH_STALE_MS = 260L, SETTINGS_CACHE_TTL_MS = 500L, CONTEXT_META_TTL_MS = 2_000L, COMMIT_SWEEP_MS = 280L;

    private static final Object LOCK = new Object(), SETTINGS_CACHE_LOCK = new Object(), CONTEXT_META_LOCK = new Object();
    private static final WeakHashMap<Drawable, Session> SESSIONS = new WeakHashMap<>();
    private static final Map<Class<?>, ReflectionHandles> handlesByDrawableClass = new ConcurrentHashMap<>();
    private static volatile RamblerWaveformSettings.SettingsSnapshot cachedSettings, snapshotOverrideForTesting;
    private static volatile long settingsUpdatedMs = Long.MIN_VALUE, contextMetaUpdatedMs = Long.MIN_VALUE, commitSweepStartMs;
    private static volatile SharedPreferences settingsListenerPrefs;
    private static final SharedPreferences.OnSharedPreferenceChangeListener SETTINGS_LISTENER = (p, k) -> invalidateSettingsCache();
    private static volatile boolean cachedReduceMotion;
    private static volatile int cachedThemeAccent = RamblerWaveformPrimitives.DEFAULT_ACCENT;
    private static volatile Context applicationContext;
    private static volatile WeakReference<View> lastAttachedHostView = new WeakReference<>(null);

    private RamblerWaveformRuntime() {}

    private static void invalidateSettingsCache() { cachedSettings = null; settingsUpdatedMs = Long.MIN_VALUE; }

    public static void seedApplicationContext(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext(); Context resolved = app != null ? app : ctx;
        applicationContext = resolved; invalidateSettingsCache(); RamblerFlagRuntime.seedAndRefreshIfNeeded(resolved);
    }

    static void setSnapshotOverrideForTesting(RamblerWaveformSettings.SettingsSnapshot override) { snapshotOverrideForTesting = override; }

    static void clearForTesting() {
        snapshotOverrideForTesting = null; applicationContext = null; commitSweepStartMs = 0L;
        lastAttachedHostView = new WeakReference<>(null); handlesByDrawableClass.clear();
        synchronized (LOCK) { SESSIONS.clear(); }
        synchronized (SETTINGS_CACHE_LOCK) {
            if (settingsListenerPrefs != null) { try { settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(SETTINGS_LISTENER); } catch (Throwable ignored) {} settingsListenerPrefs = null; }
            invalidateSettingsCache();
        }
        synchronized (CONTEXT_META_LOCK) { contextMetaUpdatedMs = Long.MIN_VALUE; cachedReduceMotion = false; cachedThemeAccent = RamblerWaveformPrimitives.DEFAULT_ACCENT; }
    }

    public static void onVoiceStart() { commitSweepStartMs = 0L; RamblerVoiceOrbRuntime.onVoiceSessionStart(); }
    public static void onVoiceAbort() { commitSweepStartMs = 0L; RamblerVoiceOrbRuntime.onVoiceStop(); }
    public static void onDictationCommitted() { commitSweepStartMs = SystemClock.uptimeMillis(); RamblerVoiceOrbRuntime.onDictationCommitted(); }

    public static void onAttach(View view, Drawable drawable) {
        try {
            if (view != null) { seedApplicationContext(view.getContext()); lastAttachedHostView = new WeakReference<>(view); }
            if (drawable != null) synchronized (LOCK) { getOrCreateSessionLocked(drawable, view); }
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform onAttach", t); }
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        try {
            RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
            if (view != null) { lastAttachedHostView = new WeakReference<>(view); if (applicationContext == null) seedApplicationContext(view.getContext()); }
            if (drawable == null) return;
            long nowMs = SystemClock.uptimeMillis();
            synchronized (LOCK) { Session s = getOrCreateSessionLocked(drawable, view); s.speechLevel = RamblerWaveformPrimitives.clampInt(level, 0, 100); s.lastSpeechMs = nowMs; }
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform onSpeechLevel", t); }
    }

    private static Session getOrCreateSessionLocked(Drawable drawable, View view) {
        Session s = SESSIONS.get(drawable); if (s == null) { s = new Session(); SESSIONS.put(drawable, s); }
        if (view != null && (s.hostView == null || s.hostView.get() != view)) s.hostView = new WeakReference<>(view);
        return s;
    }

    public static boolean maybeDraw(Drawable drawable, Canvas canvas) {
        try {
            if (drawable == null || canvas == null) return false;
            Session session; View hostView; int speechLevel; long lastSpeechMs;
            synchronized (LOCK) {
                session = getOrCreateSessionLocked(drawable, null);
                hostView = session.hostView == null ? null : session.hostView.get();
                speechLevel = session.speechLevel; lastSpeechMs = session.lastSpeechMs;
            }
            Context ctx = hostView != null ? hostView.getContext() : applicationContext;
            if (applicationContext == null && ctx != null) { Context app = ctx.getApplicationContext(); applicationContext = app != null ? app : ctx; }
            long nowMs = SystemClock.uptimeMillis();
            RamblerWaveformSettings.SettingsSnapshot settings = resolveSettingsCached(ctx, nowMs);
            if (settings == null) return false;
            int effLevel = (lastSpeechMs > 0L && (nowMs - lastSpeechMs) <= SPEECH_STALE_MS) ? speechLevel : 0;
            float density = RamblerWaveformPrimitives.densityOrDefault(ctx, 3f);

            if (settings.isGboardDefault()) {
                if (!RamblerLegacyWaveformRuntime.usesLegacyPath() && !(drawable instanceof RamblerLegacyWaveformDrawable)) return false;
                Rect sb = drawable.getBounds(); if (sb == null || sb.width() <= 8 || sb.height() <= 8) return false;
                DrawableState st = readDrawableState(drawable, session, 1f / 60f);
                return session.engine.drawFrame(canvas, sb, density, st.cornerRadiusPx, 0f, 0f, 0f, true, resolveThemeAccentCached(ctx, nowMs),
                        settings, st.processing ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING,
                        1f / 60f, effLevel / 100f, HexDotScopeSimulation.loudnessFromSpeechLevel(effLevel), st.externalOpacity, false, 0f);
            }
            Rect bounds = drawable.getBounds(); if (bounds == null || bounds.width() <= 4 || bounds.height() <= 4) return false;
            long nowNanos = SystemClock.elapsedRealtimeNanos();
            float dt = RamblerWaveformPrimitives.stepDtSeconds(nowNanos, session.lastDrawNanos, 0.06f); session.lastDrawNanos = nowNanos;
            DrawableState state = readDrawableState(drawable, session, dt); if (state.externalOpacity <= 0.002f) return false;
            boolean isDark = ctx == null || RamblerWaveformPrimitives.isDarkMode(ctx), reduceMotion = ctx != null && isReduceMotionCached(ctx, nowMs);
            int accent = resolveThemeAccentCached(ctx, nowMs);
            HexDotScopeSimulation.Stage stage = state.collapsing ? HexDotScopeSimulation.Stage.DONE
                    : (state.processing ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING);
            float widthDp = bounds.width() / Math.max(1f, density), leadDp = 0f, trailDp = 0f, fadeDp = 0f;
            if (!RamblerWaveformSettings.isFullAreaStyle(stage == HexDotScopeSimulation.Stage.PROCESSING ? settings.getProcessingStyle() : settings.getListeningStyle())) {
                computeEdgeInsetsDp(hostView, widthDp, density, session.edgeInsets);
                float scale = settings.isFullBarGlowEnabled() ? 0.55f : 1f;
                leadDp = session.edgeInsets[0] * scale; trailDp = session.edgeInsets[1] * scale;
                fadeDp = settings.isFullBarGlowEnabled() ? (widthDp >= 220f ? 16f : 10f) : (widthDp >= 220f ? 28f : 16f);
            }
            session.exitFadeSweepStartMs = state.exitFade ? (session.prevExitFade ? session.exitFadeSweepStartMs : nowMs) : 0L;
            session.prevExitFade = state.exitFade;
            return session.engine.drawFrame(canvas, bounds, density, state.cornerRadiusPx, leadDp, trailDp, fadeDp, isDark, accent, settings, stage,
                    dt, effLevel / 100f, HexDotScopeSimulation.loudnessFromSpeechLevel(effLevel), state.externalOpacity, reduceMotion,
                    computeCommitSweepProgress(nowMs, session.exitFadeSweepStartMs, reduceMotion));
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in Rambler waveform maybeDraw", t); return false; }
    }

    static RamblerWaveformSettings.SettingsSnapshot resolveSettingsForLegacy(Context ctx) { return resolveSettingsCached(ctx, SystemClock.uptimeMillis()); }

    static View getActiveHostView() {
        View last = lastAttachedHostView.get(); if (last != null && last.getVisibility() == View.VISIBLE && last.isShown()) return last;
        synchronized (LOCK) { for (Session s : SESSIONS.values()) { View c = (s != null && s.hostView != null) ? s.hostView.get() : null; if (c != null && c.getVisibility() == View.VISIBLE && c.isShown()) return c; } }
        return null;
    }

    static boolean isReduceMotionForDrawable(Drawable drawable) {
        View host = null; if (drawable != null) synchronized (LOCK) { Session s = SESSIONS.get(drawable); if (s != null && s.hostView != null) host = s.hostView.get(); }
        Context ctx = host != null ? host.getContext() : applicationContext;
        return ctx != null && isReduceMotionCached(ctx, SystemClock.uptimeMillis());
    }

    private static boolean isFresh(long now, long updated, long ttl) { return updated != Long.MIN_VALUE && now - updated >= 0L && now - updated < ttl; }

    private static RamblerWaveformSettings.SettingsSnapshot resolveSettingsCached(Context ctx, long nowMs) {
        RamblerWaveformSettings.SettingsSnapshot override = snapshotOverrideForTesting; if (override != null) return override;
        RamblerWaveformSettings.SettingsSnapshot snap = cachedSettings; if (snap != null && isFresh(nowMs, settingsUpdatedMs, SETTINGS_CACHE_TTL_MS)) return snap;
        synchronized (SETTINGS_CACHE_LOCK) {
            snap = cachedSettings; if (snap != null && isFresh(nowMs, settingsUpdatedMs, SETTINGS_CACHE_TTL_MS)) return snap;
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(ctx);
            if (prefs != null && settingsListenerPrefs != prefs) {
                if (settingsListenerPrefs != null) try { settingsListenerPrefs.unregisterOnSharedPreferenceChangeListener(SETTINGS_LISTENER); } catch (Throwable ignored) {}
                try { prefs.registerOnSharedPreferenceChangeListener(SETTINGS_LISTENER); } catch (Throwable ignored) {}
                settingsListenerPrefs = prefs;
            }
            cachedSettings = RamblerWaveformSettings.snapshotFromPreferences(prefs); settingsUpdatedMs = nowMs; return cachedSettings;
        }
    }

    private static void computeEdgeInsetsDp(View hostView, float widthDp, float density, float[] out) {
        float def = widthDp >= 220f ? 44f : 12f;
        if (!(hostView instanceof ViewGroup group) || widthDp < 180f || group.getWidth() <= 0) { out[0] = out[1] = def; return; }
        int hw = group.getWidth(); float maxEdge = hw * 0.25f, lead = 0f, trail = 0f;
        for (int i = 0, n = group.getChildCount(); i < n; i++) {
            View ch = group.getChildAt(i); if (ch == null || ch.getVisibility() != View.VISIBLE || ch.getAlpha() <= 0.05f) continue;
            int cw = ch.getWidth(); if (cw <= 0 || cw > maxEdge) continue; float a = ch.getAlpha();
            if (ch.getLeft() <= maxEdge * 0.5f) lead = Math.max(lead, ch.getRight() * a);
            if (hw - ch.getRight() <= maxEdge * 0.5f) trail = Math.max(trail, (hw - ch.getLeft()) * a);
        }
        float inv = 1f / Math.max(1f, density);
        out[0] = lead > 0f ? Math.min(lead * inv, widthDp * 0.22f) : def;
        out[1] = trail > 0f ? Math.min(trail * inv, widthDp * 0.22f) : (widthDp >= 220f ? 16f : def);
    }

    private static DrawableState readDrawableState(Drawable drawable, Session session, float dt) {
        DrawableState st = session.drawableState; st.reset();
        if (drawable instanceof RamblerLegacyWaveformDrawable legacy) { st.processing = legacy.isProcessing(); return st; }
        Class<?> cls = drawable.getClass();
        ReflectionHandles h = handlesByDrawableClass.get(cls);
        if (h == null) { h = ReflectionHandles.forDrawableClass(cls); if (h != null) handlesByDrawableClass.put(cls, h); }
        if (h == null) return st;
        try {
            if (h.cornerRadiusField != null) st.cornerRadiusPx = Math.max(0f, h.cornerRadiusField.getFloat(drawable));
            Object shader = h.stateHolderField != null ? h.stateHolderField.get(drawable) : null;
            if (shader != null) {
                ShaderFields f = h.ensureShaderFields(shader.getClass());
                if (f.processingField != null) st.processing = f.processingField.getBoolean(shader);
                if (f.collapsingField != null) st.collapsing = f.collapsingField.getBoolean(shader);
                if (f.exitFadeField != null) st.exitFade = f.exitFadeField.getBoolean(shader);
                if (f.globalAlphaField != null) {
                    float alpha = f.globalAlphaField.getFloat(shader);
                    if (alpha > 0.002f) { session.seenPositiveAlpha = true; session.zeroAlphaFallbackOpacity = 0f; st.externalOpacity = RamblerWaveformPrimitives.clamp(alpha, 0f, 1f); }
                    else if (st.collapsing || session.seenPositiveAlpha) { session.zeroAlphaFallbackOpacity = 0f; st.externalOpacity = RamblerWaveformPrimitives.clamp(alpha, 0f, 1f); }
                    else { session.zeroAlphaFallbackOpacity = Math.min(1f, session.zeroAlphaFallbackOpacity + Math.max(0.05f, dt * 5f)); st.externalOpacity = session.zeroAlphaFallbackOpacity; }
                }
            }
        } catch (Throwable ignored) {}
        return st;
    }

    private static void refreshContextMetaIfNeeded(Context ctx, long nowMs) {
        if (ctx == null || isFresh(nowMs, contextMetaUpdatedMs, CONTEXT_META_TTL_MS)) return;
        synchronized (CONTEXT_META_LOCK) {
            if (isFresh(nowMs, contextMetaUpdatedMs, CONTEXT_META_TTL_MS)) return;
            cachedReduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx); cachedThemeAccent = RamblerWaveformPrimitives.resolveThemeAccent(ctx); contextMetaUpdatedMs = nowMs;
        }
    }
    private static boolean isReduceMotionCached(Context ctx, long nowMs) { if (ctx == null) return false; refreshContextMetaIfNeeded(ctx, nowMs); return cachedReduceMotion; }
    private static int resolveThemeAccentCached(Context ctx, long nowMs) { if (ctx == null) return RamblerWaveformPrimitives.DEFAULT_ACCENT; refreshContextMetaIfNeeded(ctx, nowMs); return cachedThemeAccent; }

    private static float computeCommitSweepProgress(long nowMs, long exitStartMs, boolean rm) {
        if (rm) return 0f;
        long start = commitSweepStartMs;
        if (start > 0L) { long e = nowMs - start; if (e >= 0L && e < COMMIT_SWEEP_MS) return RamblerWaveformPrimitives.clamp(e / (float) COMMIT_SWEEP_MS, 0f, 1f); if (e >= COMMIT_SWEEP_MS) commitSweepStartMs = 0L; }
        long e = exitStartMs > 0L ? (nowMs - exitStartMs) : -1L;
        return (e >= 0L && e < COMMIT_SWEEP_MS) ? RamblerWaveformPrimitives.clamp(e / (float) COMMIT_SWEEP_MS, 0f, 1f) : 0f;
    }

    private static final class Session {
        final RamblerWaveformEngine engine = new RamblerWaveformEngine();
        final DrawableState drawableState = new DrawableState();
        final float[] edgeInsets = new float[2];
        WeakReference<View> hostView; int speechLevel; long lastSpeechMs, lastDrawNanos, exitFadeSweepStartMs;
        boolean seenPositiveAlpha, prevExitFade; float zeroAlphaFallbackOpacity;
    }

    private static final class DrawableState {
        float cornerRadiusPx, externalOpacity = 1f; boolean processing, collapsing, exitFade;
        void reset() { cornerRadiusPx = 0f; externalOpacity = 1f; processing = collapsing = exitFade = false; }
    }

    private static final class ShaderFields {
        final Class<?> shaderClass; final Field processingField, collapsingField, globalAlphaField, exitFadeField;
        ShaderFields(Class<?> c, Field p, Field cl, Field a, Field e) { shaderClass = c; processingField = p; collapsingField = cl; globalAlphaField = a; exitFadeField = e; }
    }

    private static final class ReflectionHandles {
        final Field stateHolderField, cornerRadiusField;
        private volatile ShaderFields shaderFields;
        private ReflectionHandles(Field s, Field r) { stateHolderField = s; cornerRadiusField = r; }
        static ReflectionHandles forDrawableClass(Class<?> cls) {
            Field sf = findTypedDeclaredField(cls, RamblerDynamicConfig.DRAWABLE_SHADER_FIELD, null);
            Field rf = findTypedDeclaredField(cls, RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD, float.class);
            return (sf == null && rf == null) ? null : new ReflectionHandles(sf, rf);
        }
        ShaderFields ensureShaderFields(Class<?> cls) {
            ShaderFields cur = shaderFields; if (cur != null && cur.shaderClass == cls) return cur;
            synchronized (this) {
                cur = shaderFields; if (cur != null && cur.shaderClass == cls) return cur;
                return shaderFields = new ShaderFields(cls, findTypedDeclaredField(cls, RamblerDynamicConfig.SHADER_PROCESSING_FIELD, boolean.class),
                        findTypedDeclaredField(cls, RamblerDynamicConfig.SHADER_COLLAPSING_FIELD, boolean.class),
                        findTypedDeclaredField(cls, RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD, float.class),
                        findTypedDeclaredField(cls, RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD, boolean.class));
            }
        }
        private static Field findTypedDeclaredField(Class<?> cls, String name, Class<?> expectedType) {
            Field f = RamblerReflect.findField(cls, name);
            return (f != null && f.getDeclaringClass() == cls && (expectedType == null || f.getType() == expectedType)) ? f : null;
        }
    }
}
