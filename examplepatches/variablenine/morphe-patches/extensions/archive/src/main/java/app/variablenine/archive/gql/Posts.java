package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.Text;
import app.variablenine.archive.core.Times;
import app.variablenine.archive.merge.Merger;
import app.variablenine.archive.shift.Thing;

/**
 * The Posts tab of a profile.
 *
 * <p>The app asks with the operation {@code SubmittedPostsFeedSdui} and gets a list
 * whose entries are whole pieces of screen: a post comes as a group of cells (who and
 * when, the title, the picture or link or text, the row of buttons), and between the
 * posts there can be other things, such as the line the app shows for a person who
 * hides their posts.</p>
 * <pre>
 * {"data":{"profileFeed":{"__typename":"SDProfileFeed","elements":{
 *   "pageInfo":{"__typename":"PageInfo","hasNextPage":true,"endCursor":".."},
 *   "edges":[{"__typename":"FeedElementEdge","node":{"__typename":"CellGroup","id":"t3_..",
 *     "groupId":"t3_..","cells":[{"__typename":"MetadataCell","createdAt":"..", ..},
 *     {"__typename":"TitleCell", ..}, .., {"__typename":"ActionCell", ..}]}}]}}}}
 * </pre>
 * <p>The app is strict about a page: one cell with a missing field, and the whole page
 * fails to load, Reddit's own posts included. So a row from the archive is always
 * built from the same few cells, with every field the app wants, and nothing else.</p>
 */
public final class Posts implements Feed {

    public static final String OPERATION = "SubmittedPostsFeedSdui";

    private static final String FEED_OPEN = "{\"__typename\":\"SDProfileFeed\",\"elements\":";
    private static final String BEFORE = "{\"data\":{\"profileFeed\":" + FEED_OPEN;
    private static final String AFTER = "}}}";

    /** A page of posts, and which of its entries is the line that says there are no posts. */
    private static final class PostsPage extends Page {
        final ListPage list;
        /** The entries, by their text, that are taken out once there are posts to show. */
        final Set<String> nothingHere;

        PostsPage(ListPage list, Set<String> nothingHere) {
            super(list.entries, list.hasNext, list.next);
            this.list = list;
            this.nothingHere = nothingHere;
        }
    }

    @Override
    public boolean posts() {
        return true;
    }

    @Override
    public boolean community() {
        return false;
    }

    @Override
    public boolean archiveOnly() {
        return false;
    }

    @Override
    public boolean unwanted(Thing thing, Notes notes) {
        return false;
    }

    @Override
    public String user(JSONObject variables) {
        // Hot, top and controversial are orders only Reddit can make.
        if (!"NEW".equals(variables.opt("sort"))) return null;
        Object time = variables.opt("time");
        if (time != null && time != JSONObject.NULL) return null;
        // A list narrowed down to some flairs: the archive does not know the flairs by
        // the ids the app asks with.
        JSONObject context = variables.optJSONObject("feedContext");
        JSONObject filters = context == null ? null : context.optJSONObject("feedFilters");
        if (filters != null) {
            Object flairs = filters.opt("flairAllowList");
            if (flairs != null && flairs != JSONObject.NULL
                    && !(flairs instanceof JSONArray && ((JSONArray) flairs).length() == 0)) {
                return null;
            }
        }
        Object name = variables.opt("username");
        return name instanceof String ? (String) name : null;
    }

    /**
     * The app asks for two things only on the signed-in person's own profile, and says
     * for every other profile that it does not want them.
     */
    @Override
    public Boolean own(JSONObject variables) {
        Object recovery = variables.opt("includePostPreviewPostRecoveryInfo");
        Object nudge = variables.opt("includePostPreviewNudgeCrossPostInfo");
        if (Boolean.TRUE.equals(recovery) || Boolean.TRUE.equals(nudge)) return Boolean.TRUE;
        if (Boolean.FALSE.equals(recovery) && Boolean.FALSE.equals(nudge)) return Boolean.FALSE;
        return null;
    }

