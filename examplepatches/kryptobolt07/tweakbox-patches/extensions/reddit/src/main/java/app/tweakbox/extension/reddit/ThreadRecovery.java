package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Finds deleted and removed comments in Reddit's own comment replies and writes the archive's text and author into
 * them, so Reddit's comment rows draw them (ADR 0019). Only the reply is changed: Reddit parses and renders it as usual.
 *
 * <p>Reddit swaps a comment's text for a placeholder when its {@code removedByCategory} is set or its author has no
 * name. A comment deleted outright arrives as a {@code DeletedComment} with no id, only its time and its place in the
 * tree. It becomes a full {@code Comment} copied from a live comment of the same reply, so every field Reddit's parser
 * expects is present.
 */
final class ThreadRecovery {
    /** Reddit's operations that carry comment trees, as sent in {@code X-APOLLO-OPERATION-NAME}. */
    static final Set<String> OPERATIONS = new HashSet<>(Arrays.asList(
            "PostComments", "GetCommentByIdWithChildren", "AdaptivePDP", "AdaptivePDPFull", "AdaptivePDPTruncated"));

    private static final String COMMENT = "Comment";
    private static final String DELETED_COMMENT = "DeletedComment";
    private static final String REDDITOR = "Redditor";
    private static final String DELETED_REDDITOR = "DeletedRedditor";

    /** One comment Reddit shows as deleted or removed. */
    static final class Gap {
        final JSONObject tree;
        final JSONObject node;
        final String id;
        final String parentId;
        final long created;

        Gap(JSONObject tree, JSONObject node, String id, String parentId, long created) {
            this.tree = tree;
            this.node = node;
            this.id = id;
            this.parentId = parentId;
            this.created = created;
        }

        boolean deletedNode() { return DELETED_COMMENT.equals(node.optString("__typename")); }
    }

    /** What one reply needs from the archive. */
    static final class Plan {
        String postId;
        final List<Gap> gaps = new ArrayList<>();
        /** A live comment with a named author, the shape for comments rebuilt from {@code DeletedComment}. */
        JSONObject template;
        final Set<String> present = new HashSet<>();
        final Set<String> ambiguous = new HashSet<>();
        final Set<String> slots = new HashSet<>();
        /** Reddit's comment lists in this reply, for replies the archive has and Reddit leaves out. */
        final List<JSONArray> forests = new ArrayList<>();
        /** The post's comment count as Reddit reports it, or -1. */
        int commentCount = -1;

        List<String> ids() {
            List<String> ids = new ArrayList<>();
            for (Gap gap : gaps) if (gap.id != null) ids.add(gap.id);
            return ids;
        }

        /** The time range of gaps without an id, as {@code {after, before}} in epoch seconds, or null. */
        long[] window() {
            long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
            for (Gap gap : gaps) {
                if (gap.id != null || gap.created <= 0) continue;
                min = Math.min(min, gap.created);
                max = Math.max(max, gap.created);
            }
            return min > max ? null : new long[]{min - 1, max + 1};
        }
    }

    private ThreadRecovery() {}

    static Plan plan(JSONObject reply) {
        Plan plan = new Plan();
        walk(reply, null, plan);
        return plan;
    }

