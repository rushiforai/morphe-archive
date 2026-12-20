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
 * The server driven ExpandableTextState starts from an ExpansionBehaviorState (COLLAPSED / EXPANDED). When the
 * setting is on the initial value is swapped for EXPANDED; a tap on the text still collapses the post.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class ExpandPostsPatch {

    /** Injected as the initial-state argument of the ExpandableTextState constructor. */
    public static Object initialState(Object state) {
        if (state == null || !Settings.expandPosts() || !(state instanceof Enum)) return state;
        try {
            return Enum.valueOf(((Enum) state).getDeclaringClass(), "EXPANDED");
        } catch (Throwable t) {
            return state;
        }
    }
}
