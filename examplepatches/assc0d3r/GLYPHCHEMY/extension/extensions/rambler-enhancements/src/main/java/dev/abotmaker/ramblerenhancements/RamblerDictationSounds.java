package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.media.AudioManager;

final class RamblerDictationSounds {
    private RamblerDictationSounds() {
    }

    static void playListeningStart() {
        playListeningStart(RamblerFlagRuntime.resolveContext());
    }

    static void playListeningStart(Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                audioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP);
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    static void playListeningStop() {
        playListeningStop(RamblerFlagRuntime.resolveContext());
    }

    static void playListeningStop(Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                audioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_DOWN);
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    static void playVoiceError() {
        playVoiceError(RamblerFlagRuntime.resolveContext());
    }

    static void playVoiceError(Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    static void onVoiceSoundPlayed(int soundId) {
        onVoiceSoundPlayed(soundId, RamblerFlagRuntime.resolveContext());
    }

    static void onVoiceSoundPlayed(int soundId, Context context) {
        try {
            if (context == null
                    || !RamblerEnhancementsSettings.readDictationSoundsEnabled(context)) {
                return;
            }
            // Intercept stock sound playback and optionally substitute with custom dictation sound.
            AudioManager audioManager = resolveAudioManager(context);
            if (audioManager != null) {
                switch (soundId) {
                    case AudioManager.FX_KEYPRESS_STANDARD:
                    case AudioManager.FX_KEYPRESS_SPACEBAR:
                    case AudioManager.FX_KEYPRESS_DELETE:
                        audioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP);
                        break;
                    default:
                        break;
                }
            }
        } catch (Throwable ignored) {
            // Dictation sounds are optional and must never interrupt dictation.
        }
    }

    private static AudioManager resolveAudioManager(Context context) {
        try {
            return (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
