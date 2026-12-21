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
 * Modified for Heval's Morphe Patches on 2026-12-17 from hxreborn/morphe-patches (commit 51cd782),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/patchesmenu/SliderSetting.java:
 * package renamed, reduced to what the Navigation bar page and the glass bar read; no icons or
 * translated strings.
 * 2026-12-19: a smallest position (min) for sliders that go below their default.
 */
package app.template.extension.truecaller.glass;

import android.content.Context;

/** One slider of the Navigation bar page: a value from {@link #min()} to {@link #max()}, saved by the setting. */
interface SliderSetting {

    String key();

    String title();

    String description();

    /** Largest slider position. */
    int max();

    /** Smallest slider position (0 unless the setting goes below its default, like Width). */
    default int min() {
        return 0;
    }

    /** Slider position of the stock look (GlassConfig defaults). */
    int defaultValue();

    /** The saved slider position, clamped to min()..max(); the default when nothing is saved. */
    int read(Context context);

    void write(Context context, int value);

    /** What the slider shows for a position, for example "100%" or "Auto". */
    String label(int value);

    /** False when this Android version cannot use the setting (shown disabled). */
    boolean isSupported();

}
