// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudMixAudio.java
// Java / Android API 26+ / Play along with other apps (skip audio focus while still pausing on calls)
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings({"unused", "deprecation"})
public final class SoundCloudMixAudio {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long CALL_RECHECK_MS = 1_000L;

    private static volatile WeakReference<Object> focusRequest = new WeakReference<>(null);
    private static volatile boolean withoutFocus;
    private static boolean watchingCalls;
    private static boolean pausedForCall;

    private static final Runnable RECHECK_CALL = () -> {
        AudioManager am = audioManager();
        if (am != null) onAudioModeChanged(am.getMode());
    };

    private SoundCloudMixAudio() {
    }

    /** Injection point in LocalPlayback.requestAudioFocus(). Returns true to skip focus acquisition. */
    public static boolean skipAudioFocus(Object request) {
        focusRequest = new WeakReference<>(request);
        try {
            if (!SoundCloudSettings.isActive("play_along_with_other_apps")) {
                withoutFocus = false;
                return false;
            }
            AudioManager am = audioManager();
            if (am == null || isCallMode(am.getMode())) {
                withoutFocus = false;
                return false;
            }
            abandonPlatformFocus(am, request);
            withoutFocus = true;
            MAIN.post(SoundCloudMixAudio::startCallWatcher);
            return true;
        } catch (Throwable t) {
            SoundCloudLogger.warn("MixAudio: failed to skip audio focus", t);
            withoutFocus = false;
            return false;
        }
    }

    public static void onSettingChanged(boolean enabled) {
        if (!enabled) {
            withoutFocus = false;
            return;
        }
        Object req = focusRequest.get();
        AudioManager am = audioManager();
        if (req == null || am == null) return;
        try {
            abandonPlatformFocus(am, req);
            withoutFocus = true;
            MAIN.post(SoundCloudMixAudio::startCallWatcher);
        } catch (Throwable ignored) {
        }
    }

    static boolean isCallMode(int mode) {
        return mode > AudioManager.MODE_NORMAL;
    }

    private static AudioManager audioManager() {
        Context ctx = SoundCloudSettings.getAppContext();
        return ctx == null ? null : (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
    }

    private static void abandonPlatformFocus(AudioManager am, Object request) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || am == null || request == null) return;
        try {
            Object platformReq = fieldOfType(request, AudioFocusRequest.class);
            if (platformReq instanceof AudioFocusRequest) {
                am.abandonAudioFocusRequest((AudioFocusRequest) platformReq);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void startCallWatcher() {
        if (watchingCalls) return;
        Context ctx = SoundCloudSettings.getAppContext();
        AudioManager am = audioManager();
        if (ctx == null || am == null) return;
        watchingCalls = true;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.addOnModeChangedListener(ctx.getMainExecutor(), SoundCloudMixAudio::onAudioModeChanged);
                return;
            }
            TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                tm.listen(new PhoneStateListener() {
                    @Override
                    public void onCallStateChanged(int state, String phoneNumber) {
                        onAudioModeChanged(am.getMode());
                    }
                }, PhoneStateListener.LISTEN_CALL_STATE);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                am.registerAudioPlaybackCallback(new AudioManager.AudioPlaybackCallback() {
                    @Override
                    public void onPlaybackConfigChanged(List<AudioPlaybackConfiguration> configs) {
                        onAudioModeChanged(am.getMode());
                    }
                }, MAIN);
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("MixAudio: call watcher registration failed", t);
        }
    }

    private static void onAudioModeChanged(int mode) {
        boolean inCall = isCallMode(mode);
        if (inCall != pausedForCall && (!inCall || withoutFocus)) {
            AudioManager.OnAudioFocusChangeListener listener = resolveFocusListener();
            if (listener != null) {
                pausedForCall = inCall;
                try {
                    listener.onAudioFocusChange(inCall
                            ? AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                            : AudioManager.AUDIOFOCUS_GAIN);
                } catch (Throwable ignored) {
                }
            } else if (!inCall) {
                pausedForCall = false;
            }
        }
        MAIN.removeCallbacks(RECHECK_CALL);
        if (pausedForCall) {
            MAIN.postDelayed(RECHECK_CALL, CALL_RECHECK_MS);
        }
    }

    private static AudioManager.OnAudioFocusChangeListener resolveFocusListener() {
        Object req = focusRequest.get();
        if (req == null) return null;
        try {
            Object found = fieldOfType(req, AudioManager.OnAudioFocusChangeListener.class);
            return found instanceof AudioManager.OnAudioFocusChangeListener
                    ? (AudioManager.OnAudioFocusChangeListener) found : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object fieldOfType(Object owner, Class<?> type) throws IllegalAccessException {
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(owner);
                if (type.isInstance(v)) return v;
            }
        }
        return null;
    }
}
