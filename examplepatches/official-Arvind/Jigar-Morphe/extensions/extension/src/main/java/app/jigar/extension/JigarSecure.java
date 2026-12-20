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

import android.view.SurfaceView;
import android.view.Window;

/**
 * Stands in for the calls apps use to blacklist a window from screenshots and screen recording. The secure bit
 * (FLAG_SECURE, 0x2000) is dropped from every request, so the window behaves as an ordinary one. Everything else
 * the caller asked for is passed through unchanged. None of this can throw.
 */
public final class JigarSecure {
    private static final int FLAG_SECURE = 0x2000;

    private JigarSecure() {
    }

    /** The Allow screenshots switch (on unless the user turned it off). */
    private static boolean allowed() {
        return JigarSwitches.imoOn(JigarSwitches.IMO_SCREENSHOTS);
    }

    public static void addFlags(Window window, int flags) {
        window.addFlags(allowed() ? flags & ~FLAG_SECURE : flags);
    }

    public static void setFlags(Window window, int flags, int mask) {
        if (allowed()) {
            window.setFlags(flags & ~FLAG_SECURE, mask & ~FLAG_SECURE);
        } else {
            window.setFlags(flags, mask);
        }
    }

    public static void setSecure(SurfaceView view, boolean secure) {
        view.setSecure(allowed() ? false : secure);
    }
}