    private static void walk(Object value, String key, Plan plan) {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            if (plan.postId == null && ("postInfoById".equals(key) || "postInfo".equals(key))) {
                String id = object.optString("id", "");
                if (id.startsWith("t3_")) {
                    plan.postId = id;
                    plan.commentCount = object.optInt("commentCount", -1);
                }
            }
            Iterator<String> keys = object.keys();
            List<String> names = new ArrayList<>();
            while (keys.hasNext()) names.add(keys.next());
            for (String name : names) {
                Object child = object.opt(name);
                if ("trees".equals(name) && child instanceof JSONArray) trees((JSONArray) child, plan);
                else walk(child, name, plan);
            }
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = 0; i < array.length(); i++) walk(array.opt(i), key, plan);
        }
    }

    private static void trees(JSONArray trees, Plan plan) {
        plan.forests.add(trees);
        for (int i = 0; i < trees.length(); i++) {
            JSONObject tree = trees.optJSONObject(i);
            JSONObject node = tree == null ? null : tree.optJSONObject("node");
            if (node == null) continue;
            String type = node.optString("__typename");
            boolean missing = isGap(node);
            if (plan.template == null && COMMENT.equals(type) && !missing && hasRedditor(node)
                    && node.optJSONObject("content") != null && !takenDown(node)) plan.template = node;
            String known = Archive.bare(text(node, "id"), "t1_");
            if (known != null) plan.present.add(known);
            if (DELETED_COMMENT.equals(type)) {
                String slot = text(tree, "parentId") + "@" + epochSeconds(text(node, "createdAt"));
                if (!plan.slots.add(slot)) plan.ambiguous.add(slot);
            }
            if (!missing || takenDown(node)) continue;
            if (known == null && COMMENT.equals(type)) continue;
            // A deleted comment has no id, but its first reply or its "more replies" row names it as parent.
            if (known == null) known = Archive.bare(childParent(trees, i), "t1_");
            String id = known == null ? null : "t1_" + known;
            plan.gaps.add(new Gap(tree, node, id, text(tree, "parentId"), epochSeconds(text(node, "createdAt"))));
        }
    }

    /** The parent id the entry after {@code index} names, when that entry is one level deeper, else null. */
    static String childParent(JSONArray trees, int index) {
        JSONObject tree = trees.optJSONObject(index), next = trees.optJSONObject(index + 1);
        if (tree == null || next == null || !tree.has("depth") || !next.has("depth")
                || next.optInt("depth") != tree.optInt("depth") + 1) return null;
        String parent = text(next, "parentId");
        return parent != null && parent.startsWith("t1_") ? parent : null;
    }

    /**
     * Adds archived comments Reddit leaves out of the thread altogether, such as deleted comments without replies,
     * under comments whose replies Reddit has sent in full. Each is placed after its parent's last reply, one level
     * deeper, and built like a {@code DeletedComment} rebuilt from the archive. {@code topLevel} allows new comments
     * on the post itself, when the reply holds the post's whole first level. Returns how many were added.
     */
    static int discover(Plan plan, List<JSONObject> records, String marker, boolean topLevel) {
        return discover(plan, records, marker, topLevel, ArchiveModel.NO_ICONS);
    }

    static int discover(Plan plan, List<JSONObject> records, String marker, boolean topLevel,
                        ArchiveModel.Icons icons) {
        if (plan.template == null || plan.postId == null || records == null || records.isEmpty()) return 0;
        List<JSONObject> sorted = new ArrayList<>(records);
        Collections.sort(sorted, (a, b) -> Long.compare(a.optLong("created_utc"), b.optLong("created_utc")));
        int added = 0;
        for (JSONArray trees : plan.forests) {
            Set<String> present = new HashSet<>();
            Set<String> partial = new HashSet<>();
            boolean wholeLevel = topLevel;
            for (int i = 0; i < trees.length(); i++) {
                JSONObject tree = trees.optJSONObject(i);
                if (tree == null) continue;
                JSONObject node = tree.optJSONObject("node");
                String id = node == null ? null : text(node, "id");
                if (id == null && node != null) id = childParent(trees, i);
                if (id != null) present.add(id.toLowerCase(Locale.US));
                if (tree.optJSONObject("more") != null) {
                    String parent = text(tree, "parentId");
                    if (parent == null) wholeLevel = false;
                    else partial.add(parent.toLowerCase(Locale.US));
                }
                if (tree.optInt("depth", 0) == 0 && text(tree, "parentId") != null) wholeLevel = false;
            }
            for (JSONObject record : sorted) {
                String bare = Archive.bare(text(record, "id"), "t1_");
                if (bare == null) continue;
                String id = "t1_" + bare.toLowerCase(Locale.US);
                String parent = record.optString("parent_id", "").toLowerCase(Locale.US);
                if (present.contains(id) || partial.contains(parent) || !allowed(record)) continue;
                if (record.has("link_id") && !plan.postId.equalsIgnoreCase(record.optString("link_id"))) continue;
                boolean post = parent.equals(plan.postId.toLowerCase(Locale.US));
                if (post ? !wholeLevel : !present.contains(parent)) continue;
                String body = record.optString("body", null);
                if (!usable(body)) continue;
                int at = post ? trees.length() : insertionPoint(trees, parent);
                if (at < 0) continue;
                int depth = post ? 0 : trees.optJSONObject(index(trees, parent)).optInt("depth", 0) + 1;
                String author = usableName(record.optString("author", null)) ? record.optString("author") : null;
                try {
                    JSONObject slot = new JSONObject().put("createdAt", iso(record.optLong("created_utc")));
                    Gap gap = new Gap(null, slot, id, post ? null : parent, record.optLong("created_utc"));
                    JSONObject tree = new JSONObject()
                            .put("childCount", 0).put("depth", depth).put("more", JSONObject.NULL)
                            .put("node", rebuild(plan.template, gap, record, body, author, marker, icons))
                            .put("parentId", post ? JSONObject.NULL : parent);
                    insert(trees, at, tree);
                    present.add(id);
                    added++;
                } catch (JSONException broken) {
                    // Leave this comment out.
                }
            }
        }
        return added;
    }

    private static int index(JSONArray trees, String id) {
        for (int i = 0; i < trees.length(); i++) {
            JSONObject node = trees.optJSONObject(i) == null ? null : trees.optJSONObject(i).optJSONObject("node");
            String own = node == null ? null : text(node, "id");
            if (own == null && node != null) own = childParent(trees, i);
            if (own != null && own.equalsIgnoreCase(id)) return i;
        }
        return -1;
    }

    /** The position after the last entry under {@code parent}, or -1. */
    private static int insertionPoint(JSONArray trees, String parent) {
        int at = index(trees, parent);
        if (at < 0) return -1;
        int depth = trees.optJSONObject(at).optInt("depth", 0);
        int end = at + 1;
        while (end < trees.length() && trees.optJSONObject(end) != null
                && trees.optJSONObject(end).optInt("depth", 0) > depth) end++;
        return end;
    }

    private static void insert(JSONArray trees, int at, JSONObject tree) throws JSONException {
        for (int i = trees.length(); i > at; i--) trees.put(i, trees.opt(i - 1));
        trees.put(at, tree);
    }

    /** Epoch seconds in Reddit's ISO form. */
    static String iso(long seconds) {
        return java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSxx")
                .format(java.time.Instant.ofEpochSecond(seconds).atOffset(java.time.ZoneOffset.UTC));
    }

    static boolean isGap(JSONObject node) {
        String type = node.optString("__typename");
        if (DELETED_COMMENT.equals(type)) return true;
        if (!COMMENT.equals(type)) return false;
        if (text(node, "removedByCategory") != null || node.optBoolean("isRemoved")) return true;
        JSONObject author = node.optJSONObject("authorInfo");
        String name = author == null ? null : text(author, "name");
        if (author == null || name == null || name.isEmpty() || isPlaceholder(name)) return true;
        if (!REDDITOR.equals(author.optString("__typename"))) return true;
        JSONObject content = node.optJSONObject("content");
        return content != null && isPlaceholder(text(content, "markdown"));
    }

    private static boolean takenDown(JSONObject node) {
        return !allowed(node);
    }

    static boolean allowed(JSONObject node) {
        String category = text(node, "removedByCategory");
        if (category == null) category = text(node, "removed_by_category");
        return !node.optBoolean("isAdminTakedown") && !node.optBoolean("is_admin_takedown")
                && (category == null || "deleted".equalsIgnoreCase(category)
                || "moderator".equalsIgnoreCase(category) || "automod_filtered".equalsIgnoreCase(category));
    }

    private static boolean hasRedditor(JSONObject node) {
        JSONObject author = node.optJSONObject("authorInfo");
        return author != null && REDDITOR.equals(author.optString("__typename"));
    }

    /**
     * Writes archive records into the gaps. {@code byId} is keyed by {@code t1_…}; {@code window} holds the post's
     * archived comments around gaps without an id. Returns how many comments changed.
     */
    static int apply(Plan plan, Map<String, JSONObject> byId, List<JSONObject> window, String marker) {
        return apply(plan, byId, window, marker, ArchiveModel.NO_ICONS);
    }

    static int apply(Plan plan, Map<String, JSONObject> byId, List<JSONObject> window, String marker,
                     ArchiveModel.Icons icons) {
        Map<String, List<JSONObject>> byTime = index(window);
        Set<String> used = new HashSet<>(plan.present);
        int changed = 0;
        for (Gap gap : plan.gaps) {
            JSONObject record = gap.id != null ? byId.get(gap.id.toLowerCase(Locale.US)) : null;
            if (gap.id == null && !plan.ambiguous.contains(gap.parentId + "@" + gap.created)) {
                record = match(byTime, gap, used, plan.postId);
            }
            if (record == null || !allowed(record) || record.isNull("body")) continue;
            String id = Archive.bare(text(record, "id"), "t1_");
            if (id == null || (gap.id != null && !gap.id.equals("t1_" + id))) continue;
            if (record.has("link_id") && plan.postId != null
                    && !plan.postId.equalsIgnoreCase(record.optString("link_id"))) continue;
            String body = usable(record.optString("body", null)) ? record.optString("body") : null;
            if (body == null) continue;
            String author = usableName(record.optString("author", null)) ? record.optString("author") : null;
            try {
                if (gap.deletedNode()) {
                    JSONObject shape = plan.template;
                    if (shape == null && gap.id != null) shape = ArchiveModel.comment(record, null, icons);
                    if (shape == null) continue;
                    gap.tree.put("node", rebuild(shape, gap, record, body, author, marker, icons));
                } else if (!restore(gap.node, plan.template, record, body, author, marker, icons)) {
                    continue;
                }
                used.add(record.optString("id"));
                changed++;
            } catch (JSONException broken) {
                // Leave this comment as Reddit sent it.
            }
        }
        return changed;
    }

    private static boolean restore(JSONObject node, JSONObject template, JSONObject record, String body,
                                   String author, String marker, ArchiveModel.Icons icons) throws JSONException {
        JSONObject info = node.optJSONObject("authorInfo");
        String name = info == null ? null : text(info, "name");
        boolean authorMissing = info == null || name == null || name.isEmpty() || isPlaceholder(name)
                || !REDDITOR.equals(info.optString("__typename"));
        JSONObject content = node.optJSONObject("content");
        if (authorMissing && author == null) return false;
        if (content == null) {
            content = ArchiveModel.content(body, true, record.optJSONObject("media_metadata"));
            node.put("content", content);
        }
        // An author can disappear while Reddit still has the current (possibly edited) text.
        String live = text(content, "markdown");
        boolean preserve = usable(live) && !node.optBoolean("isRemoved") && node.isNull("removedByCategory");
        writeBody(content, preserve ? live : body, marker, preserve ? null : record);
        clearRemoval(node);
        node.put("isLocked", true).put("isArchived", true).put("isGildable", false);
        if (author != null && authorMissing) {
            node.put("authorInfo", redditor(template, info, author, record.optString("author_fullname", null), icons));
        }
        return true;
    }

    private static JSONObject rebuild(JSONObject template, Gap gap, JSONObject record, String body, String author,
                                      String marker, ArchiveModel.Icons icons) throws JSONException {
        JSONObject node = new JSONObject(template.toString());
        node.put("__typename", COMMENT);
        node.put("id", "t1_" + Archive.bare(record.optString("id"), "t1_"));
        Object created = gap.node.opt("createdAt");
        if (created != null) node.put("createdAt", created);
        putIfPresent(node, "editedAt", JSONObject.NULL);
        JSONObject content = node.optJSONObject("content");
        if (content == null) throw new JSONException("no content");
        writeBody(content, body, marker, record);
        putIfPresent(node, "annotations", JSONObject.NULL);
        putIfPresent(node, "commentStats", JSONObject.NULL);
        node.put("isLocked", true).put("isArchived", true).put("isGildable", false);
        JSONObject translation = content.optJSONObject("translationInfo");
        if (translation != null) translation.put("isTranslated", false).put("translatedLanguage", JSONObject.NULL);
        putIfPresent(node, "languageCode", JSONObject.NULL);
        node.put("authorInfo", author != null
                ? redditor(template, null, author, record.optString("author_fullname", null), icons)
                : deletedAuthor(template));
        clearRemoval(node);
        putIfPresent(node, "score", record.optInt("score", 1));
        putIfPresent(node, "voteState", "NONE");
        putIfPresent(node, "authorFlair", JSONObject.NULL);
        putIfPresent(node, "authorCommunityBadge", JSONObject.NULL);
        putIfPresent(node, "distinguishedAs", JSONObject.NULL);
        putIfPresent(node, "aiDisclosure", JSONObject.NULL);
        putIfPresent(node, "tombstone", JSONObject.NULL);
        putIfPresent(node, "moderationInfo", JSONObject.NULL);
        for (String flag : new String[]{"isSaved", "isStickied", "isScoreHidden", "isOP", "isGildable",
                "isTranslatable", "isCommercialCommunication"}) {
            putIfPresent(node, flag, false);
        }
        if (node.optJSONArray("awardings") != null) node.put("awardings", new JSONArray());
        String permalink = text(template, "permalink");
        if (permalink != null) node.put("permalink", permalink(permalink, record.optString("id")));
        return node;
    }

    private static void writeBody(JSONObject content, String body, String marker, JSONObject archive)
            throws JSONException {
        String labelled = marker == null || marker.isEmpty() ? body : marker + "\n\n" + body;
        content.put("markdown", labelled);
        JSONObject media = archive == null ? null : archive.optJSONObject("media_metadata");
        String original = archive == null ? content.optString("richtext", "") : "";
        String document = richtext(marker, body, media, original);
        content.put("richtext", document);
        if (archive != null) content.put("richtextMedia", ArchiveGallery.richtextMedia(media, ArchiveGallery.usedIds(document)));
        if (content.has("preview")) content.put("preview", labelled);
        if (content.has("html") && !content.isNull("html")) content.put("html", JSONObject.NULL);
    }

    private static void clearRemoval(JSONObject node) throws JSONException {
        putIfPresent(node, "removedByCategory", JSONObject.NULL);
        putIfPresent(node, "isRemoved", false);
        putIfPresent(node, "isAdminTakedown", false);
        putIfPresent(node, "isInitiallyCollapsed", false);
        putIfPresent(node, "initiallyCollapsedReason", JSONObject.NULL);
        putIfPresent(node, "tombstone", JSONObject.NULL);
    }

    /** A named author shaped like the template's, with nothing of the template's person left in it. */
    private static JSONObject redditor(JSONObject template, JSONObject current, String name, String fullname,
                                       ArchiveModel.Icons icons) throws JSONException {
        JSONObject shape = template != null ? template.optJSONObject("authorInfo") : null;
        JSONObject author = shape != null ? new JSONObject(shape.toString()) : new JSONObject();
        author.put("__typename", REDDITOR);
        String id = fullname != null && fullname.startsWith("t2_") && Archive.bare(fullname, "t2_") != null ? fullname
                : current != null && text(current, "id") != null ? text(current, "id") : "t2_0";
        author.put("id", id);
        author.put("name", name);
        putIfPresent(author, "prefixedName", "u/" + name);
        putIfPresent(author, "profile", JSONObject.NULL);
        if (author.has("attributes")) {
            JSONObject attributes = new JSONObject();
            attributes.put("redditHandleInfo", JSONObject.NULL);
            attributes.put("verificationStatus", JSONObject.NULL);
            author.put("attributes", attributes);
        }
        putIfPresent(author, "isPremiumAvatarTreatment", false);
        putIfPresent(author, "isBlocked", false);
        putIfPresent(author, "isCakeDayNow", false);
        author.put("iconSmall", new JSONObject().put("url", ArchiveModel.avatar(name, icons)));
        putIfPresent(author, "snoovatarIcon", JSONObject.NULL);
        return author;
    }

    private static JSONObject deletedAuthor(JSONObject template) throws JSONException {
        JSONObject author = new JSONObject();
        author.put("__typename", DELETED_REDDITOR);
        author.put("id", "t2_0");
        author.put("name", "[deleted]");
        return author;
    }

    /** Reddit's rich text, as the JSON string it sends: the marker in italics, then one paragraph per block. */
    static String richtext(String marker, String body) {
        return richtext(marker, body, null, "");
    }

    private static String richtext(String marker, String body, JSONObject media, String original) {
        try {
            JSONArray document = new JSONArray();
            if (marker != null && !marker.isEmpty()) {
                JSONObject text = new JSONObject().put("e", "text").put("t", marker)
                        .put("f", new JSONArray().put(new JSONArray().put(2).put(0).put(marker.length())));
                document.put(new JSONObject().put("e", "par").put("c", new JSONArray().put(text)));
            }
            JSONArray blocks = null;
            if (!original.isEmpty()) {
                try { blocks = new JSONObject(original).optJSONArray("document"); }
                catch (JSONException malformed) { /* Rebuild below from live markdown. */ }
            }
            if (blocks == null || blocks.length() == 0)
                blocks = new JSONObject(RichText.document(body, media)).getJSONArray("document");
            for (int i = 0; i < blocks.length(); i++) document.put(blocks.get(i));
            return new JSONObject().put("document", document).toString();
        } catch (JSONException impossible) {
            return "{\"document\":[]}";
        }
    }

    private static Map<String, List<JSONObject>> index(List<JSONObject> window) {
        if (window == null || window.isEmpty()) return Collections.emptyMap();
        Map<String, List<JSONObject>> byTime = new HashMap<>();
        for (JSONObject record : window) {
            String key = record.optString("parent_id", "").toLowerCase(Locale.US) + '@' + record.optLong("created_utc");
            List<JSONObject> list = byTime.get(key);
            if (list == null) byTime.put(key, list = new ArrayList<>());
            list.add(record);
        }
        return byTime;
    }

    private static JSONObject match(Map<String, List<JSONObject>> byTime, Gap gap, Set<String> used, String postId) {
        if (gap.created <= 0 || postId == null) return null;
        String parent = gap.parentId == null ? postId : gap.parentId;
        List<JSONObject> records = byTime.get(parent.toLowerCase(Locale.US) + '@' + gap.created);
        if (records == null) return null;
        JSONObject only = null;
        for (JSONObject record : records) {
            String id = Archive.bare(text(record, "id"), "t1_");
            if (id == null || used.contains(id)) continue;
            if (only != null && !record.optString("id").equals(only.optString("id"))) return null;
            only = record;
        }
        return only;
    }

    /** Reddit's ISO time, such as {@code 2024-05-01T12:34:56.789000+0000}, in epoch seconds, or 0. */
    static long epochSeconds(String iso) {
        if (iso == null || iso.length() < 19) return 0;
        try {
            long local = java.time.LocalDateTime.parse(iso.substring(0, 19)).toEpochSecond(java.time.ZoneOffset.UTC);
            int sign = 0, at = -1;
            for (int i = 19; i < iso.length(); i++) {
                char c = iso.charAt(i);
                if (c == '+' || c == '-') { sign = c == '+' ? 1 : -1; at = i; break; }
            }
            if (at < 0) return local;
            String digits = iso.substring(at + 1).replace(":", "");
            if (digits.length() < 4) return local;
            int offset = Integer.parseInt(digits.substring(0, 2)) * 3600 + Integer.parseInt(digits.substring(2, 4)) * 60;
            return local - sign * offset;
        } catch (RuntimeException unreadable) {
            return 0;
        }
    }

    static String permalink(String template, String id) {
        String path = template.endsWith("/") ? template.substring(0, template.length() - 1) : template;
        int slash = path.lastIndexOf('/');
        return slash < 0 ? template : path.substring(0, slash + 1) + id + "/";
    }

    static boolean usable(String body) {
        return body != null && !body.trim().isEmpty() && !isPlaceholder(body.trim());
    }

    private static boolean usableName(String name) {
        return name != null && !isPlaceholder(name) && name.matches("[A-Za-z0-9_-]{2,30}");
    }

    private static boolean isPlaceholder(String text) {
        return text != null && ("[deleted]".equals(text) || "[removed]".equals(text) || "[unavailable]".equals(text));
    }

    private static void putIfPresent(JSONObject object, String key, Object value) throws JSONException {
        if (object.has(key)) object.put(key, value);
    }

    private static String text(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) return null;
        Object value = object.opt(key);
        return value instanceof String ? (String) value : null;
    }
}
