/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.Context;

import java.util.Collections;
import java.util.Locale;

/** Save video, the third choice in Share video links' menu: the one file {@link MediaSaves} is given. */
final class VideoSaves {
    private VideoSaves() {}

    static void save(Context context, String address) {
        String name = fileName(address);
        MediaSaves.save(context, MediaSaves.Kind.VIDEO,
                Collections.singletonList(new MediaSaves.Item(address, name, mimeType(name))));
    }

    /** The address's own file name, with .mp4 added when it doesn't end like a video. */
    static String fileName(String address) {
        String name = MediaSaves.ownName(address, "tumblr_video");
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mov") ? name : name + ".mp4";
    }

    static String mimeType(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".webm")) return "video/webm";
        if (lower.endsWith(".mov")) return "video/quicktime";
        return "video/mp4";
    }
}
