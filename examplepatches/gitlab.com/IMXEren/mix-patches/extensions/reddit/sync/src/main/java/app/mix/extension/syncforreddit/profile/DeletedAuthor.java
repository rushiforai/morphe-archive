/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.profile;

import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class DeletedAuthor {
    private static final Pattern PROFILE = Pattern.compile(
            "(?:.*/)?(?:\\[deleted]|%5Bdeleted%5D)/?", Pattern.CASE_INSENSITIVE);

    private DeletedAuthor() {
    }

    /** @param profile a profile link or a bare username */
    public static boolean handled(String profile) {
        if (profile == null || !PROFILE.matcher(profile).matches()) return false;
        Utils.showToastShort("Deleted author, no profile to open");
        return true;
    }
}
