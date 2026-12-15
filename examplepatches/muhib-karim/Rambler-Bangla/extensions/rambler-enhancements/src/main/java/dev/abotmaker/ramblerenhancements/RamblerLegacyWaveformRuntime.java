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

/**
 * Hosts the Hex waveform below API 33 where Gboard skips its AGSL RuntimeShader light bar.
 * On API 33+ every entry point returns immediately after notifying the voice orb.
 */
public final class RamblerLegacyWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    static final int FIRST_NATIVE_LIGHT_BAR_SDK = 33;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Installed> INSTALLED = new WeakHashMap<>();
    private static final Map<Class<?>, Field> VIEW_FIELDS = new ConcurrentHashMap<>();

    private static volatile int sdkOverrideForTesting = 0;
    private static volatile boolean loggedInstall = false;

    private RamblerLegacyWaveformRuntime() {}

    static void setSdkOverrideForTesting(int sdk) { sdkOverrideForTesting = sdk; }

    static void clearForTesting() {
        sdkOverrideForTesting = 0;
        loggedInstall = false;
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

    public static void onListeningLevel(Object controller, int level) {
        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
        if (usesLegacyPath()) onListeningLevelLegacy(hostView(controller), level);
    }

    public static void onProcessing(Object controller) {
        RamblerVoiceOrbRuntime.onVoiceProcessing();
        if (usesLegacyPath()) onProcessingLegacy(hostView(controller));
    }

    public static void onStop(Object controller) {
        RamblerVoiceOrbRuntime.onVoiceStop();
        if (usesLegacyPath()) onStopLegacy(hostView(controller));
    }

    static View hostView(Object controller) {
        if (controller == null) return null;
        try {
            Class<?> cls = controller.getClass();
            Field field = VIEW_FIELDS.get(cls);
            if (field == null) {
                String name = RamblerDynamicConfig.LEGACY_CONTROLLER_VIEW_FIELD;
                for (Class<?> c = cls; c != null && field == null; c = c.getSuperclass()) {
                    try {
                        Field candidate = c.getDeclaredField(name);
                        if (View.class.isAssignableFrom(candidate.getType())) {
                            candidate.setAccessible(true);
                            field = candidate;
                        }
                    } catch (NoSuchFieldException ignored) {
                        // Walk superclass chain to AbstractRamblerUiController.
                    }
                }
                if (field == null) return null;
                VIEW_FIELDS.put(cls, field);
            }
            return (View) field.get(controller);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to read Rambler light-bar host view", throwable);
            return null;
        }
    }

    public static void onListeningLevel(View view, int level) {
        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
        onListeningLevelLegacy(view, level);
    }

    private static void onListeningLevelLegacy(View view, int level) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) return;
            RamblerLegacyWaveformDrawable drawable = ensureInstalled(view);
            if (drawable == null) return;
            drawable.setProcessing(false);
            RamblerWaveformRuntime.onSpeechLevel(level, drawable, view);
            drawable.notifySpeechLevel();
        } catch (Throwable throwable) {
            logWarningSafely("Failed in legacy waveform onListeningLevel", throwable);
        }
    }

    public static void onProcessing(View view) {
        RamblerVoiceOrbRuntime.onVoiceProcessing();
        onProcessingLegacy(view);
    }

    private static void onProcessingLegacy(View view) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) return;
            RamblerLegacyWaveformDrawable drawable = ensureInstalled(view);
            if (drawable != null) drawable.setProcessing(true);
        } catch (Throwable throwable) {
            logWarningSafely("Failed in legacy waveform onProcessing", throwable);
        }
    }

    public static void onStop(View view) {
        RamblerVoiceOrbRuntime.onVoiceStop();
        onStopLegacy(view);
    }

    private static void onStopLegacy(View view) {
        try {
            if (!usesLegacyPath()) return;
            if (view != null) uninstall(view, true);
            else stopAllTracked();
        } catch (Throwable throwable) {
            logWarningSafely("Failed in legacy waveform onStop", throwable);
        }
    }

    private static boolean isViewSessionStopped(View view) {
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            return current != null && current.drawable.isSessionStopped();
        }
    }

    private static void stopAllTracked() {
        synchronized (LOCK) {
            for (Map.Entry<View, Installed> entry : INSTALLED.entrySet()) {
                View trackedView = entry.getKey();
                Installed current = entry.getValue();
                if (current == null) continue;
                current.drawable.markSessionStopped();
                if (current.attached && trackedView != null
                        && trackedView.getBackground() == current.background) {
                    trackedView.setBackground(current.previous);
                }
                current.detach();
            }
        }
    }

    private static RamblerLegacyWaveformDrawable ensureInstalled(View view) {
        Context context = view.getContext();
        if (RamblerWaveformRuntime.resolveSettingsForLegacy(context) == null) {
            uninstall(view, false);
            return null;
        }
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            if (current != null && current.drawable.isSessionStopped()) return null;
            Drawable background = view.getBackground();
            if (current != null && current.attached && background == current.background) {
                if (!current.drawable.isActive()) current.drawable.start();
                return current.drawable;
            }
            if (context != null) RamblerWaveformRuntime.seedApplicationContext(context);
            RamblerLegacyWaveformDrawable drawable = current != null
                    ? current.drawable : new RamblerLegacyWaveformDrawable();
            Drawable installed = drawable;
            if (background != null) {
                LayerDrawable layers = new LayerDrawable(new Drawable[]{background, drawable});
                layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
                installed = layers;
            }
            view.setBackground(installed);
            INSTALLED.put(view, new Installed(drawable, installed, background, true));
            RamblerWaveformRuntime.onAttach(view, drawable);
            drawable.start();
            if (!loggedInstall) {
                loggedInstall = true;
                Log.i(TAG, "Android API " + Build.VERSION.SDK_INT
                        + ": Gboard has no Rambler light bar below API "
                        + FIRST_NATIVE_LIGHT_BAR_SDK + "; Rambler Enhancements is hosting it");
            }
            return drawable;
        }
    }

    private static void uninstall(View view, boolean markStopped) {
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            if (current == null) {
                if (markStopped) {
                    RamblerLegacyWaveformDrawable stopped = new RamblerLegacyWaveformDrawable();
                    stopped.markSessionStopped();
                    INSTALLED.put(view, new Installed(stopped, null, null, false));
                }
                return;
            }
            if (markStopped) current.drawable.markSessionStopped();
            else current.drawable.stop();
            if (current.attached && view.getBackground() == current.background) {
                view.setBackground(current.previous);
            }
            if (markStopped) current.detach();
            else INSTALLED.remove(view);
        }
    }

    static Drawable installedDrawableForTesting(View view) {
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            return (current == null || !current.attached) ? null : current.drawable;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try { Log.w(TAG, message, throwable); } catch (Throwable ignored) {}
    }

    private static final class Installed {
        final RamblerLegacyWaveformDrawable drawable;
        Drawable background;
        Drawable previous;
        boolean attached;

        Installed(RamblerLegacyWaveformDrawable drawable, Drawable background,
                Drawable previous, boolean attached) {
            this.drawable = drawable;
            this.background = background;
            this.previous = previous;
            this.attached = attached;
        }

        void detach() {
            this.background = null;
            this.previous = null;
            this.attached = false;
        }
    }
}
