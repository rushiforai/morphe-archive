/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.jigar.extension;

/**
 * Gboard: the two tones voice typing plays, one when it starts listening and one when it stops.
 *
 * Gboard plays them from its own voice sound class, through an AudioTrack built from two raw resources. That class is
 * what the patch asks before it plays; answering "silent" makes it return before the track is created, so nothing is
 * heard. The listening animation is the only sign left, which is the point: a tone tells everyone in the room that
 * you are dictating.
 *
 * Silent unless the switch on the Jigar Morphe screen is turned off.
 */
public final class GboardVoiceSound {
    /** Jigar Morphe → Keyboard → Silent voice typing. */
    public static final String SWITCH = "gboard_silent_voice";

    private GboardVoiceSound() {
    }

    /** Called at the top of Gboard's voice sound player: true = play nothing. */
    public static boolean silent() {
        return JigarSwitches.imo(SWITCH, true);
    }
}
