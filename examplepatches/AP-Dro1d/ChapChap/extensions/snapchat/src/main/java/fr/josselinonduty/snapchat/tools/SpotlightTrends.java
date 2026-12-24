package fr.josselinonduty.snapchat.tools;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Native Spotlight trending reader. Ports the Krainium/Snapchat-Downloader idea (read Snapchat's
 * public share page and extract the direct CDN video URL + caption) to the current snapchat.com
 * frontend, which ships the trending rail as JSON-LD plus Next.js RSC "upNext" payloads instead of
 * the old __NEXT_DATA__ spotlightFeed object.
 */
public final class SpotlightTrends {
    public static final String SPOTLIGHT_URL = "https://www.snapchat.com/spotlight";
    private static final int MAX_PAGE_BYTES = 3_500_000;
    private static final Pattern RSC_PUSH = Pattern.compile("self\\.__next_f\\.push\\((\\[.*?\\])\\)</script>", Pattern.DOTALL);
    private static final Pattern LD_JSON = Pattern.compile("<script[^>]+application/ld\\+json[^>]*>(.*?)</script>", Pattern.DOTALL);

    public static final class Item {
        public final String id;
        public final String snapId;
        public final String videoUrl;
        public final String caption;
        public final String title;
        public final String creator;
        public final String username;
        public final long uploadMs;
        public final long viewCount;

        Item(String id, String snapId, String videoUrl, String caption, String title,
             String creator, String username, long uploadMs, long viewCount) {
            this.id = id == null ? "" : id;
            this.snapId = snapId == null ? "" : snapId;
            this.videoUrl = videoUrl == null ? "" : videoUrl;
            this.caption = caption == null ? "" : caption;
            this.title = title == null ? "" : title;
            this.creator = creator == null ? "" : creator;
            this.username = username == null ? "" : username;
            this.uploadMs = uploadMs;
            this.viewCount = viewCount;
        }

        public boolean hasDescription() {
            return !caption.trim().isEmpty();
        }

        public String displayName() {
            if (!creator.isEmpty()) return creator;
            if (!title.isEmpty()) return title;
            if (!username.isEmpty()) return "@" + username;
            return "Spotlight";
        }
    }

    private SpotlightTrends() {}

