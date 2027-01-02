/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import static android.media.AudioManager.AUDIOFOCUS_GAIN;
import static android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT;
import static android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE;
import static android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
import static android.media.AudioManager.AUDIOFOCUS_LOSS;
import static android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT;
import static android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK;
import static app.morphe.extension.shared.patches.IgnoreAudioFocusPatch.ignoreAudioFocusChange;
import static app.morphe.extension.shared.patches.IgnoreAudioFocusPatch.skipAudioFocusRequest;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class IgnoreAudioFocusPatchTest {
    @Test
    public void turningOffRestoresLocalRequestsButNeverRequestsForCast() {
        assertTrue(skipAudioFocusRequest(false, true));
        assertTrue(skipAudioFocusRequest(true, true));
        assertTrue(skipAudioFocusRequest(true, false));
        assertFalse(skipAudioFocusRequest(false, false));
    }

    @Test
    public void previouslyGrantedFocusIsReleasedOnLossOnlyWhileMixing() {
        for (int change : new int[] {
                AUDIOFOCUS_LOSS, AUDIOFOCUS_LOSS_TRANSIENT, AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
        }) {
            assertTrue(ignoreAudioFocusChange(change, true));
            assertFalse(ignoreAudioFocusChange(change, false));
        }
    }

    @Test
    public void enablingAfterADuckStillLetsTheNativePlayerRestoreVolume() {
        assertFalse(ignoreAudioFocusChange(AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK, false));
        for (int change : new int[] {
                AUDIOFOCUS_GAIN, AUDIOFOCUS_GAIN_TRANSIENT, AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
                AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE, 0, -4
        }) {
            assertFalse(ignoreAudioFocusChange(change, true));
        }
    }
}
