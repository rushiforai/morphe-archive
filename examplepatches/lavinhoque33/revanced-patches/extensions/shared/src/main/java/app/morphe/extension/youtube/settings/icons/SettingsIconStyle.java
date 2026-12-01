/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.settings.icons;

/**
 * The design, weight and size of the icons in the settings, see the 'Visual preferences icons' patch.
 */
public enum SettingsIconStyle {
    REGULAR("_regular", false),
    BOLD("_bold", false),
    /**
     * Bold icons in the size of the icons the app has in its own settings.
     */
    BOLD_STOCK("_bold_stock", true),
    /**
     * The settings icons of the app, with rounded icons of this patch where the app has none.
     */
    YOUTUBE("_youtube", true);

    /**
     * Suffix of the drawables of the style, such as {@code general_key_icon_bold}.
     */
    final String suffix;

    /**
     * Whether the icons have the size of the icons the app has in its own settings.
     */
    public final boolean stockSize;

    SettingsIconStyle(String suffix, boolean stockSize) {
        this.suffix = suffix;
        this.stockSize = stockSize;
    }

    /**
     * Whether the icons are thicker than the regular icons.
     */
    boolean isBold() {
        return this != REGULAR;
    }
}
