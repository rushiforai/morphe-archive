/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package com.ss.android.ugc.aweme.comment.translation.model;

import com.ss.android.ugc.aweme.base.api.BaseResponse;

/** Stand-in for one comment's translation in PineDrama's answer, with the field names of its dex. */
public final class CommentTranslationResult extends BaseResponse {
    public String contentId;
    public String translatedContent;
    public int translationStatusCode;

    public CommentTranslationResult(String contentId, String translatedContent) {
        this.contentId = contentId;
        this.translatedContent = translatedContent;
    }
}