    @Override
    public Page read(String text) {
        JsonText.check(text);
        if (ListPage.failed(text)) return null;
        int[] feed = JsonText.find(text, "data", "profileFeed");
        if (feed == null) return null;
        if (JsonText.isNull(text, feed)) {
            // No feed at all, which the app shows as an empty list. Reddit's answer for
            // a person who hides their posts was never seen while this was written. If
            // this is it, the list is put where the feed is missing.
            return new PostsPage(ListPage.absent(text, feed, FEED_OPEN, "}"), Collections.<String>emptySet());
        }
        if (!ListPage.isText(text, JsonText.member(text, feed, "__typename"), "SDProfileFeed")) return null;
        int[] elements = JsonText.member(text, feed, "elements");
        if (elements == null) return null;
        final Set<String> nothingHere = Collections.newSetFromMap(new IdentityHashMap<String, Boolean>());
        ListPage list = ListPage.read(text, elements, new ListPage.Entries() {
            @Override
            public Merger.Live<String> read(String edge) {
                return entry(edge, nothingHere);
            }
        });
        return list == null ? null : new PostsPage(list, nothingHere);
    }

    @Override
    public Page none() {
        return new PostsPage(ListPage.none(), Collections.<String>emptySet());
    }

    static Merger.Live<String> entry(String edge, Set<String> nothingHere) {
        String id = null;
        long created = Merger.UNTIMED;
        boolean pinned = false;
        try {
            JSONObject node = new JSONObject(edge).optJSONObject("node");
            Object type = node == null ? null : node.opt("__typename");
            if ("CellGroup".equals(type)) {
                // An advertisement is a group of cells as well. It is nobody's post.
                if (node.optJSONObject("adPayload") == null) {
                    id = postId(node.opt("groupId"));
                    JSONArray cells = node.optJSONArray("cells");
                    for (int i = 0; id != null && cells != null && i < cells.length(); i++) {
                        JSONObject cell = cells.optJSONObject(i);
                        Object kind = cell == null ? null : cell.opt("__typename");
                        if (kind instanceof String && ((String) kind).startsWith("PinnedPost")) pinned = true;
                        if (!"MetadataCell".equals(kind)) continue;
                        pinned |= contains(cell.optJSONArray("statusIndicators"), "PINNED");
                        Object time = cell.opt("createdAt");
                        if (time instanceof String) created = Times.parse((String) time);
                    }
                }
            } else if ("PostPreviewComponent".equals(type)) {
                // The other form in which the app can be handed a post: one object.
                JSONObject post = node.optJSONObject("post");
                id = post == null ? null : postId(node.opt("id"));
                if (id != null) {
                    pinned = post.optBoolean("isStickied", false);
                    Object time = post.opt("createdAt");
                    if (time instanceof String) created = Times.parse((String) time);
                }
            } else if ("ProfilesNoContentBannerUnit".equals(type)) {
                Object says = node.opt("profileNoContentType");
                // What a visitor is told: "likes to keep their posts hidden", "doesn't have any posts yet".
                if ("POST_VISITOR_FILTERED".equals(says) || "POST_VISITOR_UNFILTERED".equals(says)) {
                    nothingHere.add(edge);
                }
            }
        } catch (Exception e) {
            // An entry that is not understood stays where Reddit put it. With an id it is
            // still known to be on the page, so it is not added a second time.
            created = Merger.UNTIMED;
        }
        return new Merger.Live<>(id, created, pinned, edge);
    }

    private static String postId(Object full) {
        if (!(full instanceof String) || !((String) full).startsWith("t3_")) return null;
        String id = ((String) full).substring(3);
        return Thing.isId(id) ? id : null;
    }

    private static boolean contains(JSONArray array, String value) {
        for (int i = 0; array != null && i < array.length(); i++) {
            if (value.equals(array.opt(i))) return true;
        }
        return false;
    }

    @Override
    public String write(Page read, Merger.Result<String, Thing> result, Notes notes) throws Exception {
        PostsPage page = (PostsPage) read;
        StringBuilder edges = new StringBuilder(8192).append('[');
        for (Merger.Row<String, Thing> row : result.rows) {
            // "Likes to keep their posts hidden" above a list of their posts would be odd.
            if (row.archived == null && result.added > 0 && page.nothingHere.contains(row.live)) continue;
            if (edges.length() > 1) edges.append(',');
            edges.append(row.archived == null ? row.live : edge(row.archived, notes, false));
        }
        edges.append(']');
        return page.list.write(edges, result.next, BEFORE, AFTER);
    }

