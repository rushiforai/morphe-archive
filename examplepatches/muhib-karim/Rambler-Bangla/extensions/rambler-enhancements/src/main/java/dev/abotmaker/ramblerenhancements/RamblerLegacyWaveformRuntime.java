package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hosts the Hex waveform on devices where Gboard draws no Rambler light bar at all.
 *
 * <p>Gboard's {@code AbstractRamblerUiController} guards every light-bar call with
 * {@code Build.VERSION.SDK_INT >= 33} because its bar is an AGSL {@code RuntimeShader}. On
 * Android 10-12 the bar is never created, so the regular draw hook never runs and the waveform
 * is missing even though dictation works. The patch calls into this class from the same
 * controller methods (session start, speech level, processing, done, close); on API 33+ every
 * entry point returns immediately so stock Gboard and the regular hook are untouched.</p>
 */
public final class RamblerLegacyWaveformRuntime {
    private static final String TAG = "RamblerWaveform";
    static final int FIRST_NATIVE_LIGHT_BAR_SDK = 33;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Installed> INSTALLED = new WeakHashMap<View, Installed>();
    private static final Map<Class<?>, Field> VIEW_FIELDS = new ConcurrentHashMap<Class<?>, Field>();

    private static volatile int sdkOverrideForTesting = 0;
    private static volatile boolean loggedInstall = false;

    private RamblerLegacyWaveformRuntime() {
    }

    static void setSdkOverrideForTesting(int sdk) {
        sdkOverrideForTesting = sdk;
    }

    static void clearForTesting() {
        sdkOverrideForTesting = 0;
        loggedInstall = false;
        synchronized (LOCK) {
            INSTALLED.clear();
        }
        VIEW_FIELDS.clear();
    }

    static boolean usesLegacyPath() {
        int sdk = sdkOverrideForTesting > 0 ? sdkOverrideForTesting : Build.VERSION.SDK_INT;
        return sdk < FIRST_NATIVE_LIGHT_BAR_SDK;
    }

    /** Rambler UI session is starting (controller is about to show the listening UI). */
    public static void onSessionStart() {
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        if (!usesLegacyPath()) {
            return;
        }
        synchronized (LOCK) {
            Iterator<Map.Entry<View, Installed>> it = INSTALLED.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, Installed> entry = it.next();
                Installed inst = entry.getValue();
                if (inst == null) {
                    it.remove();
                    continue;
                }
                inst.drawable.resetSessionStopped();
                if (!inst.attached) {
                    it.remove();
                }
            }
        }
    }

    /** Patch entry: controller speech-level method. */
    public static void onListeningLevel(Object controller, int level) {
        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
        if (!usesLegacyPath()) {
            return;
        }
        onListeningLevelLegacy(hostView(controller), level);
    }

    /** Patch entry: controller processing method. */
    public static void onProcessing(Object controller) {
        RamblerVoiceOrbRuntime.onVoiceProcessing();
        if (!usesLegacyPath()) {
            return;
        }
        onProcessingLegacy(hostView(controller));
    }

    /** Patch entry: controller done/close methods. */
    public static void onStop(Object controller) {
        RamblerVoiceOrbRuntime.onVoiceStop();
        if (!usesLegacyPath()) {
            return;
        }
        onStopLegacy(hostView(controller));
    }

    /** Reads the controller's light-bar host View (resolved at patch time into dynamic config). */
    static View hostView(Object controller) {
        if (controller == null) {
            return null;
        }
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
                        // Keep walking up to AbstractRamblerUiController.
                    }
                }
                if (field == null) {
                    return null;
                }
                VIEW_FIELDS.put(cls, field);
            }
            return (View) field.get(controller);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to read Rambler light-bar host view", throwable);
            return null;
        }
    }

    /** Speech level 0..100 while listening; installs the light bar on first use. */
    public static void onListeningLevel(View view, int level) {
        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(level);
        onListeningLevelLegacy(view, level);
    }

    private static void onListeningLevelLegacy(View view, int level) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) {
                return;
            }
            RamblerLegacyWaveformDrawable drawable = ensureInstalled(view);
            if (drawable == null) {
                return;
            }
            drawable.setProcessing(false);
            RamblerWaveformRuntime.onSpeechLevel(level, drawable, view);
            drawable.notifySpeechLevel();
        } catch (Throwable throwable) {
            logWarningSafely("Failed in legacy waveform onListeningLevel", throwable);
        }
    }

    /** Speech ended and Rambler is transcribing. */
    public static void onProcessing(View view) {
        RamblerVoiceOrbRuntime.onVoiceProcessing();
        onProcessingLegacy(view);
    }

    private static void onProcessingLegacy(View view) {
        try {
            if (!usesLegacyPath() || view == null || isViewSessionStopped(view)) {
                return;
            }
            RamblerLegacyWaveformDrawable drawable = ensureInstalled(view);
            if (drawable != null) {
                drawable.setProcessing(true);
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed in legacy waveform onProcessing", throwable);
        }
    }

    /** Session finished or the Rambler UI is closing: restore the view's own background. */
    public static void onStop(View view) {
        RamblerVoiceOrbRuntime.onVoiceStop();
        onStopLegacy(view);
    }

    private static void onStopLegacy(View view) {
        try {
            if (!usesLegacyPath()) {
                return;
            }
            if (view != null) {
                uninstall(view, true);
            } else {
                stopAllTracked();
            }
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
                if (current == null) {
                    continue;
                }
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
        RamblerWaveformSettings.SettingsSnapshot settings =
                RamblerWaveformRuntime.resolveSettingsForLegacy(context);
        if (settings == null) {
            uninstall(view, false);
            return null;
        }
        // "Gboard Default" included: stock Gboard has no light bar below API 33, so the runtime
        // draws a stand-in rather than leaving the strip empty.
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            if (current != null && current.drawable.isSessionStopped()) {
                return null;
            }
            Drawable background = view.getBackground();
            if (current != null && current.attached && background == current.background) {
                if (!current.drawable.isActive()) {
                    current.drawable.start();
                }
                return current.drawable;
            }
            if (context != null) {
                RamblerWaveformRuntime.seedApplicationContext(context);
            }
            RamblerLegacyWaveformDrawable drawable = current != null
                    ? current.drawable
                    : new RamblerLegacyWaveformDrawable();
            Drawable installed = drawable;
            if (background != null) {
                LayerDrawable layers = new LayerDrawable(new Drawable[] {background, drawable});
                // Stack mode: the bar layer spans the full view, not inset by the old padding.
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
                    RamblerLegacyWaveformDrawable stoppedPlaceholder =
                            new RamblerLegacyWaveformDrawable();
                    stoppedPlaceholder.markSessionStopped();
                    INSTALLED.put(view, new Installed(stoppedPlaceholder, null, null, false));
                }
                return;
            }
            if (markStopped) {
                current.drawable.markSessionStopped();
            } else {
                current.drawable.stop();
            }
            if (current.attached && view.getBackground() == current.background) {
                view.setBackground(current.previous);
            }
            if (markStopped) {
                current.detach();
            } else {
                INSTALLED.remove(view);
            }
        }
    }

    static Drawable installedDrawableForTesting(View view) {
        synchronized (LOCK) {
            Installed current = INSTALLED.get(view);
            return (current == null || !current.attached) ? null : current.drawable;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static final class Installed {
        final RamblerLegacyWaveformDrawable drawable;
        Drawable background;
        Drawable previous;
        boolean attached;

        Installed(
                RamblerLegacyWaveformDrawable drawable,
                Drawable background,
                Drawable previous,
                boolean attached) {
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
