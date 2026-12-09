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
 * Hide blog header images, a switch in the Dark background color family. A blog's owner can turn
 * the picture at the top of their blog off, and Tumblr then lays the page out without it: the avatar
 * moves up to the top, the name and description follow it, and the space the picture took is gone.
 * Everything a blog's page reads to decide that asks one getter on the blog's theme, so the patch
 * hands this class the getter's answer at each place a blog's page, your own included, lays itself
 * out (the header, the page around it, the top bar's picture and your own blog's tab), and the
 * answer comes back no while the switch is on.
 *
 * <p>What shows in the picture's place is the page's own color, the one {@link DarkBackground}
 * turns black or the picked color while Dark background color is on. The theme itself stays real:
 * the screens where you edit your own blog's look, and the code that saves it, read the getter
 * straight, so the switch never changes what your blog shows other people.
 */
public final class BlogHeaderImages {
    private BlogHeaderImages() {}

    /** What the report counts: a header picture left out. */
    static final String HEADER_HIDDEN = "blog header picture left out";

    /**
     * Placed right after a blog's page asks whether to show its header picture, with Tumblr's
     * answer, non-zero for yes. Answers false while the switch is on and the answer was yes, and
     * Tumblr's answer otherwise. Never throws.
     */
    public static boolean shown(int tumblrs) {
        boolean shown = tumblrs != 0;
        try {
            if (!shown || !Utils.settingsReady() || !PatchFamily.Capability.BLOG_HEADER_IMAGES.installed()) return shown;
            HookStatus.invoked(FamilyNames.DARK_BACKGROUND);
            if (!Settings.HIDE_BLOG_HEADER_IMAGES.get()) return true;
            HookStatus.counted(FamilyNames.DARK_BACKGROUND, HEADER_HIDDEN);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DARK_BACKGROUND, "blog header picture", failure);
            return shown;
        }
    }
}
