/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import org.json.JSONException;
import org.json.JSONObject;

final class WebSessionIdentity {
    static final String URL = RedditWeb.OAUTH_BASE + "/api/me.json";

    private WebSessionIdentity() {}
    static String name(String body) {
        if (body == null) return null;
        try {
            JSONObject data = new JSONObject(body).optJSONObject("data");
            if (data == null) return null;
            String name = data.optString("name", "");
            return name.isEmpty() ? null : name;
        } catch (JSONException error) {
            return null;
        }
    }
}
