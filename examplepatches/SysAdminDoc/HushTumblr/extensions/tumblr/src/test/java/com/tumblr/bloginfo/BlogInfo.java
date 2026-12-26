/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.bloginfo;

/** Stands in for Tumblr's BlogInfo, whose obfuscated {@code Q()} answers the blog's name. */
public class BlogInfo {
    private final String a;

    public BlogInfo(String name) {
        a = name;
    }

    public String Q() {
        return a;
    }
}
