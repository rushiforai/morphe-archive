/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.notifications;

/**
 * An activity item about one blog's action (a like, reblog, reply, follow, mention, ask or boop).
 * Tumblr's models for them implement this once patched. Grouped items, conversations, milestones
 * and moderation notices don't.
 */
public interface HushMutualActivity {
    /** The server's own word on whether that blog and the account follow each other. */
    boolean hushFromMutual();
}
