package io.github.jordanwoodson.extension.shared.kick;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.StreamFilter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * Hide streams on Kick: leaves the streams, videos, clips and category tiles that the Lurk settings hide out of the
 * lists Kick's API answers with, before the app sees them ({@link KickHttp}). A list is any array in an answer to one
 * of {@link #LISTS}. What isn't one of those keeps everything: Following, a channel's own videos and clips, the
 * channels and categories a search finds, and a single stream or channel.
 */
final class KickStreams {
    /**
     * Home and Browse (streams, featured streams, clips, categories), Home's recommendations with an account, a
     * category page's clips (its streams are /livestreams?category_id=) and search.
     */
    private static final Pattern LISTS = Pattern.compile("/api/v1/(?:livestreams(?:/featured)?|clips"
            + "|recommendations/(?:livestreams(?:/list)?|categories)|categories/top|subcategories"
            + "|categories/[0-9]+/clips|search(?:/enriched)?)/?");
    /** The lists of categories: Home's and Browse's tiles. Search keeps its own, so a hidden category can be opened. */
    private static final Pattern CATEGORY_LISTS =
            Pattern.compile("/api/v1/(?:recommendations/categories|categories/top|subcategories)/?");
    private static final Pattern CATEGORY_CLIPS = Pattern.compile("/api/v1/categories/[0-9]+/clips/?");
    /** An answer nests its lists two objects deep at most ({"data": {"livestreams": [...]}}); a bit more is fine. */
    private static final int DEPTH = 6;

    private final boolean categoryList;
    private final boolean ownCategory;
    private int removed;

    private KickStreams(boolean categoryList, boolean ownCategory) {
        this.categoryList = categoryList;
        this.ownCategory = ownCategory;
    }

    /** Whether the path on Kick's API answers with a list that Hide streams covers. */
    static boolean isList(String path) {
        return LISTS.matcher(path).matches();
    }

    /**
     * The answer without what is hidden, or null when nothing in it is.
     *
     * @param oneCategory the request asks for one category's streams: that page was opened on purpose, so the
     *                    category itself hides nothing there
     */
    static String filter(String path, boolean oneCategory, String json) throws JSONException {
        Object answer = new JSONTokener(json).nextValue();
        KickStreams filter = new KickStreams(CATEGORY_LISTS.matcher(path).matches(),
                oneCategory || CATEGORY_CLIPS.matcher(path).matches());
        Object left = filter.without(answer, 0);
        return filter.removed == 0 ? null : left.toString();
    }

    private Object without(Object value, int depth) throws JSONException {
        if (depth > DEPTH) return value;
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            List<String> keys = new ArrayList<>();
            for (Iterator<String> all = object.keys(); all.hasNext(); ) keys.add(all.next());
            for (String key : keys) {
                Object inner = object.get(key);
                Object left = without(inner, depth + 1);
                if (left != inner) object.put(key, left);
            }
            return object;
        }
        if (!(value instanceof JSONArray)) return value;
        JSONArray array = (JSONArray) value;
        JSONArray left = new JSONArray();
        for (int i = 0; i < array.length(); i++) {
            Object item = array.get(i);
            if (item instanceof JSONObject && hidden((JSONObject) item)) removed++;
            else left.put(without(item, depth + 1));
        }
        return left.length() == array.length() ? array : left;
    }

    /**
     * A stream, video or clip has a title and its channel, as an object or (search suggestions) as its slug beside
     * the title. A category has a name and a slug, and no title.
     */
    private boolean hidden(JSONObject item) {
        String title = text(item, "title");
        JSONObject channel = item.optJSONObject("channel");
        String slug = text(item, "slug");
        if (title == null) {
            String name = text(item, "name");
            return categoryList && channel == null && slug != null && name != null
                    && StreamFilter.hides(null, null, name, null, null);
        }
        if (channel == null && slug == null) return false;
        String login = channel == null ? slug : text(channel, "slug");
        String name = channel == null ? null : text(channel, "username");
        JSONObject category = ownCategory ? null : item.optJSONObject("category");
        if (StreamFilter.hides(login, name, category == null ? null : text(category, "name"), title,
                tags(item.optJSONArray("tags")))) {
            return true;
        }
        // Kick shows this one instead when it translates titles.
        String translated = text(item, "translated_title");
        return translated != null && StreamFilter.hides(null, null, null, translated, null);
    }

    private static List<String> tags(JSONArray array) {
        if (array == null) return null;
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object tag = array.opt(i);
            if (tag instanceof String) tags.add((String) tag);
        }
        return tags;
    }

    private static String text(JSONObject object, String key) {
        Object value = object.opt(key);
        return value instanceof String ? (String) value : null;
    }
}
