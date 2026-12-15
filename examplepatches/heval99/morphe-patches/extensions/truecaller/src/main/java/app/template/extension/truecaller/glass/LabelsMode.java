/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-14 from hxreborn/morphe-patches (commit 55f4dc7),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/LabelsMode.java:
 * package renamed; the settings keys and lookups removed (labels are always shown).
 */
package app.template.extension.truecaller.glass;

enum LabelsMode {

    ALWAYS, NONE;

    static LabelsMode of(boolean showLabels) {
        return showLabels ? ALWAYS : NONE;
    }

    boolean showsLabels() {
        return this == ALWAYS;
    }

}
