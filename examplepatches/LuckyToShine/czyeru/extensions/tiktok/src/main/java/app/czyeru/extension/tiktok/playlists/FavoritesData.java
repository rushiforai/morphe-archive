package app.czyeru.extension.tiktok.playlists;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import app.czyeru.extension.tiktok.comment.CommentExport;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;

/** What the export and the duplicates list take from a scan. */
final class FavoritesData {
    private FavoritesData() {
    }

    static List<String> names(FavoritesLibrary.Index index, FavoritesLibrary.Video video) {
        List<String> names = new ArrayList<>();
        for (String id : video.collections) {
            String name = index.collections.get(id);
            names.add(name == null || name.isEmpty() ? id : name);
        }
        return names;
    }

    static List<FavoritesLibrary.Video> duplicates(FavoritesLibrary.Index index) {
        List<FavoritesLibrary.Video> found = new ArrayList<>();
        for (FavoritesLibrary.Video video : index.videos.values()) {
            if (video.collections.size() > 1) found.add(video);
        }
        return found;
    }

    /** Starts with a byte order mark so a spreadsheet reads emoji right. */
    static String toCsv(FavoritesLibrary.Index index) {
        StringBuilder out = new StringBuilder("\uFEFFlink,creator,description,collections\r\n");
        for (FavoritesLibrary.Video video : index.videos.values()) {
            CommentExport.appendField(out, video.link()).append(',');
            CommentExport.appendField(out, video.creator).append(',');
            CommentExport.appendField(out, video.description).append(',');
            CommentExport.appendField(out, String.join("; ", names(index, video))).append("\r\n");
        }
        return out.toString();
    }

    static String toJson(FavoritesLibrary.Index index) throws JSONException {
        JSONArray videos = new JSONArray();
        for (FavoritesLibrary.Video video : index.videos.values()) {
            videos.put(new JSONObject().put("link", video.link()).put("creator", video.creator)
                    .put("description", video.description)
                    .put("collections", new JSONArray(names(index, video))));
        }
        return new JSONObject().put("scanned_at", index.time).put("videos", videos).toString(2);
    }
}
