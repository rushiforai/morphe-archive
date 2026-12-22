/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.rumblr.response.timeline;

import java.util.function.Supplier;

/**
 * Stands in for Moshi's adapter of a direct {@code TimelineResponse} (such as a blog's Comments
 * tab, drafts, queue or submissions), by name.
 */
public final class TimelineResponseJsonAdapter {
    private TimelineResponseJsonAdapter() {}

    public static <T> T fromJson(Supplier<T> page) {
        return page.get();
    }
}
