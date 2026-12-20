/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import app.morphe.extension.youtube.settings.Settings;

/**
 * The Elements library zooms the picture of a tapped element, such as the avatar of a feed video, into the page
 * that the element opens, and back when the page is closed. Its manager of the transitions remembers the tapped
 * element, and the transition only starts when the manager has one.
 */
@SuppressWarnings("unused")
public final class AvatarTransitionPatch {
    private AvatarTransitionPatch() {
    }

    /**
     * Injection point. Called with the tapped element before the manager remembers it.
     *
     * @return The element, or null so that the manager has no element and the page opens without the zoom.
     */
    @Nullable
    public static Object filterTransitionSource(@Nullable Object source) {
        return Settings.DISABLE_AVATAR_ZOOM_TRANSITION.get() ? null : source;
    }
}
