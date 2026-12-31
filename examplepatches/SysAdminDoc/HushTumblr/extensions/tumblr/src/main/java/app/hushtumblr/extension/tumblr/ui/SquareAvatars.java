/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Square avatars. Tumblr draws an avatar in a shape from its own enum, a circle or a square it
 * rounds at the corners, and its post headers and reblog trails ask for a circle whatever shape the
 * blog picked. The patch hands this class the shape where an avatar request, the accessory layer
 * over an avatar and the frame behind a blog's big avatar each take one. While the switch is on a
 * circle comes back as Tumblr's own square, the way older Tumblr versions drew every avatar; off,
 * and for every other shape, it comes back as it was. Nothing is saved, so a blog's own avatar
 * shape stays as its owner set it.
 */
public final class SquareAvatars {
    /** What the report counts each time a circle is drawn square. */
    static final String SQUARED = "avatars drawn square";

    /** The names Tumblr's shape enum gives its constants; the patch refuses a build whose enum lacks them. */
    private static final String CIRCLE = "CIRCLE";
    private static final String SQUARE = "SQUARE";

    /** Tumblr's square, kept once found. */
    @Nullable
    private static volatile Enum<?> square;

    private SquareAvatars() {
    }

    /**
     * Injected first thing where Tumblr takes an avatar's shape, with that shape. Answers the square
     * of the same enum when it's the circle and the switch is on, and the shape it was handed
     * otherwise, null included. Never throws.
     */
    public static Object shape(Object shape) {
        if (!(shape instanceof Enum) || !CIRCLE.equals(((Enum<?>) shape).name()) || !squared()) return shape;
        try {
            Object found = squareOf((Enum<?>) shape);
            HookStatus.counted(FamilyNames.SQUARE_AVATARS, SQUARED);
            return found;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SQUARE_AVATARS, "shape", failure);
            return shape;
        }
    }

    /** The constant named SQUARE in [circle]'s enum. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object squareOf(Enum<?> circle) {
        Class type = circle.getDeclaringClass();
        Enum<?> known = square;
        if (known != null && known.getDeclaringClass() == type) return known;
        Enum<?> found = Enum.valueOf(type, SQUARE);
        square = found;
        return found;
    }

    /** Whether the switch is on and its hooks are in. */
    private static boolean squared() {
        if (!Utils.settingsReady()) return false;
        try {
            if (!PatchFamily.Capability.AVATAR_SHAPES.installed()) return false;
            HookStatus.invoked(FamilyNames.SQUARE_AVATARS);
            return Settings.SQUARE_AVATARS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SQUARE_AVATARS, "shape", failure);
            return false;
        }
    }
}
