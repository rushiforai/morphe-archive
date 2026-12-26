/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.rumblr.model.post.blocks;

import java.util.Collections;
import java.util.List;

import app.hushtumblr.extension.tumblr.timeline.HushText;

/**
 * Stands in for Tumblr's TextBlock as the post bridge patch leaves it, reading its text, with its
 * formats behind {@code l()}, the one getter of Tumblr's that answers a list.
 */
public final class TextBlock implements HushText {
    private final String text;
    private final List<Object> formats;

    public TextBlock(String text) {
        this(text, Collections.emptyList());
    }

    public TextBlock(String text, List<Object> formats) {
        this.text = text;
        this.formats = formats;
    }

    @Override
    public String hushText() {
        return text;
    }

    public List<Object> l() {
        return formats;
    }
}
