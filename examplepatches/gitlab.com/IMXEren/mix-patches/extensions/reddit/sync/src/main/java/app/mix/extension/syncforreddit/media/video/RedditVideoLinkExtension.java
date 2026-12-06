/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.video;

import okhttp3.HttpUrl;

public final class RedditVideoLinkExtension {
    private RedditVideoLinkExtension() {}

    public static String fixVideoLink(String text) {
        HttpUrl url = text == null ? null : HttpUrl.parse(text);
        if (url == null || !"https".equals(url.scheme()) ||
                !("reddit.com".equals(url.host()) || "www.reddit.com".equals(url.host())) ||
                url.pathSize() != 5 || !"link".equals(url.pathSegments().get(0)) ||
                !"video".equals(url.pathSegments().get(2)) ||
                !"player".equals(url.pathSegments().get(4))) return text;
        String post = url.pathSegments().get(1);
        String asset = url.pathSegments().get(3);
        return assetPlaylist(post, asset) == null ? text : assetPlaylist(post, asset);
    }

    public static String assetPlaylist(String post, String asset) {
        if (!id(post) || !id(asset)) return null;
        return new HttpUrl.Builder().scheme("https").host("v.redd.it")
                .addPathSegment("link").addPathSegment(post).addPathSegment("asset")
                .addPathSegment(asset).addPathSegment("HLSPlaylist.m3u8").build().toString();
    }

    public static String assetPath(String link) {
        HttpUrl url = link == null ? null : HttpUrl.parse(link);
        if (url == null || !"https".equals(url.scheme()) || !"v.redd.it".equals(url.host()) ||
                url.pathSize() != 5 || !"link".equals(url.pathSegments().get(0)) ||
                !"asset".equals(url.pathSegments().get(2)) ||
                !"HLSPlaylist.m3u8".equals(url.pathSegments().get(4))) return null;
        String post = url.pathSegments().get(1), asset = url.pathSegments().get(3);
        return id(post) && id(asset) ? "link/" + post + "/asset/" + asset : null;
    }

    private static boolean id(String value) {
        if (value == null || value.isEmpty() || value.length() > 32) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(c >= '0' && c <= '9')) return false;
        }
        return true;
    }
}
