/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

import java.util.List;

/**
 * How a post or one entry of its reblog trail lays its blocks out, as Hide asks reads it. The ask
 * layout bridge patch makes Tumblr's {@code Post} and {@code ReblogTrail} implement it, the method
 * calling the getter Moshi's adapter writes under "layout".
 */
public interface HushLayout {
    /** The layout parts, an answered ask's among them, or null when Tumblr sent none. */
    @Nullable
    List<?> hushLayout();
}
