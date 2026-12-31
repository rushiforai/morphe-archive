/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package com.ss.android.ugc.aweme.comment.translation.model;

import com.ss.android.ugc.aweme.base.api.BaseResponse;

import java.util.List;

/**
 * Stand-in for the answer of PineDrama's comment translator, named and shaped as in its dex
 * (TranslateOneCommentAnchorsTest holds the names to the 48.3.4 fixture).
 */
public final class CommentMultiTranslationResult extends BaseResponse {
    public List<CommentTranslationResult> results;

    public CommentMultiTranslationResult(List<CommentTranslationResult> results) {
        this.results = results;
    }
}