    public static List<Item> fetchNewest(int limit) throws Exception {
        Net.Response res = Net.get(SPOTLIGHT_URL, Net.DESKTOP_UA, MAX_PAGE_BYTES, 20000);
        if (res.code != 200 || res.body == null || res.body.length == 0) {
            throw new java.io.IOException("spotlight page HTTP " + res.code);
        }
        List<Item> out = parse(res.text());
        Collections.sort(out, new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                return Long.compare(b.uploadMs, a.uploadMs);
            }
        });
        if (limit > 0 && out.size() > limit) return new ArrayList<>(out.subList(0, limit));
        return out;
    }

    /** Parses RSC upNext items plus JSON-LD fallback; package-visible for tests. */
    public static List<Item> parse(String html) {
        List<Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (html == null) return out;
        String payload = rscPayload(html);
        if (!payload.isEmpty()) parseUpNext(payload, out, seen);
        if (out.isEmpty()) parseJsonLd(html, out, seen);
        return out;
    }

    private static String rscPayload(String html) {
        StringBuilder sb = new StringBuilder();
        Matcher m = RSC_PUSH.matcher(html);
        while (m.find()) {
            try {
                JSONArray arr = new JSONArray(m.group(1));
                if (arr.length() > 1) {
                    Object chunk = arr.opt(1);
                    if (chunk instanceof String) sb.append((String) chunk);
                }
            } catch (Throwable ignored) {
            }
        }
        return sb.toString();
    }

    private static void parseUpNext(String payload, List<Item> out, Set<String> seen) {
        int from = 0;
        while (true) {
            int key = payload.indexOf("\"upNext\"", from);
            if (key < 0) break;
            from = key + 8;
            int colon = payload.indexOf(':', from);
            if (colon < 0) break;
            int open = payload.indexOf('{', colon + 1);
            if (open < 0) break;
            int close = matchingBrace(payload, open);
            if (close < 0) break;
            try {
                JSONObject up = new JSONObject(payload.substring(open, close + 1));
                JSONArray items = up.optJSONArray("items");
                if (items != null) {
                    for (int i = 0; i < items.length(); i++) {
                        Item item = itemFrom(items.optJSONObject(i));
                        if (item != null) {
                            String keyId = item.id.isEmpty() ? item.snapId : item.id;
                            if (seen.add(keyId)) out.add(item);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            from = close + 1;
        }
    }

    private static int matchingBrace(String s, int open) {
        int depth = 0;
        boolean inString = false;
        boolean escape = false;
        for (int i = open; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inString) {
                if (escape) escape = false;
                else if (c == '\\') escape = true;
                else if (c == '"') inString = false;
                continue;
            }
            if (c == '"') inString = true;
            else if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private static Item itemFrom(JSONObject item) {
        if (item == null) return null;
        JSONObject video = item.optJSONObject("video");
        JSONObject tile = item.optJSONObject("tile");
        if (video == null && tile == null) return null;
        String videoUrl = cleanUrl(video == null ? "" : video.optString("videoUrl", ""));
        if (videoUrl.isEmpty() && tile != null) videoUrl = cleanUrl(tile.optString("videoUrl", ""));
        if (videoUrl.isEmpty()) return null;
        String id = video == null ? "" : video.optString("id", "");
        if (id.isEmpty() && tile != null) id = tile.optString("id", "");
        String snapId = video == null ? "" : video.optString("rawSnapId", "");
        if (snapId.isEmpty() && tile != null) snapId = tile.optString("snapId", "");
        if (id.isEmpty()) id = snapId;
        if (id.isEmpty()) id = videoUrl;
        String caption = firstReal(video == null ? "" : video.optString("caption", ""),
                tile == null ? "" : tile.optString("description", ""),
                video == null ? "" : video.optString("description", ""));
        String title = tile == null ? "" : tile.optString("title", "");
        String creator = video == null ? "" : video.optString("creatorName", "");
        if (creator.isEmpty() && tile != null) creator = tile.optString("creatorName", "");
        String user = video == null ? "" : video.optString("postingUsername", "");
        long ts = video == null ? 0L : video.optLong("uploadTimestampMs", 0L);
        if (ts <= 0L && tile != null) ts = tile.optLong("uploadTimestampMs", 0L);
        long views = video == null ? 0L : video.optLong("viewCount", 0L);
        if (views <= 0L && tile != null) views = tile.optLong("viewCount", 0L);
        return new Item(id, snapId, videoUrl, caption, title, creator, user, ts, views);
    }

    /**
     * Clean (no Snapchat logo/username overlay) rendition used by wildsouleast/snapchat-video-downloader:
     * the ".27." Bolt/CDN file is the watermarked spotlight share; swapping it to ".1034." and dropping
     * the "?mo=...SpotlightSharing" query yields the same video without that overlay (480p).
     * Returns null when the URL does not use the ".27." rendition.
     */
    public static String cleanVideoUrl(String videoUrl) {
        if (videoUrl == null) return null;
        String u = videoUrl.trim();
        if (u.isEmpty()) return null;
        int q = u.indexOf('?');
        String base = q >= 0 ? u.substring(0, q) : u;
        if (!base.startsWith("https://") || !base.contains(".27.")) return null;
        return base.replace(".27.", ".1034.");
    }

    private static String cleanUrl(String s) {
        if (s == null) return "";
        String u = s.trim();
        if (u.equals("$undefined") || u.equals("null")) return "";
        return u;
    }

    private static String firstReal(String... values) {
        for (String v : values) {
            if (v == null) continue;
            String t = v.trim();
            if (t.isEmpty() || t.equals("$undefined") || t.equals("null")) continue;
            return t;
        }
        return "";
    }

    private static void parseJsonLd(String html, List<Item> out, Set<String> seen) {
        Matcher m = LD_JSON.matcher(html);
        while (m.find()) {
            try {
                Object root = new org.json.JSONTokener(m.group(1)).nextValue();
                collectLd(root, out, seen);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectLd(Object node, List<Item> out, Set<String> seen) {
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) collectLd(arr.opt(i), out, seen);
            return;
        }
        if (!(node instanceof JSONObject)) return;
        JSONObject obj = (JSONObject) node;
        String type = obj.optString("@type", "");
        if (type.toLowerCase(Locale.ROOT).contains("videoobject")) {
            String url = cleanUrl(obj.optString("contentUrl", ""));
            if (url.isEmpty()) url = cleanUrl(obj.optString("videoUrl", ""));
            String page = cleanUrl(obj.optString("url", ""));
            String id = page.isEmpty() ? url : page;
            if (!url.isEmpty() && seen.add(id)) {
                String desc = firstReal(obj.optString("description", ""));
                String name = obj.optString("name", "");
                String creator = "";
                Object author = obj.opt("author");
                if (author instanceof JSONObject) creator = ((JSONObject) author).optString("name", "");
                else if (author instanceof String) creator = (String) author;
                long ts = parseIsoMs(obj.optString("uploadDate", ""));
                out.add(new Item(id, id, url, desc, name, creator, "", ts, 0L));
            }
        }
        JSONObject graph = obj.optJSONObject("@graph");
        if (graph != null) collectLd(graph, out, seen);
    }

    private static long parseIsoMs(String iso) {
        if (iso == null) return 0L;
        String s = iso.trim().replace("Z", "+00:00");
        int dot = s.indexOf('.');
        if (dot > 0) {
            int tz = s.indexOf('+', dot);
            if (tz < 0) tz = s.indexOf('-', dot);
            s = tz > 0 ? s.substring(0, dot) + s.substring(tz) : s.substring(0, dot);
        }
        try {
            return new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
                    .parse(s).getTime();
        } catch (Throwable ignored) {
        }
        return 0L;
    }
}
