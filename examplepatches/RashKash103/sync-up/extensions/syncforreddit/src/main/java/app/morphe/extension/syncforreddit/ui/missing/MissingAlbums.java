package app.morphe.extension.syncforreddit.ui.missing;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Says why a Reddit gallery opened empty, where Sync says "Error loading album".
 *
 * <p>Reddit strips a removed post's pictures: the post keeps its {@code reddit.com/gallery/}
 * address and arrives with no {@code gallery_data} and no {@code media_metadata}, so Sync's
 * album has nothing to show. What Reddit does still send is {@code removed_by_category}, which
 * says who took it away. The album's own answer is read here as Sync reads it, on Volley's
 * thread, and the reason is kept for the moment the album asks for its words.
 *
 * @noinspection unused
 */
public final class MissingAlbums {
    private MissingAlbums() {}

    private static final Pattern POST_ID =
            Pattern.compile("/(?:gallery|comments)/([A-Za-z0-9]+)");

    private static final int KEPT = 20;

    private static final Map<String, String> WHY = new LinkedHashMap<String, String>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT;
        }
    };

    /** Called with the album's answer from Reddit, before Sync parses it. */
    public static void read(@Nullable String response) {
        if (response == null || !response.contains("removed_by_category")) {
            return;
        }
        try {
            JSONObject post = new JSONObject(response).getJSONObject("data")
                    .getJSONArray("children").getJSONObject(0).getJSONObject("data");
            if (hasPictures(post)) {
                return;
            }
            String why = wordsFor(post.optString("removed_by_category", ""));
            String id = post.optString("id", "");
            if (why == null || id.isEmpty()) {
                return;
            }
            synchronized (WHY) {
                WHY.put(id, why);
            }
            Logger.printInfo(() -> "missing media: album " + id + " -> " + why);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "missing media: could not read an album: " + ex);
        }
    }

    /**
     * @param album Sync's album screen, whose address is the {@code url_content} it was opened
     *              with.
     * @return What the album should say in place of Sync's words.
     */
    public static String wording(Activity album, String sync) {
        String url;
        try {
            url = album.getIntent().getStringExtra("url_content");
        } catch (Throwable ex) {
            return sync;
        }
        if (url == null) {
            return sync;
        }
        Matcher matcher = POST_ID.matcher(url);
        if (!matcher.find()) {
            return sync;
        }
        String why;
        synchronized (WHY) {
            why = WHY.get(matcher.group(1));
        }
        return why == null ? sync : why;
    }

    private static boolean hasPictures(JSONObject post) {
        JSONObject meta = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        return meta != null && meta.length() > 0 && items != null && items.length() > 0;
    }

    @Nullable
    static String wordsFor(String category) {
        switch (category) {
            case "moderator":
                return "Removed by a moderator";
            case "deleted":
            case "author":
                return "Deleted by its author";
            case "automod_filtered":
                return "Held by AutoModerator";
            case "copyright_takedown":
                return "Removed for copyright";
            case "reddit":
            case "anti_evil_ops":
            case "content_takedown":
            case "community_ops":
                return "Removed by Reddit";
            default:
                return category.isEmpty() ? null : "Removed from Reddit";
        }
    }
}
