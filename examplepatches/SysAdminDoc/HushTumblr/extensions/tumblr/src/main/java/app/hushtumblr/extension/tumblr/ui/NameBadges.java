/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide badges beside names. Tumblr draws a blog's badges as small pictures after its name in a
 * post's header, a reblog's header, a reply under a post and the name at the top of a conversation,
 * and lists them beside each name in the messages inbox and message requests. All of those go
 * through one helper of Tumblr's: one method answers whether a blog has badges for a header, and one
 * gives the pictures to draw. The patch asks {@link #hidden} first thing in both; while it answers
 * true the first says no and the second gives none, so the name is drawn on its own in its usual
 * place, with its usual tap.
 *
 * <p>A blog's own page draws its badges a different way, through a row of its own, and so does the
 * screen for managing your badges, so both stay as Tumblr shows them.
 */
public final class NameBadges {
    /** What the report counts each time a name's badges are left out. */
    static final String HIDDEN = "name badges left out";

    private NameBadges() {
    }

    /**
     * Injected first thing where Tumblr decides a header shows a blog's badges, and where it lists
     * the badge pictures for a name. True while the switch is on: the first answers no and the second
     * an empty list. False with the switch off, paused, or before HushTumblr has its settings, and
     * Tumblr draws the badges as usual. Never throws.
     */
    public static boolean hidden() {
        if (!Utils.settingsReady()) return false;
        try {
            if (!PatchFamily.Capability.NAME_BADGES.installed()) return false;
            HookStatus.invoked(FamilyNames.HIDE_NAME_BADGES);
            if (!Settings.HIDE_NAME_BADGES.get()) return false;
            HookStatus.counted(FamilyNames.HIDE_NAME_BADGES, HIDDEN);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAME_BADGES, "badges", failure);
            return false;
        }
    }
}
