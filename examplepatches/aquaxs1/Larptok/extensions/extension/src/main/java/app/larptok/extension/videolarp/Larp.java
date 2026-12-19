package app.larptok.extension.videolarp;

import org.json.JSONArray;
import org.json.JSONObject;

/** The values one video is larped with. A count of -1 or a null caption keeps TikTok's own. */
public final class Larp {
    public static final int LIKES = 0;
    public static final int COMMENTS = 1;
    public static final int SAVES = 2;
    public static final int SHARES = 3;
    public static final int KINDS = 4;

    /** AwemeStatistics' field for each kind. */
    static final String[] FIELDS = {"diggCount", "commentCount", "collectCount", "shareCount"};

    public final String aid;
    /** The larped count per kind, -1 for TikTok's own. */
    public final long[] value = {-1, -1, -1, -1};
    /** TikTok's real count when the larp was saved, so a like on top of it still counts up. */
    public final long[] base = {-1, -1, -1, -1};
    public String caption;
    /** For the Hub's list: who posted it and what it said when it was larped. */
    public String author;
    public String title;
    public long updated;

    public Larp(String aid) {
        this.aid = aid;
    }

    public boolean isEmpty() {
        for (long count : value) if (count >= 0) return false;
        return caption == null;
    }

    JSONObject toJson() throws Exception {
        JSONObject json = new JSONObject();
        json.put("aid", aid);
        JSONArray values = new JSONArray();
        JSONArray bases = new JSONArray();
        for (int i = 0; i < KINDS; i++) {
            values.put(value[i]);
            bases.put(base[i]);
        }
        json.put("value", values);
        json.put("base", bases);
        if (caption != null) json.put("caption", caption);
        if (author != null) json.put("author", author);
        if (title != null) json.put("title", title);
        json.put("updated", updated);
        return json;
    }

    static Larp fromJson(JSONObject json) {
        Larp larp = new Larp(json.optString("aid"));
        JSONArray values = json.optJSONArray("value");
        JSONArray bases = json.optJSONArray("base");
        for (int i = 0; i < KINDS; i++) {
            if (values != null) larp.value[i] = values.optLong(i, -1);
            if (bases != null) larp.base[i] = bases.optLong(i, -1);
        }
        larp.caption = json.has("caption") ? json.optString("caption") : null;
        larp.author = json.has("author") ? json.optString("author") : null;
        larp.title = json.has("title") ? json.optString("title") : null;
        larp.updated = json.optLong("updated");
        return larp;
    }
}