    /**
     * A row for a post that only the archive has.
     *
     * @param community the row is for the list of the post's community, and not for its author's profile
     */
    static String edge(Thing post, Notes notes, boolean community) throws Exception {
        Fate fate = Fate.of(post, notes);
        JSONObject now = notes.now.get(post.id);
        String full = "t3_" + post.id;

        // Whether the app will find the post when it asks Reddit for it, as it does for
        // every row of this list. Only then do its menu and its share button work.
        boolean there = Fate.returned(now);

        long score = post.score;
        long comments = post.comments;
        Object vote = "NONE";
        if (there) {
            Object s = now.opt("score");
            if (s instanceof Number) score = ((Number) s).longValue();
            Object c = now.opt("commentCount");
            if (c instanceof Number) comments = ((Number) c).longValue();
            Object v = now.opt("voteState");
            if ("UP".equals(v) || "DOWN".equals(v)) vote = v;
        }

        // Marked as mature or as a spoiler when the archive saw it, or on Reddit today.
        // The archive looked at the post when it was new, and marks are often set later.
        boolean mature = marked(post, now);
        boolean spoiler = post.spoiler || (there && Boolean.TRUE.equals(now.opt("isSpoiler")));

        // A post that is up reads the way it reads on Reddit today. Its text may have
        // been changed since the archive saw it.
        String title = Text.line(post.title);
        String today = null;
        if (fate.live) {
            Object t = now.opt("postTitle");
            if (t instanceof String && !Text.line((String) t).isEmpty()) title = Text.line((String) t);
            JSONObject content = now.optJSONObject("content");
            Object preview = content == null ? null : content.opt("preview");
            if (preview instanceof String && !((String) preview).trim().isEmpty()) {
                today = Text.shortened((String) preview);
            }
        }

        JSONArray cells = new JSONArray();

        JSONObject metadata = cell("MetadataCell", "metadata_", full);
        metadata.put("createdAt", Times.format(post.created));
        metadata.put("authorName", "u/" + Text.line(post.author));
        metadata.put("color", new JSONObject().put("__typename", "NativeCellColor"));
        // The line under which the post is filed. The app opens that community on a tap, by
        // this name. In the list of a community that line is the author: the app takes the
        // row for a person's where the two names are the same (qvu.w in 2026.40.0).
        metadata.put("detailsString", community ? "u/" + Text.line(post.author) : Text.line(post.subredditPrefixed));
        metadata.put("detailsLink", JSONObject.NULL);
        // The app turns a missing address into the word "null" and tries to load that.
        metadata.put("iconPath", "");
        metadata.put("iconShape", "ROUND");
        metadata.put("isJoinButtonShown", false);
        metadata.put("joinSubredditId", JSONObject.NULL);
        metadata.put("isOverflowButtonHidden", !there);
        // The sign of what became of the post, in the line where the app draws its own signs.
        // The app has a place for a word there, meant for the site a link leads to, which it
        // opens on a tap. So the sign leads to the post itself, and is left out where the
        // archive has no address for it.
        String self = Switches.on(Switch.ROW_SIGNS) ? place(post.permalink) : null;
        metadata.put("mediaPath", self == null ? JSONObject.NULL : self);
        metadata.put("mediaDomain", self == null ? JSONObject.NULL : fate.mark);
        metadata.put("isRecommended", false);
        JSONArray status = new JSONArray();
        if (fate.removed) status.put("REMOVED");
        metadata.put("statusIndicators", status);
        metadata.put("isBrandAffiliate", false);
        metadata.put("modUserNoteLabel", JSONObject.NULL);
        metadata.put("trend", JSONObject.NULL);
        cells.put(metadata);

        JSONObject titleCell = cell("TitleCell", "title_", full);
        titleCell.put("title", fate.label + (title.isEmpty() ? "(no title)" : title));
        titleCell.put("isVisited", false);
        cells.put(titleCell);

        if (mature || spoiler) {
            JSONArray marks = new JSONArray();
            if (mature) marks.put("NSFW");
            if (spoiler) marks.put("SPOILER");
            JSONObject indicators = cell("IndicatorsCell", "indicators_", full);
            indicators.put("appCategories", JSONObject.NULL);
            indicators.put("indicators", marks);
            indicators.put("isShowDevPlatformPrivacyLink", false);
            cells.put(indicators);
        }

        // Of a post marked as mature or as a spoiler, the row shows the title and the
        // mark, no text and no picture. Reddit shows those or not by settings of the
        // signed-in person that cannot be seen from here. A post of which nobody says
        // that it is not mature is shown the same way, without the mark: it may be.
        boolean plain = Boolean.FALSE.equals(mature(post, now)) && !spoiler;
        String address = post.self ? null : address(post.url);
        if (address == null) {
            String body = !plain ? "" : today != null ? today : Text.preview(post.selftext);
            if (!body.isEmpty() && !isPlaceholder(body)) {
                JSONObject text = cell("PreviewTextCell", "preview_", full);
                text.put("text", body);
                text.put("isRead", false);
                cells.put(text);
            }
        } else if (plain && post.picture != null && isImage(post, address)) {
            JSONObject image = cell("ImageCell", "image_", full);
            image.put("media", media(post.picture));
            cells.put(image);
        } else {
            Thing.Picture small = !plain ? null : post.thumbnail != null ? post.thumbnail : post.picture;
            JSONObject link = cell("LinkCell", "link_", full);
            // The app opens this address on a tap.
            link.put("path", address);
            link.put("domain", site(address));
            link.put("media", small == null ? JSONObject.NULL : media(small));
            cells.put(link);
        }

        JSONObject action = cell("ActionCell", "action_", full);
        action.put("isScoreHidden", false);
        action.put("isModeratable", false);
        action.put("commentCount", ListPage.whole(comments, 0));
        action.put("score", ListPage.whole(score, Integer.MIN_VALUE));
        action.put("voteState", vote);
        action.put("shareCount", JSONObject.NULL);
        action.put("crosspostCount", JSONObject.NULL);
        action.put("isCrosspostable", false);
        action.put("isTranslatable", false);
        action.put("isTranslated", false);
        action.put("goldenUpvoteInfo", JSONObject.NULL);
        action.put("isShareButtonHidden", !there);
        cells.put(action);

        // The app asks for the cells a second time under another name, to find posts
        // that are shown inside a post. From Reddit that second list holds the kinds only.
        JSONArray kinds = new JSONArray();
        for (int i = 0; i < cells.length(); i++) {
            kinds.put(new JSONObject().put("__typename", cells.getJSONObject(i).get("__typename")));
        }

        JSONObject node = new JSONObject();
        node.put("__typename", "CellGroup");
        node.put("id", full);
        node.put("groupId", full);
        node.put("payload", JSONObject.NULL);
        node.put("adPayload", JSONObject.NULL);
        node.put("groupRecommendationContext", JSONObject.NULL);
        node.put("cells", cells);
        node.put("crosspostCells", kinds);
        return new JSONObject().put("__typename", "FeedElementEdge").put("node", node).toString();
    }

