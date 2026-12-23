/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

import java.util.List;

/**
 * An image block as Download all photos reads it. The photo bridge patch makes Tumblr's
 * {@code ImageBlock} implement it, the method calling the getter Moshi's adapter writes under "media".
 */
public interface HushPhotoBlock {
    /** The image in each size Tumblr has, largest first, each a {@link HushPhotoFile}. */
    @Nullable
    List<?> hushPhotoSizes();
}
