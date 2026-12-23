/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

/** Tumblr's Post, once the post id bridge is in: its id and the ids of the posts it reblogs. */
public interface HushPostIds {
    /** The post's own id. */
    @Nullable String hushPostId();

    /** The id of the post a reblog goes back to, or null for an original post. */
    @Nullable String hushReblogRootId();

    /** The id of the post a reblog was made from, or null for an original post. */
    @Nullable String hushReblogParentId();
}
