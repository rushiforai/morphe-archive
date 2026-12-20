package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Hosts the Hex waveform below API 33 where Gboard skips its AGSL RuntimeShader light bar. */
public final class RamblerLegacyWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    static final int FIRST_NATIVE_LIGHT_BAR_SDK = 33;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Installed> INSTALLED = new WeakHashMap<>();
    private static final Map<Class<?>, Field> VIEW_FIELDS = new ConcurrentHashMap<>();
    private static volatile int sdkOverrideForTesting;
    private static volatile boolean loggedInstall;

    private RamblerLegacyWaveformRuntime() {}

    static void setSdkOverrideForTesting(int sdk) { sdkOverrideForTesting = sdk; }

    static void clearForTesting() {
        sdkOverrideForTesting = 0; loggedInstall = false;
        synchronized (LOCK) { INSTALLED.clear(); }
        VIEW_FIELDS.clear();
    }

    static boolean usesLegacyPath() {
        int sdk = sdkOverrideForTesting > 0 ? sdkOverrideForTesting : Build.VERSION.SDK_INT;
        return sdk < FIRST_NATIVE_LIGHT_BAR_SDK;
    }

    public static void onSessionStart() {
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        if (!usesLegacyPath()) return;
        synchronized (LOCK) {
            INSTALLED.entrySet().removeIf(entry -> {
                Installed inst = entry.getValue();
                if (inst == null) return true;
                inst.drawable.resetSessionStopped();
                return !inst.attached;
            });
        }
    }

    public static void onListeningLevel(Object controller, int level) { RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level); if (usesLegacyPath()) onListeningLevelLegacy(hostView(controller), level); }
    public static void onProcessing(Object controller) { RamblerVoiceOrbRuntime.onVoiceProcessing(); if (usesLegacyPath()) onProcessingLegacy(hostView(controller)); }
    public static void onStop(Object controller) { RamblerVoiceOrbRuntime.onVoiceStop(); if (usesLegacyPath()) onStopLegacy(hostView(controller)); }

    static View hostView(Object controller) {
        if (controller == null) return null;
        try {
            Class<?> cls = controller.getClass();
            Field field = VIEW_FIELDS.get(cls);
            if (field == null) {
                Field f = RamblerReflect.findField(cls, RamblerDynamicConfig.LEGACY_CONTROLLER_VIEW_FIELD);
                if (f == null || !View.class.isAssignableFrom(f.getType())) return null;
                VIEW_FIELDS.put(cls, f);
                field = f;
            }
            return (View) field.get(controller);
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read Rambler light-bar host view", t); return null; }
    }

    public static void onListeningLevel(View view, int level) { RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level); onListeningLevelLegacy(view, level); }
    public static void onProcessing(View view) { RamblerVoiceOrbRuntime.onVoiceProcessing(); onProcessingLegacy(view); }
    public static void onStop(View view) { RamblerVoiceOrbRuntime.onVoiceStop(); onStopLegacy(view); }

    private static void onListeningLevelLegacy(View view, int level) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) return;
            RamblerLegacyWaveformDrawable d = ensureInstalled(view);
            if (d == null) return;
            d.setProcessing(false);
            RamblerWaveformRuntime.onSpeechLevel(level, d, view);
            d.notifySpeechLevel();
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in legacy waveform onListeningLevel", t); }
    }

    private static void onProcessingLegacy(View view) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) return;
            RamblerLegacyWaveformDrawable d = ensureInstalled(view);
            if (d != null) d.setProcessing(true);
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in legacy waveform onProcessing", t); }
    }

    private static void onStopLegacy(View view) {
        try {
            if (!usesLegacyPath()) return;
            if (view != null) uninstall(view, true); else stopAllTracked();
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed in legacy waveform onStop", t); }
    }

    private static boolean isViewSessionStopped(View view) {
        synchronized (LOCK) { Installed cur = INSTALLED.get(view); return cur != null && cur.drawable.isSessionStopped(); }
    }

    private static void stopAllTracked() {
        synchronized (LOCK) {
            for (Map.Entry<View, Installed> e : INSTALLED.entrySet()) {
                View tv = e.getKey(); Installed cur = e.getValue();
                if (cur == null) continue;
                cur.drawable.markSessionStopped();
                if (cur.attached && tv != null && tv.getBackground() == cur.background) tv.setBackground(cur.previous);
                cur.detach();
            }
        }
    }

    private static RamblerLegacyWaveformDrawable ensureInstalled(View view) {
        Context ctx = view.getContext();
        if (RamblerWaveformRuntime.resolveSettingsForLegacy(ctx) == null) { uninstall(view, false); return null; }
        synchronized (LOCK) {
            Installed cur = INSTALLED.get(view);
            if (cur != null && cur.drawable.isSessionStopped()) return null;
            Drawable bg = view.getBackground();
            if (cur != null && cur.attached && bg == cur.background) { if (!cur.drawable.isActive()) cur.drawable.start(); return cur.drawable; }
            if (ctx != null) RamblerWaveformRuntime.seedApplicationContext(ctx);
            RamblerLegacyWaveformDrawable drawable = cur != null ? cur.drawable : new RamblerLegacyWaveformDrawable();
            Drawable installed = drawable;
            if (bg != null) {
                LayerDrawable layers = new LayerDrawable(new Drawable[]{bg, drawable});
                layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
                installed = layers;
            }
            view.setBackground(installed);
            INSTALLED.put(view, new Installed(drawable, installed, bg, true));
            RamblerWaveformRuntime.onAttach(view, drawable);
            drawable.start();
            if (!loggedInstall) {
                loggedInstall = true;
                Log.i(TAG, "Android API " + Build.VERSION.SDK_INT + ": Gboard has no Rambler light bar below API "
                        + FIRST_NATIVE_LIGHT_BAR_SDK + "; Rambler Enhancements is hosting it");
            }
            return drawable;
        }
    }

    private static void uninstall(View view, boolean markStopped) {
        synchronized (LOCK) {
            Installed cur = INSTALLED.get(view);
            if (cur == null) {
                if (markStopped) {
                    RamblerLegacyWaveformDrawable stopped = new RamblerLegacyWaveformDrawable();
                    stopped.markSessionStopped();
                    INSTALLED.put(view, new Installed(stopped, null, null, false));
                }
                return;
            }
            if (markStopped) cur.drawable.markSessionStopped(); else cur.drawable.stop();
            if (cur.attached && view.getBackground() == cur.background) view.setBackground(cur.previous);
            if (markStopped) cur.detach(); else INSTALLED.remove(view);
        }
    }

    static Drawable installedDrawableForTesting(View view) {
        synchronized (LOCK) { Installed cur = INSTALLED.get(view); return (cur == null || !cur.attached) ? null : cur.drawable; }
    }

    private static final class Installed {
        final RamblerLegacyWaveformDrawable drawable; Drawable background, previous; boolean attached;
        Installed(RamblerLegacyWaveformDrawable d, Drawable b, Drawable p, boolean a) { drawable = d; background = b; previous = p; attached = a; }
        void detach() { background = previous = null; attached = false; }
    }
}
