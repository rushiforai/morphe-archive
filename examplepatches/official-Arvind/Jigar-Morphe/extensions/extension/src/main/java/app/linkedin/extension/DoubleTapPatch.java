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

package app.linkedin.extension;

/**
 * Server driven UI clicks arrive as ClickActions(onClick, onLongClick, onDoubleClick). The double
 * click is the like gesture on posts and photos, so removing that listener is what turns the
 * gesture off; the single click and the long press are passed through untouched.
 */
@SuppressWarnings("unused")
public final class DoubleTapPatch {

    /** Injected as the onDoubleClick argument of the ClickActions constructor. */
    public static Object filterDoubleClick(Object onDoubleClick) {
        if (onDoubleClick == null) return null;
        if (!Settings.disableDoubleTapLike()) return onDoubleClick;
        return null;
    }
}
