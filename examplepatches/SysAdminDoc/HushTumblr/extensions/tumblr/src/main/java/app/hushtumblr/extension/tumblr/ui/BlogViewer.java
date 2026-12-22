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
 * Full screen stays on the blog (#28). The patch calls {@link #opening} first thing where Tumblr
 * opens a post's video or images full screen, with the screen it was opened from, and hands
 * {@link #moreContent} the address the viewer would load its next posts from. A post opened from a
 * blog's posts gets the blog's own page instead ({@link BlogPages} has how). Tumblr's address stays
 * while the switch is off, HushTumblr is paused, the page wasn't seen or anything throws.
 */
public final class BlogViewer {
    /** The step a failed answer is reported under. */
    static final String STEP = "full-screen blog posts";

    /** What the report counts each time the viewer is sent to a blog's posts. Fixed text only. */
    static final String KEPT = "viewer kept on the blog";

    /** The screen the viewer being opened was opened from, until {@link #moreContent} takes it. */
    private static volatile String opening;

    private BlogViewer() {
    }

    /**
     * Injected first thing where Tumblr opens a post full screen, with the name of the screen it's
     * opened from. Kept only when the patch put the viewer's hooks in.
     */
    public static void opening(String screen) {
        opening = PatchFamily.Capability.BLOG_VIEWER.installed() ? screen : null;
    }

    /**
     * Injected where the viewer's settings are made, with the post's blog and id and the address
     * its next posts come from. Answers the address to use. Never throws.
     */
    public static String moreContent(String blog, String postId, String address) {
        String screen = opening;
        opening = null;
        try {
            if (!BlogPages.blogScreen(screen) || blog == null || !on()) return address;
            String page = BlogPages.pageHolding(postId);
            if (page == null || !BlogPages.pageOf(page, blog)) return address;
            HookStatus.counted(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, KEPT);
            return page;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, STEP, failure);
            return address;
        }
    }

    /** Whether the switch is on and the patch put the viewer's hooks in. {@link BlogViewerPages} goes by it too. */
    static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.BLOG_VIEWER.installed()) return false;
        HookStatus.invoked(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG);
        return Settings.FULL_SCREEN_STAYS_ON_BLOG.get();
    }
}
