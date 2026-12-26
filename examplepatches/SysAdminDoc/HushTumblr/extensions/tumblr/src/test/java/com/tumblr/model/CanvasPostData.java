/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.tumblr.model;

import com.tumblr.posts.postform.blocks.AskWrapper;

/** Stands in for Tumblr's CanvasPostData, the post being made, which keeps an answer's ask in {@code M}. */
public class CanvasPostData {
    private AskWrapper M;

    public CanvasPostData() { }

    public CanvasPostData(AskWrapper ask) {
        M = ask;
    }
}
