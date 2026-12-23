/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

/** What a card made of blocks is drawn from. Tumblr keeps the whole post there, and the patch adds this to reach it. */
public interface HushBlockPost {
    /** The post, a {@link app.hushtumblr.extension.tumblr.timeline.HushPost}. */
    @Nullable
    Object hushBlockPost();
}
