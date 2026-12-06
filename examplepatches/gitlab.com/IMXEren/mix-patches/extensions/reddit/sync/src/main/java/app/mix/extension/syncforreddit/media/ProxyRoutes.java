/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media;

import android.net.Uri;

/**
 * Addresses on Sync's image host that never reach it: the media fallback answers them with a
 * provider's preview image or video, which Reddit no longer serves for that provider.
 */
public final class ProxyRoutes {
    public static final String HOST = "images.syncforreddit.com";
    public static final String PREVIEW_PATH = "/mix-preview/";
    public static final String VIDEO_PATH = "/mix-video/";
    /** Reddit's own still for the post, used when the provider has none. */
    public static final String STILL = "fallback";
    /** Reddit's own copy of the video, whose first frame is the still of last resort. */
    public static final String FRAME = "frame";

    private ProxyRoutes() {
    }

    public static String preview(String provider, String id, String still, String frame) {
        Uri.Builder preview = Uri.parse("https://" + HOST + PREVIEW_PATH + provider + "/" + Uri.encode(id))
                .buildUpon();
        if (still != null) preview.appendQueryParameter(STILL, still);
        if (frame != null) preview.appendQueryParameter(FRAME, frame);
        return preview.build().toString();
    }

    public static String video(String provider, String id) {
        return "https://" + HOST + VIDEO_PATH + provider + "/" + Uri.encode(id) + ".mp4";
    }
}