    private static JSONObject cell(String type, String idPrefix, String full) throws Exception {
        return new JSONObject().put("__typename", type).put("id", idPrefix + full);
    }

    private static JSONObject media(Thing.Picture picture) throws Exception {
        return new JSONObject()
                .put("__typename", "CellMediaSource")
                .put("path", picture.url)
                .put("isObfuscated", false)
                .put("obfuscatedPath", JSONObject.NULL)
                .put("size", new JSONObject().put("width", picture.width).put("height", picture.height));
    }

    /**
     * A post's own place on Reddit, as a web address.
     *
     * @return null unless the archive stored it the way Reddit hands it out, as a path
     */
    static String place(String permalink) {
        if (permalink == null) return null;
        String path = permalink.trim();
        return path.startsWith("/r/") || path.startsWith("/user/") || path.startsWith("/u/") ? address(path) : null;
    }

    /**
     * Where a post that is a link leads, as a web address the app can open.
     *
     * @return null if what the archive stored is no web address
     */
    static String address(String stored) {
        if (stored == null) return null;
        // Reddit's data interface hands out addresses with the & written as in a web page.
        String url = stored.trim().replace("&amp;", "&");
        // A post that passes on another post names it by its place on Reddit.
        if (url.startsWith("/r/") || url.startsWith("/user/") || url.startsWith("/u/")) {
            url = "https://www.reddit.com" + url;
        }
        if (url.length() > 2_000) return null;
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return null;
        if (url.length() <= url.indexOf("//") + 2) return null;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= ' ' || c == '"' || c == '\\' || c == '<' || c == '>' || c == 0x7f) return null;
        }
        return url;
    }

    /** What Reddit puts where the text of a post was. */
    private static boolean isPlaceholder(String body) {
        String plain = body.replace("\\", "").trim();
        return plain.equals("[removed]") || plain.equals("[deleted]") || plain.startsWith("[ Removed by Reddit");
    }

    /** Whether the post is one picture, as opposed to a link that has a picture. */
    private static boolean isImage(Thing post, String address) {
        if ("image".equals(post.hint)) return true;
        String url = address.toLowerCase(Locale.ROOT);
        int query = url.indexOf('?');
        if (query >= 0) url = url.substring(0, query);
        return url.endsWith(".jpg") || url.endsWith(".jpeg") || url.endsWith(".png")
                || url.endsWith(".gif") || url.endsWith(".webp");
    }

    /**
     * The site a link leads to, read off the link itself. The archive stores a name for
     * the site as well. It is not used: the name shown next to a link has to be the
     * place a tap on it leads to, whatever is stored.
     *
     * @param address what {@link #address} returned
     */
    static String site(String address) {
        int start = address.indexOf("//") + 2;
        int end = start;
        while (end < address.length() && "/?#".indexOf(address.charAt(end)) < 0) end++;
        String host = address.substring(start, end);
        // A name and password in front of the site: https://name:word@site/
        host = host.substring(host.lastIndexOf('@') + 1);
        // The port behind it. A numeric address of the newer kind stands in brackets and has colons of its own.
        int port = host.startsWith("[") ? host.indexOf(':', host.indexOf(']') + 1) : host.indexOf(':');
        if (port >= 0) host = host.substring(0, port);
        host = host.toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) host = host.substring(4);
        return Text.line(host);
    }

    @Override
    public String lookupOperation() {
        return "PostsByIds";
    }

    @Override
    public String lookupId() {
        return "39a31c427cbab8f889ab5b57b2c048bd6fc331646ca2efe6d89e89d8b952a7e5";
    }

    @Override
    public JSONObject lookupVariables(List<String> posts) throws Exception {
        JSONArray ids = new JSONArray();
        for (String post : posts) ids.put("t3_" + post);
        return new JSONObject()
                .put("ids", ids)
                // Tell apart: deleted by its author, kept from this person, removed.
                .put("includeDeletedPosts", true)
                .put("includeUnavailablePostReason", true)
                // The community of the post: whether it is one for adults. (The profile of a
                // post that is on one comes without being asked for.)
                .put("includeSubredditInPosts", true)
                // The rest only adds to the answer, and none of it is looked at here.
                .put("skipModerationInfo", true)
                .put("includeAwards", false)
                .put("includeMuxedMp4s", false)
                .put("includeCommunityStatus", false)
                .put("includeSubredditBackgroundColor", false)
                .put("includeGalleryAdUrl", false)
                .put("includeCtaMediaColor", false);
    }

    @Override
    public LookupAnswer readLookup(String text) throws Exception {
        return ListPage.byId(text, "postsInfoByIds", "t3_");
    }

    /**
     * Reddit's answer to a question about several posts by their ids, without the
     * entries that are empty and the ones that say a post may not be shown to this
     * person. The app drops the whole answer if it finds either.
     *
     * @return null if there is nothing to take out
     */
    public static String withoutGaps(String text) {
        JsonText.check(text);
        int[] list = JsonText.find(text, "data", "postsInfoByIds");
        List<int[]> entries = JsonText.elements(text, list);
        if (entries == null) return null;
        StringBuilder kept = new StringBuilder(text.length()).append('[');
        int gaps = 0;
        for (int[] entry : entries) {
            if (JsonText.isNull(text, entry)
                    || ListPage.isText(text, JsonText.member(text, entry, "__typename"), "UnavailablePost")) {
                gaps++;
                continue;
            }
            if (kept.length() > 1) kept.append(',');
            kept.append(text, entry[0], entry[1]);
        }
        if (gaps == 0) return null;
        return new Splice(text).put(list, kept.append(']')).done();
    }

    @Override
    public boolean withheld(Thing thing, Notes notes) {
        return Fate.keptBack(notes.now.get(thing.id));
    }

    @Override
    public boolean answered(Thing thing, Notes notes) {
        return Fate.understood(notes.asked.contains(thing.id), notes.now.get(thing.id));
    }

    @Override
    public Boolean mature(Thing thing, Notes notes) {
        return mature(thing, notes.now.get(thing.id));
    }

    /**
     * @param now what Reddit returned for the post. Null: nothing, or it was not asked.
     * @return whether the post is mature. Null: nobody said.
     */
    private static Boolean mature(Thing thing, JSONObject now) {
        if (marked(thing, now)) return true;
        // A post that Reddit returns is marked as Reddit says today, and the mark may be
        // newer than the archive's record. If Reddit returns the post without a word
        // about its mark, nobody said.
        if (Fate.returned(now)) return Boolean.FALSE.equals(now.opt("isNsfw")) ? Boolean.FALSE : null;
        // A post that Reddit does not return: the archive's word, if it has one.
        return thing.over18Known ? Boolean.FALSE : null;
    }

    /** Marked as mature when the archive saw the post, or on Reddit today, or in a place that is for adults. */
    private static boolean marked(Thing post, JSONObject now) {
        return post.over18 || Fate.saysMature(now);
    }
}
