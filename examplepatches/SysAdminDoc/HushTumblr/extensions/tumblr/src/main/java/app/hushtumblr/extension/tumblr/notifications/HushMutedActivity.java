/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.notifications;

/**
 * An activity item about what happened on one post (likes, reblogs, replies or reactions, single or
 * grouped). Tumblr's models for them implement this once patched. Mentions, asks, conversations and
 * moderation notices don't.
 */
public interface HushMutedActivity {
    /** The server's own word on whether the account picked Mute notifications for the post. */
    boolean hushPostMuted();

    /** The id of the account's post it happened on. */
    String hushTargetPost();
}
