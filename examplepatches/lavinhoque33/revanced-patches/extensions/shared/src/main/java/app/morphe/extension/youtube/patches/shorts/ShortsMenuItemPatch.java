/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-03.
 */
package app.morphe.extension.youtube.patches.shorts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.RootView;

/**
 * Hides rows of the Shorts three-dot menu one by one.
 * <p>
 * The rows of this menu are built from a title and an icon type, so they can be told apart
 * without depending on the language. The title is used when a row has no icon.
 * The same row builder is used outside of Shorts, so nothing is hidden unless a Short is open.
 */
@SuppressWarnings("unused")
public final class ShortsMenuItemPatch {
    /**
     * Value of the icon type of a row that has no icon. The icon type enum starts at 0 (unknown).
     */
    static final int NO_ICON = 0;

    /**
     * Implemented by the patch for the class that holds the icon of a menu row.
     */
    public interface MenuIcon {
        /**
         * @return The number of the icon type enum value.
         */
        int patch_getIconType();
    }

    /**
     * A row of the Shorts menu that can be hidden.
     * The icon types are the numbers of the icon type enum used by the innertube responses.
     */
    enum MenuItem {
        // FLAG, FLAG_OUTLINE, FLAG_CAIRO.
        REPORT(Settings.HIDE_SHORTS_MENU_REPORT::get, "report_button", 52, 869, 1195),
        // FEEDBACK, FEEDBACK_CAIRO.
        SEND_FEEDBACK(Settings.HIDE_SHORTS_MENU_SEND_FEEDBACK::get, "overflow_bug_report_text", 98, 1199),
        // NERD_STATS.
        STATS_FOR_NERDS(Settings.HIDE_SHORTS_MENU_STATS_FOR_NERDS::get, "reel_nerd_stats", 870);

        private final BooleanSupplier enabled;
        private final String titleResourceName;
        private final int[] iconTypes;

        MenuItem(BooleanSupplier enabled, String titleResourceName, int... iconTypes) {
            this.enabled = enabled;
            this.titleResourceName = titleResourceName;
            this.iconTypes = iconTypes;
        }

        boolean matchesIcon(int iconType) {
            if (iconType == NO_ICON) {
                return false;
            }
            for (int type : iconTypes) {
                if (type == iconType) {
                    return true;
                }
            }
            return false;
        }

        boolean matchesTitle(@NonNull CharSequence title) {
            final int titleId = ResourceUtils.getStringIdentifier(titleResourceName);
            return titleId != 0 && title.toString().contentEquals(ResourceUtils.getResources().getString(titleId));
        }
    }

    /**
     * Injection point.
     *
     * @param icon  The icon of the menu row, if any.
     * @param title The title of the menu row.
     * @return The title, or null if the row is hidden.
     */
    @Nullable
    public static CharSequence hideMenuItem(@Nullable Object icon, @Nullable CharSequence title) {
        try {
            if (title == null || !RootView.isShortsActive()) {
                return title;
            }

            final int iconType = icon instanceof MenuIcon menuIcon ? menuIcon.patch_getIconType() : NO_ICON;
            for (MenuItem item : MenuItem.values()) {
                if (item.enabled.getAsBoolean() && (item.matchesIcon(iconType) || item.matchesTitle(title))) {
                    return null;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "hideMenuItem failure", ex);
        }

        return title;
    }
}
