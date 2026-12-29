package app.voidhack.extension.applemusic.library;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Lời TTML chính thức của Apple Music, lấy bằng phiên đăng nhập sẵn có trong app. */
public final class AppleLyricsSource {
    private static final String BASE = "https://amp-api.music.apple.com/v1/catalog/";
    private static volatile String storefront;

    private AppleLyricsSource() {}

    /** Trả về chuỗi rỗng khi Apple Music không có lời cho bài này. */
    public static String fetch(String mediaId, String title, String artist, long durationMs)
            throws IOException, JSONException {
        UnavailableCatalog catalog = new UnavailableCatalog(new AtomicBoolean());
        if (storefront == null) storefront = catalog.resolveStorefront().storefront;
        String id = mediaId != null && mediaId.matches("[1-9][0-9]{0,18}")
            ? mediaId : search(catalog, title, artist, durationMs);
        if (id == null) return "";
        // syllable-lyrics có mốc từng chữ, lyrics chỉ có mốc từng dòng.
        for (String kind : new String[]{"syllable-lyrics", "lyrics"}) {
            try {
                JSONArray data = get(catalog, BASE + storefront + "/songs/" + id + "/" + kind).optJSONArray("data");
                JSONObject first = data == null ? null : data.optJSONObject(0);
                JSONObject attributes = first == null ? null : first.optJSONObject("attributes");
                String ttml = attributes == null ? "" : attributes.optString("ttml", "");
                if (!ttml.isEmpty()) return ttml;
            } catch (LibraryDaap.Failure failure) {
                if (failure.kind != LibraryDaap.Kind.HTTP || failure.status != 404) throw failure;
            }
        }
        return "";
    }

    /** Album của bài có Animated art không; null nếu không xác định được bài. */
    public static Boolean hasAnimatedArt(String mediaId, String title, String artist, long durationMs)
            throws IOException, JSONException {
        UnavailableCatalog catalog = new UnavailableCatalog(new AtomicBoolean());
        if (storefront == null) storefront = catalog.resolveStorefront().storefront;
        String id = mediaId != null && mediaId.matches("[1-9][0-9]{0,18}")
            ? mediaId : search(catalog, title, artist, durationMs);
        if (id == null) return null;
        JSONObject root = get(catalog, BASE + storefront + "/songs/" + id + "?include=albums&extend=editorialVideo");
        JSONObject albums = root.getJSONArray("data").getJSONObject(0)
            .getJSONObject("relationships").getJSONObject("albums");
        JSONObject attributes = albums.getJSONArray("data").getJSONObject(0).optJSONObject("attributes");
        JSONObject video = attributes == null ? null : attributes.optJSONObject("editorialVideo");
        if (video == null) return false;
        for (String key : new String[] {"motionDetailTall", "motionDetailSquare",
                "motionTallVideo3x4", "motionSquareVideo1x1"})
            if (video.has(key)) return true;
        return false;
    }

    /** Phân tích âm thanh của Apple (bpm, key, beats); null nếu Apple không có cho bài này. */
    public static JSONObject analysis(String mediaId, String title, String artist, long durationMs)
            throws IOException, JSONException {
        UnavailableCatalog catalog = new UnavailableCatalog(new AtomicBoolean());
        if (storefront == null) storefront = catalog.resolveStorefront().storefront;
        String id = mediaId != null && mediaId.matches("[1-9][0-9]{0,18}")
            ? mediaId : search(catalog, title, artist, durationMs);
        if (id == null) return null;
        JSONObject root;
        try {
            root = get(catalog, BASE + storefront + "/songs/" + id + "?include=audio-analysis");
        } catch (LibraryDaap.Failure failure) {
            if (failure.kind != LibraryDaap.Kind.HTTP || failure.status != 404) throw failure;
            return null;
        }
        JSONObject song = first(root);
        JSONObject relationships = song == null ? null : song.optJSONObject("relationships");
        JSONObject analysis = first(relationships == null ? null : relationships.optJSONObject("audio-analysis"));
        return analysis == null ? null : analysis.optJSONObject("attributes");
    }

    private static JSONObject first(JSONObject parent) {
        JSONArray data = parent == null ? null : parent.optJSONArray("data");
        return data == null ? null : data.optJSONObject(0);
    }

    // Chỉ nhận kết quả trùng tên và lệch không quá 3 giây, tránh lấy nhầm lời.
    private static String search(UnavailableCatalog catalog, String title, String artist, long durationMs)
            throws IOException, JSONException {
        if (durationMs <= 0) return null;
        JSONObject root = get(catalog, BASE + storefront + "/search?types=songs&limit=10&term="
            + URLEncoder.encode(title + " " + artist, "UTF-8"));
        for (UnavailableModels.ReplacementOption option : UnavailableCatalog.parseSearchResponse(root, false)) {
            JSONObject item = find(root, option.catalogId);
            JSONObject a = item == null ? null : item.optJSONObject("attributes");
            if (a != null && a.optString("name").equalsIgnoreCase(title)
                    && Math.abs(a.optLong("durationInMillis") - durationMs) <= 3000) return option.catalogId;
        }
        return null;
    }

    private static JSONObject find(JSONObject root, String id) throws JSONException {
        JSONArray data = root.getJSONObject("results").getJSONObject("songs").getJSONArray("data");
        for (int i = 0; i < data.length(); i++)
            if (id.equals(data.getJSONObject(i).optString("id"))) return data.getJSONObject(i);
        return null;
    }

    private static JSONObject get(UnavailableCatalog catalog, String url) throws IOException, JSONException {
        return new JSONObject(new String(catalog.ampGet("lyrics", url), StandardCharsets.UTF_8));
    }
}
