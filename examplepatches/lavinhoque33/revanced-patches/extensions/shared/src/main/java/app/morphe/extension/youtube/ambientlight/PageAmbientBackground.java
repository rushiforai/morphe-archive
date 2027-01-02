/*
 * Copyright (C) 2027 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2027-01-01.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.ambientlight;

import androidx.annotation.Nullable;

import app.morphe.extension.youtube.settings.Settings;

/**
 * Lets the You tab and channel pages keep the plain background of the theme.
 * <p>
 * YouTube draws the glow of a page as a background of its own, behind the header, from the response of that page.
 * Each browse page asks here, with its own browse id, before it draws that background. Other pages, components
 * inside the content of a page and the Ambient mode of the watch page are not changed.
 * The glow of the Interface ambient colors setting is turned off by {@link PageAmbientColors}.
 */
@SuppressWarnings("unused")
public final class PageAmbientBackground {
    private static final String YOU_BROWSE_ID = "FElibrary";
    private static final String CHANNEL_ID_PREFIX = "UC";
    private static final int CHANNEL_ID_LENGTH = 24;

    private PageAmbientBackground() {
    }

    /**
     * @return If the browse id is the page of a channel.
     */
    static boolean isChannelPage(String browseId) {
        return browseId.length() == CHANNEL_ID_LENGTH && browseId.startsWith(CHANNEL_ID_PREFIX);
    }

    /**
     * Injection point.
     *
     * @param browseId Browse id of the page that is about to draw its background.
     * @return If the page keeps the plain theme background.
     */
    public static boolean isPlainPage(@Nullable String browseId) {
        if (browseId == null) return false;

        if (YOU_BROWSE_ID.equals(browseId)) {
            return Settings.DISABLE_YOU_TAB_AMBIENT.get();
        }

        return isChannelPage(browseId) && Settings.DISABLE_CHANNEL_PAGE_AMBIENT.get();
    }
}
