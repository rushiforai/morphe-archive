/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.rumblr.response.timeline;

import java.util.function.Supplier;

/**
 * Stands in for Moshi's adapter of a blog's tag/text search response ({@code BlogSearchResponse}),
 * by name: the filter knows a blog-search feed by this class's frame on the call stack.
 */
public final class BlogSearchResponseJsonAdapter {
    private BlogSearchResponseJsonAdapter() {}

    public static <T> T fromJson(Supplier<T> page) {
        return page.get();
    }
}
