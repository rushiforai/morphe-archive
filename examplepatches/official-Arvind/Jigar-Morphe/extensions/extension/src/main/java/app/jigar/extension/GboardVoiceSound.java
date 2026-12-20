/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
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
