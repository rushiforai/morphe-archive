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
 * 2026-12-17: labels follow the Hide labels switch in Patch settings (FloatingNavigationBar).
 * 2026-12-18: SELECTED (the label of the selected tab only) and the saved values of the Labels row.
 */
package app.template.extension.truecaller.glass;

enum LabelsMode {

    ALWAYS("always"), SELECTED("selected"), NONE("none");

    /** Material's NavigationBarView.LABEL_VISIBILITY_SELECTED. */
    static final int MATERIAL_SELECTED = 0;

    /** The value saved by the Labels row of the Navigation bar page. */
    final String saved;

    LabelsMode(String saved) {
        this.saved = saved;
    }

    static LabelsMode of(boolean showLabels) {
        return showLabels ? ALWAYS : NONE;
    }

    /** The mode of a saved value; null when nothing (or something unknown) is saved. */
    static LabelsMode parse(String saved) {
        for (LabelsMode mode : values()) {
            if (mode.saved.equals(saved)) {
                return mode;
            }
        }
        return null;
    }

    /** Whether the row keeps room for labels (all tabs, or the selected one). */
    boolean showsLabels() {
        return this != NONE;
    }

    /** Whether the tab shows its label. */
    boolean showsLabel(boolean selected) {
        return this == ALWAYS || (this == SELECTED && selected);
    }

    /** The Material label mode the bar sets, or -1 to keep the app's own mode. */
    int materialMode() {
        switch (this) {
            case SELECTED:
                return MATERIAL_SELECTED;
            case NONE:
                return GlassConfig.LABEL_VISIBILITY_UNLABELED;
            default:
                return -1;
        }
    }

}
