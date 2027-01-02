/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7298
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import android.media.AudioManager;

import app.morphe.extension.shared.settings.SharedYouTubeSettings;

public final class IgnoreAudioFocusPatch {
    private IgnoreAudioFocusPatch() {}

    // A saved preference from another build must not affect playback if the hooks were omitted.
    public static boolean isEnabled() {
        return PatchStatus.IgnoreAudioFocus() && SharedYouTubeSettings.IGNORE_AUDIO_FOCUS.get();
    }

    /** Enter the native no-request branch without recording a synthetic grant. */
    public static boolean skipAudioFocusRequest(boolean casting) {
        return skipAudioFocusRequest(casting, isEnabled());
    }

    static boolean skipAudioFocusRequest(boolean casting, boolean enabled) {
        return casting || enabled;
    }

    /** Only local playback reaches this hook. The native casting branch already abandons focus. */
    public static boolean ignoreAudioFocusChange(int change) {
        return ignoreAudioFocusChange(change, isEnabled());
    }

    static boolean ignoreAudioFocusChange(int change, boolean enabled) {
        // A gain can still restore the volume lowered before the switch was turned on.
        return enabled && switch (change) {
            case AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> true;
            default -> false;
        };
    }
}
