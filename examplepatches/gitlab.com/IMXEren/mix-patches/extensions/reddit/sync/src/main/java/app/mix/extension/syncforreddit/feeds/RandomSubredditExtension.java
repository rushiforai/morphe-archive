/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.feeds;

import org.json.JSONObject;

/**
 * Fixes the random subreddit button by fetching from an alternative API.
 *
 * @noinspection unused
 */
public class RandomSubredditExtension {
    public static String parseRandomResponse(byte[] data) {
        try {
            String responseBody = new String(data, "UTF-8");
            JSONObject json = new JSONObject(responseBody);
            String urlPath = json.getString("url");
            return urlPath.replaceAll("^/r/", "").replaceAll("/$", "");
        } catch (Exception e) {
            return null;
        }
    }
}
