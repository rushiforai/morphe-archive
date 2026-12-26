/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.posts.postform.blocks;

import com.tumblr.bloginfo.BlogInfo;

import java.util.Collections;
import java.util.List;

/**
 * Stands in for Tumblr's AskWrapper, the ask an answer keeps, with the members Tumblr 47.7.0.108
 * gives it: the ask's id, the asker's blog and the ask's blocks, {@code k()} for the asker's name
 * and {@code a()} for whether it's anonymous.
 */
public class AskWrapper {
    final String a;
    final BlogInfo b;
    private final List<Object> c;

    public AskWrapper(String id, BlogInfo asker, List<Object> blocks) {
        a = id;
        b = asker;
        c = blocks;
    }

    public AskWrapper(String asker) {
        this("1", new BlogInfo(asker), Collections.emptyList());
    }

    public List<Object> U() {
        return c;
    }

    public boolean a() {
        return "Anonymous".equalsIgnoreCase(k());
    }

    public int describeContents() {
        return 0;
    }

    public BlogInfo i() {
        return b;
    }

    public String k() {
        return b.Q();
    }
}
