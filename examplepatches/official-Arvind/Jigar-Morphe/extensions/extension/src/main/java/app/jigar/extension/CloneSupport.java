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

import java.util.Locale;

/** Runtime half of the clone patches. */
public final class CloneSupport {
    private CloneSupport() {
    }

    /**
     * Stands in for an app helper that answers "does [text] contain [part], ignoring case". Apps that guard against
     * running under another package name call it as (original name, own package name); a clone's name extends the
     * original with a dotted suffix, so a package-looking [part] that continues [text] after a dot is answered "yes".
     * Every other call keeps its meaning.
     */
    public static boolean containsOrIsClone(String text, String part) {
        try {
            String haystack = text.toLowerCase(Locale.ROOT);
            String needle = part.toLowerCase(Locale.ROOT);
            if (haystack.contains(needle)) return true;
            return haystack.indexOf('.') > 0 && haystack.indexOf(' ') < 0 && needle.startsWith(haystack + ".");
        } catch (Exception e) {
            return false;
        }
    }
}
