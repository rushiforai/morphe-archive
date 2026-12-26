/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

/**
 * What a post card keeps of its post for {@link DashboardPosts}. The wrapper Tumblr builds a card
 * around drops the post itself, so this is taken from the post while the wrapper is made: the
 * {@link DashboardPosts#facts} bits, the post's id and the id of the post it goes back to, and the
 * blogs it was reblogged from.
 */
public final class PostNote {
    /** The note of anything that isn't a post, or can't be read. */
    static final PostNote NONE = new PostNote(0, null, null, null, null);

    final int facts;
    /** The post's own id, or null without the patches that read it. */
    @Nullable final String id;
    /** The id of the post this one goes back to, its own for an original, or null when Tumblr didn't say. */
    @Nullable final String root;
    /** The blog the post was reblogged from and the blog that made it first, or null for an original. */
    @Nullable final String fromBlog, rootBlog;
    /** The id of the reblog this one was made from, the post {@link #fromBlog} holds, or null. */
    @Nullable final String parent;
    /** What {@link SeenPosts} settled when a dashboard page brought the post, or null anywhere else. */
    @Nullable volatile SeenPosts.Mark seen;

    PostNote(int facts, @Nullable String id, @Nullable String root, @Nullable String fromBlog, @Nullable String rootBlog) {
        this(facts, id, root, fromBlog, rootBlog, null);
    }

    PostNote(int facts, @Nullable String id, @Nullable String root, @Nullable String fromBlog, @Nullable String rootBlog,
             @Nullable String parent) {
        this.facts = facts;
        this.id = id;
        this.root = root;
        this.fromBlog = fromBlog;
        this.rootBlog = rootBlog;
        this.parent = parent;
    }

    boolean is(int fact) {
        return (facts & fact) != 0;
    }
}
