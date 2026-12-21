/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.videocodec;

/**
 * The video codecs of YouTube's adaptive streams. Streams with a high dynamic range are separate
 * choices, as their quality tiers are not the ones of the standard dynamic range streams.
 */
public enum VideoCodec {
    AVC("avc", false),
    VP9("vp9", false),
    AV1("av1", false),
    VP9_HDR("vp9_hdr", true),
    AV1_HDR("av1_hdr", true);

    /**
     * Name used in the string resources and for the value of a menu entry.
     */
    public final String key;
    public final boolean hdr;

    VideoCodec(String key, boolean hdr) {
        this.key = key;
        this.hdr = hdr;
    }

    /**
     * @return The codec with this key, or null.
     */
    public static VideoCodec fromKey(String key) {
        for (VideoCodec codec : values()) {
            if (codec.key.equals(key)) {
                return codec;
            }
        }
        return null;
    }
}
