// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;

import io.github.joancomasfdz.extension.baconreader.settings.Settings;
import okhttp3.Request;

/**
 * Imgur proxy.
 *
 * Fetches Imgur's images through the proxy picked in the settings, for the countries Imgur doesn't serve. Only
 * i.imgur.com's URLs change, so a URL that already goes through the proxy is left as is.
 */
@SuppressWarnings("unused")
public final class ImgurProxyPatch {
    /** DuckDuckGo's image proxy. It serves images and GIFs, but no videos or Imgur's API. */
    public static final String DUCKDUCKGO = "https://external-content.duckduckgo.com/iu/?u=";

    private static final String IMGUR_IMAGES_HOST = "i.imgur.com";

    private ImgurProxyPatch() {
    }

    /** The proxy's prefix, or null when Imgur is reached directly. */
    private static String prefix() {
        switch (Settings.IMGUR_PROXY.get()) {
            case 1:
                return DUCKDUCKGO;
            case 2:
                String custom = Settings.IMGUR_PROXY_CUSTOM_URL.get().trim();
                return custom.isEmpty() ? null : custom;
            default:
                return null;
        }
    }

    /**
     * {@code url} through the proxy when it's an Imgur image, else {@code url}. A prefix that ends with "=" takes the
     * URL as a query parameter, encoded, so the image's own query stays in it.
     */
    public static String url(String url) {
        String prefix = prefix();
        if (prefix == null || !isImgurImage(url)) return url;
        if (!prefix.endsWith("=")) return prefix + url;
        try {
            return prefix + URLEncoder.encode(url, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean isImgurImage(String url) {
        try {
            return IMGUR_IMAGES_HOST.equalsIgnoreCase(new URL(url).getHost());
        } catch (MalformedURLException ex) {
            return false;
        }
    }

    /**
     * Opens {@code url}, through the proxy when it's an Imgur image. Injected in place of URL.openConnection() in
     * Glide's connection factory, "Save", DownloadImage and the app's older image cache.
     */
    public static URLConnection openConnection(URL url) throws IOException {
        String original = url.toString();
        String proxied = url(original);
        return (proxied.equals(original) ? url : new URL(proxied)).openConnection();
    }

    /**
     * Sets the request's URL, through the proxy when it's an Imgur image. Injected in place of Request.Builder.url()
     * in PostMediaHandler$4.onLoadFailed, which downloads with OkHttp the image Glide couldn't load.
     */
    public static Request.Builder requestUrl(Request.Builder builder, String url) {
        return builder.url(url(url));
    }
}
