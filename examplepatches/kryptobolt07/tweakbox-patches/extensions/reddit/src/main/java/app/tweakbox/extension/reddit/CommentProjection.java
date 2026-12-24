package app.tweakbox.extension.reddit;
import static app.tweakbox.extension.reddit.DetailedComments.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class CommentProjection {
    private CommentProjection() {}

    /**
     * Pure merge combining SubmittedComments or SavedComments, LiveCommentsByIds, PostsByIds, SearchComments parent lookup,
     * parent LiveCommentsByIds, and any locally known parent IDs.
     */
    static Map<String, Entry> merge(JSONObject submittedData, String authorHint, JSONObject liveCommentsData,
                                    JSONObject postsData, JSONObject searchCommentsData,
                                    JSONObject parentCommentsData, Map<String, String> knownParents) {
        Map<String, Entry> out = new LinkedHashMap<>();
        JSONArray edges = commentEdges(submittedData);
        if (edges == null || edges.length() == 0) return out;

        Map<String, JSONObject> liveById = indexById(liveCommentsData, "commentsByIds");
        Map<String, JSONObject> postsById = indexById(postsData, "postsInfoByIds");
        Map<String, JSONObject> searchById = indexSearchComments(searchCommentsData);
        Map<String, JSONObject> parentById = indexById(parentCommentsData, "commentsByIds");

        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String id = node.optString("id", "");
            if (id.isEmpty()) continue;

            JSONObject live = liveById.get(id);
            JSONObject postInfo = node.optJSONObject("postInfo");
            String postId = postInfo == null ? "" : postInfo.optString("id", "");
            JSONObject post = postsById.get(postId);
            JSONObject search = searchById.get(id);

            String permalink = live == null ? null : nullableString(live, "permalink");
            String subreddit = firstNonEmpty(
                    subredditName(post),
                    subredditName(postInfo),
                    search != null ? subredditName(search.optJSONObject("postInfo")) : null,
                    CommentCommunities.fromPermalink(permalink));
            String subredditIcon = firstNonEmpty(
                    subredditIcon(post),
                    search != null ? subredditIcon(search.optJSONObject("postInfo")) : null);

            String author = firstNonEmpty(
                    authorName(live),
                    authorName(search),
                    authorHint);

            String postAuthor = authorName(post);
            boolean isOP = (live != null && live.optBoolean("isOP", false))
                    || (search != null && search.optBoolean("isOP", false))
                    || (author != null && postAuthor != null && !"[deleted]".equals(postAuthor)
                        && author.equalsIgnoreCase(postAuthor));

            String parentId = knownParents == null ? null : knownParents.get(id);
            if ((parentId == null || parentId.isEmpty()) && search != null) {
                JSONObject parentObj = search.optJSONObject("parent");
                if (parentObj != null) {
                    parentId = parentObj.optString("id", null);
                } else if (postId != null && postId.startsWith("t3_")) {
                    // In Reddit's GraphQL schema Comment.parent is nullable Comment: null means top-level reply to the post.
                    parentId = postId;
                }
            }
            if (parentId != null && parentId.isEmpty()) parentId = null;

            String parentAuthor = resolveParentAuthor(parentId, parentById, post);
            // Top-level comments on posts display "author commented · time" rather than "replied to <postAuthor>".
            if (parentId != null && parentId.startsWith("t3_")) {
                parentAuthor = null;
            }

            JSONObject liveContent = live == null ? null : live.optJSONObject("content");
            JSONObject nodeContent = node.optJSONObject("content");
            String bodyMarkdown = firstNonEmpty(
                    nullableString(liveContent, "markdown"),
                    nullableString(liveContent, "preview"),
                    nullableString(nodeContent, "markdown"),
                    nullableString(nodeContent, "preview"));

            MediaPreview media = extractMediaPreview(liveContent);
            if (media == null) media = extractMediaPreview(nodeContent);

            boolean hasScore = (live != null && !live.isNull("score")) || !node.isNull("score");
            int score = live != null && !live.isNull("score") ? live.optInt("score", 0)
                    : node.optInt("score", 0);
            String voteState = firstNonEmpty(
                    live == null ? null : nullableString(live, "voteState"),
                    nullableString(node, "voteState"),
                    "NONE");
            boolean archived = live != null ? live.optBoolean("isArchived", false)
                    : node.optBoolean("isArchived", false);
            boolean locked = live != null ? live.optBoolean("isLocked", false)
                    : node.optBoolean("isLocked", false);
            boolean saved = live != null ? live.optBoolean("isSaved", false) : submittedData.has("identity");

            out.put(id, new Entry(id, postId, author, parentId, parentAuthor, subreddit, subredditIcon,
                    bodyMarkdown,
                    media == null ? null : media.url,
                    media == null ? MediaKind.NONE : media.kind,
                    media == null ? 0 : media.width,
                    media == null ? 0 : media.height,
                    media == null ? 0 : media.count,
                    permalink, score, hasScore, voteState, archived, locked, saved, isOP));
        }
        return out;
    }

    private static String resolveParentAuthor(String parentId, Map<String, JSONObject> parentById, JSONObject post) {
        if (parentId == null || parentId.isEmpty()) return null;
        if (parentId.startsWith("t1_")) {
            JSONObject parent = parentById.get(parentId);
            if (parent == null) return null;
            if (parent.optBoolean("isRemoved", false) || parent.optBoolean("isAdminTakedown", false)) {
                return "[deleted]";
            }
            JSONObject info = parent.optJSONObject("authorInfo");
            if (info == null) return "[deleted]";
            String type = info.optString("__typename", "");
            if ("DeletedRedditor".equals(type) || "UnavailableRedditor".equals(type)) return "[deleted]";
            String name = nullableString(info, "name");
            if (name == null || name.isEmpty() || "[deleted]".equalsIgnoreCase(name)
                    || "[removed]".equalsIgnoreCase(name)) {
                return "[deleted]";
            }
            return name;
        }
        if (parentId.startsWith("t3_") && post != null) {
            if (post.optBoolean("isRemoved", false)) return "[deleted]";
            String postAuthor = authorName(post);
            if (postAuthor != null && !postAuthor.isEmpty()) return postAuthor;
        }
        return null;
    }

    static void collectIds(JSONObject data, List<String> commentIds, Set<String> postIds) {
        JSONArray edges = commentEdges(data);
        if (edges == null) return;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String id = node.optString("id", "");
            if (id.startsWith("t1_") && !commentIds.contains(id)) commentIds.add(id);
            JSONObject post = node.optJSONObject("postInfo");
            String postId = post == null ? "" : post.optString("id", "");
            if (postId.startsWith("t3_")) postIds.add(postId);
        }
    }

    static Set<String> collectParentCommentIds(List<String> commentIds, JSONObject searchData,
                                                       Map<String, String> knownParents) {
        Set<String> target = new LinkedHashSet<>();
        Set<String> pageSet = new LinkedHashSet<>(commentIds);
        if (knownParents != null) {
            for (Map.Entry<String, String> e : knownParents.entrySet()) {
                if (pageSet.contains(e.getKey()) && e.getValue() != null && e.getValue().startsWith("t1_")) {
                    target.add(e.getValue());
                }
            }
        }
        Map<String, JSONObject> searchById = indexSearchComments(searchData);
        for (String id : commentIds) {
            JSONObject search = searchById.get(id);
            if (search == null) continue;
            JSONObject parent = search.optJSONObject("parent");
            String parentId = parent == null ? "" : parent.optString("id", "");
            if (parentId.startsWith("t1_")) target.add(parentId);
        }
        return target;
    }

    private static JSONArray commentEdges(JSONObject data) {
        if (data == null) return null;
        JSONObject redditor = data.optJSONObject("redditorInfoByName");
        JSONObject identity = data.optJSONObject("identity");
        JSONObject comments = redditor != null ? redditor.optJSONObject("comments")
                : identity == null ? null : identity.optJSONObject("savedComments");
        return comments == null ? null : comments.optJSONArray("edges");
    }

    static Map<String, JSONObject> indexById(JSONObject data, String arrayField) {
        Map<String, JSONObject> map = new HashMap<>();
        JSONArray array = data == null ? null : data.optJSONArray(arrayField);
        if (array == null) return map;
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "");
            if (!id.isEmpty()) map.put(id, item);
        }
        return map;
    }

    static Map<String, JSONObject> indexSearchComments(JSONObject data) {
        Map<String, JSONObject> map = new HashMap<>();
        if (data == null) return map;
        JSONObject search = data.optJSONObject("search");
        JSONObject general = search == null ? null : search.optJSONObject("general");
        JSONObject comments = general == null ? null : general.optJSONObject("comments");
        JSONArray edges = comments == null ? null : comments.optJSONArray("edges");
        if (edges == null) return map;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String id = node.optString("id", "");
            if (!id.isEmpty()) map.put(id, node);
        }
        return map;
    }

    private static String subredditName(JSONObject post) {
        if (post == null) return null;
        JSONObject sub = post.optJSONObject("subreddit");
        if (sub == null) return null;
        String name = firstNonEmpty(nullableString(sub, "name"), nullableString(sub, "prefixedName"));
        if (name == null || name.isEmpty()) return null;
        return CommentMarkdown.stripSubredditPrefix(name);
    }

    static String subredditFromPermalink(String permalink) {
        if (permalink == null || permalink.isEmpty()) return null;
        int idx = permalink.indexOf("/r/");
        if (idx < 0) return null;
        int start = idx + 3;
        int end = permalink.indexOf('/', start);
        String name = end < 0 ? permalink.substring(start) : permalink.substring(start, end);
        return name.isEmpty() ? null : name;
    }

    private static String subredditIcon(JSONObject post) {
        if (post == null) return null;
        JSONObject sub = post.optJSONObject("subreddit");
        JSONObject styles = sub == null ? null : sub.optJSONObject("styles");
        if (styles == null) return null;
        String icon = ActivityCards.sanitizeRedditUrl(styles.optString("icon", ""));
        if (icon.isEmpty()) {
            JSONObject legacy = styles.optJSONObject("legacyIcon");
            if (legacy != null) icon = ActivityCards.sanitizeRedditUrl(legacy.optString("url", ""));
        }
        return icon.isEmpty() ? null : icon;
    }

    private static String authorName(JSONObject item) {
        if (item == null) return null;
        JSONObject info = item.optJSONObject("authorInfo");
        if (info == null) return null;
        String type = info.optString("__typename", "");
        if ("DeletedRedditor".equals(type) || "UnavailableRedditor".equals(type)) return "[deleted]";
        return nullableString(info, "name");
    }

    /** Returns a compact overlay badge label for GIF/video/multi-image comments, or null for a single image. */
    static String mediaBadgeLabel(MediaKind kind, int count) {
        String extra = count > 1 ? "+" + (count - 1) : null;
        if (kind == MediaKind.GIF) return extra == null ? "GIF" : "GIF · " + extra;
        if (kind == MediaKind.VIDEO) return extra == null ? "VIDEO" : "VIDEO · " + extra;
        return extra;
    }

    /** Computes a bounded display height in pixels preserving natural media aspect ratio. */
    static int computeMediaHeight(int width, int height, int targetWidthPx, int minHeightPx, int maxHeightPx,
                                  int fallbackHeightPx) {
        if (width <= 0 || height <= 0 || targetWidthPx <= 0) return fallbackHeightPx;
        int scaled = Math.round((float) targetWidthPx * (float) height / (float) width);
        if (scaled < minHeightPx) return minHeightPx;
        return Math.min(scaled, maxHeightPx);
    }

    /** True when the media aspect ratio is extreme enough that FIT_CENTER avoids ugly cropping. */
    static boolean shouldFitCenter(int width, int height) {
        if (width <= 0 || height <= 0) return false;
        float ratio = (float) width / (float) height;
        return ratio < 0.85f || ratio > 2.0f;
    }

    private static MediaPreview extractMediaPreview(JSONObject content) {
        if (content == null) return null;
        JSONArray mediaList = content.optJSONArray("richtextMedia");
        if (mediaList == null || mediaList.length() == 0) return null;
        MediaPreview first = null;
        int validCount = 0;
        for (int i = 0; i < mediaList.length(); i++) {
            JSONObject asset = mediaList.optJSONObject(i);
            if (asset == null) continue;
            MediaPreview candidate = parseMediaAsset(asset);
            if (candidate == null) continue;
            validCount++;
            if (first == null) first = candidate;
        }
        if (first == null) return null;
        return new MediaPreview(first.url, first.width, first.height, first.kind, validCount);
    }

    private static MediaPreview parseMediaAsset(JSONObject asset) {
        String type = asset.optString("__typename", "");
        int width = asset.optInt("width", 0);
        int height = asset.optInt("height", 0);

        if ("VideoAsset".equals(type) || asset.has("still")) {
            JSONObject still = asset.optJSONObject("still");
            JSONObject stillContent = still == null ? null : still.optJSONObject("content");
            if (stillContent != null) {
                String thumb = ActivityCards.sanitizeRedditUrl(stillContent.optString("url", ""));
                if (!thumb.isEmpty()) {
                    JSONObject dim = stillContent.optJSONObject("dimensions");
                    int w = dim != null ? dim.optInt("width", width) : width;
                    int h = dim != null ? dim.optInt("height", height) : height;
                    return new MediaPreview(thumb, w, h, MediaKind.VIDEO, 1);
                }
            }
            return null;
        }

        boolean isGif = "AnimatedImageAsset".equals(type);
        if (isGif) {
            String direct = ActivityCards.sanitizeRedditUrl(asset.optString("url", ""));
            if (!direct.isEmpty()) {
                return new MediaPreview(direct, width, height, MediaKind.GIF, 1);
            }
        }

        // Prefer appropriately sized previews for smooth profile scrolling, falling back to original URL.
        String[] keys = new String[]{"xlarge", "xxlarge", "large", "medium", "small"};
        for (String key : keys) {
            JSONObject preview = asset.optJSONObject(key);
            if (preview == null) continue;
            String url = ActivityCards.sanitizeRedditUrl(preview.optString("url", ""));
            if (!url.isEmpty()) {
                JSONObject dim = preview.optJSONObject("dimensions");
                int w = dim != null ? dim.optInt("width", width) : width;
                int h = dim != null ? dim.optInt("height", height) : height;
                return new MediaPreview(url, w, h, isGif ? MediaKind.GIF : MediaKind.IMAGE, 1);
            }
        }

        String direct = ActivityCards.sanitizeRedditUrl(asset.optString("url", ""));
        if (!direct.isEmpty()) {
            return new MediaPreview(direct, width, height, isGif ? MediaKind.GIF : MediaKind.IMAGE, 1);
        }
        return null;
    }

    static String nullableString(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return null;
        String value = obj.optString(key, "");
        return value.isEmpty() ? null : value;
    }

    static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.isEmpty()) return v;
        }
        return null;
    }

    static String asString(Object value) {
        return value instanceof String ? (String) value : "";
    }
}
