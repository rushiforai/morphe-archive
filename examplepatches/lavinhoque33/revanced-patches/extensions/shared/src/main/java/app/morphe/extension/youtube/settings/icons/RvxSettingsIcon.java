/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-12-03.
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

import java.util.Locale;

/**
 * The icon of the RVX settings entry in the settings of the app.
 */
public enum RvxSettingsIcon {
    EXTENSION,
    GEAR,
    YT_ALT,
    REVANCED,
    REVANCED_COLORED(true),
    RVX_LETTERS,
    RVX_LETTERS_BOLD;

    /**
     * Name of the folder of the icon in the patch, and the middle of the name of its drawables.
     */
    final String drawableName = name().toLowerCase(Locale.ROOT);

    /**
     * Whether the icon has colors of its own, so it must not be drawn in the color of the text.
     */
    public final boolean hasOwnColors;

    RvxSettingsIcon() {
        this(false);
    }

    RvxSettingsIcon(boolean hasOwnColors) {
        this.hasOwnColors = hasOwnColors;
    }
}
