/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.shared;

import org.json.JSONArray;
import org.json.JSONObject;

public final class RedditListings {
    private RedditListings() {
    }

    public static JSONObject listing(JSONArray children, String after) throws Exception {
        JSONObject data = new JSONObject().put("children", children)
                .put("after", after == null ? JSONObject.NULL : after)
                .put("before", JSONObject.NULL).put("modhash", "");
        return new JSONObject().put("kind", "Listing").put("data", data);
    }
}
