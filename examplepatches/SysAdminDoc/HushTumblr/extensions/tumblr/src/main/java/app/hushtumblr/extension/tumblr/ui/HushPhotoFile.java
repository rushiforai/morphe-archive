/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

/**
 * One size of an image as Download all photos reads it. The photo bridge patch makes Tumblr's
 * {@code MediaItem} implement it, the method calling the getter Moshi's adapter writes under "url".
 */
public interface HushPhotoFile {
    /** The web address of this size. */
    @Nullable
    String hushPhotoUrl();
}
