/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

/**
 * The post's state enum ({@code PostState}, such as {@code PUBLISHED}, {@code DRAFT} or
 * {@code QUEUED}) as Tumblr sent it under {@code "state"}, and its blog-Comments-tab reply preview
 * ({@code PostReplyPreview}) under {@code "reply_preview"}. Split from {@link HushPost} so feed
 * filters that don't depend on the full post bridge (Hide filtered posts, Hide Featured posts and
 * Mute posts locally) still leave drafts, queued posts, inbox submissions and a blog's Comments
 * tab items alone when installed on their own.
 */
public interface HushPostState {
    /** The post's state enum, typed as an object because the enum class is Tumblr's. */
    @Nullable
    Object hushState();

    /**
     * Non-null on posts returned for a blog's Comments tab ({@code GET blog/{hostname}/replies}),
     * carrying Tumblr's {@code PostReplyPreview}. Null on normal feed posts.
     */
    @Nullable
    Object hushReplyPreview();
}
